# Unlock Catch Up deck

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`classes2.dex`) + Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `LocketPatchesSettings.isActive("unlock_catch_up")` (native) and `RNFBConfigModule["android_catch_up_enabled"]` (JS):

1. **Native Widget Catch Up Gate (`android_catch_up_enabled`):** Hooks Locket's native `FirebaseRemoteConfig` helper (`G.b()Z`) so the home-screen widget attaches `locket://widget?type=catchup&moment_date_ms=...&missed_moments_count=...` when building its tap `PendingIntent`.
2. **Swipeable Missed-Moments Deck (`androidCatchUpEnabled`):** Enables Locket's swipeable `CatchUpMomentCard` stack when opening the app from a home-screen widget tap with unseen friend moments.
3. **Skeleton Dismiss (`androidCatchUpSkeletonDismissEnabled`):** Allows dismissing the Catch Up loading skeleton card immediately instead of waiting on slow network loads.
4. **Settings `Catch-Up Preview` Row (`AccountManagementSheet` + `requestCatchUpDebugPreview`):** Renders the **Catch-Up Preview** row under a `Debug` section in Settings on release builds (without exposing the rest of Locket's debug menu) and bypasses the `expoConfig?.extra?.isBeta === true` early return inside `requestCatchUpDebugPreview` so tapping it opens the Catch Up deck immediately with recent friend moments.

## Options

- **`alwaysOpenFromWidget`** (`Boolean`, default: `false`): When enabled, guards `isCatchUpAlwaysOpenDebugActive` to return `true` so tapping the home-screen widget always opens Catch Up even when there are no new unread friend moments.

## Notes

- Enabled by default in Morphe (`default: true`); **defaults OFF in Akira Patches Settings** (`Restart` required to apply).
- After enabling or patching, re-adding or waiting for the home-screen widget to refresh updates its tap `PendingIntent` with the `locket://widget?type=catchup` URI.
