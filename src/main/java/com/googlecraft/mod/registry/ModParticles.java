package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<SimpleParticleType> GEMINI_STAR =
            PARTICLES.register("gemini_star", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> DIGITAL_RUNE =
            PARTICLES.register("digital_rune", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> SPARK_RING =
            PARTICLES.register("spark_ring", () -> new SimpleParticleType(true));
}
