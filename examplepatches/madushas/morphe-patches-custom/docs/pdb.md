# Pdb (`pdb.app`)

From-scratch Morphe patch set for **Pdb: Personality & Friends** — the MBTI /
Enneagram pen-pal social app.

## Verified target

Only **2.145.0** (versionCode **2800**) is targeted now. Previous targets
(2.135.1, 2.143.0, 2.144.0) were dropped as part of the rebuild.

| Field | Value |
|---|---|
| Package | `pdb.app` |
| Label | Pdb: Personality & Friends |
| Version | 2.145.0 (versionCode 2800) |
| minSdk / targetSdk | 29 / 37 |
| Input | APKS: `base.apk` + `split_config.arm64_v8a.apk` + density/locale splits |
| Signer SHA-256 | `1343aefb759cd892c9c84523d34544cae6881e6c01d2f7b162837b43c73723df` (`CN=pdb, OU=16songs`) |
| Signer SHA-1 | `C2E08ED0BC51BAFE0576E317336F2C244335577E` (used by MicroG identity metadata) |
| Source of the target | Local APKS fixture (verified against the metadata above; not in git) |

## Fresh 2.145.0 analysis

### Stack, obfuscation, native code, protections

* Kotlin/Java Android app, R8-obfuscated except kept `pdb.app.*` classes (for
  example `pdb.app.App`, `pdb.app.LauncherActivity`,
  `pdb.app.user.appsetting.AppSettingActivity`, `pdb.app.tweak.*`) and
  `com.pairip.*`. Pdb's own profile/repo models (for example
  `pdb.app.repo.user.BasicUser`) stay named.
* PairIP is the **license-check-only (lite)** variant: the manifest Application is
  `com.pairip.application.Application` extending `pdb.app.App`, with
  `LicenseActivity`, `CHECK_LICENSE`, and `LicenseClient.checkLicense()` at startup.
  There is no PairIP DEX VM/VMRunner or native PairIP library.
* No certificate pinning was found in the app's networking stack (plain OkHttp/
  Retrofit); common Morphe certificate-pinning patches remain available from the
  shared catalogue if a future build changes that.
* Root/emulator/hook checks are not a primary gate. The visible anti-tamper is the
  app's own `LocalSecurityManager` (obfuscated class found by its log-tag string):
  it checks the installer package (`getInstallSourceInfo`/
  `getInstallerPackageName`) and apk contents signers (`getApkContentsSigners`) and
  raises "Unauthorized install"/"Invalid Device" / `BannedAlert` on a re-signed
  standalone build. Server `/api/v2/integrity` with Play Integrity attestation
  still exists and stays server-authoritative.
* Backend hosts: `api.personality-database.com` / `personality-database.com` and
  `metrics.personality-database.com`; realtime chat uses Centrifugo WebSocket
  (`chatCentrifugoWsUrl`), push via Firebase Messaging. Auth is classic Google
  Sign-In (`GoogleSignInOptions` with `requestIdToken` for server client
  `525360879715-3kfn0tge3t1nouvk9ol5jgaiv2rtp0s9.apps.googleusercontent.com`,
  launching `SignInHubActivity` through `GoogleSignInClient.getSignInIntent`)
  plus **email verification** (available behind the login screen's *More* button).
* Native code: base APK bundles MMKV as `assets/libmmkv_32.so` / `assets/libmmkv_64.so`
  (ARM32/AArch64) and copies `libmmkv_64.so` to `files/mmkv_1_3_14_64.so` at startup;
  the `arm64-v8a` split also carries `lib/arm64-v8a/libmmkv.so`, Crashlytics, PGL,
  TensorFlow Lite, etc. Other splits carry density/resources only. The base
  manifest has `android:requiredSplitTypes="base__abi,base__density"`.

### Auth (honest limits)

Pdb uses classic Play Services Google Sign-In (`GoogleSignInOptions` +
`SignInHubActivity`), not Android 14 Credential Manager. The patched build includes
the default-on **Google Sign-In support** patch, which composes the shared
`GmsCore support (MicroG)` patch (original-certificate SHA-1 metadata
`C2E08ED0BC51BAFE0576E317336F2C244335577E`, package visibility, account permissions
and GMS package/action rewrites) and returns success from Pdb's bundled Play
Services availability check so `GoogleSignInClient.getSignInIntent()` opens MicroG's
account picker.

Requirements and limits:

* Install a MicroG/gmsCore fork (`app.morphe.android.gms` by default) with a
  signed-in Google account and grant the requested account permissions. Without
  MicroG, *Continue with Google* still fails after re-signing because real GMS
  rejects the new signing identity.
* Google and Pdb server-side token/account checks still apply; no server-side unlock
  or account bypass is shipped.
* **Email verification** remains an independent fallback and works without MicroG.

### Monetization / premium boundary

Pdb's `isProUser()` is located by its developer backdoor preference
`mockIsProUser`; the local `ProStatus` model is located by its generated
`toString()` literal `ProStatus(isPro=`. With **Mock Pro (client-side)**:

* Client-side UI gates, pro badges and client-gated perks follow the forced flag.
* **Server-authoritative checks do not:** premium Soul filters
  (`PUT /api/v2/irl/feeds/filters` can answer "need to be pro user"), coins/boosts,
  personality type unlock (`POST /api/v2/profiles/{id}/type_unlock`), some AI/usage
  limits and Google Play Billing subscription state remain on the server. A fake
  client response would only desync state; no server-side bypass is shipped or
  claimed.
* The app's own hidden offers/flags (for example `forceShowOffer`) can still show
  Pdb's real trial/paywall sheet; a trial completed through Play Billing confirms
  Pro on the server for real.

### Ads, telemetry, and trackers

* Ads: Google Mobile Ads (`MobileAdsInitProvider` + `AdService`), AppLovin
  (`AppLovinInitProvider`), Vungle (`VungleProvider`), Yandex Ads
  (`YandexAdsInitializeProvider`), Unity Ads `AdsSdkInitializer` via
  `androidx.startup`, and Pdb's own `yads` module (`isADLibDisabled` preference).
  **Remove ads** disables the providers/service/startup entry and writes
  `isADLibDisabled=true` only while the patch is installed and Pdb is not paused.
* Third-party telemetry: Firebase Analytics measurement components, Yandex
  AppMetrica provider/service (the `com.google.android.gms`-backed provider uses
  the Yandex attribution id), Firebase Crashlytics/Performance/In-App Messaging.
  Components that Pdb calls at startup (Crashlytics) are kept loadable and opted out
  through official meta-data; Firebase Messaging/push stays enabled.
  Ad-identifier permissions (`AD_ID`, `ACCESS_ADSERVICES_*`,
  `BIND_GET_INSTALL_REFERRER_SERVICE`, `com.amazon.privacypass.ATTEST`) are removed.
* First-party analytics: `https://metrics.personality-database.com/metrics/ab`
  (A/B) and `/metrics/user_events/batch/v2` (user events). **Disable first-party
  analytics** short-circuits the two suspend call sites (replacing their bodies with
  an immediate `kotlin.Unit` return using the app's own Unit singleton field), so no
  upload request is executed. Account/chat/Soul/premium endpoints are untouched.
  Server-side A/B assignment may differ while uploads are stopped.

### Hidden features and QoL opportunities found

Pdb has a native hidden **Tweaks** screen (tapping the version row 4× in Settings)
and its own developer preferences in `<pkg>_preferences`: `mockIsProUser`,
`isADLibDisabled`, `disableIRLMarkRead`, `ignoreIRLMore`, `rememberGoogleAuth`,
`forceShowOffer`, `apiIsStaging`, `showFullError`, `imConnectToast`, `forceEnglish`,
`fileLogLevel`, `mockFeedCountryCode`, `whiteListHost`, `mockBubbleEntranceURL`,
`mockLatLng`, `debugInstantChatUserId`. The new **Morphe settings** screen exposes
the useful ones as typed switches/text overrides and writes them through
`PdbStartup` only when the patch is installed and not paused. Client-side visitor
throttle (`visitsViewCount`/`visitsCardClickCount`, 3/hour, with
`visitPopupDate`/`visitPopupCount`) and daily IRL/Soul counters in MMKV are covered
by **No profile-visitor limit** and the Limits tools. Soul feed likes (`irlTotalLiked`
+ `vote`) feed a local on-device **Soul history** (useful because Pdb's server feed
window is short).

## Patch set (2.145.0)

All default patches are selected by default; the optional ones are off by default.

| Patch | Default | What it does |
|---|---|---|
| **Allow standalone install (split-less APK)** | ✅ | Removes `android:requiredSplitTypes="base__abi,base__density"` from the base manifest so the single rebuilt base APK installs without the Play split bundle. Fails closed if the attribute is absent. |
| **Bypass PairIP license check** | ✅ | Restores `pdb.app.App` as the manifest Application, removes `LicenseActivity`/`CHECK_LICENSE`, and neuters `LicenseClient` local/binder checks through the shared `pairIPManifestPatch`/`killPairIpFull` path. |
| **Disable first-party analytics** | ✅ | Stops Pdb's metrics `/metrics/ab` and `/metrics/user_events/batch/v2` uploads by short-circuiting the two suspend call sites to immediate `Unit`. |
| **Disable local install & signature gate** | ✅ | Neutralises `LocalSecurityManager`'s install-source and `getApkContentsSigners` probes so re-signed builds do not self-flag as tampered. Server `/api/v2/integrity` is untouched. |
| **Disable third-party trackers** | ✅ | Disables Google Analytics measurement and AppMetrica components, applies Firebase analytics/perf/Crashlytics/IAM opt-out meta-data, and removes ad-identifier/attribution permissions. Keeps Firebase Messaging/FirebaseInitProvider. |
| **Fix app icon** | ✅ | Restores a visible adaptive icon: the base ships `<foreground android:drawable="@null">`; points `ic_logo`/`ic_logo_round` at Pdb's own `@drawable/img_big_logo`. |
| **Google Sign-In support** | ✅ | Composes shared `GmsCore support (MicroG)` (original cert SHA-1, package visibility, account permissions, GMS rewrites, startup check) and forces Pdb's Play Services availability check to return success so classic `SignInHubActivity` opens MicroG's account picker. Requires MicroG with a signed-in Google account; server-side account checks still apply. |
| **Mock Pro (client-side)** | ✅ | Forces `isProUser()` true, all zero-arg boolean `ProStatus` getters true, and writes `mockIsProUser=true` at startup only while installed/unpaused. Client-side only; server entitlements still refuse. |
| **Morphe settings** | ✅ | Injects a native `Morphe settings` `ActionCell` row at the top of `fragment_app_setting.xml`, registers `PdbSettingsActivity`/`SoulHistoryActivity`/`PdbInitProvider` only (no main-screen FAB, no FAB controller), and publishes the launcher long-press shortcut. |
| **No profile-visitor limit** | ✅ | Swaps Pdb's `viewCount >= 3 \|\| clickCount >= 3` visitor comparison for `PdbLimits.visitorLimitReached`, controlled by the default-off Morphe switch. Client-side only. |
| **Remove ads** | ✅ | Disables GMS/AppLovin/Vungle/Yandex ad init providers, GMS `AdService`, Unity Ads startup meta-data and `AD_MANAGER_APP`; writes `isADLibDisabled` at startup while installed/unpaused. |
| **Show profile IDs on names** | ✅ | Wraps every concrete implementor of Pdb's `name()`/`getId()` profile interfaces (two interfaces, ten implementors in 2.145.0) to append badges and `#id`; controlled by the default-on switch. |
| **Soul history** | ✅ | Hooks the Soul vote path (`irlTotalLiked` + `vote`) and the profile-name wrapper to record seen/liked Soul profiles in a capped local history; controlled by the default-on switch. Local only. |
| **Relocate runtime MMKV copy** | ❌ optional | Renames the extracted MMKV copy prefix (`mmkv_1_3_14_` → `mmkv_1_3_14x`) so a stale ABI copy cannot be loaded after an emulator/device switch. Harmless on clean devices. |

Removed legacy Pdb files: the old `PdbExtrasActivity` / injected preference-screen
menu, `PdbBubble`/`PdbMenu`/`PdbNav` floating FAB and tools screen, `PdbIcons` alias
switcher, old profile-chat entry anchor patch, old `PdbFingerprints` and old
multi-version anchors/tests. None of those are carried forward blindly.

## Settings entry points

Following `docs/SETTINGS-ENTRY-POINTS.md`:

* **In-app:** a native `Morphe settings` row (`@+id/morphe_settings_entry`) at the
  top of Pdb's own Settings layout, wired from the settings fragment's
  `onViewCreated(View, Bundle)` (class found by the ViewBinding debug literal
  `getBinding()Lpdb/app/user/databinding/FragmentAppSettingBinding;`, method by
  framework signature).
* **Launcher:** dynamic long-press shortcut `morphe_settings` published by
  `PdbInitProvider` (verified via `cmd shortcut get-shortcuts`), opening
  `app.template.extension.pdb.PdbSettingsActivity`. The shared `MorpheShortcut`
  compares an existing `morphe_settings` shortcut's action/component against the
  current target and republishes it (and best-effort updates a pinned copy) when the
  activity changes, so upgraded installs no longer keep the removed
  `PdbExtrasActivity` target.
* **No FAB on Pdb's main/home/login screen.** The shared FAB controller/provider is
  deliberately not registered for Pdb.

`PdbSettingsActivity` uses the shared `MorpheSettingsActivity` grouped-card chrome
with a Pdb-aware light/dark palette (derived from Pdb's MMKV `dark_mode` and the host
configuration). It provides Everyday/Privacy, Hidden app options, Limits, Always-on
build notes, Pause (persisted; static patch-time changes remain installed),
Backup/restore (JSON via the shared settings API), Diagnostics (installed status +
Pdb app preferences) and About/Telegram. `PdbSettingsStatus` records which patches
were actually installed; unselected patches never present as active.

## Anchors / why they are stable

Anchors are structural or app-owned strings; no obfuscated fixture class names are
compiled into patches.

* `pdb.app.App` is kept; PairIP uses `pdb.app.App` as the real application base.
* `mockIsProUser` is Pdb's own developer backdoor preference; the single `Z` method
  containing it is `isProUser()`.
* `ProStatus(isPro=` is generated Kotlin `toString()` output.
* `getBinding()Lpdb/app/user/databinding/FragmentAppSettingBinding;` is a generated
  ViewBinding debug literal in the settings fragment; the hook method is matched by
  framework signature `onViewCreated(View, Bundle)`.
* `visitPopupDate` + `visitPopupCount` uniquely identify the visitor-throttle
  lambda; the comparison is the `const/4 3; if-ge; if-lt` triple, replaced with a
  call to `PdbLimits.visitorLimitReached`.
* `irlTotalLiked` + `vote` uniquely identify the Soul like coroutine.
* `mmkv_1_3_14_` uniquely identifies the MMKV extractor.
* Analytics endpoints are matched by their URL string literals; the Unit singleton
  field is read from the original method's own return tail.
* `LocalSecurityManager` is the app's own log-tag string in the obfuscated security
  helper; the two probes are identified by their framework method references.
* Google Sign-In availability is matched by method shape `(int, Context) -> int`
  plus GMS metadata literals (`com.google.app.id`,
  `com.google.android.gms.version`, `This should never happen.`,
  `MetadataValueReader`) rather than the R8-renamed class/method name; the literals
  survive the shared GmsCore DEX rewrite.

## Signing in

With **Google Sign-In support** installed and MicroG/gmsCore signed in, *Continue with
Google* goes through MicroG's account picker. Google and Pdb server-side account
checks still apply. Without MicroG, use **email verification** (More on the login
screen); Google OAuth fails on a re-signed build because Google checks the package +
certificate SHA-1, and the shared signature spoof only affects reads inside Pdb's
process, not Google's servers.

## Device notes

Pdb is **ARM-only**: MMKV is bundled in `assets/libmmkv_32.so` /
`assets/libmmkv_64.so` and copied to `files/mmkv_1_3_14_64.so` before
`System.load()`. On a real ARM device the standalone patched base works as-is (the
arm64 split is not required for MMKV). On an x86_64 emulator (even one that reports
`ro.product.cpu.abilist=x86_64,arm64-v8a` and has `libndk_translation.so`):

* Installing only the patched base crashes at startup with `UnsatisfiedLinkError:
  "/data/data/pdb.app/files/mmkv_1_3_14_64.so" is for EM_AARCH64 ... instead of
  EM_X86_64` because the emulator process is x86_64. This is the stock Pdb behavior,
  not a patch failure.
* Installing the patched base **together with the original `split_config.arm64_v8a`
  (re-signed with the same test key)** makes the emulator select `arm64-v8a` via
  native bridge (`libndk_translation.so`); `libmmkv.so` then loads from the split and
  Pdb reaches `LoginActivity`. This split is only an emulator workaround and is not
  part of the shipped patch. The optional `Relocate runtime MMKV copy` patch helps
  when a stale extracted copy from another ABI is left behind.

## Verification (2.145.0)

* `morphe-desktop patch --unsigned --validate` on the base APK: **13/13 default
  patches applied, 0 failed**; result JSON has `failedPatches: []`. Patched manifest
  has no `pairip`/`CHECK_LICENSE`/`requiredSplitTypes`, restores `pdb.app.App`,
  registers `PdbSettingsActivity`/`SoulHistoryActivity`/`PdbInitProvider`, no
  `MorpheMenuProvider`, adds `GmsCoreInitProvider`
  (`pdb.app.morphe.gmscore.init`), `app.morphe.android.gms` package visibility,
  `app.morphe.android.gms.SPOOFED_PACKAGE_NAME=pdb.app`,
  `app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE=C2E08ED0BC51BAFE0576E317336F2C244335577E`,
  `app.morphe.MICROG_PACKAGE_NAME=app.morphe.android.gms` and the MicroG account/GSF
  permissions; `res/layout/fragment_app_setting.xml` contains the injected
  `Morphe settings` row; adaptive icon foreground points at `@drawable/img_big_logo`.
  Patched DEX returns `0` from Pdb's availability check, rewrites GMS actions to
  `app.morphe.android.gms`, and embeds the shortcut migration (`needsPublish`,
  `replaceExisting`, `morphe_phaseai_settings` cleanup, `requestPinShortcut`).
* Static apply covers the new Google Sign-In patch and shortcut migration only;
  Google Sign-In through MicroG is not yet exercised on-device with an account.
* Previous baseline local Android 16/API 36 x86_64 emulator (native bridge enabled)
  run before the new patch: installed the signed patched base + re-signed arm64
  split, cold launch reached `pdb.app/.login.LoginActivity` with no FATAL/ANR;
  `PdbStartup` applied preferences; `cmd shortcut get-shortcuts --user 0 pdb.app`
  publishes `morphe_settings`; long-press Pdb icon exposes
  `Morphe settings`, which opens `PdbSettingsActivity` and renders the settings rows
  with no crash. Not verified: authenticated flows, IAP, push, or server-side
  entitlements (no account used).
