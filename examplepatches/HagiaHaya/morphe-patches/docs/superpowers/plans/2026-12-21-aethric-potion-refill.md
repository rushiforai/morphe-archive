# Hero of Aethric Potion Refill Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add automatic potion refilling at the Origin Town Market to the GigaAethric Quick Hacks mod.

**Architecture:** Two bridge points in the game's Vite chunks (world-map/town in `avalon`, Market in
`common`) expose the game's own town, shop-opener and buy requests. `giga-quickhacks.js` holds the
settings, Refill tab and a small tick-driven state machine that detects low potion stock, travels to
Origin Town, buys selected Health/Mana potions up to target amounts and resumes automation.

**Tech Stack:** Kotlin patch (Morphe), plain ES5-ish JavaScript in WebView assets, Node `node:test`
regression suites, Gradle `:patches:buildAndroid`, Morphe Desktop CLI validation.

**Spec:** `docs/superpowers/specs/2026-12-21-aethric-potion-refill-design.md`

## Global Constraints

- Only support Hero of Aethric 4.0.11 (`Constants.COMPATIBILITY_AETHRIC`).
- Keep globals on `window`; the quickhacks/menu and ES modules run in separate scopes.
- Keep one settings schema: update `saveProfile`/`loadProfile` in `GigaAethricPatch.kt`; do not
  edit `itemids-*.js` globals for profile fields.
- `Auto Potion Refill` off must do no work.
- Potions are identified by icon filename `<tier>_<health|mana>_potion.png` (localized names vary).
- Match existing Quick Hacks UI helpers (`makeToggle`, `makeCycle`, `makeStepper`, `makeRow`).
- Run Gradle under `capped -m 2000M` and `source ~/.local/opt/morphe-env.sh`; never run heavy
  jobs concurrently.
- Worktree: `/home/hermes/projects/wt-potion-refill` (branch `feat/aethric-potion-refill`).

## Review Focus

- Low-water hysteresis: a refill trip must not start on every potion consumed; it starts only below
  `Refill Below`, then tops up to `Keep At`, and clamps to Market stock and gold.
- Shortfall backoff: a Market that cannot supply the target must not spin trips every tick; the
  trip result is reported once and retried after 5 minutes.
- Location transitions: already in Origin Town (stay in town, no teleport), in another town (leave
  first), on the world map (go to Origin Town). Automation resumes only after the trip ends.
- Missing infrastructure: no Market in Origin Town, closed/failing shop payload, or missing
  `gigaPlayer.inventory`/bridge must abort safely and clear `gigaRefillActive`.
- Inventory/gold freshness: purchase quantities are re-read from live inventory/shop/gold before
  each buy; each configured potion is attempted at most once per trip.

---

### Task 1: Settings, potion helpers and Refill tab

**Files:**
- Modify: `patches/src/main/kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt`
- Modify: `patches/src/main/resources/aethric/giga-quickhacks.js`
- Create: `patches/src/test/js/aethric-potion-refill.test.cjs`

**Interfaces:**
- Produces window settings: `autoPotionRefill: boolean` (false), `potionRefillHealth` and
  `potionRefillMana` (`"off"|"small"|"large"|"greater"|"super"|"x"`), `potionRefillHealthLow` /
  `potionRefillHealthKeep` / `potionRefillManaLow` / `potionRefillManaKeep: number` (10 / 20).
- Produces inside `giga-quickhacks.js` (test hooks exposed in the final readyState block):
  `potionIconKey(icon: string) -> string|null` (`"<tier>_<health|mana>"`),
  `heldPotionCount(inventory: Array, key: string) -> number`,
  `activePotionRefillGoals() -> [{ key, name, low, keep }]`,
  `purchaseQuantity(need: number, item: object|null, gold: number) -> number`.
- Produces Refill tab `['refill', 'Refill']` and `buildRefillTab()` with toggle, Health/Mana tier
  cycles, `Refill Below` and `Keep At` steppers (1..999, step 1), and a hint paragraph.

- [ ] **Step 1: Write the failing tests**

Create `patches/src/test/js/aethric-potion-refill.test.cjs` modeled on
`aethric-autofisher.test.cjs`. Load `globals` from `GigaAethricPatch.kt`, `quick` from
`giga-quickhacks.js`, `itemGlobals` from `itemids-BSym0T5E.js`. Inject test hooks by replacing the
final `if (document.readyState ===` with:

```js
window.gigaRefillTest = {
    key: potionIconKey, held: heldPotionCount, goals: activePotionRefillGoals,
    qty: purchaseQuantity, tick: autoRefillTick, sync: syncAutoRefill,
    battle: doStartBattle, walk: performWalk, gather: performGather,
    fish: performAutoFish, heal: performAutoHeal,
    state: function () { return refill; }
}; if (document.readyState ===
```

Add tests asserting:
- saved profile round-trips all seven settings; a fresh profile defaults `autoPotionRefill` to
  `false`, tiers to `"off"`, low to 10, keep to 20;
- `key("https://cdn/x/img/useables/x_health_potion.png?v=2") === "x_health"`,
  `key("img/useables/super_mana_potion.png") === "super_mana"`, `key("img/items/gold.png") === null`;
- `held([{icon:"img/useables/x_health_potion.png",count:3},{icon:"img/useables/x_health_potion.png",count:2},{icon:"img/useables/x_mana_potion.png",count:9}], "x_health") === 5`;
- goals: `potionRefillHealth="x"`, low 20, keep 60 gives `{key:"x_health",name:"X Health Potion",low:20,keep:60}`;
  tier `"off"` or low/keep <= 0 gives no goal; keep < low clamps `keep` to `low`;
- `qty(30, {quantity:10, price:5}, 100) === 10`; `qty(3, {quantity:10, price:5}, 14) === 2`;
  `qty(5, null, 100) === 0`; `qty(5, {quantity:0, price:5}, 100) === 0`;
  `qty(5, {quantity:5, price:0}, 100) === 0`.

Run: `node --test patches/src/test/js/aethric-potion-refill.test.cjs` — expect failure on missing
hooks/settings.

- [ ] **Step 2: Add defaults and persistence in `GigaAethricPatch.kt`**

In `GIGA_GLOBALS_JS` add defaults after `window.autoFisher = false;`. Add all seven fields to the
object passed to `localStorage.setItem('gigaConfig', JSON.stringify({...}))` in `saveProfile`, and
restore them in `loadProfile` using null guards for the numeric fields (pattern of
`if (config.inBattlePotions != null) ...`). Add the same `ensureGlobal` defaults near the top of
`giga-quickhacks.js`:

```js
ensureGlobal('autoPotionRefill', false);
ensureGlobal('potionRefillHealth', 'off');
ensureGlobal('potionRefillHealthLow', 10);
ensureGlobal('potionRefillHealthKeep', 20);
ensureGlobal('potionRefillMana', 'off');
ensureGlobal('potionRefillManaLow', 10);
ensureGlobal('potionRefillManaKeep', 20);
```

- [ ] **Step 3: Implement the four helpers in `giga-quickhacks.js`**

Place a new `/* ---- Potion Refill ---- */` section before `/* ---- Auto Walk ---- */` with:

```js
var REFILL_TIER_LABELS = { small: 'Small', large: 'Large', greater: 'Greater', super: 'Super', x: 'X' };
function potionIconKey(icon) { /* regex (?:^|\/)(small|large|greater|super|x)_(health|mana)_potion\.png(?:[?#].*)?$ */ }
function heldPotionCount(inventory, key) { /* sum Number(item.count) where count > 0 and key matches */ }
function refillGoal(kind, tier, low, keep) { /* null for off/unknown/<1; keep = Math.max(low, keep) */ }
function activePotionRefillGoals() { /* health then mana from window settings */ }
function purchaseQuantity(need, item, gold) {
    // 0 when need<=0, item missing, price<=0, stock 0; else min(need, floor(gold/price), stock or need)
}
```

- [ ] **Step 4: Build the Refill tab**

Add `REFILL_TIER_OPTIONS` (`OFF`,`Small`,`Large`,`Greater`,`Super`,`X` mapping to `off`/tier keys).
Add `buildRefillTab()` in section 5 using `sectionTitle`, `makeToggle`, `makeCycle`, `makeStepper`
and a `giga-qh-hint` paragraph explaining `Refill Below` / `Keep At`. Register `['refill', 'Refill']`
in `buildUI` (between Automation and Filters), handle it in `renderTab` and call `syncAutoRefill()` +
`saveSettings()` from the toggle. Define stub `syncAutoRefill = function () {}` only if Task 2 is
not done yet (Task 2 replaces it with the real loop).

Add the test-hook injection line to the final readyState block.

- [ ] **Step 5: Run tests and syntax check**

Run: `node --test patches/src/test/js/aethric-potion-refill.test.cjs` — PASS; `node --check patches/src/main/resources/aethric/giga-quickhacks.js` — PASS.

- [ ] **Step 6: Commit**

```bash
git add patches/src/main/kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt patches/src/main/resources/aethric/giga-quickhacks.js patches/src/test/js/aethric-potion-refill.test.cjs
git commit -m "feat(Aethric): Add Potion Refill settings and tab"
```

---

### Task 2: Automatic refill trip state machine

**Files:**
- Modify: `patches/src/main/resources/aethric/giga-quickhacks.js`
- Modify: `patches/src/test/js/aethric-potion-refill.test.cjs`

**Interfaces:**
- Consumes Task 1 helpers/settings.
- Produces `window.gigaRefillActive` (boolean), `refill` trip state, `refillTimer`,
  `performPotionRefill()`, `autoRefillTick()`, `syncAutoRefill()`, and `finishRefillTrip()`.
- Consumes bridges: `window.gigaSceneApi.goToTown(uuid, ok, fail)`,
  `window.gigaTownApi.{uuid(), loaded(), shops(), openShop(shop), leave()}`,
  `window.gigaMarket.{shop, user.gold, loading, closeShop(), gigaBuy(item, qty, cb)}`.

**Trip phases:** `start` -> (`wait-world` if leaving another town) -> `enter-town` -> `wait-town`
-> `find-market` -> `wait-shop` -> `buy` -> `close` -> (`wait-world-exit` if the trip entered the
town) -> finish. Each phase has a 20 s timeout (`REFILL_PHASE_TIMEOUT_MS = 20000`); the refill tick
is 1000 ms; shortfall retry is `REFILL_RETRY_MS = 300000`.

- [ ] **Step 1: Add failing behaviour tests**

Extend `aethric-potion-refill.test.cjs` with fake `gigaPlayer` (`inventory` + `user.gold`),
fake `gigaSceneApi.goToTown(uuid, ok, fail)`, fake town API (`uuid`, `loaded`, `shops`, `openShop`,
`leave`) and fake `gigaMarket` (shop inventory/gold/loading, `gigaBuy(item, qty, cb)` pushing
`{itemId, qty}` and calling `cb(true)`, `closeShop()`). Use the mutable clock and call
`window.gigaRefillTest.tick()` once per simulated second. Assert:
1. World-map trigger: settings health `x`, low 20, keep 60; inventory 5 x_health; market x_health
   stock 10, price 5, gold 100. Tick sequence calls `goToTown("home")`, opens the shop
   `shop_type == 40`, buys 10 x_health, closes shop, leaves town; final state clears
   `window.gigaRefillActive`; toast mentions `Refilled 10 X Health Potion`;
   `window.gigaRefillTest.battle()`/`fish()`/`walk()`/`gather()`/`heal()` do not act while
   `gigaRefillActive` is true.
2. Already in Origin Town (`gigaTownApi.uuid() === "home"`, loaded): no `goToTown`, no `leave`,
   buys, closes shop, stays in town.
3. In another town (`uuid() === "loton"`): calls `leave()` first, waits for world map, then
   follows the world-map path.
4. Not triggered at or above `Refill Below`, triggered below it; buying stops at `Keep At`.
5. Stock/gold shortfall: buys `min(need, stock, floor(gold/price))`, reports `Short on ...`, and a
   second tick at the same clock does not start another trip until 300000 ms pass.
6. In battle (`window.inBattle = true`) or fishing scene: no trip starts.
7. Market-less town: toast reports `No Market in Origin Town`, `gigaRefillActive` clears.
8. Settings off: tick performs nothing.

- [ ] **Step 2: Run tests to verify they fail**

Run: `node --test patches/src/test/js/aethric-potion-refill.test.cjs` — expect failures for trip
behaviour.

- [ ] **Step 3: Implement the state machine in `giga-quickhacks.js`**

Add state/constants/helpers:
- `refill`, `refillTimer`, `refillNextAt = 0`, `window.gigaRefillActive = false`,
  `REFILL_TICK_MS = 1000`, `REFILL_PHASE_TIMEOUT_MS = 20000`, `REFILL_RETRY_MS = 300000`.
- `potionInventory()`: returns `(window.gigaPlayer && window.gigaPlayer.inventory) || null`.
- `potionGold()`: `gigaMarket.user.gold`, then `gigaPlayer.user.gold`, then `liveHero().gold`, else 0.
- `marketPotionItem(inventory, key)`: first `type === "useable"` item with matching
  `potionIconKey(item.icon)` and positive/absent `quantity`.
- `setRefillPhase(phase)` sets `refill.phase` and `refill.phaseAt = Date.now()`.
- `startRefillTrip(goals)`: stores `heldAtStart` per goal, queues goals with held < keep,
  `startedInHome = false`, `enteredTown = false`, `bought = []`, `short = []`, `index = 0`,
  `waiting = false`; sets `window.gigaRefillActive = true`; phase `start`.
- `finalizeRefill(failMessage)`: computes still-short goals from `heldAtStart` + bought quantities,
  shows one toast (purchases and/or `Short on ...`, or the failure message), sets
  `refillNextAt = stillShort.length ? Date.now() + REFILL_RETRY_MS : 0`, clears trip state and
  `window.gigaRefillActive`.
- `advanceRefillTrip(now)`: phase switch implementing the trip described in the spec:
  - `start`: if `gigaTownApi` and uuid `"home"` -> set `startedInHome` and phase `find-market`;
    if another town -> `gigaTownApi.leave()` and phase `wait-world`; else call
    `gigaSceneApi.goToTown("home", ok->{enteredTown=true; wait-town}, fail->finish)` and phase `enter-town`.
  - `wait-world`: wait for `!gigaTownApi && gigaSceneApi.goToTown` then phase `start`.
  - `enter-town`: wait for callback/timeout.
  - `wait-town`: wait for `gigaTownApi.uuid() === "home" && gigaTownApi.loaded()` -> `find-market`.
  - `find-market`: pick shop with `shop_type == 40 || type === "market"`; none -> finish with
    `No Market in Origin Town` (leaving town first if entered); else `openShop` and `wait-shop`.
  - `wait-shop`: wait for `gigaMarket.shop && shop.uuid === refill.shopUuid && !gigaMarket.loading`;
    build queue; phase `buy`.
  - `buy`: skip goals already at keep; if `gigaMarket.loading` wait; compute
    `purchaseQuantity(keep - held, item, potionGold())`; if 0 mark short and advance index; else set
    `refill.waiting = true` and call `gigaMarket.gigaBuy(item, qty, cb)` where cb records bought or
    short, clears waiting and advances index. Each goal attempted once per trip.
  - `close`: call `gigaMarket.closeShop()` if present; if `enteredTown && gigaTownApi` call
    `gigaTownApi.leave()` and phase `wait-world-exit`; else finalize.
  - `wait-world-exit`: wait for `!gigaTownApi && gigaSceneApi` (or timeout) then finalize.
  - timeout: abort, closing/leaving when inside town, with message `Potion refill timed out`.
- `performPotionRefill()`: no-op unless `window.autoPotionRefill`; advance active trip; respect
  `refillNextAt`, `window.inBattle`, `isFishingScene()`; skip when any goal is not below its `low`
  or no goal is below its `keep`; otherwise `startRefillTrip(goals)`.
- `autoRefillTick()` / `syncAutoRefill()`: same loop shape as Auto Fisher; sync resets trip flags
  and `refillNextAt = 0` when switched off. Call `syncAutoRefill()` from `syncAllLoops()`.
- Guards: add `if (window.gigaRefillActive) return;` to `performWalk`, `performGather`,
  `performAutoFish`, `performAutoHeal` and `doStartBattle` (near their early returns).

- [ ] **Step 4: Run tests**

Run: `node --test patches/src/test/js/*.test.cjs` — all PASS. `node --check patches/src/main/resources/aethric/giga-quickhacks.js` — PASS.

- [ ] **Step 5: Commit**

```bash
git add patches/src/main/resources/aethric/giga-quickhacks.js patches/src/test/js/aethric-potion-refill.test.cjs
git commit -m "feat(Aethric): Automatically refill potions at the Origin Town Market"
```

---

### Task 3: Game bundle bridges

**Files:**
- Modify: `patches/src/main/resources/aethric/bundles/avalon-C4zSlzPr.js`
- Modify: `patches/src/main/resources/aethric/bundles/common-BNp8PKS7.js`
- Modify: `patches/src/test/js/aethric-potion-refill.test.cjs`

**Interfaces:**
- Produces `window.gigaSceneApi.goToTown(uuid, ok, fail)` (world map scene, existing `gigaSceneApi`
  object in `mounted()`); uses module-scope `T`, `gigaSelf.forceLocation`, `gigaSelf.populate`,
  `gigaSelf.nearestTown`, `gigaSelf.enterTown`.
- Produces `window.gigaTownApi` on the town component (`De` in the extracted build; the object whose
  `mounted()` creates `new cn(...)`): `uuid()`, `loaded()`, `shops()`, `openShop(shop)`, `leave()`;
  cleared in its `unmounted()`.
- Produces `window.gigaMarket` on the Market component (`let F$ = class extends ne` in the
  prettified repo chunk): assigned `this` in `mounted()`, cleared in `unmounted()`; new method
  `gigaBuy(e, t, cb)` posting `K(Ke, {item_id: e.id, action: "buy", quantity: t, uuid: this.shop.uuid})`.

- [ ] **Step 1: Add failing bridge tests**

Add tests in `aethric-potion-refill.test.cjs` asserting:
- `common-BNp8PKS7.js` contains `window.gigaMarket = this`, `window.gigaMarket === this`,
  `gigaBuy(e, t, cb)`; extract the Market class with
  `/let F\$ = class extends ne \{[\s\S]*?\n    \};/`, instantiate with fakes (`K`, `Ke`, `ue`, `Ie`,
  `lt`, `Qe` in the VM context), and verify `gigaBuy` posts `{item_id: item.id, action:"buy",
  quantity, uuid: shop.uuid}` to `Ke`, calls `cb(true)` on `{data:{success:true}}`, and calls
  `cb(false)` when `this.loading` or gold is insufficient.
- `avalon-C4zSlzPr.js` contains `goToTown: (uuid, ok, fail)` and `window.gigaTownApi` and
  `window.gigaTownApi = null` (anchors; the VM harness covers the logic through fake APIs).

Run: expect failures until the bundles are edited.

- [ ] **Step 2: Edit `avalon-C4zSlzPr.js`**

- Inside the world-map `window.gigaSceneApi = { ... }` object (before its closing `};`, after
  `openChest`), add with the `GIGA:` comment:
  ```js
  goToTown: (uuid, ok, fail) => {
      const town = T[uuid];
      if (!town || town.type !== "town" || !town.worldmap_tile) { fail && fail(); return; }
      if (!gigaSelf.nearestTown || gigaSelf.nearestTown.uuid !== uuid) {
          gigaSelf.forceLocation({ x: town.worldmap_tile.x, y: town.worldmap_tile.y });
      }
      gigaSelf.populate(() => {
          if (gigaSelf.nearestTown && gigaSelf.nearestTown.uuid === uuid) {
              gigaSelf.enterTown();
              ok && ok();
          } else { fail && fail(); }
      });
  }
  ```
- In the town component's `mounted()` (the one with `this.isHome && (F.hometown = !0)`), before
  its closing brace, set `window.gigaTownApi` with `const gigaTownSelf = this`:
  - `uuid: () => gigaTownSelf.town ? gigaTownSelf.town.uuid : null`
  - `loaded: () => !!gigaTownSelf.townState`
  - `shops: () =>` list of `{ uuid, name, shop_type, type }` from `townState.buildings` and
    `Object.values(town.shops || {})` (empty until `townState` exists)
  - `openShop: b => b && b.uuid && Kt({ uuid: b.uuid, name: b.name })`
  - `leave: () => gigaTownSelf.leave()`
- In the town component's `unmounted()` add `window.gigaTownApi = null;`.

- [ ] **Step 3: Edit `common-BNp8PKS7.js`**

In `let F$ = class extends ne` (Market):
- `mounted()`: add `window.gigaMarket = this` before `ue.play("shop")`.
- Add `unmounted()` after `mounted()`: `if (window.gigaMarket === this) window.gigaMarket = null`.
- After `buyItem(e, t) { ... }`, add `gigaBuy(e, t, cb)` that checks `this.loading`,
  `e.price * t > this.user.gold`, `!s`, and `e.quantity != null && t > e.quantity`, calls `cb(false)`
  and returns on failure; otherwise sets `this.loading = true`, calls `K(Ke, {...})`, calls
  `cb(true)` and runs the same success actions as `buyItem` (`ue.play("buy")`,
  `this.showMessage(this.$i18n.t("Purchased: ") + e.name)`, `loading=false`, `signals.send(Ie)`,
  `signals.send(lt)`, `Qe()`), calls `cb(false)` on failure, and catches errors to reset loading
  and `cb(false)`.

- [ ] **Step 4: Syntax check and run tests**

Run: `node --input-type=module --check < patches/src/main/resources/aethric/bundles/avalon-C4zSlzPr.js`
and the same for `common-BNp8PKS7.js`; then `node --test patches/src/test/js/*.test.cjs` — PASS.

- [ ] **Step 5: Commit**

```bash
git add patches/src/main/resources/aethric/bundles/avalon-C4zSlzPr.js patches/src/main/resources/aethric/bundles/common-BNp8PKS7.js patches/src/test/js/aethric-potion-refill.test.cjs
git commit -m "feat(Aethric): Add town and Market bridges for Potion Refill"
```

---

### Task 4: Build, validate, verify artifacts

**Files:**
- Build output: `patches/build/distributions/*.mpp` (not committed)

- [ ] **Step 1: Full JS suite and syntax**

Run `node --test patches/src/test/js/*.test.cjs` and the three `node --check`/module checks above —
all PASS.

- [ ] **Step 2: Build under the memory cap**

```bash
cd /home/hermes/projects/wt-potion-refill
source ~/.local/opt/morphe-env.sh
capped -m 2000M ./gradlew :patches:buildAndroid --no-daemon --console=plain -q
```

Confirm a new `.mpp` in `patches/build/distributions/`.

- [ ] **Step 3: Validate the built bundle**

Run the repo's `validate.sh` with the full target list (including aethric and every Pepper site)
under `capped`, and a focused GigaAethric `--validate --exclusive` patch check if needed. Require
applied patches with no failed patches and no SEVERE/ERROR/WARN/WARNING log lines for aethric.

- [ ] **Step 4: Verify packaged resources**

Open the built `.mpp` and patched output APK with Python `zipfile`; confirm
`aethric/giga-quickhacks.js`, the modified `avalon`/`common`/`itemids` bundles and `assets/...`
entries match sources byte-for-byte, and `assets/bundle.idx` loads `giga-globals.js` and
`giga-quickhacks.js`.

- [ ] **Step 5: Commit any test/source adjustments**

If validation required adjustments, re-run the JS suite and build, then commit by path. Do not
commit build outputs. Report validation scope, device checks still needed, and push/open PR per the
repo workflow (`dev` base).
