package com.googlecraft.mod.event;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.effect.AttackMultiplierEffect;
import com.googlecraft.mod.entity.ColorfulKnifeEntity;
import com.googlecraft.mod.entity.GeminiBossEntity;
import com.googlecraft.mod.entity.GeminiSparkBeamEntity;
import com.googlecraft.mod.registry.ModEffects;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = GoogleCraftMod.MOD_ID)
public class ModEvents {
    private static final String BACKUP_KEY = "GoogleCraftStorageBackup";
    private static final double TIME_PAUSE_RADIUS = 64.0D;

    private record RewindSnap(double x, double y, double z, float health) {}
    private record FrozenPlayerState(Vec3 pos, float yRot, float xRot, boolean wasNoGravity) {}
    private record FrozenEntityState(Vec3 pos, Vec3 vel, float yRot, float xRot, boolean wasNoGravity, boolean wasNoAi) {}

    private static final Map<UUID, Deque<RewindSnap>> REWIND_HISTORY = new HashMap<>();
    private static final Map<UUID, FrozenPlayerState> FROZEN_PLAYERS = new HashMap<>();
    // ディメンションごとに管理して、ネザー/エンドのTickでオーバーワールドの凍結リストが消えないようにする
    private static final Map<ResourceKey<Level>, Map<UUID, FrozenEntityState>> FROZEN_ENTITIES = new HashMap<>();
    // 個別に TIME_PAUSE デバフを付与されたモブ（コマンドやボス技由来）
    private static final Map<UUID, FrozenEntityState> FROZEN_MOBS = new HashMap<>();
    private static final Map<UUID, Integer> RAM_LOAD = new HashMap<>();

    public static void restoreStorageIfBackedUp(Player player, boolean notify) {
        CompoundTag pdata = player.getPersistentData();
        if (!pdata.contains(BACKUP_KEY, Tag.TAG_LIST)) return;

        ListTag list = pdata.getList(BACKUP_KEY, Tag.TAG_COMPOUND);
        Inventory inv = player.getInventory();
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < 36) {
                inv.setItem(slot, ItemStack.of(entry));
            }
        }
        pdata.remove(BACKUP_KEY);
        inv.setChanged();
        if (notify) {
            player.displayClientMessage(Component.literal("§a[Google ドライブ] ストレージが正常に復元されました！"), true);
        }
    }

    private static void applyStorageFull(ServerPlayer player) {
        CompoundTag pdata = player.getPersistentData();
        Inventory inv = player.getInventory();
        if (!pdata.contains(BACKUP_KEY, Tag.TAG_LIST)) {
            ListTag list = new ListTag();
            for (int i = 0; i < 36; i++) {
                ItemStack s = inv.getItem(i);
                if (!s.isEmpty()) {
                    CompoundTag entry = new CompoundTag();
                    entry.putInt("Slot", i);
                    s.save(entry);
                    list.add(entry);
                }
            }
            pdata.put(BACKUP_KEY, list);
            player.displayClientMessage(Component.literal("§e[Google ドライブ] ストレージ容量圧迫！全スロットが本で埋まった！"), true);
        }

        if (player.tickCount % 4 == 0) {
            for (int i = 0; i < 36; i++) {
                ItemStack s = inv.getItem(i);
                if (!s.is(Items.BOOK) || s.getCount() < 64) {
                    inv.setItem(i, new ItemStack(Items.BOOK, 64));
                }
            }
            inv.setChanged();
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.level instanceof ServerLevel level)) return;

        Map<UUID, FrozenEntityState> dimMap = FROZEN_ENTITIES.computeIfAbsent(level.dimension(), k -> new HashMap<>());

        List<ServerPlayer> pausedPlayers = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            if (p.hasEffect(ModEffects.TIME_PAUSE.get())) {
                pausedPlayers.add(p);
            }
        }

        Set<UUID> currentlyFrozen = new HashSet<>();
        for (ServerPlayer p : pausedPlayers) {
            AABB box = p.getBoundingBox().inflate(TIME_PAUSE_RADIUS);
            List<Entity> nearby = level.getEntities((Entity) null, box,
                    e -> !(e instanceof Player) && !(e instanceof GeminiBossEntity)
                            && !(e instanceof ColorfulKnifeEntity) && !(e instanceof GeminiSparkBeamEntity)
                            && e.isAlive());
            for (Entity entity : nearby) {
                UUID eid = entity.getUUID();
                currentlyFrozen.add(eid);
                FrozenEntityState st = dimMap.computeIfAbsent(eid, k -> {
                    boolean noAi = entity instanceof Mob m && m.isNoAi();
                    return new FrozenEntityState(
                            entity.position(),
                            entity.getDeltaMovement(),
                            entity.getYRot(),
                            entity.getXRot(),
                            entity.isNoGravity(),
                            noAi
                    );
                });
                entity.setNoGravity(true);
                entity.setDeltaMovement(Vec3.ZERO);
                entity.setPos(st.pos().x, st.pos().y, st.pos().z);
                entity.setYRot(st.yRot());
                entity.setXRot(st.xRot());
                entity.hurtMarked = true;
                if (entity instanceof Mob mob) {
                    mob.setNoAi(true);
                }
            }
        }

        // このディメンション内で一時停止が解除されたエンティティを確実に復元
        if (!dimMap.isEmpty()) {
            Iterator<Map.Entry<UUID, FrozenEntityState>> it = dimMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, FrozenEntityState> entry = it.next();
                if (!currentlyFrozen.contains(entry.getKey())) {
                    Entity entity = level.getEntity(entry.getKey());
                    // 個別にTIME_PAUSEエフェクトが付いているモブはそちらに任せる
                    if (entity != null && entity.isAlive() && !FROZEN_MOBS.containsKey(entry.getKey())) {
                        FrozenEntityState st = entry.getValue();
                        entity.setNoGravity(st.wasNoGravity());
                        entity.setDeltaMovement(st.vel());
                        entity.hasImpulse = true;
                        entity.hurtMarked = true;
                        if (entity instanceof Mob mob) {
                            mob.setNoAi(st.wasNoAi());
                        }
                        level.getChunkSource().broadcast(entity, new ClientboundSetEntityMotionPacket(entity));
                    }
                    it.remove();
                }
            }
        }
    }

    /**
     * プレイヤー以外のモブ（アイアンゴーレム等やコマンド付与モブ）にも全5種のデバフ効果を発揮させる
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || entity instanceof Player) return;
        if (!(entity.level() instanceof ServerLevel sl)) return;

        UUID id = entity.getUUID();

        // 1. 一時停止 (TIME_PAUSE) — モブ単体凍結＆解除時に完全復元
        if (entity.hasEffect(ModEffects.TIME_PAUSE.get())) {
            FrozenEntityState st = FROZEN_MOBS.computeIfAbsent(id, k -> {
                boolean noAi = entity instanceof Mob m && m.isNoAi();
                return new FrozenEntityState(
                        entity.position(),
                        entity.getDeltaMovement(),
                        entity.getYRot(),
                        entity.getXRot(),
                        entity.isNoGravity(),
                        noAi
                );
            });
            entity.setNoGravity(true);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.setPos(st.pos().x, st.pos().y, st.pos().z);
            entity.setYRot(st.yRot());
            entity.setXRot(st.xRot());
            entity.hurtMarked = true;
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
            }
        } else if (FROZEN_MOBS.containsKey(id)) {
            FrozenEntityState st = FROZEN_MOBS.remove(id);
            entity.setNoGravity(st.wasNoGravity());
            entity.setDeltaMovement(st.vel());
            entity.hasImpulse = true;
            entity.hurtMarked = true;
            if (entity instanceof Mob mob) {
                mob.setNoAi(st.wasNoAi());
            }
            sl.getChunkSource().broadcast(entity, new ClientboundSetEntityMotionPacket(entity));
        }

        // 2. YouTube 巻き戻し (REWIND) — 位置と体力を3秒前に巻き戻す
        if (entity.hasEffect(ModEffects.REWIND.get())) {
            Deque<RewindSnap> q = REWIND_HISTORY.computeIfAbsent(id, k -> new ArrayDeque<>());
            if (q.isEmpty() || entity.tickCount % 10 == 0) {
                q.addLast(new RewindSnap(entity.getX(), entity.getY(), entity.getZ(), entity.getHealth()));
                while (q.size() > 7) q.removeFirst();
            }
            if (entity.tickCount % 60 == 0 && q.size() >= 2) {
                RewindSnap snap = q.peekFirst();
                if (snap != null) {
                    entity.teleportTo(snap.x(), snap.y(), snap.z());
                    entity.setHealth(Math.max(1.0F, Math.min(entity.getMaxHealth(), snap.health())));
                    sl.playSound(null, entity.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.HOSTILE, 0.85F, 1.4F);
                    sl.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1.0, entity.getZ(), 18, 0.5, 0.7, 0.5, 0.2);
                }
            }
        } else {
            REWIND_HISTORY.remove(id);
        }

        // 3. ストレージ容量圧迫 (STORAGE_FULL) — 本の重みで大幅鈍化＆弱体化＋本パーティクル噴出
        if (entity.hasEffect(ModEffects.STORAGE_FULL.get())) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 2, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 25, 1, false, false));
            if (entity.tickCount % 15 == 0) {
                sl.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BOOK)),
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.7, entity.getZ(),
                        10, 0.45, 0.45, 0.45, 0.12
                );
                sl.playSound(null, entity.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.NEUTRAL, 0.8F, 1.0F);
            }
        }

        // 4. 無量空処「情報過多」 (INFO_OVERFLOW) — 超鈍化＋RAM 100%で100魔法ダメージ
        if (entity.hasEffect(ModEffects.INFO_OVERFLOW.get())) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 4, false, false));
            int ram = RAM_LOAD.getOrDefault(id, 0) + 2;
            if (ram >= 100) {
                RAM_LOAD.put(id, 0);
                entity.hurt(entity.damageSources().magic(), 100.0F);
                sl.playSound(null, entity.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.85F, 1.35F);
                sl.sendParticles(ParticleTypes.DRAGON_BREATH, entity.getX(), entity.getY() + 1.0, entity.getZ(), 24, 0.6, 0.8, 0.6, 0.05);
            } else {
                RAM_LOAD.put(id, ram);
            }
        } else {
            RAM_LOAD.remove(id);
        }
    }

    /**
     * モブの攻撃イベントをフックし、NO_PERMISSION（閲覧のみ）や TIME_PAUSE 中の攻撃を無効化
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity living && !(living instanceof Player)) {
            if (living.hasEffect(ModEffects.TIME_PAUSE.get())) {
                event.setCanceled(true);
                return;
            }
            if (living.hasEffect(ModEffects.NO_PERMISSION.get())) {
                event.setCanceled(true);
                if (living.level() instanceof ServerLevel sl) {
                    sl.playSound(null, living.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8F, 1.25F);
                    sl.sendParticles(ParticleTypes.CRIT, living.getX(), living.getY() + living.getBbHeight() * 0.6, living.getZ(), 8, 0.35, 0.35, 0.35, 0.05);
                }
            }
        }
    }

    /**
     * 攻撃力倍化バフ: 攻撃者（プレイヤー／モブ問わず）の近接・弓/投射物・魔法・爆発など全攻撃ダメージを 2^level 倍する（自傷は除外）。
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;

        float amount = event.getAmount();
        if (amount <= 0.0F) return;

        Entity attackerEntity = event.getSource().getEntity();
        if (!(attackerEntity instanceof LivingEntity attacker)) return;
        if (attacker == target) return;

        MobEffectInstance effect = attacker.getEffect(ModEffects.ATTACK_MULTIPLIER.get());
        if (effect == null) return;

        float multiplier = AttackMultiplierEffect.getMultiplier(effect.getAmplifier());
        float boosted = amount * multiplier;
        if (!Float.isFinite(boosted) || boosted > 1.0e30F) {
            boosted = 1.0e30F;
        }
        event.setAmount(boosted);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        UUID id = player.getUUID();

        // 1. ストレージ容量圧迫
        if (player.hasEffect(ModEffects.STORAGE_FULL.get())) {
            applyStorageFull(player);
        } else if (player.getPersistentData().contains(BACKUP_KEY, Tag.TAG_LIST)) {
            restoreStorageIfBackedUp(player, true);
        }

        // 2. YouTube 巻き戻し
        if (player.tickCount % 10 == 0) {
            Deque<RewindSnap> q = REWIND_HISTORY.computeIfAbsent(id, k -> new ArrayDeque<>());
            q.addLast(new RewindSnap(player.getX(), player.getY(), player.getZ(), player.getHealth()));
            while (q.size() > 8) q.removeFirst();
        }
        if (player.hasEffect(ModEffects.REWIND.get())) {
            if (player.tickCount % 60 == 0) {
                Deque<RewindSnap> q = REWIND_HISTORY.get(id);
                if (q != null && q.size() >= 4) {
                    RewindSnap snap = q.peekFirst();
                    if (snap != null) {
                        player.teleportTo(snap.x(), snap.y(), snap.z());
                        player.setHealth(Math.max(1.0F, Math.min(player.getMaxHealth(), snap.health())));
                        player.level().playSound(null, player.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.4F);
                        player.displayClientMessage(Component.literal("§c⏪ [YouTube 巻き戻し] 位置と体力が巻き戻された！"), true);
                    }
                }
            }
        }

        // 3. 一時停止 (プレイヤー自身)
        if (player.hasEffect(ModEffects.TIME_PAUSE.get())) {
            FrozenPlayerState frozen = FROZEN_PLAYERS.computeIfAbsent(
                    id,
                    k -> new FrozenPlayerState(player.position(), player.getYRot(), player.getXRot(), player.isNoGravity())
            );
            player.setNoGravity(true);
            player.teleportTo(player.serverLevel(), frozen.pos().x, frozen.pos().y, frozen.pos().z, frozen.yRot(), frozen.xRot());
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            if (player.tickCount % 10 == 0) {
                player.displayClientMessage(Component.literal("§b⏸ 一時停止中... 周囲の矢もモブも完全に止まっている！"), true);
            }
        } else if (FROZEN_PLAYERS.containsKey(id)) {
            FrozenPlayerState prev = FROZEN_PLAYERS.remove(id);
            player.setNoGravity(prev.wasNoGravity());
            player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.4F);
            player.displayClientMessage(Component.literal("§a▶ 再生！ 時間が動き出した！"), true);
        }

        // 4. 無量空処「情報過多」
        if (player.hasEffect(ModEffects.INFO_OVERFLOW.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 4, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false));
            int ram = RAM_LOAD.getOrDefault(id, 0) + 2;
            if (ram >= 100) {
                RAM_LOAD.put(id, 0);
                float dmg = player.isBlocking() ? 30.0F : 100.0F;
                player.hurt(player.damageSources().magic(), dmg);
                player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.8F, 1.3F);
                player.displayClientMessage(Component.literal("§4§l[Out of Memory] 情報過多による特大ダメージ！"), true);
            } else {
                RAM_LOAD.put(id, ram);
                if (player.tickCount % 5 == 0) {
                    player.displayClientMessage(Component.literal("§d[無限コンテキスト] 情報過多... 脳内RAM使用率: " + ram + "%"), true);
                }
            }
        } else {
            RAM_LOAD.remove(id);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        UUID id = entity.getUUID();
        if (entity instanceof Player player) {
            restoreStorageIfBackedUp(player, false);
        }
        REWIND_HISTORY.remove(id);
        FROZEN_MOBS.remove(id);
        RAM_LOAD.remove(id);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        restoreStorageIfBackedUp(player, false);
        UUID id = player.getUUID();
        REWIND_HISTORY.remove(id);
        FrozenPlayerState prev = FROZEN_PLAYERS.remove(id);
        if (prev != null) {
            player.setNoGravity(prev.wasNoGravity());
        }
        RAM_LOAD.remove(id);
    }

    private static boolean isWeaponOrTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item instanceof TieredItem
                || item instanceof ProjectileWeaponItem
                || item instanceof TridentItem
                || item instanceof ShieldItem;
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.hasEffect(ModEffects.TIME_PAUSE.get())) {
            event.setCanceled(true);
            return;
        }
        if (player.hasEffect(ModEffects.NO_PERMISSION.get())) {
            ItemStack main = player.getMainHandItem();
            if (isWeaponOrTool(main)) {
                event.setCanceled(true);
                player.getCooldowns().addCooldown(main.getItem(), 60);
                if (!player.level().isClientSide) {
                    player.displayClientMessage(Component.literal("§c[Google ドキュメント] 権限がありません！この武器はしばらく使えません"), true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.hasEffect(ModEffects.TIME_PAUSE.get())) {
            event.setCanceled(true);
            return;
        }
        if (player.hasEffect(ModEffects.NO_PERMISSION.get())) {
            ItemStack stack = event.getItemStack();
            if (isWeaponOrTool(stack)) {
                event.setCanceled(true);
                player.getCooldowns().addCooldown(stack.getItem(), 60);
                if (!player.level().isClientSide) {
                    player.displayClientMessage(Component.literal("§c[Google ドキュメント] 権限がありません！この装備はしばらく使えません"), true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().hasEffect(ModEffects.TIME_PAUSE.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntity().hasEffect(ModEffects.TIME_PAUSE.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (event.getEntity().hasEffect(ModEffects.TIME_PAUSE.get())) {
            event.setCanceled(true);
        }
    }
}
