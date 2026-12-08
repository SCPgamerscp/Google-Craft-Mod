package com.googlecraft.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoogleWalletItem extends Item {
    public GoogleWalletItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("エメラルドブロック9個分 (エメラルド81個)").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("Google Craft Mod の共通強化・決済アイテム").withStyle(ChatFormatting.GRAY));
    }
}
