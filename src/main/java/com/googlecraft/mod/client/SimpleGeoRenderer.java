package com.googlecraft.mod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SimpleGeoRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    public SimpleGeoRenderer(EntityRendererProvider.Context ctx, String name, float shadowRadius) {
        super(ctx, new SimpleGeoModel<>(name));
        this.shadowRadius = shadowRadius;
    }
}
