# Aethric: XP Region for Auto Battle (design)

## Intent

Level faster: keep Auto Battle farming in a region of the hero's tier (measured on the test
hero: 0 XP/min near Loton vs about 31,000 XP/min in tier-2 Fen Lagoon at tier 2).

## What the player sees

Automation tab, **XP Region** (cycle button): `Off`, `Best for my tier`, then every region the
hero may enter, shown as `<name> (T<tier>)`, highest tier first. Saved with the settings.

While it is set and Auto Battle is on:
- the hero goes to the region if he is outside it (teleport, or walk with the Quests-tab
  Teleport setting off), then patrols it lane by lane, rescanning every few seconds;
- Auto Battle fights only mobs inside the region, with the usual Filters;
- `Best for my tier` picks the nearest region whose tier equals the hero's tier (the highest
  tier below it when none), and picks again when his tier changes;
- a region the hero cannot reach is skipped for 5 minutes with a message.

Target Mobs and Quest Kills Only take priority over XP Region when they are set.

## Also fixed

Auto Battle walking to a mob the game refuses a path to (water, cliffs) waited the full 30 s walk
timeout per mob; it now skips such a mob at once, like Auto Quests.

## Approaches

1. **Leash + patrol in Auto Battle using the existing travel/patrol helpers (picked):**
   `questTravelStep`, `questPatrolPoints`, `api.scan`, plus a region filter on the normal
   right-bar target pick, so every Filters setting keeps working.
2. Run the region through the Auto Quests kill search with "any monster". Rejected: that pick
   ignores the Filters tab (level range, bosses, berserk).

New map bridge function: `gigaSceneApi.regions()` -> `[{uuid, name (localized), tier}]`.
