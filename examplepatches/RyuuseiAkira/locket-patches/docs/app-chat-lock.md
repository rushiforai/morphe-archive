# App & chat biometric lock

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Manifest (`USE_BIOMETRIC`) + `LocketLifecycle` / `LocketAppLock` / `LocketResultActivity` + Hermes HBC v96 (`HomeTabs`, `focus`, `MainNavigator` `CommandChannel`)

## Mechanism

1. **App Lock & Recents Privacy Shield (`LocketLifecycle` + `LocketAppLock`):**
   - Observes app foreground/background transitions via `Application.ActivityLifecycleCallbacks` (ignoring our own `LocketResultActivity` proxy so SAF file pickers and API 26–28 credential flows never trigger self-relocking).
   - Applies `FLAG_SECURE` and a full-bleed `#171717` lock shield on `MainActivity.onPause()` so Android's Recents app-switcher never leaks photo or chat previews. `LocketPatchesEntry.enforceScreenshotPrivacy` also yields to `LocketAppLock.isLocked()` so `FLAG_SECURE` stays intact while locked.
   - Authenticates via `BiometricPrompt` (`BIOMETRIC_STRONG | BIOMETRIC_WEAK | DEVICE_CREDENTIAL` on API 30+, `setDeviceCredentialAllowed(true)` on API 29, `BiometricPrompt` + device PIN fallback on API 28) and `KeyguardManager.createConfirmDeviceCredentialIntent` via `LocketResultActivity` on API 26–27.
   - Safety invariant: if the device has no lock-screen PIN/pattern/password/biometric enrolled (`!KeyguardManager.isDeviceSecure()`), lock is bypassed cleanly rather than locking you out.
2. **Chat Lock (`HomeTabs` + `focus` + `CommandChannel`):**
   - Hooks `HomeTabs` `focus` (`ConversationStack` / `Home`) and `HomeTabs`'s active route guard (`Conversation`, `ConversationEmptyState`, `DraftConversation`, `GroupConversation`, with incoming short-circuit jumps redirected into the guard) to emit `locket:lock:chat` / `locket:lock:1` on entry and `locket:lock:Home` / `locket:lock:0` on leave so `Chat only` also shields Recents and re-locks after backgrounding.
   - Cancelling a **Chat only** lock prompt emits `{ type: "navigate", key: "Home" }` over the session-wide `LocketJsChannel` / `MainNavigator` `CommandChannel` while holding the `#171717` shield until navigation lands so Chat never flashes.

## Options

- **`defaultScope`** (`both` / `app` / `chat`, default: `both`): Lock app launch/resume, Chat tab & threads, or both (`Live`).
- **`defaultTimeoutSec`** (`0–3600`, default: `60`): Monotonic (`elapsedRealtime`) grace period before re-locking (`0` = lock immediately, `Live`).

## Notes

- Included by default in the patch bundle (`default: true`), but **starts OFF in Akira Patches settings** until you opt in and enable it.
