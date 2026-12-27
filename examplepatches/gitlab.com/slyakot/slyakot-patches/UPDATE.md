# Maintainer guide: updating patches and building releases

This document is for maintaining the patch bundle. End-user instructions live in
[README.md](README.md). The bundle supports multiple apps (Child Growth Tracker, Codewords,
LogicGames, TuneIn Radio, Unolingo); each app has its own package under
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
- LogicGames: `scripts/latest-logicgames-version.txt` (and `latest-logicgames2-version.txt`,
  `latest-logicgames3-version.txt`, `latest-logicgames4-version.txt`,
  `latest-logicgames5-version.txt`, `latest-parksseasons-version.txt`,
  `latest-townandcountry-version.txt` for the rest of the LogicGames family)
- Unolingo: `scripts/latest-unolingo-version.txt`
- Codewords: `scripts/latest-codewords-version.txt`

When a store reports a different version, it opens (or reuses) a GitLab issue per
app titled `App update available: <app> <version>`.

The issue is created with the maintainer's own token, and GitLab does not email people
about their own activity by default. To get the email, turn on **Receive notifications
about your own activity** under
[Preferences → Notifications](https://gitlab.com/-/profile/notifications).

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

Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm`. A `.apk+` bundle is a zip containing
`base.apk`, `split_config.*.apk`, `icon.png` and `apk+.json`; repack it as an `.xapk` by adding a
`manifest.json` (see the existing `ChildGrowthTracker_A.2026.11.12_arm64_v8a.xapk` in `dist/` as
a template) and renaming the split files to `config.<qualifier>.apk`.

### 4.2 Check and update the patches, per app

Decompile the new APK with jadx and/or apktool, then check the references each app's
patches depend on:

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
- **TuneIn** `40.0` only (R8-obfuscated):
  - **Unlock Premium**: `Lft/K;->isSubscribed()Z` (forced true), `Lft/K;->canSubscribe(...)` (forced false), `LVi/c;->getRankings` (both overloads forced null to disable `AdRanker`), `UpsellForwardActivity` / `UpsellWebViewActivity` (finish immediately), compact prompt banner collapse (`Lys/f;->onBind` + `row_view_model_compact_prompt_cell.xml`), browse/feed premium section filters (`LRr/b;->toUiData`, `LUo/c;->updateVisibleItems`), server-side `is_preroll` stripping (`LUj/p$a;->onResponseSuccess`, `LBk/b;->a`/`b`, `Lkk/b;->createPlaylist`/`createBumperPlaylist`), and broadcaster SSAI User-Agent override (`LG3/b;->open` → `StreamRequestHelper.resolveUserAgent`).
  - **True black OLED**: `tunein/theme/TrueBlackOledPatch.kt` (`res/values-night/colors.xml` + `Lft/h;->getTheme()Lft/g;` default fallback changed from `LIGHT` to `USE_SYSTEM`).
  - **Station home shortcuts**: `LUs/D;->showPopup` and `onMenuItemClick` → `StationShortcutHelper.pinShortcut` (`extensions/extension`, composites artwork inside the adaptive icon safe zone on a border-matched background).
  - **Skip walls & prompts**: `Lwt/a;->shouldShowRegWallPlayAction`, `Lwt/b;->maybeShowRegWallAfterFavoriteAdd`, `LXt/c;->invoke` (tags Profile's explicit `LOGIN / SIGN UP` intent), `RegWallActivity.onCreate` (allows tagged explicit logins through; skips unprompted walls with `0x14000000` flags), `Lft/s;->inAppUpdatesEnabled`, `Lct/d;` ratings gates, `SplashScreenFragment.startAnimation`, `LCk/b;->isAutoPlayEnabled` (reads `player.autoplay.flow.setting` with default `true`), `Lnt/n;->onChanged` + `LDq/l;->access$displayUi` + `LDq/k;->invoke` (card-less background autoplay).
  - **Block telemetry & tracking**: TuneIn event bus (`Lip/f;`, `Lwp/a;`, `Lzp/e;`), local metrics (`Ldp/g;`, `Lnp/a;`, `Lnp/e;`), legacy/listening/stream/attribution reporters (`Ltunein/analytics/c;`, `Lyk/A;`, `WorkManagerListeningReporter`, `Lyk/x$c;`, `DurableAttributionReporter`), third-party SDKs (Comscore `Lhp/a;`, `CrashReporter` `Ltunein/analytics/b$a;`, Braze `Ldp/k;`/`Lkj/b;`/`Llj/b;`/`BrazeConsentPropertyWorker`, Branch `LVs/c;`/`Ljj/d;`, Lotame `LXo/e;`, OneTrust CMP `Lvj/e;`, OM SDK `LIq/f;`/`Lft/s;->isOmSdkAdsTrackingEnabled`, AdSwizz `LDp/b;`, Amazon APS `LDi/d;`, AppLovin MAX `LHi/b;`, GAM `Lzi/c;`, Facebook `AppEventsLoggerImpl$Companion.activateApp`, AdServices `Lj5/b$a;->obtain`), ad-targeting IDs (`Lft/b;`, `Lck/b;` — leaving `isPassLocationEnabled()` untouched for Local Radio), plus `AndroidManifest.xml` provider/service/receiver disabling and Firebase/Facebook opt-out `<meta-data>`.
  - **Unlock developer settings**: `DeveloperSettings.getEnableDevPrefs()` (`Lft/o;`) forced true so `Lrt/s;->onCreatePreferences` loads `dev_preferences.xml` without changing `isDev()`.
  - Newer versions (41+) are deliberately not targeted: their native `libpairipcore.so` PairIP check prevents re-signed builds from starting at all — see README.md. Do not add them back without a working native-level approach.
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

## 6. Project layout

```text
extensions/extension/src/main/java/io/github/slyakotdev/extension/
├── codewords/    ThemeHelper.java
├── logicgames/   InsetsHelper.java
└── tunein/       StationShortcutHelper.java, StreamRequestHelper.java

patches/src/main/kotlin/io/github/slyakotdev/patches/
├── childgrowthtracker/
│   ├── microg/   Fingerprints.kt, MicroGSignInPatch.kt, MicroGStrings.kt
│   ├── misc/     PairIpBypassPatch.kt (+ fingerprint), InstallValidationPatch.kt, DisableTelemetryPatch.kt, SkipReviewPromptPatch.kt, FixUnexpectedLogoutsPatch.kt
│   ├── pro/      UnlockPaidFeaturesPatch.kt (+ fingerprints)
│   ├── theme/    TrueBlackOledPatch.kt
│   └── shared/   Constants.kt (compatibility declaration), AppPreferences.kt (preference overrides)
├── tunein/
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
└── unolingo/
    ├── misc/     Runtime.kt, PlayPatches.kt, InterfacePatches.kt
    ├── theme/    DarkThemePatch.kt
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
