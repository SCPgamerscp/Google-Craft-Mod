package com.googlecraft.mod.client;

import com.googlecraft.mod.GoogleCraftMod;
import com.googlecraft.mod.entity.GeminiBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = GoogleCraftMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientBossMusicHandler {
    private static GeminiBossMusicInstance activeMusic = null;
    private static int checkCooldown = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            if (activeMusic != null) {
                mc.getSoundManager().stop(activeMusic);
                activeMusic = null;
            }
            return;
        }

        if (++checkCooldown < 10) return;
        checkCooldown = 0;

        if (activeMusic != null && (activeMusic.isStopped() || !mc.getSoundManager().isActive(activeMusic))) {
            activeMusic = null;
        }

        if (activeMusic == null) {
            List<GeminiBossEntity> bosses = mc.level.getEntitiesOfClass(
                    GeminiBossEntity.class,
                    mc.player.getBoundingBox().inflate(64.0),
                    b -> b.isAlive() && !b.isRemoved()
            );
            if (!bosses.isEmpty()) {
                GeminiBossEntity nearest = bosses.stream()
                        .min(Comparator.comparingDouble(b -> b.distanceToSqr(mc.player)))
                        .orElse(bosses.get(0));
                mc.getMusicManager().stopPlaying();
                activeMusic = new GeminiBossMusicInstance(nearest);
                mc.getSoundManager().play(activeMusic);
            }
        }
    }
}
