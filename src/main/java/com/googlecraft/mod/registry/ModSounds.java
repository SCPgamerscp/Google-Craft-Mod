package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<SoundEvent> GEMINI_BOSS_BGM = SOUNDS.register(
            "music.gemini_boss",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(GoogleCraftMod.MOD_ID, "music.gemini_boss"))
    );
}
