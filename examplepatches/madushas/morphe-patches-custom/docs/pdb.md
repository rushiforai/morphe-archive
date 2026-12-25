# Pdb (`pdb.app`)

Morphe patches for **Pdb: Personality & Friends** — the MBTI / Enneagram pen-pal
social app.

Verified targets: **2.144.0** (versionCode **2793**), **2.143.0** (versionCode **2785**) and **2.135.1**
(versionCode **2709**). See *2.143.0 re-anchor* below for the anchor audit; 2.144.0 moves the app-scoped base activity to `Lje1;`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Mock Pro (client-side)** | ✅ | Forces `isProUser()` true + local `ProStatus` → client-gated perks open. Server-validated entitlements still refuse (honest limitation). |
| **Bypass PairIP license check** | ✅ | Pdb uses the *license-check-only* PairIP variant. Replaces `com.pairip.application.Application` with the real `pdb.app.App`, removes `LicenseActivity` + `CHECK_LICENSE`, and no-ops `LicenseClient`. |
| **Remove ads** | ✅ | Disables the ad SDK init providers (GMS, AppLovin, Vungle, Yandex) and, via the feature menu, sets the app's own `isADLibDisabled`. |
| **Allow standalone install (split-less APK)** | ✅ | `pdb_original.apk` is the App Bundle's **base** APK (`requiredSplitTypes="base__abi,base__density"`), which cannot install alone. This removes the split requirement so the single patched APK installs. |
| **Pdb Extras feature menu** | ✅ | Injects a **“Morphe — Pdb Extras”** section into Pdb's built-in Tweaks screen (Settings → tap the version row 4×) — 10 switches + 5 text overrides plus an *Extras tools* screen (JSON export / import, diagnostics, presets, any-preference writer, chat data, MMKV identity controls). |

Optional (shown for all apps, disabled by default): **Spoof app signature**,
**Spoof install source**, **Spoof Widevine / DRM**. Enable if a future build adds
a tamper check.

## Verified build

`pdb_original.apk` → `pdb_patched.apk` (the 5 patches above, no optional ones):

```
size    45,639,072 bytes
sha256  64112bfb774cb829ed0461cda7621a315aaaf6a8f15f1b879a828e997d56960b
```

`pdbverify pdb_patched.apk` → `RESULT: PASS` (manifest, injected preferences, DEX,
4 ad providers off, no PairIP left), and on device the app installs, launches with
`I/PdbExtras: extras applied: mockPro=true adOff=true …` and shows the injected
menu in Pdb's own Tweaks screen.

## Signing in

Pdb offers two ways in: **Continue with Google** and **Continue with email
verification** (hidden behind the *More* button on the login screen).

* **Use email verification on a patched install.** Google binds an OAuth client to
  the app's `packageName` + **signing-certificate SHA-1**, and Morphe has to re-sign
  the APK with a different key. Google's servers therefore reject *Continue with
  Google* with:

  ```
  This android application is not registered to use OAuth2.0, please confirm the
  package name and SHA-1 certificate fingerprint match what you registered ...
  ```

  This check runs **inside Google Play services** (a different process), so it cannot
  be fixed by the shared *Spoof app signature* patch, which only affects signature
  reads inside the app's own process. Making Google sign-in work would require the
  original signing key, or a ROM-level / MicroG signature-spoofing setup.

* Email verification is unaffected, so use it. The security code is sent to the
  address you enter.

## Device notes

Pdb is an **ARM-only** app. Its only native libraries are the MMKV binaries bundled
inside `assets/` (`libmmkv_32.so`, `libmmkv_64.so` — ARM32 / AArch64). At startup the
app extracts the 64-bit one and `System.load()`s it, so:

* On a real ARM device it works as-is.
* On an **x86_64 emulator** it only works when the image provides ARM64 translation
  (`ro.dalvik.vm.native.bridge=libndk_translation.so`) **and** Android assigns the app
  `primaryCpuAbi=arm64-v8a`. That is achieved by adding `lib/arm64-v8a/libmmkv.so` to
  the APK. The `pdbdevice` test script does this automatically; it is not part of the
  shipped patch (real devices do not need it).

## How it works

Pdb's own code is R8-obfuscated on every release, so the patches anchor on stable
signal instead of class names:

* `isProUser()` (obfuscated `zdf.V()Z`) is found by the developer backdoor string
  **`mockIsProUser`** it reads. Returning `true` covers all 17 premium call sites.
* `ProStatus` (obfuscated `l5b`) is found by its `toString()` literal
  **`ProStatus(isPro=`**; its boolean getters are forced true.
* `pdb.app.App`, `pdb.app.tweak.*`, `pdb.app.billing.*` and `com.pairip.*` are
  **kept** (non-obfuscated) class names and are used where possible.

## Feature menu

The menu reuses Pdb's **existing** Tweaks screen (a standard
`PreferenceFragmentCompat` backed by `res/xml/root_preferences.xml`, reachable from
Settings). We append a `Morphe — Pdb Extras` category and register a startup content
provider **and** an `attachBaseContext` hook in `pdb.app.App` that apply the switches
to the app's own preference store (`<pkg>_preferences`).

The extension lives in `extensions/extension/src/main/java/app/template/extension/pdb/`:

* `PdbInitProvider` / `PdbStartup` — apply defaults early.
* `PdbSettings` — key constants + prefs helper.
* `PdbTools` — the actions (JSON export/import, diagnostics, preset, reset).
* `PdbExtrasActivity` — the tools screen (plain framework widgets).

### Why the menu is flat

Pdb's Tweaks host fragment (`pdb.app.tweak.TweaksActivity$a`) implements neither
`OnPreferenceStartScreenCallback` (nested screens) nor
`OnPreferenceStartFragmentCallback` (`android:fragment` rows), and it does not
override `onPreferenceTreeClick`. Verified on device: tapping such a row only logs
`onPreferenceStartFragment is not implemented in the parent activity …` and nothing
opens. So the menu is built from the two row types that do work:

* **Switches are injected directly into the `PreferenceCategory`** — a
  `SwitchPreference` toggles inside `Preference.onClick()`, before the host is
  consulted, so it never needs host support.
* **The tools row is a plain `Preference` carrying an `<intent>`** to
  `app.template.extension.pdb.PdbExtrasActivity`, which the platform handles inside
  `Preference.performClick()`. The activity builds its screen from plain framework
  widgets, so the extension stays free of any AndroidX dependency. (An
  `AlertDialog.Builder#setItems` list is *also* inert here: the app's
  `alertDialogTheme` layout has no list panel, so only the title and message draw.)

### Opening the Extras screen

1. Sign in (email-verification flow — see below).
2. Open **Settings** (gear icon on the profile screen).
3. The **“Pdb Extras — settings, tools & unlocks”** row is at the **very top** of the
   list. Tap it: that is the whole extras screen (toggles, text overrides, tools,
   identity controls).
4. The bottom of that screen has **“Open native dev screen (Tweaks)”** — a plain
   button into Pdb's own hidden developer menu, which the stock app only reaches by
   tapping the version row 4 times (that gesture still works too).

### Always-on unlocks (no switch)

Premium and ad removal are **patch-time, always on** — they are forced by the
bytecode patches (`Unlock Pro`, `Remove ads`) plus two unconditional startup
writes, so there is nothing to toggle and nothing to forget:

| Unlock | How |
|---|---|
| All Pro entitlements | `zdf.V()` + the `ProStatus` getters forced `true` at patch time; `mockIsProUser` written on every start |
| No ads | Ad-SDK init providers disabled in the manifest at patch time; `isADLibDisabled` written on every start |

**What cannot be unlocked client-side.** A few flows stay locked with a server
*unauthorized* error — notably **changing the preferred personality types**
(`POST /api/v2/profiles/{id}/type_unlock`) and **region / virtual travel** feeds.
Those screens pass the client gate (the app really sends the request), but the
Pdb **server** checks the account's subscription record and answers 401/403. The
local `ProStatus.subscriptionBackendConfirmed` flag is already forced `true`, yet
the server only trusts its own billing record. No client patch can change that
answer; faking the response would only desync (the server-side state never
changes). The one honest lever is the app's own **free-trial offer** — the
*Force offer sheet (dev)* toggle makes Pdb show its offer/paywall sheet, and a
trial that completes through Google Play Billing makes the backend confirm Pro
for real (`kzd` then sets `subscriptionBackendConfirmed` from the purchase).

### Trackers

The *Disable trackers* patch (default-on) removes third-party telemetry at the
manifest level:

| Tracker | What happens |
|---|---|
| Google Analytics measurement (receiver, service, job service) | `android:enabled="false"` — no usage events or install pings |
| Yandex AppMetrica (preload provider, services) | disabled — the telemetry service cannot run |
| Firebase Crashlytics (3 registrars) | registered (the app calls `getInstance()` at startup — removing them crashes the app), but data collection is switched off via the official `firebase_crashlytics_collection_enabled=false` opt-out |

Kept on purpose: `FirebaseInitProvider` and the Firebase messaging receiver, so
sign-in and push notifications keep working. Remaining first-party telemetry: the
app's own A/B metrics endpoint (`metrics.personality-database.com/metrics/ab`)
is called from four obfuscated suspend functions; it is app-owned analytics, not
a third-party tracker, and is not touched.

### Switches

Every switch writes an explicit `true`/`false` to a preference **the app itself
reads**, so switching one off really reverts it on the next launch. Only things
you may want to change later are switches.

| Menu switch | Pdb preference |
|---|---|
| Read receipts off | `disableIRLMarkRead` |
| Ignore IRL “see more” | `ignoreIRLMore` |
| Stay signed in | `rememberGoogleAuth` |
| Force offer sheet (dev) | `forceShowOffer` |
| Use staging backend (dev) | `apiIsStaging` |
| Show full error messages | `showFullError` |
| Stream connect toast | `imConnectToast` |
| Force English | `forceEnglish` |
| Verbose file logging | `fileLogLevel` (`4` = info) |
| Pause Morphe Extras | *(extension-only)* |

Text fields (cleared = off): `morphe_geo_country` → `mockFeedCountryCode`,
`morphe_whitelist_host` → `whiteListHost`, `morphe_bubble_url` →
`mockBubbleEntranceURL`, `morphe_mock_latlng` → `mockLatLng`,
`morphe_instant_chat_user` → `debugInstantChatUserId`.

The values are written to the same `<pkg>_preferences` file the app's own Tweaks
screen edits, so Pdb's own switches mirror them 1:1 — e.g. `mockIsProUser` shows as
Pdb's *“Mock you as pro user”* toggle switched **on** at runtime.

“Extras tools” opens a screen with JSON export/import through the clipboard, a full
diagnostics report, a maximum-privacy preset, a reset, an any-preference writer,
read-only chat/visitor data from Pdb's SQLite files, and the MMKV identity /
realtime-socket controls.

## Rebuilding for a new Pdb version

1. Update `PDB_COMPATIBILITY` targets in `shared/Constants.kt`.
2. Re-verify the string anchors (`mockIsProUser`, `ProStatus(isPro=`,
   `irlTotalLiked` + `vote`, `visitPopupDate` + `visitPopupCount`), the kept
   classes (`pdb.app.App`, `pdb.app.HomeActivity`, `pdb.app.tweak.TweaksActivity$a`,
   `pdb.app.user.UserProfileActivity`, `pdb.app.user.appsetting.AppSettingActivity`)
   and the resource ids (`ic_menu_group_chat`, `gray_01`, `img_big_logo`,
   `fragment_app_setting.xml` + `@id/contentLayout`).
3. Census `.super` over `pdb/app/**` for the base activity
   (`ui/HomeBubblePatch.kt` → `BASE_ACTIVITY_TYPE`) — it is R8-renamed every release.
4. Rebuild the bundle and test the launches + premium toggles.

Run `./scripts/verify-bundle.sh` (tests + check + `buildAndroid` + `verifyBundle`),
then patch the fixture with the built MPP. `patches/src/test/.../pdb/PdbReanchorTest.kt`
pins every anchor token and re-resolves the row/host/capture chain against a decoded
fixture, so a silent drift breaks the build instead of shipping.

## 2.143.0 re-anchor (2026-12-18)

Fixture: `pdbee-mbti-friends-chat-2-143-0.xapk` → base APK `pdb.app.apk`,
versionName **2.143.0**, versionCode **2785**, 5 dex (was 6 in 2.135.1).
Registered as `AppTarget("2.143.0", 2785)`; 2.135.1 kept.

### Anchor audit

| Anchor | 2.135.1 | 2.143.0 | Verdict |
|---|---|---|---|
| `isProUser()` | `dqg`/`zdf` family, `mockIsProUser` | `smali_classes5/dqg.smali` `→ U0/V` … `V()Z` reads `mockIsProUser` | **held** (string filter) |
| `ProStatus` `toString()` | `l5b` | `p9c.smali` — `ProStatus(isPro=` | **held** |
| Application hook | `Lpdb/app/App;` `attachBaseContext(Context)` `.locals 0` | same class, `.locals 0`, `invoke-super` then `sput-object … Ljg0;->a` | **held** |
| Tweaks fragment | `Lpdb/app/tweak/TweaksActivity$a;` `onSharedPreferenceChanged` | same | **held** |
| Settings fragment | `getBinding()Lpdb/app/user/databinding/FragmentAppSettingBinding;` | `pi0.smali`; the only `V(View,Bundle)` there is `W(...)` | **held** |
| Soul like path | `V` method with `irlTotalLiked` + `vote` | `zg7.o(Lqdc;Lwue;)V` holds both | **held** |
| Visitor limit | `invoke()Ljava/lang/Object;` with `visitPopupDate` + `visitPopupCount`, then `const/4 3 + if-ge + if-lt` | `rvg.invoke()Ljava/lang/Object;` (both literals) keeps `const/4 v3,0x3 / if-ge / if-lt`; `vvg` is the host fragment | **held** |
| MMKV relocate | `mmkv_1_3_14_` in a `V` method | `su8.smali` | **held** |
| Profile-id interface | abstract `name()`+`getId()` | 2 interfaces (`Lnqg;`, `Lvn1;`) — the patch unions all implementors | **held** (widened to 2 interfaces) |
| Manifest: PairIP app class, `LicenseActivity`, `CHECK_LICENSE` | present | present; all 4 ad-init providers, all 6 tracker components, `requiredSplitTypes`, `gray_04`, `content_bg_r8`, `@id/contentLayout` present | **held** |
| Extension prefs | 22 keys | all 22 resolve (`root_preferences.xml` / smali literals) | **held** |
| Base activity | `Lez0;` | **`Ljd1;`** — `Lez0;` no longer declares `onCreate(Bundle)V` and has no subclass; 32 `pdb.app` activities extend `Ljd1;` | **drifted → fixed** |
| Profile ⋮ menu row model | `Lcra;` | **`Lqzb;`** (`<init>(ILjava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Integer;II)V`, unique) | **drifted → fixed** |
| Profile menu click dispatcher | `Lm9f;` | **`Ljpg;`** | **drifted → fixed** |
| Profile screen | `Lscf;` (now an unrelated `PixelCopy` callback) | **`Lssg;`** — instantiated by the kept `pdb.app.user.UserProfileActivity` | **drifted → fixed** |
| Chat menu icon | `0x7f0803a5` = `ic_menu_group_chat` | `0x7f0803a5` = `ic_link_new`; `ic_menu_group_chat` is now **`0x7f0803bd`** | **drifted → fixed** |
| `gray_01` colour id | `0x7f0600c4` | `0x7f0600c4` | **held** |

### What was rebuilt

**`soul/ProfileChatEntryPatch.kt`** no longer pins any obfuscated class name. It
walks a chain of stable signals (`soul/ProfileChatAnchors.kt`):

```
pdb.app.user.UserProfileActivity          (kept class — /user/profile/detail route target)
 └─ new-instance → Lssg;                  (the profile fragment; verified to build rows)
      ├─ new-instance Lqzb;               (row model — unique 8-arg constructor)
      └─ Lrzb;->a(List, I, OnClickListener)   (menu host)
           └─ new-instance → Ljpg;        (click capture: case 3, screen in field `d`,
                                            profile id in Lssg;->r0:Ljava/lang/String;)
```

The old 2.135.1 names (`Lscf;` / `Lm9f;` / `Lcra;` / `Ldra;` / `Lfaf;`) are **all
dead** in 2.143.0 — `Lcra;` has no row constructor and `Lm9f;` has no
`onClick(View)`. That is precisely the silent retarget that produced the
v0.5.7 "blank + ANR" bug, so every step now fails closed with a named re-audit
message and the resolved chain is pinned by `PdbReanchorTest`, which re-resolves
it against a decoded fixture.

The patch stays **expert-only** (`default = false`), so it is not in the default
patch run and cannot affect the shipped set.

### Build / patch verification

| Check | Result |
|---|---|
| `:patches:test` | **134 tests, 0 failures, 0 skipped in PdbReanchorTest** (16 new pins, incl. fixture resolution) |
| `:patches:check` | pass |
| `./scripts/verify-bundle.sh` | `Verified patches-1.1.0.mpp: 118 patches, payloads, catalogue and SHA-256` |
| Fixture patch | **12 patches applied, 0 failures** → `pdb_out.apk` (100,648,621 bytes) |
| Patched manifest | `android:name="pdb.app.App"` (PairIP Application replaced), no `com.pairip.*`, no `LicenseActivity`, no `CHECK_LICENSE`, `requiredSplitTypes` removed |
| Ad providers | `MobileAdsInitProvider`, `AppLovinInitProvider` (+ Vungle, Yandex) `android:enabled="false"` |
| Extension | `PdbInitProvider`, `PdbExtrasActivity`, `SoulHistoryActivity` registered; `morphe_extras_entry` present in `fragment_app_setting.xml` |
| Trackers | measurement + AppMetrica components disabled; `firebase_crashlytics_collection_enabled="false"` |
| Device | **skipped — `pdb.app` is already installed on the test device**, and uninstalling the user's app is not allowed |

`killPairIpFull` reports `callerMethods=0` on 2.143.0 — expected: this build ships
the *license-check-only* PairIP variant (no `VMRunner` / `SignatureCheck` /
`StartupLauncher`), and the manifest swap of `com.pairip.application.Application`
→ `pdb.app.App` is what removes the `attachBaseContext` licence call. In the
patched APK `LicenseClient.initializeLicenseCheck` is forced `LOCAL_CHECK_OK` and
`performLocalInstallerCheck` returns `true`; the one rename to note is
`connectToLicensingService` → `bindToLicensingService`, which the pdb patch now
passes as an extra no-op (shared `PairIp.kt` is unchanged).

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Pdb 2.135.1

Fixture: `Pdb 2.135.1` (`pdb.app`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 58, 1 match: 12, 2+ matches: 1, renamed-name anchors: 19</summary>

| Fingerprint | Matches | Renamed-name anchor | Anchor kind |
|---|---:|---|---|
| `Fingerprint(definingClass=LE4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LF4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LG4/a;, name=c, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LH4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=b, returnType=Ljava/util/Map;, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=c, returnType=Z, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/ActivityLifecycleCallback;, name=b, returnType=V, parameters=[Landroid/app/Application;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/network/api/CtApi;, name=h, returnType=Ljava/lang/String;, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/react/CleverTapRnAPI;, name=a, returnType=V, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/appevents/AppEventQueue;, name=h, returnType=V, parameters=[Lcom/facebook/appevents/AccessTokenAppIdPair;, Lcom/facebook` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/internal/FetchedAppSettingsManager;, name=i, returnType=V, parameters=[Landroid/content/Context;, Ljava/lang/String;, Lj` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/application/FirebaseUserUpdater;, name=a, returnType=V, parameters=[Lcom/skillshare/skillshareapi/api/model` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelTracker;, name=a, returnType=V, parameters=[Lcom/skillshare/Skillshare/util` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/toyberman/RNSslPinningModule$2;, name=c, returnType=V, parameters=[Lcom/facebook/react/bridge/WritableMap;, Ljava/lang/String;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lio/sentry/android/core/SentryAndroid;, name=b, returnType=V, parameters=[Landroid/content/Context;, Lio/sentry/android/core/AndroidLo` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=a2, returnType=V, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=c2, returnType=V, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/CustomCertificatePinner;, name=d, returnType=V, parameters=[[Ljava/security/cert/X509Certificate;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lpa1;, name=a, returnType=V, parameters=[Ljava/lang/String;, Ljava/util/Map;])` | 0 | yes | renamed-name |
| `EntitlementInfosMapperFingerprint` | 0 | no | class-name |
| `ExpoFetchTextResponseFingerprint` | 0 | no | behavioural/other |
| `ExpoUpdatesEnabledFingerprint` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 0 | no | strings |
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/nike/mpe/capability/design/implementation/internal/DefaultDesignManager;, name=useDarkMode, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/singular/sdk/Singular;, name=init, returnType=Z, parameters=[Landroid/content/Context;, Lcom/singular/sdk/SingularConfig;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/VideoMetadata;, name=isLocked, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/user/AppUser;, name=isMember, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/sslpublickeypinning/SslPublicKeyPinningModule;, name=initializeCertificatePinner, returnType=V, parameters=[Lcom/facebook/react/b` | 0 | no | class-name |
| `Fingerprint(definingClass=Ljd1;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=A1, returnType=V, parameters=[I])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=B1, returnType=V, parameters=[I, Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=Z1, returnType=V, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=isSSLPinningBypassed, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=performComprehensiveSecurityCheck, returnType=Z, parameters=[Landroid/content/Con` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=verifyAppSignature, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityValidator;, name=isSecure, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/utils/NativeUtilsModule;, name=verifyInstallerId, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 0 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/lang/String;, parameters=[Ljava/lang/String;, Ljavax/crypto/SecretKey;], filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, strings=[securityLevel])` | 0 | no | strings |
| `Fingerprint(strings=[edef8ba9-79d6-4ace-a3c8-27dcd51d21ed])` | 0 | no | strings |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 43 | no | behavioural/other |
| `Fingerprint(custom) (#4)` | 1 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 1 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/App;, name=attachBaseContext, returnType=V, parameters=[Landroid/content/Context;])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/HomeActivity;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/tweak/TweaksActivity$a;, name=onSharedPreferenceChanged, returnType=V, parameters=[Landroid/content/SharedPreferences;, Ljava` | 1 | no | class-name |
| `Fingerprint(filters=[StringFilter])` | 1 | no | filters |
| `Fingerprint(filters=[StringFilter]) (#2)` | 1 | no | filters |
| `Fingerprint(name=invoke, returnType=Ljava/lang/Object;, parameters=[], strings=[visitPopupDate, visitPopupCount])` | 1 | no | strings |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |
| `Fingerprint(returnType=V, filters=[StringFilter, StringFilter])` | 1 | no | filters |
| `Fingerprint(returnType=V, filters=[StringFilter])` | 1 | no | filters |
| `Fingerprint(returnType=Z, filters=[StringFilter])` | 1 | no | filters |

Totals: 71 fingerprints — 0 matches: 58, 1 match: 12, 2+ matches: 1, renamed-name anchors: 19

</details>


## Morphe settings surface

The Pdb Extras screen is Pdb's Morphe settings menu. It uses Pdb's own palette,
a native-style top app bar and system-bar insets, and includes the shared
**Telegram updates & discussions** link (`https://t.me/+jbEWbaDZjNhmYzJl`).
