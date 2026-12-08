package com.googlecraft.mod.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;

public class DigitalSparkParticle extends TextureSheetParticle {
    private static final float[][] GOOGLE_PALETTE = new float[][] {
            {0.22F, 0.78F, 1.00F}, // Gemini Cyan
            {0.26F, 0.52F, 0.98F}, // Google Blue
            {0.96F, 0.30F, 0.28F}, // Google Red
            {1.00F, 0.80F, 0.12F}, // Google Yellow
            {0.22F, 0.82F, 0.44F}, // Google Green
            {0.72F, 0.34F, 1.00F}, // Gemini Purple
            {1.00F, 0.42F, 0.82F}  // Spark Pink
    };

    private final float spinSpeed;
    private final float baseSize;
    private final boolean expandOnEnd;

    protected DigitalSparkParticle(ClientLevel level, double x, double y, double z,
                                   double xd, double yd, double zd,
                                   SpriteSet sprites, float baseSize, int lifetime, boolean expandOnEnd, boolean rainbow) {
        super(level, x, y, z, xd, yd, zd);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.baseSize = baseSize;
        this.quadSize = baseSize;
        this.lifetime = lifetime;
        this.expandOnEnd = expandOnEnd;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.spinSpeed = (this.random.nextFloat() - 0.5F) * 0.22F;
        this.roll = this.random.nextFloat() * ((float) Math.PI * 2.0F);
        this.oRoll = this.roll;

        float[] col = rainbow
                ? GOOGLE_PALETTE[this.random.nextInt(GOOGLE_PALETTE.length)]
                : GOOGLE_PALETTE[this.random.nextInt(3) == 0 ? 0 : (this.random.nextBoolean() ? 1 : 5)];
        this.setColor(col[0], col[1], col[2]);
        this.setAlpha(0.95F);
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.94D;
        this.yd *= 0.94D;
        this.zd *= 0.94D;
        this.roll += this.spinSpeed;

        float progress = (float) this.age / (float) this.lifetime;
        if (expandOnEnd) {
            this.quadSize = this.baseSize * (0.75F + progress * 0.85F);
            this.alpha = Math.max(0.05F, 1.0F - progress * progress);
        } else {
            this.quadSize = this.baseSize * (1.0F - progress * 0.55F);
            this.alpha = Math.max(0.05F, 1.0F - progress);
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    public static class StarProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public StarProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new DigitalSparkParticle(level, x, y, z, xd, yd, zd, sprites, 0.24F, 18 + level.random.nextInt(10), false, true);
        }
    }

    public static class RuneProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public RuneProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new DigitalSparkParticle(level, x, y, z, xd, yd, zd, sprites, 0.28F, 22 + level.random.nextInt(10), false, false);
        }
    }

    public static class SparkRingProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public SparkRingProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new DigitalSparkParticle(level, x, y, z, xd, yd, zd, sprites, 0.52F, 12 + level.random.nextInt(6), true, true);
        }
    }
}
