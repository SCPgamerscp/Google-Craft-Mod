package com.googlecraft.mod.screen;

import com.googlecraft.mod.menu.GoogleMapMenu;
import com.googlecraft.mod.network.MapActionPacket;
import com.googlecraft.mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GoogleMapScreen extends AbstractContainerScreen<GoogleMapMenu> {
    private static final int PER_PAGE = 6;
    private int page = 0;

    public GoogleMapScreen(GoogleMapMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 230;
        this.imageHeight = 220;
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

        addRenderableWidget(
                Button.builder(Component.literal("自宅 (リスポーン地点) へ帰還"), b -> {
                    ModNetwork.CHANNEL.sendToServer(new MapActionPacket(true, -1));
                    onClose();
                }).bounds(x + 15, y + 24, 200, 20).build()
        );

        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, GoogleMapMenu.TARGETS.size());
        for (int i = start; i < end; i++) {
            final int idx = i;
            String label = GoogleMapMenu.TARGETS.get(i).label() + " の地図を生成";
            addRenderableWidget(
                    Button.builder(Component.literal(label), b -> {
                        ModNetwork.CHANNEL.sendToServer(new MapActionPacket(false, idx));
                    }).bounds(x + 15, y + 52 + (i - start) * 22, 200, 20).build()
            );
        }

        int maxPage = Math.max(0, (GoogleMapMenu.TARGETS.size() - 1) / PER_PAGE);
        addRenderableWidget(Button.builder(Component.literal("< 前へ"), b -> {
            if (page > 0) {
                page--;
                rebuildButtons();
            }
        }).bounds(x + 15, y + 190, 60, 20).build());

        addRenderableWidget(Button.builder(Component.literal("次へ >"), b -> {
            if (page < maxPage) {
                page++;
                rebuildButtons();
            }
        }).bounds(x + 155, y + 190, 60, 20).build());
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gfx.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1A73E8);
        gfx.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF202124);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawCenteredString(this.font, "Google マップ - 全構造物ロケート", imageWidth / 2, 10, 0xFFFFFF);
        int maxPage = Math.max(1, (GoogleMapMenu.TARGETS.size() + PER_PAGE - 1) / PER_PAGE);
        gfx.drawCenteredString(this.font, (page + 1) + " / " + maxPage, imageWidth / 2, 196, 0xE8EAED);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        super.render(gfx, mouseX, mouseY, partialTick);
    }
}
