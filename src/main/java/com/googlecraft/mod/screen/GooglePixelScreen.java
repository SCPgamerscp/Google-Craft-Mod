package com.googlecraft.mod.screen;

import com.googlecraft.mod.menu.GooglePixelMenu;
import com.googlecraft.mod.network.ModNetwork;
import com.googlecraft.mod.network.PixelBuyPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GooglePixelScreen extends AbstractContainerScreen<GooglePixelMenu> {
    private static final int PER_PAGE = 7;
    private int page = 0;

    public GooglePixelScreen(GooglePixelMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 230;
        this.imageHeight = 212;
    }

    @Override
    protected void init() {
        super.init();
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();
        int x = this.leftPos;
        int y = this.topPos;
        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, GooglePixelMenu.OFFERS.size());

        for (int i = start; i < end; i++) {
            final int idx = i;
            var offer = GooglePixelMenu.OFFERS.get(i);
            String price = offer.useWallet() ? (offer.cost() + " ウォレット") : (offer.cost() + " エメラルド");
            String text = offer.label() + "  [" + price + "]";
            addRenderableWidget(
                    Button.builder(Component.literal(text), b -> ModNetwork.CHANNEL.sendToServer(new PixelBuyPacket(idx)))
                            .bounds(x + 12, y + 26 + (i - start) * 22, 206, 20)
                            .build()
            );
        }

        int maxPage = Math.max(0, (GooglePixelMenu.OFFERS.size() - 1) / PER_PAGE);
        addRenderableWidget(Button.builder(Component.literal("< 前へ"), b -> {
            if (page > 0) {
                page--;
                rebuildButtons();
            }
        }).bounds(x + 12, y + 184, 60, 20).build());

        addRenderableWidget(Button.builder(Component.literal("次へ >"), b -> {
            if (page < maxPage) {
                page++;
                rebuildButtons();
            }
        }).bounds(x + 158, y + 184, 60, 20).build());
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gfx.fill(x, y, x + imageWidth, y + imageHeight, 0xFF34A853);
        gfx.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF202124);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawCenteredString(this.font, "Google Pixel ストア", imageWidth / 2, 10, 0xFFFFFF);
        int maxPage = Math.max(1, (GooglePixelMenu.OFFERS.size() + PER_PAGE - 1) / PER_PAGE);
        gfx.drawCenteredString(this.font, (page + 1) + " / " + maxPage, imageWidth / 2, 190, 0xE8EAED);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        super.render(gfx, mouseX, mouseY, partialTick);
    }
}
