# Maintainer guide: updating patches and building releases

This document is for maintaining the patch bundle. End-user instructions live in
[README.md](README.md). The bundle supports multiple apps (Child Growth Tracker,
TuneIn Radio, Unolingo); each app has its own package under
`patches/src/main/kotlin/io/github/slyakotdev/patches/<app>/` and its own
supported-version file in `scripts/` (see `scripts/check_app_update.py`).

## 0. One-time GitLab setup

Releases and update notifications are automated by `.gitlab-ci.yml`. In the GitLab project:

1. Create a **personal access token** (project access tokens require Premium; on Free use a
   personal one): avatar → **Preferences → Access tokens → Add new token**
   (or open `https://gitlab.com/-/user_settings/personal_access_tokens`), name it
   `slyakot-patches-ci`, scopes `api` and `write_repository`, with an expiry date you will
   remember to renew. Copy the token.
2. Store it as the project **CI/CD variable** `GITLAB_TOKEN`
   (`https://gitlab.com/slyakot/slyakot-patches/-/settings/ci_cd` → **Variables**):
   key `GITLAB_TOKEN`, value the token, type **Variable**, flags **Masked**
   (only **Protected** if both `main` and `dev` are protected branches), environment `*`.
   If a `GITLAB_TOKEN` variable already exists, **edit** it and replace the value —
   adding a second variable with the same key is not allowed. An expired value fails
   the `release` job (`EINVALIDGLTOKEN`) and the `backmerge_main_to_dev` job
   (HTTP Basic access denied), and silently disables issue creation in the update
   checker. The release job uses the token to push release commits and publish
   releases; the update check uses it to open issues.
3. Add the **daily schedule**: **Build → Pipeline schedules → New schedule**
   (`https://gitlab.com/slyakot/slyakot-patches/-/pipeline_schedules`), description
   `Check for app updates`, interval pattern `17 13 * * *` (UTC), target branch `main`,
   **Active** checked. (This schedule already exists in the project; recreate it only
   if it was deleted.) Press **Run** (▶) once to verify the check opens no issue
   while all supported versions are current.

## 1. Get notified about app updates

A scheduled GitLab pipeline (`.gitlab-ci.yml`, job `check_app_update`) runs daily.
`scripts/check_app_update.py` checks every app in its `APPS` list on Google Play
(primary), RuStore (where listed) and APKPure, and compares the result with that
app's supported-version file:

- Child Growth Tracker: `scripts/latest-app-version.txt`
- Unolingo: `scripts/latest-unolingo-version.txt`

When a store reports a different version, it opens (or reuses) a GitLab issue per
app titled `App update available: <app> <version>`, which notifies by email and
in the To-Do list.

To run the check locally without creating issues:

```bash
python3 scripts/check_app_update.py --dry-run
```

## 2. Building the patch bundle

Prerequisites: JDK 21 and Android SDK (`ANDROID_HOME` with `platforms;android-35`
and `build-tools;35.0.0`, required to compile the `extensions/extension` module).
`scripts/setup-dev-env.sh` installs both, plus apktool, jadx, Morphe Desktop and
`glab`, into `~/.local/share/android-tools` and puts them on `PATH` (see AGENTS.md).

```bash
./gradlew clean buildAndroid
```

The bundle is written to `patches/build/libs/patches-<version>.mpp` (the version
comes from `gradle.properties`). It contains a D8-compiled `classes.dex` alongside
the JVM classes (required for Morphe Manager on Android) plus the compiled
`extensions/extension.mpe` runtime helper. Verify both with:

```bash
jar tf patches/build/libs/patches-*.mpp | grep -E 'classes\.dex|extension\.mpe'
```

> **Build order matters:** `buildAndroid` must be the last Gradle task before copying
> the `.mpp`. `./gradlew generatePatchesList` depends on `jar` and overwrites the
> `.mpp` with the JVM-only jar (no `classes.dex`), which Morphe Desktop accepts but
> Morphe Manager rejects with "no patches Morphe can load". If you run
> `generatePatchesList`, run `./gradlew buildAndroid` again afterwards.

## 3. Adding a new app

1. Create a package per app under
   `patches/src/main/kotlin/io/github/slyakotdev/patches/<app>/`, following the
   existing apps:
   - `shared/Constants.kt` — the `Compatibility` declaration (name, package,
     `ApkFileType`, app icon colour, supported `AppTarget` versions).
   - `pro/Fingerprints.kt` — fingerprints locating the methods to patch.
   - `pro/<Something>Patch.kt` — the user-facing patch (`name`, `description`,
     `default = true`, `compatibleWith(...)`, bytecode changes in `execute { }`).
   - `misc/` — internal patches (e.g. the PairIP bypass) that user-facing patches
     `dependsOn`.
2. Add the app to `APPS` in `scripts/check_app_update.py` with its own
   supported-version file `scripts/latest-<app>-version.txt`, listing only the
   stores that actually carry it (e.g. Unolingo has no RuStore listing).
3. Build the bundle (section 2) and test by applying the patch with Morphe Desktop
   to the supported app version; confirm the patched DEX and APK signature.
4. Regenerate the patch list and documentation (section 5) so the README/PATCHES
   tables include the new app.

## 4. Updating the patches for a new app release

### 4.1 Get the new original APK

Use the arm64-v8a split bundle for modern phones. Candidate sources:

- Google Play (the app's own listing)
- APKMirror `.apkm` bundles
- APKPure `.xapk` files (or `.apk+` bundles, which need repacking into `.xapk`)
- Uptodown / RuStore (when they have the new version)

Never use the Aptoide "Download with Aptoide" button: it serves the Aptoide installer APK instead
of the app.

Before patching, verify the package/version and signing certificate against the
previous supported release:

```bash
BT=/path/to/android-build-tools
$BT/aapt2 dump badging new-bundle.apk | head -3
$BT/apksigner verify --print-certs new-bundle.apk
```

Known original signing certificates:

- Child Growth Tracker (`com.abqappsource.childgrowthtracker`):
  SHA-1 `6052f40276dbf50187aa2413e01bdabc5cad43a4`
  (`CN=Tyler Voskuilen, O=ABQ App Source`).

Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm`. A `.apk+` bundle is a zip containing
`base.apk`, `split_config.*.apk`, `icon.png` and `apk+.json`; repack it as an `.xapk` by adding a
`manifest.json` (see the existing `ChildGrowthTracker_A.2026.11.12_arm64_v8a.xapk` in `dist/` as
a template) and renaming the split files to `config.<qualifier>.apk`.

### 4.2 Check and update the patches, per app

Decompile the new APK with jadx and/or apktool, then check the references each app's
patches depend on:

- **Child Growth Tracker** `A.2026.11.12` / `A.2026.11.07` (R8-obfuscated, so names can change):
  - **PairIP bypass**: `com.pairip.licensecheck.LicenseClient.checkLicense(Context)` — not obfuscated, usually unchanged.
  - **EntitlementState**: located via the exact string prefix `EntitlementState(hasAdFree=`; the four-boolean constructor (`<init>(ZZZZ)V`) must still exist.
  - **DataStore purchase flags**: `Lmu4;->u:Liu4;` (ad-free), `v` (premium), `z` (premium+), `w`/`x` (local/all purchase sets), `A` (unlimited).
  - **Preference reader**: `PreferenceValueReaderFingerprint` should match `xq.c(La44;Liu4;)Ljava/lang/Object;` (parameter types + calls to `La44.c`, `Lui2.invoke`, `Lf56.getValue`).
  - **Upgrade catalog loader**: `Lqn6;->invoke` — first `sget-object` of `Lvz5;->M:Lf56;` marks the catalog header, and `iget-object ... Lqn6;->f:Lsi2;` marks the footer start. The injected `a0` uses the original outer group key `-0x62b57b19`.
  - **Credential Manager**: `CredentialManagerGoogleIdFingerprint` matches `d71.onGetCredential` (string `com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` followed by `setIsSystemProviderRequired`).
  - **MicroG**: exact GMS strings in `microg/MicroGStrings.kt`; `TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` is redirected to `app.revanced...`, while `TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL` and the AIDL descriptor must stay unchanged.
  - **True black OLED**: dark Material3 `ColorScheme` (`yr0`) built in `rr.<clinit>` (surface/background argument registers), the dark `ThemedAppColors` (`vd6`) built as `ur0.x0` for the top/bottom bars, and the dark splash color in `res/values-night-v31/styles.xml`. The patch asserts the constructor register counts (97 for `ColorScheme`, 19 for `ThemedAppColors`) so mismatches fail loudly after an app update.
- **TuneIn** `40.0` only (R8-obfuscated):
  - **Unlock Premium**: `Lft/K;->isSubscribed()Z` (forced true), `Lft/K;->canSubscribe(...)` (forced false), `UpsellForwardActivity` / `UpsellWebViewActivity` (finish immediately), compact prompt banner collapse (`Lys/f;->onBind` + `row_view_model_compact_prompt_cell.xml`), browse/feed premium section filters (`LRr/b;->toUiData`, `LUo/c;->updateVisibleItems`), server-side `is_preroll` stripping (`LUj/p$a;->onResponseSuccess`, `LBk/b;->a`/`b`, `Lkk/b;->createPlaylist`/`createBumperPlaylist`), and broadcaster SSAI User-Agent override (`LG3/b;->open` → `StreamRequestHelper.resolveUserAgent`).
  - **True black OLED**: `tunein/theme/TrueBlackOledPatch.kt` (colors/styles resources).
  - **Station home shortcuts**: `LUs/D;->showPopup` and `onMenuItemClick` → `StationShortcutHelper.pinShortcut` (`extensions/extension`).
  - **Skip walls & prompts**: `RegWallActivity.onCreate`, `Lft/s;->inAppUpdatesEnabled`, `Lct/d;` ratings gates, `SplashScreenFragment.startAnimation`, `LCk/b;->isAutoPlayEnabled` (reads `player.autoplay.flow.setting` with default `true`), `Lnt/n;->onChanged` + `LDq/l;->access$displayUi` + `LDq/k;->invoke` (card-less background autoplay).
  - **Block telemetry & tracking**: TuneIn event bus (`Lip/f;`, `Lwp/a;`, `Lzp/e;`), local metrics (`Ldp/g;`, `Lnp/a;`, `Lnp/e;`), legacy/listening/stream/attribution reporters (`Ltunein/analytics/c;`, `Lyk/A;`, `WorkManagerListeningReporter`, `Lyk/x$c;`, `DurableAttributionReporter`), third-party SDKs (Comscore `Lhp/a;`, `CrashReporter` `Ltunein/analytics/b$a;`, Braze `Ldp/k;`/`Lkj/b;`/`Llj/b;`/`BrazeConsentPropertyWorker`, Branch `LVs/c;`/`Ljj/d;`, Lotame `LXo/e;`, AdSwizz `LDp/b;`, Amazon APS `LDi/d;`, AppLovin MAX `LHi/b;`, GAM `Lzi/c;`), ad-targeting IDs (`Lft/b;`, `Lck/b;` — leaving `isPassLocationEnabled()` untouched for Local Radio), plus `AndroidManifest.xml` provider disabling and Firebase/Facebook opt-out `<meta-data>`.
  - **Unlock developer settings**: `DeveloperSettings.getEnableDevPrefs()` (`Lft/o;`) forced true so `Lrt/s;->onCreatePreferences` loads `dev_preferences.xml` without changing `isDev()`.
  - Newer versions (41+) are deliberately not targeted: their native `libpairipcore.so` PairIP check prevents re-signed builds from starting at all — see README.md. Do not add them back without a working native-level approach.
- **Unolingo** `1.9.8` (not obfuscated): `UnolingoDatabase.onCreate(SQLiteDatabase)`
  (seed strings `CREATE TABLE levels/puzzles/...`, `loadStoreTables` calls) and
  the `purchased` flag handling in `UnolingoProvider.onCreate()Z`.

Steps:

1. Add the new `AppTarget(version = "...")` in that app's `shared/Constants.kt`.
2. If fingerprints fail, find the renamed class/method in the new DEX and update the fingerprint or reference. Prefer fingerprints and string matches over hardcoded obfuscated names.
3. Test as a **clone** first and check the patched app's behaviour (paid features,
   ads, sign-in where applicable) on a real device when possible.
4. Regenerate the patch list and docs (section 5), rebuild the bundle last
   (section 2), and update that app's `scripts/latest-*-version.txt` supported
   version. The release pipeline bumps the bundle version on release.

## 5. Regenerating the patch list and documentation

```bash
./gradlew generatePatchesList
python3 scripts/generate_patches_readme.py slyakot/slyakot-patches main patches-list.json README.md
./gradlew buildAndroid   # restore the D8 .mpp after generatePatchesList (see section 2)
```

This rewrites `patches-list.json`, the generated patches table in `README.md`
(between the `PATCHES_START`/`PATCHES_END` markers), and `PATCHES.md`. The release
pipeline re-runs the same steps on release, so do not hand-edit the generated
table in `README.md` or `PATCHES.md`. (Locally, `patches-list.json` keeps the
current `gradle.properties` version; the release pipeline bumps it.)

## 6. Project layout

```text
extensions/extension/src/main/java/io/github/slyakotdev/extension/
└── tunein/       StationShortcutHelper.java, StreamRequestHelper.java

patches/src/main/kotlin/io/github/slyakotdev/patches/
├── childgrowthtracker/
│   ├── microg/   Fingerprints.kt, MicroGSignInPatch.kt, MicroGStrings.kt
│   ├── misc/     PairIpBypassPatch.kt (+ fingerprint)
│   ├── pro/      UnlockPaidFeaturesPatch.kt (+ fingerprints)
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt (compatibility declaration)
├── tunein/
│   ├── pro/      Fingerprints.kt, UnlockPremiumPatch.kt, StationShortcutsPatch.kt, QolPatch.kt, BlockTelemetryPatch.kt, DeveloperSettingsPatch.kt
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt
└── unolingo/
    ├── pro/      UnlockAllPuzzlesPatch.kt (+ fingerprints)
    └── shared/   Constants.kt
```

## 7. Updating the phone without losing data

Example for Child Growth Tracker; apply the same principles to the other apps.

- Keep the **same signing key** for every update. If you patch on the phone with Morphe Manager, its keystore is reused automatically. Do not switch between a Manager-signed build and a desktop-CLI-signed build without uninstalling.
- Patching the **original package** (`com.abqappsource.childgrowthtracker`) means the Play Store version must be uninstalled once before installing the patched original package. Cloud sync restores the data after sign-in.
- Future updates to the original package install directly over the previous patched build (same package + same key), keeping local data and MicroG login.
- Test a new app version as a **clone** (`.morphe`) before touching the working original-package install if you want a safety buffer.
- Keep a deduplicated CSV export before any migration or uninstall.
