package com.googlecraft.mod.client;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class SimpleGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    private final ResourceLocation modelRes;
    private final ResourceLocation textureRes;
    private final ResourceLocation animationRes;

    public SimpleGeoModel(String name) {
        this.modelRes = new ResourceLocation(GoogleCraftMod.MOD_ID, "geo/" + name + ".geo.json");
        this.textureRes = new ResourceLocation(GoogleCraftMod.MOD_ID, "textures/entity/" + name + ".png");
        this.animationRes = new ResourceLocation(GoogleCraftMod.MOD_ID, "animations/" + name + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return modelRes;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return textureRes;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animationRes;
    }
}
