# Changelog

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
