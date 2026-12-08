package com.googlecraft.mod.item;

import com.googlecraft.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoldPlayButtonItem extends ShieldItem {
    private static final long REVENUE_INTERVAL_TICKS = 2400L; // 2分ごとにGoogleウォレット1個

    public GoldPlayButtonItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            if (player.getMainHandItem() == stack || player.getOffhandItem() == stack) {
                long time = level.getGameTime();
                if (time % 20L == 0L) {
                    player.heal(100.0F);
                }
                if (time > 0L && time % REVENUE_INTERVAL_TICKS == 0L) {
                    ItemStack wallet = new ItemStack(ModItems.GOOGLE_WALLET.get());
                    if (!player.getInventory().add(wallet)) {
                        player.drop(wallet, false);
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.5F);
                    player.displayClientMessage(Component.literal("§6[YouTube収益] 広告収益が振り込まれました (+1 Google ウォレット)"), true);
                }
            }
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.GOLD_INGOT) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("盾としてガード可能 (ぶっ壊れエンド装備)").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("所持中: 1秒ごとに体力100 (ハート50個) 再生").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("おまけ: 2分ごとにGoogle ウォレットを自動入手").withStyle(ChatFormatting.GREEN));
    }
}
