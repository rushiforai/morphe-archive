# Slyakot Patches

A personal [Morphe](https://morphe.software/) patch bundle covering several Android apps. Add this repository as a patch source in Morphe and the patches for every supported app appear together.

<a href="https://morphe.software/add-source?gitlab=slyakot/slyakot-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> This is an unofficial community project. It is not affiliated with or endorsed by Morphe, or by any of the app developers below, or by Google.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.5.0](https://gitlab.com/slyakot/slyakot-patches/-/releases/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**10 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Child Growth Tracker**](PATCHES.md#child-growth-tracker-comabqappsourcechildgrowthtracker) | 3 | `A.2026.11.12`, `A.2026.11.07` | [`com.abqappsource.childgrowthtracker`](https://play.google.com/store/apps/details?id=com.abqappsource.childgrowthtracker) |
| 2 | [**TuneIn Radio: Music &amp; Sports**](PATCHES.md#tunein-radio-music--sports-tuneinplayer) | 6 | `40.0` | [`tunein.player`](https://play.google.com/store/apps/details?id=tunein.player) |
| 3 | [**Unolingo**](PATCHES.md#unolingo-comequaziunolingo) | 1 | `1.9.8` | [`com.equazi.unolingo`](https://play.google.com/store/apps/details?id=com.equazi.unolingo) |
<!-- PATCHES_END -->

## 🚀 Getting started

You need [Morphe Manager](https://morphe.software/) (on your phone) or Morphe Desktop (on your computer), plus the original APK of the app you want to patch (a supported version — see the table below).

1. **Add this patch source** using the button above, or in Morphe Manager add `https://gitlab.com/slyakot/slyakot-patches` as a patch source. You can also download the `.mpp` bundle from the [latest release](https://gitlab.com/slyakot/slyakot-patches/-/releases) and import it manually.
2. **Select your app's APK** in Morphe and enable the patches listed for that app below. The official **Clone app** patch is optional — enable it if you want the patched build installed alongside the original app instead of replacing it.
3. **Apply the patches and install** the APK Morphe produces.

Notes that apply to every app:

- Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm` files as input. A `.apk+` bundle is not recognised directly; repack its `base.apk` and splits into an `.xapk` first.
- A patched APK is signed with a different key than the Play Store build, so it will not install over the original app. Uninstall the original first — or use **Clone app** to keep both. To update a patched install later, patch with the same signing key (Morphe Manager reuses its key automatically).
- Only use supported app versions (table below). A newer app version may not be patchable yet until the patches are updated.

With Morphe Desktop, the same applies from the command line, for example:

```bash
java -jar morphe-desktop.jar patch \
  -p patches-<version>.mpp -e "Unlock all puzzles" \
  -o=Unolingo_1.9.8_patched.apk \
  Unolingo_1.9.8.apk
```

## 📱 Supported patches

### Child Growth Tracker (`com.abqappsource.childgrowthtracker`)

Supported versions: `A.2026.11.12`, `A.2026.11.07`

- **`Unlock paid features`** — unlocks Ad-Free, Premium, Premium+ and Unlimited: unlimited plan limits, all growth curves, PDF reports and no ads. Every tier shows as owned, and the in-app upgrade store section is hidden (Play Billing cannot complete purchases in a re-signed build, so it would otherwise spin forever).
- **`True black OLED`** — pure black (`#000000`) backgrounds in the dark theme, for OLED screens.
- **`MicroG sign-in support`** (optional) — only needed if you sign in with Google through [MicroG RE](https://github.com/MorpheApp/MicroG-RE) instead of Google Play services. The patched sign-in flow goes through MicroG, because a re-signed or cloned build fails Google's own sign-in with `[16] Account reauth failed`. To use it:
  1. Install MicroG RE 7.6.1 or newer (use the `arm64-v8a` APK on ARM64 phones) and open it once.
  2. Patch the app with **Clone app** (optional, from the official Morphe patches) + **Unlock paid features** + **MicroG sign-in support**.
  3. In the app, use **Account → Sign in with Google**; MicroG provides the account picker.
  4. If MicroG is not offered, enable its Google ID provider under Android Settings → Passwords & accounts → Preferred services, then reopen the app.
  5. Fallback: **Sign in with Email** (with “Forgot password” if your account was created with Google) works without MicroG.

### TuneIn Radio: Music & Sports (`tunein.player`)

Supported versions: `40.0`

- **`Unlock Premium`** — makes the app report an active Premium subscription: premium UI, no upsells, and ad gating based on the subscribed state, strips TuneIn's server-side `is_preroll` audio ad streams from tune and preload responses, and avoids broadcaster AdSwizz AIS / SSAI pre-roll stitching on `*.leanstream.co` and related relays. Device-tested on 40.0: no preroll or banner ads on free stations, premium upsell screens (first-play splash, pay pages) are suppressed, the Home premium banner (a server-driven compact prompt cell) and the PREMIUM bottom-navigation tab are hidden, and premium-only browse sections (whose items all require a subscription) are removed. Premium streams (and live on-air radio commercial breaks) are controlled server-side regardless of the client-side unlock.
- **`True black OLED`** — pure-black (`#000000`) dark-theme background, toolbar, bottom navigation, surfaces and splash screen instead of TuneIn's dark navy.
- **`Station home shortcuts`** — adds "Add to Home screen" to the Now Playing overflow menu; it pins a home-screen shortcut (Android 8+) with the station's artwork icon that opens TuneIn already tuned to the playing station.
- **`Skip walls & prompts`** — skips the sign-in registration wall (straight to Home), disables TuneIn's in-app update prompts so this older version keeps working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings).
- **`Block telemetry & tracking`** — disables TuneIn's own event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, attribution, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics, Braze, Branch.io, Lotame, AdSwizz, Amazon APS, AppLovin MAX, Google Mobile Ads, Facebook Ad ID); disables ad/crash auto-init providers in the manifest; and strips Advertising ID and ad-targeting parameters (`gaid`, `is_lat=1`, `paln`, `ppid`, `ads.targeting.idl`) while keeping location (`latlon`) intact for Local Radio.
- **`Unlock developer settings`** (optional, off by default) — exposes TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics) without changing production endpoints or debug crash behaviour.

> ⚠️ **Newer TuneIn versions (41+) are not supported.** From 41.0 on, TuneIn's native PairIP component (`libpairipcore.so`) prevents re-signed builds from starting at all, so patching them does not produce a working app — we don't offer a patch for them. Only 40.0 (the last pre-PairIP release) is supported; note TuneIn's servers may still refuse the older client, and premium streams that the servers verify (e.g. some commercial-free sports/audiobook streams) may be refused regardless.

### Unolingo (`com.equazi.unolingo`)

Supported versions: `1.9.8`

- **`Unlock all puzzles`** — every puzzle pack (Series 1–9 and the bonus puzzles, 1,472 puzzles in total) is immediately available to play, with no purchases needed. Existing puzzle progress is kept. Confirmed working on-device.

## 📋 Supported versions

Patches are matched to specific app versions (an app update can rename the code a patch relies on), so each app lists every version that has been tested:

| App | Supported versions (version code) | Input |
| --- | --- | --- |
| Child Growth Tracker | `A.2026.11.12` (463), `A.2026.11.07` (462) | APK/XAPK/APKM — arm64-v8a bundle recommended for `A.2026.11.12` (APKPure XAPK is x86-only); `A.2026.11.07` XAPK is armeabi-v7a |
| TuneIn Radio | `40.0` (285026) | APKMirror `.apkm` (arm64) — newer versions are not supported, see above |
| Unolingo | `1.9.8` (85) | Plain APK |

All Child Growth Tracker bundles sampled carry the developer signature `6052F40276DBF50187AA2413E01BDABC5CAD43A4` (`CN=Tyler Voskuilen, O=ABQ App Source`).

## ⚠️ Notes and limitations

- These patches change the app's local behaviour only. Features that a developer's server verifies (for example cloud-sync entitlements, some premium streams, or Play Integrity / Firebase App Check) may still be limited or fail on a re-signed or cloned build.
- Google Play Billing purchases cannot complete in patched builds; the patches do not need them.
- Please don't redistribute patched APKs — share this patch bundle/source instead.
- Only use this where it is legal for you and consistent with each app's terms.

## 🧑‍💻 Maintainers

Building new patches, updating them for new app releases, and the daily update-checker setup are documented in [UPDATE.md](UPDATE.md).

## 📜 License

Slyakot Patches are licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
