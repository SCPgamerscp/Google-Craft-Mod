package com.googlecraft.mod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 攻撃力倍化ステータス効果。
 * レベル1 (amplifier=0) で 2倍、レベル2 (amplifier=1) で 4倍、レベル3 (amplifier=2) で 8倍、
 * 以降も 2^level 倍。レベルではなく、ダメージの計算結果のみ安全な範囲に収める。
 */
public class AttackMultiplierEffect extends MobEffect {
    private static final float MAX_SAFE_DAMAGE = 1.0e30F;

    public AttackMultiplierEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF5722);
    }

    public static float scaleDamage(float amount, int amplifier) {
        if (amount <= 0.0F) return amount;
        int level = amplifier == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.max(0, amplifier) + 1;
        double boosted = Math.scalb((double) amount, level);
        return Double.isFinite(boosted) ? (float) Math.min(boosted, MAX_SAFE_DAMAGE) : MAX_SAFE_DAMAGE;
    }
}
