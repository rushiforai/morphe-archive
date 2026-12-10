# Bypass forced updates

- **Patch name:** `Bypass forced updates`
- **Category:** `System`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`bypassForcedUpdates`, reload required)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`BypassForcedUpdatesPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/update/BypassForcedUpdatesPatch.kt)

## What It Does

Prevents the client from locking out older APK builds via `versionConfig.minimumClientBuild`, and disables Google Play in-app review prompts (`[in-app-review]`) on sideloaded installs.

## How It Works

Registers 2 declarative `ChunkRule`s into `JsChunkWorkspace`, guarded by `AkiraRuntime.enabledExpr("bypassForcedUpdates")`:

1. **`BypassForcedUpdates.minClientBuildGate` (`MIN_CLIENT_BUILD_GATE_REGEX`):** Matches `!e.bypass&&Capacitor.isNativePlatform()&&r?.currentBuild&&t.versionConfig?.minimumClientBuild` in the `W3SAppUpdateProvider` definition chunk (skipping caller-only import chunks) and prepends `!<enabledCheck>&&`, bypassing the `"Please update to the latest version to continue."` blocking screen when enabled.
2. **`BypassForcedUpdates.inAppReviewPrepare` (`IN_APP_REVIEW_PREPARE_REGEX`):** Matches `prepareChapterReview` (`if(a()&&!h)` or `if((0,t.isNativeReviewAvailable)()&&!d)`) and prepends `!<enabledCheck>&&` so chapter completion never triggers Google Play's in-app review flow while enabled.

## Error Handling

Safely skips caller chunks that merely import `W3SAppUpdateProvider`; both rules enforce `minHits = 1` in `JsChunkEngine`, throwing a `PatchException` if either anchor is missing.
