# Disable push notification prompts

- **Patch name:** `Disable push notification prompts`
- **Category:** `Privacy`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`disablePushPrompts`, reload required)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`DisablePushPromptsPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/notifications/DisablePushPromptsPatch.kt)

## What It Does

1. Prevents W3Schools' startup `useEffect` from requesting Android push notification permissions (`PushNotifications.requestPermissions()`), creating the `high_priority` FCM channel, calling `PushNotifications.register()`, or uploading a push token to `/core-api/register-device-endpoint`.
2. Short-circuits Capacitor local notification reminder scheduling (`syncReminders`), canceling pending/delivered `ALL_REMINDER_IDS` (streak, energy restored, and Advent nags) and skipping the 3 background API fetches (`fetchStreakSummary`, `getEnergy`, `fetchAdventCompletedDays`) on every foreground/background switch.

**Trade-off:** Remote push notifications and local reminder nags will not be received while this patch is active.

## How It Works

1. `PUSH_PERMISSION_EFFECT_REGEX` guards the push-permission `useEffect` (`879f3ee8fb8fdf88.js` / `276ca83f62896831.js`) with `AkiraRuntime.enabledExpr("disablePushPrompts")`.
2. `LOCAL_REMINDERS_SYNC_REGEX` guards `syncReminders` (`c75a02e5a34c5e9e.js` / `0fcff5840ab5df0b.js`) so when enabled it immediately invokes `cancelAll()` and exits without scheduling local notifications or firing background sync requests.
