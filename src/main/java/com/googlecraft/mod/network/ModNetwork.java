package com.googlecraft.mod.network;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GoogleCraftMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, DrivePagePacket.class, DrivePagePacket::encode, DrivePagePacket::decode, DrivePagePacket::handle);
        CHANNEL.registerMessage(id++, MapActionPacket.class, MapActionPacket::encode, MapActionPacket::decode, MapActionPacket::handle);
        CHANNEL.registerMessage(id++, PixelBuyPacket.class, PixelBuyPacket::encode, PixelBuyPacket::decode, PixelBuyPacket::handle);
        CHANNEL.registerMessage(id++, NotebookLMEnchantPacket.class, NotebookLMEnchantPacket::encode, NotebookLMEnchantPacket::decode, NotebookLMEnchantPacket::handle);
    }
}
