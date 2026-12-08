package com.googlecraft.mod.client;

import com.googlecraft.mod.entity.ColorfulKnifeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ColorfulKnifeRenderer extends EntityRenderer<ColorfulKnifeEntity> {
    private static final ResourceLocation WHITE_TEX = new ResourceLocation("minecraft", "textures/misc/white.png");

    public ColorfulKnifeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(ColorfulKnifeEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        Vector3f rgb = entity.getRgb();
        int r = (int) (rgb.x * 255);
        int g = (int) (rgb.y * 255);
        int b = (int) (rgb.z * 255);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m4 = pose.pose();
        Matrix3f m3 = pose.normal();

        vc.vertex(m4, 0.0F, 0.38F, 0.0F).color(255, 255, 255, 255).uv(0.5F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
        vc.vertex(m4, -0.15F, 0.0F, 0.0F).color(r, g, b, 255).uv(0.0F, 0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
        vc.vertex(m4, 0.0F, -0.38F, 0.0F).color(r, g, b, 255).uv(0.5F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
        vc.vertex(m4, 0.15F, 0.0F, 0.0F).color(r, g, b, 255).uv(1.0F, 0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ColorfulKnifeEntity entity) {
        return WHITE_TEX;
    }
}
