# Duolingo

Package `com.duolingo`, supported targets `6.110.2` (beta, APKM, versionCode 2523, minSdk 29)
and `6.109.5` (stable, APKM, versionCode 2520, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/duolingo/`](../../patches/src/main/kotlin/dev/hyzor/patches/duolingo/).

*Enable Premium* and *Disable tracking* are on by default; the other five patches are off. The patches
are ported from [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches)' 6.98.4 set, plus
the AMOLED dark theme from [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches).

APKMirror's 403 can block the download script; the operator then saves the arm64-v8a, 480+640dpi APKM by hand.
APKMirror showed no stable 6.107 build, so check the beta label before picking a stable target.

## Port notes

The same structural fingerprints cover both targets; only the obfuscated names differ:

| Hook | 6.109.5 | 6.110.2 |
|---|---|---|
| Email login builder | `q5o.a(String, String, String)` (static) | `Lf8n;->b(String, String, String)` (static) |
| `LoggedIn` state constructor | `Lgae0.<init>(User)` | `Lese0.<init>(User)` |
| debug `BuildTarget` class | `Luv3;`, field `a` | `Lux3`, field `a` |
| login signal / empty singleton | `Luv30;` / `Lrv30;.a` | `Lga40;` / `Lda40;.a` |
| dark palette `<clinit>` | `Lwqm;` | `Ld1n;` |
| dark scrim `<clinit>` | `Lcj5;` | `Lcl5;` |
| dark/light page ternaries | `Lche;->b`, `Lkye;->c` | `Lzre;->b`, `Lg9f;->c` |

- The `User` premium fields differ: paid / `hasPlus` / level / MAX are `T0`, `z`, `D0`, `S0` in 6.109.5 and
  `U0`, `z`, `E0`, `T0` in 6.110.2. `T0` is the paid bit in one and the MAX bit in the other, so never
  hard-code them; they are resolved through `User.toString()` labels and field-usage shapes. `MaxHooksUserData` is matched by its
  `MaxHooksUserData(isAdmin=` literal, and the `EnergyConfig` constructors by their parameter lists.
- `EmailLoginBuilderFingerprint` must match the static three-`String` method. A `(String, String)` wrapper
  that only delegates to it has no signal load and would break the empty-signal
  lookup.
- The few `app.morphe.util` helpers the patches need are local, in `dev.hyzor.patches.util` (`Dex.kt`) and
  `duolingo/shared/ToString.kt`.

## How the app decides you are premium

Duolingo keeps the decision on the device, on the `User` model
(`com.duolingo.data.user.User`) that comes back with the session (field names from 6.110.2):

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
(`Lese0.<init>(User)` in 6.110.2, `Lgae0.<init>(User)` in 6.109.5), so only the signed-in account is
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

Duolingo's dark theme is dark grey (`#131f22` page, `#202f36` cards); the patch makes it pure black. The
class names are in [Port notes](#port-notes):

| Anchor | Change |
|---|---|
| dark palette `<clinit>` | first literal `#ff131f22` (page) → `#ff000000` |
| dark scrim `<clinit>` | first literal `#cc131f22` (scrim) → `#cc000000` |
| dark/light page ternaries | the dark branch constant `-0xece0de` (`#ff131f22`) → `-0x1000000` (`#ff000000`) |
| `juicySnow`, `juicySnow50`, `juicySnow70` in `res/values-night/colors.xml` | `#131f22` / `#80131f22` / `#b3131f24` → black / `#80000000` / `#b3000000` |

The literals are matched as raw values (wide `const` palette/scrim, 32-bit `const` page
pair with a small `MatchAfterWithin` window), so they survive the obfuscation pass; the
colors.xml edit catches the resource-driven surfaces the DEX constants do not. Upstream also wires the
patch into its in-app patch-settings screen, which this bundle does not have.

## Disable tracking

Duolingo 6.110.2's third-party tracking surface (6.109.5 has the same hooks), all covered by one
default-on patch. The SDK anchors (`SentryAndroid.init`, `AdjustInstance.initSdk`) are
unobfuscated and unchanged; the app-side caller names in the table are from 6.107.4 and were not looked up again:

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

## Google sign-in through Morphe MicroG

Google refuses the re-signed app, so **SIGN IN WITH GOOGLE** only returns to the sign-in screen
(`UNREGISTERED_ON_API_CONSOLE` in `logcat`). *GmsCore support* (off by default) sends it to Morphe
MicroG 8.0 or newer; the hooks are shared with Chess.com and explained on
[its page](chess-com.md#google-sign-in-through-morphe-microg). Duolingo is the app that needs the
version-check hook described there: without it, tapping the button did nothing visible.

- **Verified 2026-12-25** on 6.110.2 on the `Pixel_9_20GB` emulator (Android 16, x86_64) with
  MicroG 8.0.0. The default set alone was refused as above. With the patch, MicroG's account sheet
  opened and Duolingo answered "There's no Duolingo profile with this Google account", so Google
  had accepted the sign-in. 6.109.5 only had the patch applied with `--validate`.
- **Not exercised:** creating a profile, an existing Google-linked profile, push notifications and
  purchases through MicroG, and Android 13 and older.

## Push registration on a re-signed build

`disableLoginIntegrityPatch`, the base of every other patch, depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). The stock SHA-1 is in the patched DEX of both targets.

Device A/B on the Pixel 9 emulator (Android 16, 2026-12-24) with 6.107.4: without the fix, every launch
logged `403 Forbidden` (`PERMISSION_DENIED`, reason `ACCESS_DENIED`) from
`firebaseinstallations.googleapis.com`; with it, two launches logged no refusal and no `FIS_AUTH_ERROR`.
Delivery of an actual push was not tested.

## Verification

`tools/device_test.py` (2026-12-27, physical Pixel 9, Android 17, 6.110.2 Super, signed in): every check passes. It
covers the Super Dashboard with **Unlimited energy**, Analytics and the ad permissions.
The unpatched app was not run, because replacing the installed app would erase its data.

**Static** (2026-12-27, Morphe Desktop 2.8.0). All seven patches apply with `--validate` to both targets with
Super, and to 6.109.5 with MAX. The default set makes 8 of 92,207 classes mutable on 6.109.5; all seven make 77
with Super (77 of 92,714 on 6.110.2) and 93 with MAX. The 6.109.5 DEX and manifest were compared with stock: login
signal swap, premium fields, `EnergyConfig`, RampUp timer (3600 in both `RampupTimerState` constructors), debug
flag, AMOLED literals and tracking hooks and permissions. *Disable dynamic app icon* takes the manifest from 218
`activity-alias` entries to 4, and the MAX build has `S0`/`GOLD` set, the three `VIDEO_CALL_IN_*` checks forced and
the two upsell flags cleared.

**6.110.2, physical Pixel 9** (Android 17), Super variant, clean install:

- Email login with username and password works through the re-signed build. No fatal exception.
- The home header shows **Super Dashboard**; the dashboard is the member view (**Unlimited energy**
  checked, **No ads**), and the profile has the **SUPER** badge.
- Profile and Settings are pure black; **DEBUG OPTIONS** opens `DebugActivity`.
- `logcat` shows `App measurement deactivated via the manifest`, no Sentry output and only Adjust's "not
  initialized" warnings. `dumpsys package` has no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer
  permission. Home and a lesson still work.

**6.109.5, physical Pixel 9** (Android 17, 2026-12-27), default patches with Super, clean install: email login works,
and every `tools/device_test.py` check passes (Super Dashboard, **Unlimited energy**, no crash, Analytics off, no ad
permissions).

**Not exercised:** the optional patches on a device with 6.109.5, the MAX variant on a device, the RampUp timer (the test account has no
challenge), and the dynamic-icon patch on a device.

## Limitations

Only the client-side decision is changed. Subscription state that the Duolingo
backend owns (purchase, restore, live AI/video-call entitlement, account pages) still
sees the real account, and this build is still a re-signed sideload — the login
integrity patch keeps email login working, but it does not make the app pass Play
Integrity anywhere else.
