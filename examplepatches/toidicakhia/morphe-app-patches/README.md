# toidicakhia's patches

[English](README.md) · [Tiếng Việt](README.vi.md)

A collection of patches for Android apps, built for [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!NOTE]
> **Locket Widget:** the patches currently support Locket `2.4.1`.

> [!TIP]
> Want a new feature, or found a bug? [Open an issue](https://github.com/toidicakhia/morphe-app-patches/issues).
> Use the *Feature request* template for new features and *Bug report* for bugs.

## What's inside

This bundle currently contains **155 patches** across **13 apps**:

| # | App | Patches | Version | Package |
|---:|-----|:------:|---------|---------|
| 1 | [**1.1.1.1**](PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 3 | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | [**EZVIZ**](PATCHES.md#ezviz-comezviz) | 3 | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 3 | [**HTTP Sniffer**](PATCHES.md#http-sniffer-comanetcapturemock) | 2 | `3.1.1-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 4 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 85 | `2.4.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | [**NetMonster**](PATCHES.md#netmonster-czmroczisnetmonster) | 3 | `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 6 | [**Proxyman**](PATCHES.md#proxyman-comproxymanproxymanandroid) | 1 | `1.33.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 7 | [**Scientific Calculator 991+**](PATCHES.md#scientific-calculator-991-advancedscientificcalculatorcalc991plus) | 3 | `7.7.8.345` | [`advanced.scientific.calculator.calc991.plus`](https://play.google.com/store/apps/details?id=advanced.scientific.calculator.calc991.plus) |
| 8 | [**TeraBox**](PATCHES.md#terabox-comduboxdrive) | 1 | `4.30.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 9 | [**Universal Copy**](PATCHES.md#universal-copy-comcamelcorpuniversalcopy) | 3 | `7.2.3` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 10 | [**VTVGo**](PATCHES.md#vtvgo-vnvtvvtvgo) | 13 | `12.12.10` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 11 | [**W3Schools**](PATCHES.md#w3schools-comw3schoolsappprod) | 31 | `1.0.11` | [`com.w3schools.app.prod`](https://play.google.com/store/apps/details?id=com.w3schools.app.prod) |
| 12 | [**WeDJ**](PATCHES.md#wedj-compioneerdjwedj) | 2 | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 13 | [**WiFi Master**](PATCHES.md#wifi-master-comhalowifikeywifilocating) | 5 | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

Only the exact versions listed above are supported. Newer app releases usually need
updated fingerprints before a patch can be applied. Patch descriptions, options, and
supported versions are listed in [PATCHES.md](PATCHES.md); release history is kept in
[CHANGELOG.md](CHANGELOG.md).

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
Feature requests and bug reports go through [Issues](https://github.com/toidicakhia/morphe-app-patches/issues);
for code changes, see [CONTRIBUTING.md](CONTRIBUTING.md) for prerequisites, the
development workflow, and tips for working with patches.

## Credits

- [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) — for some very cool fixes!
- [RyuuseiAkira/w3s-patches](https://github.com/RyuuseiAkira/w3s-patches) — W3Schools patches.

## License

toidicakhia's patches are licensed under the [GNU General Public License v3.0](LICENSE).
