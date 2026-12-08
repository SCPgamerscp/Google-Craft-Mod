package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.block.NotebookLMBookshelfBlock;
import com.googlecraft.mod.block.NotebookLMTableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GoogleCraftMod.MOD_ID);

    public static final RegistryObject<Block> NOTEBOOKLM_BOOKSHELF = BLOCKS.register(
            "notebooklm_bookshelf",
            () -> new NotebookLMBookshelfBlock(BlockBehaviour.Properties.copy(Blocks.BOOKSHELF).strength(2.5F))
    );

    public static final RegistryObject<Block> NOTEBOOKLM_TABLE = BLOCKS.register(
            "notebooklm_table",
            () -> new NotebookLMTableBlock(BlockBehaviour.Properties.copy(Blocks.ENCHANTING_TABLE).strength(5.0F, 1200.0F))
    );
}
