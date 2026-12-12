package com.googlecraft.mod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 攻撃力倍化ステータス効果。
 * レベル1 (amplifier=0) で 2倍、レベル2 (amplifier=1) で 4倍、レベル3 (amplifier=2) で 8倍、
 * 以降は 2^level 倍（浮動小数点オーバーフロー防止のため上限 2^30 倍）。
 */
public class AttackMultiplierEffect extends MobEffect {
    public static final int MAX_EXPONENT = 30;

    public AttackMultiplierEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF5722);
    }

    public static float getMultiplier(int amplifier) {
        int exponent = Math.min(Math.max(amplifier + 1, 1), MAX_EXPONENT);
        return (float) (1L << exponent);
    }
}
