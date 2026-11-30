# Comunio patches

Target: `de.herrenabend_sport_verein.comuniodroid`, version **1.12.86** (APKPure XAPK, version code **456**).

The fingerprints are specific to Comunio 1.12.86. The default-enabled patches were
tested on Android, including the changes released in v1.3.0, with no issues
observed in the tested flows. This does not verify all screens or network
requests. The optional `Hide Top Announcements` and `Collapse Bottom Ad Slot`
patches have not been separately validated on a device.

| Patch | Default | Behavior |
| --- | --- | --- |
| Hide Banner Ads | Enabled | Stops the observed `i2.k` and `i2.r` banner creation/reload paths. |
| Hide Fullscreen Ads | Enabled | Skips the app's `ComdroidApplication.f(ActivityComunio)` interstitial-show method (Google Ads and Ogury). Does not necessarily prevent ad network preloading. |
| Hide Ad-Free Upsell | Enabled | Omits the native `announcement_adfree` upsell view. |
| Hide Top Announcements | **Disabled** | Omits the generic `announcement` view. **May also hide non-advertising server announcements**, so enable only if desired. |
| Disable Interstitial Prefetch | Enabled | Stops the four interstitial-fetch/auction calls in `ActivityComunio.E(int, boolean)` (AdMob, Prebid, Ad Manager, Ogury) without disabling shared ad/consent SDK initialization. |
| Collapse Bottom Ad Slot | **Disabled** | Hides the ad-only `AppBottomBar` layout container. Try it only if the bottom of the app retains blank space on your device. |

These patches **do not** unlock Plus/Pro features, bypass payments, or change account entitlements. Other advertisement providers or UI paths may remain.

## Regression checklist

- Patch an **unmodified** Comunio 1.12.86 XAPK, not an already patched APK.
- Install the patched app after backing up local app data. Re-signing can require uninstalling the original app.
- Navigate through main screens and menus several times: no fullscreen interruption.
- Verify scrolling, navigation, matchday and transfer screens, and the absence of banner overlays.
- Verify that fullscreen ads are not downloaded in the observed `ActivityComunio.E` code path; other network traffic, including SDK initialization, is unaffected.
- If a blank footer remains, optionally enable *Collapse Bottom Ad Slot* and verify bottom navigation, screen height, orientation and insets.
- Verify the ad-free upsell is absent. Enable *Hide Top Announcements* only if the remaining Plus promotion is shown in the generic announcement strip, accepting that other notices will also be hidden.
- Check that purchasing entitlements remain unchanged. Record crashes or remaining ads with the affected screen and relevant logs.

Do not commit proprietary APK/XAPK input files, decompiled app assets, or private signing keys.

## Further candidate improvements (not implemented)

- Remove other empty ad placeholders **only if** actual device tests confirm remaining whitespace; the bottom footer patch is optional pending testing.
- Investigate any ad-network requests outside `ActivityComunio.E`; do not patch SDK initialization indiscriminately.
- Hide additional Plus purchase **promotions** only after identifying the exact view; do not alter Plus feature access.
- Preserve generic server announcements; `Hide Top Announcements` remains opt-in.

Future changes require target-version analysis and regression testing before release.
