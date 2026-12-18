# toidicakhia's patches

[English](README.md) · [Tiếng Việt](docs/README.vi.md)

A collection of patches for Android apps, built for [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" width="180" height="48">
</a>

> [!NOTE]
> **Locket Widget:** the patches currently support Locket `2.5.2`.

> [!TIP]
> Want a new feature, found a bug, or want a new or newer app version supported?
> [Open an issue](https://github.com/toidicakhia/morphe-app-patches/issues) and pick a template:
> *Bug report* for bugs on supported versions, *Feature request* for new features,
> *Suggest new app* for apps not supported yet, and *Suggest app update* for newer
> versions of supported apps.

## What's inside

This bundle currently contains **206 patches** across **15 apps**:

| # | App | Patches | Version | Package |
|---:|-----|:------:|---------|---------|
| 1 | [**1.1.1.1**](docs/PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 3 | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | [**Claude**](docs/PATCHES.md#claude-comanthropicclaude) | 12 | `1.261211.51` | [`com.anthropic.claude`](https://play.google.com/store/apps/details?id=com.anthropic.claude) |
| 3 | [**EZVIZ**](docs/PATCHES.md#ezviz-comezviz) | 3 | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 4 | [**G Navigation**](docs/PATCHES.md#g-navigation-comgnavigationmobile) | 9 | `2.8`, `2.7` | [`com.gnavigation.mobile`](https://play.google.com/store/apps/details?id=com.gnavigation.mobile) |
| 5 | [**HTTP Sniffer**](docs/PATCHES.md#http-sniffer-comanetcapturemock) | 2 | `3.1.1-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 6 | [**Locket Widget**](docs/PATCHES.md#locket-widget-comlocketlocket) | 112 | `2.5.2` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 7 | [**NetMonster**](docs/PATCHES.md#netmonster-czmroczisnetmonster) | 3 | `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 8 | [**Proxyman**](docs/PATCHES.md#proxyman-comproxymanproxymanandroid) | 1 | `1.33.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 9 | [**Scientific Calculator 991+**](docs/PATCHES.md#scientific-calculator-991-advancedscientificcalculatorcalc991plus) | 3 | `7.7.8.345` | [`advanced.scientific.calculator.calc991.plus`](https://play.google.com/store/apps/details?id=advanced.scientific.calculator.calc991.plus) |
| 10 | [**TeraBox**](docs/PATCHES.md#terabox-comduboxdrive) | 1 | `4.30.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 11 | [**Universal Copy**](docs/PATCHES.md#universal-copy-comcamelcorpuniversalcopy) | 3 | `7.2.3` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 12 | [**VTVGo**](docs/PATCHES.md#vtvgo-vnvtvvtvgo) | 14 | `12.12.10` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 13 | [**W3Schools**](docs/PATCHES.md#w3schools-comw3schoolsappprod) | 31 | `1.0.12` | [`com.w3schools.app.prod`](https://play.google.com/store/apps/details?id=com.w3schools.app.prod) |
| 14 | [**WeDJ**](docs/PATCHES.md#wedj-compioneerdjwedj) | 2 | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 15 | [**WiFi Master**](docs/PATCHES.md#wifi-master-comhalowifikeywifilocating) | 7 | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

Only the exact versions listed above are supported. Newer app releases usually need
updated fingerprints before a patch can be applied. Patch descriptions, options, and
supported versions are listed in [PATCHES.md](docs/PATCHES.md); release history is kept in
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
Morphe Desktop or the Morphe CLI. See [CONTRIBUTING.md](docs/CONTRIBUTING.md) for the full
setup, build, and development guide.

## Contributing

Contributions are welcome — new patches, updated fingerprints, bug fixes, and docs.
Feature requests and bug reports go through [Issues](https://github.com/toidicakhia/morphe-app-patches/issues);
for code changes, see [CONTRIBUTING.md](docs/CONTRIBUTING.md) for prerequisites, the
development workflow, and tips for working with patches.

## Donation

These patches are maintained for free in spare time. If they are useful to you and you
would like to support the work, you can donate through any of the following channels.
Donations help cover the time spent updating fingerprints for new app versions.
Donating is completely optional — using the patches and reporting bugs or feature
requests is already a great way to help.

- **Ko-fi:** [ko-fi.com/toidicakhia](https://ko-fi.com/toidicakhia)
- **MoMo / VietQR:**<br>
  <img src=".github/assets/momo.webp" alt="MoMo QR code" width="180" height="197">
- **Crypto:** (make sure to use the correct network for each address)
  - ETH (ERC20): `0x13bE2bDc9Fd8b548E504A61bcA34e3eE5549f786`
  - USDT (TRC20): `TBmbf3G7nhSiwkyrAqcRV9QFxsFTHStGcC`

## Credits

- [KazeXor Patches — k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) — Custom Captions Studio, Custom Home Screen Widget, Monthly Rewind 24/7, No-Crop photo fit, and Locket patch research (GPL-3.0).
- [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) — for some very cool fixes!
- [RyuuseiAkira/w3s-patches](https://github.com/RyuuseiAkira/w3s-patches) — W3Schools patches.

## License

toidicakhia's patches are licensed under the [GNU General Public License v3.0](LICENSE).
