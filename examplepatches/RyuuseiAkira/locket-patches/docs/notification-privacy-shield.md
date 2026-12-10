# Notification privacy shield

**Patch name:** `Notification privacy shield` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (in either Lockscreen-only or Always Stealth mode) while keeping notification taps, grouping, and channels working normally.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`NotificationWorker`, `NotificationHandler`, and Firebase Cloud Messaging's background display helper) -> `LocketNotificationPrivacy`

## Options

| Option | Key | Default | Values |
|---|---|---|---|
| **Default privacy masking mode** | `privacyMode` | `lockscreen` | `lockscreen` (Lockscreen only), `always` (Always Stealth) |
| **Default masked text** | `placeholderText` | `generic` | `generic` (`New Locket activity`), `minimal` (`New notification`), `dots` (`• • •`) |

Both options can be changed live inside **Akira Patches → FEED & PRIVACY**.

## How it works

1. Hooks three outgoing notification delivery paths dynamically without relying on hardcoded R8 method names:
   - `NotificationWorker` instance notify helper `(Context, Map, Notification) -> String` -> `LocketNotificationPrivacy.sanitizeWorkerNotification`
   - `NotificationHandler` fallback `NotificationManager.notify` sites -> `LocketNotificationPrivacy.sanitizeSimpleNotification`
   - Firebase Cloud Messaging background/killed display helper (matched via `"Showing notification"` + `NotificationManager.notify`) -> `LocketNotificationPrivacy.sanitizeNotificationWithAppContext`
2. In **Lockscreen only** (`lockscreen`) mode, attaches a neutral `Notification.publicVersion` and sets `VISIBILITY_PRIVATE` so sensitive content is hidden on the lock screen while remaining visible once unlocked.
3. In **Always Stealth** (`always`) mode, replaces title, body, ticker, and large preview icon directly with the chosen neutral placeholder text while preserving `contentIntent`, notification channel, and grouping.
4. Starts **OFF** in Settings until you explicitly enable it.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
