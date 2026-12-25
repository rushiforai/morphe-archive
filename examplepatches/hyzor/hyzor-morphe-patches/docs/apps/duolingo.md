# Duolingo

Package `com.duolingo`, supported targets `6.110.2` (beta, APKM, versionCode 2523, minSdk 29)
and `6.107.4` (stable fallback, APKM, versionCode 2510, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/duolingo/`](../../patches/src/main/kotlin/dev/hyzor/patches/duolingo/).

| Patch | Default | What it does |
|---|---|---|
| Enable Premium | on | Reports the signed-in account as Super (or MAX) so the client unlocks subscriber features. |
| Disable tracking | on | Stops Sentry (crash reporting, tracing, session replay), Adjust attribution, Firebase Analytics and the ad SDKs' advertising-ID collection. |
| AMOLED dark theme | off | Replaces the dark theme background with pure black. |
| Disable dynamic app icon | off | Removes the disabled launcher aliases so only the default icon remains. |
| Enable debug mode | off | Adds the hidden **Debug options** menu to Settings. |
| Unlimited RampUp time | off | Pins the RampUp challenge timer at one hour. |

This is a port of [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches)'
Duolingo 6.98.4 patch set, plus the AMOLED dark theme patch ported from
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches). The hooks that moved
between 6.98.4 and 6.104.3:

| Hook | 6.98.4 | 6.104.3 |
|---|---|---|
| Email login builder | `LoginFragmentViewModel` class | class renamed; matched by return type `LoginRequest$EmailLoginRequest` and `(String, String)` parameters |
| `EnergyConfig` primary constructor | `(IIJJJIJ)V` | `(IIJJJIJLjava/lang/Integer;)V`; a Kotlin default-args constructor was added |
| `SubscriptionFeatures` | `com.duolingo.core.subscription.models` | `com.duolingo.data.subscription.models` |
| `VideoCallTabCtaButtonState` upsell fields | label directly followed by `iget-boolean` | label, `append`, then `iget-boolean`, so the filter uses `MatchAfterAnywhere` |
| `User.toString()` field labels | label, `append`, field | two labels and the field batched into a helper call; the field is still two instructions after the label |

## What moved in 6.110.2

6.110.2 (beta) keeps every fingerprint working with no code change; only the obfuscated names
moved again:

| Hook | 6.107.4 | 6.110.2 |
|---|---|---|
| Email login builder | `ahn.b(String, String, String)` (static) | `Lf8n;->b(String, String, String)` (static) |
| `LoggedIn` state constructor | `bhc0.<init>(User)` | `Lese0.<init>(User)` |
| `User` premium fields | `U0`, `z`, `E0`, `T0` | unchanged for the MAX variant (`U0`, `z`, `E0`, `T0`) |
| computed paid helper | re-resolved by shape | re-resolved by shape |
| `MaxHooksUserData` | matched by `MaxHooksUserData(isAdmin=` literal | unchanged |
| `EnergyConfig` constructors | unchanged (matched by parameter lists) | unchanged |
| RampUp state classes | unchanged (not obfuscated) | unchanged |
| debug `BuildTarget` class | `ku3`, field `a` | `Lux3`, field `a` |
| login signal / empty singleton | `Lfe20;` / `Lce20;.a` | `Lga40;` / `Lda40;.a` |
| dark palette `<clinit>` | `Lo0m;` | `Ld1n;` |
| dark scrim `<clinit>` | `Lse5;` | `Lcl5;` |
| dark/light page ternaries | `Lhe90;`, `Lq3e;` | `Lzre;->b`, `Lg9f;->c` |

6.110.2 is a beta, so `6.107.4` stays in `Constants.kt` as the stable fallback target; the
same structural fingerprints cover both.

## What moved in 6.107.4

6.107.4 keeps every structural fingerprint working, with one real change: the email login
request builder left the view-model class. It is now the static
`ahn.b(String, String, String)` (returning `LoginRequest$EmailLoginRequest`, `sget`-ing the
empty integrity signal `Lce20;->a` right before the constructor), while the instance
`mwo.k(String, String)` only delegates to it. `EmailLoginBuilderFingerprint` therefore now
matches a static `(String, String, String)` method; the `(String, String)` wrapper has no
signal load and would break the empty-signal lookup.

The remaining hooks matched without fingerprint changes — only the obfuscated names moved:

| Hook | 6.104.5 | 6.107.4 |
|---|---|---|
| Email login builder | `j3o.G0(String, String)` (instance) | `ahn.b(String, String, String)` (static) |
| `LoggedIn` state constructor | `us90.<init>(User)` | `bhc0.<init>(User)` |
| `User` premium fields | `R0`, `y`, `B0` | `U0`, `z`, `E0` |
| computed paid helper | `z22.k(User, f9d)Z` | re-resolved by shape |
| `MaxHooksUserData` | unchanged (matched by `MaxHooksUserData(isAdmin=` literal) | |
| `EnergyConfig` constructors | unchanged (matched by parameter lists) | |
| debug `BuildTarget` class | `go3`, field `a` | `ku3`, field `a` |
| login signal / empty singleton | `Lri00;` / `Loi00;.a` | `Lfe20;` / `Lce20;.a` |
| dark palette `<clinit>` | `Lo0m;` (unchanged since 6.104.x, per hxreborn 6.106.x) | `Lo0m;` |
| dark scrim `<clinit>` | — | `Lse5;` |
| dark/light page ternaries | — | `Lhe90;`, `Lq3e;` |

The `User` fields (`U0`/`z`/`E0`) are resolved through `User.toString()` labels and the
field-usage shapes, so they did not need a fingerprint change — only this table. The few
`app.morphe.util` helpers the patches use are implemented locally in
`dev.hyzor.patches.util` (`Dex.kt`) and `duolingo/shared/ToString.kt` rather than pulled in
from the shared patch library.

## How the app decides you are premium

Duolingo keeps the decision on the device, on the `User` model
(`com.duolingo.data.user.User`) that comes back with the session:

| Field | Serialized name | Meaning |
|---|---|---|
| `z` | `hasPlus` | the classic Super flag |
| `E0` | `subscriberLevel` | `FREE` / `LITE` / `PREMIUM` / `GOLD` |
| `U0` | — | computed "paid" bit read by every paid helper (`hasPlus` or the other flags) |
| `T0` | — | computed "MAX" bit read by `MaxHooksUserData` (`hqq.<init>` reads `user.T0` into `hasMax`) |

The last two are calculated rather than serialized, so the patch finds them through
the helpers that read them (the paid-bit field-usage shape for `U0`, the `MaxHooksUserData`
constructor for `T0`) instead of through `toString()`.

The values are written into the `User` instance that the `LoggedIn` state wraps
(`Lese0.<init>(User)` in 6.110.2, `bhc0.<init>(User)` in 6.107.4, `us90` in 6.104.5), so only the signed-in account is
affected — opening a friend's profile still shows their real state — and the fields are set
again every time the state is rebuilt from a fresh server user. `EnergyConfig`'s primary
constructor gets `move p1, p2` and its Kotlinx default-args constructor gets `move p2, p3`
(the leading argument is the default-args mask), so the current energy is the maximum
whichever constructor the app uses.

MAX additionally sets the computed MAX bit, forces every method that checks the
`VIDEO_CALL_IN_PATH` / `VIDEO_CALL_IN_PRACTICE_HUB` feature and clears the two
`VideoCallTabCtaButtonState` upsell flags that would otherwise open the purchase screen from
the bottom bar.

## Disable login integrity

`LoginRequest$EmailLoginRequest` carries a fourth constructor parameter, the login
integrity signal. On a re-signed sideload that signal fails attestation and login is
rejected. The app already ships an empty signal singleton (the one the normal email
login path passes), so the patch loads that instance instead of the supplied
parameter inside the constructor. That covers the builder, the shared-login lambda
and the Kotlinx serializer. Every other Duolingo patch depends on it.

## AMOLED dark theme

Ported from [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(GPL-3.0-only). Duolingo's dark theme is dark grey (`#131f22` page, `#202f36` cards); the
patch makes it pure black in three places:

| Anchor | 6.110.2 / 6.107.4 | Change |
|---|---|---|
| dark palette `<clinit>` | `Ld1n;` / `Lo0m;` | first literal `#ff131f22` (page) → `#ff000000` |
| dark scrim `<clinit>` | `Lcl5;` / `Lse5;` | first literal `#cc131f22` (scrim) → `#cc000000` |
| dark/light page ternaries | `Lzre;->b`, `Lg9f;->c` / `Lhe90;`, `Lq3e;` | the dark branch constant `-0xece0de` (`#ff131f22`) → `-0x1000000` (`#ff000000`) |
| `res/values-night/colors.xml` | `juicySnow`, `juicySnow50`, `juicySnow70` | `#131f22` / `#80131f22` / `#b3131f24` → black / `#80000000` / `#b3000000` |

The literals are matched as raw values (wide `const` palette/scrim, 32-bit `const` page
pair with a small `MatchAfterWithin` window), so they survive the obfuscation pass; the
colors.xml edit catches the resource-driven surfaces the DEX constants do not. In 6.107.4
the literals are wrapped in `ppl.d(…)`/`ppl.c(…)` calls, which does not change the patch —
only the literal feeding the helper is replaced. Upstream's version also wires the patch
into its in-app patch-settings screen; that infrastructure does not exist in this bundle,
so the port ships without it and defaults off (a pure-black theme is a matter of taste).

## Disable tracking

Duolingo 6.110.2's third-party tracking surface (same SDK set as 6.107.4), all covered by one
default-on patch. The SDK anchors (`SentryAndroid.init`, `AdjustInstance.initSdk`) are
unobfuscated and unchanged; the app-side caller names in the table are from 6.107.4:

| SDK | What it is | Hook |
|---|---|---|
| Sentry (`io.sentry.android.core`) | crash/error reporting, performance spans and **screen session replay** to `ingest.us.sentry.io`; the app configures it in `nr.configure(...)` and boots it from the coroutine `fn20` | `SentryAndroid.init` returns early — the disabled scopes make every app-side `Sentry.*` call a no-op |
| Adjust (`com.adjust.sdk`) | install/attribution (app token, invite listeners); bootstrapped from the coroutine `u10` — the one method `jadx` fails to decompile, so the call site was resolved in smali | `AdjustInstance.initSdk` returns early; no activity handler is ever created |
| Google Analytics for Firebase | automatic events + the UMP consent flow (`dm70`) that sets consent GRANTED for consenting users | manifest: `firebase_analytics_collection_enabled = false` (stock) kept, plus `firebase_analytics_collection_deactivated = true`, `google_analytics_adid/ssaid_collection_enabled = false`; measurement services + receiver disabled |
| Ad SDKs (AdMob, Facebook Audience Network, IronSource/LevelPlay, Vungle, Pangle, Moloco, Unity) | advertising-ID collection and mediation init | manifest: auto-init providers disabled, `AdService` disabled, `AD_ID` + `ACCESS_ADSERVICES_*` + install-referrer permissions removed |

The stock manifest already ships `firebase_messaging_auto_init_enabled = false`,
`com.facebook.sdk.AutoLogAppEventsEnabled = false` and `AdvertiserIDCollectionEnabled =
false`, so Facebook's own telemetry is off in the stock build and the patch leaves the
Facebook login SDK and Firebase Messaging (push) alone. Duolingo's first-party event stream
(`lg1`/`b4b0`-keyed events to its own backend) is app functionality and stays.

## First-run onboarding

A fresh install (6.110.2, walked on a clean install) opens a welcome page titled
**Learn for free. Forever.** with two buttons: **GET STARTED** and **I ALREADY HAVE AN
ACCOUNT**. The email-login path is the one the port depends on: tap **I ALREADY HAVE AN
ACCOUNT** to reach the **Enter your details** sign-in screen (Username or email / Password /
**SIGN IN**, with **FORGOT PASSWORD**, **SIGN IN WITH GOOGLE** and **SIGN IN WITH FACEBOOK**
below). **Disable login integrity** exists because a re-signed sideload fails Play attestation
and the stock email login is rejected, so signing in with username + password through this
build is itself a check; the flow needs a throwaway account.

After the sign-in lands on the **Welcome back, …!** screen, tap **START MINI REVIEW** (opens a
lesson; BACK returns) and dismiss any seasonal prompt (**NOT NOW** on the year-in-review
prompt) to reach the learning-tree home screen, which is where the Super Dashboard and
profile badge are checked. On the home screen, the top-left **Profile** button opens the
profile; its **Settings** gear sits close to the status bar — tap the lower half of the gear
(around y≈200 on a 1080×2424 screen) because a tap at y≈160 is swallowed by the status bar
region and did not open Settings.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, `disableLoginIntegrityPatch`, the
base of every other patch, depends on it. Checked statically on 6.110.2 (2026-12-24): the
default patch set applies with `--validate` and the stock SHA-1 is in the patched DEX.

Device A/B on the Pixel 9 emulator (Android 16, 2026-12-24), both builds of 6.107.4 signed with the
project key and updated in place: the build without the fix logged `403 Forbidden`
(`PERMISSION_DENIED`, reason `ACCESS_DENIED`) from `firebaseinstallations.googleapis.com` on
every launch; with the fix, two launches logged no refusal and no
`FIS_AUTH_ERROR`. 6.107.4 is the
version that was installed, not the current target. Delivery of an actual push was not tested.

## Verification

Static, on the 6.110.2 APKM (arm64-v8a + 480/640dpi, versionCode 2523) with the built bundle
(Morphe Desktop v2.8.0, all six patches, `--validate`):

| Check | Result |
|---|---|
| `tools/verify_fingerprints.py` | all four pinned class/method anchors resolve |
| Apply with `--validate` | all six patches apply (Super variant; 14 of 92714 classes made mutable; MAX variant 30 of 92714) |
| Login constructor | `sget-object Lda40;->a` replaces the supplied `Lga40` signal before the field write |
| Login builder | static `Lf8n;->b(String, String, String)` is the only match |
| `LoggedIn(user)` | `Lese0.<init>` sets `U0` and `z`, `E0` = `PREMIUM`; MAX variant also sets `T0` and `E0` = `GOLD` |
| `EnergyConfig` | primary constructor starts `move p1, p2`, default-args constructor `move p2, p3` |
| RampUp timer | both `RampupTimerState$Paused` and `$Tick` constructors start with `const p1, 0xe10` |
| Debug mode | `Lux3.<init>` gets `const/4 v0, 1` + `iput-boolean … .a:Z` |
| AMOLED DEX | `Ld1n` page literal → `const-wide 0xff000000L`, `Lcl5` scrim → `0xcc000000L`, `Lzre->b` / `Lg9f->c` dark branches → `const -0x1000000` |
| AMOLED resources | `values-night` `juicySnow*` are `#000000` / `#80000000` / `#b3000000` |
| Tracking DEX | `SentryAndroid.init(Context, ILogger, OptionsConfiguration)` and `AdjustInstance.initSdk` start with `return-void` |
| Tracking manifest | all five ad/attribution permissions gone; the Adjust/FB-ads/AdMob/IronSource×2/Vungle providers, the two measurement services + `AdService` and the measurement receiver disabled; `firebase_analytics_collection_deactivated` = `true` added |
| Launcher | manifest goes from 218 `activity-alias` / 216 `LAUNCHER` entries to 4 / 2 (the second launcher entry is a stock `HOME`-category activity, not an icon alias) |
| MAX variant DEX | `T0` = true and `E0` = `GOLD`; three `VIDEO_CALL_IN_PATH` / `VIDEO_CALL_IN_PRACTICE_HUB` checks forced to `const/16 …, 1`; `Lzvf0` (`VideoCallTabCtaButtonState`) constructor zeroes the two upsell boolean parameters |

6.110.2 device round, on the physical Pixel 9 (`48050DLAQ007ZS`, Android 17), Super variant,
clean install — the old 6.104.3 install (older key) was uninstalled first, so this round also
covers the clean-install login path and records the first-run flow above:

| Surface | Result |
|---|---|
| Install / cold start | `adb install` succeeds; cold start lands on the signed-in home, no `FATAL EXCEPTION`; `dumpsys package` reports 6.110.2 (2523) |
| Email login | clean install signed in with username + password through the re-signed build (login integrity holds) |
| Home header | the top-right button is **Super Dashboard** instead of the Super upsell |
| Super dashboard | member view: “SUPER duolingo”, **Manage Features** with **Unlimited energy** checked, **No ads** |
| Profile | the **SUPER** badge is on the avatar card; profile body pure black |
| Settings | pure black; **DEBUG OPTIONS** opens `DebugActivity` — `6.110.2 (2523) built Dec 18 11:40 AM ET` |
| Tracking | cold start with no `FATAL EXCEPTION`; logcat shows `App measurement deactivated via the manifest`, zero Sentry output and only Adjust's "Adjust not initialized" warnings; `dumpsys package` declares no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission; home and a start of the Spanish review lesson still work |

Not exercised on 6.110.2: the MAX variant on device, the RampUp timer (test account has no
RampUp challenge) and the dynamic-icon patch on device (verified by the manifest check).
The 6.110.2 screenshots are in `.tmp/duolingo/6.110.2/screenshots/`.

Static, on the supplied 6.107.4 APKM with the built bundle (all six patches, `--validate`):

| Check | Result |
|---|---|
| `tools/verify_fingerprints.py` | all four pinned class/method anchors resolve |
| Apply with `--validate` | all six patches apply (Super variant; 14 of 90139 classes made mutable) |
| Login constructor | `sget-object Lce20;.a` replaces the supplied signal before the `Lfe20` field write |
| Login builder | static `ahn.b(String, String, String)` is the only match; the delegating `mwo.k(String, String)` is not matched |
| `LoggedIn(user)` | `U0` and `z` set, `E0` = `PREMIUM`; the MAX option also applies and validates |
| `EnergyConfig` | primary constructor starts `move p1, p2`, default-args constructor `move p2, p3` |
| RampUp timer | both `RampupTimerState$Paused` and `$Tick` constructors start with `const p1, 0xe10` |
| Debug mode | `ku3.<init>` gets `const/4 v0, 1` + `iput-boolean … .a:Z` |
| AMOLED DEX | `o0m` page literal → `const-wide 0xff000000L`, `se5` scrim → `0xcc000000L`, `he90`/`q3e` dark branches → `const -0x1000000` (day `const/4 -0x3` kept) |
| AMOLED resources | `values-night` `juicySnow*` are `#000000` / `#80000000` / `#b3000000` |
| Tracking DEX | `SentryAndroid.init` starts with `return-void` (original body dead below); `AdjustInstance.initSdk` starts with `return-void` |
| Tracking manifest | all five ad/attribution permissions gone; the Adjust/FB-ads/AdMob/IronSource×2/Vungle providers, the two measurement services + `AdService` and the measurement receiver disabled; `firebase_analytics_collection_deactivated` = `true` added |
| Launcher | manifest goes from 429 `activity-alias` / 214 `LAUNCHER` entries to 5 / 2 (the second launcher entry is a stock `HOME`-category activity, not an icon alias) |

The MAX variant was validated but not decompiled; the MAX-only DEX checks below are carried
over from 6.104.5 where the same fingerprints produced them.

On-device, Super variant, from a fresh install on the emulator — see the note below the
table for the 6.107.4 round:

| Surface | Result (6.104.5 round) |
|---|---|
| Install / cold start | installs and starts; no `FATAL EXCEPTION` |
| Email login | a fresh install signs in with username + password through the re-signed build, i.e. the login-integrity patch holds |
| Home header | the top-right button is **Super Dashboard** instead of the Super upsell |
| Super dashboard | member view: “SUPER duolingo”, **Manage Features** with **Unlimited energy** checked, **No ads** |
| Profile | the **SUPER** badge is on the avatar card |
| Settings | **DEBUG OPTIONS** opens `DebugActivity` |
| Launcher | one `MAIN`/`LAUNCHER` entry (the manifest check above) |

6.107.4 device round, on the Android 16 emulator (Pixel 9, API 36), Super variant,
updated in place from the 6.104.5 install (same signer, so the session and app data were
kept — the sign-in itself therefore carried over rather than being re-walked):

| Surface | Result |
|---|---|
| Install / cold start | `adb install -r` succeeds; cold start lands on the signed-in home, no `FATAL EXCEPTION`; `dumpsys package` reports 6.107.4 (2510) |
| Session | the signed-in account survives the in-place update; no login re-walk was needed |
| Home path | dark-mode page background is pure black (AMOLED patch, verified by screenshot) |
| Profile | the **SUPER** badge is on the avatar card; profile body pure black |
| Super dashboard | member view: “SUPER duolingo”, **Manage Features** with **Unlimited energy** checked, **No ads** |
| Settings | pure black; **DEBUG OPTIONS** opens `DebugActivity` — `6.107.4 (2510) built Nov 30 10:53 AM ET` |
| Tracking | in-place update from the previous round, cold start with no `FATAL EXCEPTION`; logcat shows `App measurement deactivated via the manifest`, zero Sentry output; `dumpsys package` declares no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission (the only match is the stock `android.ext.adservices` optional-library declaration); home path still renders and lessons open |

Not exercised on 6.107.4: a clean-install email login (the session carried over; the login
path is covered statically — the constructor signal swap — plus the 6.104.5 on-device
round), the MAX variant on device, the RampUp timer (test account has no RampUp challenge)
and the dynamic-icon patch on device (verified by the manifest check).

## Limitations

Only the client-side decision is changed. Subscription state that the Duolingo
backend owns (purchase, restore, live AI/video-call entitlement, account pages) still
sees the real account, and this build is still a re-signed sideload — the login
integrity patch keeps email login working, but it does not make the app pass Play
Integrity anywhere else.
