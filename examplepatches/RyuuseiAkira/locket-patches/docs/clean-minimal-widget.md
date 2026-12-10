# Minimalist home-screen widget

**Patch name:** `Minimalist home-screen widget` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **WIDGETS & SYSTEM**)

Turns Locket's home-screen widget into a clean minimalist photo frame by selectively hiding caption overlays, sender avatar, unread/streak badges, or decorative frames live.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`AppWidgetManager.updateAppWidget` widget renderer site) -> `LocketCleanWidget.apply(Context, RemoteViews)`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Hide widget captions & overlays** | `hideCaptions` | `true` | Hides text, music, weather, location, and review overlays on the home-screen widget |
| **Hide sender avatar badge** | `hideSenderAvatar` | `false` | Hides the sender's circular profile photo in the bottom-left corner of the widget |
| **Hide unread & streak badges** | `hideBadges` | `true` | Hides the top-right unread count pill and top-left streak flame badge on the widget |
| **Hide decorative widget frame** | `hideFrame` | `false` | Strips decorative seasonal/Gold borders around the home-screen widget photo |
| **Enable Widget Privacy Blur** | `privacyBlur` | `false` | Blurs the live home-screen widget photo and hides captions/avatar (also toggleable via Quick Settings `Locket Blur` tile) |
| **Widget Privacy Blur strength (%)** | `privacyBlurStrength` | `75` | Frost intensity applied to the home-screen widget photo when Privacy Blur is active (`20–100%`) |

All options can be toggled live inside **Akira Patches → WIDGETS & SYSTEM** (or via the **Quick Settings `Locket Blur` tile** for privacy blur), triggering an immediate widget refresh via `LocketWidgetController.rescheduleNow`.

## How it works

1. Dynamically locates Locket's widget update method calling `RemoteViews.setOnClickPendingIntent` and `AppWidgetManager.updateAppWidget(int, RemoteViews)` with zero hardcoded R8 names or resource IDs.
2. Reads the renderer's `Context` field into a verified-dead local register and calls `LocketCleanWidget.apply(Context, RemoteViews)` immediately before `updateAppWidget`.
3. Resolves widget view IDs dynamically by resource name (`Resources.getIdentifier`) and hides only the view groups enabled in Settings (`View.GONE`).
4. Starts **OFF** in Settings until you enable it.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
