package com.googlecraft.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class MobPhotoItem extends Item {
    public MobPhotoItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("EntityId")) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            Optional<EntityType<?>> optType = EntityType.byString(tag.getString("EntityId"));
            if (optType.isEmpty()) {
                return InteractionResult.FAIL;
            }
            Entity entity = optType.get().create(serverLevel);
            if (entity == null) {
                return InteractionResult.FAIL;
            }
            if (tag.contains("EntityData")) {
                entity.load(tag.getCompound("EntityData").copy());
            }
            BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
            entity.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
            serverLevel.addFreshEntity(entity);
            serverLevel.playSound(null, spawnPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);

            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("EntityName")) {
            tooltip.add(Component.literal("被写体: " + tag.getString("EntityName")).withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.literal("地面を右クリックして実体化").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("空の写真 (Google フォトカメラで撮影してください)").withStyle(ChatFormatting.GRAY));
        }
    }
}
