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

    static final class St {
        boolean vampire; int classe; int blood = 50; int progress; boolean lord;
        String encode() {
            return "1;" + (vampire ? 1 : 0) + ";" + classe + ";" + blood + ";"
                    + progress + ";" + (lord ? 1 : 0);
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
            if (tick % 20 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tickPlayer(p);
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
        if (st.blood >= 70 && p.getHealth() < p.getMaxHealth() && tick % 40 == 0) {
            p.heal(1f);
            if (tick % 200 == 0) { st.blood--; changed = true; }
        }
        if (st.lord) {
            p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 1, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, true, false));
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
                if (st.vampire && st.lord && !p.onGround() && !p.isFallFlying())
                    p.startFallFlying();
            }
            default -> { }
        }
    }

    static void transform(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (!st.lord) {
            if (st.blood < 20) { msg(p, "§4Sangue insuficiente pra transformar (precisa 20, tem " + st.blood + ")."); return; }
            st.blood -= 10;
            st.lord = true;
            save(p, st);
            applyForm(p, st, true);
            // Rugido B aprovado: camadas vanilla, sem áudio Mojang embutido.
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1f, 0.82f);
            p.level().playSound(null, p.blockPosition(),
                    SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.8f, 0.65f);
            msg(p, "§4§lLORDE VAMPIRO! §r§7Voo liberado (2x espaço), B plana igual elytra.");
        } else {
            st.lord = false;
            save(p, st);
            applyForm(p, st, true);
            msg(p, "§7Você voltou à forma humana.");
        }
    }

    /** Mordida Furtiva: sem rastros — dano direto sem fonte, alvo não percebe nem fica hostil. */
    static void bite(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (!p.isCrouching()) { msg(p, "§7Segure Shift mirando no alvo e aperte F."); return; }
        if (cooldown(p, "bite", 20)) return;
        LivingEntity target = aimed(p, 4.5);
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
        st.blood = clamp(st.blood + 18, 0, 100);
        gainProgress(p, st, 6);
        save(p, st);
        msg(p, "§4Mordida furtiva! §7+18 de sangue (" + st.blood + "/100), sem rastros.");
    }

    /** Sugar Sangue: dano, suga bastante, alvo percebe e fica hostil. */
    static void sugar(ServerPlayer p, St st) {
        if (!st.vampire) { msg(p, "§7Você ainda não é vampiro. Use /lorde vampiro"); return; }
        if (cooldown(p, "sugar", 30)) return;
        LivingEntity target = aimed(p, 12);
        if (target == null) { msg(p, "§7Nenhum alvo na mira (alcance 12)."); return; }
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 from = target.position().add(0, target.getBbHeight() * 0.7, 0);
        Vec3 to = p.position().add(0, 1.3, 0);
        for (int i = 0; i <= 24; i++) {
            double t = i / 24.0;
            Vec3 pos = from.lerp(to, t).add(0, Math.sin(t * Math.PI) * 0.7, 0);
            lvl.sendParticles(new DustParticleOptions(0xA3121B, 1.3f),
                    pos.x, pos.y, pos.z, 2, 0.05, 0.05, 0.05, 0);
        }
        target.hurtServer(lvl, p.damageSources().playerAttack(p), 6f);
        st.blood = clamp(st.blood + 25, 0, 100);
        gainProgress(p, st, 8);
        save(p, st);
        msg(p, "§4Sugar Sangue! §7+25 de sangue (" + st.blood + "/100).");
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
                        msg(p, "§7Teclas: F mordida, V transformar, G sugar, B planar. Voo: 2x espaço transformado.");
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
