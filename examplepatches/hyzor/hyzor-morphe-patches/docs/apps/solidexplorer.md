# Solid Explorer

Package `pl.solidexplorer2`, supported target `3.6.5` (versionCode `306051`, APKM).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/`](../../patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/).

| Patch | Default | What it does |
|---|---|---|
| Enable Pro | on | Reports the free license as Pro, so the Pro features unlock and the ads are gone. |
| Disable telemetry | on | Forces the app's analytics switch off and pins the Firebase/Google Analytics collection flags in the manifest. |

## Port notes

"Enable Pro" is a port of the Solid Explorer 3.6.1 patch in
[hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches). The `isPro()` condition
and "Disable telemetry" are adapted from
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra),
both GPLv3.

The tested artifact is the APKMirror 3.6.5 APKM (`base.apk` plus `arm64-v8a`, `armeabi-v7a`,
`x86` and `x86_64` splits, versionCode `306051`). All of the patched code is in `base.apk`; the
splits only carry native libraries.

### Why 3.6.6 is not supported yet

3.6.6 added an `IconSetsChooser.resolvesIcons()` filter and a license check in
`plugins.iconpacks.IconPacksProxy`. With the license reporting Pro they hide the paid icon sets
whose payload is not installed: stock 3.6.6 lists all eight, the patched build five, and
"Enable Pro" alone reproduces it. The public BholeyKaBhakt patch set has the same regression.
Re-derive the icon-pack and billing behaviour before adding 3.6.6.

The evidence for that comparison is `.tmp/solid_explorer/3.6.6/`: the stock APKM plus six
screenshots (patched and stock icon-set lists side by side). That directory is a decision
record, not a retained target, so it sits outside the three-directory retention cap in
`AGENTS.md` — it is the only place the regression is documented frame by frame.

## How the app decides you are Pro

Solid Explorer keeps the license decision in one immutable record,
`pl.solidexplorer.licensing.LicenseDetails`:

```text
a: LicenseState   UNKNOWN / CHECKING / TRIAL / UNLICENSED / LEGACY_PREMIUM /
                  SUBSCRIBER / PREMIUM_PRO / ERROR
b: String         productId
c: Long           trialStartDate
d: Long           trialEndDate
e: String         revokedReason
```

Everything else reads that record:

- `FeatureGate.isAccessGranted()` is
  `LicenseState.getPRO().contains(LicensingManager.currentLicenseDetails.state)`, and
  `getPRO()` is `{SUBSCRIBER, PREMIUM_PRO}`. The Pro gates — folder encryption, storage
  analyser, backup sync, icon sets — are all built on it.
- `LicenseDetails.isPro()` is the same predicate compiled as a switch over the enum.
- `adsEnabled()` is `state == UNLICENSED` and drives the ads.
- `isLicensed()`, `isStateResolved()`, `isTrialStarted()` and the paywall screens read the same
  field directly or through `getState()`.

`LicensingManager` publishes the record through a `MutableStateFlow`, seeded with
`LicenseState.UNKNOWN`. It is rebuilt from the backend response, from the on-disk
`LicenseCache` and from Play Billing reconciliation, and every one of those paths funnels
through the single `LicenseDetails.<init>`.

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

Why `isPro()` rather than `adsEnabled()`, which the upstream 3.6.1 hook used: `adsEnabled()` is
only true for `UNLICENSED`, so a record in `TRIAL`, `ERROR`, `UNKNOWN` or `CHECKING` was left
locked. That matters on devices where the license does not resolve — the app explicitly falls
back to `ERROR` ("State unresolved after initialize — falling back to ERROR", and
`LicensingManager` does the same when the billing client cannot be set up and the license cache
is empty), and `isStateResolved()` reports those states as unresolved. `isPro()` is "not already
entitled", so it covers them, while `SUBSCRIBER` and `PREMIUM_PRO` are left alone and a real
subscriber keeps the subscriber UI instead of being relabelled.

Rewriting the field rather than the getters matters: `adsEnabled()` and `isPro()` compare the
field directly, so patching `getState()` alone would leave the ads on.

The `LicenseState` field of `LicenseDetails` has a single-letter name (`a` in 3.6.5) that R8 is
free to change, so the field is taken from the constructor's own `iput-object` rather than
hard-coded; the patch fails with an actionable message if there is not exactly one. The hook
also needs one free local register (it uses `v0`), so it checks the constructor's register
count before injecting — with no locals, `v0` would alias `p0` and the injected `move-result`
would corrupt `this`, which would only fail as a runtime `VerifyError`.

Only the state is forged: the product id, the trial dates and the rest of the record are what
the app received, and nothing server-side changes.

### Colour schemes (not patched)

The colour schemes are à-la-carte Play Billing products
(`SELicenseManager.Product.isPurchased()`), not part of the license record. A hook forcing that
getter was tried and dropped: the list needs a working `queryProduct` call, so its effect could
not be observed here, and it does nothing for a free/Pro scheme set. Revisit on a device with
working Play Billing.

## Disable telemetry

`SEApp.setAnalyticsEnabled(boolean)` is the app's single analytics/Crashlytics switch, called
from `SEApp.onCreate`, from its preference listener and from `OnboardingActivity`'s consent
screen. The patch overwrites the argument register at method entry:

```smali
const/4 p0, 0x0
```

That is deliberate rather than an early `return-void`: the original body then stores
`analyticsEnabled = false`, skips creating the analytics tracker and crash service, and tells
any instance that already exists to stop collecting. An early return would leave the field as
the caller set it.

A second, internal `patch` block pins the Firebase and Google Analytics collection flags in
`AndroidManifest.xml`. The 3.6.5 manifest already ships
`firebase_analytics_collection_enabled=false` and `firebase_crashlytics_collection_enabled=false`,
so the runtime switch is the one that matters; the patch adds the rest of the canonical "off"
keys (`firebase_analytics_collection_deactivated`, the performance and in-app-messaging flags
and the Google Analytics storage/ad-id flags) so a future build that starts reading them stays
silent.

Firebase **Auth** is untouched: sign-in and the license backend keep working, and the patch
only silences reporting.

## First-run onboarding

The patched 3.6.5 build was installed fresh and onboarded before the drawer/settings checks.
`OnboardingActivity` is also a telemetry consumer: its consent handling is one of the three
callers of `SEApp`'s `setAnalyticsEnabled()` (see *Disable telemetry*).

FILL: the onboarding pages and their buttons were not recorded by title on 3.6.5; the next
clean install should list them, and note whether the patched build still shows the
usage-statistics consent page (the switch is still shown, but the flag it drives is forced off).

## Verification

Static checks:

- `tools/verify_fingerprints.py` resolves both anchors against the stock APKM:
  `LicenseDetails.<init>` (five-argument) and `SEApp.setAnalyticsEnabled(Z)`.
- Morphe Desktop 2.4.0 applies the bundle to the stock APKM with `--validate --exclusive`:
  every fingerprint matches exactly once (the fingerprint's field filter pins the single
  `iput-object` of the state field).
- The patched DEX was disassembled: `if-nez` + `PREMIUM_PRO` before the constructor's
  `return-void`, and `const/4 p0, 0x0` at the head of `setAnalyticsEnabled()`.
- The patched manifest was decoded with `aapt2 dump xmltree`: all twelve collection keys are
  present exactly once, with the "off" values (`_deactivated=true`, everything else `false`).

Device run on an Android 16 x86_64 emulator (`sdk_gphone64_x86_64`, API 36), patched 3.6.5
installed fresh and onboarded:

| Check | Result |
|---|---|
| Drawer header | **Pro** badge next to the app name |
| Settings → Icon set | all eight sets listed, no Pro locks; **Paper** applies (green check) with no paywall |
| Cold start / file browsing | works, no `FATAL EXCEPTION` in logcat |
| Profile → Privacy options | the "Send usage statistics" switch is still shown (it is the preference), but the switch it drives is forced off |

Not exercised:

- **Colour schemes** — they need Play Billing, which the emulator lacks; they load normally on a
  real device.
- **Analytics actually stopping** — no working Play services to observe an upload either way.
- Folder encryption, backup sync and the paywall screens in general; the icon-set gate uses the
  same `FeatureGate`.
- A real `SUBSCRIBER` account — that branch is deliberately left alone.
