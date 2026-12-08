package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<EntityType<ChromeDinoEntity>> CHROME_DINO = ENTITIES.register(
            "chrome_dino",
            () -> EntityType.Builder.of(ChromeDinoEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.9F).build("chrome_dino")
    );
    public static final RegistryObject<EntityType<DroidBotEntity>> DROID_BOT = ENTITIES.register(
            "droid_bot",
            () -> EntityType.Builder.of(DroidBotEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.4F).build("droid_bot")
    );
    public static final RegistryObject<EntityType<RamEaterEntity>> RAM_EATER = ENTITIES.register(
            "ram_eater",
            () -> EntityType.Builder.of(RamEaterEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.5F).build("ram_eater")
    );
    public static final RegistryObject<EntityType<SpamSlimeEntity>> SPAM_SLIME = ENTITIES.register(
            "spam_slime",
            () -> EntityType.Builder.of(SpamSlimeEntity::new, MobCategory.MONSTER)
                    .sized(2.04F, 2.04F).build("spam_slime")
    );
    public static final RegistryObject<EntityType<Ghost404Entity>> GHOST_404 = ENTITIES.register(
            "ghost_404",
            () -> EntityType.Builder.of(Ghost404Entity::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.9F).build("ghost_404")
    );
    public static final RegistryObject<EntityType<RecaptchaGuardianEntity>> RECAPTCHA_GUARDIAN = ENTITIES.register(
            "recaptcha_guardian",
            () -> EntityType.Builder.of(RecaptchaGuardianEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.4F).build("recaptcha_guardian")
    );
    public static final RegistryObject<EntityType<AnonymousAnimalEntity>> ANONYMOUS_ANIMAL = ENTITIES.register(
            "anonymous_animal",
            () -> EntityType.Builder.of(AnonymousAnimalEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.5F).build("anonymous_animal")
    );
    public static final RegistryObject<EntityType<PegmanEntity>> PEGMAN = ENTITIES.register(
            "pegman",
            () -> EntityType.Builder.of(PegmanEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.35F).build("pegman")
    );
    public static final RegistryObject<EntityType<YoutubeAdBotEntity>> YOUTUBE_AD_BOT = ENTITIES.register(
            "youtube_ad_bot",
            () -> EntityType.Builder.of(YoutubeAdBotEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.6F).build("youtube_ad_bot")
    );
    public static final RegistryObject<EntityType<LuckyCubeEntity>> LUCKY_CUBE = ENTITIES.register(
            "lucky_cube",
            () -> EntityType.Builder.of(LuckyCubeEntity::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.6F).build("lucky_cube")
    );

    public static final RegistryObject<EntityType<ColorfulKnifeEntity>> COLORFUL_KNIFE = ENTITIES.register(
            "colorful_knife",
            () -> EntityType.Builder.<ColorfulKnifeEntity>of(ColorfulKnifeEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F).clientTrackingRange(64).updateInterval(2).build("colorful_knife")
    );
    public static final RegistryObject<EntityType<GeminiSparkBeamEntity>> GEMINI_SPARK_BEAM = ENTITIES.register(
            "gemini_spark_beam",
            () -> EntityType.Builder.<GeminiSparkBeamEntity>of(GeminiSparkBeamEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(96).updateInterval(1).build("gemini_spark_beam")
    );
    public static final RegistryObject<EntityType<GeminiBossEntity>> GEMINI_BOSS = ENTITIES.register(
            "gemini_boss",
            () -> EntityType.Builder.of(GeminiBossEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.0F).fireImmune().build("gemini_boss")
    );
}
