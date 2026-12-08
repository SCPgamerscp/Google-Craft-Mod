package com.googlecraft.mod.network;

import com.googlecraft.mod.menu.GooglePixelMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PixelBuyPacket(int offerIndex) {
    public static void encode(PixelBuyPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.offerIndex);
    }

    public static PixelBuyPacket decode(FriendlyByteBuf buf) {
        return new PixelBuyPacket(buf.readInt());
    }

    public static void handle(PixelBuyPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null && player.containerMenu instanceof GooglePixelMenu menu) {
                menu.buyOffer(player, msg.offerIndex);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
