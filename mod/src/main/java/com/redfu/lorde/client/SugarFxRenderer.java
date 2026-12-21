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
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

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
    private record BoneHand(Vec3 world, long atMs) {}
    private record VanillaArm(float x, float y, float z, float xRot, float yRot, float zRot, long atMs) {}
    private static final Map<Integer, Channel> ACTIVE = new ConcurrentHashMap<>();
    private static final Map<Integer, BoneHand> BONE_HAND = new ConcurrentHashMap<>();
    private static final Map<Integer, VanillaArm> VANILLA_ARM = new ConcurrentHashMap<>();

    public static boolean isActive(int casterId) { return ACTIVE.containsKey(casterId); }

    /**
     * Ancora REAL da mao direita do Lorde (fabric.8, pergunta do Davi):
     * chamado pelo PerBoneRender do osso locator "hand_right" (filho de
     * arm_right no geo). A pose recebida ja e a matriz exata do osso
     * renderizado; a origem dela e a palma. Nada de offset por yaw
     * chutado (fabric.5-7: orbe torta fora da mao, correcao repetida).
     */
    public static void captureBoneHand(int playerId, PoseStack bonePose) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = mc.gameRenderer.mainCamera().position();
        Vector3f rel = bonePose.last().pose().transformPosition(new Vector3f());
        BONE_HAND.put(playerId, new BoneHand(cam.add(rel.x, rel.y, rel.z), System.currentTimeMillis()));
    }

    /** Pose real do rightArm vanilla, capturada no setupAnim (humano/1a pessoa). */
    public static void captureVanillaRightArm(int playerId, ModelPart arm) {
        VANILLA_ARM.put(playerId, new VanillaArm(arm.x, arm.y, arm.z,
                arm.xRot, arm.yRot, arm.zRot, System.currentTimeMillis()));
    }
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
            if (hand == null) continue; // sem osso capturado: nao chutar posicao
            Vec3 chest = target.getPosition(partial)
                    .add(0, target.getBbHeight() * 0.68, 0);
            // 1a pessoa do proprio jogador: orbe/fitas menores pra nao tampar a tela.
            boolean firstPerson = caster == mc.player && mc.options.getCameraType().isFirstPerson();
            double fxScale = firstPerson ? 0.45 : 1.0;
            Vec3 orbCenter = hand.add(0, 0.22 + 0.03 * Math.sin(age * 5.0), 0);
            // fabric.11 (A3.2 esfera enrolada aprovada pelo Davi): sangue
            // opaco, pouca refletividade -- sem emissivo forte (fita tipo
            // metal na fabric.10), esfera externa unica face da frente
            // com pele equiretangular; esfera interna contraria removida
            // (aparecia atraves e chapava dois tons).
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(RIBBON),
                    (poseEntry, consumer) -> {
                        for (int r = 0; r < RIBBONS; r++)
                            ribbon(poseEntry, consumer, chest, orbCenter, cam, age, r, fade, fxScale);
                    });
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(ORB),
                    (poseEntry, consumer) -> {
                        orb(poseEntry, consumer, orbCenter, cam, (0.19 + 0.025 * Math.sin(age * 7.0)) * fxScale, fade, age * 1.8, 24, 32, 1.0);
                        for (int r = 0; r < RIBBONS; r++)
                            drops(poseEntry, consumer, chest, orbCenter, cam, age, r, fade, fxScale);
                    });
        }
    }

    // Mao DIREITA de acao (espada/picareta). Lorde em 3a pessoa: posicao
    // capturada da matriz do osso hand_right (PerBoneRender). Humano em
    // 3a pessoa: cinematica direta do rightArm real -- pivo/rotacoes
    // capturados no setupAnim, centro da mao no cubo vanilla (local
    // -1,10,0 a partir do pivo), transformacao do renderer vanilla
    // (escala 0.9375, 16px=1 bloco, y invertido). Sem captura fresca
    // retorna null e o quadro e pulado: efeito na mao nunca nasce de
    // offset chutado (trava fabric.8).
    //
    // 1a pessoa do proprio jogador (fabric.9, veredito do Davi: 3a pessoa
    // muito bem, 1a nao aparecia): a mao de 1a pessoa NAO e o braco do
    // modelo do mundo -- e o FirstPersonHandsAndItemsRenderer (26.3),
    // que so chama renderPlayerArm com a mao principal vazia e nunca
    // passa pelo setupAnim do avatar; a captura vanilla ficava velha/
    // ausente e o quadro era pulado. A mao de 1a pessoa vive em espaco
    // de camera por desenho vanilla: base do renderPlayerArm e
    // translate(0.64 direita, -0.6 baixo, -0.72 frente). Ancora aqui =
    // esse ponto puxado pra dentro/cima (0.44, -0.34, 0.80 frente) pra
    // orbe flutuar sobre a mao visivel sem tampar a tela, convertida
    // pra mundo pelos vetores reais da camera (forward/up/left).
    private static Vec3 raisedHand(Player p, boolean lord, float partial) {
        long now = System.currentTimeMillis();
        Minecraft mc = Minecraft.getInstance();
        boolean firstPerson = p == mc.player
                && mc.options.getCameraType().isFirstPerson();
        if (firstPerson) {
            var cam = mc.gameRenderer.mainCamera();
            Vec3 fwd = new Vec3(cam.forwardVector().x(), cam.forwardVector().y(), cam.forwardVector().z());
            Vec3 up = new Vec3(cam.upVector().x(), cam.upVector().y(), cam.upVector().z());
            Vec3 right = new Vec3(-cam.leftVector().x(), -cam.leftVector().y(), -cam.leftVector().z());
            return cam.position()
                    .add(right.scale(0.44))
                    .add(up.scale(-0.34))
                    .add(fwd.scale(0.80));
        }
        if (lord) {
            BoneHand bone = BONE_HAND.get(p.getId());
            return bone != null && now - bone.atMs() < 300 ? bone.world() : null;
        }
        VanillaArm arm = VANILLA_ARM.get(p.getId());
        if (arm == null || now - arm.atMs() > 300) return null;
        // Mao local no cubo do braco, rotacao ZYX igual ao ModelPart.
        double x = -1, y = 10, z = 0;
        double cx = Math.cos(arm.xRot()), sx = Math.sin(arm.xRot());
        double y1 = y * cx - z * sx, z1 = y * sx + z * cx;
        double cy = Math.cos(arm.yRot()), sy = Math.sin(arm.yRot());
        double x2 = x * cy + z1 * sy, z2 = -x * sy + z1 * cy;
        double cz = Math.cos(arm.zRot()), sz = Math.sin(arm.zRot());
        double mx = arm.x() + x2 * cz - y1 * sz;
        double my = arm.y() + x2 * sz + y1 * cz;
        double mz = arm.z() + z2;
        double s = 0.9375 / 16.0;
        double yaw = Math.toRadians(p.yBodyRot);
        Vec3 fwd = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        // Modelo: +x = esquerda do jogador, +z = costas, y pra baixo.
        return p.getPosition(partial)
                .add(right.scale(-s * mx))
                .add(0, 1.501 - s * my, 0)
                .add(fwd.scale(-s * mz));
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
        // Gota = mini-esfera com a mesma pele A3.2 (billboard com a pele
        // enrolada viraria retangulo opaco; disco antigo nao existe mais).
        for (int d = 0; d < 3; d++) {
            double u = (age * 0.55 + d / 3.0 + ribbon * 0.13) % 1.0;
            Vec3 p = curvePoint(from, to, age, ribbon, u);
            double s = (0.045 + 0.03 * u) * fxScale;
            orb(pose, consumer, p, cam, s, fade, age * 2.0 + ribbon, 10, 14, 1.35);
        }
    }

    private static void orb(PoseStack.Pose pose, VertexConsumer consumer,
                            Vec3 center, Vec3 cam, double radius, double fade, double spin,
                            int lat, int lon, double yScale) {
        Vec3 c = center.subtract(cam);
        // fabric.11: pele equiretangular A3.2 (u=longitude, v=latitude),
        // face da frente unica, escurecimento de borda + brilho pontual
        // pequeno por vertice (simulado na previa aprovada), luz nao
        // cheia pra nao ler emissivo/metal.
        int alpha = (int) (255 * fade);
        for (int i = 0; i < lat; i++) {
            double t0 = Math.PI * i / lat, t1 = Math.PI * (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                double p0 = Math.PI * 2 * j / lon + spin, p1 = Math.PI * 2 * (j + 1) / lon + spin;
                orbVertex(pose, consumer, c, radius, yScale, t0, p0, j / (float) lon, i / (float) lat, alpha);
                orbVertex(pose, consumer, c, radius, yScale, t0, p1, (j + 1) / (float) lon, i / (float) lat, alpha);
                orbVertex(pose, consumer, c, radius, yScale, t1, p1, (j + 1) / (float) lon, (i + 1) / (float) lat, alpha);
                orbVertex(pose, consumer, c, radius, yScale, t1, p0, j / (float) lon, (i + 1) / (float) lat, alpha);
            }
        }
    }

    private static void orbVertex(PoseStack.Pose pose, VertexConsumer consumer,
                                  Vec3 c, double r, double yScale, double theta, double phi,
                                  float u, float v, int alpha) {
        Vec3 n = new Vec3(Math.sin(theta) * Math.cos(phi), Math.cos(theta),
                Math.sin(theta) * Math.sin(phi));
        Vec3 p = c.add(n.x * r, n.y * r * yScale, n.z * r);
        // Camera na origem (vertices relativos a camera): visao = -p.
        Vec3 view = p.normalize().scale(-1);
        double fres = Math.abs(n.dot(view));
        double shade = 0.42 + 0.58 * Math.pow(fres, 0.7);
        Vec3 half = view.add(0, 0.55, 0).normalize();
        double spec = Math.pow(Math.max(0, n.dot(half)), 24) * 0.32;
        int red = clamp255((shade + spec) * 255);
        int green = clamp255((shade + spec * 0.55) * 255);
        consumer.addVertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .setColor(red, green, green, Math.max(0, Math.min(255, alpha)))
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xB000B0)
                .setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
    }

    private static int clamp255(double x) {
        return Math.max(0, Math.min(255, (int) x));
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
                .setLight(0xB000B0)
                .setNormal(pose, 0f, 1f, 0f);
    }
}
