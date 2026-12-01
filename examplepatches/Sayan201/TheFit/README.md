# TheFit

Unofficial [Morphe](https://github.com/MorpheApp) patches that remove advertising from
**Da Fit** (`com.crrepa.band.dafit`).

The bundle ships one patch, `Remove ads`, which is enabled by default.

> Not affiliated with Crrepa / Moyoung. Use on a device and account you own.

---

## Supported versions

| Da Fit `versionName` | `versionCode` | Architecture | Status |
| --- | --- | --- | --- |
| `2.9.26-61-g13aad85571` | `22774` | AdConfig + AdQuanta + `adbanner` | **Supported** — fingerprints verified against the `classes7.dex` / `classes12.dex` of that build |
| `2.9.25-97-gf8b4dff77d` | — | AdConfig + Google MobileAds | Supported |
| `2.8.4-186-g43ae5fb5ce` / `2.8.4` | `15983` | legacy presenter (`a8.a`) + Picasso banner | Supported |

Any other version is offered as **experimental** (`version = null` in the compatibility list):
the patch will try to apply, but fingerprints are not guaranteed to match a build that has not
been checked.

---

## Install

### Morphe Manager / Morphe CLI

1. Download `patches-<version>.mpp` from the
   [Releases page](https://github.com/Sayan201/TheFit/releases) (current: `patches-1.2.0.mpp`).
2. Add it as a patch bundle in your Morphe client (or pass it to the CLI).
3. Select **Da Fit** as the target app and enable **Remove ads**.
4. Patch, then install the patched APK.

The stock app must be uninstalled first (or the patched APK installed over it with root /
`INSTALL_PACKAGES` depending on your client), because the signature changes.

### About `.apkm` bundles

Files downloaded from APKMirror are split bundles (`base.apk` + `split_config.*.apk`), not a
single APK. A patcher needs one APK per target ABI. Either:

- patch the **already installed** app from the manager (recommended), or
- install the bundle with APKMirror Installer, then patch the installed app.

Patching `base.apk` alone produces an APK without native libraries and language/density splits.

---

## What the patch removes

| Surface | Hook | Effect |
| --- | --- | --- |
| App-open / cold-open ads | `com.crrepa.band.my.ad.a` → `isShowAd`, `showOpenAd`, `showColdOpenAd` | always `false`; splash skips the 3 s ad wait |
| Ad config fetch | `com.crrepa.band.my.ad.a` → `updateConfig`, `prepareOpenAd` | no-op |
| Device-settings banner | `showDeviceBannerAD` + fragment `renderGoogleAdView(boolean)` | `false`; banner container collapsed |
| Today-tab banner | `showTodayBannerAD` + fragment `renderAdView(boolean)` | `false`; banner container reset |
| Watch-face store banner | `showWatchFaceBannerAD` + `StoreWatchFaceDetailActivity.renderAdView()` | `false`; container hidden |
| Device-settings promo banner | `Ez.renderAdView(RequestCreator, String)` | no-op |
| Extend-menu / promo entries | `BandExtendProvider.getExtendList()` | returns `null` (all callers null-check it) |
| Google MobileAds + mediation init | `AdInitializationManager` → `canLoadGoogleAds`, `initialize`, `initializeAfterDelay`, `startMobileAds` | disabled |
| Promo `BannerView` slots (v2.9.26) | `com.moyoung.dafit.module.common.adbanner.c.loadInto(...)` | banner hidden and no ad request made |
| Ad ID permission | `com.google.android.gms.permission.AD_ID` | removed when the manifest is patched as text |

### Not removed (on purpose)

**Rewarded video ads** in the premium watch-face flow are left intact. They are user-initiated
and act as the currency that unlocks a premium watch face (`h72.saveFreeApplyQualification`).
Removing them would leave the "watch a video to unlock" button doing nothing. If you want them
gone too, that needs to become a separate opt-in patch that also grants the reward — open an
issue.

---

## How it works

The patch is a normal Morphe bytecode patch:

- `patches/src/main/kotlin/app/thefit/patches/dafit/ad/RemoveAdsPatch.kt` — the patch entry point.
- `.../ad/Fingerprints.kt` — fingerprints that locate each method, version by version.
- `.../shared/Constants.kt` — the `com.crrepa.band.dafit` compatibility list.

Fingerprints use a defining class where the class name is stable (`com.crrepa.band.my.ad.a`,
`AdInitializationManager`, `BandExtendProvider`, `StoreWatchFaceDetailActivity`) and an
instruction filter where the app's own code is R8-obfuscated (`Ez`, `cE`). The filters are
required: Da Fit's view interfaces declare `renderAdView(boolean)`, `renderAdView(RequestCreator,
String)` and `renderGoogleAdView(boolean)` with the same signatures as the fragments, so an
unfiltered fingerprint resolves to two methods and fails patcher validation.

When a fingerprint does not match a given version (for example the v2.9.26-only `loadInto`), the
patch skips it instead of failing, so one bundle covers 2.8.4 → 2.9.26 without a version switch.

---

## Build from source

Requirements: JDK 21. The Morphe Gradle plugin is resolved from GitHub Packages, so a token with
`read:packages` is needed for local builds.

```sh
export GITHUB_ACTOR=<your-github-user>
export GITHUB_TOKEN=<token with read:packages>

./gradlew :patches:buildAndroid :patches:generatePatchesList
```

Artifacts:

- `patches/build/libs/patches-1.2.0.mpp` — the patch bundle
- `patches-list.json` — regenerated patch metadata

The version comes from `gradle.properties`; bump it before releasing.

### CI

`.github/workflows/build-morphe-patch.yml` builds the bundle on every push that touches
`patches/**`, `gradle/**` or the Gradle files, uploads it as an artifact and attaches it to the
`v<version>` release (creating the release when it does not exist).

---

## Optional: repack a Da Fit APK directly

`scripts/patch_dafit.py` is a standalone smali patcher for people who do not use Morphe. It
auto-detects the ad architecture of a decompiled tree and applies the same edits:

```sh
apktool d -f input/dafit-v2.9.26.apk -o build/dafit
python3 scripts/patch_dafit.py build/dafit
apktool b build/dafit -o build/dafit-unsigned.apk
# zipalign + apksigner, then install
```

`.github/workflows/repack-dafit.yml` runs this pipeline on a GitHub runner, signs the result with
a throwaway key and uploads the APK. Trigger it manually and pass the APK path
(`input/…apk`) if you keep more than one version in `input/`.

The script handles both layouts:

- `2.9.26` / `2.9.25` — `AdConfig`, `AdInitializationManager`, `adbanner.c.loadInto`, obfuscated
  render methods located by signature + instruction.
- `2.8.4` — `a8.a.d()`, `BandSettingFragment.X(...)`, `BandExtendProvider`, layout and manifest.

---

## Repository layout

```
patches/src/main/kotlin/app/thefit/patches/dafit/ad/   Morphe patch + fingerprints
patches/src/main/kotlin/app/thefit/patches/shared/     compatibility constants
patches/src/main/kotlin/util/                          patches-list generator
scripts/patch_dafit.py                                 standalone smali patcher
.github/workflows/build-morphe-patch.yml               build + release .mpp
.github/workflows/repack-dafit.yml                     decompile, patch, sign APK
input/                                                 APKs used by the repack workflow
patches-list.json / patches-bundle.json                release metadata
```

---

## Troubleshooting

| Symptom | Cause |
| --- | --- |
| "Patch is not compatible with this app version" | The installed Da Fit version is not in the support table. Add it to `Constants.kt` and re-check the fingerprints against that build. |
| Patched app installs but crashes on launch | Usually a split/ABI mismatch: patch the installed app or a merged APK, not a lone `base.apk`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Stock Da Fit is still installed under a different signature. Uninstall it first. |
| Banner area is blank instead of an ad | Expected — some layouts keep the container height. Report the screen and version. |

---

## License

GPLv3, matching the Morphe patch template this repository is built from.
