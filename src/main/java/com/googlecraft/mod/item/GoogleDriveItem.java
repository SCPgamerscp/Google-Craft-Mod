package com.googlecraft.mod.item;

import com.googlecraft.mod.menu.GoogleDriveMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoogleDriveItem extends Item {
    public static final int TOTAL_PAGES = 15;
    public static final int SLOTS_PER_PAGE = 27;

    public GoogleDriveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            int slotIndex = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40;
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                            (id, inv, p) -> new GoogleDriveMenu(id, inv, slotIndex, 0),
                            Component.translatable("item.googlecraft.google_drive")
                    ),
                    buf -> {
                        buf.writeInt(slotIndex);
                        buf.writeInt(0);
                    }
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("シュルカーボックス上位互換 (15ページ / 405スロット)").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("右クリックで手持ちから直接開く").withStyle(ChatFormatting.GRAY));
    }
}
