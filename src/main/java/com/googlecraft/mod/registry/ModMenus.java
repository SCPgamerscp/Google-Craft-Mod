package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.menu.GoogleDriveMenu;
import com.googlecraft.mod.menu.GoogleMapMenu;
import com.googlecraft.mod.menu.GooglePixelMenu;
import com.googlecraft.mod.menu.NotebookLMMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<MenuType<GoogleDriveMenu>> GOOGLE_DRIVE_MENU =
            MENUS.register("google_drive_menu", () -> IForgeMenuType.create(GoogleDriveMenu::new));

    public static final RegistryObject<MenuType<GoogleMapMenu>> GOOGLE_MAP_MENU =
            MENUS.register("google_map_menu", () -> IForgeMenuType.create(GoogleMapMenu::new));

    public static final RegistryObject<MenuType<GooglePixelMenu>> GOOGLE_PIXEL_MENU =
            MENUS.register("google_pixel_menu", () -> IForgeMenuType.create(GooglePixelMenu::new));

    public static final RegistryObject<MenuType<NotebookLMMenu>> NOTEBOOKLM_MENU =
            MENUS.register("notebooklm_menu", () -> IForgeMenuType.create(NotebookLMMenu::new));
}
