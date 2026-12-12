package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.effect.AttackMultiplierEffect;
import com.googlecraft.mod.effect.SimpleDebuffEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<MobEffect> REWIND = MOB_EFFECTS.register(
            "rewind", () -> new SimpleDebuffEffect(MobEffectCategory.HARMFUL, 0xEA4335)
    );
    public static final RegistryObject<MobEffect> NO_PERMISSION = MOB_EFFECTS.register(
            "no_permission", () -> new SimpleDebuffEffect(MobEffectCategory.HARMFUL, 0x4285F4)
    );
    public static final RegistryObject<MobEffect> STORAGE_FULL = MOB_EFFECTS.register(
            "storage_full", () -> new SimpleDebuffEffect(MobEffectCategory.HARMFUL, 0xFBBC05)
    );
    public static final RegistryObject<MobEffect> INFO_OVERFLOW = MOB_EFFECTS.register(
            "info_overflow", () -> new SimpleDebuffEffect(MobEffectCategory.HARMFUL, 0x9334E6)
    );
    public static final RegistryObject<MobEffect> TIME_PAUSE = MOB_EFFECTS.register(
            "time_pause", () -> new SimpleDebuffEffect(MobEffectCategory.HARMFUL, 0x24C1E0)
    );
    public static final RegistryObject<MobEffect> ATTACK_MULTIPLIER = MOB_EFFECTS.register(
            "attack_multiplier", AttackMultiplierEffect::new
    );
}
