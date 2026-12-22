# Solid Explorer

Package `pl.solidexplorer2`, supported target `3.7.2b` (versionCode `307021`, APKM, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/`](../../patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/).

| Patch | Default | What it does |
|---|---|---|
| Enable Pro | on | Reports the free license as Pro, so the Pro features unlock and the ads are gone; also presets the licensing manager's initialized flag so the features waiting on it (paid icon packs, storage analyser volumes) are listed instead of hidden. |
| Disable telemetry | on | Forces the app's analytics switch off and pins the Firebase/Google Analytics collection flags in the manifest. |

## Port notes

"Enable Pro" is a port of the Solid Explorer 3.6.1 patch in
[hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches). The `isPro()` condition
and "Disable telemetry" are adapted from
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra),
both GPLv3. The `isInitialized` preset is the 3.7.0b form of that upstream set's fix for
[its issue #83](https://github.com/BholeyKaBhakt/android-patches-xtra/issues/83)
(`717c0ea3a`, "unlock the Pro icon packs and other features"), which forced
`FeatureGate.isApplicable()` to true; see *Features that wait for the licensing manager* below.

The tested artifact is the APKMirror 3.7.2b APKM (`base.apk` plus one `arm64-v8a` split,
versionCode `307021`, minSdk 29 — up from 23 in 3.6.5/3.6.6). All of the patched code is in
`base.apk`; the split only carries native libraries. The 3.7.2b port keeps the 3.7.0b hook
design; only R8's names moved and the `LicensingManager.initialize` parameter list changed
(see below). The 3.7.0b artifact was versionCode `307003`.

### Why 3.6.6 was not supported, and what changed in 3.7.0b

3.6.6 added an `IconSetsChooser.resolvesIcons()` filter and made the icon-pack list (and other
features) wait on `FeatureGate.isApplicable()`. With the license forged to Pro, the licensing
manager never starts, `isApplicable()` stays false, and the paid icon sets disappear (stock
3.6.6 lists eight sets, the locally patched build listed five — the comparison evidence is in
`.tmp/solid_explorer/3.6.6/`, retained as a decision record). Upstream fixed the same
regression by forcing `isApplicable()` true.

3.7.0b kept the regression (stock lists eleven icon sets here; a constructor-only patch lists
the five free ones) and additionally R8-renamed almost everything the patches touch:
`LicenseDetails` became `lc4` in the default package, `LicensingManager` is
`pl.solidexplorer.licensing.k`, `FeatureGate` is `licensing.f`, `SEApp.setAnalyticsEnabled`
is `SEApp.p`, and `FeatureGate.isApplicable()` no longer exists as a method — R8 inlined it
into direct reads of the `LicensingManager.isInitialized` field (`k.c`). The port therefore
re-derives every name structurally and presets that field instead of forcing a method
(see *Enable Pro*).

3.7.2b moved the R8 letters again without changing the structure: `LicenseDetails` is now
`ff4` (state field `a`), `LicensingManager` stayed `licensing.k` (`isInitialized` is still
`k.c`), `SEApp.setAnalyticsEnabled` is `q` (analytics flag `S`), and
`LicensingManager.initialize(...)` now takes `(Application, Lcd3;, Z, I, Lo71;)` instead of
the 3.7.0b `(Application, Loa3;, Z, I, Lw61;)`. Since those helper types are obfuscated
and moved with the build, the `LicensingManagerInitializeFingerprint` no longer pins the
parameter list; the `"initialize() done: state="` string plus the sole `sput-boolean` onto
the manager identify it uniquely, and the `<clinit>` anchor no longer pins the StateFlow
implementation type (`Lf28;` in 3.7.0b, `Le78;` in 3.7.2b).

## How the app decides you are Pro

Solid Explorer keeps the license decision in one immutable record. In 3.7.2b it is `ff4`
(descriptor `Lff4;`; `lc4` in 3.7.0b, `LicenseDetails` in 3.6.5), with fields in declaration
order:

```text
a: LicenseState   UNKNOWN / CHECKING / TRIAL / UNLICENSED / LEGACY_PREMIUM /
                  SUBSCRIBER / PREMIUM_PRO / ERROR
b: String         productId
c: Long           trialStartDate
d: Long           trialEndDate
e: String         revokedReason
```

`LicenseState` kept its name in 3.7.0b/3.7.2b, but its constant fields are single letters
(`d` UNKNOWN, `e` CHECKING, `f` TRIAL, `h` UNLICENSED, `q` LEGACY_PREMIUM, `t` SUBSCRIBER,
`A` PREMIUM_PRO, `B` ERROR), and the PRO set `{SUBSCRIBER, PREMIUM_PRO}` is a static `Set`
field built in its `<clinit>` (`getPRO()` in 3.6.5). Everything else reads that record:

- `FeatureGate.isAccessGranted()` (`licensing.f.d()` in 3.7.0b/3.7.2b) is
  `PRO_SET.contains(LicensingManager.currentLicenseDetails.state)`. The Pro gates — folder
  encryption, storage analyser, backup sync, icon sets — are all built on it.
- `LicenseDetails.isPro()` (`ff4.b()` in 3.7.2b, `lc4.b()` in 3.7.0b) is the same predicate,
  compiled as `ordinal() == 5 || ordinal() == 6`.
- `LicenseDetails.isLicensed()` (`ff4.a()` in 3.7.2b, `lc4.a()` in 3.7.0b) is
  `isPro() || state == LEGACY_PREMIUM`.
- `isStateResolved()` (`ff4.c()` in 3.7.2b, `lc4.c()` in 3.7.0b) is "not CHECKING, ERROR or
  UNKNOWN".
- The ads and paywalls compare the raw field: drawer and settings code checks
  `state == UNLICENSED` and `state == LEGACY_PREMIUM` directly off the record, so the field
  itself has to be rewritten, not a getter.

`LicensingManager` (`licensing.k` in 3.7.0b/3.7.2b; `c()` returns the current record, `i(...)`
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

The names the hook needs are all R8's to change in 3.7.0b/3.7.2b, so none is hard-coded: the
state field comes from the constructor's own `iput-object` (single letter, `a` here); the
`isPro()` name (`b` here) comes from a structural fingerprint (`Enum.ordinal()` against the
literals 5 and 6 — the sibling predicates `a()` and `c()` have no `ordinal()` call); and the
`PREMIUM_PRO` constant's field (`A` here) comes from `LicenseState.<clinit>` (the first
`sput-object` of a `LicenseState` field after the `"PREMIUM_PRO"` string). The patch fails
with an actionable message if any derivation is not unique. The hook also needs one free
local register (it uses `v0`), so it checks the constructor's register count before
injecting — with no locals, `v0` would alias `p0` and the injected `move-result` would
corrupt `this`, which would only fail as a runtime `VerifyError`. (Both 3.7.0b and 3.7.2b
constructors have 9 registers for 7 inputs, so two locals are free.)

3.7.0b's constructor shape carried into 3.7.2b: there is exactly one, six arguments
(`LicenseState, String, Long, Long, String, int`), the trailing `int` carrying Kotlin's
default-argument mask inline. In 3.6.5 the five-argument body and a synthetic delegating
constructor were separate.

Only the state is forged: the product id, the trial dates and the rest of the record are what
the app received, and nothing server-side changes.

### Features that wait for the licensing manager to start

Forging the state has a side effect, first seen on 3.6.6 (upstream issue #83 above): the
record reads as already resolved and Pro from the first seed, so the start-up path that calls
`LicensingManager.initialize(...)` is short-circuited — on a patched 3.7.0b build the manager
emits no log lines at all, where the stock build logs `initialize() done: state=…` — and its
`isInitialized` flag stays false. Every feature gated on `FeatureGate.isApplicable()` (exactly
that flag) then stays hidden instead of merely locked:

- the paid icon sets are not iterated into the icon-set list at all (the list builder skips
  the icon-packs proxy plugin until the flag is set): stock 3.7.0b lists eleven sets, a
  constructor-only patch lists the five free ones;
- the storage analyser plugin reports its pre-initialization types, so its volume tools are
  not registered;
- the account screen's licensing switch stays invisible, and the folder-encryption
  legacy-premium check reads the same flag.

In 3.6.5/3.6.6 `isApplicable()` was a named method on `FeatureGate.Companion`, and upstream's
fix forced it to return true. In 3.7.0b/3.7.2b R8 inlined it: the call sites read the
`LicensingManager.isInitialized` field (`k.c`) directly, and no method remains to force. The
equivalent single write is to preset the flag where the class is initialized: the patch
derives the field's name from the sole `sput-boolean` in `LicensingManager.initialize(...)`
(next to its `"initialize() done: state="` log line) and appends `const/4 v0, 0x1` +
`sput-boolean` at the end of `LicensingManager.<clinit>`. Every current reader then sees the
value upstream's fix produces, a future reader is covered too, and `initialize(...)` still
runs when explicitly forced (`!initialized || forceRefresh` proceeds). On a patched build
the manager's AuthManager/billing/backend setup consequently stays dormant — the same state
the forged record already produced before this preset existed; the surfaces above do not
depend on that setup having run.

### Colour schemes (not patched)

The colour schemes are à-la-carte Play Billing products
(`SELicenseManager.Product.isPurchased()`), not part of the license record. A hook forcing that
getter was tried and dropped in this repository: the list needs a working `queryProduct` call,
so its effect could not be observed here, and it does nothing for a free/Pro scheme set.
(The upstream set does force that getter; it is deliberately not ported here.) Revisit on a
device with working Play Billing.

## Disable telemetry

`SEApp.setAnalyticsEnabled(boolean)` (`q` in 3.7.2b, `p` in 3.7.0b) is the app's single
analytics/Crashlytics switch, called from `SEApp.onCreate` (with the `analytics_enabled`
preference), from its preference listener and from `OnboardingActivity`'s consent handling.
The patch overwrites the argument register at method entry:

```smali
const/4 p0, 0x0
```

That is deliberate rather than an early `return-void`: the original body then stores
`analyticsEnabled = false` (`S` in 3.7.2b, `P` in 3.7.0b), skips creating the analytics
tracker and crash
service, and tells any instance that already exists to stop collecting. An early return would
leave the field as the caller set it. The fingerprint anchors on the `sput-boolean` of
`SEApp`'s only static boolean field plus the `FirebaseAnalytics.getInstance` call that creates
the tracker, not on the obfuscated method/field letters.

A second, internal `patch` block pins the Firebase and Google Analytics collection flags in
`AndroidManifest.xml`. The 3.7.0b/3.7.2b manifest ships
`firebase_analytics_collection_enabled=false` and `firebase_crashlytics_collection_enabled=false`,
so the runtime switch is the one that matters; the patch adds the rest of the canonical "off"
keys (`firebase_analytics_collection_deactivated`, the performance and in-app-messaging flags
and the Google Analytics storage/ad-id flags) so a future build that starts reading them stays
silent.

Firebase **Auth** is untouched: sign-in and the license backend keep working, and the patch
only silences reporting.

## First-run onboarding

Re-walked on a clean install of 3.7.2b; it is the same five-screen flow as 3.7.0b (stock and
patched builds walk the same flow; the patched build's analytics switch is forced off behind
the preference either way):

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
during the flow; reinstalling the app resets it). There is no usage-statistics consent page
in the 3.7.0b/3.7.2b flow: `SEApp.onCreate` reads the `analytics_enabled` preference, which
defaults to false.

## Verification

Static checks (3.7.2b):

- `tools/verify_fingerprints.py` resolves all five anchors against the stock APKM:
  `ff4.<init>` (six-argument), `ff4.b()`, `licensing.k.d(...)` (initialize),
  `licensing.k.<clinit>`, and `SEApp.q(Z)V`.
- Morphe CLI 2.8.0 (observed 2026-12-21) applies the bundle to the stock APKM with
  `--validate --exclusive`: every fingerprint matches exactly once (4 classes made mutable).
- The patched DEX was disassembled: `invoke-virtual ff4.b()` + `sget-object
  LicenseState.A` + `iput-object` to `ff4.a` before the constructor's `return-void`;
  `const/4 v0, 0x1` + `sput-boolean k.c` at the end of `LicensingManager.<clinit>`;
  `const/4 p0, 0x0` at the head of `SEApp.q()` (assembled in `q`'s parameter register,
  overriding the incoming `z`).
- The patched manifest was decoded with `aapt2 dump xmltree`: all twelve collection keys are
  present exactly once, with the "off" values (`_deactivated=true`, everything else `false`).
- The output signer is the project key (SHA-256 `07c15a63…`).

Device run (3.7.2b, Android 16, API 36, `sdk_gphone64_x86_64` emulator `emulator-5554`;
the arm64-v8a-only APKM runs through Berberis ARM translation), installed fresh and
onboarded per *First-run onboarding*:

| Check | Result |
|---|---|
| Cold start / onboarding / file browsing | works through all five onboarding pages, no `FATAL EXCEPTION` in logcat |
| Drawer header | **Pro** badge next to the app name |
| Settings → Icon set | all eleven sets listed, no Pro badges; **Paper** applies with the green check and no paywall |
| Storage analyser | opens with both volume cards (Internal Memory, SDCARD) |
| Ads | none in drawer, settings or the file list |
| logcat | no `LicensingManager` lines; `FA: App measurement deactivated via the manifest` |

Not exercised:

- **Colour schemes** — they need Play Billing, which the emulator lacks (`Billing setup:
  ok=false, code=3` in the stock log); they load normally on a real device.
- **Analytics actually stopping** — the manifest deactivation line is observed patched
  (`App measurement deactivated via the manifest`, vs `disabled` stock), and the patched DEX
  forces the runtime switch off, but there is no upload to observe either way.
- Folder encryption, backup sync and the paywall screens in general; the icon-set gate uses
  the same `FeatureGate`.
- A real `SUBSCRIBER` account — that branch is deliberately left alone.

### 3.7.0b verification record (historical)

Static checks on 3.7.0b: `verify_fingerprints.py` resolved `lc4.<init>` (six-argument),
`lc4.b()`, `licensing.k.d(...)`, `licensing.k.<clinit>` and `SEApp.p(Z)V`; Morphe CLI 2.6.3
applied with `--validate --exclusive` (4 classes made mutable); the patched DEX carried the
same three hooks and the signer was the project key.

Device runs on the same emulator, installed fresh and onboarded per *First-run onboarding*:

| Run | Check | Result |
|---|---|---|
| Phase 1 — constructor-only Enable Pro (no `isInitialized` preset), in-place update | Drawer header | **Pro** badge next to the app name |
| | Settings → Icon set | only the five free sets list (Circles, Squares, Classic, Material, Expressive); Paper and the Shadow/Unfolded sets missing — the 3.6.6 regression, reproduced |
| | logcat | no `LicensingManager` lines at all (the manager never starts); `FA: App measurement deactivated via the manifest` |
| Stock 3.7.0b, comparison | Drawer header / Icon set / logcat | no Pro badge; eleven sets listed, the six paid ones (Paper, Shadow Squares, Shadow Circles, Shadow Rings, Unfolded Circles, Unfolded Squares) each carrying a 👑Pro badge; manager logs `initialize() done: state=ERROR` (billing unavailable on the emulator) |
| Phase 2 — with the `isInitialized` preset, clean install | Cold start / file browsing | works, no `FATAL EXCEPTION` in logcat |
| | Drawer header | **Pro** badge next to the app name |
| | Settings → Icon set | all eleven sets listed, no Pro badges; **Paper** applies (green check, still checked on reopen) with no paywall; Shadow Circles/Rings selectable likewise |
| | Storage analyser | opens with both volume cards (Internal Memory, SDCARD) |
| | Ads | none in drawer, settings or the file list |

One 3.7.0b quirk worth knowing: taps on the icon-set grid landed one row below the tapped
preview in that build (selection confirmed by the green check band rather than the tap
point), so re-tapping after a screenshot was the reliable way to select a specific set.
