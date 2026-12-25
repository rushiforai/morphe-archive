# Trakt

Package `tv.trakt.trakt`, supported target `3.34.1` (versionCode `460`, APKM bundle, minSdk 32 /
Android 12L).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/trakt/`](../../patches/src/main/kotlin/dev/hyzor/patches/trakt/).

| Patch | Default | What it does |
|---|---|---|
| Fix sign-in | on | Signs in through a regular browser tab so the OAuth callback can return to a re-signed build. If the browser offers to open Trakt, choose it. |
| Disable tracking | on | Stops the app's Firebase Analytics event reporting, turns off Google Analytics, Crashlytics and Firebase Sessions collection, and removes the advertising-ID and Play installer-attribution permissions. |
| Unlock VIP | on | Reports the signed-in account as VIP to the app's own checks, unlocking the local VIP gates (the recap screens, the VIP badge and the other surfaces gated on that flag). Client side only: limits and perks the Trakt API enforces server-side still follow the real account tier. |

## How the app decides you have VIP

VIP is one boolean on the Kotlinx-serialized account model
`tv.trakt.trakt.common.model.User`. The class name survives R8 because it is `@Serializable`;
the field letters do not. `User.toString()` still spells the field order out, and in 3.34.1 it is
the 3.32.0 layout with one field appended:

```text
a=Ids  b..f=Strings  g=isPrivate  h=isVip  i=isVipEp  j=isVipOg  k=vipYears(Integer)
l=isDirector  m=Images  n=Streamings  o=Settings  p=veteran(VipVeteran)  q=joinedAt(String)
```

`p` (3.31.0's `o`) is the Pro/Veteran/Elite/Legend badge model with its `since`/`expires`
instants, `k` (`vipYears`) is the `Integer` inserted in 3.32.0 between `j` and `l`, and `q`
(`joinedAt`) is the `String` appended in 3.34.1. All three are display state, not gates, so the
patch leaves them alone exactly like `isVipEp`, `isVipOg` and `isDirector`. They do move the
constructors' argument lists (see [Port notes](#port-notes)), not the field the patch rewrites.

`h` is read at 19 `iget-boolean` sites across 17 methods in 3.34.1 — the VIP upsell and badge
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

3.34.1 bundles no ad SDK (there are no `com.google.android.gms.ads` classes) and none of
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
| `i33.p()` (Crashlytics `isCollectionEnabled()`) → `false` | Crashlytics never collects or uploads, whatever the app's runtime enable did |
| manifest flags (`firebase_analytics_collection_enabled`, `…_deactivated`, `firebase_crashlytics_collection_enabled`, `firebase_sessions_enabled`, `firebase_data_collection_default_enabled`, `google_analytics_adid_collection_enabled`) | stops the SDKs' *automatic* events (`first_open`, `session_start`, `user_engagement`, screen views) and the advertising-ID read, which `logEvent` alone cannot do |
| removed permissions | no advertising ID, no Play install attribution |
| disabled services (`AppMeasurementService`, `AppMeasurementJobService`, `SessionLifecycleService`) | no Analytics upload service/job and no Sessions lifecycle service |

Left alone on purpose: `FirebaseInitProvider`, Firebase Messaging and Firebase Remote Config
(push notifications, and the Remote Config flag the sign-in patch depends on), and the Younify
streaming-provider connector. Younify is a third-party service, but it only runs after the user
chooses to link a streaming account — it is an opt-in feature, not background telemetry — so
blocking it would remove functionality rather than quiet a tracker. It is documented under
[Limits](#limits).

## Sign-in on a re-signed build

Trakt signs in through AndroidX **AuthTab** with the HTTPS redirect
`https://app.trakt.tv/callback/app/trakt`. Chrome completes an AuthTab hand-off only after
Digital Asset Links verification against `app.trakt.tv`, which lists Trakt's certificate
`2A:FF:40:C6:A3:68:82:31:0C:6B:D1:B3:9F:F1:0D:A0:4A:DD:FB:D2:D1:00:1B:8C:29:3C:9B:CF:5C:40:F5:8B`.
The bundle re-signs the APK with the project key
(`07:C1:5A:63:21:FD:80:EA:FE:96:39:33:D5:90:45:3D:83:EF:28:F6:4A:7C:B9:CD:E6:5C:42:18:31:EC:C2:1A`),
so verification fails (`Statement failure matching fingerprint`) and Chrome never delivers the
code. The app then falls back to the retired `trakt://auth` redirect, which `auth.trakt.tv`
answers with "This version of the Trakt app can no longer sign in". The official Play build of
the same 3.28.0 signs in normally, which isolates the cause to the signature.

The app has a second, AuthTab-free path: a regular Custom Tab using the *same* HTTPS redirect.
`MainActivity.x(Uri)` accepts that callback and starts the token exchange. `Fix sign-in` routes
the flow there with two hooks:

1. it forces the `mobile_https_auth_callback_enabled_2` Remote Config read to `true`, so the app
   builds the HTTPS redirect even when Firebase Remote Config cannot be fetched;
2. it makes the inlined AuthTab capability query (`IntentFilter.hasCategory("androidx.browser.auth.category.AuthTab")`)
   answer `false`, so the auth coroutine (`rt3.u`) takes its regular Custom Tab branch instead
   of AuthTab.

Chrome then treats the callback as an app link. If Trakt is already the approved handler for
`app.trakt.tv`, the app opens directly; otherwise the system shows an **"Open in Trakt"**
prompt (or a chooser) and the link must be opened once by hand. The HTTPS filter is part of the
stock manifest, so no manifest change is needed, and nothing about the Trakt account or the
server changes.

## Port notes

This is a port of the Trakt "Unlock VIP" patch in
[ineednotitle/Proteus-Patches](https://github.com/ineednotitle/Proteus-Patches), written against
3.26.1 (versionCode `449`). The model did not move for the first two builds:

| Role | 3.26.1 (upstream) | 3.28.0 | 3.31.0 | 3.32.0 | 3.34.1 |
|---|---|---|---|---|---|
| VIP flag | `User.h` | same field, same position in `User.toString()` | same field, same position | same field, same position (`k=vipYears` inserted after `j`) | same field, same position (`q=joinedAt` appended after `p`) |
| primary constructor | 14 args, `isVip` = `p8` | same signature; `isVip` still `p8` | 15 args (trailing `VipVeteran`); `isVip` still `p8` | 16 args (`Integer` after the four `Z`s, before `isDirector`); `isVip` still `p8` | 17 args (trailing `String`); `isVip` still `p8` |
| serializer constructor | delegated to the primary constructor | stores the fields itself; `isVip` = `p9`, so it is patched separately | 16 args; stores the fields itself; `isVip` = `p9` | 17 args; stores the fields itself; `isVip` = `p9` | 18 args (trailing `String`); stores the fields itself; `isVip` = `p9` |
| distributable | APK | APKM (base + ABI/locale/density splits; versionCode `452`) | APKM (universal base + 4 ABI, 6 dpi, 24 locale splits; versionCode `456`; minSdk `32`) | APKM (universal base + 4 ABI, 6 dpi, 24 locale splits; versionCode `457`; minSdk `32`) | APKM (arm64-v8a + 640dpi + 24 locale splits, 26 splits; versionCode `460`; minSdk `31`, universal bundle `32`) |

The second constructor is the one real difference in the VIP hook. Upstream's comment says the
synthetic "default-args bridge" delegates to the primary constructor; that is no longer true in
the 3.28.0 R8 output. Patching only the primary constructor would have upgraded users built by
`User.Companion.a` while leaving users decoded by `User$$serializer` on the real account tier.
The port hooks both stores.

`Fix sign-in` is new here and has no upstream counterpart: 3.26.1 still used the `trakt://auth`
redirect that `auth.trakt.tv` accepted, so re-signed builds could sign in without it.

### 3.28.0 → 3.31.0

Every obfuscated anchor moved; the shapes did not.

| Role | 3.28.0 | 3.31.0 | Anchor that survives |
|---|---|---|---|
| VIP store | `User.h` | `User.h` | field position in `User.toString()` (`h` follows `g`, `isPrivate`) |
| auth coroutine | `jr8.v(Object)` | `pa9.v(Object)` | `mobile_https_auth_callback_enabled_2` + `Object` return |
| Remote Config getter | `cp4.b(String)Z` | `tt4.a(String)Z` | call shape `(String)Z` inside the coroutine |
| AuthTab capability check | `s2j.b(MainActivity, String)Z` | `nak.e(MainActivity, String)Z` | `androidx.browser.auth.category.AuthTab` query + `(MainActivity, String)Z` |
| OAuth callback | `MainActivity.w(Uri)` | `MainActivity.x(Uri)` | manifest app-link filter `https://app.trakt.tv/callback/app/trakt` |

The constructors also grew a trailing `Ltv/trakt/trakt/common/model/VipVeteran;` parameter, so
both fingerprint parameter lists (and `REQUIRED_PARAMS` in `tools/verify_fingerprints.py`) carry
that argument. `VipVeteran` is the new Pro/Veteran/Elite/Legend badge model; it is display state,
and nothing gates a feature on it. The store the patch rewrites did not move, so the patch code
itself is unchanged — `forceVipStore` still reads the value register out of the `iput-boolean`
and injects `const/16 <reg>, 0x1` in front of it.

The AuthTab capability check now also carries the `androidx.browser.auth.category.AuthTab`
literal as a second anchor. The literal is the filter `nak.e` queries, so a future build that
moves the check to a different method fails the fingerprint instead of silently patching a
same-named method that no longer decides the flow.

`nak.e` is called twice in the coroutine: once as the real AuthTab decision (0x0337 in 3.31.0)
and once later with the result discarded. Forcing the method to `false` covers both.

`Disable tracking` is new with 3.31.0, so it has no earlier target to compare against. Its two
anchors are SDK internals that R8 renames along with the app: `FirebaseAnalytics.logEvent`
(`a(String, Bundle)V` in 3.31.0, matched by class + shape rather than the letter) and
`m13.p()Z` (Crashlytics' `isCollectionEnabled()`, matched by class + name + the `i` field it
reads). Both have to be re-resolved on the next port, and `tools/verify_fingerprints.py` pins
both so a rename shows up as a `MISS`.

### 3.31.0 → 3.32.0

The `User` model gained one field and every obfuscated auth/tracking anchor moved; the shapes
did not. `FirebaseAnalytics.logEvent` is the only anchor that kept its letter.

| Role | 3.31.0 | 3.32.0 | Anchor that survives |
|---|---|---|---|
| VIP store | `User.h` | `User.h` | field position in `User.toString()` (`h` follows `g`, `isPrivate`) |
| auth coroutine | `pa9.v(Object)` | `hg9.u(Object)` | `mobile_https_auth_callback_enabled_2` + `Object` return |
| Remote Config getter | `tt4.a(String)Z` | `su4.a(String)Z` | call shape `(String)Z` inside the coroutine |
| AuthTab capability check | `nak.e(MainActivity, String)Z` | `mrk.g(MainActivity, String)Z` | `androidx.browser.auth.category.AuthTab` query + `(MainActivity, String)Z` |
| OAuth callback | `MainActivity.x(Uri)` | `MainActivity.x(Uri)` | manifest app-link filter `https://app.trakt.tv/callback/app/trakt` |
| Crashlytics gate | `m13.p()Z` | `c23.p()Z` | `()Z` reading the `i` override field; `r(Z)` logs "Crashlytics automatic data collection …" |
| Analytics gateway | `FirebaseAnalytics.a(String, Bundle)V` | same | class + `(String, Bundle)V` shape |

The new model field is `k=vipYears` (an `Integer`), inserted between `j` (`isVipOg`) and
`l` (`isDirector`): both constructors grew from `Z×5` to `Z×4, Integer, Z`, and every later
field letter shifts one on (`isDirector` `k`→`l`, `VipVeteran` `o`→`p`). `h` does not move, so
the patch code itself is unchanged — `forceVipStore` still reads the value register out of the
`iput-boolean` (still `v8` in the primary constructor, `v11` in the serializer constructor,
exactly as in 3.31.0) and injects `const/16 <reg>, 0x1` in front of it. Only the two fingerprint
parameter lists (and `REQUIRED_PARAMS` in `tools/verify_fingerprints.py`) carry the new
`Integer` argument.

`mrk.g` is called twice in `hg9.u`, as in 3.31.0: once as the real AuthTab decision (0x032e in
3.32.0) and once later with the result discarded. Forcing the method to `false` covers both.

The Crashlytics prefs class is the trap in this port: `Lm13;` still exists in 3.32.0 but is a
completely unrelated class (a Service/theme helper in `classes.dex`), so a letter-only port
would have patched the wrong class and failed `--validate`. The real manager is `Lc23;`, an
R8-merged class whose `p()Z` reads the `i` field (now typed `Object`, holding the `Boolean`
override) and logs through `r(Z)`. The fingerprint filter (class + `p` + `IGET_OBJECT i`) is
unchanged; only the class constant moved.

The tested artifact is the APKMirror bundle for 3.32.0
(`tv.trakt.trakt_3.32.0-457_4arch_6dpi_24lang_…_apkmirror.com.apkm`, universal base with
arm64-v8a/armeabi-v7a/x86/x86_64 splits). Trakt is distributed as a bundle, so the compatibility
target is `APKM`; there is no plain-APK target.

### 3.32.0 → 3.34.1

The `User` model gained one trailing field, the AuthTab check was inlined into the auth
coroutine, and the remaining obfuscated anchors moved again. The shapes held.

| Role | 3.32.0 | 3.34.1 | Anchor that survives |
|---|---|---|---|
| VIP store | `User.h` | `User.h` | field position in `User.toString()` (`h` follows `g`, `isPrivate`) |
| auth coroutine | `hg9.u(Object)` | `rt3.u(Object)` | `mobile_https_auth_callback_enabled_2` + `Object` return |
| Remote Config getter | `su4.a(String)Z` | `kw4.a(String)Z` | call shape `(String)Z` inside the coroutine |
| AuthTab capability check | `mrk.g(MainActivity, String)Z` | inlined in `rt3.u` | `androidx.browser.auth.category.AuthTab` literal + `IntentFilter.hasCategory(String)Z` call |
| OAuth callback | `MainActivity.x(Uri)` | `MainActivity.x(Uri)` | manifest app-link filter `https://app.trakt.tv/callback/app/trakt` |
| Crashlytics gate | `c23.p()Z` | `i33.p()Z` | `()Z` reading the `i` override field; `r(Z)` logs "Crashlytics automatic data collection …" |
| Analytics gateway | `FirebaseAnalytics.a(String, Bundle)V` | same | class + `(String, Bundle)V` shape |

The new model field is `q=joinedAt` (a `String`), appended after `p` (`VipVeteran`): both
constructors grew a trailing `String` argument, the primary to 17 args and the serializer to 18.
`h` does not move, so `forceVipStore` is unchanged — it still reads the value register out of the
`iput-boolean` (`v8` in the primary constructor, `v11` in the serializer constructor) and injects
`const/16 <reg>, 0x1` in front of it.

R8 inlined the AuthTab capability helper into the auth state machine, so `mrk.g` is gone and there
is no separate boolean method left to force to `false`. `AuthTabSupportFingerprint` now matches
the same `rt3.u(Object)` state machine by its `androidx.browser.auth.category.AuthTab` literal
(plus `returnType = Object` and one `Object` parameter), and `disableAuthTabSupport` selects the
`IntentFilter.hasCategory(String)Z` call whose argument comes from a `const-string` of that
literal, then inserts `const/16 <result register>, 0x0` right after its `move-result`. The loop
never sets the AuthTab flag, so the existing branch falls back to the regular Custom Tab. The
redirect hook (`forceHttpsRedirect`) only needed the new Remote Config class constant `Lkw4;`.

The Crashlytics prefs manager moved again, to `Li33;` (an R8-merged class in `classes.dex`).
Its `p()Z` still reads the `i` override field with `IGET_OBJECT` and logs through `r(Z)`, so the
fingerprint filter and `p` method name are unchanged; only the class constant moved.

The two APKMirror bundles of 3.34.1 (both versionCode `460`) disagree on `minSdkVersion`: the
universal one declares 32, like 3.32.0, and the arm64-v8a 640dpi one declares 31. The target uses
`minSdk = 32`, because Morphe reports an error when a target declares less than the APK, and only
a warning when it declares more. Android 12 (API 31) devices are therefore not offered 3.34.1,
although the arm64-v8a bundle would install there. The tested artifact is the APKMirror bundle for 3.34.1
(`tv.trakt.trakt_3.34.1-460_1arch_1dpi_24lang_apkmirror.com.apkm`, arm64-v8a, 640dpi, 24 locale
splits, 26 splits total).

## First-run onboarding

Recorded on a clean-data 3.34.1 install (physical Pixel 9, 2026-12-23). The app opens on a
welcome card — three rows (**Discover** / "movies and shows you will love and where they are
streaming right now.", **Track** / "every movie, episode, and season you've seen, all in one
place.", **Share** / "opinions, ratings, and lists that others will love to follow.") over
"Join Trakt — Track what you've seen, find what to watch next, and see where it's streaming
tonight." — with one **Get started** button. The tap path from there:

1. **Get started** → "Everything you watch. In one place." page, **Continue** button (and a
   **Login** icon, bottom-right).
2. **Continue** → "Find where to watch it. Just press play." page, **Continue** / **Login**.
3. **Continue** → "Show how you feel. Say what you think." page, **Continue** / **Login**.
4. **Continue** → the final page, "There's more to discover. You've only scratched the
   surface.", with a single **Join Trakt** button (no Login icon on this page).

**Login** (pages 2–4) and **Join Trakt** (final page) both start sign-in; there is no skip
past the final page other than choosing sign-in. The checks continue from a signed-in state,
and signing in is the longest part of a clean install:

5. Choose **Login** / **Join Trakt** and sign in (the check profile is a **free** account).
6. Email sign-in opens `auth.trakt.tv` in a regular Chrome **Custom Tab** — that only happens
   when the app builds the HTTPS redirect and takes the non-AuthTab branch, so the browser tab
   itself is evidence that **Fix sign-in** is working.
7. The callback arrives as an app link and returns to `MainActivity`, where the token exchange
   completes. If the system shows **"Open in Trakt"**, accept it — declining leaves the app
   waiting on a callback that never arrives.

### 3.32.0 onboarding record (history)

Recorded on a clean 3.32.0 install (x86_64 emulator, 2026-12-12). The same four-page flow and
tap path described above applied; the page-1 copy differed slightly ("Track what you're
watching and what you want to watch next.").

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, every public patch depends on it.
Checked statically on 3.34.1 (2026-12-24): the default patch set applies with `--validate` and
the stock SHA-1 is in the patched DEX. Whether this app's API key is restricted, and push
delivery itself, were not tested.

That check used the universal APKM (`_4arch_6dpi_24lang_`), which declares `minSdkVersion 32`.
The apply finished, but Morphe printed an `ERROR` line because the target declares `minSdk = 31`,
taken from the arm64-v8a 640dpi variant.

## Verification

### 3.34.1 static verification

- `python3 tools/verify_fingerprints.py <apkm>` — both `User.<init>` argument lists (with the
  trailing `String` for `joinedAt`), `rt3.u(Object)`, `FirebaseAnalytics.a(String, Bundle)`,
  `i33.p()Z`, and the `mobile_https_auth_callback_enabled_2` /
  `androidx.browser.auth.category.AuthTab` literals all resolve in the 3.34.1 stock APK
  (`all required fingerprints resolved`).
- `dexdump` on the stock 3.34.1 DEX — the primary constructor stores `v8` into `User.h`, the
  serializer constructor stores `v11` into it; no other instruction writes `User.h`. The 19
  `iget-boolean User.h` read sites are spread across 17 methods.
- Morphe 2.8.0 apply `--validate` with all three patches — 4 of 22,336 classes change (`User`,
  `rt3`, `FirebaseAnalytics`, `i33`). The patched `classes3.dex` contains `const/16 v11, #int 1`
  before the serializer constructor's `User.h` store, `const/16 v8, #int 1` before the primary
  constructor's, `const/16 v1, #int 1` between `kw4.a(String)`'s `move-result` and the `if-eqz`
  that picks the HTTPS redirect, `const/16 v8, #int 0` after the `IntentFilter.hasCategory`
  `move-result` inside `rt3.u`, `i33.p()` starting with `const/4 v0, #int 0; return v0`, and
  `FirebaseAnalytics.a` starting with `return-void`. The output carries the project signer
  `07:C1:5A:63:21:FD:80:…:C2:1A`.
- Patched manifest: the four ad-ID / install-referrer permissions are removed, the six collection
  flags are inserted with their "off" values, and `AppMeasurementService`,
  `AppMeasurementJobService` and `SessionLifecycleService` are `android:enabled="false"`.
- `aapt2 dump badging` on the arm64-v8a stock and patched APK both report `minSdkVersion:'31'`.
  The universal bundle reports `'32'`; with `minSdk = 32` it applies with `--validate` and no
  `ERROR` line (2026-12-24, static check, Morphe CLI 2.8.0). The arm64-v8a bundle was not
  re-applied after that change.

### 3.34.1 device check

Physical **Pixel 9** (`tokay`), Android 17 / API 37, arm64-v8a, 2026-12-23, installed over the
signed 3.31.0 build with the project key (same signer, in-place update), then app data cleared
for the clean-data run. Build from Morphe 2.8.0 with `--validate` and all three patches (4 of
22,336 classes change; signer `07:C1:5A:63:21:FD:80:…:C2:1A`):

- cold start lands on the welcome card with no fatal exception in `logcat`, and the 3.34.1
  onboarding tap path above reaches the **Join Trakt** page (screenshots `04-onboarding-01.png`
  … `08-onboarding-05.png` in the 3.34.1 workdir);
- tapping **Join Trakt** opens `auth.trakt.tv` in Chrome's regular `CustomTabActivity` — the
  non-AuthTab branch, which only happens when the HTTPS redirect is built and the inlined
  AuthTab query answers `false` (screenshots `09-after-join-trakt.png`);
- signed in on the same phone with the **free** test account: the fixed flow completed and the
  session landed on the signed-in home (screenshot `10-signed-in.png`);
- the profile shows the **VIP** badge on the avatar (screenshot `11-profile.png`);
- the home **Filters** funnel opens the VIP-only advanced panel (Genre, Availability, Decade,
  Runtime, Certification, Region, Status, Trakt-rating range, Hide Watched/Watchlisted;
  screenshot `12-filters.png`);
- `logcat` after a cold start with an empty buffer shows `FA: App measurement deactivated via
  the manifest` and `FirebaseSessions: Sessions SDK disabled through data collection. Events
  will not be sent.`, no `firebase-settings.crashlytics.com` request, and no fatal exception;
- `dumpsys package` shows no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission; the
  cold start restored the signed-in session (screenshot `13-coldstart-signed-in.png`).

The same build without clearing data first was also verified as an in-place update from the
signed 3.31.0 install: it kept the session, showed the VIP badge, and opened the advanced Filters
panel.

Not exercised on 3.34.1: a real VIP account upgrade/downgrade transition, a real crash upload
(verified from the gate hook and the absent settings fetch), push notifications, and any
server-enforced VIP-only call.

### 3.32.0 static verification

- `python3 tools/verify_fingerprints.py <apkm>` — both `User.<init>` argument lists (with the
  inserted `Integer` and the trailing `VipVeteran`), `mrk.g(MainActivity, String)`,
  `FirebaseAnalytics.a(String, Bundle)` and `c23.p()Z`, and the
  `mobile_https_auth_callback_enabled_2` / `androidx.browser.auth.category.AuthTab` literals
  all resolved in the 3.32.0 stock APK (`all required fingerprints resolved`).
- `dexdump` on the stock `classes2.dex` — the public constructor stored `v8` into `User.h`, the
  synthetic constructor stored `v11` into it; no other instruction wrote `User.h`.
- The 17 `iget-boolean User.h` sites (15 methods) were enumerated with `dexdump` before writing
  the fingerprint.
- Morphe 2.6.3 apply `--validate` with all three patches — 5 of 21,808 classes changed (`User`,
  `hg9`, `mrk`, `FirebaseAnalytics`, `c23`). The patched `classes3.dex` contained
  `const/16 v11, #int 1` before the serializer constructor's `User.h` store, `const/16 v8, #int 1`
  before the primary constructor's, `const/16 v1, #int 1` between `su4.a(String)`'s
  `move-result` and the `if-eqz` that picks the HTTPS redirect, `mrk.g` and `c23.p()` starting
  with `const/4 v0, #int 0; return v0`, and `FirebaseAnalytics.a` starting with `return-void`.
  The output carried the project signer `07:C1:5A:63:21:FD:80:…:C2:1A`.
- ART runtime check — a small verifier DEX was run with `app_process` against the app's DEX on
  an Android 16 emulator, constructing `User` with `isVip = false` through both constructors:

  ```text
  stock:    primary isVip=false   serializer isVip=false
  patched:  primary isVip=true    serializer isVip=true
  ```

  (Recorded against 3.28.0. 3.31.0 and 3.32.0 were verified from the emitted DEX, not re-run
  through `app_process`; the injected instructions are identical.)

### 3.32.0 emulator check

**sdk_gphone64_x86_64** emulator, Android 16 / API 36, x86_64, 2026-12-12, clean install of
the Morphe 2.6.3 `--validate` build with all three patches (5 of 21,808 classes change:
`FirebaseAnalytics`, `c23`, `hg9`, `mrk`, `User`; project signer
`07:C1:5A:63:21:FD:80:…:C2:1A`):

- cold start (`am force-stop` + relaunch) lands on the welcome card with no fatal exception in
  `logcat`, and the onboarding tap path above completes to the **Join Trakt** page
  (screenshots `01-coldstart.png` … `05-onboarding-end.png` in the 3.32.0 workdir);
- tapping **Join Trakt** opens `auth.trakt.tv` in Chrome's regular
  `CustomTabActivity` — the non-AuthTab branch, which only happens when the HTTPS redirect is
  built and `mrk.g` answers `false` (screenshot `06-after-join-trakt.png`);
- `logcat` after a cold start with an empty buffer shows `FA: App measurement deactivated via
  the manifest` and `FirebaseSessions: Sessions SDK disabled through data collection. Events
  will not be sent.`, `FirebaseCrashlytics: Initializing …` with no
  `firebase-settings.crashlytics.com` request, and no fatal exception;
- `dumpsys package` shows no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission;
- the patched `classes3.dex` carries every hook listed in the static verification bullet
  above, including `c23.p()` (not the unrelated `Lm13;` class that kept the old letter).

Signed in on the same emulator the same day with a **free** account (confirmed by the user —
the badge therefore proves the patch, not a real membership):

- the fixed flow completed end-to-end: sign-in in a regular Chrome **Custom Tab** at
  `auth.trakt.tv`, callback accepted, session landed on the signed-in home (Continue Watching /
  Start Watching; screenshot `07-signed-in.png`);
- the profile shows the **VIP** badge on the avatar (screenshot `08-profile.png`);
- the home **Filters** funnel opens the VIP-only advanced panel (Genre, Availability, Decade,
  Runtime, Certification, Region, Status, Trakt-rating range, Hide Watched/Watchlisted;
  screenshot `09-filters.png`);
- a cold start (`am force-stop` + relaunch) restored the signed-in session with no fatal
  exception, and the tracking log lines above still hold (`App measurement deactivated …`,
  `Sessions SDK disabled …`, no Crashlytics settings fetch).

Not exercised on 3.32.0: a real VIP account upgrade/downgrade transition, a real crash upload
(verified from the gate hook and the absent settings fetch), push notifications, and any
server-enforced VIP-only call.

### 3.31.0 device check

Physical **Pixel 9** (`tokay`), Android 17 / API 37, arm64-v8a, 2026-12-01, signed in with a
**free** account (confirmed by the user — the badge therefore proves the patch, not a real
membership):

- the fixed flow completed end-to-end: email sign-in in a regular Chrome **Custom Tab** at
  `auth.trakt.tv`, which only happens when the app builds the HTTPS redirect and takes the
  non-AuthTab branch. The callback arrived as an app link and the system showed the
  **"Open in Trakt"** prompt; choosing Trakt returned to `MainActivity` and the token exchange
  succeeded. That prompt is the expected outcome on a re-signed build, because
  `autoVerify`'s Digital Asset Links check still fails against Trakt's certificate;
- the profile shows the **VIP** badge on the avatar and next to the username;
- Discover → Filters opens the VIP-only advanced panel (Genre, Availability, Decade, Runtime,
  Certification, Region, Status, Trakt-rating range, Hide Watched/Watchlisted);
- a cold start (`am force-stop` + relaunch) restored the session, with no fatal exception in
  `logcat`.

The earlier 3.28.0 device check was made on the Android 16 x86_64 emulator, where
`app.trakt.tv` had been approved for the app with
`pm set-app-links --package tv.trakt.trakt 2 app.trakt.tv` first, so there Chrome opened the
callback directly. This 3.31.0 run deliberately used the unapproved default state to exercise
the prompt path a real install sees.

Not exercised: the AuthTab failure itself (bypassed, not reproduced), a real VIP account
upgrade/downgrade transition, and any server-enforced VIP-only call.

### 3.31.0 tracking check

Same physical Pixel 9, build with all three patches (`--validate`, 5 of 21,340 classes change:
`FirebaseAnalytics`, `m13`, `nak`, `pa9`, `User`):

- `tools/verify_fingerprints.py` resolves `FirebaseAnalytics.a(String, Bundle)V` and
  `m13.p()Z` in the stock APK alongside the existing anchors.
- Patched `classes3.dex`: `FirebaseAnalytics.logEvent` starts with `return-void`, and
  `m13.p()` starts with `const/4 v0, #int 0; return v0`.
- Patched manifest: the four ad-ID / install-referrer permissions are gone (`dumpsys package`
  confirms the installed build no longer holds `AD_ID`), the six collection flags are present
  with the "off" values, and `AppMeasurementService`, `AppMeasurementJobService` and
  `SessionLifecycleService` are `android:enabled="false"`.
- Device logcat after a cold start with an empty buffer:
  - `FA: App measurement deactivated via the manifest` — Analytics is off;
  - `FirebaseSessions: Sessions SDK disabled through data collection. Events will not be sent.`
    (and `No Sessions subscribers`);
  - no `firebase-settings.crashlytics.com` request, where the flags-only build still logged
    `FirebaseCrashlytics: Settings request failed.` and a session registration;
  - `HalSendWorker` still runs and returns `Worker result SUCCESS`, so disabling `logEvent` did
    not break the app's queue drain;
  - no fatal exception, and the app is still signed in with the VIP badge (the other two
    patches are unaffected).

Not exercised: a real crash on the patched build (Crashlytics must not upload it — verified from
the gate hook and the absent settings fetch, not by crashing the app), push notifications, and a
network capture (the evidence is the SDK's own "disabled" log lines plus the removed
permissions).

### Limits

- The patch only changes the client's `User.isVip`. Server-enforced limits (personal-list count,
  collection size, API-side VIP checks) still apply, even when the local UI looks unlocked.
- A server-enforced VIP-only endpoint (for example adding more lists than the free tier allows)
  was not exercised; the device check covers the local UI gates.
- `Disable tracking` does not remove the Firebase installation ID: Firebase Messaging
  (push notifications) and Remote Config depend on it, so it still exists and is still
  registered with Google. With Analytics, Crashlytics and Sessions off it is no longer used for
  measurement.
- The Younify streaming-provider connector (`tv.younify.sdk.connect`, which sends watch data to
  `telemetry.younify.tv` and Trakt's `/younify/users` API) is **not** touched. It is opt-in:
  nothing runs until the user links a streaming account from Settings, and blocking it would
  remove that feature. A user who wants no third-party streaming link at all should simply not
  connect a service.
