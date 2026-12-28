<div align="center">
  <img src="assets/logo.png" alt="Vogelkop Morphe Patches — a Vogelkop bowerbird decorating its bower with blue gems" width="380"/>
</div>

# Vogelkop-MorphePatches

> **[v1.6.1](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/tag/v1.6.1)** improves Beta startup safety and documents Morphe Manager ABI handling. Verify the [new signing key](morphe-signing.pub). **Disable native library stripping for Beta 105; actual ARM-device startup remains unverified.** See [testing notes](docs/v1.6.1-testing.md).

For **Opera Beta 105.1.5290.91889**, check the selection after **Proceed anyway**. On published bundles through v1.6.1, manually deselect **Ignore browser boot failures** and **Hide broken installation dialog**. Keep **Strip unused native libraries** off. This archive requires native 32-bit ARM support. See the [Manager comparison and device checks](docs/modal-beta-testing.md).

Morphe patches repository. This project is named after the Vogelkop bowerbird, a
species of bird that has its males build an elaborate fort made of shiny things
and whose mating call is able to mimic complex sounds (including car alarms,
camera shutters, and chainsaws).

De-ads the Opera browser family, for use with the
[Morphe](https://morphe.software/) patcher (ReVanced-style Android patcher):

- **Removes Opera's built-in ads** — sponsored/partner Speed Dial tiles and the
  third-party ad network modules (Pangle/ByteDance, Mintegral, Liftoff/Vungle)
  that Opera bundles for monetization.
- **Disables the "Acceptable Ads" whitelists** — Opera ships hidden filter lists
  whose only job is to *un-block* the trackers and advertisers of paying
  partners. These patches replace them with empty lists so the built-in ad
  blocker actually blocks.
- **Adds filter lists** — documents and enables the extra lists that Opera ships
  but leaves off by default (uBO, AdGuard, Peter Lowe, Fanboy, 36 regional
  lists), which are toggleable in Settings once patched.

Built from a full reverse-engineering pass over **Opera 103.3.5234.91185**,
**Opera Beta 104.0.5262.91143** and **Opera GX 3.3.18**. See
[`evidence/ANALYSIS.md`](evidence/ANALYSIS.md) for everything found inside the
APKs, including the full decompressed partner whitelists.

---


**Beta 105 / Morphe Manager 2.12.0:** Use the complete stock APKM, and turn **Strip unused native libraries** off in Manager expert settings. A dual-ABI profile can otherwise discard the real 32-bit Opera engine while retaining ARM64 placeholders. A device with 32-bit ARM support is required. See [the v1.6.1 test notes](docs/v1.6.1-testing.md). The workaround is verified at APK level, not on a physical phone.

## Check an APK before installation

Run `python3 tools/check_opera.py export.apk` from this checkout with Python 3.11 or newer. For Beta 105 use the APK exported by Manager. For Stable, Mini and GX use the standalone stock APK. See [device checks, patch selection and JSON output](docs/check-opera.md) and [v1.7.0 candidate results](docs/v1.7.0-testing.md).

## Verification & development tracks (read this first)

This repository contains **two distinct development tracks**. They share the
same reverse-engineering evidence and the same Opera targets, but they are
different artifacts and must not be confused:

| Track | What it is | Latest artifact | Loaded by Morphe Manager? | Device-verified? |
|---|---|---|---|---|
| **A — Morphe `.mpp` bundle** (the public patch source) | Kotlin patches in `patches/src/main/kotlin/…`, built and released as `patches-<version>.mpp` | **v1.6.1** (28 catalog entries) | **Yes** — add this repo as a Morphe patch source | See the compatibility matrix for tested variants, Android versions and outstanding native ARM checks. |
| **B — custom universal APK** (historical, in `sandbox-backup/v14/` and the `sandbox-storage` release) | Pre-built, pre-signed Opera Beta APKs with a 44-patch smali set (40 enabled, 4 disabled) | **v14** (sha256 `0bab9fa5…329a1`) | No — these are APKs, not a Morphe source | v14 **pending**; v10 is the last device-proven floor (`44a70d1c…29ecd`). v11/v12/v13 are convicted unbootable. |

The [published catalog](patches-list.json) lists 28 entries, including ten enabled by default across the family. Individual inputs receive a subset. The two Speed Dial entries target different browsers.

- [Patch-by-patch input matrix and regression checks](docs/v1.4.0-audit.md)
- [Device results and known limitations](docs/compatibility-status.md)
- [Optional changes for the 105.1 builds, Mini and GX](docs/optional-browser-changes.md)
- [External download manager for Stable](docs/external-download-manager.md)

Use the package, version **and** distribution format to select an input. Wildcard matches are experimental. A successful patch application still requires device checks. For split inputs, keep required feature and configuration splits together. Historical custom APK experiments are tracked separately in [the roadmap](docs/ROADMAP-RECONCILED.md).

### The `miniverify` register-type gate (Track B)

The Track-B build pipeline (`sandbox-backup/v14/build_v14.sh`) refuses to
ship a custom APK unless `sandbox-backup/v14/scripts/miniverify.py` — a
conservative Dalvik register-type checker — passes on every patched class.
This gate caught (retrospectively) the `bo3` `VerifyError` class that killed
v11/v12/v13; the host-only regression test
[`sandbox-backup/v14/scripts/test_miniverify_bo3.py`](sandbox-backup/v14/scripts/test_miniverify_bo3.py)
validates it reproduces ART's verdict on the stock/broken/fixed `bo3` forms.
**Track A (the Morphe bundle) has no equivalent post-patch register-type
gate** — the Morphe patcher reassembles the dex; there is no host-side
verification that the result passes ART. This is a known gap (see
[`docs/issue-4-analysis.md`](docs/issue-4-analysis.md)).

---

## Selected patches

See the [full matrix](docs/v1.4.0-audit.md) for all 28 entries and distribution formats.

| App | Patch | What it does |
|---|---|---|
| All three apps | **Disable analytics & tracking** | Rewrites the tracker endpoint constants embedded in the dex to a dead host: 93 constants on stable/beta (Firebase Analytics `app-measurement.com`, Google Ads/Doubleclick/IMA, `pagead2.googlesyndication.com`, Leanplum's `Constants.API_HOST_NAME` static field, and — extended in v1.2.5 from a cross-analysis of community modded builds — the Pangle/TikTok pipeline (`*.pangle.io`, `*.tiktokpangle*`, `*.pglstatp*`, `analytics.tiktok.com`), the Liftoff/Vungle pipeline (`*.ads.vungle.com`), AppsFlyer incl. its Privacy-Sandbox trigger, and Google's crash telemetry on GX: 12 constants there). Firebase infrastructure that features depend on (push notifications, feature flags, GX's internal filter list) is deliberately untouched. |
| Opera & Opera Beta | **Disable ad modules** | Rewrites the reflective class-name lookups (`com.opera.android.ads.{pangle,mintegral,liftoff}.*ModuleImpl`) to a non-existent class so no third-party ad SDK module is ever instantiated. Safe by construction: the module availability probe (`Lk8;->a0()Z`) wraps the class lookup in try/catch and falls back to a no-op ads provider, exactly like an uninstalled Pangle split. |
| Stable, Beta, GX and Mini | **Remove ad & tracking permissions** | New in v1.2.5, from the modded-APK cross-analysis: removes ad-profiling and tracking permissions from AndroidManifest.xml — Google Privacy Sandbox (`ACCESS_ADSERVICES_AD_ID` / `_ATTRIBUTION` / `_TOPICS`), the Google Advertising ID (`AD_ID`), Play install-referrer attribution (`BIND_GET_INSTALL_REFERRER_SERVICE`), `READ_BASIC_PHONE_STATE` and the Huawei AppGallery telemetry shim (remove-if-present; 5 on stable/beta, 4 on GX). Mini removes ad-related permissions only. |
| Opera & Opera Beta | **Ignore browser boot failures** | The Chromium engine ships inside the APK (an 84 MB 32-bit `libopera.so`, kept byte-identical by patching). If its load or start still fails (e.g. x86 hardware without ARM translation), Opera's MainLibraryBoot coordinator announces the failure to the welcome flow, which previously called the now-hidden *broken installation* dialog and then waited forever — the "stuck on the purple splash, black screen after restart" symptom. This patch converts those failure announcements into success notifications on supported versions. It cannot repair a missing or incompatible engine. Beta 105 is excluded. The coordinator and its callback interface are located fully structurally (stable `"MainLibraryBoot: "` log tag). |
| Opera, Opera Beta & GX | **Spoof app signature** | Presents Opera's original "Opera Software" signing certificate to the app instead of the Morphe key. Since v1.2.3 this works in two independent layers: (1) every signature-reading call site in the app (`PackageManager.getPackageInfo`, `hasSigningCertificate`, `SigningInfo.getApkContentsSigners/…`) is redirected to a bundled extension helper that swaps the certificate in the result — deterministic and reflection-free (ported from the Morphe universal "Spoof signature" pattern, kveld9/MorpheApp lineage); (2) a `PackageInfo.CREATOR` parcel proxy installed from a re-parented Application subclass covers reads that bypass those call sites. The official certificate (SHA-256 `5d6afbf8…b8`) is bundled; an optional `signature` option accepts a custom Base64 DER. Nothing can escape the hook's initializer, and any failure inside the parcel proxy falls back to the untouched parcel. |
| Opera & Opera Beta | **Hide broken installation dialog** | Neutralizes the modal *"Your app installation appears to be broken. Try to uninstall and reinstall … again."* This dialog is Opera's **crash-recovery nag**, not a signature check — it also appears on unmodified installs after a crash, inside app-cloning tools (dual-space), or on ARM/x86 mismatches. Because a patched build cannot be "fixed" by reinstalling, the patch turns the dialog builder into a no-op and forces the `OperaApplication` broken-installation flag to `false` so startup continues normally. See [`evidence/ANALYSIS.md`](evidence/ANALYSIS.md) §"Broken installation dialog" for the full chain. |
| Opera & Opera Beta | **Remove sponsored Speed Dial** | Appends `WHERE 0` to the suggested-sites database queries (`SELECT * FROM partner_data`, `… FROM partner_tree LIMIT 1`, `… FROM domain_data`), so no sponsored/partner tiles are ever shown. Schema and regular Speed Dial are untouched. |
| Opera & Opera Beta | **Disable Acceptable Ads whitelist** | Scans `assets/abp_files/op/`, detects lists that consist *only* of allow directives (`DOCUMENT`/`WHITE.PLAIN`/`WHITE.GLOB` and no `BLACK` section) and replaces them with an empty compiled list under the same file name. Neutralizes the Google/Yandex measurement whitelist and the Taboola/gambling/affiliate whitelist — and any future pure-whitelist list Opera adds. |
| Opera GX | **Remove sponsored Speed Dial** | Strips sponsored entries (Eneba, Instant Gaming, Amazon and other affiliates routed through `operagx.gg`, or carrying a `realUrl` partner field) from `assets/preloadedTopSites/*.json`, keeping organic tiles like YouTube/Twitch. |

Most bytecode patches use structural fingerprints. Some optional changes require specific obfuscated classes, register layouts or catalog contents. Check the version pins before applying these changes.

### About Google Play Protect

Keep Play Protect enabled. Verify the signed patch bundle against the published key. A valid patch bundle signature does not authenticate the input APK or the final repackaged app.

## Memory usage

Morphe Manager is an Android app; patching a 147 MB Chromium base APK inside a
phone is inherently heavy, but the bundle used to make it *worse than needed*:
the string-replacement patches scanned every class with
`classDefForEach { mutableClassDefByOrNull(...) }`, which materializes a mutable
copy of **every class in the app** — the documented out-of-memory antipattern in
the Morphe patcher.

Since v1.1.0 the patches use the same pattern as the official Morphe patches
(`string(...).matchAllMethodIndicesForEach`, GmsCore-support style): only the
few classes that actually change are ever copied into mutable form, and the
scan runs on the patcher's prebuilt string index.

Measured locally (Opera Beta 104.0.5262.91143 `base.apk`, 147 MB, all patches
applied, JVM heap capped at 2 GB):

| | before (v1.0.0) | after (v1.1.0) |
|---|---|---|
| Peak patch-process RSS | 1.1–1.5 GB (reported on device) | **333 MB** |

On-device tip: in Morphe Manager's expert settings, raise the patching process
limit to the maximum (~1280 MB) for headroom and fewer mid-patch kills.

### Official standalone APK pilots

Stable 105.1.5290.92006, GX 3.3.19 and Mini 99.8.2254.3041 are experimental standalone targets. Mini has one default permission patch and five optional changes. See [device results](docs/compatibility-status.md) and the [optional settings guide](docs/optional-browser-changes.md).


### Verifying a build yourself

The development driver applies an explicit selection to a real APK headlessly.
Use a matching stock APK and a new output path; an apply success is not a
runtime/device result:

```bash
./gradlew patchTestApk -PtestApk=/path/to/base.apk -PtestOut=/tmp/patched.apk \
  -PtestPackage=com.opera.browser '-PtestPatchNames=Remove ad & tracking permissions'
```

The driver reports per-patch success/failure and the peak RSS of the patching
process. Both `-PtestPackage=<package>` and `-PtestPatchNames=<name>|<name>`
are required; names are exact and package-scoped. The driver rejects unknown or
ambiguous names and writes no APK unless all selected patches report success.
Use separate output paths for each single-patch and incremental combination test.
Historical apply results: on Opera Beta
104.0.5262.91143 and Opera stable 103.3.5234.91185 `base.apk` all seven
Opera/Beta patches succeed; on Opera GX 3.3.18 the two GX-compatible patches
succeed.

The runtime hook extension is compiled against the real Android framework
and mechanically audited: `tools/build_extension.sh` builds `extension.mpe`
and runs `tools/AuditExtDex.java`, which resolves **every** `android/*`
reference in the built dex against the framework through reflection and fails
the build if any of them would not exist on a device. (That guard is the
outcome of v1.2.0, whose stub-compiled extension crashed every patched app at
startup.) `tools/FindStrings.java` and `tools/VerifyApkSig.java` are the
matching inspection helpers used to verify patched output.

## What the user asked for vs. what is technically possible

> *"replace its ad blocker with a ublock origin style adblocker with configurable
> blocklists"*

Opera's ad blocker is compiled into the app (native engine + proprietary binary
list format on stable/beta; a JSON config fetched at runtime on GX), so a static
APK patch cannot embed uBlock Origin itself. What these patches do instead:

1. **Kill the partner whitelists** so the built-in engine blocks what it should
   have blocked all along (the biggest real-world win — see
   `evidence/whitelist_f66a1f2c_partner_affiliate.txt` for what was being let
   through).
2. **Expose the extra lists Opera already ships but disables**: after patching,
   open **Settings → Ad blocking → Manage lists** and enable *uBO: Filters*,
   *uBO: Privacy*, *uBO: Annoyances*, *AdGuard Base/Tracking*, *Peter Lowe's
   list*, *Fanboy's Annoyance/Cookie lists* and your regional list. These
   download through Opera's own list updater (OFA) and are fully maintained —
   a curated uBlock-style selection with zero extra code.
   The whitelists are already gone at that point, so nothing you enable gets
   silently un-blocked.
3. GX users: the same list picker exists (**Settings → Ad blocking → Manage
   lists**) with 52 lists incl. uBO/AdGuard — GX's config is downloaded at
   runtime (`adblocker_v2` JSON) and cannot be modified by a static patch.

## Do Brave Shields or uBlock Origin replace the built-in ad blocker?

For Stable, Beta and GX, **the engines
can't be installed, but their filter lists are already inside Opera — turn
them on.** The built-in blocker stays; these patches remove what no filter
list can reach.

- **Brave Shields** is compiled into Brave's own native code; it cannot be
  installed into Opera. Brave's blocking is powered by the community lists
  it maintains and consumes — EasyList, EasyPrivacy, the uBlock Origin
  filter lists, plus Brave's own additions
  ([brave/adblock-lists](https://github.com/brave/adblock-lists)).
- **uBlock Origin (the extension) is not installable on Opera for Android,
  Opera Beta or Opera GX** — the Android builds have no extension support
  (unlike desktop Opera, where uBO works and can replace the built-in
  blocker).
- **But the lists are**: since Opera for Android 86 (December 2024), the
  built-in ad blocker ships an overhauled engine compatible with uBlock and
  AdGuard-style lists, with three modes — *Balanced*, *Enhanced* (adds
  uBlock Origin + AdGuard levels of blocking) and *Custom* (six curated
  lists: EasyList, uBlock, AdGuard, Malware blocks, NoCoin, Adblock Mobile
  Ads, plus regional lists). On all three patched apps, open
  **Settings → Ad blocking → Ad Blocking Mode** and pick **Enhanced** — or
  **Custom** and select the uBlock/AdGuard lists yourself.
- **What filter lists cannot do** — and these patches do:
  - the news feed's native ad SDKs (Pangle/Mintegral/Liftoff) — not web
    content, no filter syntax applies (→ *Disable ad modules*);
  - sponsored Speed Dial / GX partner tiles — browser UI, not page content
    (→ *Remove sponsored Speed Dial*);
  - the hidden partner whitelists that silently un-block paying partners
    inside Opera's own blocker (→ *Disable Acceptable Ads whitelist*);
  - app-level analytics endpoints, which are killed in the dex regardless
    of any list (→ *Disable analytics & tracking*).
- Conversely, Brave-only extras like per-site fingerprint randomization have
  no Opera equivalent; if you need those, use Brave.

Bottom line: patched Opera with the built-in blocker on **Enhanced** mode
gets you uBlock/AdGuard-grade web ad blocking, plus everything the patches
remove — a combination neither stock Opera nor uBO-on-desktop alone
delivers.

## Which APK to patch

| App | Recommended input | Notes |
|---|---|---|
| Opera stable | Direct download from `get.opera.com/ftp/pub/opera/android/10300/` (`Opera_103_3_5234_91185_Generic_Opera_arm8_LZMA.apk`, versionCode 1910312408) | Single full APK, no splits. |
| Opera stable (Play) | `base.apk` of the Play bundle, or a merged universal APK (e.g. APKEditor `merge`) | Play builds download the Chromium core at first run; all patched code is in `base.apk`, so patching the base works. |
| Opera Beta | `base.apk` of the Play bundle (104.0.5262.91143, versionCode 1910404306) | Beta full builds are not on the public CDN. |
| Opera GX | The XAPK/APKM bundle from APKMirror (3.3.18, versionCode 199) | GX is a WebView-based app (66 MB); no core download involved. |
| Opera Mini | Direct ARMv7 APK 99.8.2254.3041 | Experimental. Use a clean profile without wallet data. |

Confirm the package and distribution type in the input matrix. Some patches use exact build layouts even when an older catalog lists a wildcard.

## Importing into Morphe

**Yes — this repo is a first-class Morphe patch source.** It is built on the
official [`MorpheApp/morphe-patches-template`](https://github.com/MorpheApp/morphe-patches-template)
layout (Gradle plugin `app.morphe.patches`, patcher `app.morphe:morphe-patcher`),
and every release ships a compiled `patches-<version>.mpp` bundle that Morphe
Manager / Morphe Desktop load directly.

### Add this repo as a patch source

1. Open this link (or paste the repo URL into **Morphe Manager → Settings →
   Patch sources**):

   **https://morphe.software/add-source?github=maniesh-NR/Vogelkop-MorphePatches**

2. Morphe reads the latest GitHub release of this repo, so pick the Opera
   APK/XAPK you want to patch when prompted.
3. Enable the Opera patches (all default-on) and patch.
4. Install the patched APK. If you patch a Play split bundle, merge it to a
   universal APK first, and uninstall the original (different signature).

Alternatively, download `patches-<version>.mpp` from the
[releases page](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases)
and load it in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop)
like any other patch bundle.

### Building the bundle yourself

For official builds, follow the [release signing and verification guide](docs/release-signing.md). It covers key continuity, offline signing, verification and resuming an interrupted release.

Use JDK 21 and configure GitHub Packages read access through your build environment. Generate the catalog first. Run `buildAndroid` last because later Gradle tasks can overwrite the Android bundle.

```bash
./gradlew --no-daemon :patches:generatePatchesList
./gradlew --no-daemon buildAndroid
```

Local builds are for testing. The official release needs a verified signature from the existing signing key.

### Reusing the patches upstream

The source tree is laid out exactly like the official template:

```
patches/src/main/kotlin/app/template/patches/opera/…
```

Copy the `opera/` package into `patches/src/main/kotlin/app/template/patches/`
and register the four `Compatibility` blocks from `OperaCompat.kt` wherever
your bundle declares its app targets.

## If a patched build crashes on launch (v1.2.4+)

You can report a crash **without a log**. Please include the Opera variant
and exact version, Android version, patch bundle version, selected patches
and the last screen you saw. If you already know a combination that works,
tell us what changed. You do not need to wipe app data or repeat a crash.

With *Startup diagnostics* enabled, a log may be available at
`Android/data/<package>/files/vogelkop-diag.log`. An early crash can happen
before the handler starts, and your file manager may not show the directory.
A missing file is useful information too.

Please keep full device logs and diagnostic files private. If you choose to
include an excerpt, share only the relevant exception type and a few stack
frames after removing personal information, URLs, account identifiers and
tokens. [See current reports](docs/compatibility-status.md#startup-reports).

## Limitations & honest notes

- **Opera's first-party promo cards / news feed**: start-page promos are served
  by Opera's own `ads_mobile_sdk` (~1,770 classes) and the promo/news system.
  Surgically disabling it risks crashes and kills the news feature entirely
  (not just its ads), so it is out of scope; the sponsored *tiles* (the most
  visible built-in ads) are removed by the suggested-sites patch. If you want
  the whole feed gone, disable it in start-page settings, or block the hosts in
  `evidence/ANALYSIS.md` §4 at the DNS level.
- **List freshness**: the whitelist assets are patched at install time. If
  Opera's list updater (OFA) later pushes a *new* whitelist file under a new
  content-hash name, re-patch the new version — the detection rule
  (pure-allowlist ⇒ empty) will catch it automatically in the updated APK.
- **GX ad-block config**: downloaded at runtime; a static patch cannot rewrite
  it. The sponsored tiles (bundled in the APK) are removed.
- The patches intentionally do **not** touch Opera's VPN, Aria AI, or news
  features.

## File map

```
patches/src/main/kotlin/app/template/patches/
├── opera/
│   ├── OperaCompat.kt                  Compatibility targets (stable/beta/GX)
│   ├── analytics/DisableAnalyticsPatch.kt      all: tracker endpoints → dead host
│   ├── ads/DisableAdModulesPatch.kt    stable+beta: Pangle/Mintegral/Liftoff
│   ├── ads/RemoveSponsoredSpeedDialPatch.kt  stable+beta: partner_data SQL
│   ├── adblock/DisableAcceptableAdsPatch.kt  stable+beta: whitelist assets
│   ├── startup/HideBrokenInstallationDialogPatch.kt  stable+beta: crash-recovery nag
│   ├── startup/IgnoreBrowserBootFailuresPatch.kt     stable+beta: MainLibraryBoot deadlock
│   └── gx/GxRemoveSponsoredTilesPatch.kt     GX: preloadedTopSites JSON
└── shared/signature/SpoofAppSignaturePatch.kt  all: original-cert spoof (w/ extension)
patches/src/main/resources/extensions/extension.mpe   raw-dex extension bundled in the .mpp
extensions/extension/src/.../SignatureHookApp.kt      runtime hook source (Kotlin, no stdlib)
tools/
├── build_extension.sh                  builds+audits extension.mpe (real framework, no Android SDK)
├── AuditExtDex.java                    audits every android/* ref in the extension dex
├── FindStrings.java                    finds where strings live in an APK's dex (fields vs code)
├── VerifyApkSig.java                   apksig-based output signature check
├── .cache/                             downloaded build deps (gitignored)
└── verify_patches.py                   static fingerprint verification harness
patches/src/main/kotlin/util/
├── PatchListGenerator.kt               patches-list.json generator (from the template)
└── PatchTestDriver.kt                  local headless verification driver (dev only)
patches-bundle.png                      source icon shown by Morphe Manager (must sit
                                        next to patches-bundle.json in the repo root)
evidence/
├── ANALYSIS.md                         full reverse-engineering write-up
├── whitelist_97bda3c5_google_yandex_measurement.txt
└── whitelist_f66a1f2c_partner_affiliate.txt
```

## Attribution & acknowledgements

- **Built with AI**: this project — the reverse-engineering pass over the three
  Opera APKs, the patch code, fingerprints and the analysis in
  [`evidence/`](evidence/ANALYSIS.md) — was produced by the **Z.ai autonomous
  coding agent**, powered by the **GLM** large language model from Z.ai, working
  from a user brief (find Opera's built-in ads and paid "Acceptable Ads"
  whitelists, and write Morphe patches against them). All findings were verified
  mechanically against the real APKs; see [`tools/verify_patches.py`](tools/verify_patches.py)
  for the verification harness.
- **[Morphe](https://morphe.software/) / [MorpheApp](https://github.com/MorpheApp)** —
  the patcher framework, the patches Gradle plugin, Morphe Manager / Morphe
  Desktop, and the [`morphe-patches-template`](https://github.com/MorpheApp/morphe-patches-template)
  this repo's build layout is based on (including `util/PatchListGenerator.kt`).
- **[rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches)** —
  community patch collection that served as the initial structural reference,
  and whose `shared/signature` patches (GPL-3.0, from jkennethcarino/adobo,
  originally [ApkSignatureKillerEx](https://github.com/L-JINBIN/ApkSignatureKillerEx))
  were ported to Kotlin for the *Spoof app signature* extension used here.
- **[kveld9/kveld-morphe-patches](https://github.com/kveld9/kveld-morphe-patches)** —
  the v1.2.3 call-site redirect engine in `SpoofAppSignaturePatch.kt` is a
  port of their universal *Spoof signature* patch (GPLv3 with Morphe
  Section 7 terms, MorpheApp/morphe-patches PR #2470 lineage). Their
  offset-validated native host blocking and "fail loudly on drift" patch
  discipline also informed the code review for this release.
- **Tooling**: [Apktool](https://apktool.org/) (resources/smali),
  [JADX](https://github.com/skylot/jadx) (decompilation), dexlib2/smali
  (bytecode rewriting), plus Opera's own filter-list format (OFA compiled lists).
- **Opera**, of course, for the browser being patched.

## License

[AGPL-3.0](LICENSE) — the repository license. The patch sources are laid out to
be drop-in compatible with the upstream [morphe-patches](https://github.com/rushiranpise/morphe-patches)
project.
