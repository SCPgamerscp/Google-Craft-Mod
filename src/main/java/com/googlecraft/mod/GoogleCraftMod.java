package com.googlecraft.mod;

import com.googlecraft.mod.client.ColorfulKnifeRenderer;
import com.googlecraft.mod.client.DigitalSparkParticle;
import com.googlecraft.mod.client.GeminiBossModel;
import com.googlecraft.mod.client.GeminiSparkBeamRenderer;
import com.googlecraft.mod.client.SimpleGeoRenderer;
import com.googlecraft.mod.entity.*;
import com.googlecraft.mod.network.ModNetwork;
import com.googlecraft.mod.registry.*;
import com.googlecraft.mod.screen.GoogleDriveScreen;
import com.googlecraft.mod.screen.GoogleMapScreen;
import com.googlecraft.mod.screen.GooglePixelScreen;
import com.googlecraft.mod.screen.NotebookLMScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mod(GoogleCraftMod.MOD_ID)
public class GoogleCraftMod {
    public static final String MOD_ID = "googlecraft";

    public GoogleCraftMod() {
        GeckoLib.initialize();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        ModPotions.POTIONS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            ModPotions.registerBrewingRecipes();
        });
    }

    private void registerAttributes(final EntityAttributeCreationEvent event) {
        event.put(ModEntities.GEMINI_BOSS.get(), GeminiBossEntity.createAttributes().build());
        event.put(ModEntities.CHROME_DINO.get(), ChromeDinoEntity.createAttributes().build());
        event.put(ModEntities.DROID_BOT.get(), DroidBotEntity.createAttributes().build());
        event.put(ModEntities.RAM_EATER.get(), RamEaterEntity.createAttributes().build());
        event.put(ModEntities.SPAM_SLIME.get(), SpamSlimeEntity.createAttributes().build());
        event.put(ModEntities.GHOST_404.get(), Ghost404Entity.createAttributes().build());
        event.put(ModEntities.RECAPTCHA_GUARDIAN.get(), RecaptchaGuardianEntity.createAttributes().build());
        event.put(ModEntities.ANONYMOUS_ANIMAL.get(), AnonymousAnimalEntity.createAttributes().build());
        event.put(ModEntities.PEGMAN.get(), PegmanEntity.createAttributes().build());
        event.put(ModEntities.YOUTUBE_AD_BOT.get(), YoutubeAdBotEntity.createAttributes().build());
        event.put(ModEntities.LUCKY_CUBE.get(), LuckyCubeEntity.createAttributes().build());
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(ModMenus.GOOGLE_DRIVE_MENU.get(), GoogleDriveScreen::new);
                MenuScreens.register(ModMenus.GOOGLE_MAP_MENU.get(), GoogleMapScreen::new);
                MenuScreens.register(ModMenus.GOOGLE_PIXEL_MENU.get(), GooglePixelScreen::new);
                MenuScreens.register(ModMenus.NOTEBOOKLM_MENU.get(), NotebookLMScreen::new);
                ItemProperties.register(ModItems.SILVER_PLAY_BUTTON.get(), new ResourceLocation("blocking"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                ItemProperties.register(ModItems.GOLD_PLAY_BUTTON.get(), new ResourceLocation("blocking"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            });
        }

        @SubscribeEvent
        public static void registerParticles(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.GEMINI_STAR.get(), DigitalSparkParticle.StarProvider::new);
            event.registerSpriteSet(ModParticles.DIGITAL_RUNE.get(), DigitalSparkParticle.RuneProvider::new);
            event.registerSpriteSet(ModParticles.SPARK_RING.get(), DigitalSparkParticle.SparkRingProvider::new);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.COLORFUL_KNIFE.get(), ColorfulKnifeRenderer::new);
            event.registerEntityRenderer(ModEntities.GEMINI_SPARK_BEAM.get(), GeminiSparkBeamRenderer::new);
            event.registerEntityRenderer(ModEntities.GEMINI_BOSS.get(), ctx -> {
                GeoEntityRenderer<GeminiBossEntity> renderer = new GeoEntityRenderer<>(ctx, new GeminiBossModel());
                renderer.withScale(1.0F);
                return renderer;
            });
            event.registerEntityRenderer(ModEntities.CHROME_DINO.get(), ctx -> new SimpleGeoRenderer<>(ctx, "chrome_dino", 0.65F));
            event.registerEntityRenderer(ModEntities.DROID_BOT.get(), ctx -> new SimpleGeoRenderer<>(ctx, "droid_bot", 0.45F));
            event.registerEntityRenderer(ModEntities.RAM_EATER.get(), ctx -> new SimpleGeoRenderer<>(ctx, "ram_eater", 0.85F));
            event.registerEntityRenderer(ModEntities.SPAM_SLIME.get(), ctx -> new SimpleGeoRenderer<>(ctx, "spam_slime", 0.55F));
            event.registerEntityRenderer(ModEntities.GHOST_404.get(), ctx -> new SimpleGeoRenderer<>(ctx, "ghost_404", 0.45F));
            event.registerEntityRenderer(ModEntities.RECAPTCHA_GUARDIAN.get(), ctx -> new SimpleGeoRenderer<>(ctx, "recaptcha_guardian", 0.75F));
            event.registerEntityRenderer(ModEntities.ANONYMOUS_ANIMAL.get(), ctx -> new SimpleGeoRenderer<>(ctx, "anonymous_animal", 0.45F));
            event.registerEntityRenderer(ModEntities.PEGMAN.get(), ctx -> new SimpleGeoRenderer<>(ctx, "pegman", 0.35F));
            event.registerEntityRenderer(ModEntities.YOUTUBE_AD_BOT.get(), ctx -> new SimpleGeoRenderer<>(ctx, "youtube_ad_bot", 0.5F));
            event.registerEntityRenderer(ModEntities.LUCKY_CUBE.get(), ctx -> new SimpleGeoRenderer<>(ctx, "lucky_cube", 0.55F));
        }
    }
}
