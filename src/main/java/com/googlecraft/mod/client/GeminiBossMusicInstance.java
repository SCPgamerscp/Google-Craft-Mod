package com.googlecraft.mod.client;

import com.googlecraft.mod.entity.GeminiBossEntity;
import com.googlecraft.mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

public class GeminiBossMusicInstance extends AbstractTickableSoundInstance {
    private final GeminiBossEntity boss;
    private boolean fadingOut = false;

    public GeminiBossMusicInstance(GeminiBossEntity boss) {
        super(ModSounds.GEMINI_BOSS_BGM.get(), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
        this.boss = boss;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.85F;
        this.pitch = 1.0F;
        this.attenuation = Attenuation.NONE;
        this.relative = true;
    }

    public GeminiBossEntity getBoss() {
        return boss;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            this.stop();
            return;
        }
        // ボス戦中はバニラBGMを止めて重なりを防ぐ
        mc.getMusicManager().stopPlaying();

        boolean bossGone = boss == null || boss.isRemoved() || !boss.isAlive()
                || boss.level() != mc.level
                || boss.distanceToSqr(mc.player) > 72.0 * 72.0;

        if (bossGone) {
            fadingOut = true;
        }

        if (fadingOut) {
            this.volume -= 0.04F;
            if (this.volume <= 0.02F) {
                this.volume = 0.0F;
                this.stop();
            }
        } else if (this.volume < 0.85F) {
            this.volume = Math.min(0.85F, this.volume + 0.04F);
        }
    }
}
