package com.googlecraft.mod.client;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.entity.GeminiSparkBeamEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GeminiSparkBeamRenderer extends EntityRenderer<GeminiSparkBeamEntity> {
    private static final ResourceLocation BEAM_TEX =
            new ResourceLocation(GoogleCraftMod.MOD_ID, "textures/entity/gemini_spark_beam.png");

    private static final float[][] RAINBOW = new float[][] {
            {0.26F, 0.56F, 1.00F}, // Google Blue
            {0.18F, 0.85F, 1.00F}, // Gemini Cyan
            {0.68F, 0.34F, 1.00F}, // Gemini Purple
            {1.00F, 0.38F, 0.78F}, // Spark Pink
            {1.00F, 0.32F, 0.28F}, // Google Red
            {1.00F, 0.82F, 0.16F}, // Google Yellow
            {0.24F, 0.84F, 0.46F}  // Google Green
    };

    public GeminiSparkBeamRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(GeminiSparkBeamEntity entity) {
        return BEAM_TEX;
    }

    @Override
    public void render(GeminiSparkBeamEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int charge = entity.getChargeTicks();
        int fire = entity.getFireTicks();
        if (charge <= 0 && fire <= 0) return;

        Vec3 dir = entity.getBeamDir();
        float length = entity.getBeamLength();
        float scale = entity.getBeamScale();
        float time = entity.tickCount + partialTick;

        poseStack.pushPose();
        // +Y軸（ビームの伸びる方向）をdirベクトルへ回転
        Vector3f target = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).normalize();
        Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), target);
        poseStack.mulPose(rot);

        if (charge > 0) {
            float prog = 1.0F - (float) charge / (float) entity.getMaxCharge();
            // 細身の照準レーザーライン
            VertexConsumer aimVc = buffer.getBuffer(RenderType.beaconBeam(BEAM_TEX, true));
            renderCylinder(poseStack, aimVc, 0.045F * scale, length, 8, -time * 0.12F,
                    0.35F, 0.85F, 1.00F, 0.45F + 0.35F * prog, false, 0.0F);

            // 発射口で回転する3重エネルギーリング
            for (int r = 0; r < 3; r++) {
                float yOff = (0.6F + r * 0.75F) * scale;
                float ringRad = (0.95F + r * 0.65F) * scale * (1.25F - 0.35F * prog);
                float[] col = RAINBOW[(r * 2 + entity.tickCount / 4) % RAINBOW.length];
                renderRingDisc(poseStack, aimVc, yOff, ringRad * 0.65F, ringRad, 16,
                        time * (r % 2 == 0 ? 0.14F : -0.14F), col[0], col[1], col[2], 0.75F);
            }
        } else {
            // Master Spark 発射！ 立ち上がりと収束が滑らかな極太3層ビーム＋虹色リング
            int maxFire = entity.getMaxFire();
            float elapsed = maxFire - fire + partialTick;
            float rampIn = Mth.clamp(elapsed / 4.0F, 0.15F, 1.0F);
            float rampOut = Mth.clamp((fire - partialTick) / 5.0F, 0.0F, 1.0F);
            float widthFactor = Math.min(rampIn, rampOut);

            // Layer 1: 純白〜シアンの超高輝度コア（不透明寄り）
            VertexConsumer coreVc = buffer.getBuffer(RenderType.beaconBeam(BEAM_TEX, false));
            renderCylinder(poseStack, coreVc, 0.62F * scale * widthFactor, length, 12,
                    -time * 0.28F, 0.94F, 0.99F, 1.00F, 0.98F, false, 0.0F);

            // Layer 2: 中間レインボーオーラ（半透明・高速回転）
            VertexConsumer auraVc = buffer.getBuffer(RenderType.beaconBeam(BEAM_TEX, true));
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY(time * 0.18F));
            renderCylinder(poseStack, auraVc, 1.32F * scale * widthFactor, length, 12,
                    -time * 0.36F, 1.0F, 1.0F, 1.0F, 0.56F, true, time * 0.12F);
            poseStack.popPose();

            // Layer 3: 外周の極太マスタースパーク虹色シェル（半透明・逆回転）
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY(-time * 0.12F));
            renderCylinder(poseStack, auraVc, 2.25F * scale * widthFactor, length, 12,
                    -time * 0.48F, 1.0F, 1.0F, 1.0F, 0.30F, true, -time * 0.16F);
            poseStack.popPose();

            // Layer 4: ビームに沿って駆け抜ける3D虹色衝撃波リング
            for (int r = 0; r < 4; r++) {
                float dist = ((time * 1.8F + r * (length / 4.0F)) % length);
                float ringRad = (2.45F + 0.45F * Mth.sin(time * 0.3F + r)) * scale * widthFactor;
                float[] col = RAINBOW[(r * 2 + entity.tickCount / 3) % RAINBOW.length];
                renderRingDisc(poseStack, auraVc, dist, ringRad * 0.72F, ringRad, 16,
                        time * 0.2F, col[0], col[1], col[2], 0.65F);
            }
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private void renderCylinder(PoseStack poseStack, VertexConsumer vc, float radius, float length,
                                int sides, float vScroll, float r, float g, float b, float a,
                                boolean rainbow, float rainbowShift) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();

        int segs = 12;
        float segLen = length / segs;

        for (int s = 0; s < segs; s++) {
            float y0 = s * segLen;
            float y1 = (s + 1) * segLen;
            float v0 = vScroll + s * 0.5F;
            float v1 = vScroll + (s + 1) * 0.5F;

            for (int i = 0; i < sides; i++) {
                float a0 = (float) (Math.PI * 2.0 * i / sides);
                float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);

                float x0 = Mth.cos(a0) * radius;
                float z0 = Mth.sin(a0) * radius;
                float x1 = Mth.cos(a1) * radius;
                float z1 = Mth.sin(a1) * radius;

                float u0 = (float) i / sides;
                float u1 = (float) (i + 1) / sides;

                float cr = r, cg = g, cb = b;
                if (rainbow) {
                    float hue = (u0 + s * 0.08F + rainbowShift) % 1.0F;
                    if (hue < 0) hue += 1.0F;
                    int idx = (int) (hue * RAINBOW.length) % RAINBOW.length;
                    int next = (idx + 1) % RAINBOW.length;
                    float frac = (hue * RAINBOW.length) - (int) (hue * RAINBOW.length);
                    cr = Mth.lerp(frac, RAINBOW[idx][0], RAINBOW[next][0]);
                    cg = Mth.lerp(frac, RAINBOW[idx][1], RAINBOW[next][1]);
                    cb = Mth.lerp(frac, RAINBOW[idx][2], RAINBOW[next][2]);
                }

                float nx = Mth.cos((a0 + a1) * 0.5F);
                float nz = Mth.sin((a0 + a1) * 0.5F);

                vc.vertex(mat, x0, y0, z0).color(cr, cg, cb, a).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, nx, 0.0F, nz).endVertex();
                vc.vertex(mat, x1, y0, z1).color(cr, cg, cb, a).uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, nx, 0.0F, nz).endVertex();
                vc.vertex(mat, x1, y1, z1).color(cr, cg, cb, a).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, nx, 0.0F, nz).endVertex();
                vc.vertex(mat, x0, y1, z0).color(cr, cg, cb, a).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, nx, 0.0F, nz).endVertex();
            }
        }
    }

    private void renderRingDisc(PoseStack poseStack, VertexConsumer vc, float y, float innerR, float outerR,
                                int sides, float angleOffset, float r, float g, float b, float a) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();

        for (int i = 0; i < sides; i++) {
            float a0 = angleOffset + (float) (Math.PI * 2.0 * i / sides);
            float a1 = angleOffset + (float) (Math.PI * 2.0 * (i + 1) / sides);

            float ix0 = Mth.cos(a0) * innerR, iz0 = Mth.sin(a0) * innerR;
            float ox0 = Mth.cos(a0) * outerR, oz0 = Mth.sin(a0) * outerR;
            float ix1 = Mth.cos(a1) * innerR, iz1 = Mth.sin(a1) * innerR;
            float ox1 = Mth.cos(a1) * outerR, oz1 = Mth.sin(a1) * outerR;

            float u0 = (float) i / sides;
            float u1 = (float) (i + 1) / sides;

            // 両面描画（上向き・下向きどちらから見てもリングが消えない）
            vc.vertex(mat, ix0, y, iz0).color(r, g, b, a).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, 1, 0).endVertex();
            vc.vertex(mat, ox0, y, oz0).color(r, g, b, a).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, 1, 0).endVertex();
            vc.vertex(mat, ox1, y, oz1).color(r, g, b, a).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, 1, 0).endVertex();
            vc.vertex(mat, ix1, y, iz1).color(r, g, b, a).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, 1, 0).endVertex();

            vc.vertex(mat, ix1, y, iz1).color(r, g, b, a).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, -1, 0).endVertex();
            vc.vertex(mat, ox1, y, oz1).color(r, g, b, a).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, -1, 0).endVertex();
            vc.vertex(mat, ox0, y, oz0).color(r, g, b, a).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, -1, 0).endVertex();
            vc.vertex(mat, ix0, y, iz0).color(r, g, b, a).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(norm, 0, -1, 0).endVertex();
        }
    }
}
