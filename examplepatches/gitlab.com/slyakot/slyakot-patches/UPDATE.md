# Maintainer guide: updating patches and building releases

This document is for maintaining the patch bundle. End-user instructions live in
[README.md](README.md). The bundle supports multiple apps (CBC Gem, Child Growth Tracker, Codewords,
LogicGames, The Weather Network, TuneIn Radio, Unolingo); each app has its own package under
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
   `Check for app updates`, interval pattern `17 13 * * *` (UTC), target branch `dev`,
   **Active** checked. (This schedule already exists in the project; recreate it only
   if it was deleted.) Press **Run** (▶) once to verify the check opens no issue
   while all supported versions are current.

## 1. Get notified about app updates

A scheduled GitLab pipeline (`.gitlab-ci.yml`, job `check_app_update`) runs daily.
`scripts/check_app_update.py` checks every app in its `APPS` list on Google Play
(primary), RuStore (where listed) and APKPure, and compares the result with that
app's supported-version file:

- CBC Gem: `scripts/latest-cbcgem-version.txt`
- Child Growth Tracker: `scripts/latest-app-version.txt`
- LogicGames: `scripts/latest-logicgames-version.txt` (and `latest-logicgames2-version.txt`,
  `latest-logicgames3-version.txt`, `latest-logicgames4-version.txt`,
  `latest-logicgames5-version.txt`, `latest-parksseasons-version.txt`,
  `latest-townandcountry-version.txt` for the rest of the LogicGames family)
- Unolingo: `scripts/latest-unolingo-version.txt`
- Codewords: `scripts/latest-codewords-version.txt`
- The Weather Network: `scripts/latest-weathernetwork-version.txt`

When a store reports a different version, it opens (or reuses) a GitLab issue per
app titled `App update available: <app> <version>`.

The `check_app_update` job then **fails once on purpose**, so that GitLab emails the owner about a
failed pipeline. (The issue is opened with the owner's own token, and GitLab does not email people
about their own activity by default.) The next daily run finds the issue and passes. A job that
keeps failing means that no store could be read.

The schedule runs on `dev`, which always has the newest list of apps.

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
- LogicGames (`com.andreasabbatini.logicgamestk`):
  SHA-1 `cc20e9e74030ac7a72a9483e531e77271ddbac6b`
  (`CN=Andrea Sabbatini`).
- CBC Gem (`ca.cbc.android.cbctv`):
  SHA-1 `a5bb3d1602f847d0937aa32d409536fb5b5d7899`
  (`CN=CBC Mobile, OU=DP, O=MOT, L=Toronto, ST=ON, C=CA`).

Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm`. A `.apk+` bundle is a zip containing
`base.apk`, `split_config.*.apk`, `icon.png` and `apk+.json`; repack it as an `.xapk` by adding a
`manifest.json` (see the existing `ChildGrowthTracker_A.2026.11.12_arm64_v8a.xapk` in `dist/` as
a template) and renaming the split files to `config.<qualifier>.apk`.

### 4.2 Check and update the patches, per app

Run `scripts/triage-apk.py dist/<app>/<new-bundle>` first. It reports PairIP
indicators, ABIs (including whether an x86_64 split is available for StrawDroid),
existing supported versions, decompiled/capture artifacts, and next steps. For
PairIP-protected apps, follow [docs/pairip-patching.md](docs/pairip-patching.md)
(the capture-first recipe, troubleshooting, and anti-loop timeboxes) before editing
patch code or building device tooling. `scripts/pairip-capture.py` dumps the hidden
static Strings from the original signed app via post-launch Frida attach.

Then see which patches still apply. The script tries every patch and reports each failure with
its reason:

```bash
scripts/try-new-version.sh --build dist/<app>/<new-bundle>
```

"Applies" does not prove that a patch still works, so test the result too (`--keep patched.apk`,
then `scripts/test-on-strawdroid.sh patched.apk`). For the patches that fail, decompile the new APK
with jadx and/or apktool and check the references they depend on:

- **CBC Gem** `11.56.0.253300` (220253300, R8-obfuscated; no PairIP or Play Integrity check):
  - **How the patches find code** (`shared/AppCode.kt`): class and method names change with every
    release, but each class keeps its source file name (`.source "TierHelper.kt"`). The patches ask
    for "the one method in `TierHelper.kt` that looks like this", so most updates need no edits.
    When something moved, patching stops with `Could not locate <what> in this CBC Gem version
    (N matches in <file>)`: open that file (`rg -l '.source "<file>"' smali*`) and adjust the
    description in the patch. The names below are those of `11.56.0.253300`, for orientation only.
  - **Phone and Android TV are two builds** with the same package and version name. The version code
    tells them apart: it ends in the last part of the version name for the phone (`11.56.0.253300` =
    220253300) and is one higher for the TV (220253301). `COMPATIBILITY_CBCGEM_TV` declares the
    TV build, and Morphe reads the build from the APK and offers only its patches. The TV app has its
    own screens and player (`VideoActivityTv.kt`, `HomeFragmentTV.kt`) and no quality list;
    `isTvApp` covers differences inside a patch (see "Android TV" below).
    APKPure has only one build per version, so copy the TV build from a TV with `adb pull`
    (`dist/cbcgem/CbcGem-TV_11.56.0.253300_arm64_v8a.apks`). Run `scripts/try-new-version.sh` on both.
    Morphe Manager (2.13.0) lists a version once per source, so with two builds sharing it the
    download link drops the TV marker and leads to the phone app. Splitting the source would not
    help: Morphe's search finds no TV build of this version. Hence `BUILDS_NOTE` (shown in Expert
    mode only) and the steps in README.md.
  - **Older phone version to compare with**: `11.50.0.98246` (`dist/cbcgem/`). After changing how a
    patch finds its code, run `scripts/try-new-version.sh` on it too. 13 of the 15 patches apply;
    *Block third-party trackers* and *No nags* fail because that version does not have the
    Conductrics tests and the tip bubbles yet.
  - **Remove ads**: two edits. (a) `Lvs/a;->u` (`OttMediaContentProviderService.getAdsConfiguration`)
    returns null. It is the single builder of the client-side (IMA) and server-inserted (DAI) ad
    requests, so the original media URL plays. (b) `LJn/c;->g` (`AdDtoMapper`) returns an empty
    `VideoAd`, which drops the pause ads and the scheduled live ads that do not go through (a).
    Both are needed: (a) alone leaves pause ads, and (b) alone still builds DAI requests from the
    stream-validation parameters. Banner ad units had no screen that shows them.
  - **Unlock 1080p and CBC News Network** (`pro/UnlockPremiumPatch.kt`): two separate checks.
    1080p: `LUp/a;->d()Z` (`UserMembershipStatusServiceImpl.hasHD`) returns true; the quality list
    drops the 1080p tracks while it is false. This is decided in the app only. Premium programmes:
    `LIo/a;->b` (`TierHelper`) answers "eligible" for the PREMIUM tier; MEMBER and STANDARD keep the
    app's own checks. This removes only the app's lock. CBC's servers also check the signed claims
    token (`Ai/ClaimsJwtPayload`), which cannot be faked locally, and may answer PremiumRequired
    (error 33). To be confirmed with a signed-in free account on a phone.
  - **True black OLED**: the app is always dark, so there is no `values-night` palette.
    `grey1` (`#191919`) and every `gray1_*` opacity of it in `res/values/colors.xml` become
    black, as do the bar/panel aliases of `grey2`, `android:navigationBarColor` in
    `Base.Theme`, the `Theme.Ott.FullScreenDialog` window background (Settings), and the `grey2` page backgrounds in five layouts (`ott_show_contents`,
    `ott_show_seasons`, `ott_show_lineup_item`, `ott_category_filters`, `fragment_ott_search`).
    `grey2` itself is left alone because cards, dialogs and text fields use it. Compose screens
    have their own copy of the palette as ARGB literals in `OttColor.kt`.
    The Didomi consent page (Privacy Preferences) is a remote web page and stays grey.
  - **Hide the privacy notice** (`misc/PrivacyNoticePatch.kt`): both edits are in
    `AndroidDidomiDependency.kt`. The "SDK is ready" callback, and the app's only call of
    `Didomi.setupUI` (which shows the notice), call `setUserDisagreeToAll()` if an answer is still
    needed. Hiding the notice alone is not enough: the app treats a missing answer as "yes"
    (`ConsentRunnerValidator`). On the phone, closing the notice is what triggers the notification
    permission request.
  - **Android TV** (names of `11.56.0.253300`):
    - *Custom skip lengths*: `Lru/r;->p` (`Timeline.kt`) moves the seek bar by a fixed 15 second
      `kotlin.time.Duration` (nanoseconds x 2) times +1 or -1. The remote's rewind and fast-forward
      buttons use `SeekSteps`, whose class name is not obfuscated.
    - *Clean up the home screen*: the collector `LSp/l$d;` in `HomeFragmentTV.kt` receives the rows.
      The menu bar lies over the carousel, so without it the list gets a top margin.
    - *Patch settings*: `AccountFragmentTv.kt` builds its list of pages from a string array and
      reports a click by title, so the extra entry needs no resources. It is the first entry, so the
      selected position moves from 0 to 1 (else the page opens blank).
    - *Playback speed*: the Compose controls take the focus back from any other view, so the speed
      label cannot be a button. A `Window.Callback` wrapper opens the menu when up did not move the
      focus (`getFocusedRect` is the same before and after).
    - To test on StrawDroid: `adb shell wm size 1920x1080`, `wm density 320`, start
      `tv.tou.android.splash.views.activities.SplashScreenActivity` with `am start -n`, and use
      `input keyevent` 19 to 23. Only trailers play without signing in. Reset with `wm size reset`
      and `wm density reset`, and uninstall the TV app before installing the phone app.
  - **Block third-party trackers** (`misc/`): the start-up of Kochava (`Lcm/q$a;->b`), Google Mobile
    Ads (`Ltp/c;->a`, `InitializeMobileAdsInteractor`) and Facebook (`Ltp/d;->a`,
    `FacebookSendEvent.execute`) returns early. Without Kochava, links use their original intent. The
    Comscore provider returns the app's own `MediaTrackerNoOpImpl`. The Conductrics use cases
    (`Lxi/{a,b,c,d};->a`) return null / Unit / Unit / false; only the "add to favourites" nudge reads
    them. The three Adobe addresses in `ApplicationTrackingConfiguration` point to a closed local
    port. The manifest turns off the Facebook and Mobile Ads providers, Firebase Analytics,
    Crashlytics and Sessions, and drops the advertising ID permissions.
    **Never block**: `services.radio-canada.ca` (`profiling/v1/gem/PlaybackStatus` = watch history,
    `profiling/v1/gem/Bookmarks` = favourites) and `uie.*` (sign-in identity). CBC's own analytics
    (`dal.data.cbc.ca`, logstash), Airship and Remote Config are left on. To check: capture DNS/SNI
    during launch and trailer playback; `graph.facebook.com`, `*.kochava.com`,
    `*.scorecardresearch.com`, `*.conductrics.com`, `*.crashlytics.com` and
    `googleads.g.doubleclick.net` must not appear. The last one also shows up in logcat at launch
    when it is not blocked.
  - **Player patches** (`player/`): `PlayerHooksPatch` is the shared, unnamed dependency. It hooks
    the player's creation, state changes and visible controls, and fills the stubs in
    `PlayerHooks.java` with the obfuscated media3 calls. *Picture-in-picture* skips the player
    screen's `onPause`/`onResume` work while floating. The player is shared by all player screens, so
    a replaced floating screen must not reset it (`onDestroy`), and the error handler must ignore
    `CancellationException`; otherwise starting a second video while one floats shows "Error 5107".
    *Remember video quality* wraps the app's load and save of the quality, and sets media3's
    `forceHighestSupportedBitrate` on Wi-Fi. The app itself stores one quality for all networks, so on
    mobile data an unset choice means Automatic, never the Wi-Fi choice. *Custom skip lengths*
    replaces the 15 seconds in `RewindUseCase.kt` and `FastForwardUseCase.kt`, and the icon and
    screen-reader text in `PlaybackControls.kt`; its icons are copies of the Lottie files
    `res/raw/{rewind,forward}_15.json` with another number.
  - **Interface patches** (`ui/`): *Clean up the home screen* redirects only `OttHomeFragment`'s own
    call to the row list, because the category and catch-up pages use the same list. Rows are
    `Lineup.Carousel`, `Lineup.Content` (CBC's rows) and `Lineup.PersonalizedLineup(s)` (the user's).
    `PatchSettingsPatch` (unnamed) adds the *Patch settings* page to the app's Settings, built from
    the app's own row layouts (`ott_settings_text`, `ott_settings_switch`); choices are in the
    `slyakot_patch_settings` preferences. *Unlock the developer menu* changes only the check on the
    Settings page: the global flag also swaps in mock billing and another Cast receiver, so never
    force it. Its options are listed in [docs/cbcgem-developer-menu.md](docs/cbcgem-developer-menu.md)
    — re-check that list on app updates. In extension stubs use `p0` or `t0` registers, not `v0`,
    which can be the same register as `p0` (VerifyError at launch).
  - **Check that a phone test runs the patched app**: the patched output is a single APK that
    loads its libraries from `base.apk`. `split_config.*.apk` paths or `IMASDK` lines in a
    logcat mean the original `.xapk` is installed instead.
- **Child Growth Tracker** `A.2026.12.15` / `A.2026.11.12` / `A.2026.11.07` (R8-obfuscated; class
  names change every release, so everything is located through strings and structure and one
  implementation covers all versions). Names below are `A.2026.12.15` / `A.2026.11.12`:
  - **Preferences** (`shared/AppPreferences.kt`): constants are resolved by DataStore key from the `<clinit>` of the class containing `purch_adfree` (`v95` / `mu4`). Reads are overridden in the only static `(?, PreferenceKey)Object` method (`at.c` / `xq.c`). Used for the purchase flags and sets, `trial_mode`, `enable_analytics`, `enable_crashlytics` and `asked_for_review`.
  - **PairIP bypass**: `com.pairip.licensecheck.LicenseClient.checkLicense(Context)` — not obfuscated, usually unchanged.
  - **Install validation bypass** (`misc/InstallValidationPatch.kt`, a dependency of every patch): suspend function with the strings `App is not valid`, `fail_signature` and `fail_package` (`qi9.j` / `au8.k`). It compares the signing certificate and package, sends a `piracy` record to the `logAppValidation` cloud function, and sets `trial_mode` when the Remote Config value `trial_mode_on_invald` (sic) is true. That value defaults to true after a 10 s timeout, so always test a first launch without network: the status line must read "Not logged in", not "Trial mode". The callers must still ignore the result other than comparing it with `COROUTINE_SUSPENDED`. App information keeps showing "Authentic Install ✗", which is a separate check.
  - **EntitlementState**: string prefix `EntitlementState(hasAdFree=`; the four-boolean constructor must still exist. Purchase enum: the enum class containing `PREMIUM_PLUS` (`ct` / `zq`).
  - **Upgrade catalog** (`fc7.invoke` / `qn6.invoke`): three-parameter lambda with `purch_error_msg` and the Compose group key `-0x62b57b19`. The catalog starts at the first `sget-object` followed by `getValue()` and ends at the second-last `iget-object` on the lambda itself.
  - **True black OLED**: `ColorScheme(primary=` (97 constructor registers) and `ThemedAppColors(` (19) built in static initializers, the splash color in `res/values-night-v31/styles.xml`, and for widgets `widget_background` and `glance_colorWidgetBackground` in `res/values-night*/colors.xml`. Register counts are asserted, so mismatches fail loudly.
  - **Disable telemetry**: preferences above plus the manifest permissions and Firebase flags. Logcat must show `App measurement deactivated via the manifest`.
  - **Fix unexpected logouts** (`ty.b` / `aw.b`): reloads the Firebase user at every start and signs out on any error except `network error`, including the cancellation when the activity (such as the widget settings) closes. The patch turns the `if-eqz` after the `network error` check into a `nop`; the earlier `User auth no longer valid` branch must stay.
  - **Credential Manager**: `CredentialManagerGoogleIdFingerprint` matches `onGetCredential` (string `com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` followed by `setIsSystemProviderRequired`).
  - **MicroG**: exact GMS strings in `microg/MicroGStrings.kt`; `TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` is redirected to `app.morphe...` (MicroG 8.0+; 7.x used `app.revanced`), while `TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL` and the AIDL descriptor must stay unchanged.
- **The Weather Network** `7.18.1.11215` (native, R8-obfuscated) and `8.0.0.12544` (React Native; `com.pelmorex.WeatherEyeAndroid`):
  - **PairIP strip** (`misc/PairIpStripPatch.kt`, dependency of every patch):
    - 7.18 manifest: `<application android:name>` is changed from `com.pairip.application.Application` to `com.pelmorex.weathereyeandroid.unified.TwnApplication`; the PairIP `LicenseActivity` and `LicenseContentProvider` components are removed. `LicenseClient.initializeLicenseCheck` is made a no-op.
    - 7.18 native: `lib/arm64-v8a/libpairipcore.so` becomes `libpairipcore_stub.so` (exports the no-op `ExecuteProgram` the three libraries import). `VMRunner.<clinit>` and `VMRunner.invoke` are neutralised. `libcomScore.so`, `libembrace-native.so` and `libquickjs.so` are patched at patch time by `misc/PairipNativeLibraryPatcher.kt` + `NativeElfPatcher.kt` using data under `patches/src/main/resources/weathernetwork/pairip/`: XOR the first `0xc7b0` bytes of `.text` with the recovered keystream, apply the non-relocation `.data` bytes recovered from a runtime dump (relocated slots are skipped), then add the 149/145/47 stripped GOT relocations with `libelf_jni_patcher.so` from hoodles/morphe-patches (GPLv3; linux_64, windows_64 and android_arm64 helpers are bundled; there is no macOS helper). The helper inserts a 0x1000-byte page at file offset 0x318 and appends a PT_LOAD with rebuilt dynsym/rela.plt; do not reorder the decrypt → `.data` patch → relocation steps.
    - 7.18 strings: `StartupLauncher.launch` calls `PairipRestorer.restore()` (`extensions/extension/src/main/java/io/github/slyakotdev/extension/weathernetwork/PairipRestorer.java`), which reads the gzipped Base64 map in generated `PairipStringsData.java` and reflectively sets the 1,462 static String fields in 32 PairIP holder classes (verified 1462/1462 on StrawDroid; e.g. Firebase's library names depend on them).
    - 7.18 virtualized: the 20 virtualized methods are replaced with their original bodies where the unvirtualized synthetic helpers make them clear: `DaggerBroadcastReceiver.onReceive` → `Ln10/a;->c(receiver, context)`, `AppCompatDelegateImpl$p$a.onReceive` → `d$001(this.a)`, `ActivityRecognitionBroadcastReceiver.onReceive` / `LocationUpdatesBroadcastReceiver.onReceive` → singletons `activitydetection.b.a.c` / `locationproviders.b.a.e`, `StreamVolumeManager$VolumeChangeReceiver.onReceive` → `handler.post(s2)`, `BroadcastReceiverConstraintTracker$broadcastReceiver$1.onReceive` → `k(intent)`, `CombineContinuationsWorker.doWork` → `Result.success(getInputData())`, `HeartbeatWorker`/`SavedLocationWorker`/`UploadWorker` → their upload service + success, `OnGoingNotificationUpdateWorker` → `bo/c0.a.b(this)` + `c().i()` + success. `BaseWorker.doWork` (Clarity) and the ads/IMA receivers and `OfflinePingSender` return success/no-op. If PairIP's wrappers or helper methods change in an update, re-check these replacements; the fake `VMRunner` assets are now unused and left in place.
    - 8.0 manifest: `<application android:name>` is changed from `com.pairip.application.Application` to `com.pelmorex.gap.MainApplication`; the PairIP `LicenseActivity` and `LicenseContentProvider` components are removed; `LicenseClient.checkLicense`/`initializeLicenseCheck`, `com.pairip.application.Application.attachBaseContext` and `VMRunner.<clinit>`/`invoke` are neutralised. `StartupLauncher.launch` calls `PairipRestorerV8.restore()` instead of the PairIP VM.
    - 8.0 native: `lib/arm64-v8a/libpairipcore.so` becomes the same no-op stub (`DT_NEEDED` imports of the two React Native libraries still resolve). `misc/PairIp8NativePatcher.kt` applies the recovered DT_INIT `.data` plaintext tables under `patches/src/main/resources/weathernetwork/pairip8/`: `reactnative.patch` (18 entries, 716 bytes) to `libreactnative.so` and `hermesvm.patch` (4 entries, 95 bytes) to `libhermesvm.so`; the `(file offset, length, bytes)` tables replace what the VM programs would decrypt at load time.
    - 8.0 strings: `PairipRestorerV8` reads generated `PairipStringsDataV8` and reflectively sets 1,464 static String fields in 32 holder classes, logging `SlyakotPairipV8: Restored 1464 PairIP strings`.
    - 8.0 trampolines and virtualization: the hidden runtime dex replaced 10 framework methods with `Method.invoke` trampolines; those bodies are inlined from `pairip8/trampolines/*.smali` (`misc/PairIp8Trampolines.kt`), with try/catch blocks re-added through `addCatch` (`MainApplication.onCreate` also needs one added local register). The remaining 20 VMRunner wrappers are replaced with reconstructed bodies from `pairip8/virtualized/*.smali` (`misc/PairIp8Virtualized.kt`); `GuardedAsyncTask.doInBackground` keeps its `RuntimeException` catch. Confirm the method list and instruction indexes against the 8.0 DEX before updating; hidden-dex dumps came from a Frida capture on the original APK.
  - **Remove ads**:
    - 7.18: `Lvm/a;->e()Z` (the RevenueCat `ad-free` entitlement getter used in 20 UI/ad call sites) returns true. Verified on StrawDroid 7.18.1.11215: the home banner, "Test Ad" slot and "Ad-Free" button are gone, the drawer and Settings open, `LocaleChangedReceiver` survives injection, and all three patched native libraries load. QuickJS and Embrace were also force-loaded through Frida (`u9.c.a()`, `s10.m.b()`) and returned cleanly. PairIP string restoration is logged as `SlyakotPairip: Restored 1462 PairIP strings`.
    - 8.0: `EntitlementInfosMapperKt.map` inserts a synthetic active `ad-free` entitlement into `entitlements.active` (`identifier: "ad-free"`, `isActive: true`, `expirationDateMillis: null`). The insertion must go immediately after the branch-target `const-string v1, "active"` so both the empty and non-empty loop-exit paths run it. The JS `resolvePremiumSettings` then reports `isAdFree: true` (RevenueCat logs show `activeEntitlementIds:["ad-free"],"isAdFree":true`). Verified on StrawDroid (with a non-shipped Frida hook on `SysUtil.j` and `SoLoader.init` flags `| 0x200`, needed because StrawDroid is x86_64 while 8.0 is arm64-v8a only): onboarding and main screen load, Weather/Maps/News/Video tabs and Settings open without crashes, and the home "Ad-Free +" callout/banner and "Test Ad" slot are absent after the entitlement resolves. In 8.0 the Settings "Remove Ads" row is hidden by **Hide subscription & paywall** (the ad-free entitlement still comes from this mapper); no ad slot is displayed.
  - **Disable telemetry & tracking** (`misc/DisableTelemetryPatch.kt`): manifest removes `com.google.android.gms.permission.AD_ID`, the three `ACCESS_ADSERVICES_*` permissions and `android.permission.AD_SERVICES_CONFIG` (plus 7.18's `android.adservices.AD_SERVICES_CONFIG` property), sets the advertising-ID/analytics/Firebase opt-out meta-data, disables the Mobile Ads/RNFB Crashlytics init providers, AppMeasurement service/receiver, AdService, Firebase Sessions service, Clarity upload job, Google Tag Manager service, `WidgetTrackingReceiver` and `PLSBootReceiver`, removes the Ads SDK app-id metadata, and removes all `com.google.firebase.crashlytics.*` registrars from `ComponentDiscoveryService`.
    - 7.18: no-ops the app initializer paths for Mobile Ads/FIAM/Kochava (`Lmn/f;`), Firebase Performance wrapper (`Lmz/g;`), GA4 managers (`Ll00/d;`, `Ll00/a;`), Clarity (`Lso/c;`, `Lso/d;`), comScore (`Lin/d;`), the app's telemetry logger (`Lsy/d;`) and header-bidding SDKs (`Lxp/l;`, `Lxp/b;`, `Lxp/g;`, `Lwp/b;`); returns an inert `FirebaseCrashlytics` object with no-op `log`/`recordException`/`setCustomKey`; no-ops Embrace (`Embrace.start` both overloads, `Lbz/i;` `o`/`r`/`w`) and Marfeel Compass (`CompassTracking$Companion.initialize`, `Lov/a;` `a`/`b`/`c`/`e`/`f`/`g`); stops location breadcrumbs (`Lwz/c;` `i`/`l` no-op, `h` forced to the `PelmorexLocationProvider.stop` branch); makes `DataCollectionHelper.isAutomaticDataCollectionEnabled` false, returns an empty FIAM stream and no-ops FIAM display registration. Logcat check: no `FirebaseCrashlytics` initialization, no `libcrashlytics`, no `Sessions CRASHLYTICS` subscriber, no Embrace/Marfeel init, and `FA: App measurement deactivated via the manifest`; the FIAM runtime may still bind locally but must not log a campaign fetch.
    - 8.0 (React Native): skips Mobile Ads initialisation, no-ops the RN ad config (`RNAdConfigModule.initialize`), ad params (`RNAdParamsModule.collectParameters`/`collectParametersForBrand` resolve empty maps), every ad request (`RNAdManagerModule.preloadBannerAd`/`preloadInterstitialAd` and the `ads/Q$b` and `RNSponsoredAdViewManager$b$d` coroutines; without this the uninitialized Mobile Ads SDK throws on a background thread and crashes the app from the second launch, when the splash screen preloads a banner), preroll, Kochava, Breadcrumbs, comScore, Clarity, Marfeel (`com.marfeel.reactnative.MarfeelSdkModule` all methods; `getRFV`/`getUserId` resolve empty strings), install-referrer lookups (`RNDeviceModule.getInstallReferrer`/`getInstallReferrerSync` and the background `RNDeviceInfo.g` lambda), Firebase Analytics/Crashlytics/FIAM/Performance bridges (Promises resolve null/false/empty), disables FIAM automatic collection/display, no-ops the app's `NativeLogger` (`Luf/v;` `b`/`c`/`e`/`g`/`h`), no-ops the Firebase Performance OkHttp interceptor, disables the RNFB Crashlytics init provider (`onCreate` returns true; `a`/`b`/`c` false) and sets the `rnfirebase_crashlytics_*` meta-data to false. Logcat check on StrawDroid: no `FirebaseCrashlytics`/`libcrashlytics`, no `RNFBCrashlyticsInit`, no `NativeLogger` backend upload, no native Clarity/comScore/Kochava/Breadcrumbs/Marfeel activity; App Measurement is deactivated via the manifest and FIAM logs "Automatic data collection is disabled, not attempting campaign fetch from service." RevenueCat is intentionally still configured so the ad-free entitlement works.
  - **Hide subscription & paywall** (`pro/HideSubscriptionPatch.kt`): 7.18 sets `drawer_premium` and `no_ads_callout` to `gone` in `fragment_navigation_drawer.xml`, closes `PayWallActivity` after `super.onCreate` (`DaggerAppCompatActivity`), and no-ops RevenueCat's configuration/entitlement/purchase methods (`Lvm/a;->j` no-op; `a`/`g` return false; `b`/`c` return null; `f`/`k` return `kotlin.Unit` `Lz80/n0;->a`, matching their Kotlin return type). RevenueCat is disabled here, so use **Remove ads** to keep the ad-free entitlement. 8.0 closes RevenueCat `PaywallActivity`/`CustomerCenterActivity` (`androidx.activity.j`) after `super.onCreate`, resolves `RNPaywallsModule.presentPaywall`/`presentPaywallIfNeeded` with `"NOT_PRESENTED"` and `RNCustomerCenterModule.presentCustomerCenter` with null. The shared internal `misc/RuntimePatch.kt` (`weatherNetworkRuntimePatch`) installs `PatchUi.install` after `MainActivity.onCreate`'s `U$yfBT6dtw` call; `HideSubscriptionPatch` injects `PatchUi.enableHideSubscription()` at the start of `onCreate`, and only that flag makes the watcher hide `settings-item-remove-ads` (with go+translation collapse) and ad-free callouts. Verified on StrawDroid: full patch hides Remove Ads and ad-free home/settings callouts; exclusive `-e "Hide subscription & paywall"` still hides them without enabling Patch settings, while exclusive `-e "Patch settings"` leaves the Remove Ads row and Ad-Free callout visible.
  - **No nags** (`misc/NoNagsPatch.kt`): 7.18 no-ops the in-app review flow (`Llq/c;`), review primer/feedback dialog (`Lmq/h;`), What's New sheet (`Lvn/a;`) and the Play update snackbar (`HubActivityScreen.D3`). 8.0 patches the Hermes bundle (`assets/index.android.bundle`, verified size 14,794,840 and header `c6 1f`) at functions 42625 (`isRatePromptEligible` → `false`), 47004 (`RateTheAppPrompt` → `null`), 49420 (`useWhatsNewTrigger` → `undefined`), 49473 (`findSurveyBlocker` → `true`; the trigger calls it directly, not `isSurveyEligible`, and the survey only appears from the second launch) and 43366 (`isFavouritesPrimerEligible` → `false`); the patch asserts the original byte prefix and function size before rewriting the bytecode and header word, then recomputes the bundle's trailing 20-byte SHA-1 footer. (Function 29060 `shouldShowTutorial` is Expo Router's developer tutorial, already false, and is deliberately not patched; no onboarding-tutorial claim.) Re-verify offsets/prefixes if the 8.0 JS bundle changes. On StrawDroid the full patch shows neither the survey prompt nor the "We've made some updates!" What's New sheet after onboarding, while the Hide-subscription-only variant does.
  - **Skip splash delay** (`misc/SkipSplashDelayPatch.kt`): 8.0 only. Sets `SPLASH_MIN_DISPLAY_MS` from 1700 to 0: the operand of `LoadConstInt 1700` in Hermes function 34486, bundle offset 11341660. The splash screen still waits for startup loading, and for the splash ad when the user is not ad-free. Bundle edits by this patch and **No nags** go through `shared/HermesBundle.kt` (`editHermesBundle8`), which checks the bundle and updates its SHA-1.
  - **Skip privacy consent prompt** (`misc/SkipPrivacyConsentPatch.kt`): `PatchUi.declineConsent()` calls `Didomi.setUserDisagreeToAll` only when `Didomi.isReady()` and `Didomi.getHasAnyStatus()` is false (now or through a ready-aware one-shot `onReady` proxy), so existing choices made in the app's privacy settings are preserved on later launches; `shouldUserStatusBeCollected`/`shouldConsentBeCollected` return false and `Didomi.setupUI` is a no-op. 7.18 additionally runs the completion callback directly in `Ljt/h;->N` and 8.0 resolves `DidomiModule.setupUI` with `0`. Verified on StrawDroid: no Didomi consent dialog appears on either version.
  - **Patch settings** (`misc/PatchSettingsPatch.kt`, extension `PatchPreferences.java` / `PatchSettings.java` / `PatchUi.java`): SharedPreferences `slyakot_patch_settings`, keys `weather_only` and `true_black_oled` (default false) and `dark_grey_tiles` (default true) and `home_sky` (default false, 8.0 only), both only used with `true_black_oled`; written with `commit()`. `home_sky` keeps the `dynamic-weather-background` view visible where `hero-clipping-container` is a sibling (the home page) under a darkening foreground gradient (`showHomeSky`); the app's own page gradient is already mapped to black. `PatchUi` takes feature flags from `enablePatchSettings` / `enableHideSubscription`; when only Hide subscription is applied, stale toggles in the prefs file are ignored (`PatchUi` also exposes `overrideNightMode` and `resolveEmptyMap` helpers).
    - 7.18: `TwnApplication.onCreate` prepends `PatchUi.installApplication` (sets the settings flag and registers lifecycle callbacks); `NewFragmentSettings.onCreateView` wraps the Compose view to add a native "Patch settings" row at the bottom with bottom navigation-bar inset handling; weather-only removes News/Video menu items, selects the first Weather item via `getSelectedItemId`/`setSelectedItemId` if a hidden News/Video item was selected, filters News/Video/`HORIZONTAL_SCROLL` cards to `SPACE` in `GridPatternCard.getType`, clears hidden deep links in `DeepLinkActivity.onCreate` with `intent.removeExtra` and blocks `hq/d.y` routing with the correct `if-eqz` branch; true black overrides R8-renamed `AppCompatDelegate.getDefaultNightMode()` (`Landroidx/appcompat/app/f;->o()I`) with `PatchUi.overrideNightMode` so dark mode is forced live when on and restored when off, mutates recoloured drawables and hides the dynamic background ImageView; Restart uses `recreate()`.
    - 8.0: shared `weatherNetworkRuntimePatch` installs `PatchUi.install` after the `U$yfBT6dtw` setup call (before deep-link routing; calling it before `super.onCreate` forced an unwanted ActionBar); `PatchSettingsPatch` injects `PatchUi.enablePatchSettings()` at the start of `MainActivity.onCreate` and calls `clearHiddenDeepLink` in `onNewIntent`; a 180 ms main-thread polling watcher (Fabric screen transitions do not trigger Android global layout listeners) scans the view tree (`scanUi`) every tick and caches the resolved `react_test_id` id, hides `news-tab-item`/`video-tab-item` and the home `news-overview-*` views when weather-only is on (`closeNewsGap` moves the cards below News up, as the News position varies), gates the Settings overlay row (with bottom inset) behind the settings flag, and stops per-activity `Runnable`s on pause/destroy; true black maps `BackgroundStyleApplicator.setBackgroundColor`, linear-gradient `Lfh/b;->setColors` (preserving saturated accent blues), forces `AppearanceModule…colorSchemeForCurrentConfiguration` dark with `if-eqz v0, :original` so the hook returns "dark" only when forced and the original scheme otherwise, and hides all `dynamic-weather-background` nodes plus the gradient. Overlay row colours follow the current theme/preference so it stays readable in light and dark modes. Restart invokes ProcessPhoenix (`triggerRebirth` or minified `b`) with activity recreate fallback.
    - 8.0 weather-only touch: `TouchTargetHelper` ignores visibility, so hidden views are also translated off screen (`hideFromTouch`), otherwise they still take taps. Weather/Maps are centred with `translationX` (icon and label have fixed offsets inside the tab, and Fabric restores sizes). JS still measures the tabs at their old positions and cancels a press on any move, so `WeatherOnlyTouch` wraps `Window.Callback` and turns a gesture on either half of the bar into a tap at that tab's centre.
    - Tiles: both versions draw tiles as translucent black over blue. `mapTileColor` turns them into translucent white (20% black becomes `#1A1A1A`, the app's own dark card colour). Alpha ranges skip image/dialog overlays: 7.18 only 0x18-0x40; 8.0 up to 0x9a except 0x80, which is an overlay and also one hourly row. Hourly rows with 0x80 or 0x00 are recognised by view structure (`isHourlyRowShade`). `hourly-sticky-header` is made opaque. 7.18 hero and Monthly cards are Compose-drawn and stay black.
    - 8.0 left-edge line (an app bug, visible on every theme): the closed 280dp white side panel is parked at `translationX = -280dp`, so when 280dp is not a whole number of pixels half a pixel shows at x=0. `clipClosedPanel` trims its last 2px while closed. Reproduce with `wm density 450`.
    - Verified on StrawDroid: toggles write prefs; 7.18 with system in light mode turns dark/pure black with both toggles on after Restart; 8.0 full patch with both on behaves the same on a light system, shows Weather/Maps only, hides Remove Ads and callouts, and keeps the Patch settings overlay/dialog working. Exclusive 8.0 variants (`-e "Hide subscription & paywall"` vs `-e "Patch settings"`) verified the two flags are independent. **8.0 limitation:** full ProcessPhoenix end-to-end restart cannot be observed on x86_64 StrawDroid because the new `:phoenix` process has no arm64 SoLoader workaround (`FATAL` in SoLoader); the ProcessPhoenix activity launch is logged and the pref changes survive a Frida relaunch. Verify the real restart once on an arm64 phone.
- **TuneIn** `43.0.1` (292431, PairIP-obfuscated) and `40.0` (285026, pre-PairIP, R8-obfuscated):
  - **PairIP handling (internal, 43.0.1 only)** — `misc/PairIpStripPatch.kt` + extension `PairipRestorerV8.java` / generated `PairipStringsDataV8.java` / `TuneInBootstrap.java`:
    - `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense` / `initializeLicenseCheck`, `VMRunner.<clinit>` / `invoke` are neutralised; `StartupLauncher.launch` is replaced with `PairipRestorerV8.restore()`, which restores the 1,495 hidden static `String` fields (log: `SlyakotPairipV8: Restored 1495 PairIP strings`). The three PairIP-encrypted Bugsnag `.so` files become invalid ELF stubs (Bugsnag catches the load failure).
    - `TuneInApplication.onCreate` is reconstructed in `TuneInBootstrap` (log: `SlyakotTuneInBoot: TuneInApplication initialization complete`); the remaining 19 virtualised VMRunner wrapper methods are replaced with reconstructed bodies listed in `PairIpStripPatch.kt`. Keep PairIP's manifest `<application>` class (`com.pairip.application.Application`) because its `attachBaseContext` initialises the native context.
    - `AlarmReceiver.onReceive` (sleep timer and alarm clock) is rebuilt in `AlarmReceiverHelper` from the readable 40.0 `AlarmReceiver` / `AlarmIntentHandler`, through reflection on `Lg5b` (TimeManager: `b` tasks `Ld0b`, `d` alarm clocks `Lyw1`, `e` alarm handler `Lu00`), `Lt1a.i` (alarm row `Lhj`), `Llj` (alarm monitor), `Lta0` (audio session), `Lnu5.m` + `Ls0a.t` (tune intent and foreground service start; `Ls0a.s` is the background variant) and `Lcg6` (local broadcasts). Errors are logged as `SlyakotTuneInAlarm`; re-map every name on an update.
    - On 40.0 the patch is a no-op. `scripts/check_app_update.py` has no TuneIn entry; 43.0.1 was added to `Constants.kt` targets alongside 40.0.
  - **Unlock Premium** — 40.0: `Lft/K;->isSubscribed()Z` forced true, `canSubscribe` forced false, `AdRanker` (`LVi/c`) forced null, upsell activities finished, compact prompt collapsed, browse premium filters, server `is_preroll` stripping and broadcaster SSAI User-Agent override (`StreamRequestHelper`). 43.0.1: `Lch.k0` (subscribed) true, `Lch.S` (`subscription.enabled.false`) false, `Lae.b/d` (AdRanker) null, upsell activities finished, `La02.f` compact prompt collapsed, `Lu2c.f` filters premium cells/containers (`Lqc2.b` made public via field access flag) and `Lu2c.e` syncs `l` to the filtered visible list size (do not omit this or `do5.getItemViewType` / `gh3.f` crash), `G90.a` / `C44.w/y` / `X14.b` strip `Lfib.p()` pre-roll streams, and `Luz7.e` overrides the Media3 User-Agent for broadcaster relays.
  - **True black OLED** — night colors repointed to `#000000` (43.0.1 has no `bottom_nav_background` token; `ink` is added), and default Theme is changed from `LIGHT` to `USE_SYSTEM`: 40.0 `Lft/h;->getTheme()` (`Lft/g;`), 43.0.1 `Lh6;->V()Le10;` (the default string `"light"` → `"use_system"`; the `Le10.d` fallback after it is never reached).
  - **Patch settings section** (`misc/PatchSettings.kt`, extension `TuneInSettings.java`) — `addPatchSwitch` / `addPatchRow` write preference rows (ordered by the `PatchSetting` enum) into `res/xml/preferences.xml`, so TuneIn's own screen draws and saves them (in `tunein.player_preferences`, keys `slyakot_*`) and only the Hide Home rows list touches a preference class. `TuneInSettings.install` runs from `TuneInApplication.onCreate` and recreates the open activities when a switch changes.
    - `slyakot_true_black_oled`: `values-night` holds black and `values-night-wheel` the original colors. `applyPalette`, called at the end of `AppCompatActivity.attachBaseContext`, overrides the navigation type to "wheel" when the switch is off. Do not use `Resources.updateConfiguration` for this: the change is lost a few seconds after a cold start, when Android rebuilds the app's resources. The system splash screen and the app context always use black.
    - `slyakot_developer_settings`: mirrors TuneIn's own `enableDevPrefs` flag in `prefs_keep_after_logout`, which the hidden gesture on the About screen also flips, so there is no code hook to re-map.
    - `slyakot_start_tab` (`StartTabPatch.kt`): `TuneInSettings.openStartTab` taps the bottom-navigation view `menu_navigation_<value>` after a normal cold start, once `content_frame` holds a page. "Radio" is `mapview`, which opens `MapViewActivity`. No code hook; only the view ids matter.
    - `slyakot_keep_screen_on` (`KeepScreenOnPatch.kt`): window flag set on resume of activities named `*NowPlayingActivity`. No code hook.
    - `slyakot_hidden_home_rows` (`HideHomeRowsPatch.kt`, `HomeRows.java`): filters the list in `ViewModelFragment.onLoadFinished` (40.0 `LCt/k;`, 43.0.1 `ViewModelFragment.u(Lq50;Lze5;)V`) when the parent is `HomeFragment` (`LJt/h;` / `HomeFragment`). Rows are matched by title (40.0 `getTitle()`, 43.0.1 field `Lr2c;->e`) because the server's container ids change. Untitled rows count as "Banners", and "Because you listened to …" rows count as one. Each tab's last titles are kept under `slyakot_home_rows_f<tab>`, and the `MultiSelectListPreference` constructor is given them as its entries and values.
    - Custom sleep timer (always on) and `slyakot_sleep_timer_fade` (`SleepTimerPatch.kt`): the dialog hook adds a "Custom…" footer row to the list (40.0 `Lvt/d;->chooseSleepTimerDuration`, 43.0.1 `Lr3a;->a`), and the chosen length goes to the dialog's only abstract `(J)V` method. The fade follows the timer through `SleepTimerManager.enable/disable` (`Lcp/j;` / `Ltu6;->v/u`) and `AlarmReceiver.onReceive`, and scales `ExoPlayerImpl.setVolume` (`Landroidx/media3/exoplayer/h;` / `Lf14;->e0(F)V`, also named in `SleepTimerFade.volumeMethod`). To check it, watch the `L dB` column of the track in `dumpsys media.audio_flinger` during a 1-minute custom timer.
  - **Station home shortcuts** — 40.0 `LUs/D.showPopup` / `onMenuItemClick`; 43.0.1 `Lew7.f(MenuItem)` builds the overflow popup inline: after `Lhua;->inflate(ILandroid/view/Menu;)V` the patch calls `StationShortcutHelper.addMenuItem(Menu,Activity,String,String,String)` with the presenter's (`Lmw7;`) activity `a` and session `l` → `Lua0.a` → `AudioStatus.e` (`AudioMetadata.a/b/d` = guide ID, title, artwork). The item has its own click listener that calls `pinShortcut`. `Lew7.c(Menu,MenuInflater)` is only the toolbar holding the "⋯" button, so do not hook it.
  - **Skip walls & prompts** — 40.0: `Lwt/a`, `Lwt/b`, `LXt/c`, `RegWallActivity.onCreate`, `Lft/s`, `Lct/d`, `SplashScreenFragment.startAnimation`, `LCk/b` + `Lnt/n` + `LDq/l` + `LDq/k`. 43.0.1: `Lhx1.onClick` tags Profile's explicit login intent, `RegWallActivity.onCreate` passes tagged logins through/skips walls, `Lew7.G` play regwall `startActivity` nop, `Ly89.a` favorite regwall nop, inlined `HomeActivity.onCreate` `app.updates.enabled` forced false, `Lu29.a` ratings gate false, `HomeActivity.c0` fade duration zeroed, `Lvl8.c` autoplay default true, and `Lx35.invoke` / `Lek0.invokeSuspend` / `Lqm0.invoke` auto-play the last station without the card or player screen. Note `Lvl8.c` gates the startup `Nja.w` delayed autoplay coroutine; `Lle4` flow operators must keep working (see telemetry).
  - **Block telemetry & tracking** — 40.0 hooks as before. 43.0.1: TuneIn event bus `Laib`/`Li76`, listening/stream reporters `Lp29`/`Lny0`/`Lioa`/`Ll7a`, attribution `Lcm3`/`Lp00`, metrics `Lx81`/`Laz9`/`Lnu5.p/q`, Comscore `Lh52`/`Analytics.start`, CrashReporter `Lh91.i` / `Lsh2.i`, Braze SDK disabled via `bo/app/pg.a()` true + login/trigger/worker hooks (keep `Loi.invokeSuspend` and its listener, or startup/Braze integration hangs), Branch `Lwr.d` + `Lxz9`/`Lrpb` post/skip-list tasks, AdSwizz init, OM SDK `Omid`, AdServices `Lvw6.a`, Facebook `appevents.o.y`, Amazon `Ltl.b`, AppLovin MAX `AppLovinSdk.initialize`, MobileFuse `setPrivacyPreferences`/`setExtendedUserId`, GAM `MobileAds.initialize` overloads, OneTrust init `Lk38.c/k` + banner, ad IDs `Lch.U/i0`, `Ldgb.f`, `Lnu5.p/q` + manifest provider/service/receiver disabling and opt-out metadata.
    - **AdSwizz caveat:** do not prepend an unconditional `return-object` to `Lle4.invokeSuspend` — `Lle4` is an R8-merged coroutine class and also hosts four Flow-operator lambdas (`r` 0-3); a blanket no-op breaks the startup flow/Home load. The patch checks `r == 4` (the AdSwizz initializer lambda) and only then returns `Lepb.a`; all other cases fall through to the original code.
    - **Verification (StrawDroid):** full six-patch 43.0.1 build starts to Home; `FOR YOU/SPORTS/NEWS & TALK/MUSIC` galleries load, PREMIUM tab and upsell/premium sections are absent, Settings/Development are reachable, and logs show no AdSwizz zc-config fetch, OneTrust CMP fetch, MobileFuse service init, Crashlytics transport, Braze outbound requests or Firebase Analytics/Sessions events. playback (CBC Radio One Toronto, boom 97.3), search and the titled Home rows (Hear The Holidays, Top Stingray Radio Stations, …) work on StrawDroid, so "Unable to reach TuneIn" there is a patch bug, not an emulator limit. "Add to Home screen" shows in the Now Playing popup, pins the station and the icon starts it playing (Lawnchair only draws a new pin after it restarts). The alarm clock starts its station and screen from the background and stops at the end of its play time. The sleep timer stops playback when it fires. Both need the "Alarms & reminders" permission.
- **Unolingo** `1.9.8` (85, unobfuscated, original SHA-1 `882fbe098b3dba71208c5d162e5e9268dc755e1e`)
  - **Unlock all puzzles** — verify `UnolingoDatabase.onCreate` schema and `UnolingoProvider.onCreate()Z` helper initialization. `Puzzles.ensureCatalog` checks for missing packs or puzzles before opening a write transaction. The original intro seed runs first.
  - **Fix next puzzle navigation, Random puzzle, Puzzle filters** — check `UnolingoPlayActivity.startNextPuzzle`, `DifficultyListActivity.onCreate`, `PuzzleListActivity.onCreate/onResume` and the selection register of `startQuery`. Verify the puzzles/scores join, pack IDs, `difficulty_id` and `puzzle_id` extras. Complete #4271 first and check Next opens #4001.
  - **Autosave progress, Undo and redo** — hook all returns of `UnolingoGame.setValue/setAudit/reset` including jump targets and attach history in `UnolingoPlayActivity.onResume`. Check the game clock, moves, audited array, board, keyboard and button map fields accessed by `Moves.java`, plus `savePuzzleState`. Test a forced relaunch and replay.
  - **Skip confirmation dialogs, Hide shop and purchase prompts** — check dialog IDs 4/5 (Hint/Audit) and 8 (store) in `showAlertDialog` and `onAlertPositive`, plus home, difficulty, puzzles and stats layout IDs.
  - **Disable telemetry** — check `UnolingoApp.onCreate` Firebase initialization, `AnalyticsUtils.track*` and manifest Firebase, measurement and transport components.
  - **Remove promotional content, Skip introductory screens** — check `HomeActivity.onResume` Facebook visibility, `RatingReminder.onAppStartup`, `Helpers.showWhatsNew`, `SettingsFragment.getDisplay*Help`, home layout and settings XML.
  - **Dark theme** — verify `Theme.Unolingo.Default`, keyboard/button selectors, gradients and both hint palettes. The home footer logo (first child of `home_footer`) is inverted at runtime by `Theme.java`, hooked after `HomeActivity.onCreate` sets its layout.
  - **Backup and restore progress** — verify `SettingsActivity.onCreate`, the preferences container and `unolingo.db` puzzles/scores columns in `Progress.java`. Round-trip a completed puzzle and a replay through the system document picker. A malformed row must roll back the whole import.
- **Codewords** `4.12` (R8-obfuscated; `net.lrstudios.codewords`):
  - **Unlock all puzzles**: `Lqx;->c(Ljava/lang/String;)Z` forced true. This is the
    single pack-ownership check (`"unlock_all_packs"` product or the pack SKU via
    `Lpg0;->K`, a SharedPreferences-backed purchased flag) behind the puzzle list
    (`Lit0;->Y()`), the "next pack" footer (`Lk61;->Y()`), the store list
    (`Lcm1;->Y()`) and the discount banner (`Lx12;->c(...)`). Pack catalog lives in
    `CWApp.J` (`vo0` series `level_1`..`level_4`, 10 `uo0` packs each: base pack
    free/bundled in `assets/packs/<lang>/`, `level_N_ext1..9` extension packs are
    purchasable SKUs whose data downloads from the public
    `https://storage.googleapis.com/codewords-app.appspot.com/packs/<lang>/<sku>.dat`
    bucket — no purchase token — when first opened, same path as for paying users).
  - **Remove ads**: `Luu;->j()Z` (the `remove_all_ads` purchase check via
    `Lpg0;->K`) forced true. This feeds the ad manager's "has purchased no ads" gate
    `Le5;->i()Z`, consulted before showing banners (`Le5;->t(...)`, placements
    `BANNER_MAIN_SCREEN`/`BANNER_PUZZLE_LIST` from `Log0;` case 7), interstitials
    (`Le5;->c()`/`f(...)` from `GameActivity.onEvent(d61)`) and app-open ads
    (`Le5;->d(...)`), and before loading interstitials (`Le5;->m("INTERSTITIAL")`).
    There are no rewarded placements. Forcing it also switches the privacy-consent
    text to the no-ads variant and hides the cross-promo app list, as for a real
    purchase.
  - **True black OLED**: adds a tenth theme, `true_black` ("True Black OLED"),
    to the built-in theme list. Resources: `CWAppTheme.TrueBlack` (parent
    `CWAppTheme.Nightlife`; `windowBackground`/`puzzleBackgroundColor`/
    `cwPadBorderColor` #000000, black chrome (`colorPrimary`/`colorPrimaryDark`
    #000000 — the inherited Nightlife purple toolbar was the top complaint) with
    a single steel-blue accent (`colorAccent`/`padLetterCodeSetColor` #64B5F6,
    selected cells #1E3A5F, cursor #3D6FA8 (brightened after StrawDroid
    testing showed #2B5485 indistinguishable from selected cells) — the
    cursor paint is a solid fill,
    so bright orange behind #ddd letters was illegible; palette from a
    Gemini Neon / Claude Opus / GPT-6 Luna design consult, Dec 2026),
    `notificationTutorialBackgroundColor` #262626, clue numbers dimmed to
    #9e9e9e (letters dominate), `CWPadLayout.TrueBlack` with dark-grey key faces
    (#1e1e1e on black gaps — the pad's other colors are key *text* colors:
    disabled #555555, revealed #777777, letter #f0f0f0, erase #B8B8B8),
    `CWPuzzleViewStyle.TrueBlack` with grey grid lines/borders (#3d3d3d) and
    shaded blocked cells (#262626) — Nightlife's black grid elements on its
    light-purple puzzle background would be invisible on black, making empty
    vs blocked cells indistinguishable, device-tested) and
    string `app_theme_true_black`
    in `values/styles.xml`/`values/strings.xml`. Bytecode: the extension helper
    `io.github.slyakotdev.extension.codewords.ThemeHelper.addTrueBlackTheme`
    appends an `Lnp1;` descriptor (reflectively constructed; style/string IDs
    resolved by name at runtime, so patch-time IDs are not needed) to the themes
    array in `Lx12;->onCreate` after the `filled-new-array` of nine; the hardcoded
    theme-count bound 9 is replaced with `array-length` in both consumers —
    `AppActivity.w()` (scan by stored `app_theme` pref) and the Settings builder
    `Lrh1;->X(Ljava/lang/String;)V` (theme loop head; the same register holds 9 for
    the nine-language loop earlier in that method, which must stay 9). Selecting
    the theme in Settings → Theme applies/recreates via the app's own flow; the
    patch is on by default but the theme is inactive until selected.
    Nightlife itself is a light-screens theme (white window background, hardcoded
    `#fff`/`#222`/`#777` main-screen surfaces), so TrueBlack additionally: sets
    `android:textColorPrimary/Secondary/Tertiary/Hint` (+inverse) to light colors
    and `android:colorForeground` to `#e8e8e8` (Settings/preference text was
    black-on-black otherwise — device-tested); routes `MainActivity`'s
    code-set window background (`R.color.card_container_background`) through
    `ThemeHelper.windowBackground` (black only for `true_black`, via the
    `app_theme` preference); runs the hardcoded `#222222`/`#777777` pack-row
    title/description colors in `Lit0;` through `ThemeHelper.adjustColor`
    before `Color.parseColor`; and calls `ThemeHelper.darkenRow` at pack-row
    bind (`Lit0;` manual rows + daily items + group headers, `Lat0;`/`dt0`
    RecyclerView rows) to blacken the panel, any CardView ancestor and dark
    subtree text. The helper finds a fragment's Context reflectively via the
    obfuscated accessors (`j()`/`R()` on the merged Fragment class `Lpc0;`) —
    `Fragment.getContext()` does not exist by that name in this build
    (device-tested: the first version silently no-op'd on rows). Layout
    XML attribute values cannot be set to `?attr` references through Morphe's
    binary-XML validator ("Incompatible attribute value"), hence the code-side
    route. Cosmetic remainders when TrueBlack is on: the store button panel
    (`#fff`) and daily date label stay as shipped (readable).
    Stats-chart axis labels are hardcoded black in this MPChart fork
    (renderer constructor + per-draw reset in `Le32;->i1`), so those constants
    route through `ThemeHelper.axisLabelColor` (renderer→chart→Context by
    field scan); the difficulty spinner's white drawable background is
    replaced via `ThemeHelper.darkenSpinner`, and About buttons (light
    DayNight button faces) get dark backgrounds/light text/icons in
    `darkenAboutView`. (Morphe's singular `replaceInstruction(String)` keeps
    only the first instruction of a multi-line replacement — use
    `replaceInstructions` for sequences; a dropped `move-result` here
    VerifyError-crashed the stats dialog, caught on StrawDroid.)
    AppCompat alert dialogs (puzzle-completed `Lgf0;`, privacy consent) used a
    hardcoded white window background (`abc_dialog_material_background`), which
    with the light `textColorPrimary` made their text invisible (device-tested);
    TrueBlack points `android:alertDialogTheme` at `CWDialog.TrueBlack`
    (`ThemeOverlay.AppCompat.Dialog` with `android:windowBackground`
    `@drawable/mtrl_dialog_background` + `colorBackgroundFloating` #1e1e1e, and
    `colorSurface` #1e1e1e in the theme). Whites are softened vs pure white
    (`textColorPrimary` #dedede, puzzle letters #d4d4d4, pad letters #e3e3e3)
    per device feedback. The dialog theme item must be the plain appcompat
    `alertDialogTheme` (an `android:`-prefixed name is silently ignored —
    device-tested). Remaining surfaces covered the same way (code-side, since
    the binary-XML validator rejects `?attr` layout values): overflow popup
    (`ThemeHelper.applyPopupTheme` from `LRActivity.setContentView` — the
    toolbar layout pins `ThemeOverlay.AppCompat.Light`), About screen
    (`AboutActivity` extends `LRActivity`, not `AppActivity`, so it missed
    `setTheme(w())`; patched to apply the selected theme plus
    `ThemeHelper.darkenAboutScreen` for its light `@color/about_page_*`
    surfaces), daily-stats chart (`ThemeHelper.darkenChart` from `Lhx;->Y()`;
    MPAndroidChart axis/data colors default to black), and the store screen
    (`ThemeHelper.darkenLightSurfaces` from `Lcm1;->M(...)`).
- **LogicGames family** (Xamarin/.NET for Android; same developer/code base, per-app IL
  sites in `logicgames/pro/AppProfiles.kt`, selected at patch time by
  `detectLogicGamesProfile` from the assembly name in `assemblies/assemblies.manifest`):
  LogicGames `1.2.4.2` (“100 Logic Games - Time Killers”, `com.andreasabbatini.logicgamestk`),
  LogicGames2 `1.0.6.8` (`...logicgames2tk`), LogicGames3 `1.0.4.1` (`...logicgames3tk`),
  LogicGames4 `1.0.4.1` (`...logicgames4tk`), LogicGames5 `1.0.3.9` (`...logicgames5tk`),
  Parks: Seasons `1.0.9.4` (`...parksseasons`), Town and Country `1.6.0.9`
  (`...townandcountry`). Entry counts / entry-0 DLL sizes: LG 43 / 543,232, LG2 49 / 460,800,
  LG3 39 / 408,576, LG4 45 / 411,648, LG5 47 / 457,216, Parks 45 / 304,128, T&C 37 / 609,280.
  - The app code is not in DEX. `assemblies/assemblies.blob` is an XABA assembly store holding
    XALZ-wrapped LZ4-compressed PE assemblies, with the app's own DLL as entry 0 (LogicGames
    1.2.4.2: 543,232 bytes uncompressed, SHA-256
    `b8a5e6a5b34e81a94b000de4346cef3a9788c5e8d280634d28ccf74b0eac5779`).
    The hashes in `assemblies/assemblies.manifest` and `libxamarin-app.so` are assembly-name
    hashes used for lookup, not content checksums. The newer apps also have a Facebook
    interstitial (`AdInterstitial_Facebook.LoadAd`/`ShowAd`), stubbed alongside the Droid one;
    the set-gate switch exists only in LG–LG5 (Parks/T&C open sets directly); Parks/T&C use
    the older settings enum (`Separator` = 5) and have no “Upgrade to Remove Ads” row.
  - **Remove ads**: `logicgames/pro/RemoveAdsPatch.kt` edits the raw `assemblies/assemblies.blob`
    via `resourceFile(...)`: it decompresses entry 0, replaces the IL bodies of
    `LogicGames.AdHelper` (`Initialize`, `get_InterstitialTimeoutElapsed`, `AddStaticBanner`,
    `PlaceAdBanner`, `LoadAdBanner`, `CreateInterstitial`, `CreateAdMobBanner`, `LoadAdmobAd`)
    and `LogicGames.AdInterstitial_Droid` (`LoadAd`, `ShowAd`) with nop/return stubs at PE file
    offsets `0x2118c`, `0x21160`, `0x212f0`, `0x21328`, `0x21377`, `0x21448`, `0x21530`,
    `0x21568`, `0x38d18`, `0x38d4c` (per-app offsets/prefixes in `AppProfiles.kt`), re-encodes
    entry 0 as an XALZ literal-only LZ4 block, rebuilds
    the XABA entry offsets (later entries shift) and writes the blob back (Morphe keeps the entry
    STORED). It also disables `com.google.android.gms.ads.MobileAdsInitProvider` in the manifest.
    If the DLL SHA-256 or IL prefixes change in an update, locate these methods again and update
    the offsets and prefixes in the patch. `AdHelper.InitializeAdBanner` has exception handlers and
    is left untouched; its effects are neutralised by the stubbed methods above.
    LG2–LG5 also preload a rewarded ad on every board: `patchRewardAds` empties
    `InitializeRewardAds`/`PreloadRewardAds` and makes `get_IsRewardLoaded` return false.
  - **Remove ads (layout)**: the same DLL edit also (a) stubs
    `BaseBoardPage.CreateRulesInfoPanel()` (PE offset `0x29e9c`, keeping its first 7 IL bytes that
    set `bottomPanelInitialized = true`) — the “Tap … for Rules / for Hint” help labels live in the
    ad container and would otherwise persist once ads are gone; and (b) skips the
    `ViewGroup.AddView` calls for `MainActivity.emailLink`/`shareLink1`/`shareLink2`/`shareText`
    in `CreateLabels` (PE base `0x26c28`, IL offsets `0x465`/`0x4d8`/`0x54a`/`0x5d7`, replaced with
    pop/pop/nop/nop/nop), removing the main-page share/email buttons and text; and (c) rewrites
    the API-35+ segment of `SizeHelper.Init` (PE base `0x25e9c`, IL `0x2e..0x77`, fat-header
    maxstack raised 4 -> 8 for the dup) so `ScreenHeight = displayHeight - displayHeight/12 -
    navigation_bar_height` (in LG3–LG5/Parks/T&C the same rewrite applies to the later
    adjust-after-check segment, IL `0x44..0x7f`, with no branch change): on API 35+
    `Display.GetSize` returns the full panel height and the
    navigation dimen is 0 under gesture navigation, so bottom-anchored content (board bottom
    bar, level-list `More` button, main-page buttons) ran underneath the gesture bar. Do not
    also pad these pages' content views: padding squeezes the board's bottom bar (its buttons
    measure against the remaining parent height). The flow-layout first-launch page is handled
    separately by a DEX hook in the same patch that registers `extensions/extension`'s
    `InsetsHelper` from `LogicGamesApplication.onCreate` (`logicgames/pro/Fingerprints.kt`),
    padding only that page's content view by the navigation-bar inset.
  - **QoL tweaks**: `logicgames/pro/QolPatch.kt` (shares the blob machinery in
    `AssembliesBlob.kt`; edits are prefix-checked and compose with Remove ads in any order).
    It (a) replaces the set-gate `switch` in `ProgressHelper.OpenGamePuzzle` (PE `0x25459` in
    LG 1.2.4.2) with pop + branch to the open-puzzle path, unlocking every set (LG–LG5 only);
    (b) stubs the promo navigation
    helpers (`GoToSharePage`, `GoToPleaseReviewPage`, `GoToPleaseCheckOtherGame`,
    `GoToPleaseCheckParksLandscapesPage`/`GoToPleaseCheckParksCanticaPage`, `OpenMoreGamesPage`); (c) stubs `BaseBoardPage.CheckGameServicesFirstNotice` -> true,
    `GameServicesPage.Helper_OnSignInFailed` -> void and `GameServicesHelper.SignIn`/`Connect`
    -> void (Play Games cannot sign in on a re-signed build); (d) adds the
    Hint wait and Counters settings and the shared bug fixes (`patchFamilyFixes`, below);
    (e) converts dead settings rows to `Separator` and blanks their labels;
    (f) drops the `GetWebAddress` call in
    `DownloadHelper.DownloadConfigFile` (pop/pop) so no config is downloaded (cached config
    still loads); (g) removes the `SetMaxLines(2)` cap in `InstructionsListViewItemCell.ctor`
    and the position-5 toast in `InstructionsPage.tableView_ItemClick` (pop edits — the pop
    count must match `ShowAlert`'s argument pushes: 3 in LogicGames/Town and Country, 2
    elsewhere), and item
    5's string in `InstructionsPage..cctor` is repointed at the note text so it is visible
    inline; and (h) zeroes the ad-container border width in
    `BaseBoardPage.BuildMainInterface` (the slot height is kept because the quick-input panel
    sizes itself from the container); and (i) darkens the puzzle list / Settings /
    Game Services pages by retargeting their hardcoded `Color.*` calls at the theme-aware
    `AppDelegate` brush getters (same-size call-token swaps in `AllColoursHelper`'s three
    brush getters, `PuzzleListView..ctor`, `PuzzleListItem..ctor` and
    `PuzzleListHeaderItem..ctor`). The header's dots icon stays the light-theme variant
    (no dark-named string exists in the heap); and (j) removes the “More free apps/games”
    section at the bottom of the puzzle list by branching over its header + `MenuContentLink`
    rows in `PuzzleListPage.OnCreate` (their taps call the stubbed promo navigation, so the
    rows would be dead); and (k) removes the level-tile reveal stagger in
    `GameBoardListPage` — both `PostDelayed(40)` delays (in `FillGameBoards`/`StartPopulateTimer`
    and `DoBoardTilesAction`) become 0, tiles start at alpha 1.0 instead of 0.0 in
    `CreateBoardTile`, and `GameBoardPuzzle.FadeIn` (600ms fade, only called from there) is
    stubbed — so level pages, including via the “More” button, appear instantly.
    (l) rewrites the first-hint pop-up's hard-coded “every 2 minutes” heap string to refer
    to the Hint wait setting (same allocation; the overwrite helper now handles ECMA
    compressed heap-length encodings, not just 1-byte lengths). This is deliberately inside
    QoL tweaks with the Hint wait setting: without QoL tweaks neither the setting nor the
    wording change applies, so the original text stays accurate.
    Separately, `SizeHelper`'s height allowance
    is `height/12` and the extension's `InsetsHelper` pads every activity's content by the
    display-cutout top inset (plus the navigation-bar bottom inset on the first-launch
    page), keeping content clear of punch-hole cameras under edge-to-edge.
  - **Shared managed edits**: `logicgames/pro/FamilyPatches.kt` holds everything that is the
    same in all seven apps. Its edits name members and instruction patterns instead of
    offsets, through the small metadata reader and IL assembler in `ManagedDll.kt` (syntax in
    the KDoc of `Method.replace`). A pattern that no longer matches fails the patch. The DLL
    cannot grow and has no room for new members, so new code goes into unused methods and new
    strings overwrite longer unused ones. `replace` does not raise `maxstack`, so check the
    depth of new code. When updating an app, confirm that nothing calls `GetMaxScore` or
    `AppDelegate.get_Version`.
    - **Hint wait**: the unused `ProgressHelper.GetMaxScore` returns `HintWait` from
      the game's preferences (`LG2Preferences` in LG2–LG5, else `LGPreferences`; the key overwrites
      `Version=`). `GiveHint` (LG/Parks/T&C) and `get_SecondsBeforeNextHint` (LG2–LG5) call it.
    - **Bug fixes in QoL**: null guard in `LevelHasError`; `get_Updated` tests that swallowed the first
      tap after an update; cached news; the promo that replaced Instructions every few solved
      levels in LG2–LG5; the transparent but clickable promo button; the special sets in Parks/T&C and
      the level-by-level lock in Parks (its text mentions a Season pack that no longer exists).
    - **`unfinishedResume`** (QoL and Resume depend on it) clears the resume reference in
      `PuzzleSolved` before saving, since the returning activity resumes before the old board
      stops, and `MainActivity.OnResume` ignores solved entries. In Parks it also records solved daily
      puzzles in `SolvedDailyPuzzles`, which the app reads but never filled.
    - **Skip startup animations** sets the real layout margins in `StartButtonsAnimation`. A short
      ObjectAnimator can calculate its translation before the initial layout and clip the logo
      and title. Test the top edge of Puzzles.
    - **Skip puzzle loading animation** replaces the timers in `DoFadeInAction` (one tile per tick) and
      `DoLoadStatusAction` (one saved move per tick) with loops. Continue in a new message after
      the tiles, as some `OnPuzzleLoadCompleted` overrides need the layout. `Handler.PostDelayed`
      has `Action` and `IRunnable` overloads: an edit resolves to the one its method already uses.
      Test a new and a saved board.
    - **Puzzle page navigation** (`Pages.java`) covers the game's `moreButton` (a `DraggableButton` in LG5, else
      `SimpleButton`), which stays hidden, and taps it
      to change the page. Both directions use the `SelectedLevel` extra of `GameBoardListPage`:
      `FillGameBoards` writes the number of levels, Java the page to open. The current page is read from
      the first tile. The Parks daily set keeps its own button.
    - **Next unsolved level** depends on QoL. The unused `AppDelegate.get_Version` takes the
      signature of `OpenGamePuzzle` and the locals of `GetMaxScore`, and `BaseBoardPage.CheckWinning` calls it in
      place of Play Games. It passes the result to Java in the `NextUnsolved` intent extra. Daily puzzles are
      skipped. Check that the action row sits above the clickable `WinningPopup` only after a win.
  - **Shared extension**: `Play.java` registers one lifecycle callback for all selected features.
    `Game.java` holds what differs per app and finds the app by its Application class name.
    - **Puzzle favorites and search** builds a filtered list from the app's bound puzzle rows, up
      to the header of the developer's other apps.
    - **Counters**: verify moves, hints and time are still children 0, 1 and 2 in
      `PuzzleStatusBar.InitializeControls`. Hide determines only the initial values.
    - **Backup and restore progress** stages bounded ZIP entries in private storage, checks the
      app and version, IDs, counts and board layout, and asks before replacing progress on cold
      start. LogicGames saves boards as MessagePack (`BoardFile.java`), the other six with
      BinaryFormatter (`FormatterFile.java`, which only accepts the game's own types because
      BinaryFormatter creates any type a file names). Update the format in `Game.java`
      when an app version changes its boards. Keep app configuration and the serialized
      Resume object out of the ZIP. Test a malformed archive, cancellation and a round trip
      with both a solved and an unfinished puzzle.
  - **True black OLED**: `logicgames/theme/TrueBlackOledPatch.kt` switches the application theme
    from `Theme.Holo.NoActionBar.Fullscreen` to `Theme.Black.NoTitleBar.Fullscreen` so the window
    background is solid `#000000` behind pages that do not paint their own background. The dark
    theme's `BackgroundBrush` (`AppDelegate.CreateColors`) is already `Color.Black`, so the main
    and board pages were already pure black.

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

In `README.md`, each app's patches sit in a `<details>` block under "Supported patches".
Keep new entries inside it, with a blank line after `<summary>` and before `</details>`,
or GitLab will not render the Markdown. The issue templates are in
`.gitlab/issue_templates/`. GitLab reads them from `main` only, and the README links to
them by file name, so update those links when renaming one.

## 6. Project layout

```text
extensions/extension/src/main/java/io/github/slyakotdev/extension/
├── cbcgem/       HomeScreen.java, PatchPreferences.java, PatchSettings.java, PictureInPicture.java, PlaybackSpeed.java, PlayerHooks.java, SkipLength.java, VideoQuality.java
├── codewords/    ThemeHelper.java
├── logicgames/   InsetsHelper.java
├── tunein/       TuneInSettings.java, HomeRows.java, CustomSleepTimer.java, SleepTimerFade.java, StationShortcutHelper.java, StreamRequestHelper.java, AlarmReceiverHelper.java, TuneInBootstrap.java, PairipRestorerV8.java, PairipStringsDataV8.java
└── weathernetwork/ PairipRestorer.java, PairipStringsData.java, PairipRestorerV8.java, PairipStringsDataV8.java, PatchPreferences.java, PatchSettings.java, PatchUi.java, WeatherOnlyTouch.java

patches/src/main/kotlin/io/github/slyakotdev/patches/
├── cbcgem/
│   ├── misc/     BlockTrackersPatch.kt
│   ├── player/   PlayerHooksPatch.kt (shared), PlaybackSpeedPatch.kt, PictureInPicturePatch.kt, VideoQualityPatch.kt, StillWatchingPatch.kt, SkipLengthPatch.kt
│   ├── pro/      RemoveAdsPatch.kt, UnlockPremiumPatch.kt
│   ├── theme/    Fingerprints.kt, TrueBlackOledPatch.kt
│   ├── ui/       HomeScreenPatch.kt, PatchSettingsPatch.kt (shared), HidePremiumPromosPatch.kt, NoNagsPatch.kt, RotationPatch.kt, DeveloperMenuPatch.kt
│   └── shared/   Constants.kt, AppCode.kt (finds code by source file), Methods.kt (edits and stubs)
├── childgrowthtracker/
│   ├── microg/   Fingerprints.kt, MicroGSignInPatch.kt, MicroGStrings.kt
│   ├── misc/     PairIpBypassPatch.kt (+ fingerprint), InstallValidationPatch.kt, DisableTelemetryPatch.kt, SkipReviewPromptPatch.kt, FixUnexpectedLogoutsPatch.kt
│   ├── pro/      UnlockPaidFeaturesPatch.kt (+ fingerprints)
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt (compatibility declaration), AppPreferences.kt (preference overrides)
├── tunein/
│   ├── misc/     PairIpStripPatch.kt, PatchSettings.kt (shared), StartTabPatch.kt, HideHomeRowsPatch.kt, KeepScreenOnPatch.kt, SleepTimerPatch.kt
│   ├── pro/      Fingerprints.kt, UnlockPremiumPatch.kt, StationShortcutsPatch.kt, QolPatch.kt, BlockTelemetryPatch.kt, DeveloperSettingsPatch.kt
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt
├── logicgames/
│   ├── pro/      RemoveAdsPatch.kt, QolPatch.kt (+ AssembliesBlob.kt shared blob editing, Fingerprints.kt; patches assemblies/assemblies.blob + manifest, hooks insets helper)
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt
├── codewords/
│   ├── pro/      UnlockAllPuzzlesPatch.kt, RemoveAdsPatch.kt (+ fingerprints)
│   ├── theme/    TrueBlackOledPatch.kt (+ fingerprints)
│   └── shared/   Constants.kt
├── unolingo/
│   ├── misc/     Runtime.kt, PlayPatches.kt, InterfacePatches.kt
│   ├── theme/    DarkThemePatch.kt
│   ├── pro/      UnlockAllPuzzlesPatch.kt (+ fingerprints)
│   └── shared/   Constants.kt
└── weathernetwork/
    ├── misc/     PairIpStripPatch.kt, PairIp8Strip.kt, PairIp8NativePatcher.kt, PairIp8Trampolines.kt, PairIp8Virtualized.kt, PairipNativeLibraryPatcher.kt, NativeElfPatcher.kt, DisableTelemetryPatch.kt, NoNagsPatch.kt, SkipSplashDelayPatch.kt, SkipPrivacyConsentPatch.kt, PatchSettingsPatch.kt, RuntimePatch.kt
    ├── pro/      RemoveAdsPatch.kt, HideSubscriptionPatch.kt, Fingerprints.kt
    └── shared/   Constants.kt, HermesBundle.kt, Methods.kt
```

## 7. Updating the phone without losing data

Example for Child Growth Tracker; apply the same principles to the other apps.

- Keep the **same signing key** for every update. If you patch on the phone with Morphe Manager, its keystore is reused automatically. Do not switch between a Manager-signed build and a desktop-CLI-signed build without uninstalling.
- Patching the **original package** (`com.abqappsource.childgrowthtracker`) means the Play Store version must be uninstalled once before installing the patched original package. Cloud sync restores the data after sign-in.
- Future updates to the original package install directly over the previous patched build (same package + same key), keeping local data and MicroG login.
- Test a new app version as a **clone** (`.morphe`) before touching the working original-package install if you want a safety buffer.
- Keep a deduplicated CSV export before any migration or uninstall.
