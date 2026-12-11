# toidicakhia's patches

A collection of patches for Android apps, built for [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## What's new in v1.14.0 — Locket 2.0 big update

> **Upgrading from 1.13.x?** Locket patches now target **Locket Widget 2.2.0** only.
> Update Locket first — the 1.247.3 build is no longer supported.

- **Locket 2.x native port:** support moves from Locket `1.247.3` (React Native /
  Hermes, XAPK) to Locket `2.2.0` (native Kotlin/Compose rewrite, APKM bundle,
  version code 661). APKMirror publishes this build in two Android variants —
  Android 12L+ (API 32, 120–480dpi) and Android 8.1+ (API 27, 480–640dpi) —
  with identical code, so both bundles are supported. The signing certificate is
  unchanged, so existing patched installs can be updated in place.
- **44 Locket patches ported and re-verified** against the 2.2.0 (native) build,
  including Locket Gold unlock, the camera suite (zoom picker and hardware clamp,
  mirror front camera, microphone toggle, 60-second video recording, faster
  shutter), captions, chat ghost/unsend tools, QR scanner, username search
  fallback, and the Locket Extra menu — now a floating **Extra** button over the
  app instead of a Hermes settings row. See the
  [Locket Widget list](PATCHES.md#locket-widget-comlocketlocket) for every patch.
- **Removed patches (3):** *Avoid duplicate camera capture*, *Keep reaction
  animations*, and *Non-blocking camera overrides* were dropped. They patched
  React Native/Hermes behaviour that no longer exists in the native 2.2.0 build,
  so there is no equivalent hook to port them to.
- **Smaller changes:** the camera zoom picker is now limited to the zoom range
  your camera reports, and *Unlimited captions* raises the 2.2.0 baseline
  (200 characters) instead of the old 1.247.3 baseline.
- **Bundle total:** 64 patches across 10 apps. The other nine apps are unchanged
  in this release — only their rows in the table below carry over.

## What's inside

This bundle currently supports the following apps:

| # | App | Patches | Version | Package |
|---:|-----|:------:|---------|---------|
| 1 | [**1.1.1.1**](PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 3 | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | [**EZVIZ**](PATCHES.md#ezviz-comezviz) | 3 | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 3 | [**HTTP Sniffer**](PATCHES.md#http-sniffer-comanetcapturemock) | 1 | `3.0.6-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 4 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 44 | `2.2.0` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | [**NetMonster**](PATCHES.md#netmonster-czmroczisnetmonster) | 1 | `5.4.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 6 | [**Proxyman**](PATCHES.md#proxyman-comproxymanproxymanandroid) | 1 | `1.33.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 7 | [**TeraBox**](PATCHES.md#terabox-comduboxdrive) | 1 | `4.30.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 8 | [**Universal Copy**](PATCHES.md#universal-copy-comcamelcorpuniversalcopy) | 1 | `7.2.3` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 9 | [**VTVGo**](PATCHES.md#vtvgo-vnvtvvtvgo) | 7 | `12.12.01` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 10 | [**WeDJ**](PATCHES.md#wedj-compioneerdjwedj) | 2 | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 11 | [**WiFi Master**](PATCHES.md#wifi-master-comhalowifikeywifilocating) | 5 | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

Only the exact versions listed above are supported. Newer app releases usually need
updated fingerprints before a patch can be applied. Patch descriptions, options, and
supported versions are listed in [PATCHES.md](PATCHES.md). Note that Locket `2.2.0`
is distributed as APKM bundles (not XAPK) in two variants — Android 12L+ (120–480dpi)
and Android 8.1+ (480–640dpi), both version `2.2.0` (661) with identical code;
download the bundle that matches your Android version before patching.

## How to use

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager) or
   [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).
2. Add this source with the link at the top of this page, or add the generated
   `patches-bundle.json` URL manually.
3. Select an app and the patches you want, then apply them.
4. Install the patched APK. Uninstall the original app first if the signatures conflict.

> **Note:** patched APKs are signed with a different key. Back up your app data before
> replacing the original app. Some patches intentionally remove permissions or features,
> such as the Internet permission in Universal Copy.

## Build from source

You need JDK 21, Android SDK 36 (`ANDROID_HOME` or `sdk.dir` in `local.properties`), and
GitHub credentials with `read:packages` for the Morphe GitHub Packages registry.

```bash
export GITHUB_ACTOR=<your GitHub user>
export GITHUB_TOKEN=<token with read:packages>

./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp` and can be applied with
Morphe Desktop or the Morphe CLI. See [CONTRIBUTING.md](CONTRIBUTING.md) for the full
setup, build, and development guide.

## Contributing

Contributions are welcome — new patches, updated fingerprints, bug fixes, and docs.
See [CONTRIBUTING.md](CONTRIBUTING.md) for prerequisites, the development workflow,
and tips for working with patches.

## Credits

- [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) — for some very cool fixes!

## License

toidicakhia's patches are licensed under the [GNU General Public License v3.0](LICENSE).
