# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **10 patches** across **3 apps** · back to [README](README.md)

---

## Child Growth Tracker (com.abqappsource.childgrowthtracker)

**Supported versions:** `A.2026.11.12` `A.2026.11.07`

| Patch | Details |
|---|---|
| **MicroG sign-in support** | Routes Google Play services and Credential Manager Google sign-in to MicroG RE (app.revanced.android.gms). Install MicroG RE 7.6.1+ and open it once before signing in. Keep the Clone app patch enabled if you want to keep the original app installed. |
| **True black OLED** | Uses pure black (#000000) for dark-theme backgrounds, surfaces, containers, top and bottom bars, and the dark splash screen instead of dark blue-grey. |
| **Unlock paid features** | Unlocks Ad-Free, Premium, Premium+ and Unlimited (all growth curves, PDF reports, cloud limits and no ads), marks every tier as owned, hides the Play Billing upgrade catalog, and bypasses the app's Play license check. |

---

## TuneIn Radio: Music & Sports (tunein.player)

**Supported versions:** `40.0`

| Patch | Details |
|---|---|
| **Block telemetry &amp; tracking** | Disables TuneIn's event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, attribution, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics, Braze, Branch.io, Lotame, AdSwizz, Amazon APS, AppLovin MAX, Google Mobile Ads, Facebook Ad ID); and strips Advertising ID and ad-targeting parameters while keeping location (latlon) intact for Local Radio. |
| **Skip walls &amp; prompts** | Skips the sign-in registration wall (goes straight to Home), disables TuneIn's in-app update prompts so this older version keeps working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings). |
| **Station home shortcuts** | Adds an "Add to Home screen" entry to the Now Playing overflow menu that pins a home-screen shortcut with the station's artwork icon; tapping it opens TuneIn already tuned to that station. |
| **True black OLED** | Uses pure black (#000000) for TuneIn's dark-theme background, toolbar, bottom navigation bar, surfaces and splash screen instead of dark navy. |
| **Unlock Premium** | Unlocks TuneIn Premium on 40.0 (ad-free listening and premium content/features the app gates with its subscription check) by making the app report an active subscription, hides premium upsell screens, the Home premium banner, the PREMIUM tab and premium-only browse sections, strips TuneIn's server-side pre-roll streams, and avoids broadcaster AdSwizz AIS / SSAI pre-rolls on Leanstream and related relays. Newer TuneIn versions (41+) are not supported: their native PairIP check prevents re-signed builds from starting. Premium streams verified by TuneIn's servers and live on-air commercial breaks remain controlled server-side. |
| **Unlock developer settings** | Unlocks TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics). |

---

## Unolingo (com.equazi.unolingo)

**Supported versions:** `1.9.8`

| Patch | Details |
|---|---|
| **Unlock all puzzles** | Unlocks all 1,472 puzzles in Unolingo 1.9.8 (Series 1-9 and the bonus puzzles). The app already bundles every puzzle in its internal catalog but only copies a pack into the playable puzzle list after it is bought, so this marks every pack as purchased and makes every catalog puzzle playable. Existing puzzle progress is kept. |

---
