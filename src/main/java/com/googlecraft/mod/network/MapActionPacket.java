package com.googlecraft.mod.network;

import com.googlecraft.mod.menu.GoogleMapMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record MapActionPacket(boolean isHome, int targetIndex) {
    public static void encode(MapActionPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isHome);
        buf.writeInt(msg.targetIndex);
    }

    public static MapActionPacket decode(FriendlyByteBuf buf) {
        return new MapActionPacket(buf.readBoolean(), buf.readInt());
    }

    public static void handle(MapActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null && player.containerMenu instanceof GoogleMapMenu menu) {
                if (msg.isHome) {
                    menu.teleportHome(player);
                } else {
                    menu.locateAndGiveMap(player, msg.targetIndex);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
