# Aethric Tour All Towns + Item Finder Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A Quests-tab button that tours every enterable town, records shop stock, Herbalist recipes and nearby traders in the Auto Quests shop catalog, plus an Item Finder over that catalog and the Codex drop index.

**Architecture:** A new tour state machine in `giga-quickhacks.js` (own 1 s timer, `window.gigaTourActive` flag) reusing `makeQuestTravel`/`questTravelStep`, `questTeleports`, `rememberShop` and the `gigaQuestBridge`/`gigaSceneApi`/`gigaTownApi` bridges. One new map-bridge function `traders()` in `avalon-*.js`.

**Tech Stack:** Plain ES5 browser JS (Quick Hacks), Vite ES-module chunk edits, Node `node:test` + `vm` harness.

**Spec:** `docs/superpowers/specs/2026-12-23-aethric-town-tour-design.md`

## Global Constraints

- Shop types read: `[0, 10, 11, 17, 40]`; pace 700 ms (`QUEST_SHOP_PACE_MS`); request timeout 15 s (`QUEST_SHOP_REQUEST_TIMEOUT_MS`); town mount timeout 10 s (`QUEST_TOWN_ENTER_TIMEOUT_MS`); trader range 15 tiles; tick 1000 ms.
- Storage key stays `gigaQuestShops`; existing fields keep their meaning.
- Never send a buy request or a battle request from the tour.
- Tests resolve chunks by prefix (version-agnostic), via `aethric-quest-harness.cjs`.

## Review Focus

- Potion refill trip starting while the tour is inside a town: tour must recover (travel again once) and not stall.
- Player leaves the town by hand or opens a fight mid-read: no stall, no duplicate requests.
- Shop request that never answers, or answers after its timeout: skipped once, late answer ignored.
- Stop pressed mid-request: no further requests, flag cleared, other automation resumes.
- Hero tier missing / no towns / no position: tour ends with a message instead of spinning.

---

### Task 1: Catalog fields, recipes, town-only offers

**Files:** Modify `patches/src/main/resources/aethric/giga-quickhacks.js`; Test `patches/src/test/js/aethric-towntour.test.cjs` (new); Modify `patches/src/test/js/aethric-quest-harness.cjs` (EXPOSED names + tour tick hook).

**Interfaces:**
- Produces: `rememberShop(town, shop, kind, inventory, extra)` — `extra` optional `{townName, trader, x, y}` merged into the entry; kind 17 stores `recipes[]` (`{makes:{id,name,icon,tier}, requires:[{uuid,name,icon,amount}]}`).
- Produces: `findShopOffer` skips shops without `town`.

- [ ] Test `herbalist recipes are stored with their ingredients` (rememberShop kind 17 -> `recipes[0].requires[0].amount === 2`, `items` empty).
- [ ] Test `trader offers are never chosen for buying` (catalog with cheaper trader entry `town:null` -> offer is the town shop).
- [ ] Run, see FAIL; implement; run, PASS; commit.

### Task 2: Item Finder lookup

**Interfaces:** Produces `findItemSources(catalog, drops, query) -> Array<{kind:'sold'|'trader'|'recipe'|'drop', item, price?, shop?, town?, townName?, at?, requires?, monster?, seeds?, x?, y?}>`: case-insensitive substring on item names (`items[].name`, `recipes[].makes.name`, drop names); query under 2 chars -> `[]`; sold+trader by price ascending, then recipes, then drops; max 30.

- [ ] Test `item finder lists shops cheapest first, then recipes and drops`.
- [ ] Test `item finder ignores one-letter queries`.
- [ ] FAIL, implement, PASS, commit.

### Task 3: Tour state machine

**Interfaces:**
- Produces: `startTownTour()` (bool: started), `stopTownTour(message)`, `townTourTick()`, `townTourStatus() -> string`, global `window.gigaTourActive`.
- Phases: `plan` (needs world map; builds nearest-first queue of `api.towns()` with tier <= `questHeroTier()`), `travel`, `enter`, `read`, `leave`; per-town `retries` (max 1 re-travel after losing the town).
- Holds (phase clock and travel stall restarted): `inBattle`, `gigaRefillActive`.
- Other loops: add `window.gigaTourActive` to the early returns of `performGather`, `performAutoFish`, `performWalk`, `doStartBattle`, and the refill hold in `performAutoQuest`.

- [ ] Tests (harness `questGame` with `window.autoQuest = false`, fake towns, `fakeTown` with shops):
  - `tour teleports into each town nearest first, reads its item shops and ends with a summary` (2 towns, shop types 0/17/29: GETs only for 0 and 17; toast contains `2 towns`).
  - `tour walks to the gate when Teleport is off` (`enterTown(uuid, true)` after walks).
  - `a town that never mounts is skipped as failed`.
  - `a refill trip mid-read makes the tour travel to the town again once`.
  - `stop mid-request sends nothing more and clears gigaTourActive`.
  - `a late shop answer after its timeout is ignored`.
  - `auto battle, gather and quests start nothing while the tour runs`.
  - `towns above the hero tier are left out`.
- [ ] FAIL, implement, PASS, commit.

### Task 4: Traders on the map

**Files:** Modify `bundles/avalon-*.js` (`gigaSceneApi.traders()` next to `mobs()`, `//GIGA:` comment): ephemeral nodes with `entity.type === "shop"` -> `{id, name, x, y}` (location `[y, x]` like `mobs()`).

- [ ] Test `tour reads a trader within 15 tiles once and stores its position` (and not one at 20 tiles).
- [ ] Test (source) avalon exposes `traders:`.
- [ ] FAIL, implement, PASS, commit.

### Task 5: Quests tab UI

- [ ] `buildQuestsTab` gets sections `Town Tour` (button toggling start/stop, status line refreshed by the stats timer) and `Item Finder` (input, results list). CSS: `.giga-qh-input`, `.giga-qh-results`.
- [ ] Test `quests tab has the tour button and item finder` (button click starts the tour; input event fills results).
- [ ] Full suite, syntax checks, capped build, validate Aethric, `.mpp` byte check, commit, push, PR.
