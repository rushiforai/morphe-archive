# Unlock Lynx Advent calendar

- **Patch name:** `Unlock Lynx Advent calendar`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`unlockAdventCalendar`, reload required)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Target version:** W3Schools `1.0.11+` *(Advent was introduced in `1.0.11`)*
- **Source:** [`UnlockAdventCalendarPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/seasonal/UnlockAdventCalendarPatch.kt)

## What It Does

- Unlocks the 24-door **Lynx Advent Calendar** (`/advent` tab in bottom/side navigation) outside December 2026 by returning `Math.min(24, date.getDate())` instead of `null` in `getAdventDecemberDay`.
- **Unfreezes missed past doors and unlocks future doors** (`ADVENT_DOOR_STATE_REGEX` in `4e7c7021f6a4f5aa.js`) by mapping all uncompleted doors to `"today"` instead of `"frozen"` or `"locked"`, so every door 1–24 opens its activity card with an active **START ACTIVITY** button (while completed doors stay `"open"` with the Lynx cosmetic & Equip button).
- Enables W3Schools' built-in `localStorage["w3s-advent-dev-date"]` (`YYYY-MM-DD`, e.g. `"2026-12-24"`) date preview override on production builds (normally restricted to `"dev" === getEnv()`).

> [!NOTE]
> Unlocks client-side calendar browsing, unfreezes missed doors, and unlocks future doors so any activity returned by `/calendars/advent-2026/skills/<skillId>` can be started immediately. Whether an activity is populated for a given topic/day and whether `claimAsset` succeeds still depends on W3Schools' backend.
