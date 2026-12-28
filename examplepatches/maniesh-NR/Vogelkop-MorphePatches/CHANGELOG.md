# Changelog

All notable changes to the Vogelkop Morphe patches (Opera / Opera Beta /
Opera GX) are documented here. Versions follow the tags in this repository;
each tag matches a GitHub release carrying the compiled `patches-<version>.mpp`
bundle.

## v1.7.0 candidate (unreleased)

- Check Manager exports for missing or altered Beta engines, wrong ABI flags, compression, alignment and device requirements. Read the result as text or JSON.
- Compare standalone APKs with recorded stock snapshots and review default and optional patch selections separately.
- Guard unsupported Beta startup rewrites even when Manager overrides compatibility. Scan live analytics string instructions to avoid the Android Manager lookup failure. Two Android 10 Manager exports completed 13 selections with all 88 endpoint rewrites.
- Report patch progress at INFO level. Keep errors and the missing signature-call-site warning visible.
- Preserve the 28 catalog entries, version targets and defaults from v1.6.1. See the [candidate test report](docs/v1.7.0-testing.md).

## v1.6.1 — Beta startup safety and Morphe Manager compatibility

**Signing key change:** The v1.6.0 recovery passphrase was unavailable. This release uses a new Ed25519 signing key. Verify the following public key before trusting the update in Morphe:

`e2W/fxtk6DY6cMFuu/UVLreaphn2BImP8ZKsXw8+n9g=`

- Restrict unsafe startup-error suppression on Opera Beta 105.
- Document Morphe Manager 2.12.0 split/ABI handling and the workaround: disable native library stripping when patching Beta 105.
- Added regression coverage for the reported four options and default/all-option patching.
- Codespaces: 52 Python regressions, 8 JVM manifest assertions, 8 stock-base cases and Manager host test matrix passed. Android DEX build and new-key signature verified.

**Remaining limitations:** Real ARM-device startup, navigation and on-device Manager integration are not verified. This is not a fix for Manager’s post-patching ABI stripping behavior. See [testing notes](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.6.1/docs/v1.6.1-testing.md) and [PR #15](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/15).

## v1.6.0 — Opera compatibility and offline filter profiles

**Beta 105.1.5290.91889 warning.** A v1.5.0 phone test reported Morphe failures with live scores, first-use ad blocking, VPN Pro banners and local appearance, followed by a purple startup screen with those options off. This release does not establish a fix. All 16 base APK checks passed in Codespaces across both versions. Manager split handling and Android startup remain unverified.

**The signing key changed.** Verify the Ed25519 public key before trusting this update in Morphe. The previous signing recovery file was unavailable.

`IV/U4f0Wdpbg2Shpl5A66qSlklBAV01b5/Wqu729iv0=`

- Audit standalone Opera APKs against pinned targets before patching.
- Preview and build named offline OFA filter profiles with digest checks.
- Restrict Ignore browser boot failures to the tested Stable 103 and Beta 104 versions. Add two limited Mini 99.9 targets. External downloads remain Stable-only.

[Checks and Beta troubleshooting](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.6.0/docs/v1.6.0-testing.md) · [PR #13](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/13)

## v1.5.0 — 1DM routing and offline filter tools

**Signing key changed since v1.4.1.** Before accepting the update, compare the new Ed25519 public key in Morphe with `jFPhZjkDjMHsuKoiLb1fJagLsAIXo5L+/Pqr8/zL6FE=`. The previous recovery file was unavailable.

- The optional Stable download patch now opens 1DM Downloader directly. Complete 1DM setup first. If its Downloader alias is missing, the patch retries once within 1DM.
- Prepare up to eight trusted, compiled OFA v2 lists as a local overlay. The tool rejects empty and duplicate lists.
- Compare new stock APKs against saved Stable, Mini and GX reports. All 28 catalog entries retain their existing targets and defaults.

### Testing and limits

The Android 16 test captured outgoing intents. Fresh real-client transfers, native ARM Stable and Beta navigation, Mini live browsing and on-device filter behavior remain unverified. ADM support is inferred. External downloads remain experimental and Stable-only.

[Setup and test details](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.5.0/docs/v1.5.0-testing.md) · [PR #12](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/12)

## v1.4.1 — Correct Opera patch compatibility

Ten optional patches now target only the builds whose settings, interface or filter catalog they use. These are Stable 105.1.5290.92006 (APK) and Beta 105.1.5290.91889 (APKM). Older and unknown versions no longer offer those ten options. The remaining 18 entries and all defaults are unchanged.

- Includes the [catalog audit and regression checks](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/11) and an interactive 1DM transfer verifier.
- Use a clean stock input. External downloads remain opt-in and limited to the two listed Stable APK builds.
- The signing key is unchanged from v1.4.0. Verify the public key and checksums before installing.

### Test coverage

The build and catalog comparison passed. Earlier tests verified two transfers through 1DM using the production extension in a test activity. Direct Stable-to-1DM, a fresh native ARM64 Beta restart and Mini live connectivity remain unverified. ADM compatibility is inferred only. See the [compatibility matrix](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.4.1/docs/compatibility-status.md).

## v1.4.0 — Opera family compatibility and external downloads

- Adds the merged Opera Stable, Beta, Mini and GX compatibility and privacy changes from [#8](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/8).
- Adds the opt-in external download manager for supported Stable builds from [#10](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/10). Choose ADM or 1DM per origin and confirm each download. Public direct links only. No cookies or login headers are sent.
- 28 catalog entries. Repatch clean stock APKs.

### Verification and limitations

- All combined host checks and the byte-for-byte DEX comparison passed.
- Stable and GX passed prior Android 15 navigation and restart checks. Mini 99.8 passed a local navigation and restart check on Android 11 in Codespaces.
- Beta 105.1 previously rendered HTTPS on native ARM Android 15. All 47 splits installed in Codespaces, but the x86 host blocked a fresh ARM restart.
- Android 16 Stable 103 and 105 previously passed local save, controlled handoff and reset checks. In Codespaces the exact production download DEX handed two ZIPs to real 1DM 21.0; both files contained the expected payload, with no duplicates. Direct Stable-to-1DM tests were blocked by native startup/architecture issues. ADM compatibility is inferred only. Select 1DM in Android's chooser, complete client setup first.
- See the [compatibility matrix](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/main/docs/compatibility-status.md) and [download manager guide](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/main/docs/external-download-manager.md).

### Signing key rotation

This release uses a newly rotated public verification key. Existing users may see a new trust prompt. Compare the key with the release's `morphe-signing.pub` and verify `SHA256SUMS.txt` before accepting.

`dmqEQwfRQ5SFBWOwtf6e9GlWEyuP8btMyp/LJ1aG+yU=`

Only patch bundles, their sources, Javadoc, public key and checksums are published. No stock or patched APKs or private signing material are included.

## v1.3.1 — Android 16 startup hotfix

Fixes #4. The signature hook can now be subclassed by OperaApplication. On Android 16, Opera Stable 103.3.5234.91185 reached the welcome screen and remained in the foreground for 35 seconds with all nine applicable patches. This checks startup only. Repatch a clean Opera APK.

**Signing key changed.** The previous private key was exposed in a public release asset and has been retired. Do not trust the old key. Compare the new public key below with morphe-signing.pub in this release before accepting a new trust prompt.

`Zt0YuX3jzROhOoZXz63lS+Fb0BUxVwTezuH2hk+8Bgs=`

## v1.3.0 (2026-11-09)

### Hardened startup diagnostics — the self-reporting probe

After the Test A incident (empty 0-byte `vogelkop-diag.log`, no breadcrumbs),
the diagnostics extension was rebuilt so it can no longer lose the trail:

- **Logcat mirror**: every breadcrumb is mirrored to logcat (`VogelkopDiag`
  tag) *before* it is written to the file — `adb logcat -d VogelkopDiag:* *:S`
  recovers the trail even when the file is never created.
- **Unbuffered, fsync'ed writes**: `FileOutputStream` + `fd.sync()` on every
  line — a native `abort()` can no longer swallow the tail of the log.
- **500 ms heartbeat** thread bounds the exact moment of a silent kill
  (e.g. the ~5 s engine death observed on Test A).
- **Launcher-activity injection** (`activityStart`) gives a second,
  independent injection point proving the extension dex loaded even if the
  Application hooks were absent.
- **onCreate(Bundle) register fix**: the first attempt registered the
  activity hook with a `Bundle` parameter — an instant `VerifyError` —
  caught by self-review before delivery; the register is now 0-arg against
  the 0-param `onCreate` (registerCount-1-paramCount).
- The crash handler mirrors the full stack to logcat as well as the file,
  and re-chains itself ahead of Opera's breakpad handler at several
  injection points.

No other patch logic changed vs v1.2.6 (patch classes byte-identical except
*Startup diagnostics*). Same durable signing key (`FtCmZgVC…`) — updates
from v1.2.6 flow without any trust prompt.

Note: the v1.3.0 artifacts were originally built 2026-11-09 but lost with
the sandbox wipe before the release was cut; this release is the faithful
rebuild from the committed sources (see STATE.md §9).

## v1.2.6 (2026-11-09)

### Durable signing key + cross-session continuity

No patch-logic changes — the patch classes are byte-identical to v1.2.5.
This release exists to fix the process problem that has been hurting
updates:

- **One permanent signing key.** Every previous private key (v1.1.x
  through v1.2.5) was lost with a recycled build sandbox, forcing a key
  rotation at v1.2.0, v1.2.4 and v1.2.5 — and every rotation made Morphe
  Manager refuse the update for already-installed sources (Manager pins
  the signer on first install). From v1.2.6 on, the key is stored durably
  (see the `sandbox-storage` release asset `morphe-signing.key`) and will
  never rotate again. **Updating from v1.2.3/1.2.4/1.2.5 shows a one-time
  "new signing key" confirmation in Manager — tap Trust; that is the
  pinned-key change, not an attack.**
- **Repo as durable state.** `STATE.md` at the repo root now carries the
  full investigation memory (crash bisection status, the
  welcome-init-failure analysis, build-from-fresh-sandbox instructions),
  and the big binaries (unpatched .apkm inputs, diagnostic builds,
  keystores) live as `sandbox-storage` release assets so hourly sandbox
  wipes stop losing work.

Verification: bundle signature (MorpheSig1, Ed25519) verified against
`morphe-signing.pub`; end-to-end re-applied to Opera GX 3.3.18 and Opera
Beta 104.0.5262 .apkm inputs with Morphe Desktop — all patches apply
(GX: 5 patches; Beta: 10 patches).

## v1.2.5 (2026-11-08)

### Modded-APK cross-analysis: permission hygiene + wider endpoint net

Two community modded Opera builds (vadj's Opera 103.3.5234.91185 mod and
ANiK555's Opera Mini mod, both from mobilism) were downloaded, decompiled and
diffed against the original APKs to harvest techniques for this bundle.

- **New patch: *Remove ad & tracking permissions*** (default on, all four
  supported packages). Deletes ad-profiling/tracking entries from
  AndroidManifest.xml: Google Privacy Sandbox
  `ACCESS_ADSERVICES_AD_ID`/`_ATTRIBUTION`/`_TOPICS`, the Google Advertising
  ID (`com.google.android.gms.permission.AD_ID`), Play install-referrer
  attribution (`BIND_GET_INSTALL_REFERRER_SERVICE`),
  `android.permission.READ_BASIC_PHONE_STATE` and the Huawei AppGallery
  telemetry shim — remove-if-present semantics (5 entries on stable/beta,
  4 on GX), plus the `android.adservices.AD_SERVICES_CONFIG` manifest
  property when a future build declares one. The permission list mirrors the
  one the ANiK555 Opera Mini mod strips from its manifest (the only part of
  that build that is statically readable — its dexes are DexProtector-protected
  and its own native lib `libANiK555.so` is injected). Apps must already
  tolerate every runtime permission being denied, so nothing user-visible
  can break.
- **Disable analytics & tracking: endpoint list extended** from 81 to 93
  constants on stable/beta (12 on GX, up from 8): the Pangle/TikTok ad
  pipeline (`*.pangle.io`, `api16-access-ttp-b.tiktokpangle-b.us`,
  `lf-static.tiktokpangle-cdn-us.com`, `sf16-static.i18n-pglstatp.com`,
  `analytics.tiktok.com/i18n/pixel`), the Liftoff/Vungle pipeline
  (`logs./events./adx./config.ads.vungle.com`), AppsFlyer including its
  Privacy-Sandbox trigger (`privacy-sandbox.appsflyersdk.com`) — all hosts
  enumerated from the string-pool diff of vadj's mod, which deleted the
  whole Pangle SDK (3,731 `com.bytedance.*` classes + its IAB OMOID consent
  stack) — and Google's crash telemetry (`*.crashlytics.com`, present on GX).
  `www.`/`ssl.`/`app.`/`api2.`/`register.` subdomain spellings were
  consolidated into bare-domain CONTAINS matches. The host rewrites verified
  in the patched output dex: every reachable ad/measurement call site now
  points at `0.0.0.0`.
- **Validation of our existing approach**: vadj's mod does not delete the
  Opera mediation loader either — it only excludes `split_pangle_ads` from
  its merge and lets the loader fall back to the no-op ads provider, which
  is precisely the safety argument documented for *Disable ad modules*
  since v1.0.0. His only other change is a self-promotion dialog
  (`com.ap.va.abror`), not adopted.
- Full E2E re-run on real APKs: all patches pass on Opera stable
  103.3.5234.91185 (base + merged), Opera Beta 104.0.5262.91143 (base) and
  Opera GX 3.3.18 (base).

### Signing key rotated again

The sandbox holding the v1.2.4 private key was recycled between sessions;
the key was regenerated and `morphe-signing.pub` updated (same procedure as
the v1.1.2 and v1.2.4 rotations — the bundle signature is self-contained, so
Manager verification is unaffected).

## v1.2.4 (2026-11-08)

### Startup diagnostics — the app now reports its own crashes

The instant crash-on-open reported for v1.2.0–v1.2.3 patched builds persisted
through three signature-spoof rewrites, because the only available evidence
was "it crashes when I open it" — no device stack trace was ever captured.
v1.2.4 removes that dependency on `adb logcat`:

- **New patch: *Startup diagnostics*** (default on, all four supported
  packages). It merges its own extension dex (`extensions/diag.mpe`, class
  `app.template.extension.diag.StartupDiag`) and instruments **every
  `Application` subclass** of the target app at three register-neutral
  injection points (existing registers are only ever read, never written):
  the start of every `attachBaseContext(Context)` (which runs before
  ContentProviders and `Application.onCreate`), the start of every
  `onCreate()`, and before every `return-void` in every `onCreate()`.
- **Any uncaught exception is self-reported.** An uncaught-exception handler
  is installed at `attachBaseContext` — early enough to capture provider and
  pre-onCreate crashes — and writes the full stack trace, thread, process
  name and timestamp to
  `Android/data/<package>/files/vogelkop-diag.log`, a file any file manager
  can open without permissions or root. The handler **chains to the previous
  default handler** (Opera's breakpad wiring) so Opera's own crash flow is
  preserved, and re-asserts itself at every injection point because Opera
  swaps the handler during `onCreate`. Every entry point is wrapped in
  `try/Throwable` — a diagnostic layer must never be the crash.
- **Startup breadcrumbs.** The log records each stage
  (`attach-base-context`, `app-onCreate entered/completed`), the device
  model, Android/SDK version, app version, and - decisively for this
  project - **which signing certificate the app currently sees for itself**
  (Opera's vendor certificate proves the spoof engaged at runtime; the Morphe
  key means it did not) and **the spoof hook's own install state**.
- The hook extension exposes its install result as a public static field
  (`SignatureHookApp.installState`: `ok(creator-proxy)` /
  `ok(no-creator-proxy)` / `failed:<throwable-class>`), read reflectively by
  the diagnostics so they work with the spoof disabled too. Because the
  diagnostics are independent of *Spoof app signature* (separate extension
  dex, separate patch), a no-spoof build still self-reports.

### What v1.2.4 ruled out (local end-to-end reproduction)

The whole patching pipeline was reproduced locally for the first time —
official `Opera_103_3_5234_91185_Generic_Opera_arm8_LZMA.apk` (sha256
verified) patched with Morphe Desktop CLI v2.1.1 and the v1.2.3 bundle — and
the output was audited byte-by-byte. All of the following check out, so
these are **not** the crash cause:

- all 135 redirected call sites match the merged helper descriptors exactly,
  with matching register counts; no un-redirected `getPackageInfo` /
  `SigningInfo` reads remain in app code;
- the extension dex is merged exactly once, placeholders rewritten, no
  duplicate classes across the 9 dex files; every dex passes D8's strict
  parser; the re-parented hierarchy is correct;
- all native libraries stay byte-identical and STORED (including the
  156 MB arm64 engine); `AndroidManifest.xml` is semantically identical
  (only line-number metadata differs);
- the rebuilt `resources.arsc` contains the exact same entries as the
  original (config chunks reordered, entries identical) and parses in
  aapt2/libandroidfw semantics.

### Signing key rotated

The bundle signing key was rotated (the previous private key was lost with a
recycled build environment). `morphe-signing.pub` now contains the new public
key; bundle verification is unchanged - each release simply carries a
signature made by the new key, exactly as in the v1.1.2 rotation. The key
file is not committed; `MORPHE_SIGNING_KEY` (or a local `morphe-signing.key`)
signs release builds.

## v1.2.3 (2026-11-08)

### Spoof app signature — two-layer redesign (community-informed)

A code review against five community patch collections
([MorpheApp](https://github.com/MorpheApp/morphe-patches),
[rushiranpise](https://github.com/rushiranpise/morphe-patches),
[hxreborn](https://github.com/hxreborn/morphe-patches),
[kveld9](https://github.com/kveld9/kveld-morphe-patches),
[heval99](https://github.com/heval99/Heval-Morphe-Patches)) prompted a
redesign of the signature spoof along the lines of the proven Morphe
universal *Spoof signature* pattern (ported from
kveld9/morphe-patches, MorpheApp PR #2470 lineage):

- **New primary layer — call-site redirects.** Every
  `PackageManager.getPackageInfo(...)`,
  `PackageManager.hasSigningCertificate(...)`,
  `SigningInfo.getApkContentsSigners()`,
  `SigningInfo.getSigningCertificateHistory()` and
  `SigningInfo.hasMultipleSigners()` call site in the app's own bytecode is
  rewritten to a bundled static helper that swaps in the original Opera
  certificate. Deterministic, reflection-free, no hidden APIs, no final-field
  writes; the spoof no longer depends on the fragile `PackageInfo.CREATOR`
  swap. `invoke-virtual/range` call sites are rewritten to
  `invoke-static/range` (never skipped); only non-range sites using registers
  above v15 are skipped and reported in the patch log.
- **Hardened secondary layer — CREATOR parcel proxy.** The proxy body is
  wrapped so any throwable during rewriting returns the untouched parcel
  instead of crashing the unmarshalling binder thread.
- **Race fix.** Parcel's global creator caches (`mCreators`,
  `sPairedCreators`) are no longer `clear()`-ed wholesale (a racy, wide-window
  operation inherited from ApkSignatureKillerEx); only the cached
  `android.content.pm.PackageInfo` creator entries are evicted, via a
  collect-then-remove reflection pass.
- The placeholder fingerprint accepts both compiled shapes of the rewritten
  companion initializer (outer `<clinit>` or Companion constructor).

### Fixes & hardening

- `IgnoreBrowserBootFailuresPatch`, `HideBrokenInstallationDialogPatch`,
  `DisableAdModulesPatch`, `RemoveSponsoredSpeedDialPatch`,
  `DisableAnalyticsPatch` and the GX tile patch are unchanged; they were
  re-audited against the community patterns (offset-validated native
  rewrites, fail-loudly fingerprint drift, hook-count logging) and already
  follow them.

### Documentation

- New README section: *Do Brave Shields or uBlock Origin replace the built-in
  ad blocker?* — the researched answer for the three Android variants
  (engines not installable on Android; uBlock/AdGuard lists selectable in
  Opera's built-in blocker since Opera for Android 86; what filter lists
  cannot reach and these patches cover). Recommendation: patched Opera +
  built-in blocker on **Enhanced** mode.
- Attribution extended to kveld9/morphe-patches for the redirect-engine port.

## v1.2.2 (2026-11-08)

- Fix the v1.2.1 immediate crash-on-open: `PackageInfo.CREATOR` is
  `public static final`, and ART rejects `Field.set()` on final fields. The
  hook now requests hidden-API exemptions first, clears the FINAL bit via the
  hidden `Field#accessFlags` field, falls back to a `sun.misc.Unsafe` static
  write, then a plain set — and nothing can escape the static initializer
  (any failure is caught and logged, leaving a working app).

## v1.2.1 (2026-11-07)

- Fix the v1.2.0 startup crash: the extension was compiled against
  hand-written framework stubs with wrong shapes (`Base64` object vs class,
  Kotlin property calls on public fields). The extension is now compiled
  against the real Android framework (Robolectric android-all) and every
  `android/*` reference in the built dex is mechanically audited
  (`tools/AuditExtDex.java`) — the build fails if any reference would not
  resolve on a device.
- New patch: **Disable analytics & tracking** — rewrites third-party
  ad/measurement endpoint constants (Firebase Analytics collector, Google
  Ads/Doubleclick/IMA, Leanplum) to a dead host, in code and in static field
  initial values. Firebase infrastructure features depend on (push, feature
  flags, GX's filter list) is deliberately untouched.
- Patch-count reporting switched to `!=` so a version drift fails loudly.

## v1.2.0 (2026-11-06)

- Fix the welcome-splash hang: **Ignore browser boot failures** converts
  MainLibraryBoot failure announcements into success notifications so a
  failed engine boot can no longer deadlock the welcome flow (the dialog it
  used to call is a no-op since v1.1.0).
- Rename the bundle to "Vogelkop patches", embed the project logo.

## v1.1.2 (2026-11-06)

- Rename bundle to "Vogelkop Morphe Patches", rotate the bundle signing key.

## v1.1.1 (2026-11-05)

- Ship `classes.dex` inside the bundle JAR (D8, min API 26) plus the Ed25519
  bundle signature — fixes Morphe Manager showing 0 patches.
- SHA256SUMS now hashes the dex+signed bundle, not the jar-wiped artifact.

## v1.1.0 (2026-11-05)

- New patch: **Hide broken installation dialog** (crash-recovery nag and
  broken-installation flag).
- Memory: string patches scan the patcher's prebuilt string index and only
  materialize matched classes — peak patching RSS drops from 1.1–1.5 GB to
  ~333 MB on the 147 MB Beta base APK.

## v1.0.0 (2026-11-04)

- Initial bundle: **Disable ad modules** (Pangle/Mintegral/Liftoff),
  **Remove sponsored Speed Dial** (stable/beta SQL, GX JSON), **Disable
  Acceptable Ads whitelist** (pure-allowlist compiled lists replaced with an
  empty list), **Spoof app signature** (CREATOR proxy extension, ported from
  rushiranpise/morphe-patches).
