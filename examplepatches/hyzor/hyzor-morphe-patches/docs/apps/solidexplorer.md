# Solid Explorer

Package `pl.solidexplorer2`, supported target `3.7.2b` (versionCode `307021`, APKM, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/`](../../patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/).

Both patches are on by default.

## Port notes

"Enable Pro" is a port of the Solid Explorer 3.6.1 patch in
[hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches). The `isPro()` condition
and "Disable telemetry" are adapted from
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra),
both GPLv3. The `isInitialized` preset replaces that upstream set's fix for
[its issue #83](https://github.com/BholeyKaBhakt/android-patches-xtra/issues/83), which forced
`FeatureGate.isApplicable()` to true; see
[Features that wait for the licensing manager to start](#features-that-wait-for-the-licensing-manager-to-start).

The tested artifact is the APKMirror APKM (`base.apk` plus one `arm64-v8a` split). All of the patched code
is in `base.apk`.

R8 renames almost everything the patches touch, so every name is derived structurally. In 3.7.2b:

| Role | 3.7.2b |
|---|---|
| `LicenseDetails` | `ff4` (state field `a`) |
| `LicensingManager` / `isInitialized` | `pl.solidexplorer.licensing.k` / `k.c` |
| `FeatureGate` | `licensing.f` |
| `SEApp.setAnalyticsEnabled` | `SEApp.q` (analytics flag `S`) |

`LicensingManager.initialize(...)` takes obfuscated helper types that move with each build, so its
fingerprint does not pin the parameter list: the `"initialize() done: state="` string plus the sole
`sput-boolean` onto the manager identify it. The `<clinit>` anchor does not pin the StateFlow
implementation type for the same reason.

## How the app decides you are Pro

Solid Explorer keeps the license decision in one immutable record, `LicenseDetails` (`ff4` in 3.7.2b), with
fields in declaration order:

```text
a: LicenseState   UNKNOWN / CHECKING / TRIAL / UNLICENSED / LEGACY_PREMIUM /
                  SUBSCRIBER / PREMIUM_PRO / ERROR
b: String         productId
c: Long           trialStartDate
d: Long           trialEndDate
e: String         revokedReason
```

`LicenseState` keeps its name, but its constant fields are single letters (`d` UNKNOWN, `e` CHECKING, `f`
TRIAL, `h` UNLICENSED, `q` LEGACY_PREMIUM, `t` SUBSCRIBER, `A` PREMIUM_PRO, `B` ERROR), and the PRO set
`{SUBSCRIBER, PREMIUM_PRO}` is a static `Set` field built in its `<clinit>`. Everything else reads that
record:

- `FeatureGate.isAccessGranted()` (`licensing.f.d()`) is
  `PRO_SET.contains(LicensingManager.currentLicenseDetails.state)`. The Pro gates — folder
  encryption, storage analyser, backup sync, icon sets — are all built on it.
- `isPro()` (`ff4.b()`) is the same predicate, compiled as `ordinal() == 5 || ordinal() == 6`.
- `isLicensed()` (`ff4.a()`) is `isPro() || state == LEGACY_PREMIUM`.
- `isStateResolved()` (`ff4.c()`) is "not CHECKING, ERROR or UNKNOWN".
- The ads and paywalls compare the raw field: drawer and settings code checks
  `state == UNLICENSED` and `state == LEGACY_PREMIUM` directly off the record, so the field
  itself has to be rewritten, not a getter.

`LicensingManager` (`c()` returns the current record, `i(...)`
publishes a new one) publishes the record through a `MutableStateFlow`, seeded with an
`UNKNOWN` record. It is rebuilt from the backend response, from the on-disk cache and from
Play Billing reconciliation, and every one of those paths funnels through the single
`LicenseDetails.<init>`.

## Enable Pro

At the end of `LicenseDetails.<init>`, if `isPro()` is false the state is rewritten to
`PREMIUM_PRO`:

```smali
invoke-virtual {p0}, LicenseDetails;->isPro()Z
move-result v0
if-nez v0, :keep
sget-object v0, LicenseState;->PREMIUM_PRO:LicenseState;
iput-object v0, p0, LicenseDetails;->a:LicenseState;
:keep
return-void
```

Why `isPro()` rather than the ads check: the ads check only matches `UNLICENSED`, so a record
in `TRIAL`, `ERROR`, `UNKNOWN` or `CHECKING` was left locked. That matters on devices where
the license does not resolve — the app explicitly falls back to `ERROR` ("State unresolved
after initialize — falling back to ERROR", and `LicensingManager` does the same when the
billing client cannot be set up and the license cache is empty), and `isStateResolved()`
reports those states as unresolved. `isPro()` is "not already entitled", so it covers them,
while `SUBSCRIBER` and `PREMIUM_PRO` are left alone and a real subscriber keeps the
subscriber UI instead of being relabelled.

No name is hard-coded: the state field comes from the constructor's own `iput-object`; the `isPro()` name
comes from a structural fingerprint (`Enum.ordinal()` against the literals 5 and 6; the sibling predicates
have no `ordinal()` call); and the `PREMIUM_PRO` constant's field comes from `LicenseState.<clinit>` (the
first `sput-object` of a `LicenseState` field after the `"PREMIUM_PRO"` string). The patch fails with an
actionable message if any derivation is not unique. It also checks that the constructor has a free local
for `v0`: with none, `v0` would alias `p0` and the injected `move-result` would corrupt `this`, which only
shows as a runtime `VerifyError`. The constructor takes six arguments
(`LicenseState, String, Long, Long, String, int`), the `int` being Kotlin's default-argument mask.

Only the state is forged: the product id, the trial dates and the rest of the record are what
the app received, and nothing server-side changes.

### Features that wait for the licensing manager to start

Forging the state has a side effect: the record reads as resolved and Pro from the first seed, so the
start-up path that calls `LicensingManager.initialize(...)` is short-circuited and its `isInitialized` flag
stays false. Every feature gated on that flag then stays hidden instead of merely locked:

- the paid icon sets are missing from the icon-set list (stock lists eleven sets, a constructor-only patch
  the five free ones);
- the storage analyser does not register its volume tools;
- the account screen's licensing switch stays invisible, and the folder-encryption legacy-premium check
  reads the same flag.

R8 inlined `FeatureGate.isApplicable()` into direct reads of the field, so there is no method left to force.
The patch presets the flag where the class is initialized instead: it derives the field's name from the sole
`sput-boolean` in `initialize(...)` and appends `const/4 v0, 0x1` + `sput-boolean` at the end of
`LicensingManager.<clinit>`. `initialize(...)` still runs when explicitly forced. The manager's
auth/billing/backend setup stays dormant, which the surfaces above do not depend on.

### Colour schemes (not patched)

The colour schemes are à-la-carte Play Billing products
(`SELicenseManager.Product.isPurchased()`), not part of the license record. A hook forcing that
getter was tried and dropped in this repository: the list needs a working `queryProduct` call,
so its effect could not be observed here, and it does nothing for a free/Pro scheme set.
(The upstream set does force that getter; it is deliberately not ported here.) Revisit on a
device with working Play Billing.

## Disable telemetry

`SEApp.setAnalyticsEnabled(boolean)` (`q` in 3.7.2b) is the app's single
analytics/Crashlytics switch, called from `SEApp.onCreate` (with the `analytics_enabled`
preference), from its preference listener and from `OnboardingActivity`'s consent handling.
The patch overwrites the argument register at method entry:

```smali
const/4 p0, 0x0
```

That is deliberate rather than an early `return-void`: the original body then stores
`analyticsEnabled = false`, skips creating the analytics tracker and crash
service, and tells any instance that already exists to stop collecting. An early return would
leave the field as the caller set it. The fingerprint anchors on the `sput-boolean` of
`SEApp`'s only static boolean field plus the `FirebaseAnalytics.getInstance` call that creates
the tracker, not on the obfuscated method/field letters.

A second, internal `patch` block pins the Firebase and Google Analytics collection flags in
`AndroidManifest.xml`. The stock manifest ships
`firebase_analytics_collection_enabled=false` and `firebase_crashlytics_collection_enabled=false`,
so the runtime switch is the one that matters; the patch adds the rest of the canonical "off"
keys (`firebase_analytics_collection_deactivated`, the performance and in-app-messaging flags
and the Google Analytics storage/ad-id flags) so a future build that starts reading them stays
silent.

Firebase **Auth** is untouched: sign-in and the license backend keep working, and the patch
only silences reporting.

## First-run onboarding

Walked on a clean install of 3.7.2b. Stock and patched builds show the same flow:

1. `OnboardingActivity`, page 1: "Welcome, dear User!" → **Let's start!**
2. Page 2: "What will you use Solid Explorer for?" (Cloud storage / Network & NAS /
   Organizing local files / Working with archives / Protecting private files / Freeing up
   space) → **SKIP**
3. Page 3: "Let's show your files" → **Grant access**, which opens the system
   *All files access* settings for the app: turn on **Allow access to manage all files**,
   then Back.
4. "Storage access granted" → **Continue** → "You're all set." → **Continue**.
5. Lands on the main screen (`SolidExplorer`, "My Files"). No sign-in is required.

Shortcut that skips step 3's settings screen:
`adb shell appops set pl.solidexplorer2 MANAGE_EXTERNAL_STORAGE allow` (works before or
during the flow; reinstalling the app resets it). There is no usage-statistics consent page: the
`analytics_enabled` preference defaults to false.

## Verification

Morphe CLI 2.8.0 (2026-12-21), applied with `--validate`: 4 classes mutable, all hooks and the twelve
manifest keys read back from the patched APK. Fresh install on an emulator (Android 16, x86_64, running the
arm64 APKM through ARM translation):

| Check | Result |
|---|---|
| Cold start / onboarding / file browsing | works, no `FATAL EXCEPTION` in logcat |
| Drawer header | **Pro** badge next to the app name |
| Settings → Icon set | all eleven sets listed, no Pro badges; **Paper** applies with no paywall |
| Storage analyser | opens with both volume cards (Internal Memory, SDCARD) |
| Ads | none in drawer, settings or the file list |
| logcat | no `LicensingManager` lines; `FA: App measurement deactivated via the manifest` |

On 3.7.0b, taps on the icon-set grid landed one row below the tapped preview; go by the green check, not the
tap point.

Not exercised:

- **Colour schemes**: they need Play Billing. The emulator's Play Store rejects the billing client (`In-app
  billing API version 3 is not supported on this device`, `Billing setup: ok=false, code=3`), so the list
  spins forever and "Unable to restore purchase" snackbars appear, on the stock app too. That is not a patch
  regression.
- **Analytics actually stopping**: there is no upload to observe either way.
- Folder encryption, backup sync and the paywall screens in general.
- A real `SUBSCRIBER` account, which the patch deliberately leaves alone.
