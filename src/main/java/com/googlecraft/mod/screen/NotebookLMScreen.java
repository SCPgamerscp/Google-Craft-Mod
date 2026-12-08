package com.googlecraft.mod.screen;

import com.googlecraft.mod.menu.NotebookLMMenu;
import com.googlecraft.mod.network.ModNetwork;
import com.googlecraft.mod.network.NotebookLMEnchantPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NotebookLMScreen extends AbstractContainerScreen<NotebookLMMenu> {
    private static final int PER_PAGE = 4;
    private int page = 0;
    private List<Enchantment> allEnchantments = new ArrayList<>();
    private String lastSignature = "";

    public NotebookLMScreen(NotebookLMMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 210;
        this.inventoryLabelY = 117;
    }

    @Override
    protected void init() {
        super.init();
        this.allEnchantments = new ArrayList<>(ForgeRegistries.ENCHANTMENTS.getValues());
        this.allEnchantments.sort(Comparator.comparing(e -> {
            ResourceLocation rl = ForgeRegistries.ENCHANTMENTS.getKey(e);
            return rl != null ? rl.toString() : "";
        }));
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();
        int x = this.leftPos;
        int y = this.topPos;
        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, allEnchantments.size());

        for (int i = start; i < end; i++) {
            Enchantment ench = allEnchantments.get(i);
            ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(ench);
            if (key == null) continue;
            int curLv = EnchantmentHelper.getEnchantments(this.menu.getTargetStack()).getOrDefault(ench, 0);
            int maxLv = this.menu.getMaxLevelFor(ench);
            String label = ench.getFullname(Math.max(1, curLv)).getString();
            if (label.length() > 14) label = label.substring(0, 14);
            String btnText = label + " (" + curLv + "/" + maxLv + ") +1";

            addRenderableWidget(
                    Button.builder(Component.literal(btnText), b -> {
                        ModNetwork.CHANNEL.sendToServer(new NotebookLMEnchantPacket(key));
                    }).bounds(x + 42, y + 22 + (i - start) * 20, 126, 18).build()
            );
        }

        int maxPage = Math.max(0, (allEnchantments.size() - 1) / PER_PAGE);
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                rebuildButtons();
            }
        }).bounds(x + 8, y + 60, 26, 18).build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (page < maxPage) {
                page++;
                rebuildButtons();
            }
        }).bounds(x + 8, y + 82, 26, 18).build());
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gfx.fill(x, y, x + imageWidth, y + imageHeight, 0xFF9334E6);
        gfx.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF202124);
        for (var slot : this.menu.slots) {
            gfx.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF5F6368);
            gfx.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF3C4043);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(this.font, "NotebookLM (本棚:" + this.menu.getBookshelfCount() + ")", 8, 8, 0xD7AEFB, false);
        gfx.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xE8EAED, false);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        var stack = this.menu.getTargetStack();
        String sig = stack.getItem().toString() + ":" + (stack.hasTag() ? stack.getTag().toString() : "");
        if (!sig.equals(lastSignature)) {
            lastSignature = sig;
            rebuildButtons();
        }
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        super.render(gfx, mouseX, mouseY, partialTick);
        renderTooltip(gfx, mouseX, mouseY);
    }
}
