# MyFitnessPal

`com.myfitnesspal.android`, `COMPATIBILITY_MYFITNESSPAL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-18 against com.myfitnesspal.android 26.37.0 (versionCode 51401) from
APKPure. 26.37.0 removed the old local `SubscriptionPreferences.getPremiumPlusEnabled`
gate; premium is now server-driven through queryenvoy `FeatureState` objects
(feature + entitlement + tier). The patch overrides the two enum-companion parsers
(Entitlement -> Entitled, Tier -> PremiumPlus), which is the single conversion point
for every feature state deserialized from the server.

Re-verified 2026-09-28 against 26.38.0 (versionCode 51448) from APKPure: the same
companion parsers still match and the patched output returns Entitled/PremiumPlus.

Verified 2026-10-07 against 26.39.0 (versionCode 51509, APKPure base split): all
patches apply unchanged; MyFitnessPalSmokeTest passes.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

Verified 2026-10-14 against 26.41.0 (versionCode 51589, APKPure XAPK merged, arm64; the
owner keeps only the latest verified version). Enable Premium+ now finds both parsers by
shape (static (String) -> Entitlement/Tier on the enum's companion, reading its Unknown
fallback) instead of the R8 names `$a`/`a`; the entitlement enums are unchanged. 26.41.0 adds
the Datadog SDK (RUM, crash/ANR, network tracing): the new Disable Datadog telemetry makes
the app's DatadogRumStartDecision function (kept return type + SkipReason.FLAG_DISABLED
branch) always return Skip(FLAG_DISABLED), so the SDK core is never initialized.
MyFitnessPalSmokeTest passes.

Emulator 2026-10-14 (26.41.0, logged out): no crash. The app never logs Datadog start-up, so the
Datadog skip is verified in bytecode only.

2026-10-25: updated to version 26.42.0 (versionCode 51610; APKPure XAPK merged, same
signer); MyFitnessPalSmokeTest passes; CLI (no -f) changes only the Entitlement/Tier
parsers and the Datadog start decision. Emulator not re-run for this bump.

## Until 25 December 2026, from inside the entry

2026-10-28: updated to 26.43.0 (versionCode 51626, arm64-v8a). Both patches apply
unchanged: smoke test green, CLI without -f applied both, and the patched Datadog start
decision decompiles to Skip(FLAG_DISABLED).

2026-11-04: updated to 26.44.0 (versionCode 51651; Play arm64 split bundle merged, same
signer). Both patches apply unchanged: smoke test green and CLI without -f applied both.

2026-11-11: updated to 26.45.0 (versionCode 51670): all fingerprints unique on the real matcher; smoke test passed.

2026-11-22: updated to 26.46.0 (versionCode 51691, Google Play). Signer changed: the Play-delivered
base APK is signed by the Google Play app signing key (SHA-256 e391b849...dc28, CN=Android, O=Google
Inc.) and its v3 block also carries the old MyFitnessPal LLC cert (rotation lineage), so both are
listed. Smoke test passes, no anchor changes. APK from Play. apksigner lineage confirms Signer #1 e2f39185 then #2 e391b849.
Smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.

2026-12-03: updated to 26.47.0 (versionCode 51732, same signer cert). 26.47.0 removed the Datadog
SDK entirely (no com/datadog classes, no datadog strings), so the Disable Datadog telemetry patch
was dropped. Enable Premium+ anchors (Entitlement/Tier companion parsers) are unchanged and
OK-unique on the real matcher. Runtime not run.

2026-12-03: new Disable telemetry on 26.47.0. Firebase Analytics/ad ID, Sessions, Performance and the
Crashlytics arbiter (library key strings; the arbiter getter is the ()Z call after the registrar
lambda's monitor-enter, its log line is stripped), Amplitude (Amplitude.process, "Logged event with
type: "), the Facebook SDK event funnel ("KillSwitch is enabled..." string) and every concrete
AppsFlyerLib start, logEvent, setCustomerIdAndLogSession, logSession, logAdRevenue and
updateServerUninstallToken override (9 methods, found by superclass; deep link calls untouched, so
OneLink deep-link resolution after the patch is UNTESTED at runtime). Left alone: Braze (renamed, no stable API anchor; its custom events are in-app message
triggers and its pipeline carries campaign delivery, so analytics is not cleanly separable) and
Firebase Remote Config / Installations / Messaging, Split feature flags. Ads (not patched): Google
Mobile Ads with Fyber, Vungle, Amazon APS and IMA mediation, no UMP.

Verified 2026-12-03 on 26.47.0: fresh smoke test, CLI without -f accepted, 19-method whole-APK diff
(2 entitlement parsers + 8 Disable telemetry methods outside AppsFlyer + 9 AppsFlyer) equals the expected set. Runtime NOT_RUN.

2026-12-03: new Disable ads on 26.47.0. R8 renamed most of the Google Mobile Ads classes, so the
shared GMA load hooks do not fit; instead the app's own ad gate is forced. Every ad decision asks the
local entitlement check `hasFeature(Feature.AdFree)` (shape: returns Boolean, takes the queryenvoy
Feature enum, compares the lookup with Entitlement.Entitled via if-ne; the sibling check compares with
Hidden). It is moved into a static helper that answers true for Feature.AdFree and runs the stock lookup
for every other feature (the check method has no free register for an inline test). Second, the Flow
collector that maps the server feature map to the ad-free Boolean (anchor: emit() reading
Feature.AdFree then Entitlement.Entitled, unique) emits true on its not-entitled branch; that state
feeds the MfpActivity banner gate, the ad view models and the food editor banner. Works without
Enable Premium+: only the ad gate (and its upsell entry points) reads as ad-free, no other feature
check or server state changes. Both fingerprints OK-unique on the real matcher. Left alone:
MobileAds.initialize (classic GMA loads without it), the AdView load calls (they sit behind the gate;
not run on a device), Entitlement.Hidden visibility. Known residual: the ad-free flow is a stateIn
with an initial false, so a cold start may attempt one ad before the feature map first arrives.

Verified 2026-12-03: fresh smoke test (all three patches together), CLI without -f (alone and combined),
whole-APK method diff alone = 3 entries (the check, the new helper, the collector's emit). Runtime NOT_RUN.

2026-12-11: updated to 26.49.0 (51812, Play arm64-v8a, same signer). MyFitnessPalSmokeTest 1/0;
CLI 3/3 (output 15F7C882698F6F803FD6C47526F75223DB9A9046E15234A165137617CB1A094D); independent
verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.

2026-12-17: updated to version 26.50.0 (Play arm64 build, versionCode 51889, same signer).
MyFitnessPalSmokeTest PASS; CLI 2.7.0 without -f; full comparison: 21 changed methods + 1 helper, the same
set as 26.49.0. Runtime NOT_RUN.

2026-12-23: opt-in "Hide main tabs" (Plan, Progress, Coach taken out of the finished list) and "Disable streak popups".
Read in the 26.50.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-24: opt-in "Compact food diary" (two sizes in dimens.xml, only used by the diary's rows, steps row and notes).

## Newer notes
