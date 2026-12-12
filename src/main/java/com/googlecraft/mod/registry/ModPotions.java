package com.googlecraft.mod.registry;

import com.googlecraft.mod.GoogleCraftMod;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTIONS, GoogleCraftMod.MOD_ID);

    private static final int DURATION_NORMAL = 3600; // 3:00
    private static final int DURATION_LONG = 9600;   // 8:00

    public static final RegistryObject<Potion> ATTACK_MULTIPLIER = POTIONS.register(
            "attack_multiplier",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_NORMAL, 0))
    );
    public static final RegistryObject<Potion> LONG_ATTACK_MULTIPLIER = POTIONS.register(
            "long_attack_multiplier",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_LONG, 0))
    );
    public static final RegistryObject<Potion> ATTACK_MULTIPLIER_2 = POTIONS.register(
            "attack_multiplier_2",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_NORMAL, 1))
    );
    public static final RegistryObject<Potion> LONG_ATTACK_MULTIPLIER_2 = POTIONS.register(
            "long_attack_multiplier_2",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_LONG, 1))
    );
    public static final RegistryObject<Potion> ATTACK_MULTIPLIER_3 = POTIONS.register(
            "attack_multiplier_3",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_NORMAL, 2))
    );
    public static final RegistryObject<Potion> LONG_ATTACK_MULTIPLIER_3 = POTIONS.register(
            "long_attack_multiplier_3",
            () -> new Potion("attack_multiplier",
                    new MobEffectInstance(ModEffects.ATTACK_MULTIPLIER.get(), DURATION_LONG, 2))
    );

    public static void registerBrewingRecipes() {
        // 力のポーション + Google ウォレット -> 攻撃力倍化のポーション Lv1
        addUpgrade(() -> Potions.STRENGTH, ModItems.GOOGLE_WALLET, ATTACK_MULTIPLIER);
        addUpgrade(() -> Potions.STRONG_STRENGTH, ModItems.GOOGLE_WALLET, ATTACK_MULTIPLIER);
        addUpgrade(() -> Potions.LONG_STRENGTH, ModItems.GOOGLE_WALLET, LONG_ATTACK_MULTIPLIER);

        // レッドストーンで各レベルを 8分 延長版へ
        addUpgrade(ATTACK_MULTIPLIER, () -> Items.REDSTONE, LONG_ATTACK_MULTIPLIER);
        addUpgrade(ATTACK_MULTIPLIER_2, () -> Items.REDSTONE, LONG_ATTACK_MULTIPLIER_2);
        addUpgrade(ATTACK_MULTIPLIER_3, () -> Items.REDSTONE, LONG_ATTACK_MULTIPLIER_3);

        // Lv1 + グロウストーンダスト -> Lv2 (3分)
        addUpgrade(ATTACK_MULTIPLIER, () -> Items.GLOWSTONE_DUST, ATTACK_MULTIPLIER_2);
        addUpgrade(LONG_ATTACK_MULTIPLIER, () -> Items.GLOWSTONE_DUST, ATTACK_MULTIPLIER_2);

        // Lv2 + Google ウォレット -> Lv3 (3分)
        addUpgrade(ATTACK_MULTIPLIER_2, ModItems.GOOGLE_WALLET, ATTACK_MULTIPLIER_3);
        addUpgrade(LONG_ATTACK_MULTIPLIER_2, ModItems.GOOGLE_WALLET, ATTACK_MULTIPLIER_3);
    }

    private static void addUpgrade(
            Supplier<? extends Potion> inputPotion,
            Supplier<? extends Item> reagent,
            Supplier<? extends Potion> outputPotion
    ) {
        BrewingRecipeRegistry.addRecipe(new PotionUpgradeRecipe(inputPotion, reagent, outputPotion));
    }

    /**
     * 通常ポーション・スプラッシュポーション・残留ポーションすべてでボトル種別を保持したまま醸造できるレシピ。
     */
    private static class PotionUpgradeRecipe implements IBrewingRecipe {
        private final Supplier<? extends Potion> inputPotion;
        private final Supplier<? extends Item> reagent;
        private final Supplier<? extends Potion> outputPotion;

        private PotionUpgradeRecipe(
                Supplier<? extends Potion> inputPotion,
                Supplier<? extends Item> reagent,
                Supplier<? extends Potion> outputPotion
        ) {
            this.inputPotion = inputPotion;
            this.reagent = reagent;
            this.outputPotion = outputPotion;
        }

        private static boolean isBrewableBottle(ItemStack stack) {
            return stack.is(Items.POTION)
                    || stack.is(Items.SPLASH_POTION)
                    || stack.is(Items.LINGERING_POTION);
        }

        @Override
        public boolean isInput(ItemStack input) {
            return isBrewableBottle(input) && PotionUtils.getPotion(input) == this.inputPotion.get();
        }

        @Override
        public boolean isIngredient(ItemStack ingredient) {
            return ingredient.is(this.reagent.get());
        }

        @Override
        public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
            if (!isInput(input) || !isIngredient(ingredient)) {
                return ItemStack.EMPTY;
            }
            return PotionUtils.setPotion(new ItemStack(input.getItem()), this.outputPotion.get());
        }
    }
}
