package com.redfu.lorde.mixin;

import com.redfu.lorde.client.LordVisibility;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * fabric.4 (print do Davi): na forma Lorde o Steve vazava por baixo do
 * modelo simplificado v004 (testa/braços aparecendo). Hook no fim do
 * setupAnim porque o render diferido chama setupAnim de novo ao
 * desenhar — mexer em visible fora daqui seria resetado (lição do
 * Simbionte fabric.36/51). Raiz visível: pose viva segue existindo.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL"))
    private void lorde$hideSteveWhenLord(AvatarRenderState state, CallbackInfo ci) {
        LordVisibility.apply(state, (PlayerModel) (Object) this);
    }
}
