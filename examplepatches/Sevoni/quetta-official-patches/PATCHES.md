# Patches

> Generated from `patches-list.json` — **v1.0.1** (`main`) · **8 patches** across **1 app** · back to [README](README.md)

---

## Quetta Browser (net.quetta.browser.official)

**Supported versions:** `2.2.8`

| Patch | Details |
|---|---|
| **Accumulate double-tap seek** | Repeated double-taps on the left/right side of the built-in video players accumulate like YouTube (10 s, 20 s, 30 s... shown in a translucent counter on the tapped side instead of the static '10' icon) and reset to 10 s after a 1 second pause or when the direction changes. |
| **Clone app** | Changes the application ID, custom permission names, provider authorities and task affinities so the patched Quetta can be installed alongside the original app. The clone gets its own fresh profile (bookmarks, logins and settings are not shared with the original installation).<br><sub>Options: Package name</sub> |
| **Disable player brightness/volume swipes** | Vertical swipes on the left/right side of both built-in video players no longer change screen brightness or media volume. Horizontal swipe seeking and double-tap seeking are kept. |
| **Remove debug info** | Disables remote page debugging (DevTools server and DevTools screen), the hidden developer preference screen and removes the 'Debug web pages' permission. |
| **Remove default browser promo from menu** | Removes the default-browser promo from the 3-dot menu: the 'Set Quetta As Default Browser' banner in Quetta's bottom-sheet menu and the 'Make Quetta default' row in the Chromium-style app menu. The 'Set Quetta As Default Browser' item in Settings is kept. |
| **Remove rate us popup** | Disables the automatic 'Enjoy Quetta?' 5-star rating popup that appears on the start page. The manual 'Rate Us' item in settings keeps working. |
| **Remove splash logo** | Replaces the Quetta logo shown by the Android 12+ splash screen on launch with a fully transparent image. |
| **Remove trackers and analytics** | Disables Quetta analytics (Mixpanel / Firebase), crash reporting (Sentry / Crashlytics) and Java-side Chromium metrics, sets the Firebase collection opt-out flags and removes the Firebase Messaging / GMS measurement manifest components. |

---
