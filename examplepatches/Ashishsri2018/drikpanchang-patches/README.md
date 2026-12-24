# Drik Panchang Patches

Patches for [Hindu Calendar - Drik Panchang](https://apkpure.net/hindu-calendar-drik-panchang/com.drikp.core/download) for use with Morphe Manager.

## About

This patch bundle targets Hindu Calendar - Drik Panchang **2.6.7** (`versionCode 1419267`, package `com.drikp.core`):

- **Remove ads** — disables the ads SDK initialization, UMP consent gating and banner, native and interstitial ads; removes ad-related permissions and the ads `APPLICATION_ID` metadata.
- **Remove telemetry** — disables Firebase Crashlytics reporting, Analytics screen reporting and the measurement, sessions and data-transport upload components; removes the install-referrer permission. Firebase initialization is kept so FCM push reminders keep working.
- **Disable PairIP checks** — disables PairIP signature verification, Play license checks and the PairIP startup program. Required for the re-signed patched app to start.

All patches are enabled by default.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/Ashishsri2018/drikpanchang-patches

<a href="https://morphe.software/add-source?github=Ashishsri2018/drikpanchang-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Download the **XAPK** for Hindu Calendar - Drik Panchang 2.6.7 (Android 12+, `arm64-v8a`) from APKPure. Do not use a different version.

## Patches list

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/Ashishsri2018/drikpanchang-patches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Hindu Calendar - Drik Panchang**](PATCHES.md#hindu-calendar---drik-panchang-comdrikpcore) | 3 | `2.6.7` | [`com.drikp.core`](https://play.google.com/store/apps/details?id=com.drikp.core) |
<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`
- The built bundle is found at `patches/build/libs/patches-*.mpp`
- Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager

See `notes.md` for the reverse-engineering and verification notes.

## License

Drik Panchang Patches are licensed under the [GNU General Public License v3.0](LICENSE).
