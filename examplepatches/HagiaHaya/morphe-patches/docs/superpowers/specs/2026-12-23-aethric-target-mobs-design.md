# Aethric: Target Mobs filter and region hunts for Auto Battle (design)

## Intent

Let Auto Battle fight only chosen monsters (farming a drop, a quest or XP) until the filter is
cleared, and make both this filter and **Quest Kills Only** go looking for their monsters in the
regions the Codex says they live in, instead of waiting when none are near.

## What the player sees

- Filters tab, new section **Target Mobs**:
  - one row per monster type currently on the map (name, level range seen), tap to add/remove;
  - the selected list ("Targeting: Rat, Wolf") with a **Clear** button;
  - the selection is saved with the other settings and survives restarts.
- With a selection, Auto Battle fights only those monster types, nearest first.
- With a selection or Quest Kills Only, when none of the wanted monsters is near, Auto Battle
  goes to the regions where they spawn (Codex "Found in", via the map's region names) and walks
  them (same search as Auto Quests: teleport or walk per the Quests-tab Teleport setting,
  serpentine patrol over the region, rescans on the way), fighting any wanted monster it meets.
- When every region was searched without a find, it says so once ("No Rat found in its regions;
  searching again in 2 min") and starts over after the pause. Quest Kills Only with no quest
  kills left says "No quest kills left" and waits.

## Rules

- A non-empty Target Mobs list wins over Quest Kills Only (only the targets are fought);
  Quest Kills Only applies when the list is empty.
- Matching is by monster `type_id` (codex entry id), never by localized name.
- Quest Kills Only's wanted types come from the same quest data Auto Quests reads (story hints
  and tracked quest tasks), refreshed every 10 s while hunting; Auto Quests stays off.
- Nearby targets are found from the live map mobs (not the hidden right bar), so the level and
  boss filters do not hide a target the player picked; skipped/refused mobs stay skipped.
- Minimum HP/Mana, potion refill trips, the town tour, Auto Gather and Auto Fisher keep their
  current priority over Auto Battle; a hunt pauses with them and resumes afterwards.
- Turning Auto Battle off, clearing the list, or turning Quest Kills Only off ends the hunt.

## Approaches considered

1. **Reuse Auto Quests' kill search (performQuestKill) with a hunt objective (picked).** It
   already teleports/walks to codex regions, patrols, rescans and engages; Auto Battle only feeds
   it `{typeIds, codexLocations}`. Auto Quests and Auto Battle never run together (Auto Battle
   yields to Auto Quests), so the shared search state is not contended.
2. A second search loop inside Auto Battle. Rejected: duplicates the travel/patrol/stall logic
   that took several review rounds to get right.
3. Turn Auto Quests on with a "kill only" mode. Rejected: Auto Quests also talks, buys and tours.

## Out of scope

Choosing targets from the Codex list (only mobs seen on the map); per-target kill counts.
