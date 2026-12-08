package com.googlecraft.mod.screen;

import com.googlecraft.mod.item.GoogleDriveItem;
import com.googlecraft.mod.menu.GoogleDriveMenu;
import com.googlecraft.mod.network.DrivePagePacket;
import com.googlecraft.mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GoogleDriveScreen extends AbstractContainerScreen<GoogleDriveMenu> {
    public GoogleDriveScreen(GoogleDriveMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 178;
        this.inventoryLabelY = 85;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1)).bounds(x + 112, y + 6, 20, 16).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1)).bounds(x + 148, y + 6, 20, 16).build());
    }

    private void changePage(int delta) {
        int next = Math.max(0, Math.min(GoogleDriveItem.TOTAL_PAGES - 1, this.menu.getCurrentPage() + delta));
        if (next != this.menu.getCurrentPage()) {
            this.menu.setPage(next);
            ModNetwork.CHANNEL.sendToServer(new DrivePagePacket(next));
        }
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gfx.fill(x, y, x + imageWidth, y + imageHeight, 0xFF202124);
        gfx.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF2D2F34);
        // Slot backgrounds
        for (var slot : this.menu.slots) {
            gfx.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF5F6368);
            gfx.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF3C4043);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(this.font, "Google Drive", 8, 10, 0x8AB4F8, false);
        String pageText = (this.menu.getCurrentPage() + 1) + "/" + GoogleDriveItem.TOTAL_PAGES;
        gfx.drawCenteredString(this.font, pageText, 140, 10, 0xFFFFFF);
        gfx.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xE8EAED, false);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        super.render(gfx, mouseX, mouseY, partialTick);
        renderTooltip(gfx, mouseX, mouseY);
    }
}
