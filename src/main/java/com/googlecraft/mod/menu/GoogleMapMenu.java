package com.googlecraft.mod.menu;

import com.googlecraft.mod.registry.ModMenus;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class GoogleMapMenu extends AbstractContainerMenu {
    public record MapTarget(
            String label,
            @Nullable TagKey<Structure> tag,
            @Nullable ResourceLocation structureId,
            ResourceKey<Level> dimension,
            MapDecoration.Type icon
    ) {}

    public static final List<MapTarget> TARGETS = List.of(
            // Overworld
            new MapTarget("埋もれた宝", StructureTags.ON_TREASURE_MAPS, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("森の洋館", StructureTags.ON_WOODLAND_EXPLORER_MAPS, null, Level.OVERWORLD, MapDecoration.Type.MANSION),
            new MapTarget("海底神殿", StructureTags.ON_OCEAN_EXPLORER_MAPS, null, Level.OVERWORLD, MapDecoration.Type.MONUMENT),
            new MapTarget("古代都市", null, new ResourceLocation("minecraft", "ancient_city"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("要塞 (エンドポータル)", StructureTags.EYE_OF_ENDER_LOCATED, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("村", StructureTags.VILLAGE, null, Level.OVERWORLD, MapDecoration.Type.TARGET_X),
            new MapTarget("ピリジャーの前哨基地", null, new ResourceLocation("minecraft", "pillager_outpost"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("砂漠のピラミッド", null, new ResourceLocation("minecraft", "desert_pyramid"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("ジャングルの寺院", null, new ResourceLocation("minecraft", "jungle_pyramid"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("魔女の家", null, new ResourceLocation("minecraft", "swamp_hut"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("イグルー", null, new ResourceLocation("minecraft", "igloo"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("旅路の遺跡", null, new ResourceLocation("minecraft", "trail_ruins"), Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("難破船", StructureTags.SHIPWRECK, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("海底遺跡", StructureTags.OCEAN_RUIN, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("廃坑", StructureTags.MINESHAFT, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            new MapTarget("荒廃したポータル", StructureTags.RUINED_PORTAL, null, Level.OVERWORLD, MapDecoration.Type.RED_X),
            // Nether
            new MapTarget("[ネザー] ネザー要塞", null, new ResourceLocation("minecraft", "fortress"), Level.NETHER, MapDecoration.Type.RED_X),
            new MapTarget("[ネザー] 砦の遺跡", null, new ResourceLocation("minecraft", "bastion_remnant"), Level.NETHER, MapDecoration.Type.RED_X),
            // End
            new MapTarget("[エンド] エンドシティ", null, new ResourceLocation("minecraft", "end_city"), Level.END, MapDecoration.Type.RED_X)
    );

    public GoogleMapMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv);
    }

    public GoogleMapMenu(int id, Inventory inv) {
        super(ModMenus.GOOGLE_MAP_MENU.get(), id);
    }

    public void teleportHome(ServerPlayer player) {
        BlockPos respawnPos = player.getRespawnPosition();
        ServerLevel targetLevel = player.server.getLevel(player.getRespawnDimension());
        if (targetLevel == null) {
            targetLevel = player.server.overworld();
        }
        if (respawnPos == null) {
            respawnPos = targetLevel.getSharedSpawnPos();
        }
        player.teleportTo(targetLevel, respawnPos.getX() + 0.5, respawnPos.getY() + 0.5, respawnPos.getZ() + 0.5, player.getYRot(), player.getXRot());
        targetLevel.playSound(null, respawnPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.literal("§a[Google マップ] 自宅リスポーン地点へ帰還しました！"), true);
    }

    public void locateAndGiveMap(ServerPlayer player, int targetIndex) {
        if (targetIndex < 0 || targetIndex >= TARGETS.size()) return;
        MapTarget target = TARGETS.get(targetIndex);
        ServerLevel targetLevel = player.server.getLevel(target.dimension());
        if (targetLevel == null) {
            targetLevel = player.serverLevel();
        }

        BlockPos searchOrigin = player.blockPosition();
        if (player.level().dimension() == Level.OVERWORLD && target.dimension() == Level.NETHER) {
            searchOrigin = new BlockPos(searchOrigin.getX() / 8, 64, searchOrigin.getZ() / 8);
        } else if (player.level().dimension() == Level.NETHER && target.dimension() == Level.OVERWORLD) {
            searchOrigin = new BlockPos(searchOrigin.getX() * 8, 64, searchOrigin.getZ() * 8);
        } else if (player.level().dimension() != target.dimension() && target.dimension() == Level.END) {
            searchOrigin = new BlockPos(0, 64, 0);
        }

        BlockPos found = null;
        if (target.tag() != null) {
            found = targetLevel.findNearestMapStructure(target.tag(), searchOrigin, 100, false);
        } else if (target.structureId() != null) {
            Registry<Structure> reg = targetLevel.registryAccess().registryOrThrow(Registries.STRUCTURE);
            Optional<Holder.Reference<Structure>> holder = reg.getHolder(ResourceKey.create(Registries.STRUCTURE, target.structureId()));
            if (holder.isPresent()) {
                Pair<BlockPos, Holder<Structure>> res = targetLevel.getChunkSource().getGenerator()
                        .findNearestMapStructure(targetLevel, HolderSet.direct(holder.get()), searchOrigin, 100, false);
                if (res != null) {
                    found = res.getFirst();
                }
            }
        }

        if (found == null) {
            player.displayClientMessage(Component.literal("§c[Google マップ] 付近に「" + target.label() + "」が見つかりませんでした"), true);
            return;
        }

        ItemStack mapStack = MapItem.create(targetLevel, found.getX(), found.getZ(), (byte) 2, true, true);
        if (target.dimension() == Level.OVERWORLD) {
            MapItem.renderBiomePreviewMap(targetLevel, mapStack);
        }
        MapItemSavedData.addTargetDecoration(mapStack, found, "+", target.icon());
        mapStack.setHoverName(Component.literal("§b[Google マップ] " + target.label() + " (" + found.getX() + ", " + found.getZ() + ")"));

        if (!player.getInventory().add(mapStack)) {
            player.drop(mapStack, false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(
                Component.literal("§a[Google マップ] " + target.label() + " を発見！ X=" + found.getX() + ", Z=" + found.getZ()),
                false
        );
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        return true;
    }
}
