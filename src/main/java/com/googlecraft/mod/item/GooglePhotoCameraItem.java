package com.googlecraft.mod.item;

import com.googlecraft.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GooglePhotoCameraItem extends Item {
    public GooglePhotoCameraItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (!level.isClientSide) {
            if (target instanceof Player || target instanceof WitherBoss || target instanceof EnderDragon) {
                player.displayClientMessage(Component.literal("§cファイルサイズが大きすぎます (15GB超過のため撮影不可)"), true);
                return InteractionResult.FAIL;
            }
            ResourceLocation key = EntityType.getKey(target.getType());
            CompoundTag entityData = new CompoundTag();
            target.saveWithoutId(entityData);
            entityData.remove("UUID");
            entityData.remove("Pos");
            entityData.remove("Motion");
            entityData.remove("Rotation");
            entityData.remove("Dimension");

            ItemStack photo = new ItemStack(ModItems.MOB_PHOTO.get());
            CompoundTag tag = photo.getOrCreateTag();
            tag.putString("EntityId", key.toString());
            tag.putString("EntityName", target.getDisplayName().getString());
            tag.put("EntityData", entityData);

            if (!player.getInventory().add(photo)) {
                player.drop(photo, false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.get(), SoundSource.PLAYERS, 1.0F, 1.4F);
            player.displayClientMessage(Component.literal("§a撮影完了: " + target.getDisplayName().getString() + " の写真を作成しました"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("モブを右クリックで撮影してコピー写真を作成").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("拠点で写真を使うと撮影したモブが出現").withStyle(ChatFormatting.GRAY));
    }
}
