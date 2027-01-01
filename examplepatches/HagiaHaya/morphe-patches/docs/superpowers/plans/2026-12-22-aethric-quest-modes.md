# Aethric Auto Quests modes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Quests tab with a teleport switch (walk mode), no water landings, NPC quest pickup on
the map and in towns, quest item objectives (drops and shops), and a town tour when idle.

**Architecture:** Bundle bridges (`avalon-*.js` `gigaSceneApi`, `itemids-*.js`
`gigaQuestBridge`) expose walkability, towns, NPCs and the shopkeeper endpoint. All logic
lives in `giga-quickhacks.js` (Auto Quests section) as small functions driven by the
existing 1 s tick, tested with the shipped script in `node:vm`.

**Tech Stack:** plain ES5 JavaScript (Quick Hacks), Vite ES module chunks, Kotlin patch
(globals/profile), `node --test`.

**Spec:** `docs/superpowers/specs/2026-12-22-aethric-quest-modes-design.md`

## Global Constraints

- New globals: `autoQuestTeleport` (true), `autoQuestBuy` (true), `autoQuestTour` (true);
  declared in Kotlin `GIGA_GLOBALS_JS`, `ensureGlobal` in Quick Hacks, saved/loaded in
  `saveProfile`/`loadProfile` (load only when `!= null`).
- Never substitute `(0,0)` for an unknown position; every late callback checks `questRunId`.
- Shop types read: 0, 40 (`item_id: id`, `quantity`), 10, 11 (`item_id: uuid`, one per request).
- Teleport/walk destinations pass through `nearestWalkable` (search radius 12).

## Review Focus

- Walk mode with a hero that never moves (path refused everywhere): objective must be skipped, not hang.
- Teleport destination on water with no walkable tile in radius: teleport is refused (returns false), loop moves on.
- Item name absent from every drop list and shop: objective rests, tour runs, no request storm.
- Not enough gold for a known offer: falls through to drop hunting.
- Turning Auto Quests off mid-tour or mid-buy: no late callback buys or enters a town.

---

### Task 1: Map and quest bridges

**Files:** Modify `bundles/avalon-C4zSlzPr.js` (`gigaSceneApi`), `bundles/itemids-BSym0T5E.js`
(`gigaQuestBridge.endpoints.shopkeeper = qt`); Test `aethric-autoquest.test.cjs`.

**Produces:** `api.walkable(loc) -> bool`, `api.nearestWalkable(loc, r=12) -> {x,y}|null`,
`api.teleportTo(loc) -> bool` (snapped; false when none), `api.walkTo(loc) -> bool` (snapped),
`api.townTile(uuid) -> {x,y}|null`, `api.towns() -> [{uuid,name,tier,x,y}]`,
`api.npcs() -> [{id,uuid,name,x,y,hasNew,hasActive}]`, `api.refresh(cb)` (populate with callback),
`api.enterTown(uuid, walkOnly) -> bool` (walkOnly: refuse when farther than `vh`, no forceLocation).

- [ ] Test: bridge snaps a water target to the nearest land tile for teleport and walk, refuses all-water, lists towns/NPCs, enterTown walkOnly refuses far and enters near without force.
- [ ] Implement, run `node --test patches/src/test/js/*.test.cjs`, commit.

### Task 2: Settings and Quests tab

- [ ] Test: defaults (true,true,true), survive a profile reload; `buildQuestsTab()` has the five toggles; Automation tab no longer has Auto Quests.
- [ ] Implement globals, Kotlin save/load, `buildQuestsTab`, tab entry `['quests','Quests']`; commit.

### Task 3: Walk mode travel

**Produces:** `questTravelStep(api, travel, now) -> 'arrived'|'travelling'|'failed'` with
`travel = makeQuestTravel(dest, range)`; hop fractions 0.5, 0.25 (>= 8 tiles); stall 15 s;
re-issue walk only when `!api.moving()` and >= 1.5 s since the last one.

- [ ] Test: teleport off → kill search walks to the region (no `tp`), engages a mob seen on the way, a refused path hops, a stalled walk skips the location; patrol never teleports; talk objective walks to the town tile then enters with walkOnly.
- [ ] Implement (`performQuestKill` phase `travel`, patrol far points, talk/tour town trips); commit.

### Task 4: NPC quests

**Produces:** `npcQuestActions(quests, tier) -> [{action:'accept'|'complete', quest}]`;
NPC job runs on the map or in town.

- [ ] Test: actions (accept takeable, complete accepted+all tasks done, skip tier/completed); world NPC with "!" within 40 tiles is approached, then GET npc → POST accept; town NPC with `has_active_quests` gets complete.
- [ ] Implement; commit.

### Task 5: Item objectives and drop index

**Produces:** `parseItemObjectives(metaHints, trackedQuests)`, `itemTaskName(label)`,
`dropSources(index, item) -> [{typeId, seeds}]`, drop index builder (`gigaQuestDrops`).

- [ ] Test: tracked `items` task "Zdobądź przedmiot: Zielony Kryształ" → hunts the monster whose drops list it, in its Found-in region; index pages until `has_next` false; a miss rests the objective.
- [ ] Implement; commit.

### Task 6: Shop catalog, buying, town tour

**Produces:** `shopBuyRequest(shopType, item, qty)`, `findShopOffer(catalog, item)`,
catalog `gigaQuestShops`, tour state.

- [ ] Test: idle → enters nearest unlocked unvisited town, reads shops of types 0/10/11/40, leaves; next item objective with a catalog offer → travels to the town and buys the missing count (Market with quantity, Bazaar per unit); unaffordable offer → hunts drops; turning off mid-buy sends nothing more.
- [ ] Implement; commit.

### Task 7: Verify and ship

- [ ] `node --test`, syntax checks, capped Gradle build, `validate.sh` for aethric, zip byte checks, review, PR into `dev`.
