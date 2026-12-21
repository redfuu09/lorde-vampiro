package com.redfu.lorde.client;

import com.redfu.lorde.LordeMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cliente: teclas configuráveis, barra de sangue, ícone da mordida, modelo do Lorde. */
public class LordeClient implements ClientModInitializer {
    static KeyMapping menuKey; // X configuravel; tela usa pra fechar
    private static final Identifier BITE_ICON =
            Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "textures/gui/mordida.png");

    /** Lê o estado sincronizado do jogador local: [vampiro, classe, sangue, progresso, lorde]. */
    static int[] state(Player p) {
        int[] out = new int[7];
        if (p == null) return out;
        String s = p.getAttachedOrElse(LordeMod.STATE, "");
        String[] parts = s.split(";");
        try {
            if (parts.length > 1) out[0] = Integer.parseInt(parts[1]);
            if (parts.length > 2) out[1] = Integer.parseInt(parts[2]);
            if (parts.length > 3) out[2] = Integer.parseInt(parts[3]);
            if (parts.length > 4) out[3] = Integer.parseInt(parts[4]);
            if (parts.length > 5) out[4] = Integer.parseInt(parts[5]);
            if (parts.length > 6) out[5] = Integer.parseInt(parts[6]);
            if (parts.length > 7) out[6] = Integer.parseInt(parts[7]);
        } catch (NumberFormatException ignored) {}
        return out;
    }

    @Override
    public void onInitializeClient() {
        // Particulas proprias de sangue (fabric.3).
        ParticleProviderRegistry.getInstance().register(LordeMod.BLOOD_DROP,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new BloodParticle(level, x, y, z, xd, yd, zd, sprites, BloodParticle.Kind.DROP));
        ParticleProviderRegistry.getInstance().register(LordeMod.BLOOD_DRIP,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new BloodParticle(level, x, y, z, xd, yd, zd, sprites, BloodParticle.Kind.DRIP));
        ParticleProviderRegistry.getInstance().register(LordeMod.BLOOD_ORB,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new BloodParticle(level, x, y, z, xd, yd, zd, sprites, BloodParticle.Kind.ORB));
        ParticleProviderRegistry.getInstance().register(LordeMod.BLOOD_SPLASH,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new BloodParticle(level, x, y, z, xd, yd, zd, sprites, BloodParticle.Kind.SPLASH));
        ClientPlayNetworking.registerGlobalReceiver(LordeMod.SugarFxPayload.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    if (payload.active()) SugarFxRenderer.start(payload.casterId(), payload.targetId());
                    else SugarFxRenderer.stop(payload.casterId());
                }));
        LevelRenderEvents.COLLECT_SUBMITS.register(context ->
                SugarFxRenderer.render(context.poseStack(), context.submitNodeCollector()));
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityTypes.PLAYER) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                        (RenderLayerParent<AvatarRenderState, PlayerModel>) renderer;
                helper.register(new LordLayer(parent));
            }
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "hud"), this::hud);

        KeyMapping.Category cat = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "lorde_vampiro"));
        KeyMapping bite = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lorde_vampiro.mordida_furtiva", 70, cat)); // F padrão
        KeyMapping transform = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lorde_vampiro.transformar", 86, cat)); // V
        KeyMapping sugar = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lorde_vampiro.sugar_sangue", 71, cat)); // G
        KeyMapping glide = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lorde_vampiro.voo", 66, cat)); // B
        KeyMapping menu = menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lorde_vampiro.menu", 88, cat)); // X status/skills/armas

        // fabric.2 (errinho do Davi: icone aparecia mas F nao mordia):
        // F e a tecla vanilla de trocar de mao e o consumeClick nao
        // chegava. Polling isDown com borda de subida resolve o conflito
        // e vale pra todas as teclas do mod.
        boolean[] down = new boolean[5];
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            KeyMapping[] keys = {bite, transform, sugar, glide, menu};
            String[] actions = {"bite", "transform", "sugar", "glide", null};
            for (int i = 0; i < keys.length; i++) {
                boolean now = keys[i].isDown();
                boolean pressed = now && !down[i];
                down[i] = now;
                if (!pressed) continue;
                if (i == 4) {
                    // Abrir aqui; fechar e da propria tela (keyPressed
                    // apos soltar), pra nao fechar no mesmo aperto.
                    if (client.gui.screen() == null) client.setScreenAndShow(new LordeScreen());
                } else if (client.gui.screen() == null) {
                    send(actions[i]);
                }
            }
        });
    }

    static void send(String action) {
        if (ClientPlayNetworking.canSend(LordeMod.ActionPayload.TYPE))
            ClientPlayNetworking.send(new LordeMod.ActionPayload(action));
    }

    private void hud(GuiGraphicsExtractor g, net.minecraft.client.DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.getDebugOverlay().showDebugScreen()) return;
        int[] st = state(mc.player);
        if (st[0] == 0) return;
        // Barra de sangue acima dos corações + classe.
        int w = 81, h = 7;
        int x = g.guiWidth() / 2 - 91;
        int y = g.guiHeight() - 39 - h - 2;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xCC1A0508);
        g.fill(x, y, x + w, y + h, 0xFF2A0A0E);
        int fill = Math.round(w * st[2] / 100f);
        long now = System.currentTimeMillis();
        for (int i = 0; i < fill; i++) { // superficie liquida ondulando (v007)
            int wave = (int) Math.round(Math.sin(now / 240.0 + i * 0.25));
            g.fill(x + i, y + 1 + wave, x + i + 1, y + h, i % 9 < 4 ? 0xFFA3121B : 0xFF8F1019);
            g.fill(x + i, y + 1 + wave, x + i + 1, y + 2 + wave, 0xFFD92632);
        }
        String label = LordeMod.CLASSES[Math.max(0, Math.min(4, st[1]))]
                + (st[4] == 1 ? " §4(Lorde)" : "") + " §c" + st[2] + "/100";
        g.text(mc.font, label, x, y - 10, 0xFFFFC9C9, true);
        // Ícone da Mordida Furtiva: Shift + mirando num alvo vivo perto.
        if (mc.player.isCrouching() && aimed(mc) != null) {
            int s = 28;
            int ix = g.guiWidth() / 2 - s / 2;
            int iy = g.guiHeight() / 2 - s - 14;
            float pulse = 0.85f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 160.0);
            int ps = Math.round(s * pulse);
            g.blit(RenderPipelines.GUI_TEXTURED, BITE_ICON,
                    g.guiWidth() / 2 - ps / 2, iy + (s - ps) / 2, 0f, 0f, ps, ps, 32, 32);
            g.text(mc.font, "F", g.guiWidth() / 2 - 2, iy + s + 2, 0xFFFFFFFF, true);
        }
    }

    private static LivingEntity aimed(Minecraft mc) {
        Player p = mc.player;
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        double range = 5.0;
        Vec3 end = eye.add(look.scale(range));
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        for (var e : mc.level.getEntities(p, box)) {
            if (e instanceof LivingEntity le && le.isAlive()
                    && le.getBoundingBox().inflate(0.35).clip(eye, end).isPresent())
                return le;
        }
        return null;
    }
}
