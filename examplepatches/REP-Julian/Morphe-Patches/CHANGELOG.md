# Changelog

## v1.3.3

### Patches for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Unlock All Menus & Search** *(New)*
  - Unlocks `SKILL`, `RECORD`, `TRAINING`, `FORGE`, `PET`, and `SEARCH` in Story Mode from Stage 1 (`UI_map.SetMenuOpen` + `UI_map.OnGUI`).

## v1.3.2

### Patches & Base APK Updates for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Always 6-Star Hero Search** *(New)*
  - Forces `UI_map.GetGeneral` to always summon a 6-star hero (`g_grade = 5`, Lv `120` cap) on both Gold and Jade searches.
- **Updated Offsets & Base APK (`UndeadSlayer-arm64.apk`)**
  - Fixed `imagenum` dynamic font rendering in `UIAspectHelper` (medal counts no longer overlap text in Captain Selection).
  - Fixed bottom-right widescreen bar clipping during `Transmit` in `UI_general`.
  - Updated app icon and re-verified all 4 Undead Slayer patch offsets.

## v1.3.0

### Patches for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Free Shop ($0 Jade Packs)**
  - Sets all real-money Jade bundle prices (`cost_jade[0..5]`) in `UI_cashshop` to `0` and routes purchases to `UI_cashshop.Test_CashBuy()` without faking currency balances.
- **Undead Slayer | Max +4 Forge Upgrade & Free Gems**
  - Sets `UI_forge.Impact()` target gauge to `208.0f` on first hammer hit (`+4` max upgrade) and removes gem check/consumption in `UI_forge.OnGUI()`.
- **Undead Slayer | 10x EXP Boost**
  - Multiplies combat EXP gained via `Cha_Control.GainExp` by `10x`.

## v1.2.1

### Patches for XP Hero (`io.supercent.weaponrpg`, v26.2.0 – v27.2.0)

- **XP Hero | Choose S-Ticket Trait** — Pick a specific S-Ticket trait when rolling traits (`Options`).
- **XP Hero | Free Hero Evolve** — Makes hero evolution free.
- **XP Hero | Free Hero Level Up** — Makes hero level-ups free.
- **XP Hero | Free Hero Upgrade (0 Shards)** — Makes hero upgrades cost 0 shards.
- **XP Hero | Free Party Skill Enhancements** — Makes party skill enhancements free.
- **XP Hero | Free Rune Upgrades** — Makes rune upgrades free.
- **XP Hero | Free S-Ticket Rolls** — Makes S-Ticket rolls free.
- **XP Hero | Free Shops** — Makes in-game shop purchases free.
- **XP Hero | Free Tickets & Return** — Free daily ticket refills (PvP / Boss Raid / Tomb / Tower) and instant Return.
- **XP Hero | Free Trait Presets** — Unlocks and applies trait presets for free.
- **XP Hero | Free Trait Rerolls** — Makes trait rerolls free.
- **XP Hero | Hero Upgrade (1 Shard - Fallback)** — Fallback mode setting hero upgrades to 1 shard.
- **XP Hero | Highest-Rarity Tomb Runes** — Forces highest-rarity rune drops in Heroes' Tomb.
- **XP Hero | Massive EXP Multiplier** — Multiplies EXP gained (`Options`).
- **XP Hero | Unlock All Heroes (FREE)** — Unlocks all heroes for free.

## v1.2.0

### Patches for Punch Hero (`com.gamevil.punchhero.glo`, v1.3.8)

- **Punch Hero | Unlock All Costumes & Sets** — Unlocks all shop costumes and costume sets.
- **Punch Hero | Zero Cost Shop & Upgrades** — Makes shop items, training, and skill upgrades free (`0` cost).
- **Punch Hero | Unlock All Arcade Boxers** — Unlocks all Arcade opponents for selection.

## v1.0.2

### Patches for Last Extract (`com.xiaomo.lastextract`, v0.0.45)

- **Last Extract | Zero Cost Shop, Upgrades, Blueprints & Skins**
  - Free Chip Chests (`Buy 1` / `Buy 10`), Gold, Material Shop, and Stamina (`GetBuyNeedGem` -> `0`).
  - Free Chip Slot Unlock (`200` / `1000` gems) and Chip Recast.
  - Free Helmet, Belt, Bracer, Armor, Leggings, and Boots upgrades (`UIEquipPartLevelUp`, `EquipManager.PartLvUp`).
  - Free Weapon Blueprint upgrades (`UIWeaponInfo.OnClickLevelUp`, `CheckLevelUpByTier`, `CheckLevelUpByCost`).
  - Free Character & Weapon Skins (`UISkinSelect`, `UIWeaponSkinInfo`, `AccountManager`, `GetSkinStarCost` -> `0`).
  - Zero meta-game currency deduction (`MoneyManager.CostMoney` -> `RET`) while keeping in-match `BattleMoney` untouched.
- **Last Extract | Fix Return-to-Base & Sweep Crash**
  - Prevents null-pointer `SIGSEGV` in `ActivityManager.OnBattleGiveUp` when returning to base or sweeping chapters.
- **Last Extract | Unlock 120 FPS**
  - Forces `UnityEngine.Application.set_targetFrameRate` to `120` FPS.
- **Last Extract | No-Ads Premium & 10x EXP Rate**
  - Enables `IsNoAdsPremium` (`true`) and sets `AccountManager.get_PlayerExpRate` to `10.0f`.
