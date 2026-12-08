package com.googlecraft.mod.menu;

import com.googlecraft.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

public class NotebookLMMenu extends AbstractContainerMenu {
    private final BlockPos tablePos;
    private final int bookshelfCount;
    private final SimpleContainer targetContainer = new SimpleContainer(1);

    public NotebookLMMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos(), buf.readInt());
    }

    public NotebookLMMenu(int id, Inventory inv, BlockPos pos, int bookshelfCount) {
        super(ModMenus.NOTEBOOKLM_MENU.get(), id);
        this.tablePos = pos;
        this.bookshelfCount = bookshelfCount;

        // Target item slot (left side)
        this.addSlot(new Slot(targetContainer, 0, 18, 36));

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 128 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 186));
        }
    }

    public int getBookshelfCount() {
        return bookshelfCount;
    }

    public int getMaxLevelFor(Enchantment ench) {
        return Math.min(255, Math.max(1, ench.getMaxLevel()) + bookshelfCount);
    }

    public ItemStack getTargetStack() {
        return targetContainer.getItem(0);
    }

    public void applyOverEnchant(ServerPlayer player, ResourceLocation enchId) {
        ItemStack target = targetContainer.getItem(0);
        if (target.isEmpty()) {
            player.displayClientMessage(Component.literal("§c[NotebookLM] エンチャントしたいアイテムをスロットに置いてください"), true);
            return;
        }
        Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(enchId);
        if (ench == null) return;

        Map<Enchantment, Integer> current = new LinkedHashMap<>(EnchantmentHelper.getEnchantments(target));
        int currentLevel = current.getOrDefault(ench, 0);
        int maxAllowed = getMaxLevelFor(ench);
        if (currentLevel >= maxAllowed) {
            player.displayClientMessage(Component.literal("§e[NotebookLM] 上限レベル (" + maxAllowed + ") に達しています。本棚を増やしてください！"), true);
            return;
        }

        int xpCost = 1;
        if (!player.getAbilities().instabuild) {
            if (player.experienceLevel < xpCost) {
                player.displayClientMessage(Component.literal("§c[NotebookLM] 経験値レベルが足りません (必要: " + xpCost + ")"), true);
                return;
            }
            player.giveExperienceLevels(-xpCost);
        }

        // 競合チェックを一切行わず上書き付与
        current.put(ench, currentLevel + 1);
        EnchantmentHelper.setEnchantments(current, target);
        targetContainer.setChanged();
        broadcastChanges();

        player.level().playSound(null, tablePos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.clearContainer(player, targetContainer);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(tablePos.getX() + 0.5, tablePos.getY() + 0.5, tablePos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(current, 1, 37, true)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(current, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }
}
