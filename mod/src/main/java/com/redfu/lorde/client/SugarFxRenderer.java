package com.redfu.lorde.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.redfu.lorde.LordeMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fatia 1 (fabric.5): biblioteca minima de efeitos — 5 fitas finas em
 * espiral desenhadas por vertice (vermelho vivo brilhante, magico, menos
 * gore; eco aprovado pelo Davi em 2026-12-21 a partir das referencias
 * Pinterest ref03/ref08), gotas viajando nas curvas e orbe geometrica
 * sobre a mao levantada. Sem PNG grande como efeito principal: a textura
 * e so o veio/brilho da fita. Servidor manda evento pequeno
 * (SugarFxPayload); cliente desenha a cada quadro.
 */
public final class SugarFxRenderer {
    private SugarFxRenderer() {}

    private record Channel(int targetId, long startMs) {}
    private static final Map<Integer, Channel> ACTIVE = new ConcurrentHashMap<>();
    private static final long DURATION_MS = 2600;
    private static final Identifier RIBBON = Identifier.fromNamespaceAndPath(
            LordeMod.MOD_ID, "textures/entity/blood_ribbon.png");
    private static final Identifier ORB = Identifier.fromNamespaceAndPath(
            LordeMod.MOD_ID, "textures/entity/blood_orb_fx.png");
    private static final int SEGMENTS = 28;
    private static final int RIBBONS = 5;

    public static void start(int casterId, int targetId) {
        ACTIVE.put(casterId, new Channel(targetId, System.currentTimeMillis()));
    }

    public static void stop(int casterId) {
        ACTIVE.remove(casterId);
    }

    /** Chamado em LevelRenderEvents.COLLECT_SUBMITS: vertices relativos a camera. */
    public static void render(PoseStack pose, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ACTIVE.isEmpty()) return;
        Vec3 cam = mc.gameRenderer.mainCamera().position();
        long now = System.currentTimeMillis();
        ACTIVE.entrySet().removeIf(e -> now - e.getValue().startMs() > DURATION_MS);
        for (var entry : ACTIVE.entrySet()) {
            Entity casterE = mc.level.getEntity(entry.getKey());
            Entity targetE = mc.level.getEntity(entry.getValue().targetId());
            if (!(casterE instanceof Player caster) || !(targetE instanceof LivingEntity target)
                    || !caster.isAlive() || !target.isAlive()) continue;
            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            double age = (now - entry.getValue().startMs()) / 1000.0;
            double fade = Math.min(1.0, age / 0.25)
                    * Math.min(1.0, Math.max(0.0, (DURATION_MS / 1000.0 - age) / 0.35));
            if (fade <= 0.01) continue;
            boolean lord = LordeClient.state(caster)[4] == 1;
            Vec3 hand = raisedHand(caster, lord, partial);
            Vec3 chest = target.getPosition(partial)
                    .add(0, target.getBbHeight() * 0.68, 0);
            // 1a pessoa do proprio jogador: orbe/fitas menores pra nao tampar a tela.
            boolean firstPerson = caster == mc.player && mc.options.getCameraType().isFirstPerson();
            double fxScale = firstPerson ? 0.45 : 1.0;
            Vec3 orbCenter = hand.add(0, 0.22 + 0.03 * Math.sin(age * 5.0), 0);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(RIBBON),
                    (poseEntry, consumer) -> {
                        for (int r = 0; r < RIBBONS; r++)
                            ribbon(poseEntry, consumer, chest, orbCenter, cam, age, r, fade, fxScale);
                    });
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(ORB),
                    (poseEntry, consumer) -> {
                        orb(poseEntry, consumer, orbCenter, cam, (0.19 + 0.025 * Math.sin(age * 7.0)) * fxScale, fade, age * 1.8);
                        orb(poseEntry, consumer, orbCenter, cam, (0.10 + 0.015 * Math.sin(age * 9.0 + 1.0)) * fxScale, fade, -age * 2.6);
                        for (int r = 0; r < RIBBONS; r++)
                            drops(poseEntry, consumer, chest, orbCenter, cam, age, r, fade, fxScale);
                    });
        }
    }

    // Mao DIREITA de acao (espada/picareta), levantada a frente com a
    // palma pra cima; orbe flutua logo acima dela (ref03). Ancorado no
    // yaw do corpo pra acompanhar o braco animado, nao o olhar.
    private static Vec3 raisedHand(Player p, boolean lord, float partial) {
        double yaw = Math.toRadians(p.yBodyRot);
        Vec3 fwd = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        return p.getPosition(partial).add(0, lord ? 1.62 : 1.48, 0)
                .add(fwd.scale(lord ? 0.64 : 0.52))
                .add(right.scale(lord ? 0.40 : 0.35));
    }

    /** Ponto da curva em espiral: eixo peito->orbe + giro ao redor do eixo. */
    private static Vec3 curvePoint(Vec3 from, Vec3 to, double age, int ribbon, double u) {
        Vec3 axis = to.subtract(from);
        Vec3 dir = axis.normalize();
        Vec3 ref = Math.abs(dir.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 n1 = dir.cross(ref).normalize();
        Vec3 n2 = dir.cross(n1).normalize();
        double phase = ribbon * (Math.PI * 2 / RIBBONS) + age * 6.5 - u * 5.2;
        double radius = Math.sin(Math.PI * u) * 0.34;
        Vec3 base = from.lerp(to, u).add(0, Math.sin(Math.PI * u) * 0.28, 0);
        return base.add(n1.scale(Math.cos(phase) * radius))
                .add(n2.scale(Math.sin(phase) * radius));
    }

    private static void ribbon(PoseStack.Pose pose, VertexConsumer consumer,
                               Vec3 from, Vec3 to, Vec3 cam, double age, int ribbon, double fade, double fxScale) {
        Vec3 prev = null, prevSide = null;
        double prevU = 0;
        for (int i = 0; i <= SEGMENTS; i++) {
            double u = i / (double) SEGMENTS;
            Vec3 p = curvePoint(from, to, age, ribbon, u);
            Vec3 tangent = curvePoint(from, to, age, ribbon, Math.min(1, u + 0.02))
                    .subtract(curvePoint(from, to, age, ribbon, Math.max(0, u - 0.02)));
            Vec3 toCam = cam.subtract(p);
            Vec3 side = tangent.cross(toCam);
            if (side.lengthSqr() < 1.0e-8) side = new Vec3(0, 1, 0);
            side = side.normalize();
            double width = 0.085 * fxScale * Math.sin(Math.PI * Math.min(1, 0.08 + u * 0.92))
                    * (0.75 + 0.25 * Math.sin(age * 9 + ribbon + u * 12));
            Vec3 cur = p.subtract(cam);
            Vec3 curSide = side.scale(width);
            if (prev != null) {
                int alpha = (int) (235 * fade);
                quad(pose, consumer, prev.subtract(prevSide), prev.add(prevSide),
                        cur.add(curSide), cur.subtract(curSide),
                        (float) (prevU * 3 - age * 2.2), (float) (u * 3 - age * 2.2), alpha);
            }
            prev = cur; prevSide = curSide; prevU = u;
        }
    }

    private static void drops(PoseStack.Pose pose, VertexConsumer consumer,
                              Vec3 from, Vec3 to, Vec3 cam, double age, int ribbon, double fade, double fxScale) {
        for (int d = 0; d < 3; d++) {
            double u = (age * 0.55 + d / 3.0 + ribbon * 0.13) % 1.0;
            Vec3 p = curvePoint(from, to, age, ribbon, u).subtract(cam);
            double s = (0.045 + 0.03 * u) * fxScale;
            // Gota billboard: quad virado pra camera (eixos da camera via posicao).
            Vec3 up = new Vec3(0, 1, 0);
            Vec3 right = up.cross(p.normalize());
            if (right.lengthSqr() < 1.0e-8) right = new Vec3(1, 0, 0);
            right = right.normalize().scale(s);
            Vec3 upS = up.scale(s * 1.35);
            int alpha = (int) (240 * fade);
            quadUv(pose, consumer, p.subtract(right).subtract(upS), p.add(right).subtract(upS),
                    p.add(right).add(upS), p.subtract(right).add(upS), 0, 0, 1, 1, alpha);
        }
    }

    private static void orb(PoseStack.Pose pose, VertexConsumer consumer,
                            Vec3 center, Vec3 cam, double radius, double fade, double spin) {
        Vec3 c = center.subtract(cam);
        int lat = 10, lon = 14;
        int alpha = (int) (245 * fade);
        for (int i = 0; i < lat; i++) {
            double t0 = Math.PI * i / lat, t1 = Math.PI * (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                double p0 = Math.PI * 2 * j / lon + spin, p1 = Math.PI * 2 * (j + 1) / lon + spin;
                quadUv(pose, consumer,
                        sphere(c, radius, t0, p0), sphere(c, radius, t0, p1),
                        sphere(c, radius, t1, p1), sphere(c, radius, t1, p0),
                        j / (float) lon, i / (float) lat,
                        (j + 1) / (float) lon, (i + 1) / (float) lat, alpha);
            }
        }
    }

    private static Vec3 sphere(Vec3 c, double r, double theta, double phi) {
        return c.add(r * Math.sin(theta) * Math.cos(phi), r * Math.cos(theta),
                r * Math.sin(theta) * Math.sin(phi));
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer,
                             Vec3 a, Vec3 b, Vec3 c, Vec3 d, float u0, float u1, int alpha) {
        quadUv(pose, consumer, a, b, c, d, u0, 0, u1, 1, alpha);
    }

    /** Quad dupla face (fita legivel dos dois lados), vermelho vivo magico. */
    private static void quadUv(PoseStack.Pose pose, VertexConsumer consumer,
                               Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                               float u0, float v0, float u1, float v1, int alpha) {
        vertex(pose, consumer, a, u0, v0, alpha);
        vertex(pose, consumer, b, u0, v1, alpha);
        vertex(pose, consumer, c, u1, v1, alpha);
        vertex(pose, consumer, d, u1, v0, alpha);
        vertex(pose, consumer, d, u1, v0, alpha);
        vertex(pose, consumer, c, u1, v1, alpha);
        vertex(pose, consumer, b, u0, v1, alpha);
        vertex(pose, consumer, a, u0, v0, alpha);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer,
                               Vec3 p, float u, float v, int alpha) {
        consumer.addVertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .setColor(255, 255, 255, Math.max(0, Math.min(255, alpha)))
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, 0f, 1f, 0f);
    }
}
