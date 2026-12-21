package com.redfu.lorde.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;

/**
 * Partículas próprias de sangue (fabric.3), desenhadas pra ler como o
 * efeito real da prévia Blockbench v001 — não é partícula vanilla:
 * gota viajando no filete, pingo com gravidade, orbe pulsante na mão
 * e respingo achatado no chão.
 */
public class BloodParticle extends SimpleAnimatedParticle {
    public enum Kind { DROP, DRIP, ORB, SPLASH }

    private final Kind kind;
    private final float baseSize;

    public BloodParticle(ClientLevel level, double x, double y, double z,
                         double xd, double yd, double zd, SpriteSet sprites, Kind kind) {
        super(level, x, y, z, sprites, switch (kind) {
            case DROP -> 0.16F;
            case DRIP -> 0.13F;
            case ORB -> 0.34F;
            case SPLASH -> 0.30F;
        });
        this.kind = kind;
        this.baseSize = this.quadSize;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.hasPhysics = kind == Kind.DRIP;
        this.friction = kind == Kind.ORB ? 0.82F : 0.96F;
        this.gravity = switch (kind) {
            case DROP -> 0.012F;   // filete puxado: cai só um fio
            case DRIP -> 0.55F;    // pingo de verdade, com gravidade
            case ORB, SPLASH -> 0.0F;
        };
        this.lifetime = switch (kind) {
            case DROP -> 16;
            case DRIP -> 26;
            case ORB -> 10;
            case SPLASH -> 18;
        };
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) this.age / (float) this.lifetime;
        switch (kind) {
            case ORB -> {
                // Orbe vivo na mão: pulsa e gira o brilho molhado.
                this.quadSize = baseSize * (1.0F + 0.22F * (float) Math.sin(this.age * 0.9));
                this.setAlpha(0.96F);
            }
            case SPLASH -> {
                this.quadSize = baseSize * (0.7F + progress * 0.9F);
                this.setAlpha(Math.max(0.0F, 0.9F * (1.0F - progress)));
            }
            case DRIP -> {
                // Estica ao cair, igual pingo de sangue de verdade.
                this.quadSize = baseSize * (1.0F + Math.min(0.7F, progress * 0.9F));
                this.setAlpha(0.97F);
            }
            case DROP -> this.setAlpha(Math.max(0.0F, 0.97F * (1.0F - progress * progress * 0.55F)));
        }
    }
}
