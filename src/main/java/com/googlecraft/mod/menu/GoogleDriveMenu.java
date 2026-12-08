package com.googlecraft.mod.menu;

import com.googlecraft.mod.item.GoogleDriveItem;
import com.googlecraft.mod.registry.ModItems;
import com.googlecraft.mod.registry.ModMenus;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GoogleDriveMenu extends AbstractContainerMenu {
    private final Player player;
    private final int driveSlotIndex;
    private int currentPage;
    private final SimpleContainer pageContainer;

    public GoogleDriveMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readInt(), buf.readInt());
    }

    public GoogleDriveMenu(int id, Inventory playerInv, int driveSlotIndex, int page) {
        super(ModMenus.GOOGLE_DRIVE_MENU.get(), id);
        this.player = playerInv.player;
        this.driveSlotIndex = driveSlotIndex;
        this.currentPage = Math.max(0, Math.min(GoogleDriveItem.TOTAL_PAGES - 1, page));
        this.pageContainer = new SimpleContainer(GoogleDriveItem.SLOTS_PER_PAGE) {
            @Override
            public void setChanged() {
                super.setChanged();
                saveCurrentPage();
            }
        };

        loadCurrentPage();

        // Drive 27 slots (3 rows x 9 cols)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(this.pageContainer, col + row * 9, 8 + col * 18, 28 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !stack.is(ModItems.GOOGLE_DRIVE.get());
                    }
                });
            }
        }

        // Player inventory (3 rows x 9 cols)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 96 + row * 18));
            }
        }

        // Player hotbar
        for (int col = 0; col < 9; col++) {
            final int hotbarIndex = col;
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 154) {
                @Override
                public boolean mayPickup(Player p) {
                    return hotbarIndex != driveSlotIndex;
                }
            });
        }
    }

    private ItemStack getDriveStack() {
        if (driveSlotIndex == 40) {
            return player.getOffhandItem();
        }
        return player.getInventory().getItem(driveSlotIndex);
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setPage(int newPage) {
        saveCurrentPage();
        this.currentPage = Math.max(0, Math.min(GoogleDriveItem.TOTAL_PAGES - 1, newPage));
        loadCurrentPage();
        broadcastChanges();
    }

    private void loadCurrentPage() {
        for (int i = 0; i < GoogleDriveItem.SLOTS_PER_PAGE; i++) {
            pageContainer.setItem(i, ItemStack.EMPTY);
        }
        ItemStack drive = getDriveStack();
        if (!drive.is(ModItems.GOOGLE_DRIVE.get())) return;
        CompoundTag tag = drive.getOrCreateTag();
        String key = "Page" + currentPage;
        if (tag.contains(key)) {
            NonNullList<ItemStack> items = NonNullList.withSize(GoogleDriveItem.SLOTS_PER_PAGE, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound(key), items);
            for (int i = 0; i < items.size(); i++) {
                pageContainer.setItem(i, items.get(i));
            }
        }
    }

    private void saveCurrentPage() {
        if (player.level().isClientSide) return;
        ItemStack drive = getDriveStack();
        if (!drive.is(ModItems.GOOGLE_DRIVE.get())) return;
        NonNullList<ItemStack> items = NonNullList.withSize(GoogleDriveItem.SLOTS_PER_PAGE, ItemStack.EMPTY);
        for (int i = 0; i < GoogleDriveItem.SLOTS_PER_PAGE; i++) {
            items.set(i, pageContainer.getItem(i));
        }
        CompoundTag pageTag = new CompoundTag();
        ContainerHelper.saveAllItems(pageTag, items);
        drive.getOrCreateTag().put("Page" + currentPage, pageTag);
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        saveCurrentPage();
    }

    @Override
    public boolean stillValid(Player p) {
        return getDriveStack().is(ModItems.GOOGLE_DRIVE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < 27) {
                if (!this.moveItemStackTo(current, 27, 63, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (current.is(ModItems.GOOGLE_DRIVE.get())) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(current, 0, 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (current.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }
}
