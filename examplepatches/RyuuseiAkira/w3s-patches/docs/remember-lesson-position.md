# Remember lesson position

- **Patch name:** `Remember lesson position`
- **Category:** `Learning`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`rememberLessonPosition`, enabled by default)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`RememberLessonPositionPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/curriculum/RememberLessonPositionPatch.kt)

## What It Does

Unlocks W3Schools' built-in last-visited lesson memory (`LAST_VISITED_LESSON_PREFIX`) for free accounts so the Phaser curriculum map saves your position when opening a lesson or chest and snaps Lynx back to that node on relaunch instead of resetting to Lesson 1.

## How It Works

1. **`RememberLessonPosition.saveOnStart`** (`a7ce5bf7446cae27.js` on `1.0.11`, `a0d797de8a47d864.js` on `1.0.8`): Removes the `isFreeUser` guard on both `onLessonStartRequest` and `onDemoChestRequest` when writing `w3s-last-visited-lesson-${userId}-${skillId}`.
2. **`RememberLessonPosition.restoreOnReady`**: Removes the `!isFreeUser` guard inside `onSceneReady` so Lynx snaps to (or walks to) the last visited / next uncompleted lesson when the map loads.
