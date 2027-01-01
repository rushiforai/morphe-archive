# Aethric: Upgrade Planner and Auto Upgrade (design)

## Intent

Make the hero stronger as fast as possible for the gold and materials the player has, decided by
data instead of by feel, and be ready for the next tier when it comes. The mod plans gear upgrades
for every slot, shows the plan in the game, and (when the player turns it on) carries it out on its
own within rules the player sets. The plan compares whole paths, not single steps: upgrading an
ornate spare from +4 to +5 and then wearing it can beat taking the worn legendary item from +8 to +9.

The player's main hero is a mage (tier 7, level 169, Polish UI). It plays on the phone or on the
desktop test bed; the feature must work on both, so it lives in the mod.

## Goals

- A ranked upgrade plan per slot, from the game's own item data, shown in Quick Hacks and on the
  Blacksmith screen, with the reason for each step ("overtakes the worn robe at +4").
- Auto Upgrade (off by default): periodic checks, Blacksmith trips and whetstone use within the
  player's rules; it equips an upgraded spare once it really beats the worn item.
- A Win Chance forecast for the current region and the next tier with the planned gear.
- A learning loop: the mod logs every upgrade; the Hermes box retrains how much each stat is worth
  from the hero's fights (including controlled gear tests) and ships the result with the mod.

## Non-goals

- Buying gear or materials, crafting, enchanting, slots, anguish stones, appraisal.
- Accessories and amity items (the game marks them not upgradable).
- Planning for several heroes at once (each hero plans for itself).

## Anti-goals (failure even if it "works")

- Spending below the gold reserve or the daily budget, or using the last of a material the worn
  gear still needs.
- Upgrading an item it then never wears, or wearing an item the hero can't use.
- Destroying an item the plan still wants, a locked or worn one, or one worth more sold than the
  material it gives.
- Fighting the existing Auto Equip (the server's Optimize would swap gear back and forth).
- Trips that interrupt a dungeon run, a raid, a potion refill, Auto Quests or a fight.
- A plan the player can't follow: every number shown must say whether it is exact (from the game)
  or projected.

## Game facts (verified on the player's mage, 2026-12-29)

- `GET /api/inventory/` lists every item (worn or not) with stats (`*_bonus`), `level`, `tier`,
  `quality_id`, `place`, `useable_by_label`, `upgradable`, `locked`, and its NEXT upgrade exactly:
  `upgrade_stats` (per-stat gain), `upgrade_cost_gold`, `upgrade_cost_orns`, `upgrade_cost_time`
  (minutes), `upgrade_materials [{amount, material {id, name}}]`. Materials: `type: "material"`,
  `count`.
- Further steps are not listed. Observed rules, to project them:
  - gold = the item's own base amount x current level (exact on every item checked; Glacial
    12,513 x 8 = 100,100);
  - materials = 3 x current level of each material (T5-T8 at +1, +2, +3, +8);
  - stat gain: the first step adds 16-40% of the +1 value (median 24%); later steps add about the
    same amount each, about half the first (Tiamat staff: +84, then +42, +42, +42);
  - time: 60 min at +1, 120 at +2, 180 at +3, 2,880 at +8 (in-between unknown);
  - orns: 10-20 at +1, 60 at +3, 80 at +8;
  - maximum level 10 (`MAX_ITEM_LEVEL` in the mod).
- Several upgrades run at once at one Blacksmith (five seen). An item being upgraded can still be
  worn, equipped and unequipped; its new stats arrive when the upgrade is collected.
- Opening a Blacksmith (shop type 1) collects every finished upgrade. The player's home town
  (`home`) has one; Loton does not. Start: `window.gigaSmith.gigaUpgrade(uuid, cb)`, works on bag
  items; `gigaSmith.canUpgrade(item)`; running ones: `gigaSmith.ongoingUpgrades` with
  `time_left` (minutes).
- Whetstones: `action_key` `upgrade_weapon_2` (Osełka, +1 to +2) and `upgrade_weapon_3`
  (Porządna Osełka, +2 to +3): weapons only, free and instant, on any weapon in the bag, no
  Blacksmith: `POST /api/player/ {type_id: <stone id>, action: "item", target_uuid}`.
- Equip: `POST /api/equip/ {place, item_id: <uuid>, type: "world"}`; `currentUser` is stale until
  the player refreshes (reload or the game's player-updated signal).
- Gear in the Battle Log: every fight row carries the worn gear (`gear.<slot>` with the item TYPE
  `id`, `name`, `level`, `element`, bonuses). Identify an item by name + level, not by that id.
- Dismantling (from the Quick Upgrade design, 2026-12-23): `POST /api/inventory/ {uuid, quantity: 1,
  action: "dismantle"}` gives the item's OWN upgrade material (its `upgrade_materials[0]`); the mod
  learns the yield per base name (`gigaDismantleYields`) and marks a kind that broke the rule as
  never usable. The only Red Draconite sources in the mage's bag (2026-12-29) are 9 Tiamat / Typhon
  boss weapons (T7, standard to ornate), each with `price_gold` 3.2M-6.2M. Whether `price_gold` is
  what selling pays is not verified (phase 2 checks it against the shop's sell answer).
- Existing automation that already removes gear: Auto Junk marks weak spares as junk and sells them
  (keeps locked, worn, ornate and better, and Quick Upgrade spares); Story Dismantle dismantles junk
  for quests. The bag holds 1,494 spare gear items (48 locked).

## What the gear test showed (bed, 2026-12-29, Myrkheim Mines, 1,452 fights)

Rotating loadouts per 30-minute spawn wave, 6 waves each:

| | Kill time vs worn (matched by monster) | HP lost per fight |
|---|---|---|
| Glacial staff +8 (444 magic) + Gryphon Crest +3 | 1.00 | 8.9% (7.3-10.4) |
| Tiamat staff +4 (493 magic) + Gryphon Crest +3 | 0.966 (0.93-1.01) | 8.8% |
| Tiamat staff +4 + Archrune Shield +3 (resistance 136) | 0.967 (0.92-1.02) | 6.3% (5.8-6.6) |

XP per fight is the same for every loadout once matched by monster. In a single region XP per hour
is set by the spawn cycle (the mines refill every 30 minutes), so gear is worth what it saves in
fighting time and in deaths, and matters most where fights are hard (the next tier: the mage won
about half its tier-8 fights).

## What the player sees

### Upgrades section (Quick Hacks, Automation tab)

Sketch (numbers illustrative, from the mage's bag on 2026-12-29):

```
Upgrades                                   checked 14:05 · next check 20:05
Auto Upgrade        [on]    Keep gold 10M · up to 5M a day
1. Body: Ornate Fomorian Robe +1 → +4, then wear it          176k gold · ~6 h
   overtakes worn Legendary Robe (+9 when collected) at +4; +39 more at +5
   value +0.9% XP/h per 1M · projected                          [Do next step]
2. Off-hand: Archrune Shield +3 → +4                            42k gold · 3 h
   +11 resistance, +2 ward · exact                              [Do next step]
3. Weapon: Tiamat Staff +4 → +5                    needs 12 Red Draconite (have 3)
Win Chance with this plan: Myrkheim Mines 98.1% → 98.3% · Lakes of Lyonesse (T8) 61% → 66%
Running at Kuźnia: Glacial Staff → +9 (19 h), 3 armor pieces → +9 (20 h)
```

- Each row: slot, item and path, what it beats and when, cost (gold, orns, materials have/need,
  time), the value per cost, and "exact" or "projected". Rows that can't be done say why (short of
  a material, below the reserve, upgrade running, item tier above the hero).
- "Do next step" does the first step of that row: a whetstone now, or a Blacksmith step (at a
  Blacksmith right away, otherwise a trip). Manual use ignores the daily budget but not the reserve.
- Settings: Auto Upgrade (toggle), Keep Gold, Daily Budget, Check Every, Keep Whetstones, Auto
  Dismantle (on with Auto Upgrade, can be turned off on its own) (see Rules). All saved with the
  profile.

### On the Blacksmith screen

The existing Quick Upgrade panel gets the planner's rank on each worn item and also lists the spare
items the plan wants to upgrade, with the same Do-next-step button. An item the plan wants is never
offered for dismantling, by hand or automatically.

### Messages

One toast per action, as Potion Refill does: "Upgrade trip: Archrune Shield → +4 (42k gold)",
"Collected: Tiamat Staff +4", "Wearing Ornate Fomorian Robe +4 (beats Legendary Robe +9)",
"Dismantled 3 spares → 3 Silver for Ornate Fomorian Robe +3",
"Auto Upgrade: nothing worth it (next check 20:05)".

## The planner

### Candidates per slot

For each upgradable slot (weapon, off-hand, head, body, legs): the worn item plus every bag item for
that slot the hero's class can use (`useable_by_label` is the class group or all classes) and not
locked. Items above the hero's tier are planned as "after tier N" and never upgraded or worn
earlier (the server may refuse them; unverified).

### Projected stats and cost along a path

For a candidate at level L and target T (L < T ≤ 10): step L→L+1 uses the game's exact
`upgrade_stats` and costs; later steps use the rules above. Projections are corrected by the hero's
own upgrade log (every completed upgrade records its real gain, gold, orns, materials and time;
see Learning loop). Running upgrades count as already done once collected: the plan treats a worn
item at +8 with +9 running as +9, flagged "when collected".

### Value

The value of a slot state is the predicted change in the hero's objective with that item worn
instead of the current one:

- **objective = XP per hour of fighting, minus the time deaths cost**, for the region the hero
  farms and, separately, for the next tier. Per region it is the sum over the monster kinds met
  there of share x P(win) x XP per fight / seconds per fight; a lost fight gives no XP and costs
  its own time plus the return: 0.3 min on the bed mage (mean over 31 deaths, 2026-12-29; median
  6 s, Auto Heal and teleports bring it straight back).
- **The monsters of a region** (builder's call, settled): the kinds the hero fought there in its
  own Battle Log on the device (last 7 days, weighted by how often each appeared), with sizes from
  the foe-size memory (`gigaFoeSize`, as Edge Fights uses). For a tier the hero hasn't fought yet:
  the tier's regions' level range (codex) and the global level fit of `foeSizeEstimate`, shown as
  "estimated from levels". A fresh browser profile starts with none of that history, so the bed
  mage's tier-8 forecast starts from the level fit.
- **Before the trained model (phase 1, builder's call, settled):** kill time scales with
  1 / (attack or magic), anchored on the gear test (+4.5% magic gave −3.3% kill time); the chance
  of losing scales with HP lost per fight (factor 1 to start), and HP lost scales with resistance and
  defense against the gear test (+136 resistance gave −29%). Both are replaced in phase 3.
- It comes from a small **fight-cost model**: seconds per fight from the hero's attack/magic
  against the monster's HP + ward; HP lost per fight and the death rate from the hero's defense,
  resistance, ward and HP against the monster's level and kind. Starting weights come from the gear
  test (+4.5% magic: −3.3% kill time; resistance +136: −29% HP lost); the trained model replaces
  them (Learning loop).
- The **Win Chance forecast** uses the existing model with the planned stats. Today it sees magic
  only through hits-to-kill; once the retrain adds a defense feature (Learning loop) it sees the
  armor too. Until then the forecast says "magic only".

### Choosing

**What the ranking optimises (the player's choice, 2026-12-29): a blend by distance to the next
tier.** Each candidate's gain is measured twice, as a relative change in the objective (percent):
for the region the hero farms now, and for the next tier's regions. The ranking uses
`(1 − w) x gain now + w x gain next tier`, with `w = clamp(1 − levels to the next tier / 10, 0, 1)`:
the mage at level 169 with tier 8 at 175 gets w = 0.4, at 174 w = 0.9; at the top tier w = 0.
The tier-up level comes from the game's data if it carries one; otherwise from the levels at which
any logged hero's tier changed (the warrior: tier 8 at 175); unknown means w = 0.5. The
Upgrades section shows both gains on every row ("now +1.2%, tier 8 +4.0%").

For every candidate and target level: ratio = (blended gain with it at T) / cost(L→T). Cost counts gold, plus orns and materials converted at their shop price, a whetstone at
its price (10k / 50k) and a scarcity penalty when a material would run below what the worn items'
next steps need. The plan ranks the best target of every candidate by ratio; per slot only the best
path counts; across slots the ranking is by ratio. Re-planned at every check, so a step that only
pays off later (an ornate spare at +2 of a +5 path) keeps being chosen until the path completes or
a better one appears. Switching gear happens when the spare's real stats beat the worn item's
(collected values, not projections), judged by the same blended gain.

## Auto Upgrade

### When

- A check every "Check Every" hours (default 6), right after a level-up or tier-up, and when a
  running upgrade's timer ends (known from the last Blacksmith visit).
- Whetstone steps run at the check, anywhere on the map (no trip).
- A trip happens only if the plan's best rows contain a Blacksmith step that passes the rules, or
  a finished upgrade waits to be collected and would change worn stats.

### Rules (defaults; all are settings)

| Rule | Default |
|---|---|
| Keep gold | 10M (the town builder's reserve) |
| Daily budget | 5M gold |
| Minimum value | a step must be worth at least 0.2% objective per 1M gold |
| Materials | never below the amount the worn items' next steps need |
| Whetstones | use them all (the player's choice: they are meant to be used); a stock can be kept with Keep Whetstones |
| Dismantling | for a planned step's missing material only, within the rules above; at most 20 items a day |
| Auto Equip | Auto Upgrade's own equipping is off while Auto Equip (server Optimize) is on, and says so |
| Tier | no items above the hero's tier |

### Dismantling (automatic, within rules)

When a planned step is short of a material, Auto Upgrade may dismantle spare items whose own upgrade
material is that one. Each candidate must pass every rule:

- not worn, not in any loadout, not locked;
- not on any ranked path of the plan (all candidates of all slots, any target level), and not one of
  the best 3 spares per slot by blended value (they may be wanted after the next tier-up);
- weaker than the item being upgraded (the Quick Upgrade rule: lower tier, or the same tier with
  lower quality and no higher level) and below ornate quality (as Auto Junk keeps ornate and
  better);
- worth less sold than what it gives: its sale value (`price_gold` until phase 2 verifies the real
  sell price) counts as part of the step's cost, so the step still has to clear the value rule with
  those items destroyed;
- a kind never dismantled before is tried one item at a time and its yield is learned before more go.

Weakest first (tier, quality, level), only as many as the step needs. The planner's protected set
(paths and the best spares) is shared with Auto Junk and Story Dismantle, so they never sell or
dismantle what the plan wants. Each dismantle writes a `type: "dismantle"` Battle Log row (item,
material and count).

Example from the mage's bag: Tiamat staff +4 → +5 needs 12 Red Draconite (has 3). The only sources
are 9 Tiamat / Typhon boss weapons at 3.2M-6.2M gold each; if each gives 1, the step would destroy
about 30M gold of items for +42 magic, so the planner refuses it and says so ("needs 9 Red Draconite:
dismantling would cost about 30M in item value").

### The trip

A trip state machine like Potion Refill's (`gigaRefillActive` becomes one "town trip active" flag
both use): wait until no fight, dungeon run, raid, refill or Auto Quests work is under way; pause
Auto Battle; go to the home town (or the nearest town the shop catalog knows has a Blacksmith);
open the Blacksmith (collects finished upgrades); start the planned steps one by one with
`canUpgrade` first; dismiss the result cards (never "upgrade again"); equip anything that now beats
the worn item; leave; resume. A step the server refuses is skipped and logged; two failed trips in a
row stop Auto Upgrade with a toast.

## Learning loop (on the Hermes box)

- **Upgrade log:** the mod writes a `type: "upgrade"` row into the Battle Log for every completed
  upgrade and every equip it does: item, level before/after, real gains, gold, orns, materials,
  time. It reaches the box through Send To Server like fight rows.
- **Fight-cost model:** `tools/aethric-gear-model/train.py` fits seconds per fight and HP lost per
  fight from the receiver's files (all heroes, per hero history), and writes the weights between
  `// GEAR_MODEL:BEGIN` / `// GEAR_MODEL:END` in giga-quickhacks.js, like the Win Chance trainer.
  It refits the projection rules from the upgrade log.
- **Win Chance retrain:** adds a hero defense/resistance versus monster feature; the gear test is
  the only data where resistance changed with everything else fixed, so it anchors that weight.
  Sign limits as today.
- **Controlled tests:** the bed's gear-test rotation (one loadout per spawn wave) becomes a
  documented tool for checking a planned swap before or after it happens. Not automatic.

## Approaches

1. **In the mod (picked):** plan, display and execution run in giga-quickhacks.js on the phone and
   the bed; the box only trains and ships weights. The only way to show the plan in the game, and it
   keeps working if the hero goes back to the phone.
2. On the Hermes box: plan and report from the box, the bed executes. Rejected: works only while
   the hero is on the bed; nothing in the game.
3. Planning variants considered: next-step greedy (rejected: never picks the ornate path, whose
   first steps give nothing until it overtakes the worn item); full budget optimisation over all
   paths (rejected: needs exact long-range projections the game doesn't give). Path ratio per
   slot, re-planned each check (picked).

## Phases

1. Planner and Upgrades section (read-only plan, Do-next-step by hand), upgrade log rows. Starting
   value weights from the gear test.
2. Auto Upgrade: checks, whetstones, trips, equipping, dismantling, rules; verify the real sell
   price against `price_gold` first.
3. Fight-cost model and Win Chance defense feature on the box; forecasts.

Each phase ships as its own PR with tests in `patches/src/test/js/` and a live check on the bed.

## Constraints

- One file, `patches/src/main/resources/aethric/giga-quickhacks.js`, plus the small bridges in the
  game bundles; new settings also in `GigaAethricPatch.kt` (globals, save, load).
- Game text is Polish on the player's hero: match by ids, `action_key`, `shop_type`,
  `quality_id`, `place`, never by display names (except item archetype names in reports).
- The box has 4 GB RAM and runs heavy jobs one at a time (`capped`).
- Fair Play: the player knows the game's rules forbid automation tools; this runs on their main hero
  by their choice.

## Left to the builder

The value-per-cost threshold's exact default after phase 1 data, the conversion prices for orns
and materials (shop prices from the shop catalog when known, else 0 plus the scarcity rule), how
many candidates per slot are shown, the check timer's implementation, and the trip's town choice
when the home town has no Blacksmith.

## Calls made while writing this (check them)

- Items above the hero's tier are planned but never upgraded or worn early.
- Auto Upgrade dismantles only for a planned step's missing material, below ornate quality,
  never anything on a plan path or among the best 3 spares per slot, counting the items' sale value
  as cost, at most 20 a day; Auto Junk and Story Dismantle respect the same protected set.
- Auto Upgrade's equipping stays off while Auto Equip (server Optimize) is on.
- Default rules: keep 10M gold, 5M a day, use every whetstone (no stock), check every 6 hours.
- Blend: `w` is 0 ten or more levels before the tier-up and 1 at it (the 10-level span is a
  constant to start, a setting if it proves wrong).
- A region's monsters come from the hero's own last 7 days there; a death costs the lost fight
  plus 0.3 min (measured on the bed mage).
