# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **7 patches** across **1 app** · back to [README](README.md)

---

## Caves (Roguelike) (thirty.six.dev.underworld)

**Supported versions:** `0.95.3.93`

| Patch | Details |
|---|---|
| **Free purchases (gold and emeralds)** | Gold and emeralds are never deducted and always read +1000, so a fresh save shows 1000 of each. Higher balances keep working. |
| **Infinite resources** | The Shelter storage always reports at least 1000 of every material and recipes require no materials, so everything is craftable. |
| **Remove ads** | Blocks Appodeal banners and interstitials by neutralising the single Appodeal.show(Activity, int) method every ad call in the game goes through. |
| **Unlimited shop stock** | The Vending Machine never runs out: its per-row "still in stock" check is forced to true. |
| **Unlock all characters** | Unlocks every armor type (character) by forcing both armor-unlocked checks the selection screen reads. |
| **Unlock all crafting recipes** | Marks every workbench recipe as known by forcing the single recipe-unlocked check the crafting station reads. Ingredient costs are untouched. |
| **Unlock all shop items** | Removes the padlocks from both shelter shops (Оружейная and Торговый автомат) by answering "already discovered" for every catalogue entry. |

---
