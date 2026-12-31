# Trakt

Package `tv.trakt.trakt`, supported target `3.34.3` (versionCode `462`, APKM bundle, minSdk 32 /
Android 12L).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/trakt/`](../../patches/src/main/kotlin/dev/hyzor/patches/trakt/).

All three patches are on by default.

## How the app decides you have VIP

VIP is one boolean on the Kotlinx-serialized account model
`tv.trakt.trakt.common.model.User`. The class name survives R8 because it is `@Serializable`;
the field letters do not. `User.toString()` still spells the field order out, and 3.34.3 keeps
the 3.34.1 layout:

```text
a=Ids  b..f=Strings  g=isPrivate  h=isVip  i=isVipEp  j=isVipOg  k=vipYears(Integer)
l=isDirector  m=Images  n=Streamings  o=Settings  p=veteran(VipVeteran)  q=joinedAt(String)
```

`p` is the Pro/Veteran/Elite/Legend badge model, `k` was added in 3.32.0 and `q` in 3.34.1. They are
display state, so the patch leaves them alone, but each one changes the constructors' argument lists.

`h` is read at 19 `iget-boolean` sites in 3.34.3 — the VIP upsell and badge
code (`User.d()` is `isVip || isVipEp || isVipOg`), the recap screen and the other UI surfaces
that consult the flag. `isVipEp`, `isVipOg` and `isDirector` are badge/staff flags rather than
feature gates, so the patch deliberately leaves them alone.

Two constructors write `h`:

| Constructor | Shape | Used by |
|---|---|---|
| primary | `(Ids, String×5, Z×4, Integer, Z, Images, Streamings, Settings, VipVeteran, String)V` | `User.Companion.a(...)`, which maps the API model to `User` |
| Kotlinx-serialization synthetic | `(I, Ids, String×5, Z×4, Integer, Z, Images, Streamings, Settings, VipVeteran, String)V` | `User$$serializer`, when a `User` is decoded from JSON (cached sessions, list responses) |

Both are patched: the patch finds the `iput-boolean` into `User.h` in each constructor and
inserts `const/16 <value register>, 0x1` immediately before it. The value register is read from
the instruction, so the injection stays correct even if R8 renumbers the arguments.

## Third-party telemetry

3.34.3 bundles no ad SDK (there are no `com.google.android.gms.ads` classes) and none of
Amplitude, Sentry, Segment, AppsFlyer, Adjust or the Facebook SDK. What it reports is Google's:

| Component | What it reports | Where in the build |
|---|---|---|
| Google Analytics for Firebase | the app's own events | the `common.firebase.analytics…hal` event queue drained by `HalSendWorker`; every event ends at `FirebaseAnalytics.logEvent` through its generated tracker classes |
| Crashlytics | crashes, device metadata | `CrashlyticsRegistrar`, initialised by `FirebaseInitProvider` on every start |
| Firebase Sessions | session events to Analytics/Crashlytics | `FirebaseSessionsRegistrar` and `SessionLifecycleService` |
| Firebase Installations | the installation ID the components above authenticate with | registrar only |

The app turns Crashlytics **on** itself: `TraktApplication.onCreate` calls
`FirebaseCrashlytics.setCrashlyticsCollectionEnabled(true)` and rewrites the
`firebase_crashlytics_collection_enabled` preference. R8 inlines that call, so there is no call
site to hook, and the preference it writes beats a manifest flag on every later start. A
flags-only build was caught on the device: logcat still showed `FirebaseCrashlytics:
Initializing …`, a session registration and a `firebase-settings.crashlytics.com` fetch. The
patch hooks the SDK gate instead (see below).

The advertising identifiers are requested but no ad SDK consumes them: the manifest declares
`com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_AD_ID`,
`ACCESS_ADSERVICES_ATTRIBUTION` and the Play install-referrer permission, and Google Analytics
reads the advertising ID by default whenever the permission is present.

### What `Disable tracking` changes

| Hook | Effect |
|---|---|
| `FirebaseAnalytics.logEvent` (R8-renamed `a(String, Bundle)`) → `return-void` | every app event, including the `hal` queue and any tracker a future build adds, dies at the SDK boundary |
| `m43.p()` (Crashlytics `isCollectionEnabled()`) → `false` | Crashlytics never collects or uploads, whatever the app's runtime enable did |
| manifest flags (`firebase_analytics_collection_enabled`, `…_deactivated`, `firebase_crashlytics_collection_enabled`, `firebase_sessions_enabled`, `firebase_data_collection_default_enabled`, `google_analytics_adid_collection_enabled`) | stops the SDKs' *automatic* events (`first_open`, `session_start`, `user_engagement`, screen views) and the advertising-ID read, which `logEvent` alone cannot do |
| removed permissions | no advertising ID, no Play install attribution |
| disabled services (`AppMeasurementService`, `AppMeasurementJobService`, `SessionLifecycleService`) | no Analytics upload service/job and no Sessions lifecycle service |

Left alone on purpose: `FirebaseInitProvider`, Firebase Messaging and Firebase Remote Config (push
notifications, and the flag the sign-in patch depends on), and the Younify streaming-provider
connector (see [Limits](#limits)).

## Sign-in on a re-signed build

Trakt signs in through AndroidX **AuthTab** with the HTTPS redirect
`https://app.trakt.tv/callback/app/trakt`. Chrome completes an AuthTab hand-off only after
Digital Asset Links verification against `app.trakt.tv`, which lists Trakt's certificate
`2A:FF:40:C6:…:5C:40:F5:8B`. A re-signed APK fails that check (`Statement failure matching
fingerprint`) and Chrome never delivers the code. The app then falls back to the retired
`trakt://auth` redirect, which `auth.trakt.tv` answers with "This version of the Trakt app can no
longer sign in". The official Play build signs in normally, so the cause is the signature.

The app has a second, AuthTab-free path: a regular Custom Tab using the *same* HTTPS redirect.
`MainActivity.v(Uri)` accepts that callback and starts the token exchange. `Fix sign-in` routes
the flow there with two hooks:

1. it forces the `mobile_https_auth_callback_enabled_2` Remote Config read to `true`, so the app
   builds the HTTPS redirect even when Firebase Remote Config cannot be fetched;
2. it makes the inlined AuthTab capability query (`IntentFilter.hasCategory("androidx.browser.auth.category.AuthTab")`)
   answer `false`, so the auth coroutine (`yu3.u`) takes its regular Custom Tab branch instead
   of AuthTab.

Chrome then treats the callback as an app link. If Trakt is already the approved handler for
`app.trakt.tv`, the app opens directly; otherwise the system shows an **"Open in Trakt"**
prompt (or a chooser) and the link must be opened once by hand. The HTTPS filter is part of the
stock manifest, so no manifest change is needed, and nothing about the Trakt account or the
server changes.

## Port notes

*Unlock VIP* is a port of the patch in
[ineednotitle/Proteus-Patches](https://github.com/ineednotitle/Proteus-Patches), written against
3.26.1. Upstream patches only the primary constructor and says the synthetic one delegates to it. Since
3.28.0 the serializer constructor stores the fields itself, so users decoded from JSON would stay on
their real tier; this port hooks both. *Fix sign-in* and *Disable tracking* are new here.

The obfuscated anchors move with every release; the shapes have held:

| Role | 3.34.3 | Anchor that survives |
|---|---|---|
| VIP store | `User.h` | field position in `User.toString()` (`h` follows `g`, `isPrivate`) |
| auth coroutine | `yu3.u(Object)` | `mobile_https_auth_callback_enabled_2` + `Object` return |
| Remote Config getter | `px4.a(String)Z` | call shape `(String)Z` inside the coroutine |
| AuthTab capability check | inlined in `yu3.u` | `androidx.browser.auth.category.AuthTab` literal + `IntentFilter.hasCategory(String)Z` call |
| OAuth callback | `MainActivity.v(Uri)` | manifest app-link filter `https://app.trakt.tv/callback/app/trakt` |
| Crashlytics gate | `m43.p()Z` | `()Z` reading the `i` override field; `r(Z)` logs "Crashlytics automatic data collection …" |
| Analytics gateway | `FirebaseAnalytics.a(String, Bundle)V` | class + `(String, Bundle)V` shape |

- **A new `User` field changes the fingerprints, not the patch.** Update both constructor parameter
  lists and `REQUIRED_PARAMS` in `tools/verify_fingerprints.py`. `forceVipStore` reads the value
  register from the `iput-boolean`.
- **A reused class letter can be the wrong class.** 3.31.0's Crashlytics manager `Lm13;` still existed in
  3.32.0 as an unrelated class. Match the shape (`p()Z` reading `i`), not the letter.
- **The AuthTab check was its own method until 3.32.0.** R8 then inlined it, so
  `disableAuthTabSupport` now overwrites the result of the `hasCategory` call whose argument is the
  AuthTab literal.
- **The two APKMirror bundles of 3.34.1 disagreed on `minSdkVersion`:** the universal one declared 32, the
  arm64-v8a 640dpi one 31. 3.34.3's universal base declares 32; its other variants were not checked. The
  target uses 32, because Morphe reports an error when a target declares less than the APK and only a
  warning when it declares more. Android 12 (API 31) devices are therefore not offered the target.
- Trakt ships as a bundle, so the target is `APKM`; there is no plain APK. Uptodown carries the same
  Trakt-signed splits as an XAPK, which also applies with `--validate`.

## First-run onboarding

Recorded for `3.34.3` on a clean install (Android 16 emulator, 2026-12-30). The app opens on a welcome card
(**Discover** / **Track** / **Share**) with **Get started** and **Join Trakt**:

1. **Get started** → "Everything you watch." page, **Continue** button (and a **Login** icon,
   bottom-right).
2. **Continue** → "Find where to watch it." page, **Continue** / **Login**.
3. **Continue** → "Show how you feel." page, **Continue** / **Login**.
4. **Continue** → the final page, "There's more to discover." / "Join Trakt for free and discover
   more features waiting for you.", with a single **Join Trakt** button (no Login icon on this
   page).

**Login** and **Join Trakt** both start sign-in; there is no way past the final page without it, and
every check continues from a signed-in state:

5. Choose **Login** / **Join Trakt** and sign in (the check profile is a **free** account).
6. Email sign-in opens `auth.trakt.tv` in a regular Chrome **Custom Tab** — that only happens
   when the app builds the HTTPS redirect and takes the non-AuthTab branch, so the browser tab
   itself is evidence that **Fix sign-in** is working.
7. The callback arrives as an app link and returns to `MainActivity`, where the token exchange
   completes. If the system shows **"Open in Trakt"**, accept it — declining leaves the app
   waiting on a callback that never arrives.

## Push registration on a re-signed build

Every public patch depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). The four header hooks were confirmed in the
patched 3.34.3 DEX (2026-12-30, static; the four hooked classes plus the certificate-header patch account for the 8 of 22,481 mutable classes). Whether the API key is restricted, and push delivery, were not tested.

## Verification

3.34.3 (2026-12-30): APKMirror's universal APKM (all four ABIs, six DPIs, 24 languages), Morphe Desktop CLI
v2.9.0 (Patcher 2.9.0), bundle `patches-1.28.4-dev.1.mpp`. All three patches applied with `--validate` and no
`ERROR` line, 8 of 22,481 classes mutable (four hooked here, four by the certificate-header patch). The manifest
flags, removed permissions and disabled services were confirmed by the patch's own checks (the manifest patch
throws when the expected permissions or services are missing). The Uptodown XAPK was not tested.

On the Android 16 emulator (API 36, x86_64), clean install, logged out:

- `tools/device_test.py`: version, foreground, no crash, Analytics flag and deactivated line, and no ad
  permissions all pass.
- Onboarding was walked through all four pages to the final **Join Trakt** page; no sign-in was attempted.

On 3.34.2 (physical Pixel 9, Android 17, arm64-v8a, 2026-12-27, signed in; Uptodown's universal XAPK,
Morphe 2.8.0, 8 of 22,463 classes mutable):

- The profile shows the **VIP** badge, and **Filters** on Home opens the VIP-only advanced panel. On Discover
  the filter icon was greyed out and did nothing while the seasonal (Christmas tree) toggle was lit; whether the
  toggle is the cause was not checked.
- `logcat` shows `FA: App measurement deactivated via the manifest` and `FirebaseSessions: Sessions SDK
  disabled through data collection`, with no `firebase-settings.crashlytics.com` request.
- `dumpsys package` shows no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission.

Older evidence that still matters:

- A fresh sign-in was last run on 3.34.1 (same phone, cleared data, free account, 2026-12-23): **Join Trakt**
  opens `auth.trakt.tv` in a regular Custom Tab, sign-in completes and a cold start restores the session. On
  3.34.3 the sign-in hooks were only checked in the patched DEX and by apply `--validate`.
- On 3.28.0, both constructors were run through `app_process` with `isVip = false`: stock gave `false`
  twice, patched gave `true` twice. Later builds use the same injected instructions.
- On 3.31.0, `HalSendWorker` still returned `SUCCESS`, so stopping `logEvent` doesn't break the app's
  event queue.
- To skip the "Open in Trakt" prompt on an emulator:
  `pm set-app-links --package tv.trakt.trakt 2 app.trakt.tv`.

Not exercised: a real VIP upgrade or downgrade, a real crash upload (checked from the gate hook and the
absent settings fetch), push notifications, a network capture, and any server-enforced VIP-only call.

### Limits

- The patch only changes the client's `User.isVip`. Server-enforced limits (personal-list count,
  collection size, API-side VIP checks) still apply, even when the local UI looks unlocked.
- `Disable tracking` does not remove the Firebase installation ID, because Firebase Messaging and Remote
  Config need it. With Analytics, Crashlytics and Sessions off it is not used for measurement.
- The Younify streaming-provider connector (`tv.younify.sdk.connect`, which sends watch data to
  `telemetry.younify.tv` and Trakt's `/younify/users` API) is **not** touched. It is opt-in: nothing runs
  until the user links a streaming account in Settings, and blocking it would remove that feature.
