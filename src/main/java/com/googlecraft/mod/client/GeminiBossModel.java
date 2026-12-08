package com.googlecraft.mod.client;

import com.googlecraft.mod.entity.GeminiBossEntity;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.data.EntityModelData;

public class GeminiBossModel extends SimpleGeoModel<GeminiBossEntity> {
    public GeminiBossModel() {
        super("gemini_boss");
    }

    @Override
    public void setCustomAnimations(GeminiBossEntity animatable, long instanceId, AnimationState<GeminiBossEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                // += ではなく絶対値で設定し、角度をクランプして頭が縦にグルグル回転するバグを防止
                float pitch = Mth.clamp(entityData.headPitch(), -35.0F, 35.0F);
                float yaw = Mth.clamp(entityData.netHeadYaw(), -45.0F, 45.0F);
                head.setRotX(pitch * Mth.DEG_TO_RAD);
                head.setRotY(yaw * Mth.DEG_TO_RAD);
            }
        }
    }
}
