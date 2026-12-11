# V1b3Harshal Morphe Patches

Morphe patch bundle for **VPN Gate** (`com.giamping.sevpn`).

[![Release](https://img.shields.io/github/v/release/V1b3Harshal/morphe-patches?style=flat-square)](https://github.com/V1b3Harshal/morphe-patches/releases)
[![License](https://img.shields.io/github/license/V1b3Harshal/morphe-patches?style=flat-square)](LICENSE)

<a href="https://morphe.software/add-source?github=V1b3Harshal/morphe-patches">
  <img src="https://img.shields.io/badge/Add%20to-Morphe-4A7FC8?style=for-the-badge" alt="Add to Morphe">
</a>

## Supported apps

| App | Package | Versions | Patches |
| --- | --- | --- | --- |
| VPN Gate | `com.giamping.sevpn` | `20262028` | Enable premium, Remove anti-robot prompt, Mark used servers |

## Install

Add this repository as a patch source in Morphe Manager or Morphe Desktop:

```
https://github.com/V1b3Harshal/morphe-patches
```

Or use the one-tap link: <https://morphe.software/add-source?github=V1b3Harshal/morphe-patches>

Then select VPN Gate and patch. All three patches are enabled by default.

## What the patches do

**Enable premium**

- Removes banner, native, interstitial, app-open and rewarded ads.
- Unlocks unlimited VPN session time.
- Keeps startup working when the Google ads service is unavailable.
- Keeps the tunnel alive after connecting on builds that validate premium
  sessions on the server.

**Remove anti-robot prompt**

- Skips the "Input secure num" robot check, so connecting, reloading the
  server list, opening history, adding custom servers and filtering apps no
  longer ask for the number.

**Mark used servers**

- Adds a ★ to every server you have connected to before, using the app's own
  local history.
- The mark survives list reloads and app restarts, and disappears when the app
  data is cleared.
- The app's History screen remains the full list of used servers.

The patches do not create a purchase, order ID, or fake server response. They
change the app's own entitlement checks and ad calls.

## Compatibility

- Morphe Manager 2.8+ (dex bundle) and Morphe Desktop.
- VPN Gate `20262028`.

When VPN Gate updates, add the new version to `SUPPORTED_VERSIONS` in
[`Constants.kt`](patches/src/main/kotlin/app/v1b3harshal/patches/vpngate/shared/Constants.kt)
and run the check script before releasing.

## Development

Requirements: `git`, `java` 17+, `curl`, `unzip`, `jar`, `python3`.

```bash
git clone https://github.com/V1b3Harshal/morphe-patches
cd morphe-patches
./tools/build.sh          # builds dist/patches-$(cat VERSION).mpp
```

The first build downloads the Morphe patcher, Kotlin compiler and R8/D8 into
`.tools/` (git-ignored). Nothing machine-specific is stored in the repo.

Verify a build against an app bundle:

```bash
./tools/check.sh /path/to/VPN-Gate.apk
```

Release a new version:

```bash
./tools/release.sh 1.0.4 --notes "Support 20270101"
```

That command builds the `.mpp`, regenerates `patches-list.json`, updates
`VERSION`, `patches-bundle.json` and `CHANGELOG.md`, commits, tags, pushes, and
publishes the GitHub release with the `.mpp` asset.

## Layout

```
patches/src/main/kotlin/app/v1b3harshal/patches/vpngate/
├── premium/
│   ├── EnablePremiumPatch.kt   # patch body
│   └── Fingerprints.kt         # app methods the patch matches
├── usability/
│   ├── NoAntiRobotPatch.kt     # skips the number-entry robot check
│   ├── MarkUsedServersPatch.kt # adds ★ to servers in DATA-HISTORY
│   └── Fingerprints.kt         # app methods those patches match
└── shared/Constants.kt         # supported versions and app metadata
tools/                          # portable build, check and release scripts
patches-list.json               # generated patch index
patches-bundle.json             # release metadata for indexers
```

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

Not affiliated with the Morphe project.
