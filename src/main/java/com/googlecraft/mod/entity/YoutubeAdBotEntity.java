package com.googlecraft.mod.entity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import com.googlecraft.mod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class YoutubeAdBotEntity extends PathfinderMob implements GeoEntity {
    private int adTimer = -1;

    public YoutubeAdBotEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && adTimer > 0) {
            adTimer--;
            if (adTimer % 20 == 0) {
                int sec = adTimer / 20;
                if (sec > 0) {
                    this.setCustomName(Component.literal("§e広告スキップまで " + sec + " 秒..."));
                } else {
                    this.setCustomName(Component.literal("§a▶ 広告をスキップ可能！(一撃で撃破)"));
                }
                this.setCustomNameVisible(true);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player player) {
            if (adTimer < 0) {
                adTimer = 100;
                this.setCustomName(Component.literal("§e広告スキップまで 5 秒..."));
                this.setCustomNameVisible(true);
                player.displayClientMessage(Component.literal("§e[YouTube 広告] 5秒後にスキップ可能になります！"), true);
                return false;
            }
            if (adTimer > 0) {
                player.displayClientMessage(Component.literal("§e[YouTube 広告] まだスキップできません (残り " + ((adTimer + 19) / 20) + " 秒)"), true);
                return false;
            }
            return super.hurt(source, 9999.0F);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(Items.EMERALD, 16));
        this.spawnAtLocation(new ItemStack(ModItems.GOOGLE_WALLET.get(), 1));
    }

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.youtube_ad_bot.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.youtube_ad_bot.walk");

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(WALK_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
