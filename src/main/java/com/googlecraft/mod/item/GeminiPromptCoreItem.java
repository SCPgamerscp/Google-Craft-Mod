package com.googlecraft.mod.item;

import com.googlecraft.mod.entity.GeminiBossEntity;
import com.googlecraft.mod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GeminiPromptCoreItem extends Item {
    public GeminiPromptCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            GeminiBossEntity boss = ModEntities.GEMINI_BOSS.get().create(sl);
            if (boss != null) {
                boss.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                sl.addFreshEntity(boss);
                sl.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.2F, 1.2F);
                if (ctx.getPlayer() != null) {
                    ctx.getPlayer().sendSystemMessage(Component.literal("§b✦ ラスボス「Gemini (双子の星・少女)」が降臨した！ ✦"));
                    if (!ctx.getPlayer().getAbilities().instabuild) {
                        ctx.getItemInHand().shrink(1);
                    }
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("地面を右クリックしてラスボス「Gemini」を召喚！").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("常時95%軽減 / 一時停止ナイフ / 巻き戻し / 権限封印 / ストレージ圧迫").withStyle(ChatFormatting.GRAY));
    }
}
