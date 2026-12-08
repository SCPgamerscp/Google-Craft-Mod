package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<Item> GOOGLE_WALLET = ITEMS.register(
            "google_wallet", () -> new GoogleWalletItem(new Item.Properties().rarity(Rarity.RARE))
    );
    public static final RegistryObject<Item> GOOGLE_DRIVE = ITEMS.register(
            "google_drive", () -> new GoogleDriveItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> GOOGLE_MAP = ITEMS.register(
            "google_map", () -> new GoogleMapItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );
    public static final RegistryObject<Item> GOOGLE_PHOTO_CAMERA = ITEMS.register(
            "google_photo_camera", () -> new GooglePhotoCameraItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );
    public static final RegistryObject<Item> MOB_PHOTO = ITEMS.register(
            "mob_photo", () -> new MobPhotoItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON))
    );
    public static final RegistryObject<Item> MAGIC_ERASER = ITEMS.register(
            "magic_eraser", () -> new MagicEraserItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> SILVER_PLAY_BUTTON = ITEMS.register(
            "silver_play_button", () -> new SilverPlayButtonItem(new Item.Properties().durability(2048).rarity(Rarity.RARE))
    );
    public static final RegistryObject<Item> GOLD_PLAY_BUTTON = ITEMS.register(
            "gold_play_button", () -> new GoldPlayButtonItem(new Item.Properties().durability(99999).fireResistant().rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> GOOGLE_PIXEL = ITEMS.register(
            "google_pixel", () -> new GooglePixelItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> NOTEBOOKLM_BOOKSHELF = ITEMS.register(
            "notebooklm_bookshelf", () -> new BlockItem(ModBlocks.NOTEBOOKLM_BOOKSHELF.get(), new Item.Properties().rarity(Rarity.RARE))
    );
    public static final RegistryObject<Item> NOTEBOOKLM_TABLE = ITEMS.register(
            "notebooklm_table", () -> new BlockItem(ModBlocks.NOTEBOOKLM_TABLE.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    // 10 Non-Boss Mob Spawn Eggs
    public static final RegistryObject<Item> CHROME_DINO_SPAWN_EGG = ITEMS.register(
            "chrome_dino_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.CHROME_DINO, 0x555555, 0xCCCCCC, new Item.Properties())
    );
    public static final RegistryObject<Item> DROID_BOT_SPAWN_EGG = ITEMS.register(
            "droid_bot_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.DROID_BOT, 0xA4C639, 0xFFFFFF, new Item.Properties())
    );
    public static final RegistryObject<Item> RAM_EATER_SPAWN_EGG = ITEMS.register(
            "ram_eater_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.RAM_EATER, 0xEA4335, 0xFBBC05, new Item.Properties())
    );
    public static final RegistryObject<Item> SPAM_SLIME_SPAWN_EGG = ITEMS.register(
            "spam_slime_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SPAM_SLIME, 0xFFFFFF, 0xEA4335, new Item.Properties())
    );
    public static final RegistryObject<Item> GHOST_404_SPAWN_EGG = ITEMS.register(
            "ghost_404_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.GHOST_404, 0xDDDDDD, 0x333333, new Item.Properties())
    );
    public static final RegistryObject<Item> RECAPTCHA_GUARDIAN_SPAWN_EGG = ITEMS.register(
            "recaptcha_guardian_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.RECAPTCHA_GUARDIAN, 0x1A73E8, 0x34A853, new Item.Properties())
    );
    public static final RegistryObject<Item> ANONYMOUS_ANIMAL_SPAWN_EGG = ITEMS.register(
            "anonymous_animal_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.ANONYMOUS_ANIMAL, 0xCE93D8, 0xF48FB1, new Item.Properties())
    );
    public static final RegistryObject<Item> PEGMAN_SPAWN_EGG = ITEMS.register(
            "pegman_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.PEGMAN, 0xFBBC05, 0xFFF59D, new Item.Properties())
    );
    public static final RegistryObject<Item> YOUTUBE_AD_BOT_SPAWN_EGG = ITEMS.register(
            "youtube_ad_bot_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.YOUTUBE_AD_BOT, 0xFF0000, 0xFFFFFF, new Item.Properties())
    );
    public static final RegistryObject<Item> LUCKY_CUBE_SPAWN_EGG = ITEMS.register(
            "lucky_cube_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.LUCKY_CUBE, 0x4285F4, 0x34A853, new Item.Properties())
    );

    public static final RegistryObject<Item> GEMINI_PROMPT_CORE = ITEMS.register(
            "gemini_prompt_core", () -> new GeminiPromptCoreItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> SPARKLE_CORE = ITEMS.register(
            "sparkle_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC))
    );
    public static final RegistryObject<Item> GEMINI_BOSS_SPAWN_EGG = ITEMS.register(
            "gemini_boss_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.GEMINI_BOSS, 0x4285F4, 0x9334E6, new Item.Properties())
    );
}
