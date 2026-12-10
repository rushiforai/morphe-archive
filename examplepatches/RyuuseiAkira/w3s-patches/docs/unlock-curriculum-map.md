# Unlock curriculum map

- **Patch name:** `Unlock curriculum map`
- **Category:** `Learning`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`unlockCurriculum`, enabled by default)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`UnlockCurriculumMapPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/curriculum/UnlockCurriculumMapPatch.kt)

## What It Does

Unlocks sequential lessons, chapter exercises, checkpoints, and milestones across the W3Schools curriculum map and removes the `"UNLOCK ALL ACTIVITIES"` upsell button on `/course-overview`.

## How It Works

Registers 2 declarative `ChunkRule`s into `JsChunkWorkspace`, guarded by `AkiraRuntime.enabledExpr("unlockCurriculum")`:

1. **`UnlockCurriculumMap.availability` (`AVAILABILITY_REGEX`):** Targets chunks containing `resolveCurriculumAvailability` and rewrites `if(!<enforceLockParam>)` to `if(<enabledCheck>||!<enforceLockParam>)` so every node resolves with `isLocked: () => false` and `isAccessible: () => true` when enabled (falling back to stock progression when toggled off in **Settings → Akira patches**).
2. **`UnlockCurriculumMap.overviewUpsell` (`OVERVIEW_UPSELL_REGEX`):** Targets the `/course-overview` chunk containing `"UNLOCK ALL ACTIVITIES"` and gates the free-user upsell CTA on `!<enabledCheck>&&<showUpsell>` while leaving course progress intact.

## Error Handling & Version Resilience

- Captures minified identifiers dynamically via `Constants.IDENT`.
- Both rules enforce `minHits = 1` in `JsChunkEngine`, throwing a `PatchException` if either target disappears.

## Scope & Limitations

- Unlocks client-side sequential map progression gating and overview CTA clutter only.
- Any content or certification exam locked behind server-side **Full Access** entitlement checks remains enforced by W3Schools' API.
