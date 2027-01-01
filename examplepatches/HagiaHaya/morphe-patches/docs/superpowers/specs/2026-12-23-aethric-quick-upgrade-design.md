# Aethric: Quick Upgrade at the Blacksmith (design)

## Intent

One click upgrades an equipped item at the Blacksmith, dismantling weaker spare items to get the
upgrade material first, after one confirmation showing exactly what will be dismantled and spent.

## Game facts (verified on the test account)

- Upgrades raise an item's level (L1 to L10) at a Blacksmith (shop type 1): POST /api/shopkeeper/
  `{item_uuid, uuid: <smith>, action: "upgrade"}`; cost `upgrade_cost_gold`/`_orns`, materials
  `upgrade_materials [{amount, material {id, name}}]`, some take time (`upgrade_cost_time`, e.g. 60 s).
  `upgrade_stats` is the per-level gain.
- Dismantling: POST /api/inventory/ `{uuid, quantity: 1, action: "dismantle"}`. Two spare items
  dismantled into exactly their own upgrade material (both Iron). The mod relies on that rule and
  checks every result; an item whose result breaks the rule is never used as a source again.
- Materials held: inventory stacks with `type: "material"` and `id == material.id`, `count`.

## What the player sees

- At a Blacksmith a **Quick Upgrade** button appears. Its panel lists only the equipped items:
  name, level -> next level, stat gain, gold/orns/time, material have/need, and Upgrade.
  Max level, an upgrade in progress, and not upgradable are shown instead of the button.
- Upgrade: if material is missing, it picks spare items to dismantle and shows a confirmation:
  "Dismantle 2: Claymore (T2), Short Sword (T1) -> 2 Steel. Then upgrade Fallen Knight's Axe to
  L2 for 1797 gold, 10 orns (ready in 1 min)." Confirm / Cancel. Nothing is sent before Confirm.
  Not enough sources: "Missing 1 Steel" plus where it is known to come from (Item Finder data).
- After Confirm: dismantles one by one, checks the material count, then upgrades, then refreshes.

## Which items may be dismantled

Never equipped, locked, or in a loadout. Only items whose upgrade material is the one needed, and
weaker than the equipped item: lower tier, or the same tier with lower quality and no higher level.
Weakest first (tier, quality, level), only as many as needed (yield 1 each unless learned).

## Approaches

1. **DOM panel from Quick Hacks + a small bridge on the Blacksmith component (picked):** the panel
   survives game updates like the rest of Quick Hacks; the bridge only exposes the shop and an
   upgrade request reporting success.
2. Adding the button into the Blacksmith's Vue render. Rejected: compiled template code is fragile
   across game versions.
