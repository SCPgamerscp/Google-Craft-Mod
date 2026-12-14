# Google Craft Mod (`googlecraft`)

[日本語版 README はこちら (README.ja.md)](./README.ja.md)

A **Minecraft Forge 1.20.1** mod themed around Google services, featuring endgame utility items, over-enchanting blocks, 5 custom debuffs, 10 GeckoLib 4 animated mobs, and a multi-phase **Gemini** boss fight with custom 3D beams, particles, and original boss BGM.

---

## Requirements

- **Minecraft**: `1.20.1`
- **Minecraft Forge**: `47.3.0+` (`[47,)`)
- **GeckoLib**: `4.4.0+` (built & tested with `4.4.9`)
- **Java**: `17` (for building from source)

---

## Features

### Items & Blocks
- **Google Wallet (`google_wallet`)**: Core upgrade currency; craftable bidirectionally with 9 Emerald Blocks (`9x Emerald Block <-> 1x Google Wallet`).
- **Google Drive (`google_drive`)**: Portable 15-page cloud storage (`27 x 15 = 405 slots`) accessible directly from your hand.
- **Google Maps (`google_map`)**: Cheat-free structure locator & Explorer Map generator for **19 major vanilla structures** across Overworld, Nether, and End, plus a **Return Home (Respawn Point)** teleport.
- **Google Photos Camera / Mob Photo / Magic Eraser (`google_photo_camera`, `mob_photo`, `magic_eraser`)**: Capture non-boss mobs into photo items with full NBT data and respawn them elsewhere, or erase targeted non-boss mobs cleanly.
- **NotebookLM Bookshelf & Enchanting Table (`notebooklm_bookshelf`, `notebooklm_table`)**: Scans a **100-block radius (`201 x 201 x 201`)** using fast chunk-section palette lookup and applies **conflict-free over-enchantments** up to level `min(255, vanillaMax + bookshelfCount)`.
- **Silver & Gold Play Button Shields (`silver_play_button`, `gold_play_button`)**: Custom 3D-modeled YouTube Creator Award shields with blocking poses.
  - **Silver Shield**: Restores `10 HP` every 5 seconds while held.
  - **Gold Shield**: Restores `100 HP` every 1 second while held and grants `+1 Google Wallet` every 2 minutes.
- **Google Pixel (`google_pixel`)**: Portable shop GUI offering **54 items** (food, potions, combat gear, rare drops, building materials) purchasable with Emeralds or Google Wallets.

### Custom Potion & Buff (Works on Both Players & Mobs)
- **Potion of Attack Multiplier (`googlecraft:attack_multiplier`)**: Multiplies all outgoing attack damage — including **melee, bows, crossbows, tridents, magic, and attacker-owned explosions** (excluding self-damage; supports Splash, Lingering, and Tipped Arrows).
  - **Lv1**: `2x` / **Lv2**: `4x` / **Lv3**: `8x` (scales as `2^level` for higher command-applied levels; only the final damage safety bound remains).
  - **Brewing Recipes**: `Potion of Strength` + `Google Wallet` -> Lv1 (3:00), `+ Glowstone Dust` -> Lv2 (3:00), `+ Google Wallet` -> Lv3 (3:00). Adding `Redstone` extends each level to 8:00.
  - **Google Pixel Shop**: Available for `1` / `2` / `4` Google Wallets (Lv1 / Lv2 / Lv3).

### Custom Debuffs (Works on Both Players & Mobs)
- **Rewind (`googlecraft:rewind`)**: Periodically rewinds position and health back ~3 seconds.
- **No Permission (`googlecraft:no_permission`)**: Blocks weapon/tool/shield attacks and usage ("View Only").
- **Storage Full (`googlecraft:storage_full`)**: Backs up all 36 main inventory slots, fills them with 64 Books (slowing & weakening mobs), and safely restores everything upon expiry, death, or logout.
- **Info Overflow (`googlecraft:info_overflow`)**: Heavy slowness + darkness + RAM meter (`0 -> 100%`), dealing `100` magic damage (`30` when blocking) at 100%.
- **Time Pause (`googlecraft:time_pause`)**: True world time stop freezing targets, mobs, arrows, and projectiles within 64 blocks (exempting Gemini & her attacks), restoring exact momentum upon resume.

### 10 Animated Mobs (GeckoLib 4)
`chrome_dino` (tameable, rideable, super-jump, fall-damage immune, auto-regeneration, 85% damage reduction), `droid_bot`, `ram_eater`, `spam_slime`, `ghost_404`, `recaptcha_guardian`, `anonymous_animal`, `pegman`, `youtube_ad_bot`, and `lucky_cube`.

### Final Boss: Gemini (`gemini_boss`)
Summoned via **Gemini Prompt Core (`gemini_prompt_core`)** or Spawn Egg.
- **15,000 HP**, **3 Phases**, constant **95% damage reduction**, **Flash / Pro** mode switching, void-rescue & anti-escape teleportation.
- **Digital Magic Arsenal**:
  - **Gemini Spark**: 3D multi-layered rainbow Master Spark beam with rotating charge rings.
  - **Antigravity**: Levitates nearby targets and erupts vertical 3D beam pillars from below.
  - **Time Pause + 16–20 Colorful Knives**, **Spiral Magic Barrage**, **Token Rain**, **Funnel Arc**, **Digital Beam**, **Infinite Context**, and **Google Debuffs**.
- **Custom Boss BGM**: Dedicated looping boss theme automatically plays near Gemini.
- **Drops**: `sparkle_core` and `12x google_wallet`.

---

## Building from Source

```bash
./gradlew build
```

The compiled mod JAR will be output to `build/libs/googlecraft-<version>.jar`.
Make sure to install **GeckoLib 4.4+** alongside this mod in your `mods/` folder when running Minecraft Forge 1.20.1.

---

## License

This project is licensed under the [MIT License](./LICENSE).
