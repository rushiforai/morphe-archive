# Auto Upgrade (phase 2) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** With Auto Upgrade on, the mod carries out the Upgrade Planner's plan by itself within the player's rules: whetstone steps anywhere, Blacksmith trips for the rest, dismantling spares for a missing material, and wearing an upgraded spare once it really beats the worn item.

**Architecture:** A periodic check (`upgradeCheck`) plans with phase 1's `loadUpgradePlan`, picks actions with pure functions (`chooseUpgradeActions`, `pickDismantle`, `betterToWear`), does the ones that need no town (whetstones, dismantles, equips) at once, and starts a Blacksmith trip state machine (`upgradeTrip`, modelled on Potion Refill) for the rest. During a trip `window.gigaRefillActive` is set, which Auto Battle, XP Region, tours, gathering and walking already respect; Potion Refill learns to wait for it too.

**Spec:** `docs/superpowers/specs/2026-12-29-aethric-auto-upgrade-design.md` (phase 2). Phase 1 (planner) is merged (#139).

## Global Constraints

- Code in `patches/src/main/resources/aethric/giga-quickhacks.js` (new section `/* ---- Auto Upgrade ---- */` after the Upgrade Planner section); settings also in `patches/src/main/kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt` (default, saveProfile, loadProfile key list); tests in `patches/src/test/js/aethric-autoupgrade.test.cjs`; harness `EXPOSED` gains the new functions.
- Settings (globals, saved): `autoUpgrade` false; `upgradeDailyBudget` 5,000,000; `upgradeCheckHours` 6; `upgradeKeepStones` 0; `autoDismantle` true. The gold reserve is the existing `homeGoldReserve` (10M), as in phase 1.
- Constants: `UPGRADE_MIN_VALUE = 0.002` (gain per 1M gold of cost); `DISMANTLE_DAY_MAX = 20`; `UPGRADE_TRIP_PHASE_MS = 60000`; `UPGRADE_TICK_MS = 5000`.
- Daily ledger in localStorage `gigaUpgradeSpend` `{day, gold, dismantled}`; `day = Math.floor(now / 86400000)`.
- Sale value of an item = `floor(price_gold / 4)` (the game's own shop shows that).
- Never match game text; match `shop_type` (Blacksmith = 1), `action_key`, `place`, `quality_id`, uuids.
- Never press "upgrade again"; never dismantle worn, loadout, locked, ornate-or-better, or plan items.
- Tests: `node --test patches/src/test/js/*.test.cjs` all green; capped Gradle build + `validate.sh`; live check on the bed mage.

## Review Focus

- The reserve and the daily budget both hold for Blacksmith steps (Task 1 test `budget and reserve limit the steps`).
- A dismantle never touches a plan item, a worn/locked/ornate item, or more than the step needs, and counts sale value as cost (Task 2 tests).
- No trip starts during a fight, dungeon, refill, tour, Auto Quests or fishing, and Potion Refill never starts during an upgrade trip (Task 4 test `trips wait for other work`).
- Two failed trips in a row stop Auto Upgrade until it is switched off and on (Task 4 test).

---

### Task 1: Choosing actions

**Interfaces:** `chooseUpgradeActions(rows, ctx) -> {stones: [row], smith: [row], dismantleFor: [row], equip: [row]}` with `ctx = {gold, reserve, budgetLeft, stones: {<action_key>: count}, keepStones, now}`.
- `value(row) = row.gain / max(1, cost) * 1e6` where cost = gold of the steps plus whetstone prices; rows under `UPGRADE_MIN_VALUE` are ignored.
- First step a whetstone and that stone's count > keepStones → `stones` (one per row).
- First step at the Blacksmith, not blocked, `step.gold <= budgetLeft` (running total) and `gold - spent >= reserve + step.gold` → `smith`.
- Blocked by `material` only, gold and budget fine → `dismantleFor`.
- `equip`: rows with `wear` whose item at its CURRENT level already beats the worn item (`row.overtakesAt != null && row.overtakesAt <= row.item.level`) and no upgrade running on it.

Tests: `whetstones first, keep the last few`, `budget and reserve limit the steps`, `low-value rows are ignored`, `material-blocked rows ask for dismantling`, `a spare that already beats the worn item is worn`.

### Task 2: Dismantling

**Interfaces:** `planProtectedUuids(rows) -> {uuid: true}` (every item in the plan); `protectedUuids(equipment)` also returns those (shared with Quick Upgrade, Auto Junk, Story Dismantle). `pickDismantle(inventory, row, protect, yields, ctx) -> {items: [item], gives: n, saleValue, ok, reason}`; `ctx = {dismantledToday}`.
- Sources: weapon/armor, own `upgrade_materials[0].material.id` = the missing material, not protected/worn/locked, quality below ornate, weaker than `row.item` (lower tier, or same tier with lower quality and level ≤), weakest first; yield from `yields[base_name][id]` else 1; a never-dismantled kind only one item.
- `ok` only if enough is gathered, `dismantledToday + items.length <= DISMANTLE_DAY_MAX`, and the row's value with `saleValue` added to its cost still clears `UPGRADE_MIN_VALUE`; else `reason` (`'not enough spares'`, `'daily limit'`, `'worth more sold: <x> gold'`).
- `dismantleItems(items, materialId) -> Promise<{gained}>`: `POST /api/inventory/ {uuid, quantity: 1, action: 'dismantle'}` one by one, reads the material count after each, learns yields (`gigaDismantleYields`), writes `type: 'dismantle'` Battle Log rows, stops on a surprise.

Tests: `dismantle picks weakest matching spares, never plan or ornate items`, `sale value counts as cost: expensive sources are refused`, `unknown kinds go one at a time`, `daily limit`, `Auto Junk keeps plan items`.

### Task 3: The check

**Interfaces:** `upgradeCheck(now) -> Promise<{did: [text], trip: bool}>`: plans (fresh), runs `stones` (via phase 1 `doUpgradeStep`), dismantles for `dismantleFor` rows when `autoDismantle`, equips `equip` rows unless `autoEquip` (`POST /api/equip/ {place, item_id, type: 'world'}`, then `signals`/reload of `currentUser` via the bridge's player refresh if present), updates the ledger, and returns `trip: true` when `smith` rows remain or a running upgrade is ready (`ongoing.readyAt <= now`). `upgradeNextCheckAt(now)`: min(last check + `upgradeCheckHours`, earliest `readyAt`, level/tier change → now).

Tests: `check does stones and equips at once and asks for a trip`, `no trip when nothing is due`, `a ready upgrade asks for a trip`, `level-up brings the check forward`, `Auto Equip on: no equipping`.

### Task 4: The trip and the tick

**Interfaces:** `upgradeTrip` phases `start → enter-town → wait-town → open-smith → wait-smith → work → leave → wait-world`; `startUpgradeTrip(rows)`, `advanceUpgradeTrip(now)`, `autoUpgradeTick()` (every `UPGRADE_TICK_MS` while `autoUpgrade`), `syncAutoUpgrade()`.
- Start only when not `inBattle`, `gigaRefillActive`, `gigaTourActive`, `gigaDungeonActive`, `autoQuest` busy, or fishing; sets `gigaRefillActive = true`; Potion Refill does not start while `gigaRefillActive` without its own trip.
- Town: `home` via `gigaSceneApi.enterTown`; Blacksmith = `shops()` entry with `shop_type === 1`; `work`: `noteSmithState`, then each row's first step with `doUpgradeStep` (re-checks `canUpgrade`), then equip check, then `leave`.
- A phase over `UPGRADE_TRIP_PHASE_MS` aborts (leave town if entered) with a toast; two failed trips in a row → `upgradeHalted = true` (toast "Auto Upgrade stopped after two failed trips; switch it off and on to retry").

Tests: `trip: home, Blacksmith, steps, leave; Auto Battle waits meanwhile`, `trips wait for other work`, `Potion Refill waits for an upgrade trip`, `two failed trips stop Auto Upgrade`.

### Task 5: Settings and UI

- Upgrades section: toggle **Auto Upgrade** (desc "Do the plan's steps by itself: whetstones, Blacksmith trips, wearing better gear; never below the gold reserve"), cycles **Daily Budget** (1M, 2M, 5M, 10M, 25M), **Check Every** (1, 3, 6, 12, 24 h), **Keep Whetstones** (0, 5, 10, 20), toggle **Auto Dismantle** ("Dismantle weak spares for a planned step's missing material (never plan items, worn, locked or ornate+; at most 20 a day)"); status line `Auto Upgrade: next check HH:MM · spent today X of Y`.
- Kotlin globals/save/load for the five settings.

Tests: `settings are saved and loaded`, `Upgrades section has the Auto Upgrade settings`.

### Task 6: Build, live check, PR

- Full suite, capped build + validate; bed: turn Auto Upgrade on for the mage, watch one check (expected: equip/whetstone actions or "nothing worth it"; the 4 running +9 upgrades become ready ~11:50-13:10 → a trip collects them); PR to dev.
