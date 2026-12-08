package com.googlecraft.mod.block;

import com.googlecraft.mod.menu.NotebookLMMenu;
import com.googlecraft.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class NotebookLMTableBlock extends Block {
    public static final int DETECTION_RADIUS = 100;

    public NotebookLMTableBlock(Properties properties) {
        super(properties);
    }

    /**
     * 半径100ブロック (201x201x201) 内の NotebookLM 本棚を
     * チャンクセクションのパレット判定で高速・低負荷にカウントする。
     */
    public static int countNearbyBookshelves(Level level, BlockPos origin) {
        Block target = ModBlocks.NOTEBOOKLM_BOOKSHELF.get();
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        int minChunkX = (ox - DETECTION_RADIUS) >> 4;
        int maxChunkX = (ox + DETECTION_RADIUS) >> 4;
        int minChunkZ = (oz - DETECTION_RADIUS) >> 4;
        int maxChunkZ = (oz + DETECTION_RADIUS) >> 4;

        int count = 0;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;

                LevelChunkSection[] sections = chunk.getSections();
                int minSection = chunk.getMinSection();
                int baseX = cx << 4;
                int baseZ = cz << 4;

                for (int sIdx = 0; sIdx < sections.length; sIdx++) {
                    LevelChunkSection section = sections[sIdx];
                    if (section == null || section.hasOnlyAir()) continue;

                    int baseY = (minSection + sIdx) << 4;
                    if (baseY + 15 < oy - DETECTION_RADIUS || baseY > oy + DETECTION_RADIUS) continue;

                    // パレットに本棚が含まれないセクションは即スキップ (超高速)
                    if (!section.maybeHas(state -> state.is(target))) continue;

                    for (int ly = 0; ly < 16; ly++) {
                        int wy = baseY + ly;
                        if (Math.abs(wy - oy) > DETECTION_RADIUS) continue;
                        for (int lz = 0; lz < 16; lz++) {
                            int wz = baseZ + lz;
                            if (Math.abs(wz - oz) > DETECTION_RADIUS) continue;
                            for (int lx = 0; lx < 16; lx++) {
                                int wx = baseX + lx;
                                if (Math.abs(wx - ox) > DETECTION_RADIUS) continue;
                                if (section.getBlockState(lx, ly, lz).is(target)) {
                                    count++;
                                }
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            int bookshelves = countNearbyBookshelves(level, pos);
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                            (id, inv, p) -> new NotebookLMMenu(id, inv, pos, bookshelves),
                            Component.translatable("block.googlecraft.notebooklm_table")
                    ),
                    buf -> {
                        buf.writeBlockPos(pos);
                        buf.writeInt(bookshelves);
                    }
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
