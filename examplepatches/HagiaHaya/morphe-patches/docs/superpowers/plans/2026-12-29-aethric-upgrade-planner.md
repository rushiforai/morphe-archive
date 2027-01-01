# Upgrade Planner (phase 1) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** An in-game Upgrades section that ranks gear upgrade paths per slot (the worn item or a spare) by blended gain per gold, with a manual "Do next step", plus the upgrade log rows the later phases learn from.

**Architecture:** Pure planning functions in `giga-quickhacks.js` (paths, region stats, value, ranking) fed by `GET /api/inventory/`, the device's Battle Log and a remembered list of running upgrades; a DOM section in the Automation tab renders the plan; the Blacksmith hook records running and finished upgrades. Value weights live in a generated `GEAR_MODEL` block (starting values from the 2026-12-29 gear test).

**Tech Stack:** Plain ES5-style JavaScript in the injected mod; node `--test` with the fake-game harness; Gradle + Morphe for the build.

**Spec:** `docs/superpowers/specs/2026-12-29-aethric-auto-upgrade-design.md` (phase 1 only: planner, Upgrades section, Blacksmith rank, upgrade log rows; no Auto Upgrade, trips, dismantling or forecasts).

## Global Constraints

- All code in `patches/src/main/resources/aethric/giga-quickhacks.js`; new exported test hooks in `patches/src/test/js/aethric-quest-harness.cjs` (`EXPOSED`); tests in `patches/src/test/js/aethric-upgradeplan.test.cjs`.
- Never match game text: use `job_id` / `useable_by` (job ids), `place`, `quality_id`, `action_key`, `shop_type`, `archetype_name` only for display.
- An item is usable by the hero iff `(item.useable_by || []).indexOf(currentUser.job_id) !== -1` (mage: job 29; warrior-class items carry `[]`).
- Upgradable slots: `weapon`, `ward`, `head`, `torso`, `legs`. `MAX_ITEM_LEVEL` = 10.
- Whetstones: `action_key` `upgrade_weapon_2` (+1→+2) and `upgrade_weapon_3` (+2→+3), weapons only, `POST /api/player/ {type_id: stone.id, action: "item", target_uuid}`; priced 10,000 and 50,000 gold in the cost.
- Projection: gold of step L→L+1 = `base x L` where `base = upgrade_cost_gold / level` of the item now; materials = `3 x L` of each of the item's `upgrade_materials` ids; stat gain of the next step = `upgrade_stats` (exact); later steps: if the item is at +1 now, `upgrade_stats / 2` (rounded) per step, otherwise `upgrade_stats` per step; time and orns are exact for the next step only ("unknown" later).
- Blend: `w = clamp(1 - (tierUpLevel - level) / 10, 0, 1)`; `tierUpLevel` from `GEAR_MODEL.tier_levels[tier + 1]` (ships `{"8": 175}`), unknown → `w = 0.5`; no next-tier regions → `w = 0`.
- Starting `GEAR_MODEL`: `speed_exp 0.76` (seconds per fight ∝ max(attack, magic)^-0.76), `hp_lost_exp 5.1` (HP lost per fight ∝ (defense + magic_defense)^-5.1 x (hp + ward)^-1), `loss_from_hp 1` (loss rate scales with HP lost), `death_seconds 18`, `estimate_p_next 0.5`.
- Gold reserve: `window.homeGoldReserve` (10M default) blocks a step whose gold would take the hero below it.
- Tests: `node --test patches/src/test/js/*.test.cjs` all green; build `source ~/.local/opt/morphe-env.sh && capped -m 2000M ./gradlew :patches:buildAndroid --no-daemon -q` after `./stop.sh` on the bed; validate `~/.local/opt/morphe/validate.sh <mpp> planner aethric`.

## Review Focus

- A two-handed weapon candidate empties the off-hand: its gain must subtract the worn off-hand's bonuses (Task 3 test `two-handed weapon loses the off-hand`).
- An item with an upgrade running counts at its target level and offers no step until collected (Task 1 test `running upgrade counts as its target, no step`).
- A step short of a material, of gold above the reserve, or at +10 is shown blocked with the reason and no button (Task 4 test `blocked rows say why`).
- A fresh profile with no Battle Log rows still produces a plan from estimates labelled as such (Task 2 test `no rows: estimated stats`).
- Items above the hero's tier appear as "after tier N" and never get a step (Task 4 test `higher-tier items wait`).

---

### Task 1: Upgrade paths per item

**Files:**
- Modify: `patches/src/main/resources/aethric/giga-quickhacks.js` (new section `/* ---- Upgrade Planner ---- */` after the Quick Upgrade section, before `/* ---- Auto Junk ---- */`)
- Modify: `patches/src/test/js/aethric-quest-harness.cjs` (add `'upgradePath', 'upgradeCandidates', 'regionStats', 'gearGain', 'blendWeight', 'planUpgrades'` to `EXPOSED`)
- Test: `patches/src/test/js/aethric-upgradeplan.test.cjs` (create)

**Interfaces:**
- Produces: `upgradePath(item, toLevel, opts) -> [{from, to, gain: {<stat>: n}, gold, mats: {<materialId>: n}, minutes|null, orns|null, exact, whetstone: actionKey|null}]`; `opts = {fromLevel?: number}` (a running upgrade's target). Stats use bonus names without `_bonus` (`magic`, `magic_defense`, ...).
- Produces: `upgradeCandidates(inventory, equipment, hero) -> {<slot>: {worn: item|null, spares: [item]}}` (usable, not locked, `upgradable`, same `place`).

- [ ] **Step 1: Write the failing tests**

```js
const tiamat = { uuid: 't1', archetype_name: 'Kostur Tiamata', place: 'weapon', type: 'weapon', level: 1, tier: 7, quality_id: 'ornate',
  magic_bonus: 325, upgradable: true, useable_by: [29], upgrade_stats: { magic_bonus: 84 }, upgrade_cost_gold: 813750,
  upgrade_cost_orns: 20, upgrade_cost_time: 60, upgrade_materials: [{ amount: 3, material: { id: 'rd', name: 'Red Draconite' } }] };
test('path: exact next step, then half the first gain; gold base x level; materials 3 x level; whetstones on weapons', () => {
  const p = upgradePath(tiamat, 4);
  assert.deepEqual(p.map(s => s.gain.magic), [84, 42, 42]);
  assert.deepEqual(p.map(s => s.gold), [813750, 1627500, 2441250]);
  assert.deepEqual(p.map(s => s.mats.rd), [3, 6, 9]);
  assert.deepEqual(p.map(s => s.whetstone), ['upgrade_weapon_2', 'upgrade_weapon_3', null]);
  assert.deepEqual(p.map(s => s.exact), [true, false, false]);
  assert.equal(p[1].minutes, null);
});
test('path from +2 repeats the exact gain; stops at +10', () => { /* robe +8, next {magic_defense_bonus: 22}: upgradePath(robe, 12) has 2 steps, gains 22, 22 */ });
test('running upgrade counts as its target, no step', () => { /* upgradePath(robe8, 9, {fromLevel: 9}) -> [] ; upgradePath(robe8, 10, {fromLevel: 9}) -> one step from 9, gold base x 9 */ });
test('candidates: usable by job id, unlocked, upgradable, by slot', () => { /* a [] useable_by item and a locked item are left out; worn per slot from equipment */ });
```

- [ ] **Step 2: Run** `node --test patches/src/test/js/aethric-upgradeplan.test.cjs` — expected FAIL (`upgradePath` is null).
- [ ] **Step 3: Implement `upgradePath` and `upgradeCandidates`** per Global Constraints (projection rules, whetstone only for `type === 'weapon'` at from 1 and 2).
- [ ] **Step 4: Run** the test file — expected PASS.
- [ ] **Step 5: Commit** `feat(Aethric): Upgrade Planner: upgrade paths and candidates`.

### Task 2: Region stats from the Battle Log

**Files:** Modify `giga-quickhacks.js` (same section); Test `aethric-upgradeplan.test.cjs`.

**Interfaces:**
- Produces: `battleLogRecent(days) -> Promise<[row]>` (newest-first IndexedDB cursor, stops at `ts < now - days`; localStorage fallback filtered).
- Produces: `regionStats(rows, regions, heroTier) -> {now: S, next: S|null}`, `S = {p, seconds, xp, fights, estimated}`; `regions = [{uuid, tier, bounds: [{left,right,top,bottom}]}]`. `now` = fights (won/lost/fled, one foe or more) in regions of `heroTier`; `next` = in regions of `heroTier + 1`; `null` when no region of that tier exists. Fewer than 30 fights → `estimated: true` with `p = GEAR_MODEL.estimate_p_next` (next) or 0.98 (now), `seconds`/`xp` from `now` (or 2 s / 80,000 when nothing).

- [ ] **Step 1: Failing tests:** `region stats: win rate, seconds, xp per region tier` (3 rows in a T7 region, 2 won → p 0.667 ... with 30+ rows built in a loop), `no rows: estimated stats` (`regionStats([], regions, 7).now.estimated === true`, `.next.p === 0.5`), `top tier: next is null`.
- [ ] **Step 2: Run** — FAIL. **Step 3: Implement.** **Step 4: Run** — PASS. **Step 5: Commit** `feat(Aethric): Upgrade Planner: region stats from the Battle Log`.

### Task 3: Value of a gear change

**Files:** Modify `giga-quickhacks.js` (add `// GEAR_MODEL:BEGIN` / `// GEAR_MODEL:END` with `var GEAR_MODEL = {...}` per Global Constraints, then the functions); Test `aethric-upgradeplan.test.cjs`.

**Interfaces:**
- Produces: `heroStatsWith(hero, worn, item, slot, equipment) -> stats` (hero totals minus the worn item's bonuses plus the item's; a two-handed weapon also removes the worn off-hand).
- Produces: `gearGain(before, after, S) -> number` relative change of `E = p x xp / (seconds + (1 - p) x death_seconds)` where `seconds' = seconds x (max(atk', mag') / max(atk, mag))^-speed_exp`, `hpLost' / hpLost = ((def'+res')/(def+res))^-hp_lost_exp x (hp+ward)/(hp'+ward')`, `p' = clamp(1 - (1 - p) x (hpLost'/hpLost)^loss_from_hp, 0, 1)`.
- Produces: `blendWeight(level, tier) -> number` per Global Constraints.

- [ ] **Step 1: Failing tests:**

```js
test('gear test anchor: +49 weapon magic on 1,090 magic gives about +2.9% at p 0.98', () => {
  const g = gearGain({ magic: 1090, attack: 297, defense: 414, magic_defense: 1557, hp: 2827, ward: 2768 },
                     { magic: 1139, attack: 297, defense: 414, magic_defense: 1557, hp: 2827, ward: 2768 }, { p: 0.98, seconds: 2.1, xp: 83000 });
  assert.ok(g > 0.025 && g < 0.035, g);
});
test('resistance matters more where fights are lost', () => { /* +136 res: gain at p 0.5 > 5 x gain at p 0.98 */ });
test('two-handed weapon loses the off-hand', () => { /* heroStatsWith with a 2H staff drops the worn shield's ward_bonus and magic_defense_bonus */ });
test('blend: 0.4 at 169 for tier 8 at 175, 0.9 at 174, 0 at 164, 0.5 when unknown', () => {});
```

- [ ] **Step 2: Run** — FAIL. **Step 3: Implement.** **Step 4: Run** — PASS. **Step 5: Commit** `feat(Aethric): Upgrade Planner: value of a gear change`.

### Task 4: The plan

**Files:** Modify `giga-quickhacks.js`; Test `aethric-upgradeplan.test.cjs`.

**Interfaces:**
- Consumes: Tasks 1-3.
- Produces: `planUpgrades(inventory, equipment, hero, stats, ongoing, opts) -> [row]`, sorted by `ratio` descending; `ongoing = {<uuid>: {to, readyAt}}`; `opts = {reserve}`; the blend comes from `blendWeight(hero.level, hero.tier)`. `row = {slot, item, worn, from, to, steps, gold, gainNow, gainNext, gain, ratio, wear: bool (spare overtakes the worn at `to`), overtakesAt|null, exact: bool, blocked: null | {reason: 'material'|'gold'|'max'|'running'|'tier', text}}`.
- Rules: per candidate, `to` = the level in (from, 10] with the best `gain / (gold + whetstone price)` among targets with `gain > 0`; per slot keep the best row plus at most 2 blocked or lower rows for display; materials counted from `inventory` (`type === 'material'`, `count`) against the path's cumulative needs; items with `tier > hero.tier` get `blocked.reason 'tier'` and text `after tier N`.

- [ ] **Step 1: Failing tests:** `ornate spare beats worn +9 → +10` (worn legendary robe +8 `{magic_defense 405, defense 103}`, next `{magic_defense_bonus 22, defense_bonus 5}`, gold 235,000, with `ongoing` to 9; ornate robe +1 `{307, 80}`, next `{63, 15}`, gold 29,375: the ornate row ranks above the worn row, `wear: true`, `overtakesAt: 4`, `to >= 5`), `blocked rows say why` (Tiamat +4 needing 12 rd with 3 held → `blocked.reason 'material'`, text contains `12` and `3`), `reserve blocks a step` (hero gold 10.5M, step 813,750, reserve 10M → `'gold'`), `higher-tier items wait`, `max level has no step`.
- [ ] **Step 2: Run** — FAIL. **Step 3: Implement.** **Step 4: Run** — PASS. **Step 5: Commit** `feat(Aethric): Upgrade Planner: ranked plan`.

### Task 5: Running upgrades, upgrade log rows, Do next step

**Files:** Modify `giga-quickhacks.js` (Blacksmith hook in `syncUpgradeFab` when `window.gigaSmith` appears; actions); Test `aethric-upgradeplan.test.cjs`.

**Interfaces:**
- Produces: `noteSmithState(smith, now)`: stores `ongoingUpgrades` as `gigaUpgradesOngoing` `{<uuid>: {to, readyAt: now + time_left min, before: {level, stats}}}` and, for each `finishedUpgrades` entry it knew, writes a Battle Log row `{type: 'upgrade', ts, name, place, from, to, gain: {...}, gold, orns, minutes, via: 'blacksmith'}` and forgets it.
- Produces: `doUpgradeStep(row) -> Promise<{ok, message}>`: whetstone step → POST player (any place on the map), then logs an `upgrade` row `via: 'whetstone'`; Blacksmith step → only when `window.gigaSmith` is open (`canUpgrade` then `gigaUpgrade`), else `{ok: false, message: 'Open a Blacksmith for this step'}`; refuses when the row is blocked; records the started upgrade in `gigaUpgradesOngoing`.

- [ ] **Step 1: Failing tests:** `blacksmith visit remembers running upgrades and logs finished ones` (fake smith with one ongoing, then finished → one Battle Log row `type 'upgrade'` with `from 3, to 4, gain {magic: 42}`), `whetstone step posts the stone and logs it`, `blacksmith step needs the Blacksmith open`, `blocked row is refused`.
- [ ] **Step 2: Run** — FAIL. **Step 3: Implement.** **Step 4: Run** — PASS. **Step 5: Commit** `feat(Aethric): Upgrade Planner: running upgrades, upgrade log, next step`.

### Task 6: Upgrades section and Blacksmith rank

**Files:** Modify `giga-quickhacks.js` (`buildAutomationTab`: `sectionTitle('Upgrades')` after the Automation section's toggles; Quick Upgrade panel `renderUpgradeList` adds a rank line and the plan's spare rows); Test `aethric-upgradeplan.test.cjs`.

**Interfaces:**
- Consumes: Tasks 4-5 (`planUpgrades`, `doUpgradeStep`, `fetchInventory`, `battleLogRecent(7)`).
- Produces: `loadUpgradePlan() -> Promise<{rows, checkedAt}>` (inventory + rows + regions from `gigaSceneApi`), cached 60 s.
- Row text (exact copy): line 1 `<n>. <Slot>: <item> +<from> → +<to><, then wear it if wear>` and `<gold> gold · <time or 'time unknown'>`; line 2 `<overtakes worn <worn> at +<overtakesAt>; >now +<gainNow %>, tier <tier+1> +<gainNext %> · <exact|projected>`; blocked rows show their `blocked.text` instead of the button; button `Do next step`. Slot names: Weapon, Off-hand, Head, Body, Legs. Under the rows: `Running at the Blacksmith: <item> → +<to> (<h> h), ...` from `gigaUpgradesOngoing`, or `Running upgrades: unknown until the next Blacksmith visit`.

- [ ] **Step 1: Failing tests:** `Automation tab has an Upgrades section with ranked rows` (filters tab walk as in `aethric-logupload.test.cjs`; first row text matches `/^1\. Body: .* \+1 → \+\d+, then wear it/`), `Quick Upgrade panel shows the plan rank`.
- [ ] **Step 2: Run** — FAIL. **Step 3: Implement.** **Step 4: Run** — PASS; then the full suite `node --test patches/src/test/js/*.test.cjs` — all pass.
- [ ] **Step 5: Commit** `feat(Aethric): Upgrade Planner: Upgrades section and Blacksmith rank`.

### Task 7: Build, live check, PR

- [ ] **Step 1:** `cd ~/.local/opt/morphe/aethric-web && ./stop.sh`; build and validate (Global Constraints) — expected `applied 2 failed []`, no SEVERE/ERROR/WARN.
- [ ] **Step 2:** `./start.sh <worktree>`; open Quick Hacks → Automation → Upgrades on the bed mage; expected: rows for at least Body, Off-hand and Weapon; the ornate robe path ranks with `then wear it`; the Tiamat +5 row is blocked on Red Draconite (needs 12, has 3); console has no new errors. Collect a screenshot.
- [ ] **Step 3:** At the home Blacksmith (`smith_trip.sh ""`), check that `gigaUpgradesOngoing` holds the 4 running +9 upgrades with ready times.
- [ ] **Step 4:** PR to `dev` with the design doc, this plan and the code; body lists tests, build/validate and the live check.
