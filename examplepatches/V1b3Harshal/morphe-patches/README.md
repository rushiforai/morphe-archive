# V1b3Harshal Morphe Patches

Morphe patch bundle for **VPN Gate** (`com.giamping.sevpn`) and **Imou Life** (`com.mm.android.smartlifeiot`).

[![Release](https://img.shields.io/github/v/release/V1b3Harshal/morphe-patches?style=flat-square)](https://github.com/V1b3Harshal/morphe-patches/releases)
[![License](https://img.shields.io/github/license/V1b3Harshal/morphe-patches?style=flat-square)](LICENSE)

<a href="https://morphe.software/add-source?github=V1b3Harshal/morphe-patches">
  <img src="https://img.shields.io/badge/Add%20to-Morphe-4A7FC8?style=for-the-badge" alt="Add to Morphe">
</a>

## Supported apps

| App | Package | Versions | Patches |
| --- | --- | --- | --- |
| VPN Gate | `com.giamping.sevpn` | `20270101` | Enable premium, Remove anti-robot prompt, Mark used servers |
| Imou Life | `com.mm.android.smartlifeiot` | `10.10.0` | Enable Imou premium, Lock main stream and UHD quality, Disable trackers, Block telemetry and promo pushes, Disable tracker providers and register evidence receiver, Capture raw .dav evidence, Google Sign-In support (MicroG), Spoof signature verification, Spoof installer source |

## Install

Add this repository as a patch source in Morphe Manager or Morphe Desktop:

```
https://github.com/V1b3Harshal/morphe-patches
```

Or use the one-tap link: <https://morphe.software/add-source?github=V1b3Harshal/morphe-patches>

Then select VPN Gate or Imou Life and patch. All patches are enabled by default.

## What the patches do

### VPN Gate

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

### Imou Life

**Enable Imou premium**

- Unlocks VAS/premium rights (storage, cloud record, AI, alarm, pet, vehicle,
  parcel and human detection) through the app's own entitlement checks.

**Lock main stream and UHD quality**

- Forces main-stream selection and the highest clarity constant (UHD/4K) for
  exports, downloads and playback.

**Disable trackers**

- No-ops SensorsData analytics and Facebook SDK auto-init/AppEvents while
  preserving FCM and Google account login.

**Block telemetry and promo pushes**

- No-ops the remaining telemetry sinks and filters promotional pushes.
  Alarm, ring and SOS pushes are kept.

**Disable tracker providers and register evidence receiver**

- Disables the SensorsData and Facebook manifest providers, adds Facebook
  opt-out metadata and registers the DUMP-protected evidence trigger receiver.

**Capture raw .dav evidence**

- Captures raw `.dav` parts and manifests before MP4 combine and exposes the
  root-only `ACTION_PROBE` / `ACTION_CAPTURE` trigger.

**Google Sign-In support (MicroG)**

- Routes Google Play Services calls, actions, permissions and content
  authorities to MicroG RE (`app.revanced.android.gms`) and spoofs Imou's
  original package name and signing certificate (`109a1c07…bd03b`) so classic
  Google Sign-In works on independently patched and re-signed APKs.
- Adds the required package visibility, account permissions and GMS availability
  answers, and restores the original certificate hash sent by Firebase
  Installations after re-signing.
- Requires MicroG RE installed on the device. Google-side app and audience
  checks still apply.

**Spoof signature verification**

- Makes the startup signature gate see Imou's original signing certificate
  SHA-1 (`10:9A:1C:07:…:4B:D0:3B`) instead of the re-sign certificate, so the
  "Please download the official version of the Imou Life App" toast and
  delayed process exit do not fire on standalone patched APKs.

**Spoof installer source**

- Reports the Google Play Store (`com.android.vending`, source 2) from
  installer package and install-source lookups, matching Morphe's installer
  source patch for sideloaded patched APKs.

## Compatibility

- Morphe Manager 2.8+ (dex bundle) and Morphe Desktop.
- VPN Gate `20270101`.
- Imou Life `10.10.0` (`500601`, APKS bundle).

When an app updates, add the new version to its `Constants.kt` and run the
check script before releasing.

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
./tools/check.sh /path/to/imou-stock.apks
./tools/check.sh /path/to/imou-stock.apks "Enable Imou premium"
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

patches/src/main/kotlin/app/v1b3harshal/patches/imou/
├── premium/EnablePremiumPatch.kt
├── quality/MainStreamUhdPatch.kt
├── privacy/DisableTrackersPatch.kt
├── privacy/ManifestPrivacyPatch.kt
├── telemetry/TelemetryPushFilterPatch.kt
├── evidence/EvidenceCapturePatch.kt
├── google/GoogleSignInPatch.kt # MicroG routing, cert metadata and GMS bypass
├── integrity/IntegritySpoofPatch.kt # signature and installer source spoofing
└── shared/Constants.kt         # compatibility, lookup helpers and body replacement

extensions/
├── imou-evidence.mpe           # raw DEX bundled for the evidence hook classes
└── imou-evidence/src/          # hook sources

tools/                          # portable build, check and release scripts
patches-list.json               # generated patch index
patches-bundle.json             # release metadata for indexers
```

## Credits

- **Morphe project** — patcher framework and the upstream signature/installer
  spoof behavior adapted for Imou Life:
  - [`SpoofSignaturePatch`](https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/all/misc/signature/SpoofSignaturePatch.kt) /
    [`spoofSignaturePatch`](https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/fix/spoofsignature/SpoofSignaturePatch.kt)
  - [`ChangePackageInstallerPatch`](https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/fix/changepackageinstaller/ChangePackageInstallerPatch.kt)
    (`morphe-patches-library` PR #61)
- **MicroG RE** (`app.revanced.android.gms`) and the **microG** project — GMS
  implementation targeted by the Imou Google Sign-In patch.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

Not affiliated with the Morphe project.
