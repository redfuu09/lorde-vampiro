package com.redfu.lorde.client;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.InstancedAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redfu.lorde.LordeMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Modelo simplificado v004 aprovado pelo Davi como forma Lorde, via GeckoLib,
 * animação de surgir rugindo tocando uma vez e segurando a pose final; locomoção no espírito
 * vanilla (balanço de braços/pernas pelo andar) até o Davi pedir animações
 * próprias. Steve escondido na forma Lorde (LordVisibility); surgir rugindo uma vez, depois idle.
 */
public class LordLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Map<UUID, Anim> ANIMS = new HashMap<>();
    private static Renderer renderer;

    static final class Anim implements GeoAnimatable {
        private final AnimatableInstanceCache cache = new InstancedAnimatableInstanceCache(this);
        float age; boolean moving; boolean sugar;
        float lordSince = -1f; // fabric.4: clip de surgir nao fica travado
        @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>("main", 3, test -> {
                // Sugar Sangue: mao DIREITA de acao levantada, palma pra cima (ref03).
                if (sugar) return test.setAndContinue(
                        RawAnimation.begin().thenLoop("sugar_sangue"));
                // Surgir rugindo uma vez (~3,2s) e cair no idle; antes o
                // thenPlayAndHold segurava a pose de rugido pra sempre
                // (print do Davi: modelo todo errado fora do corpo).
                if (lordSince >= 0 && age - lordSince < 64f)
                    return test.setAndContinue(
                            RawAnimation.begin().thenPlay("transformacao"));
                return test.setAndContinue(
                        RawAnimation.begin().thenLoop("idle"));
            }));
        }
        @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    }

    private static GeoModel<Anim> model() {
        return new GeoModel<>() {
            @Override public Identifier getModelResource(GeoRenderState s) {
                return Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "lorde_vampiro");
            }
            @Override public Identifier getTextureResource(GeoRenderState s) {
                return Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "textures/entity/lorde_vampiro.png");
            }
            @Override public Identifier getAnimationResource(Anim a) {
                return Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, "lorde_vampiro");
            }
        };
    }

    private static class Renderer extends GeoObjectRenderer<Anim, Player, GeoRenderState> {
        private Player currentPlayer;
        Renderer() { super(model()); }
        // fabric.8: captura da palma real. Registro em preApplyRenderLayers
        // (caminho provado do Simbionte fabric.39: dentro do BoneUpdater a
        // tarefa nunca e submetida). A pose da tarefa e a matriz exata do
        // osso hand_right renderizado, com clip/idle/balanco aplicados.
        @Override public void preApplyRenderLayers(RenderPassInfo<GeoRenderState> info,
                                                   SubmitNodeCollector collector) {
            super.preApplyRenderLayers(info, collector);
            Player player = currentPlayer;
            if (player == null || !SugarFxRenderer.isActive(player.getId())) return;
            info.model().getBone("hand_right").ifPresent(bone ->
                    info.addPerBoneRender(bone, (pass, handBone, boneCollector) ->
                            SugarFxRenderer.captureBoneHand(player.getId(), pass.poseStack())));
        }
        @Override public void adjustRenderPose(RenderPassInfo<GeoRenderState> info) {
            PoseStack pose = info.poseStack();
            pose.translate(0f, 1.501f, 0f);
            pose.scale(-1f, -1f, 1f);
            float inv = 1f / 0.9375f;
            pose.scale(inv, inv, inv);
            pose.scale(0.82f, 0.82f, 0.82f); // simplificado v004 ~38.7px, um pouco maior que Steve
        }
        @Override public void addRenderData(Anim animatable, Player player,
                                            GeoRenderState state, float partialTick) {
            state.addGeckolibData(DataTickets.TICK, (double) animatable.age);
            state.addGeckolibData(DataTickets.IS_MOVING, animatable.moving);
            state.addGeckolibData(DataTickets.VELOCITY, player.getDeltaMovement());
        }
    }

    public LordLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || state.isInvisible || state.isSpectator) return;
        Entity entity = mc.level.getEntity(state.id);
        if (!(entity instanceof Player player) || !player.isAlive()) return;
        if (player == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        int[] st = LordeClient.state(player);
        if (st[0] == 0 || st[4] == 0) {
            ANIMS.remove(player.getUUID());
            return;
        }
        Anim anim = ANIMS.computeIfAbsent(player.getUUID(), u -> new Anim());
        anim.age = state.ageInTicks;
        if (anim.lordSince < 0) anim.lordSince = state.ageInTicks;
        anim.moving = state.walkAnimationSpeed > 0.05f;
        anim.sugar = st.length > 6 && st[6] == 1;
        float swing = anim.moving
                ? (float) Math.sin(state.walkAnimationPos * 0.9f)
                  * Math.min(0.7f, state.walkAnimationSpeed) : 0f;
        if (renderer == null) renderer = new Renderer();
        renderer.currentPlayer = player;
        CameraRenderState camera = new CameraRenderState();
        mc.gameRenderer.mainCamera().extractRenderState(camera, mc.getDeltaTracker());
        float partialTick = state.ageInTicks - (float) Math.floor(state.ageInTicks);
        pose.pushPose();
        renderer.performRenderPass(anim, player, pose, collector, camera, light, partialTick,
                (info, snapshots) -> {
                    // Balanço vanilla de andar por cima da pose final do clip.
                    if (swing != 0f && !anim.sugar) {
                        snapshots.ifPresent("arm_left", s -> s.setRotation(s.getRotX() + swing, s.getRotY(), s.getRotZ()));
                        snapshots.ifPresent("arm_right", s -> s.setRotation(s.getRotX() - swing, s.getRotY(), s.getRotZ()));
                        snapshots.ifPresent("leg_left", s -> s.setRotation(s.getRotX() - swing, s.getRotY(), s.getRotZ()));
                        snapshots.ifPresent("leg_right", s -> s.setRotation(s.getRotX() + swing, s.getRotY(), s.getRotZ()));
                    }
                });
        pose.popPose();
    }
}
