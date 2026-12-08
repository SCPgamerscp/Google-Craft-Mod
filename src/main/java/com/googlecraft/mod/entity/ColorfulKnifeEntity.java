package com.googlecraft.mod.entity;

import com.googlecraft.mod.registry.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

public class ColorfulKnifeEntity extends Projectile {
    private static final EntityDataAccessor<Integer> COLOR_INDEX =
            SynchedEntityData.defineId(ColorfulKnifeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WAIT_TICKS =
            SynchedEntityData.defineId(ColorfulKnifeEntity.class, EntityDataSerializers.INT);

    private static final Vector3f[] COLORS = new Vector3f[] {
            new Vector3f(0.26F, 0.52F, 0.96F), // Blue
            new Vector3f(0.92F, 0.26F, 0.21F), // Red
            new Vector3f(0.98F, 0.74F, 0.02F), // Yellow
            new Vector3f(0.20F, 0.66F, 0.33F), // Green
            new Vector3f(0.58F, 0.20F, 0.90F)  // Purple
    };

    private Vec3 launchVel = Vec3.ZERO;
    private int life = 0;

    public ColorfulKnifeEntity(EntityType<? extends ColorfulKnifeEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public ColorfulKnifeEntity(Level level, LivingEntity owner, Vec3 pos, Vec3 targetPos, int colorIndex, int waitTicks) {
        this(ModEntities.COLORFUL_KNIFE.get(), level);
        this.setOwner(owner);
        this.setPos(pos.x, pos.y, pos.z);
        this.entityData.set(COLOR_INDEX, Math.floorMod(colorIndex, COLORS.length));
        this.entityData.set(WAIT_TICKS, waitTicks);
        Vec3 dir = targetPos.subtract(pos);
        this.launchVel = dir.lengthSqr() > 0.0001 ? dir.normalize().scale(1.65) : new Vec3(0, 0, 1.5);
        this.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(COLOR_INDEX, 0);
        this.entityData.define(WAIT_TICKS, 0);
    }

    public int getColorIndex() {
        return this.entityData.get(COLOR_INDEX);
    }

    public Vector3f getRgb() {
        return COLORS[Math.floorMod(getColorIndex(), COLORS.length)];
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life > 180) {
            this.discard();
            return;
        }
        int wait = this.entityData.get(WAIT_TICKS);
        if (this.level().isClientSide) {
            this.level().addParticle(new DustParticleOptions(getRgb(), 1.35F), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            if (wait > 0 && life % 3 == 0) {
                this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0, 0.01, 0);
            }
            return;
        }
        if (wait > 0) {
            this.entityData.set(WAIT_TICKS, wait - 1);
            this.setDeltaMovement(Vec3.ZERO);
            if (wait == 1) {
                this.setDeltaMovement(this.launchVel);
            }
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
        }
        Vec3 vel = this.getDeltaMovement();
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) return;
        Vec3 before = target.getDeltaMovement();
        if (target.hurt(this.damageSources().indirectMagic(this, owner), 30.0F)) {
            Vec3 delta = target.getDeltaMovement().subtract(before);
            target.setDeltaMovement(before.add(delta.x * 0.25, Math.min(delta.y * 0.25, 0.08), delta.z * 0.25));
            target.hurtMarked = true;
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Color", getColorIndex());
        tag.putInt("Wait", this.entityData.get(WAIT_TICKS));
        tag.putDouble("LX", launchVel.x);
        tag.putDouble("LY", launchVel.y);
        tag.putDouble("LZ", launchVel.z);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(COLOR_INDEX, tag.getInt("Color"));
        this.entityData.set(WAIT_TICKS, tag.getInt("Wait"));
        this.launchVel = new Vec3(tag.getDouble("LX"), tag.getDouble("LY"), tag.getDouble("LZ"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
