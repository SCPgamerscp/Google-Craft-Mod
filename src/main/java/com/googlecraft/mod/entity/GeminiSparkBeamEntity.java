package com.googlecraft.mod.entity;

import com.googlecraft.mod.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class GeminiSparkBeamEntity extends Entity {
    private static final EntityDataAccessor<Float> DIR_X = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DIR_Y = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DIR_Z = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CHARGE_TICKS = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FIRE_TICKS = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_CHARGE = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_FIRE = SynchedEntityData.defineId(GeminiSparkBeamEntity.class, EntityDataSerializers.INT);

    private LivingEntity owner;
    private boolean followOwner = false;

    public GeminiSparkBeamEntity(EntityType<? extends GeminiSparkBeamEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public GeminiSparkBeamEntity(Level level, LivingEntity owner, Vec3 pos, Vec3 dir,
                                 float length, float scale, int chargeTicks, int fireTicks, boolean followOwner) {
        this(ModEntities.GEMINI_SPARK_BEAM.get(), level);
        this.owner = owner;
        this.followOwner = followOwner;
        this.setPos(pos.x, pos.y, pos.z);
        setBeamDir(dir);
        this.entityData.set(LENGTH, length);
        this.entityData.set(SCALE, scale);
        this.entityData.set(CHARGE_TICKS, chargeTicks);
        this.entityData.set(FIRE_TICKS, fireTicks);
        this.entityData.set(MAX_CHARGE, Math.max(1, chargeTicks));
        this.entityData.set(MAX_FIRE, Math.max(1, fireTicks));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DIR_X, 0.0F);
        this.entityData.define(DIR_Y, 0.0F);
        this.entityData.define(DIR_Z, 1.0F);
        this.entityData.define(LENGTH, 36.0F);
        this.entityData.define(SCALE, 1.0F);
        this.entityData.define(CHARGE_TICKS, 0);
        this.entityData.define(FIRE_TICKS, 0);
        this.entityData.define(MAX_CHARGE, 28);
        this.entityData.define(MAX_FIRE, 36);
    }

    public void setBeamDir(Vec3 dir) {
        Vec3 norm = dir.lengthSqr() > 1.0e-5 ? dir.normalize() : new Vec3(0, 0, 1);
        this.entityData.set(DIR_X, (float) norm.x);
        this.entityData.set(DIR_Y, (float) norm.y);
        this.entityData.set(DIR_Z, (float) norm.z);
    }

    public Vec3 getBeamDir() {
        return new Vec3(this.entityData.get(DIR_X), this.entityData.get(DIR_Y), this.entityData.get(DIR_Z));
    }

    public float getBeamLength() {
        return this.entityData.get(LENGTH);
    }

    public float getBeamScale() {
        return this.entityData.get(SCALE);
    }

    public int getChargeTicks() {
        return this.entityData.get(CHARGE_TICKS);
    }

    public int getFireTicks() {
        return this.entityData.get(FIRE_TICKS);
    }

    public int getMaxCharge() {
        return this.entityData.get(MAX_CHARGE);
    }

    public int getMaxFire() {
        return this.entityData.get(MAX_FIRE);
    }

    public void syncState(Vec3 pos, Vec3 dir, int chargeTicks, int fireTicks) {
        this.setPos(pos.x, pos.y, pos.z);
        setBeamDir(dir);
        this.entityData.set(CHARGE_TICKS, chargeTicks);
        this.entityData.set(FIRE_TICKS, fireTicks);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        if (followOwner && (owner == null || !owner.isAlive())) {
            this.discard();
            return;
        }

        int charge = getChargeTicks();
        int fire = getFireTicks();
        if (!followOwner) {
            if (charge > 0) {
                this.entityData.set(CHARGE_TICKS, charge - 1);
            } else if (fire > 0) {
                this.entityData.set(FIRE_TICKS, fire - 1);
            } else {
                this.discard();
            }
        } else if (charge <= 0 && fire <= 0) {
            this.discard();
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        Vec3 p = this.position();
        Vec3 end = p.add(getBeamDir().scale(getBeamLength()));
        return new AABB(p, end).inflate(4.5 * getBeamScale());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(LENGTH, tag.getFloat("Len"));
        this.entityData.set(SCALE, tag.getFloat("Scale"));
        this.entityData.set(CHARGE_TICKS, tag.getInt("Charge"));
        this.entityData.set(FIRE_TICKS, tag.getInt("Fire"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Len", getBeamLength());
        tag.putFloat("Scale", getBeamScale());
        tag.putInt("Charge", getChargeTicks());
        tag.putInt("Fire", getFireTicks());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
