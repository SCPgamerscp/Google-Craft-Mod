package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GOOGLE_CRAFT_TAB = CREATIVE_MODE_TABS.register(
            "googlecraft_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.googlecraft_tab"))
                    .icon(() -> new ItemStack(ModItems.GOOGLE_WALLET.get()))
                    .displayItems((params, output) -> {
                        ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get()));
                        ModPotions.POTIONS.getEntries().forEach(entry ->
                                output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), entry.get()))
                        );
                    })
                    .build()
    );
}
