# Aethric: Tour All Towns and Item Finder (design)

## Intent

One button that visits every town the hero may enter and notes what every item-related
building sells or crafts, so the mod knows where to get an item when it needs one (Buy Quest
Items today) without touring first, and so the player can look an item up.

## What the player sees

- Quests tab, new section **Town Tour**:
  - **Tour All Towns** button (label **Stop Tour** while running). Works with Auto Quests off.
  - A status line: `Not running`, `Tour 3/12: Suddun`, or the last summary.
- Quests tab, new section **Item Finder**: a text box. Typing 2+ letters lists where an item
  comes from, at most 30 rows:
  - sold: `<item> - <price> gold - <shop>, <town> (<n>h ago)`, cheapest first;
  - crafted: `<item> - Herbalist, <town>: needs 2 X, 1 Y`;
  - traveling trader: `<item> - <price> gold - trader near x,y (<n>h ago)`;
  - dropped: `<item> - dropped by <monster> (<found in>)` from the existing Codex drop index.
- Progress and a summary as toasts: `Town tour done: 12 towns, 41 shops, 9 recipes (1 town failed)`.

## Rules

- Towns: every world-map town with tier <= hero tier (`T` towns with a world-map tile),
  visited nearest-first (greedy from the hero's position).
- Travel uses the existing Quests-tab **Teleport** setting: teleport into the town, or walk to
  its gate and enter on foot. Walking re-paths and gives up after the existing stall timeout.
- In each town it reads Shop (0), Bazaar (10), Jeweller (11), Herbalist (17) and Market (40)
  with GET `/api/shopkeeper/ {uuid}`, one request at a time, 700 ms apart, 15 s timeout.
  Every shop is read again (an explicit tour refreshes), and shops the town no longer has are
  dropped from the database.
- Traveling traders (world-map `ephemeral` entities of type `shop`) within 15 tiles of the hero
  while on the world map are read once per tour and stored with their position.
- Never buys anything. Never starts fights.
- While the tour runs, Auto Quests, Auto Battle, Auto Gather, Auto Walk and Auto Fisher wait
  (same as during a potion refill trip): they start nothing new. The tour itself waits during a
  fight (Auto Battle still plays the turns when it is on, otherwise the player does) and during a
  potion refill trip, then continues; if it lost its town meanwhile it travels there again
  (once, then the town counts as failed).
- A town that cannot be entered, does not mount within 10 s, or mounts as another town is
  counted as failed and skipped.

## Database

Same localStorage catalog Auto Quests uses (`gigaQuestShops`, `shops[uuid]`), so Buy Quest
Items uses tour results at once:

- existing fields: `town`, `name`, `type`, `at`, `items[]` (priced entries);
- new: `townName`; Herbalist entries get `recipes[]` = `{makes: {id, name, icon, tier},
  requires: [{uuid, name, icon, amount}]}`; traders get `trader: true`, `x`, `y`, `town: null`.
- Buy Quest Items only buys from town shops: an offer without a town is skipped.

## Approaches considered

1. **Extend the existing catalog and town-visit helpers (picked).** Reuses the travel step,
   Teleport setting, shop reading and storage; Buy Quest Items benefits with no extra wiring.
2. Run the tour as a mode of Auto Quests (force its idle tour over all towns). Rejected: needs
   Auto Quests on and its NPC/quest work would interleave with the tour.
3. A separate database. Rejected: two stores to keep in step, and Auto Quests would not see it.

## Calls made by the builder (not asked)

- Item Finder also lists monster drops from the Codex index already kept by Auto Quests (no new
  requests).
- The tour is not saved across app restarts.
- Buildings other than the five types (Blacksmith, Alchemist, Arcanist...) are not read: they
  have no sale list Auto Quests could use.

## Out of scope

Crafting automation; buying during the tour; towns above the hero's tier; arena/raid shops.
