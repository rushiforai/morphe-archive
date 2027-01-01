# Aethric Auto Quests: walk mode, NPC quests, quest items and shops

## Intent

The user runs Auto Quests in Hero of Aethric and wants it to finish more kinds of quests by
itself, and to be able to play without teleporting.

## Goals

- **Quests tab.** Auto Quests leaves the Automation tab for its own tab with: Auto Quests,
  Teleport (default on: today's behaviour), Accept New Quests, Buy Quest Items (default on),
  Town Tour When Idle (default on). All are saved in the profile.
- **Teleport off = walk.** Every trip of Auto Quests (to a quest region, between patrol points,
  to a town, to an NPC) uses the game's pathfinder. A failed long path is retried with shorter
  hops along the straight line. A walk gives up when the hero stops getting closer (stall
  timer), not after a fixed 30 s.
- **No water landings.** Every teleport and walk destination of the map bridge is moved to the
  nearest tile the game lets the hero stand on (`pt`/`si`, the same test as
  `checkCollisionTile`, without its message). This also covers Potion Refill and the
  Interaction Range hack, which share the bridge.
- **NPC quests.** With Accept New Quests on: NPCs on the world map showing "!"/"?" within
  40 tiles are approached and their quests accepted or completed; town NPCs with "!"/"?"
  (`has_new_quests || has_active_quests`) are handled whenever Auto Quests is in a town.
- **Quest items.** Tracked tasks with key `items` and story hints with `cls_key == "items"`
  become item objectives. Their item name is the task label after the last ": " (story:
  item name fields or hint text; sprite also matched). Order: buy from a known shop if Buy
  Quest Items is on and the hero can afford at least one; else hunt the monsters whose codex
  Drops list contains the item, in their codex "Found in" regions; else rest the objective.
- **Drop index.** Built from codex pages (`category` `monster` then `boss`, paged until
  `has_next` is false, max 60 pages each), stored in localStorage, rebuilt when older than
  12 h or once per run after a miss. Only covers monsters the hero has met (game limit).
- **Shop catalog.** In any town Auto Quests visits, it reads the stock of shops of type 0
  (Shop), 40 (Market), 10 (Bazaar) and 11 (Jeweller) via `/api/shopkeeper/` and remembers
  what each sells (localStorage). Buying re-reads the live stock, buys only the missing
  count, limited by gold and stock. Shop/Market buy `{item_id: id, quantity}`; Bazaar and
  Jeweller buy `{item_id: uuid}` one at a time (as their components do).
- **Town tour when idle.** When no objective is left and Accept or Buy is on, visit the
  nearest unlocked town (tier <= hero tier) not visited in the last 30 minutes: enter, handle
  NPCs and story quest givers, read shops, leave.

## Non-goals

- Potion Refill keeps teleporting to Origin Town (its own feature).
- No crafting (Herbalist) and no buying from Alchemist/Arcanist.
- No guess of drop sources for monsters never met.

## Approaches considered

1. Town tour when idle plus catalog from every visit (picked by the user).
2. Only catalog towns passed through anyway: cheaper but rarely finds shop items.

## Left to the builder

Exact timings (stall 15 s, hop fractions, pacing), storage key names, objective keys.
