package com.googlecraft.mod.network;

import com.googlecraft.mod.menu.NotebookLMMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record NotebookLMEnchantPacket(ResourceLocation enchantmentId) {
    public static void encode(NotebookLMEnchantPacket msg, FriendlyByteBuf buf) {
        buf.writeResourceLocation(msg.enchantmentId);
    }

    public static NotebookLMEnchantPacket decode(FriendlyByteBuf buf) {
        return new NotebookLMEnchantPacket(buf.readResourceLocation());
    }

    public static void handle(NotebookLMEnchantPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null && player.containerMenu instanceof NotebookLMMenu menu) {
                menu.applyOverEnchant(player, msg.enchantmentId);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
