# Skip completion screens

- **Patch name:** `Skip completion screens`
- **Category:** `Learning`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`skipCompletionScreens`, enabled by default when built into the APK)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`SkipCompletionScreensPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/learning/SkipCompletionScreensPatch.kt)

## What It Does

Automatically triggers **Collect XP** as soon as the lesson completion screen finishes loading its completion context, returning straight to the curriculum map (or `/advent` via `returnTo`) without waiting on the celebration screen or haptic count-up loops.

## How It Works

Targets `/curriculum/completed` (`83db99b5758367e2.js` on `1.0.11`, `2339522c3cf4a88a.js` on `1.0.8`):

1. Injects a `useRef`-guarded React `useEffect` that invokes the native **Collect XP** handler once `lessonId !== null && !isLoading && !busy`, preserving `forceRefreshXp`, `clearCompletionContext`, `clearEnergySpent`, `checkAssetUnlocks("xp")`, `unlockedLessons`, `returningFromCurriculum`, and `returningFromCurriculumAutoWalk`.
2. Short-circuits both 800ms haptic-buzzing `requestAnimationFrame` loops (the progress bar and XP count-up) so auto-advancing does not vibrate repeatedly.
3. If completion context is stale (`lessonId === null`), auto-collect does not fire and the standard **Collect XP** button remains usable.
