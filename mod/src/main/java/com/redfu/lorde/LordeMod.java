package com.redfu.lorde;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lorde Vampiro 0.1.0-fabric.1 — base jogável (produção autorizada pelo Davi
 * em 2026-12-21; animações por enquanto do Minecraft vanilla + clip de
 * transformação aprovado v012 no modelo aprovado).
 *
 * Sistemas: dados do jogador persistentes/sincronizados (vampiro, classe
 * Novato→Adepto→Mestre→Superior→Lorde, sangue 0-100, progresso, forma),
 * barra de sangue na HUD (cliente), transformação em Lorde com modelo
 * aprovado + voo criativo/planar vanilla, Mordida Furtiva (Shift+mira
 * mostra ícone, tecla F padrão configurável, sem rastros: alvo não percebe
 * nem fica hostil), Sugar Sangue (dano + suga, alvo percebe/hostil),
 * sol enfraquece sem dano, comandos /lorde de teste pra tudo.
 */
public class LordeMod implements ModInitializer {
    public static final String MOD_ID = "lorde_vampiro";
    public static final String[] CLASSES = {"Novato", "Adepto", "Mestre", "Superior", "Lorde"};

    // Particulas proprias de sangue (fabric.3): gota do filete, pingo com
    // gravidade, orbe pulsante na mao e respingo no chao. Texturas e fisica
    // proprias no cliente (BloodParticle) — nada de particula vanilla.
    public static final SimpleParticleType BLOOD_DROP = FabricParticleTypes.simple();
    public static final SimpleParticleType BLOOD_DRIP = FabricParticleTypes.simple();
    public static final SimpleParticleType BLOOD_ORB = FabricParticleTypes.simple();
    public static final SimpleParticleType BLOOD_SPLASH = FabricParticleTypes.simple();
    private static final int[] CLASS_PROGRESS = {0, 100, 300, 700, 1500};

    /** Estado codificado "v;vampiro;classe;sangue;progresso;transformado". */
    public static final AttachmentType<String> STATE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(MOD_ID, "state"),
            b -> b.persistent(Codec.STRING).copyOnDeath()
                    .syncWith(ByteBufCodecs.STRING_UTF8, AttachmentSyncPredicate.all()));

    public record ActionPayload(String action) implements CustomPacketPayload {
        public static final Type<ActionPayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(MOD_ID, "action"));
        public static final StreamCodec<io.netty.buffer.ByteBuf, ActionPayload> CODEC =
                ByteBufCodecs.STRING_UTF8.map(ActionPayload::new, ActionPayload::action);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Skill tree v1 (tela X): id, nome, ramo, classe minima. ON/OFF por no. */
    public record Skill(String id, String name, String branch, int classeMin, String desc) {}
    public static final Skill[] SKILLS = {
        new Skill("mordida_profunda", "Mordida Profunda", "Sangue", 0, "+10 sangue na mordida furtiva"),
        new Skill("sugar_forte", "Sugar Forte", "Sangue", 1, "Sugar Sangue +4 dano e +10 sangue"),
        new Skill("regen_sangue", "Regen de Sangue", "Sangue", 2, "Regenera vida com sangue >= 50"),
        new Skill("arma_viva", "Arma Viva", "Armas", 0, "Armas de sangue custam metade pra conjurar"),
        new Skill("golpe_sangrento", "Golpe Sangrento", "Armas", 1, "Acertar com arma de sangue suga +2"),
        new Skill("arco_sangue", "Arco de Sangue", "Armas", 2, "Libera o arco na rodinha"),
        new Skill("asas_lorde", "Asas do Lorde", "Forma/Necro", 0, "Voo e planar na forma Lorde"),
        new Skill("pele_lorde", "Pele do Lorde", "Forma/Necro", 2, "Resistencia extra transformado"),
        new Skill("necromancia", "Necromancia", "Forma/Necro", 3, "Em breve: invocar esqueleto"),
    };
    public static int skillIndex(String id) {
        for (int i = 0; i < SKILLS.length; i++) if (SKILLS[i].id().equals(id)) return i;
        return -1;
    }

    static final class St {
        boolean vampire; int classe; int blood = 50; int progress; boolean lord; boolean sugar;
        int skills; // bitmask ON/OFF da skill tree
        boolean skillOn(String id) { int i = skillIndex(id); return i >= 0 && (skills & (1 << i)) != 0; }
        String encode() {
            return "3;" + (vampire ? 1 : 0) + ";" + classe + ";" + blood + ";"
                    + progress + ";" + (lord ? 1 : 0) + ";" + skills + ";" + (sugar ? 1 : 0);
        }
        static St decode(String s) {
            St st = new St();
            if (s == null || s.isEmpty()) return st;
            String[] p = s.split(";");
            try {
                if (p.length > 1) st.vampire = "1".equals(p[1]);
                if (p.length > 2) st.classe = clamp(Integer.parseInt(p[2]), 0, 4);
                if (p.length > 3) st.blood = clamp(Integer.parseInt(p[3]), 0, 100);
                if (p.length > 4) st.progress = Math.max(0, Integer.parseInt(p[4]));
                if (p.length > 5) st.lord = "1".equals(p[5]);
                if (p.length > 6) st.skills = Integer.parseInt(p[6]);
                if (p.length > 7) st.sugar = "1".equals(p[7]);
            } catch (NumberFormatException ignored) {}
            return st;
        }
    }

    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();
    private static long tick;

    static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    public static St get(Player p) {
        return St.decode(p.getAttachedOrElse(STATE, ""));
    }

    static void save(ServerPlayer p, St st) {
        st.blood = clamp(st.blood, 0, 100);
        st.classe = clamp(st.classe, 0, 4);
        p.setAttached(STATE, st.encode());
    }

    private static void msg(ServerPlayer p, String s) {
        p.sendSystemMessage(Component.literal(s));
    }

    @Override
    public void onInitialize() {
        LordeWeapons.init(); // registra armas na fase certa (crash fabric.3)
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "blood_drop"), BLOOD_DROP);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "blood_drip"), BLOOD_DRIP);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "blood_orb"), BLOOD_ORB);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "blood_splash"), BLOOD_SPLASH);
        PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> action(ctx.player(), payload.action())));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.player;
            St st = get(p);
            applyForm(p, st, false);
            save(p, st);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) { tickTransform(p); tickSugar(p); }
            if (tick % 20 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tickPlayer(p);
        });
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register(
                (player, level, hand, entity, hit) -> {
                    if (!level.isClientSide() && player instanceof ServerPlayer sp
                            && entity instanceof LivingEntity
                            && LordeWeapons.isBloodWeapon(sp.getMainHandItem())) {
                        St st = get(sp);
                        if (st.vampire && st.skillOn("golpe_sangrento") && st.blood < 100) {
                            st.blood = clamp(st.blood + 2, 0, 100);
                            save(sp, st);
                        }
                    }
                    return net.minecraft.world.InteractionResult.PASS;
                });
        registerCommands();
    }

    private void tickPlayer(ServerPlayer p) {
        St st = get(p);
        if (!st.vampire) return;
        ServerLevel lvl = (ServerLevel) p.level();
        boolean changed = false;
        // Sol enfraquece (sem dano): dia + céu aberto. Lorde quase resiste.
        boolean day = lvl.isBrightOutside();
        if (day && lvl.canSeeSky(p.blockPosition()) && !p.isInWater()) {
            int amp = st.classe >= 4 ? 0 : 1;
            if (st.classe < 4 || tick % 60 == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, amp, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0, true, false));
            }
        }
        // Forma Lorde gasta sangue devagar; sangue alto regenera vida.
        if (st.lord && tick % 100 == 0 && st.blood > 0) { st.blood--; changed = true; }
        if (st.lord && st.blood <= 0) {
            st.lord = false; changed = true;
            applyForm(p, st, true);
            msg(p, "§4O sangue acabou — você voltou à forma humana.");
        }
        if (st.blood >= (st.skillOn("regen_sangue") ? 50 : 70) && p.getHealth() < p.getMaxHealth() && tick % 40 == 0) {
            p.heal(1f);
            if (tick % 200 == 0) { st.blood--; changed = true; }
        }
        if (st.lord) {
            p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 1, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60,
                    st.skillOn("pele_lorde") ? 1 : 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 60, 0, true, false));
        }
        if (changed) save(p, st);
    }

    /** Voo criativo + planar vanilla só na forma Lorde. */
    private static void applyForm(ServerPlayer p, St st, boolean announce) {
        boolean canFly = st.vampire && st.lord;
        var ab = p.getAbilities();
        if (!p.isCreative() && !p.isSpectator()) {
            ab.mayfly = canFly;
            if (!canFly) ab.flying = false;
            p.onUpdateAbilities();
        }
        if (announce) bloodBurst(p, st.lord ? 90 : 40);
    }

    private static void bloodBurst(ServerPlayer p, int n) {
        ServerLevel lvl = (ServerLevel) p.level();
        // Bolha/espiral de sangue em partículas (keyframe de partícula aprovado).
        for (int i = 0; i < n; i++) {
            double a = i * 0.55, r = 0.35 + (i % 20) * 0.045, y = (i % 40) * 0.055;
            lvl.sendParticles(new DustParticleOptions(0x8A0E14, 1.4f),
                    p.getX() + Math.cos(a) * r, p.getY() + y, p.getZ() + Math.sin(a) * r,
                    1, 0, 0.02, 0, 0);
        }
        lvl.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1, p.getZ(),
                20, 0.5, 0.8, 0.5, 0.02);
    }

    private static boolean cooldown(ServerPlayer p, String key, int ticks) {
        String k = p.getUUID() + ":" + key;
        long last = COOLDOWN.getOrDefault(p.getUUID(), 0L);
        long lastKey = COOLDOWN.getOrDefault(UUID.nameUUIDFromBytes(k.getBytes()), 0L);
        if (tick - lastKey < ticks) return true;
        COOLDOWN.put(UUID.nameUUIDFromBytes(k.getBytes()), tick);
        return false;
    }

    private static LivingEntity aimed(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        LivingEntity best = null; double bestD = Double.MAX_VALUE;
        for (Entity e : p.level().getEntities(p, box)) {
            if (!(e instanceof LivingEntity le) || !le.isAlive() || le == p) continue;
            var hit = le.getBoundingBox().inflate(0.35).clip(eye, end);
            if (hit.isPresent()) {
                double d = eye.distanceToSqr(hit.get());
                if (d < bestD) { bestD = d; best = le; }
            }
        }
        return best;
    }

    private static void gainProgress(ServerPlayer p, St st, int amount) {
        st.progress += amount;
        while (st.classe < 4 && st.progress >= CLASS_PROGRESS[st.classe + 1]) {
            st.classe++;
            msg(p, "§4§lVocê evoluiu: " + CLASSES[st.classe] + "!");
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.7f, 0.8f);
        }
    }

    static void action(ServerPlayer p, String action) {
        St st = get(p);
        switch (action) {
            case "transform" -> transform(p, st);
            case "bite" -> bite(p, st);
            case "sugar" -> sugar(p, st);
            case "glide" -> {
                if (st.vampire && st.lord && st.skillOn("asas_lorde")
                        && !p.onGround() && !p.isFallFlying())
                    p.startFallFlying();
            }
            default -> {
                if (action.startsWith("weapon:")) conjure(p, st, action.substring(7));
                else if (action.startsWith("skill:")) toggleSkill(p, st, action.substring(6));
            }
        }
    }

    // ---- Transformacao em sequencia (pedido do Davi: nada de seca) ----
    // Espiral de sangue pe->cabeca envolvendo (casulo/bolha), rotacao
    // tipo buraco negro sugando, colapso, explosao e o Lorde surge
    // rugindo pronto pra batalha. Particulas proprias de sangue escuro
    // coreografadas (nao particula vanilla solta).
    private static final Map<UUID, Integer> TRANSFORMING = new HashMap<>();
    private static final DustParticleOptions BLOOD_DARK = new DustParticleOptions(0x6E0A10, 1.6f);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(0xA3121B, 1.4f);
    private static final DustParticleOptions BLOOD_BRIGHT = new DustParticleOptions(0xD92632, 1.1f);

    static void transform(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (TRANSFORMING.containsKey(p.getUUID())) return;
        if (!st.lord) {
            if (st.blood < 20) { msg(p, "§4Sangue insuficiente pra transformar (precisa 20, tem " + st.blood + ")."); return; }
            st.blood -= 10;
            save(p, st);
            TRANSFORMING.put(p.getUUID(), 0);
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS, 0.8f, 0.5f);
        } else {
            st.lord = false;
            save(p, st);
            applyForm(p, st, true);
            msg(p, "§7Você voltou à forma humana.");
        }
    }

    private static void tickTransform(ServerPlayer p) {
        Integer phase = TRANSFORMING.get(p.getUUID());
        if (phase == null) return;
        int t = phase + 1;
        ServerLevel lvl = (ServerLevel) p.level();
        double cx = p.getX(), cy = p.getY(), cz = p.getZ();
        if (t <= 30) {
            // 1) Espiral pe->cabeca: filetes de sangue sobem girando e
            //    fecham a bolha/casulo em volta do corpo.
            double h = t / 30.0 * 2.1;
            for (int i = 0; i < 26; i++) {
                double a = t * 0.55 + i * (Math.PI * 2 / 26);
                double y = (i / 26.0) * h;
                double r = 0.85 - 0.35 * Math.sin(Math.min(1, y / 2.1) * Math.PI);
                lvl.sendParticles(i % 3 == 0 ? BLOOD_BRIGHT : BLOOD,
                        cx + Math.cos(a) * r, cy + y, cz + Math.sin(a) * r,
                        1, 0, 0.03, 0, 0);
            }
            if (t % 6 == 0) lvl.sendParticles(BLOOD_DARK, cx, cy + 0.2, cz,
                    10, 0.6, 0.1, 0.6, 0.01); // poca pingando nos pes
        } else if (t <= 52) {
            // 2) Buraco negro: a bolha gira rapido sugando pra dentro,
            //    encolhendo ate o colapso.
            double k = (t - 30) / 22.0;
            double r = 0.95 * (1 - k * 0.75);
            for (int i = 0; i < 34; i++) {
                double a = t * 1.15 + i * (Math.PI * 2 / 34);
                double y = 0.15 + (i % 12) / 12.0 * 1.9 * (1 - k * 0.5);
                lvl.sendParticles(i % 4 == 0 ? BLOOD_DARK : BLOOD,
                        cx + Math.cos(a) * r, cy + y, cz + Math.sin(a) * r,
                        1, -Math.cos(a) * 0.06, 0.01, -Math.sin(a) * 0.06, 0);
            }
            if (t == 40) p.level().playSound(null, p.blockPosition(),
                    SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.7f, 0.5f);
        } else if (t == 53) {
            // 3) Colapso -> explosao: o Lorde surge rugindo.
            TRANSFORMING.remove(p.getUUID());
            St st = get(p);
            st.lord = true;
            if (!st.skillOn("asas_lorde")) {
                int i = skillIndex("asas_lorde");
                if (i >= 0) st.skills |= (1 << i); // voo nasce ligado
            }
            save(p, st);
            applyForm(p, st, false);
            for (int i = 0; i < 130; i++) {
                double a = i * 2.39996, y = (i % 26) / 26.0 * 2.2;
                double r = 0.4 + (i % 10) * 0.16;
                lvl.sendParticles(i % 3 == 0 ? BLOOD_BRIGHT : BLOOD,
                        cx + Math.cos(a) * r, cy + y, cz + Math.sin(a) * r,
                        1, Math.cos(a) * 0.22, 0.10, Math.sin(a) * 0.22, 0);
            }
            lvl.sendParticles(ParticleTypes.SQUID_INK, cx, cy + 1.1, cz, 26, 0.7, 0.9, 0.7, 0.05);
            // Rugido B aprovado: camadas vanilla, sem audio Mojang embutido.
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1f, 0.82f);
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.8f, 0.65f);
            msg(p, "§4§lLORDE VAMPIRO! §r§7Voo liberado (2x espaço), B plana igual elytra. X abre status/skills/armas.");
            return;
        }
        TRANSFORMING.put(p.getUUID(), t);
    }

    /** Conjurar/guardar arma de sangue (rodinha do X). Custa sangue. */
    static void conjure(ServerPlayer p, St st, String name) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (name.equals("nenhuma")) {
            LordeWeapons.removeAll(p);
            msg(p, "§7Arma de sangue guardada.");
            return;
        }
        var item = LordeWeapons.BY_NAME.get(name);
        if (item == null) { msg(p, "§7Armas: espada, paxel, maca, arco, nenhuma"); return; }
        if (name.equals("arco") && !st.skillOn("arco_sangue") && st.classe < 2) {
            msg(p, "§4Arco de Sangue libera na classe Mestre (skill na tela X).");
            return;
        }
        if (p.getMainHandItem().is(item)) { // apertou de novo: guarda
            LordeWeapons.removeAll(p);
            msg(p, "§7" + LordeWeapons.NAME.get(item) + " guardada.");
            return;
        }
        int cost = st.skillOn("arma_viva") ? 3 : 6;
        if (st.blood < cost) { msg(p, "§4Sangue insuficiente pra conjurar (precisa " + cost + ")."); return; }
        st.blood -= cost;
        save(p, st);
        LordeWeapons.removeAll(p);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.item.ItemStack(item));
        ServerLevel lvl = (ServerLevel) p.level();
        lvl.sendParticles(BLOOD, p.getX(), p.getY() + 1.2, p.getZ(), 22, 0.35, 0.5, 0.35, 0.02);
        p.level().playSound(null, p.blockPosition(),
                SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS, 0.6f, 0.7f);
        msg(p, "§4" + LordeWeapons.NAME.get(item) + " conjurada! §7(-" + cost + " sangue, " + st.blood + "/100)");
    }

    static void toggleSkill(ServerPlayer p, St st, String id) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        int i = skillIndex(id);
        if (i < 0) { msg(p, "§7Skill desconhecida: " + id); return; }
        Skill sk = SKILLS[i];
        if (st.classe < sk.classeMin()) {
            msg(p, "§4" + sk.name() + " libera na classe " + CLASSES[sk.classeMin()] + ".");
            return;
        }
        st.skills ^= (1 << i);
        save(p, st);
        msg(p, "§4" + sk.name() + ": " + (st.skillOn(id) ? "§aON" : "§7OFF"));
    }

    /** Mordida Furtiva: sem rastros — dano direto sem fonte, alvo não percebe nem fica hostil. */
    static void bite(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (!p.isCrouching()) { msg(p, "§7Segure Shift mirando no alvo e aperte F."); return; }
        if (cooldown(p, "bite", 20)) return;
        LivingEntity target = aimed(p, 5.0);
        if (target == null) { msg(p, "§7Nenhum alvo na mira."); return; }
        float dmg = 4f;
        target.setHealth(Math.max(0.5f, target.getHealth() - dmg));
        target.setLastHurtByMob(null);
        ServerLevel lvl = (ServerLevel) p.level();
        lvl.sendParticles(new DustParticleOptions(0x8A0E14, 1.2f),
                target.getX(), target.getY() + target.getBbHeight() * 0.8, target.getZ(),
                14, 0.25, 0.25, 0.25, 0.01);
        p.level().playSound(null, p.blockPosition(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.35f, 0.6f);
        int gain = st.skillOn("mordida_profunda") ? 28 : 18;
        st.blood = clamp(st.blood + gain, 0, 100);
        gainProgress(p, st, 6);
        save(p, st);
        msg(p, "§4Mordida furtiva! §7+" + gain + " de sangue (" + st.blood + "/100), sem rastros.");
    }

    // ---- Sugar Sangue REAL (fabric.3) ----
    // Canal de ~2,5s seguindo a previa Blockbench v001 aprovada pelo Davi:
    // mao esquerda levantada, 3 filetes de sangue em arco do peito do
    // inimigo ate a mao, gotas viajando, pingos caindo com gravidade,
    // respingo/poca no chao e orbe de sangue pulsante na mao. Particulas
    // customizadas proprias (BloodParticle), nao particula vanilla.
    // Dano e sangue entram aos poucos; alvo percebe e fica hostil.
    private record SugarChannel(UUID target, int ticksLeft) {}
    private static final Map<UUID, SugarChannel> SUGARING = new HashMap<>();
    private static final int SUGAR_TICKS = 50;

    static void sugar(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (SUGARING.containsKey(p.getUUID())) return;
        if (cooldown(p, "sugar", 30)) return;
        LivingEntity target = aimed(p, 12);
        if (target == null) { msg(p, "§7Nenhum alvo na mira (alcance 12)."); return; }
        SUGARING.put(p.getUUID(), new SugarChannel(target.getUUID(), SUGAR_TICKS));
        st.sugar = true;
        save(p, st);
        p.level().playSound(null, p.blockPosition(),
                SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS, 0.9f, 0.45f);
    }

    /** Posicao da mao esquerda levantada (terceira pessoa, previa v001). */
    private static Vec3 raisedHand(ServerPlayer p, boolean lord) {
        Vec3 look = p.getLookAngle();
        Vec3 fwd = new Vec3(look.x, 0, look.z);
        if (fwd.lengthSqr() < 1.0e-6) fwd = new Vec3(0, 0, 1);
        fwd = fwd.normalize();
        Vec3 left = new Vec3(fwd.z, 0, -fwd.x);
        return p.position().add(0, lord ? 1.78 : 1.62, 0)
                .add(fwd.scale(0.58)).add(left.scale(0.50));
    }

    private static void endSugar(ServerPlayer p, boolean finished) {
        SUGARING.remove(p.getUUID());
        St st = get(p);
        if (st.sugar) { st.sugar = false; save(p, st); }
        if (finished) {
            gainProgress(p, st, 8);
            save(p, st);
            msg(p, "§4Sugar Sangue! §7Sangue: " + st.blood + "/100.");
        }
    }

    private static void tickSugar(ServerPlayer p) {
        SugarChannel ch = SUGARING.get(p.getUUID());
        if (ch == null) return;
        ServerLevel lvl = (ServerLevel) p.level();
        Entity e = lvl.getEntity(ch.target());
        St st = get(p);
        if (!st.vampire || !p.isAlive() || !(e instanceof LivingEntity target)
                || !target.isAlive() || p.distanceToSqr(target) > 14 * 14) {
            endSugar(p, false);
            return;
        }
        int t = SUGAR_TICKS - ch.ticksLeft(); // 0..49
        Vec3 hand = raisedHand(p, st.lord);
        Vec3 chest = target.position().add(0, target.getBbHeight() * 0.68, 0);
        Vec3 axis = hand.subtract(chest);
        double dist = Math.max(0.5, axis.length());
        Vec3 side = new Vec3(-axis.z, 0, axis.x);
        if (side.lengthSqr() < 1.0e-6) side = new Vec3(1, 0, 0);
        side = side.normalize();

        // 3 filetes em arco peito -> mao, gotas viajando em direcao a mao.
        for (int stream = -1; stream <= 1; stream++) {
            Vec3 from = chest.add(side.scale(stream * 0.22)).add(0, stream == 0 ? 0.12 : -0.05, 0);
            Vec3 ctrl = from.lerp(hand, 0.5)
                    .add(0, 0.35 + dist * 0.06, 0)
                    .add(side.scale(stream * (0.30 + 0.10 * Math.sin(t * 0.35 + stream))));
            for (int i = 0; i <= 10; i++) {
                double u = i / 10.0;
                // Bezier quadratica from -> ctrl -> hand.
                Vec3 pos = from.scale((1 - u) * (1 - u))
                        .add(ctrl.scale(2 * (1 - u) * u))
                        .add(hand.scale(u * u));
                Vec3 tangent = ctrl.subtract(from).scale(2 * (1 - u))
                        .add(hand.subtract(ctrl).scale(2 * u)).normalize();
                Vec3 vel = tangent.scale(0.30);
                // count=0: offsets viram a velocidade da particula.
                lvl.sendParticles(BLOOD_DROP, pos.x, pos.y, pos.z, 0,
                        vel.x, vel.y, vel.z, 1.0);
            }
        }
        // Ferida no peito: gotas saindo do inimigo.
        if (t % 2 == 0) {
            Vec3 vel = axis.normalize().scale(0.16).add(0, 0.05, 0);
            lvl.sendParticles(BLOOD_DROP, chest.x, chest.y, chest.z, 0,
                    vel.x, vel.y, vel.z, 1.0);
        }
        // Orbe de sangue pulsante na mao levantada.
        if (t % 2 == 0) {
            double a = t * 0.55;
            lvl.sendParticles(BLOOD_ORB,
                    hand.x + Math.cos(a) * 0.07, hand.y + Math.sin(t * 0.4) * 0.05,
                    hand.z + Math.sin(a) * 0.07, 0, 0, 0.012, 0, 1.0);
        }
        // Pingos caindo com gravidade do filete e da mao; respingo no chao.
        if (t % 3 == 0) {
            double u = 0.25 + 0.5 * ((t * 37 % 10) / 10.0);
            Vec3 dripPos = chest.lerp(hand, u).add(0, 0.25, 0);
            lvl.sendParticles(BLOOD_DRIP, dripPos.x, dripPos.y, dripPos.z, 0,
                    0, -0.02, 0, 1.0);
            lvl.sendParticles(BLOOD_DRIP, hand.x, hand.y - 0.18, hand.z, 0,
                    0, -0.03, 0, 1.0);
        }
        if (t % 6 == 0) {
            lvl.sendParticles(BLOOD_SPLASH, target.getX(), target.getY() + 0.06,
                    target.getZ(), 0, 0, 0, 0, 1.0);
            lvl.sendParticles(BLOOD_SPLASH, p.getX(), p.getY() + 0.06,
                    p.getZ(), 0, 0, 0, 0, 1.0);
        }
        if (t % 10 == 0) {
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.SQUID_SQUIRT, SoundSource.PLAYERS, 0.55f, 0.5f + t * 0.004f);
        }
        // Dano + sangue aos poucos (total igual ao da fabric.2).
        if (t > 0 && t % 10 == 0) {
            boolean forte = st.skillOn("sugar_forte");
            target.hurtServer(lvl, p.damageSources().playerAttack(p), forte ? 2.0f : 1.2f);
            st.blood = clamp(st.blood + (forte ? 7 : 5), 0, 100);
            save(p, st);
            if (!target.isAlive()) { endSugar(p, true); return; }
        }
        if (ch.ticksLeft() <= 1) {
            // Ultima parcela pra fechar o total 25/35.
            boolean forte = st.skillOn("sugar_forte");
            target.hurtServer(lvl, p.damageSources().playerAttack(p), forte ? 2.0f : 1.2f);
            st.blood = clamp(st.blood + (forte ? 7 : 5), 0, 100);
            save(p, st);
            endSugar(p, true);
            return;
        }
        SUGARING.put(p.getUUID(), new SugarChannel(ch.target(), ch.ticksLeft() - 1));
    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var root = Commands.literal("lorde")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("help").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        msg(p, "§4§lLorde Vampiro — comandos de teste");
                        msg(p, "§7/lorde vampiro §f— vira vampiro Novato");
                        msg(p, "§7/lorde status §f— classe, sangue, progresso, forma");
                        msg(p, "§7/lorde transformar §f— forma Lorde on/off (tecla V)");
                        msg(p, "§7/lorde mordida §f— mordida furtiva no alvo mirado (Shift+F)");
                        msg(p, "§7/lorde sugar §f— Sugar Sangue no alvo mirado (tecla G)");
                        msg(p, "§7/lorde sangue set <0-100> §f| §7/lorde classe set <0-4>");
                        msg(p, "§7/lorde cura §f— deixa de ser vampiro (mantém progresso)");
                        msg(p, "§7/lorde arma <espada|paxel|maca|arco|nenhuma> §f— conjurar arma de sangue");
                        msg(p, "§7/lorde skills §f— listar skill tree | §7/lorde skill <id> §f— ON/OFF");
                        msg(p, "§7Teclas: X status/skills/armas, F mordida, V transformar, G sugar, B planar. Voo: 2x espaço transformado.");
                        return 1;
                    }))
                    .then(Commands.literal("status").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        St st = get(p);
                        msg(p, st.vampire
                                ? "§4" + CLASSES[st.classe] + " §7| sangue §c" + st.blood + "/100 §7| progresso §f"
                                  + st.progress + " §7| forma §f" + (st.lord ? "Lorde" : "humana")
                                  + " §7| fome vanilla §f" + p.getFoodData().getFoodLevel() + "/20"
                                : "§7Você não é vampiro. Use /lorde vampiro");
                        return 1;
                    }))
                    .then(Commands.literal("vampiro").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        St st = get(p);
                        st.vampire = true;
                        if (st.blood < 50) st.blood = 50;
                        save(p, st);
                        msg(p, "§4Você foi mordido... agora é um vampiro " + CLASSES[st.classe]
                                + ". §7Shift+mira+F morde furtivo, G suga sangue, V transforma.");
                        return 1;
                    }))
                    .then(Commands.literal("transformar").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        transform(p, get(p)); return 1;
                    }))
                    .then(Commands.literal("mordida").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        bite(p, get(p)); return 1;
                    }))
                    .then(Commands.literal("sugar").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        sugar(p, get(p)); return 1;
                    }))
                    .then(Commands.literal("sangue").then(Commands.literal("set")
                            .then(Commands.argument("v", IntegerArgumentType.integer(0, 100)).executes(c -> {
                                ServerPlayer p = c.getSource().getPlayerOrException();
                                St st = get(p);
                                st.blood = IntegerArgumentType.getInteger(c, "v");
                                save(p, st);
                                msg(p, "§4Sangue: " + st.blood + "/100");
                                return 1;
                            }))))
                    .then(Commands.literal("classe").then(Commands.literal("set")
                            .then(Commands.argument("v", IntegerArgumentType.integer(0, 4)).executes(c -> {
                                ServerPlayer p = c.getSource().getPlayerOrException();
                                St st = get(p);
                                st.classe = IntegerArgumentType.getInteger(c, "v");
                                st.progress = Math.max(st.progress, CLASS_PROGRESS[st.classe]);
                                save(p, st);
                                msg(p, "§4Classe: " + CLASSES[st.classe]);
                                return 1;
                            }))))
                    .then(Commands.literal("arma")
                            .then(Commands.argument("nome",
                                    com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                                ServerPlayer p = c.getSource().getPlayerOrException();
                                conjure(p, get(p), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "nome"));
                                return 1;
                            })))
                    .then(Commands.literal("skills").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        St st = get(p);
                        msg(p, "§4§lSkill tree (tela X) — classe " + CLASSES[st.classe]);
                        for (Skill sk : SKILLS)
                            msg(p, "§7[" + sk.branch() + "] §f" + sk.name() + " §7(" + sk.id() + ") "
                                    + (st.classe < sk.classeMin() ? "§8cadeado " + CLASSES[sk.classeMin()]
                                       : st.skillOn(sk.id()) ? "§aON" : "§7OFF")
                                    + " §8— " + sk.desc());
                        return 1;
                    }))
                    .then(Commands.literal("skill")
                            .then(Commands.argument("id",
                                    com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                                ServerPlayer p = c.getSource().getPlayerOrException();
                                toggleSkill(p, get(p), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "id"));
                                return 1;
                            })))
                    .then(Commands.literal("cura").executes(c -> {
                        ServerPlayer p = c.getSource().getPlayerOrException();
                        St st = get(p);
                        st.vampire = false; st.lord = false;
                        save(p, st);
                        applyForm(p, st, false);
                        msg(p, "§7Você voltou a ser humano. Progresso mantido: " + st.progress);
                        return 1;
                    }));
            dispatcher.register(root);
        });
    }
}
