# Hero of Aethric Potion Refill — Design

## Intent

Add an automatic potion refill option to the GigaAethric patch (Hero of Aethric 4.0.11). When a
chosen Health or Mana potion falls below its low-water mark, the mod travels to the player's
Origin Town, enters the town, opens the town Market, buys the chosen potions up to their target
stocks with gold, and leaves the town again so existing automation can resume.

## Why

The Market's Curatives tab sells potions for gold, but only inside a town and with a limited
per-town stock that restocks over time. Players who run Auto Battle / In-Battle Potions / Auto
Heal have to interrupt automation to restock by hand.

## Game facts used

- The world map scene exposes `T[uuid].worldmap_tile` for every town. `scene.forceLocation(tile)`
  moves the hero and calls `findPlace()`, which sets `nearestTown`; `scene.enterTown()` then
  switches to the town scene when `nearestTown` is a town.
- The town scene (`avalon` bundle) loads the town state and renders POIs. Tapping a POI calls the
  game's shop opener `Kt(building)` (imported from `itemids` as `window`-accessible via bundle).
  The opener GETs `/api/shopkeeper/?uuid=<building uuid>` and sets the shop store's `shop`.
- The Market component (`type == 40`, building `shop_type == 40`) groups `type == "useable"` items
  under its default Curatives tab. Its `buyItem(item, quantity)` posts
  `{item_id: item.id, action: "buy", quantity, uuid: shop.uuid}` to `/api/shopkeeper/`, checks gold
  (`item.price * quantity <= user.gold`) and stock (`item.quantity`), then refreshes the player,
  inventory and shop.
- Potion identity is localized, so potions are matched by icon filename:
  `img/useables/<tier>_<health|mana>_potion.png` for `tier` in `small, large, greater, super, x`.
  Inventory counts come from `window.gigaPlayer.inventory`.

## Scope

### In scope

- New **Refill** tab in the Quick Hacks menu with an `Auto Potion Refill` toggle and two potion
  target groups (Health and Mana):
  - tier picker: `Off`, `Small`, `Large`, `Greater`, `Super`, `X`
  - `Refill Below` stepper (low-water mark)
  - `Keep At` stepper (target stock)
- Settings persisted through the existing `gigaConfig` profile schema in `GigaAethricPatch.kt`.
- Automatic refill loop in `giga-quickhacks.js`:
  - triggers when a configured potion's inventory count is below `Refill Below`;
  - buys that potion up to `Keep At - held`, clamped by the Market's stock and available gold;
  - also tops up any other configured potion that is below `Keep At` during the same trip;
  - pauses map automation while travelling and resumes afterwards;
  - backs off for 5 minutes when the Market/gold could not reach the targets, and reports it;
  - waits while in battle or in the fishing scene.
- Small GIGA bridge hooks:
  - `avalon` world map scene: `window.gigaSceneApi.goToTown(uuid, ok, fail)` teleports to the
    town's world-map tile when needed, sends the position with `populate`, and enters the town.
  - `avalon` town scene: `window.gigaTownApi` with town uuid, loaded flag, shop list (town shops
    and town-state buildings), `openShop(shop)`, and `leave()`.
  - `common` Market component: expose the mounted Market instance as `window.gigaMarket` and add
    `gigaBuy(item, qty, cb)` returning success through a callback while keeping the game's own
    purchase request and refresh behaviour.

### Out of scope

- Herbalist crafting (`craft-potion`) and event crafting.
- Potions other than Health and Mana tiers (energy, exp, bestial, eye, sacrificial).
- Buying more than one tier per family in a single setup.
- Restocking the Market manually (`shop restock` action) or spending non-gold currencies.
- Server-side behaviour changes.

## User-facing behaviour

- Defaults: `Auto Potion Refill` off, both tier pickers `Off`, `Refill Below` 10, `Keep At` 20.
- `Auto Potion Refill` off does no work (no loop, no travel).
- If `Keep At` is below `Refill Below`, the effective target is `Refill Below`.
- Starting state:
  - already in Origin Town: open the Market, buy, close the Market, stay in the town;
  - in another town: leave to the world map, go to Origin Town, then as below;
  - on the world map: teleport to Origin Town's tile if not already there, enter the town, open
    the Market, buy, close, leave to the world map.
- While a refill trip is active, Auto Battle, Auto Gather, Auto Fisher, Auto Walk and Auto Heal
  do not steer or consume potions; the player's manual control is not blocked.
- If the Market has no matching stock, or gold runs out, the bought amount is the largest
  affordable/available quantity. The mod shows a single toast with the result or what was short,
  and waits 5 minutes before trying again while still short.
- If entering the town, opening the shop, or a phase times out (20 s per phase), the trip aborts
  safely, clears the active flag and tries to return to the world map if it had entered a town.

## Technical design

### Settings (Globals + profile)

In `GIGA_GLOBALS_JS` (GigaAethricPatch.kt) and `ensureGlobal` in `giga-quickhacks.js`:
`autoPotionRefill` (false), `potionRefillHealth` (`"off"`), `potionRefillHealthLow` (10),
`potionRefillHealthKeep` (20), `potionRefillMana` (`"off"`), `potionRefillManaLow` (10),
`potionRefillManaKeep` (20). `saveProfile`/`loadProfile` persist all seven.

### Quick Hacks logic

Pure helpers (frames the state machine, unit-tested in Node):

- `potions.potionKey(icon)`: extracts `<tier>_<health|mana>` from a potion icon path, or `null`.
- `potions.heldCount(inventory, key)`: sums `count` of inventory items matching `key`.
- `potions.goals()`: active goals from settings as
  `[{ key, name, low, keep }]` (`keep = max(low, keep)`).
- `potions.purchaseQty(need, item, gold)`: returns `min(need, stock, floor(gold / price))`, or 0
  when the item is absent, out of stock, or unaffordable. `item.price <= 0` yields 0 (the game
  rejects zero-total purchases).

Refill trip state machine (`autoRefillTick` every 1000 ms, `performPotionRefill`):

1. `start`: decide whether we are in a town, on the world map, or need to leave a non-home town;
   call `gigaTownApi.leave()` or `gigaSceneApi.goToTown("home", ...)`.
2. `wait-town`: wait for `gigaTownApi.loaded()`; abort on timeout.
3. `find-market`: find a shop with `shop_type == 40 || type == "market"`; call
   `gigaTownApi.openShop(shop)`.
4. `wait-shop`: wait for `gigaMarket.shop` to match the opened shop; read inventory and gold.
5. `buy`: for each active goal whose held count is below `keep`, in order, re-read inventory/stock/
   gold, compute the purchase quantity, and call `gigaMarket.gigaBuy(item, qty, cb)`. Each goal is
   attempted at most once per trip; success and shortfall are recorded.
6. `close`: close the shop; if the trip entered the town, leave it and wait for the world map;
   otherwise finish in place.
7. `finish`: clear `window.gigaRefillActive`, reset the trip object, show one toast (purchases,
   or shortfall), set a 5-minute retry cooldown if any goal is still below `keep`, else 0.

Guards in `performWalk`, `performGather`, `performAutoFish`, `performAutoHeal` and `doStartBattle`
return early while `window.gigaRefillActive` is true.

### Bundle bridges

- `avalon` world map `gigaSceneApi.goToTown(uuid, ok, fail)`:
  resolve `T[uuid]`; if `nearestTown` is not `uuid`, call `forceLocation(worldmap_tile)`; call
  `populate(cb)`; when `nearestTown.uuid == uuid`, call `enterTown()` and `ok()`, else `fail()`.
- `avalon` town component: set `window.gigaTownApi` in `mounted()` and clear it in `unmounted()`;
  expose the town uuid, `loaded`, `shops` (town-state buildings plus `town.shops`, plain
  `{uuid, name, shop_type, type}` objects), `openShop({uuid})` using the component's existing
  `Kt`, and `leave()`.
- `common` Market component (`F$` in the minified build): in `mounted()` assign
  `window.gigaMarket = this`; clear it in `unmounted()`; add `gigaBuy(item, qty, cb)` mirroring
  `buyItem` but invoking `cb(ok)` and catching errors. It does not change `buyItem`.

## Testing and verification

- New Node suite `patches/src/test/js/aethric-potion-refill.test.cjs` covering:
  - potion icon parsing and held-count summing;
  - goal construction (off tiers, low/keep clamping);
  - purchase quantity clamping by need, stock and gold;
  - settings round-trip through `saveProfile`/`loadProfile`;
  - full trip from the world map (teleport, enter, open, buy, leave) and from Origin Town;
  - non-home town exit before travel;
  - shortfall backoff and no duplicate loop;
  - no-op when off, in battle, in fishing scene, or while a phase is waiting;
  - pausing Auto Battle / Auto Gather / Auto Fisher / Auto Walk / Auto Heal during a trip.
- Existing JS suites keep passing: `node --test patches/src/test/js/*.test.cjs`.
- Syntax check modified chunks with `node --input-type=module --check` (bundles) and
  `node --check` (quickhacks).
- Capped Android build: `:patches:buildAndroid --no-daemon` under `capped -m 2000M`.
- Validate the built `.mpp` with Morphe CLI (`--validate`, GigaAethric exclusive check plus the
  full patch validation scope) and verify the output APK's `giga-quickhacks.js`, modified bundles
  and `bundle.idx` injection byte-for-byte.
- Device checks (not automated): confirm the Refill tab renders, a manual low-stock trigger
  completes a purchase in a real Origin Town Market, and automation resumes afterwards.

## Limits / open points

- Origin Town must contain a Market building; otherwise the mod notifies and backs off.
- Market stock and restock timing are server-side; a trip may buy less than `Keep At` and will
  report it.
- Only gold-priced Market stock is considered; currency-priced entries are ignored.
- The bridge assumes the 4.0.11 bundle layout already pinned by this patch.
