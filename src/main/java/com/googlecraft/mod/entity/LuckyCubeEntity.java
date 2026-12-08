package com.googlecraft.mod.entity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import com.googlecraft.mod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class LuckyCubeEntity extends PathfinderMob implements GeoEntity {
    public LuckyCubeEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int roll = this.random.nextInt(4);
        String msg;
        switch (roll) {
            case 0 -> {
                this.spawnAtLocation(new ItemStack(ModItems.GOOGLE_WALLET.get(), 2));
                this.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
                msg = "§6§l[I'm Feeling Lucky] 大当たり！Google ウォレットx2 & ダイヤx4！";
            }
            case 1 -> {
                this.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 8));
                msg = "§e[I'm Feeling Lucky] 金のリンゴ大量ドロップ！";
            }
            case 2 -> {
                this.spawnAtLocation(new ItemStack(Items.EXPERIENCE_BOTTLE, 32));
                msg = "§a[I'm Feeling Lucky] 経験値の瓶シャワー！";
            }
            default -> {
                if (this.level() instanceof ServerLevel sl) {
                    for (int i = 0; i < 8; i++) {
                        Chicken c = EntityType.CHICKEN.create(sl);
                        if (c != null) {
                            c.moveTo(this.getX(), this.getY() + 0.5, this.getZ(), random.nextFloat() * 360, 0);
                            sl.addFreshEntity(c);
                        }
                    }
                }
                msg = "§c[I'm Feeling Lucky] ハズレ！ニワトリ大発生！";
            }
        }
        if (source.getEntity() instanceof Player p) {
            p.displayClientMessage(Component.literal(msg), false);
        }
    }

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.lucky_cube.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.lucky_cube.walk");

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
