package com.googlecraft.mod.entity;

import com.googlecraft.mod.registry.ModEffects;
import com.googlecraft.mod.registry.ModEntities;
import com.googlecraft.mod.registry.ModItems;
import com.googlecraft.mod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

public class GeminiBossEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> ANIM_STATE =
            SynchedEntityData.defineId(GeminiBossEntity.class, EntityDataSerializers.INT);
    // 0=normal, 1=cast_magic, 2=laugh, 3=flash_run

    private static final Vector3f COLOR_CYAN   = new Vector3f(0.18F, 0.72F, 1.00F);
    private static final Vector3f COLOR_BLUE   = new Vector3f(0.26F, 0.52F, 0.96F);
    private static final Vector3f COLOR_RED    = new Vector3f(0.95F, 0.28F, 0.24F);
    private static final Vector3f COLOR_GOLD   = new Vector3f(0.98F, 0.78F, 0.10F);
    private static final Vector3f COLOR_GREEN  = new Vector3f(0.20F, 0.76F, 0.40F);
    private static final Vector3f COLOR_PURPLE = new Vector3f(0.66F, 0.28F, 0.98F);
    private static final Vector3f COLOR_PINK   = new Vector3f(0.96F, 0.35F, 0.75F);

    private static final Vector3f[] SPARK_RAINBOW = new Vector3f[] {
            COLOR_BLUE, COLOR_RED, COLOR_GOLD, COLOR_GREEN, COLOR_PURPLE, COLOR_CYAN, COLOR_PINK
    };

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE_ANIM   = RawAnimation.begin().thenLoop("animation.gemini_chan.idle");
    private static final RawAnimation WALK_ANIM   = RawAnimation.begin().thenLoop("animation.gemini_chan.walk");
    private static final RawAnimation RUN_ANIM    = RawAnimation.begin().thenLoop("animation.gemini_chan.run");
    private static final RawAnimation CAST_ANIM   = RawAnimation.begin().thenPlay("animation.gemini_chan.cast_magic");
    private static final RawAnimation LAUGH_ANIM  = RawAnimation.begin().thenLoop("animation.gemini_chan.laugh");
    private static final RawAnimation DEFEAT_ANIM = RawAnimation.begin().thenPlayAndHold("animation.gemini_chan.defeat");

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("§b✦ Gemini (双子の星・少女) ✦"),
            BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private int skillCooldown = 40;
    private int sparkCooldown = 140;
    private int antigravityCooldown = 180;
    private int pauseCooldown = 270;
    private int overflowCooldown = 340;
    private int blinkCooldown = 0;
    private int tetherCooldown = 0;
    private int animTimer = 0;
    private boolean flashMode = false;
    private Vec3 lastSafePos = null;

    // 通常デジタルレーザーの詠唱ステート
    private int beamChargeTicks = 0;
    private Vec3 beamTargetPos = null;

    // 大技「Gemini Spark（マスタースパーク風・虹色極太ビーム）」ステート
    private int sparkChargeTicks = 0;
    private int sparkFireTicks = 0;
    private Vec3 sparkDir = new Vec3(0, 0, 1);
    private GeminiSparkBeamEntity sparkBeam = null;

    // 新技「Antigravity（アンチグラビティ）」ステート
    private int antigravityTicks = 0;
    private final List<PillarStrike> activePillars = new ArrayList<>();

    private static class PillarStrike {
        final Vec3 basePos;
        final int colorIdx;
        int ticksLeft; // 22 -> 7: 予兆チャージ, 6 -> 1: 下から極太ビーム柱噴出

        PillarStrike(Vec3 basePos, int colorIdx) {
            this.basePos = basePos;
            this.colorIdx = colorIdx;
            this.ticksLeft = 22;
        }
    }

    public GeminiBossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 2500;
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 15000.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.92D)
                .add(Attributes.FOLLOW_RANGE, 80.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new DigitalMageMovementGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.72D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.LAVA)) {
            if (!this.level().isClientSide) {
                rescueFromVoid();
            }
            return false;
        }
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= 0.05F;
            if (amount < 0.5F) amount = 0.5F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    private int getPhase() {
        float ratio = this.getHealth() / this.getMaxHealth();
        if (ratio > 0.65F) return 1;
        if (ratio > 0.30F) return 2;
        return 3;
    }

    private void triggerAnimState(int state, int durationTicks) {
        this.entityData.set(ANIM_STATE, state);
        this.animTimer = durationTicks;
    }

    /** 体・頭の両方をターゲット方向へしっかり正対させる */
    private void facePoint(Vec3 lookPos) {
        double dx = lookPos.x - this.getX();
        double dz = lookPos.z - this.getZ();
        if (dx * dx + dz * dz < 1.0e-5) return;
        float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0F / Math.PI)) - 90.0F;
        float newYaw = Mth.rotLerp(0.45F, this.getYRot(), targetYaw);
        this.setYRot(newYaw);
        this.yRotO = newYaw;
        this.yBodyRot = newYaw;
        this.yBodyRotO = newYaw;
        this.setYHeadRot(newYaw);
        this.yHeadRotO = newYaw;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.tickCount % 3 == 0) {
                double angle = (this.tickCount * 0.22) % (Math.PI * 2.0);
                double r = 1.25;
                this.level().addParticle(
                        ModParticles.DIGITAL_RUNE.get(),
                        this.getX() + Math.cos(angle) * r,
                        this.getY() + 0.18,
                        this.getZ() + Math.sin(angle) * r,
                        0, 0.025, 0
                );
            }
            if (this.tickCount % 4 == 0) {
                this.level().addParticle(
                        ModParticles.GEMINI_STAR.get(),
                        this.getX() + (random.nextDouble() - 0.5) * 2.0,
                        this.getY() + 1.0 + random.nextDouble() * 1.4,
                        this.getZ() + (random.nextDouble() - 0.5) * 2.0,
                        (random.nextDouble() - 0.5) * 0.03, 0.04, (random.nextDouble() - 0.5) * 0.03
                );
            }
            return;
        }

        if (this.onGround() && this.getY() > this.level().getMinBuildHeight() + 8 && !this.isInLava()) {
            this.lastSafePos = this.position();
        }
        if (this.getY() < this.level().getMinBuildHeight() + 5 || this.isInLava()) {
            rescueFromVoid();
        }

        if (blinkCooldown > 0) blinkCooldown--;
        if (tetherCooldown > 0) tetherCooldown--;

        if (animTimer > 0) {
            animTimer--;
            if (animTimer == 0) {
                this.entityData.set(ANIM_STATE, flashMode ? 3 : 0);
            }
        }

        // 進行中のアンチグラビティ柱弾幕を毎ティック処理
        tickAntigravityPillars();

        int phase = getPhase();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (phase == 1) {
            this.bossEvent.setColor(BossEvent.BossBarColor.BLUE);
            this.bossEvent.setName(Component.literal("§b✦ Gemini [Phase 1: デジタル魔法詠唱] ✦"));
        } else if (phase == 2) {
            this.bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
            this.bossEvent.setName(Component.literal(flashMode ? "§b✦ Gemini [Flash モード: 高速詠唱] ✦" : "§d✦ Gemini [Pro モード: 精密魔法] ✦"));
        } else {
            this.bossEvent.setColor(BossEvent.BossBarColor.PINK);
            this.bossEvent.setName(Component.literal("§d✦ Gemini [Phase 3: 無限コンテキスト] ✦"));
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            beamChargeTicks = 0;
            sparkChargeTicks = 0;
            sparkFireTicks = 0;
            if (sparkBeam != null) { sparkBeam.discard(); sparkBeam = null; }
            antigravityTicks = 0;
            return;
        }

        // 常にターゲットと顔が向き合うように体・頭を正対させる
        this.getLookControl().setLookAt(target, 45.0F, 45.0F);
        if (sparkFireTicks > 0) {
            facePoint(this.position().add(sparkDir));
        } else {
            facePoint(target.position());
        }

        // アンチグラビティ継続中：プレイヤーが浮いている間、下からビーム弾幕の柱を次々発生させる
        if (antigravityTicks > 0) {
            tickAntigravitySpawner(target);
        }

        if (sparkChargeTicks > 0) {
            tickGeminiSparkCharge(target);
            return;
        }
        if (sparkFireTicks > 0) {
            tickGeminiSparkFire(target);
            return;
        }
        if (beamChargeTicks > 0) {
            tickDigitalBeamCharge(target);
            return;
        }

        if (phase >= 2 && this.tickCount % 300 == 0) {
            flashMode = !flashMode;
            if (animTimer == 0) this.entityData.set(ANIM_STATE, flashMode ? 3 : 0);
            broadcastNearby(flashMode ? "§bGemini: Flash モードへ移行――詠唱速度を最大化します！" : "§dGemini: Pro モードへ移行――高出力デジタル魔法を展開します！");
            spawnMagicCircle(this.position().add(0, 0.2, 0), 2.8, flashMode ? COLOR_CYAN : COLOR_PURPLE, 28);
        }

        double distSq = this.distanceToSqr(target);

        if (distSq > 22.0 * 22.0 && tetherCooldown <= 0) {
            teleportNearTarget(target, 7.5, 10.0, "§d✦ Gemini: 逃がしませんよ？座標を同期しました！");
            tetherCooldown = 90;
            return;
        }

        if (distSq < 3.5 * 3.5 && blinkCooldown <= 0) {
            teleportNearTarget(target, 7.5, 9.5, null);
            blinkCooldown = flashMode ? 85 : 115;
        }

        skillCooldown--;
        sparkCooldown--;
        antigravityCooldown--;
        pauseCooldown--;
        overflowCooldown--;

        // 大技0: Gemini Spark（マスタースパーク風・虹色極太ビーム）
        if (sparkCooldown <= 0) {
            sparkCooldown = phase == 3 ? 165 : (phase == 2 ? 195 : 225);
            startGeminiSpark(target);
            return;
        }

        // 新技: Antigravity（アンチグラビティ — 浮遊＋下からのビーム弾幕柱）
        if (antigravityCooldown <= 0) {
            antigravityCooldown = phase == 3 ? 190 : (phase == 2 ? 230 : 270);
            castAntigravity(target);
            return;
        }

        // 大技1: 一時停止 ⏸ ＋ 魔法陣ナイフ包囲
        if (pauseCooldown <= 0) {
            pauseCooldown = phase == 3 ? 270 : 350;
            castTimePauseKnives(target);
            return;
        }

        // 大技2: 無量空処「無限コンテキスト」(Phase 3)
        if (phase == 3 && overflowCooldown <= 0) {
            overflowCooldown = 360;
            castInfiniteContext();
            return;
        }

        // 通常デジタル魔法ローテーション
        if (skillCooldown <= 0) {
            int baseCd = phase == 3 ? 34 : (phase == 2 ? 44 : 52);
            skillCooldown = flashMode ? Math.max(26, baseCd - 10) : baseCd;

            int roll = this.random.nextInt(10);
            if (roll <= 1) {
                startDigitalBeam(target);
            } else if (roll <= 3) {
                castMagicCircleBarrage(target);
            } else if (roll <= 5) {
                castTokenRain(target);
            } else if (roll == 6) {
                castKnifeFan(target);
            } else if (roll == 7) {
                castNoPermission(target);
            } else if (roll == 8) {
                castStorageFull(target);
            } else {
                castRewind(target);
            }
        }
    }

    /** 魔法ダメージを与えつつノックバックを控えめ（約25%）に抑える */
    private void hurtWithGentleKnockback(LivingEntity hit, float damage) {
        Vec3 before = hit.getDeltaMovement();
        if (hit.hurt(this.damageSources().indirectMagic(this, this), damage)) {
            Vec3 after = hit.getDeltaMovement();
            Vec3 delta = after.subtract(before);
            hit.setDeltaMovement(before.add(delta.x * 0.25, Math.min(delta.y * 0.25, 0.08), delta.z * 0.25));
            hit.hurtMarked = true;
        }
    }

    /** 周囲のプレイヤー＋現在戦っているモブ（アイアンゴーレム等）を対象に取得 */
    private List<LivingEntity> getDebuffTargets(double radius) {
        List<LivingEntity> list = new ArrayList<>();
        list.addAll(this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(radius)));
        LivingEntity cur = this.getTarget();
        if (cur != null && cur.isAlive() && !(cur instanceof ServerPlayer) && cur != this) {
            list.add(cur);
        }
        // Geminiを狙っている周囲のモブ（アイアンゴーレム等）も巻き込む
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(radius))) {
            if (m != this && m.isAlive() && m.getTarget() == this && !list.contains(m)) {
                list.add(m);
            }
        }
        return list;
    }

    private void broadcastNearby(String msg) {
        List<ServerPlayer> players = this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(56.0));
        for (ServerPlayer p : players) {
            p.sendSystemMessage(Component.literal(msg));
        }
    }

    // =========================================================================
    // 新技: 「Antigravity（アンチグラビティ）」— 反重力浮遊＋下からのビーム柱弾幕
    // =========================================================================
    private void castAntigravity(LivingEntity target) {
        triggerAnimState(1, 50);
        this.antigravityTicks = 100; // 5秒間継続
        broadcastNearby("§b§l✦ Gemini: 「Antigravity (アンチグラビティ)」起動――重力制御を無効化します！");
        this.level().playSound(null, this.blockPosition(), SoundEvents.SHULKER_TELEPORT, SoundSource.HOSTILE, 1.4F, 1.25F);
        this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.2F, 1.5F);

        spawnMagicCircle(this.position().add(0, 0.2, 0), 3.0, COLOR_CYAN, 28);
        for (LivingEntity p : getDebuffTargets(36.0)) {
            p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100, 1));
            spawnMagicCircle(p.position().add(0, 0.15, 0), 2.5, COLOR_PURPLE, 22);
        }
        // 即座に最初の柱群を予約
        spawnAntigravityWave(target, 3);
    }

    private void tickAntigravitySpawner(LivingEntity target) {
        antigravityTicks--;
        // 10ティック（0.5秒）ごとにプレイヤーの足元周辺へ3〜4本のビーム柱を同時予約
        if (antigravityTicks > 0 && antigravityTicks % 10 == 0) {
            int waveCount = getPhase() == 3 ? 4 : 3;
            spawnAntigravityWave(target, waveCount);
        }
    }

    private void spawnAntigravityWave(LivingEntity target, int count) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        double groundY = Math.max(target.getY() - 5.0, sl.getMinBuildHeight() + 2);
        // 地表が近ければ地表の高さに合わせる
        int hmY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING, target.blockPosition().getX(), target.blockPosition().getZ());
        if (Math.abs(hmY - target.getY()) <= 14) {
            groundY = hmY;
        }

        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = (i == 0 && this.random.nextFloat() < 0.45F)
                    ? this.random.nextDouble() * 2.0
                    : (2.2 + this.random.nextDouble() * 6.8);
            double px = target.getX() + Math.cos(angle) * dist;
            double pz = target.getZ() + Math.sin(angle) * dist;
            activePillars.add(new PillarStrike(new Vec3(px, groundY, pz), this.random.nextInt(SPARK_RAINBOW.length)));
        }
    }

    private void tickAntigravityPillars() {
        if (!(this.level() instanceof ServerLevel sl) || activePillars.isEmpty()) return;
        Iterator<PillarStrike> it = activePillars.iterator();
        while (it.hasNext()) {
            PillarStrike ps = it.next();
            ps.ticksLeft--;

            if (ps.ticksLeft > 6) {
                // 予兆フェーズ（足元の魔法陣リング＋上昇するデジタル予告ライン）
                if (ps.ticksLeft % 3 == 0) {
                    spawnMagicCircle(ps.basePos.add(0, 0.15, 0), 1.45, SPARK_RAINBOW[ps.colorIdx], 12);
                    for (double dy = 0.5; dy <= 16.0; dy += 2.5) {
                        sl.sendParticles(ModParticles.DIGITAL_RUNE.get(), ps.basePos.x, ps.basePos.y + dy, ps.basePos.z, 1, 0.15, 0, 0.15, 0.02);
                    }
                }
            } else if (ps.ticksLeft > 0) {
                // 噴出フェーズ（下から空へ向かって虹色ビーム柱が貫通！）
                if (ps.ticksLeft == 6) {
                    sl.playSound(null, BlockPos.containing(ps.basePos), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.75F, 1.75F);
                    sl.playSound(null, BlockPos.containing(ps.basePos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.1F, 1.4F);
                    GeminiSparkBeamEntity pillarBeam = new GeminiSparkBeamEntity(
                            sl, this, ps.basePos, new Vec3(0, 1, 0), 22.0F, 0.55F, 0, 8, false
                    );
                    sl.addFreshEntity(pillarBeam);
                }
                Vector3f col = SPARK_RAINBOW[ps.colorIdx];
                DustParticleOptions beamDust = new DustParticleOptions(col, 2.3F);
                for (double dy = 0.0; dy <= 20.0; dy += 1.2) {
                    Vec3 pt = ps.basePos.add(0, dy, 0);
                    sl.sendParticles(beamDust, pt.x, pt.y, pt.z, 2, 0.42, 0.25, 0.42, 0);
                    if (((int) dy) % 3 == 0) {
                        sl.sendParticles(ModParticles.SPARK_RING.get(), pt.x, pt.y, pt.z, 1, 0.25, 0.1, 0.25, 0.04);
                        sl.sendParticles(ModParticles.GEMINI_STAR.get(), pt.x, pt.y, pt.z, 1, 0.4, 0.2, 0.4, 0.05);
                    }
                }
                // 3ティックごとに柱内の浮遊プレイヤー／モブへ魔法ダメージ＋吹き上げ
                if (ps.ticksLeft % 3 == 0) {
                    AABB colBox = new AABB(
                            ps.basePos.x - 1.35, ps.basePos.y - 1.0, ps.basePos.z - 1.35,
                            ps.basePos.x + 1.35, ps.basePos.y + 21.0, ps.basePos.z + 1.35
                    );
                    for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, colBox, e -> e != this && e.isAlive())) {
                        hurtWithGentleKnockback(hit, 18.0F);
                    }
                }
            } else {
                it.remove();
            }
        }
    }

    /** 奈落・溶岩からの救出テレポート */
    private void rescueFromVoid() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
        this.clearFire();

        LivingEntity anchor = this.getTarget();
        if (anchor == null || !anchor.isAlive()) {
            anchor = sl.getNearestPlayer(this, 96.0);
        }
        if (anchor != null && anchor.getY() > sl.getMinBuildHeight() + 6) {
            teleportNearTarget(anchor, 7.0, 9.5, "§b✦ Gemini: 空間座標を再計算しました。奈落は通用しませんよ♪");
        } else if (this.lastSafePos != null) {
            this.teleportTo(lastSafePos.x, lastSafePos.y + 0.5, lastSafePos.z);
            spawnPortalBurst(sl, this.position().add(0, 1.0, 0));
            broadcastNearby("§b✦ Gemini: 安全座標へ緊急転送しました！");
        } else {
            int topY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition().getX(), this.blockPosition().getZ());
            this.teleportTo(this.getX(), Math.max(topY + 1, sl.getMinBuildHeight() + 64), this.getZ());
            spawnPortalBurst(sl, this.position().add(0, 1.0, 0));
        }
    }

    /** ターゲット周囲の安全座標（minDist〜maxDist）を探してテレポート */
    private void teleportNearTarget(LivingEntity target, double minDist, double maxDist, String message) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        spawnPortalBurst(sl, this.position().add(0, 1.0, 0));

        Vec3 dest = findSafeSpotNear(sl, target.position(), minDist, maxDist);
        this.teleportTo(dest.x, dest.y, dest.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
        facePoint(target.position());

        spawnPortalBurst(sl, this.position().add(0, 1.0, 0));
        sl.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.1F, 1.45F);
        if (message != null) {
            broadcastNearby(message);
        }
    }

    private Vec3 findSafeSpotNear(ServerLevel sl, Vec3 center, double minDist, double maxDist) {
        int minY = sl.getMinBuildHeight() + 5;
        for (int attempt = 0; attempt < 14; attempt++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = minDist + this.random.nextDouble() * (maxDist - minDist);
            double x = center.x + Math.cos(angle) * dist;
            double z = center.z + Math.sin(angle) * dist;
            int baseY = (int) Math.floor(center.y);

            for (int dy = 0; dy <= 5; dy++) {
                for (int sign : new int[] {1, -1}) {
                    int y = baseY + (dy == 0 ? 0 : dy * sign);
                    if (y < minY) continue;
                    BlockPos feet = BlockPos.containing(x, y, z);
                    BlockPos below = feet.below();
                    BlockPos head = feet.above();
                    if (!sl.getBlockState(below).isAir()
                            && sl.getFluidState(feet).isEmpty()
                            && sl.getBlockState(feet).getCollisionShape(sl, feet).isEmpty()
                            && sl.getBlockState(head).getCollisionShape(sl, head).isEmpty()) {
                        return new Vec3(x, y, z);
                    }
                    if (dy == 0) break;
                }
            }
        }
        double fallbackY = Math.max(center.y + 0.5, minY + 2);
        return new Vec3(center.x + 4.5, fallbackY, center.z);
    }

    private void spawnPortalBurst(ServerLevel sl, Vec3 pos) {
        spawnMagicCircle(pos.subtract(0, 0.8, 0), 2.0, COLOR_CYAN, 22);
        sl.sendParticles(ModParticles.GEMINI_STAR.get(), pos.x, pos.y, pos.z, 18, 0.7, 0.9, 0.7, 0.08);
        sl.sendParticles(ModParticles.DIGITAL_RUNE.get(), pos.x, pos.y, pos.z, 14, 0.8, 0.6, 0.8, 0.04);
    }

    private void spawnMagicCircle(Vec3 center, double radius, Vector3f color, int points) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        DustParticleOptions dust = new DustParticleOptions(color, 1.4F);
        for (int i = 0; i < points; i++) {
            double a = (Math.PI * 2.0 * i) / points;
            double x = center.x + Math.cos(a) * radius;
            double z = center.z + Math.sin(a) * radius;
            sl.sendParticles(dust, x, center.y, z, 1, 0, 0, 0, 0);
            if (i % 3 == 0) {
                sl.sendParticles(ModParticles.DIGITAL_RUNE.get(), x, center.y + 0.08, z, 1, 0, 0.02, 0, 0);
            }
            if (i % 6 == 0) {
                sl.sendParticles(ModParticles.GEMINI_STAR.get(), x, center.y + 0.15, z, 1, 0, 0.04, 0, 0);
            }
        }
    }

    // =========================================================================
    // 大技: 「Gemini Spark（ジェミニ・スパーク）」— マスタースパーク風・虹色極太ビーム
    // =========================================================================
    private void startGeminiSpark(LivingEntity target) {
        this.sparkChargeTicks = 28;
        this.sparkFireTicks = 0;
        Vec3 start = this.position().add(0, 1.5, 0);
        Vec3 d = target.position().add(0, 1.0, 0).subtract(start);
        this.sparkDir = d.lengthSqr() > 0.001 ? d.normalize() : this.getLookAngle();
        if (this.sparkBeam != null) {
            this.sparkBeam.discard();
        }
        this.sparkBeam = new GeminiSparkBeamEntity(this.level(), this, start, this.sparkDir, 38.0F, 1.0F, 28, 36, true);
        this.level().addFreshEntity(this.sparkBeam);
        triggerAnimState(1, 70);
        broadcastNearby("§b§l✦ Gemini: 「Gemini Spark (ジェミニ・スパーク) ✦」――全トークン収束！");
        this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.6F, 1.35F);
        this.level().playSound(null, this.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.9F, 1.5F);
    }

    private void tickGeminiSparkCharge(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        this.getNavigation().stop();

        Vec3 start = this.position().add(0, 1.5, 0);
        if (sparkChargeTicks > 6) {
            Vec3 d = target.position().add(0, 1.0, 0).subtract(start);
            if (d.lengthSqr() > 0.001) {
                this.sparkDir = d.normalize();
            }
        }

        if (this.sparkBeam != null && this.sparkBeam.isAlive()) {
            this.sparkBeam.syncState(start, this.sparkDir, sparkChargeTicks, 36);
        }

        // 発射口の小さな星エフェクトのみ（本体は3Dビームモデルが描画）
        Vec3 muzzle = start.add(sparkDir.scale(1.2));
        if (sparkChargeTicks % 3 == 0) {
            sl.sendParticles(ModParticles.GEMINI_STAR.get(), muzzle.x, muzzle.y, muzzle.z, 3, 0.5, 0.5, 0.5, 0.04);
        }

        sparkChargeTicks--;
        if (sparkChargeTicks <= 0) {
            this.sparkFireTicks = 36;
            sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.0F, 1.15F);
            sl.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 1.35F);
        }
    }

    private void tickGeminiSparkFire(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        this.getNavigation().stop();

        Vec3 start = this.position().add(0, 1.5, 0);
        if (this.sparkBeam != null && this.sparkBeam.isAlive()) {
            this.sparkBeam.syncState(start, this.sparkDir, 0, sparkFireTicks);
        }

        double beamLen = 38.0;
        double beamRadius = 2.45;

        if (sparkFireTicks % 6 == 0) {
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.4F, 1.1F + (sparkFireTicks % 3) * 0.15F);
        }

        if (sparkFireTicks % 4 == 0) {
            for (double d = 2.0; d <= beamLen; d += 2.0) {
                Vec3 pt = start.add(sparkDir.scale(d));
                AABB box = new AABB(
                        pt.x - beamRadius, pt.y - beamRadius, pt.z - beamRadius,
                        pt.x + beamRadius, pt.y + beamRadius, pt.z + beamRadius
                );
                for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                    hurtWithGentleKnockback(hit, 14.0F);
                }
            }
        }

        sparkFireTicks--;
        if (sparkFireTicks <= 0 && this.sparkBeam != null) {
            this.sparkBeam.discard();
            this.sparkBeam = null;
        }
    }

    /** 魔法1: 通常デジタル魔法陣レーザー（詠唱開始） */
    private void startDigitalBeam(LivingEntity target) {
        this.beamChargeTicks = 18;
        this.beamTargetPos = target.position().add(0, 1.0, 0);
        triggerAnimState(1, 32);
        this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.9F, 1.65F);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 2.3, COLOR_CYAN, 22);
    }

    /** 魔法1: 通常レーザー詠唱チャージ＆発射 */
    private void tickDigitalBeamCharge(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        this.getNavigation().stop();
        if (beamChargeTicks > 5) {
            this.beamTargetPos = target.position().add(0, 1.0, 0);
        }
        Vec3 start = this.position().add(0, 1.5, 0);
        Vec3 dir = beamTargetPos.subtract(start);
        Vec3 norm = dir.lengthSqr() > 0.001 ? dir.normalize() : this.getLookAngle();
        Vec3 circleCenter = start.add(norm.scale(1.5));

        sl.sendParticles(ModParticles.SPARK_RING.get(), circleCenter.x, circleCenter.y, circleCenter.z, 3, 0.25, 0.25, 0.25, 0.01);
        for (int i = 2; i <= 12; i += 2) {
            Vec3 p = start.add(norm.scale(i * 1.5));
            sl.sendParticles(ModParticles.GEMINI_STAR.get(), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }

        beamChargeTicks--;
        if (beamChargeTicks <= 0) {
            sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.0F, 1.6F);
            DustParticleOptions beamBlue = new DustParticleOptions(COLOR_BLUE, 1.9F);
            DustParticleOptions beamPink = new DustParticleOptions(COLOR_PINK, 1.5F);
            for (double d = 1.5; d <= 30.0; d += 0.65) {
                Vec3 pt = start.add(norm.scale(d));
                sl.sendParticles(beamBlue, pt.x, pt.y, pt.z, 2, 0.08, 0.08, 0.08, 0);
                if (((int) d) % 2 == 0) {
                    sl.sendParticles(beamPink, pt.x, pt.y, pt.z, 1, 0.10, 0.10, 0.10, 0);
                    sl.sendParticles(ModParticles.GEMINI_STAR.get(), pt.x, pt.y, pt.z, 1, 0.05, 0.05, 0.05, 0);
                }
                AABB box = new AABB(pt.x - 0.85, pt.y - 0.85, pt.z - 0.85, pt.x + 0.85, pt.y + 0.85, pt.z + 0.85);
                for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                    hurtWithGentleKnockback(hit, 30.0F);
                }
            }
        }
    }

    /** 魔法2: 背面魔法陣・螺旋弾幕 */
    private void castMagicCircleBarrage(LivingEntity target) {
        triggerAnimState(1, 38);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 2.5, COLOR_PURPLE, 24);
        Vec3 forward = target.position().subtract(this.position()).normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x).normalize();
        Vec3 center = this.position().add(0, 2.0, 0).subtract(forward.scale(0.8));
        Vec3 aim = target.position().add(0, 1.0, 0);

        int count = getPhase() == 3 ? 12 : 8;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double r = 2.2;
            Vec3 spawnPos = center.add(right.scale(Math.cos(angle) * r)).add(0, Math.sin(angle) * r, 0);
            ColorfulKnifeEntity shard = new ColorfulKnifeEntity(
                    this.level(), this, spawnPos, aim, i % 5, 10 + i * 2
            );
            this.level().addFreshEntity(shard);
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.3F, 1.3F);
    }

    /** 魔法3: 上空魔法陣「トークン・レイン」 */
    private void castTokenRain(LivingEntity target) {
        triggerAnimState(1, 40);
        Vec3 targetBase = target.position();
        Vec3 skyCenter = targetBase.add(0, 8.5, 0);
        spawnMagicCircle(targetBase.add(0, 0.15, 0), 4.0, COLOR_GOLD, 28);
        spawnMagicCircle(skyCenter, 4.0, COLOR_CYAN, 28);

        int count = getPhase() == 3 ? 12 : 9;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double r = (i == 0) ? 0.0 : (1.5 + (i % 3) * 0.9);
            Vec3 from = skyCenter.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
            Vec3 to = targetBase.add(Math.cos(angle) * r, 0.2, Math.sin(angle) * r);
            ColorfulKnifeEntity spear = new ColorfulKnifeEntity(
                    this.level(), this, from, to, i % 5, 18 + (i % 4) * 3
            );
            this.level().addFreshEntity(spear);
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.HOSTILE, 1.3F, 1.4F);
    }

    /** 魔法4: ファンネル展開・弧状一斉射撃 */
    private void castKnifeFan(LivingEntity target) {
        triggerAnimState(1, 32);
        Vec3 forward = target.position().subtract(this.position()).normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x).normalize();
        Vec3 base = this.position().add(0, 1.8, 0);
        Vec3 aim = target.position().add(0, 1.0, 0);

        int half = getPhase() == 3 ? 3 : 2;
        for (int i = -half; i <= half; i++) {
            Vec3 spawnPos = base.add(right.scale(i * 1.15)).add(0, 0.4 - Math.abs(i) * 0.15, 0);
            Vec3 aimOffset = aim.add(right.scale(i * 0.45));
            ColorfulKnifeEntity knife = new ColorfulKnifeEntity(
                    this.level(), this, spawnPos, aimOffset, Math.abs(i) % 5, 8 + Math.abs(i) * 3
            );
            this.level().addFreshEntity(knife);
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.1F, 1.55F);
    }

    /** 大技1: 一時停止 ⏸ ＋ 魔法陣ナイフ設置 */
    private void castTimePauseKnives(LivingEntity target) {
        triggerAnimState(1, 55);
        broadcastNearby("§b§lGemini: 「一時停止 ⏸」――世界を止めて色とりどりのデジタルナイフを展開します。");
        this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 0.7F);

        for (LivingEntity p : getDebuffTargets(36.0)) {
            p.addEffect(new MobEffectInstance(ModEffects.TIME_PAUSE.get(), 60, 0));
        }

        Vec3 center = target.position().add(0, 1.1, 0);
        spawnMagicCircle(target.position().add(0, 0.15, 0), 5.5, COLOR_CYAN, 36);
        int count = getPhase() == 3 ? 20 : 16;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double radius = 5.5;
            double kx = center.x + Math.cos(angle) * radius;
            double ky = center.y + 0.8 + (i % 3) * 0.5;
            double kz = center.z + Math.sin(angle) * radius;
            ColorfulKnifeEntity knife = new ColorfulKnifeEntity(
                    this.level(), this, new Vec3(kx, ky, kz), center, i % 5, 62
            );
            this.level().addFreshEntity(knife);
        }
    }

    /** 大技2: 領域展開《無限コンテキスト》 */
    private void castInfiniteContext() {
        triggerAnimState(1, 55);
        broadcastNearby("§d§lGemini: 領域展開――《無限コンテキスト (1,000,000 トークン)》！");
        this.level().playSound(null, this.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.2F, 1.1F);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 8.0, COLOR_PINK, 44);
        spawnMagicCircle(this.position().add(0, 2.5, 0), 6.0, COLOR_PURPLE, 32);
        for (LivingEntity p : getDebuffTargets(36.0)) {
            p.addEffect(new MobEffectInstance(ModEffects.INFO_OVERFLOW.get(), 140, 0));
        }
    }

    private void castNoPermission(LivingEntity target) {
        triggerAnimState(2, 35);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 2.2, COLOR_BLUE, 20);
        spawnMagicCircle(target.position().add(0, 0.2, 0), 2.0, COLOR_BLUE, 20);
        broadcastNearby("§9Gemini: あなたの権限を「閲覧のみ」に変更しました。");
        for (LivingEntity p : getDebuffTargets(32.0)) {
            p.addEffect(new MobEffectInstance(ModEffects.NO_PERMISSION.get(), 120, 0));
        }
    }

    private void castStorageFull(LivingEntity target) {
        triggerAnimState(2, 35);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 2.2, COLOR_GOLD, 20);
        spawnMagicCircle(target.position().add(0, 0.2, 0), 2.0, COLOR_GOLD, 20);
        broadcastNearby("§eGemini: ストレージ容量がいっぱいです！本で埋め尽くしますね♪");
        for (LivingEntity p : getDebuffTargets(32.0)) {
            p.addEffect(new MobEffectInstance(ModEffects.STORAGE_FULL.get(), 140, 0));
        }
    }

    private void castRewind(LivingEntity target) {
        triggerAnimState(1, 35);
        spawnMagicCircle(this.position().add(0, 0.2, 0), 2.2, COLOR_PINK, 20);
        spawnMagicCircle(target.position().add(0, 0.2, 0), 2.0, COLOR_PINK, 20);
        broadcastNearby("§cGemini: 「巻き戻し ⏪」を適用します。");
        for (LivingEntity p : getDebuffTargets(32.0)) {
            p.addEffect(new MobEffectInstance(ModEffects.REWIND.get(), 200, 0));
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.SPARKLE_CORE.get(), 1));
        this.spawnAtLocation(new ItemStack(ModItems.GOOGLE_WALLET.get(), 12));
        broadcastNearby("§b✦ Gemini: 出力が完了しました。見事な勝利です！ ✦");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (this.isDeadOrDying()) {
                return state.setAndContinue(DEFEAT_ANIM);
            }
            int st = this.entityData.get(ANIM_STATE);
            if (st == 1) return state.setAndContinue(CAST_ANIM);
            if (st == 2) return state.setAndContinue(LAUGH_ANIM);
            if (state.isMoving()) {
                return state.setAndContinue(st == 3 ? RUN_ANIM : WALK_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    private static class DigitalMageMovementGoal extends Goal {
        private final GeminiBossEntity boss;
        private int strafeTicks = 0;
        private boolean strafeLeft = false;

        public DigitalMageMovementGoal(GeminiBossEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = boss.getTarget();
            if (target == null) return;

            boss.getLookControl().setLookAt(target, 45.0F, 45.0F);
            if (boss.beamChargeTicks > 0 || boss.sparkChargeTicks > 0 || boss.sparkFireTicks > 0) {
                boss.getNavigation().stop();
                return;
            }

            double distSq = boss.distanceToSqr(target);
            if (++strafeTicks >= 45) {
                strafeTicks = 0;
                if (boss.getRandom().nextFloat() < 0.5F) {
                    strafeLeft = !strafeLeft;
                }
            }

            double speed = boss.flashMode ? 1.10D : 0.92D;
            if (distSq > 11.5 * 11.5) {
                boss.getNavigation().moveTo(target, speed);
            } else if (distSq < 5.0 * 5.0) {
                boss.getNavigation().stop();
                boss.getMoveControl().strafe(-0.55F, strafeLeft ? 0.55F : -0.55F);
            } else {
                boss.getNavigation().stop();
                boss.getMoveControl().strafe(0.0F, strafeLeft ? 0.60F : -0.60F);
            }
        }
    }
}
