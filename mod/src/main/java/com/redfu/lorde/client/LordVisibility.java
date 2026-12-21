package com.redfu.lorde.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Esconde o Steve inteiro na forma Lorde (modelo v004 é o corpo). */
public final class LordVisibility {
    private LordVisibility() {}

    public static void apply(AvatarRenderState state, PlayerModel model) {
        Minecraft mc = Minecraft.getInstance();
        boolean lord = false;
        if (mc.level != null && state != null) {
            Entity entity = mc.level.getEntity(state.id);
            if (entity instanceof Player player)
                lord = LordeClient.state(player)[4] == 1 && player.isAlive();
            // 1ª pessoa do próprio jogador: braço vanilla continua.
            if (entity == mc.player && mc.options.getCameraType().isFirstPerson())
                lord = false;
        }
        SugarFxRenderer.captureVanillaRightArm(state.id, model.rightArm);
        model.root().visible = true;
        // setupAnim vanilla nem sempre restaura head/hat: restaurar sempre.
        model.head.visible = !lord;
        model.hat.visible = !lord;
        for (ModelPart part : new ModelPart[]{model.body, model.jacket,
                model.rightArm, model.leftArm, model.rightSleeve,
                model.leftSleeve, model.rightLeg, model.leftLeg,
                model.rightPants, model.leftPants})
            part.visible = !lord;
    }
}
