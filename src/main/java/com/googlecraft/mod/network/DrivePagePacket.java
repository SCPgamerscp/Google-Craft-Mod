package com.googlecraft.mod.network;

import com.googlecraft.mod.menu.GoogleDriveMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DrivePagePacket(int newPage) {
    public static void encode(DrivePagePacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.newPage);
    }

    public static DrivePagePacket decode(FriendlyByteBuf buf) {
        return new DrivePagePacket(buf.readInt());
    }

    public static void handle(DrivePagePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null && player.containerMenu instanceof GoogleDriveMenu menu) {
                menu.setPage(msg.newPage);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
