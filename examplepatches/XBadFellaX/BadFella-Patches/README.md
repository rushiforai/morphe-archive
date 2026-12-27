<p align="center">
  <img src="patches-bundle.png" alt="BadFella monkey mascot with a patching screen" width="180">
</p>

<h1 align="center">BadFella Patches</h1>

<p align="center">Community app patches by BadFella.</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=XBadFellaX/BadFella-Patches"><img src="https://img.shields.io/badge/Add_to-Morphe-00AFAA?style=for-the-badge" alt="Add to Morphe"></a>
</p>

## Contents

- [Get started](#get-started)
- [Patches](#patches)
- [Stock APK sources](#stock-apk-sources)
- [App update alerts](#app-update-alerts)

## Get started

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest) **2.2.0 or later**.
2. On your phone, tap **Add to Morphe** above (or manually add `https://github.com/XBadFellaX/BadFella-Patches` in **Sources**).
3. Refresh Sources; enable **Settings → Expert settings → Expert Mode** if needed for custom app selection. Enable pre-releases in the source settings to use development previews.
4. Select an unmodified APK/APKM/XAPK for a supported app below, choose your patches, then patch and install.
5. For updates, refresh this source and patch again using the **same Manager signing key** to preserve app data.

TickTick needs its native storage libraries. Select the complete stock APKM/XAPK/APKS, including the native-library split, or a full APK. An extracted `base.apk` alone cannot run. For ARM64, the input must include the `arm64-v8a` native libraries. A successful split merge alone does not verify that the result is a valid stock input; check it against the selected bundle's compatibility metadata before patching.

Manual import: download the `.mpp` from [Releases](https://github.com/XBadFellaX/BadFella-Patches/releases/latest) and add it in Manager's **Sources** screen.

**Before replacing an existing installation:** verify your task backup or sync. Apps signed with different keys cannot update each other; uninstalling removes local data.

## Patches

<!-- PATCHES_START -->
> **[v3.1.0](https://github.com/XBadFellaX/BadFella-Patches/releases/tag/v3.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**68 patches** across **11 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

These tables describe the stable release linked above. For the exact compatibility of any selected bundle, including development previews, open its tag's source tree from [Releases](https://github.com/XBadFellaX/BadFella-Patches/releases) and use that tag's `patches-list.json`. Check the app version and, where declared, the version code for your ABI.

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Brams Keyboard**](PATCHES.md#brams-keyboard-comadrienmacielbramskeyboard) | 2 | `Any` | [`com.adrienmaciel.bramskeyboard`](https://play.google.com/store/apps/details?id=com.adrienmaciel.bramskeyboard) |
| 2 | [**Browser**](PATCHES.md#browser-cominternettvbrowser) | 3 | `Any` | [`com.internet.tvbrowser`](https://play.google.com/store/apps/details?id=com.internet.tvbrowser) |
| 3 | [**Emby**](PATCHES.md#emby-commbandroid) | 2 | `Any` | [`com.mb.android`](https://play.google.com/store/apps/details?id=com.mb.android) |
| 4 | [**LinkedIn**](PATCHES.md#linkedin-comlinkedinandroid) | 37 | `4.1.1284–4.1.1288` | [`com.linkedin.android`](https://play.google.com/store/apps/details?id=com.linkedin.android) |
| 5 | [**Remote for Android TV**](PATCHES.md#remote-for-android-tv-techsimhaandroidtvremote) | 3 | `6.1.0` | [`tech.simha.androidtvremote`](https://play.google.com/store/apps/details?id=tech.simha.androidtvremote) |
| 6 | [**Tickbase**](PATCHES.md#tickbase-apptickbasemobile) | 4 | `1.6.3` | [`app.tickbase.mobile`](https://play.google.com/store/apps/details?id=app.tickbase.mobile) |
| 7 | [**TickTick**](PATCHES.md#ticktick-comtickticktask) | 5 | `8.3.1.1–8.3.3.1` | [`com.ticktick.task`](https://play.google.com/store/apps/details?id=com.ticktick.task) |
| 8 | [**Torrent Search Revolution V2**](PATCHES.md#torrent-search-revolution-v2-torrentsearchrevolutionv2) | 1 | `Any` | [`torrent.search.revolutionv2`](https://play.google.com/store/apps/details?id=torrent.search.revolutionv2) |
| 9 | [**Ultimea**](PATCHES.md#ultimea-comdynanicultimea) | 6 | `1.4.5` | [`com.dynanic.ultimea`](https://play.google.com/store/apps/details?id=com.dynanic.ultimea) |
| 10 | [**Wanderlog**](PATCHES.md#wanderlog-comwanderlogandroid) | 1 | `2.229–2.232` | [`com.wanderlog.android`](https://play.google.com/store/apps/details?id=com.wanderlog.android) |
| 11 | [**Wispr Flow**](PATCHES.md#wispr-flow-comwisprflowapp) | 4 | `2.9.0`, `2.9.1` | [`com.wispr.flowapp`](https://play.google.com/store/apps/details?id=com.wispr.flowapp) |
<!-- PATCHES_END -->

## Stock APK sources

For reproducible downstream builds, see [stock-sources.json](stock-sources.json). This optional manifest records previously checked **stock inputs**, not additional compatible versions. Read it from the same release tag as `patches-list.json` when available. Older tags may not include the manifest; an absent entry does not mean an app version is incompatible.

Schema 1 uses an `artifacts` array. Match entries by `package`, `version`, integer `version_code` and Android ABI (`abis`) **after** selecting a compatible target from the bundle's metadata. `source`, `format` and `release_page` describe where to look for the original archive. The page is a discovery link, not a guaranteed direct download URL; it may later advertise a different version. Do not automatically select a newer or older app based on that page.

- `verification.status: verified` records an exact archive with `archive_sha256`, `publisher_certificate_sha256`, and evidence of original APK signature verification and successful merge/input checks. `verification.original_apks_verified` records how many original APKs were authenticated, and `verification.merge_tool` identifies the tool used. Optional `archive_bytes` and `required_native_libraries` provide additional checks. `verification.patch_release`, when present, identifies the bundle used in a reported successful patch build; it does not certify every optional patch or device behavior.
- `verification.status: reported` records a candidate with incomplete reproducibility evidence (for example, a missing archive digest). Treat it as a discovery hint, not an automatically trusted input.
- The verification date and evidence links describe historical observations, not live availability or an endorsement of a download service. Prefer existing authorized acquisition methods (such as APKMirror, APKPure or Google Play) when they provide the correct stock variant. The initial entries document the alternatives investigated in [#22](https://github.com/XBadFellaX/BadFella-Patches/issues/22).

Always authenticate the original APKs before merging and validate the merged package, version, build code, ABI and required native libraries. A hash mismatch is not proof of tampering (different authentic split sets can have different hashes), but it means the archive is not the recorded verified variant and requires independent review. Never use a source stamp as a substitute for the publisher certificate. Keep different archive variants as separate records; update the manifest when reviewing new stock inputs, without storing expiring URLs, credentials or APK files. The compatibility baseline in `tools/baselines/` remains separate: it describes the code-bearing input used for static review, which need not be byte-identical to a downloadable split archive.

## App update alerts

A daily check updates the [app update dashboard](https://github.com/XBadFellaX/BadFella-Patches/issues/12) when results change. Each row links to the newest comparable stable app listing and shows a dev patch target when the published preview differs from stable.

---

[GPLv3](LICENSE) · [Copyright and license notices](NOTICE) · [Issues](https://github.com/XBadFellaX/BadFella-Patches/issues)
