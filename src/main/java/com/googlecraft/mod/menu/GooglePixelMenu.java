package com.googlecraft.mod.menu;

import com.googlecraft.mod.registry.ModItems;
import com.googlecraft.mod.registry.ModMenus;
import com.googlecraft.mod.registry.ModPotions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;
import java.util.function.Supplier;

public class GooglePixelMenu extends AbstractContainerMenu {
    public record ShopOffer(String label, Supplier<ItemStack> stackSupplier, int cost, boolean useWallet) {}

    private static Supplier<ItemStack> simple(Item item, int count) {
        return () -> new ItemStack(item, count);
    }

    private static Supplier<ItemStack> potion(Item base, Potion type, int count) {
        return potion(base, () -> type, count);
    }

    private static Supplier<ItemStack> potion(Item base, Supplier<? extends Potion> typeSupplier, int count) {
        return () -> {
            ItemStack s = PotionUtils.setPotion(new ItemStack(base), typeSupplier.get());
            s.setCount(count);
            return s;
        };
    }

    public static final List<ShopOffer> OFFERS = List.of(
            // 食料
            new ShopOffer("ステーキ x16", simple(Items.COOKED_BEEF, 16), 1, false),
            new ShopOffer("焼き豚 x16", simple(Items.COOKED_PORKCHOP, 16), 1, false),
            new ShopOffer("金のニンジン x16", simple(Items.GOLDEN_CARROT, 16), 2, false),
            new ShopOffer("金のリンゴ x2", simple(Items.GOLDEN_APPLE, 2), 4, false),
            new ShopOffer("コーラスフルーツ x16", simple(Items.CHORUS_FRUIT, 16), 3, false),
            new ShopOffer("ケーキ x4", simple(Items.CAKE, 4), 2, false),
            new ShopOffer("エンチャント金リンゴ x1", simple(Items.ENCHANTED_GOLDEN_APPLE, 1), 1, true),

            // 冒険・戦闘・ポーション
            new ShopOffer("松明 x64", simple(Items.TORCH, 64), 1, false),
            new ShopOffer("矢 x64", simple(Items.ARROW, 64), 2, false),
            new ShopOffer("光の矢 x32", simple(Items.SPECTRAL_ARROW, 32), 3, false),
            new ShopOffer("エンダーパール x8", simple(Items.ENDER_PEARL, 8), 4, false),
            new ShopOffer("エンダーアイ x4", simple(Items.ENDER_EYE, 4), 6, false),
            new ShopOffer("経験値の瓶 x32", simple(Items.EXPERIENCE_BOTTLE, 32), 6, false),
            new ShopOffer("ロケット花火 x64", simple(Items.FIREWORK_ROCKET, 64), 4, false),
            new ShopOffer("治癒のスプラッシュII x3", potion(Items.SPLASH_POTION, Potions.STRONG_HEALING, 3), 5, false),
            new ShopOffer("耐火のポーション(8分) x3", potion(Items.POTION, Potions.LONG_FIRE_RESISTANCE, 3), 5, false),
            new ShopOffer("暗視のポーション(8分) x3", potion(Items.POTION, Potions.LONG_NIGHT_VISION, 3), 4, false),
            new ShopOffer("俊敏のポーション(8分) x3", potion(Items.POTION, Potions.LONG_SWIFTNESS, 3), 4, false),
            new ShopOffer("攻撃力倍化ポーションI x1", potion(Items.POTION, ModPotions.ATTACK_MULTIPLIER, 1), 1, true),
            new ShopOffer("攻撃力倍化ポーションII x1", potion(Items.POTION, ModPotions.ATTACK_MULTIPLIER_2, 1), 2, true),
            new ShopOffer("攻撃力倍化ポーションIII x1", potion(Items.POTION, ModPotions.ATTACK_MULTIPLIER_3, 1), 4, true),
            new ShopOffer("不死のトーテム x1", simple(Items.TOTEM_OF_UNDYING, 1), 1, true),
            new ShopOffer("トライデント x1", simple(Items.TRIDENT, 1), 1, true),
            new ShopOffer("エリトラ x1", simple(Items.ELYTRA, 1), 2, true),

            // 鉱石・モブドロップ・レア素材
            new ShopOffer("石炭 x64", simple(Items.COAL, 64), 2, false),
            new ShopOffer("鉄インゴット x16", simple(Items.IRON_INGOT, 16), 4, false),
            new ShopOffer("金インゴット x16", simple(Items.GOLD_INGOT, 16), 6, false),
            new ShopOffer("ラピスラズリ x32", simple(Items.LAPIS_LAZULI, 32), 3, false),
            new ShopOffer("レッドストーン x64", simple(Items.REDSTONE, 64), 4, false),
            new ShopOffer("アメジストの欠片 x32", simple(Items.AMETHYST_SHARD, 32), 4, false),
            new ShopOffer("ネザークォーツ x64", simple(Items.QUARTZ, 64), 5, false),
            new ShopOffer("ダイヤモンド x4", simple(Items.DIAMOND, 4), 16, false),
            new ShopOffer("ブレイズロッド x8", simple(Items.BLAZE_ROD, 8), 8, false),
            new ShopOffer("ガストの涙 x4", simple(Items.GHAST_TEAR, 4), 8, false),
            new ShopOffer("スライムボール x16", simple(Items.SLIME_BALL, 16), 4, false),
            new ShopOffer("ファントムの皮膜 x8", simple(Items.PHANTOM_MEMBRANE, 8), 6, false),
            new ShopOffer("黒曜石 x16", simple(Items.OBSIDIAN, 16), 6, false),
            new ShopOffer("シュルカーの殻 x2", simple(Items.SHULKER_SHELL, 2), 1, true),
            new ShopOffer("ネザライトの欠片 x2", simple(Items.NETHERITE_SCRAP, 2), 2, true),
            new ShopOffer("ネザライトインゴット x1", simple(Items.NETHERITE_INGOT, 1), 3, true),
            new ShopOffer("ネザースター x1", simple(Items.NETHER_STAR, 1), 4, true),
            new ShopOffer("ビーコン x1", simple(Items.BEACON, 1), 5, true),
            new ShopOffer("ドラゴンの卵 x1", simple(Items.DRAGON_EGG, 1), 8, true),

            // 建築・農業・便利アイテム
            new ShopOffer("オークの原木 x64", simple(Items.OAK_LOG, 64), 2, false),
            new ShopOffer("石 x64", simple(Items.STONE, 64), 1, false),
            new ShopOffer("ガラス x64", simple(Items.GLASS, 64), 2, false),
            new ShopOffer("白色の羊毛 x64", simple(Items.WHITE_WOOL, 64), 2, false),
            new ShopOffer("グロウストーン x32", simple(Items.GLOWSTONE, 32), 4, false),
            new ShopOffer("シーランタン x32", simple(Items.SEA_LANTERN, 32), 5, false),
            new ShopOffer("本棚 x16", simple(Items.BOOKSHELF, 16), 4, false),
            new ShopOffer("骨粉 x64", simple(Items.BONE_MEAL, 64), 2, false),
            new ShopOffer("名札 x4", simple(Items.NAME_TAG, 4), 4, false),
            new ShopOffer("鞍 (サドル) x2", simple(Items.SADDLE, 2), 4, false),
            new ShopOffer("スポンジ x8", simple(Items.SPONGE, 8), 6, false)
    );

    public GooglePixelMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv);
    }

    public GooglePixelMenu(int id, Inventory inv) {
        super(ModMenus.GOOGLE_PIXEL_MENU.get(), id);
    }

    public void buyOffer(ServerPlayer player, int offerIndex) {
        if (offerIndex < 0 || offerIndex >= OFFERS.size()) return;
        ShopOffer offer = OFFERS.get(offerIndex);
        Item currency = offer.useWallet() ? ModItems.GOOGLE_WALLET.get() : Items.EMERALD;

        if (!player.getAbilities().instabuild) {
            int available = countItem(player.getInventory(), currency);
            if (available < offer.cost()) {
                String unit = offer.useWallet() ? "Google ウォレット" : "エメラルド";
                player.displayClientMessage(Component.literal("§c[Google Pixel] " + unit + "が足りません (必要: " + offer.cost() + ")"), true);
                return;
            }
            consumeItem(player.getInventory(), currency, offer.cost());
        }

        ItemStack bought = offer.stackSupplier().get();
        if (!player.getInventory().add(bought)) {
            player.drop(bought, false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.3F);
        player.displayClientMessage(Component.literal("§a[Google Pixel] " + offer.label() + " を購入しました！"), true);
    }

    private int countItem(Inventory inv, Item target) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(target)) total += s.getCount();
        }
        return total;
    }

    private void consumeItem(Inventory inv, Item target, int amount) {
        int remaining = amount;
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(target)) {
                int take = Math.min(remaining, s.getCount());
                s.shrink(take);
                remaining -= take;
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        return true;
    }
}
