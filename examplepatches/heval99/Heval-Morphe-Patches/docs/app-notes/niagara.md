# Niagara Launcher

`bitpit.launcher`, `COMPATIBILITY_NIAGARA`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-26 against bitpit.launcher 1.16.33 (versionCode 1639, owner-supplied
universal APK from APKCube; signer CN=Peter Huber, SHA-256 ccb91800...98ed, the same cert as
the APKPure 1.16.28 build). App code and the bundled androidx/Kotlin/Firebase classes are
R8-renamed into b/*; the WorkManager worker classes keep their names. Disable telemetry:
  - The six telemetry workers (GdprConsentSyncWorker, RetentionEventsWorker, the three
    Singular report workers and UsageReportUploadWorker) return Result.success() at entry
    from their renamed doWork (each one's only instance (1 arg)Object method). Success is
    found by its "Success {mOutputData=" toString; success() is its superclass's only static
    no-arg method returning it.
  - The Singular request sender (the only method with the "attribution" path string, shape
    (String, L, KSerializer, L)Object) returns Unit at entry; Unit is the class whose
    toString is "kotlin.Unit", and its INSTANCE field is the sender's own sget-object.
  - The app's Crashlytics enable method (()V, UUID.randomUUID + putString of
    "bitpit.launcher.key.CRASHLYTICS_USER_ID", in the class whose constructor throws
    "FirebaseCrashlytics component is not present.") returns at once.
  - The "firebase_analytics_collection_deactivated" read answers TRUE (shared
    forceAnalyticsDeactivated, bytecode only, no resource re-encode): the app turns
    collection on after its terms screen, and the deactivated switch overrides that.
NiagaraSmokeTest asserts all four steps. The CLI (no -f) applies it and exactly these 9
methods change; resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (x86_64,
stock re-signed vs patched, analytics allowed): Firebase Analytics logged 28 events in stock
and 0 patched ("deactivated via the manifest"); the consent-sync and Singular workers succeed
at once without sending, the follow-up Singular workers are never queued, no retries, no
crash, the launcher works. Side effect: the consent choice is no longer synced to Niagara's
server. HTTP traffic was not captured (the app does not log requests), and a local
crashlytics.installation.id is still created.

Enable Premium (2026-10-27): Niagara keeps its Pro entitlement as a three-boolean account
state (1.16.33: b/gzD9a0YbOD6gO7InQ4, toString "E(1=%s, 2=%s)") that the account JWT parse
builds from the "pro" claim and "flg" bit 0x20000 (a free/no-claim state is
(false,false,true), a Pro claim is (true,true,false)). The first flag is the Pro switch read
by ~100 methods (settings header, feature gates); the second is the account access switch
AccessDeniedActivity finishes on; the third is the app's own trial/no-claim value. The patch
finds the account record constructor (UUID, String, String, <flags>, com.auth0.android.jwt.*),
takes the flags type from its 4th parameter, checks it is three booleans with equals and a
(Z,Z,Z) constructor, and loads 1 into the constructor's first two parameters at entry. The
JWT parse, the DataStore and the Play Billing publishers are left alone, so the third flag
keeps the value the app built. NiagaraSmokeTest asserts the two constants and that the rest
of the constructor is the stock body. The CLI (no -f) applies it with Disable telemetry;
resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (x86_64, stock re-signed
vs patched, same data): stock's Niagara settings header shows "Free version" and the Pro
screen offers the trial; patched shows no "Free version" line and the Pro screen reads
"Thank you for your support." (Discover features / Manage membership), no crash, the home
screen works. Account sync is server-backed and still needs a real account.

2026-11-03: updated to version 1.16.34 (versionCode 1640; Google Play arm64 splits via
gplaydl, merged; same CN=Peter Huber cert ccb91800...98ed). Both patches apply unchanged:
NiagaraSmokeTest passes all five steps (the account state is now b/yqYBor9KUlEcq5s13TeGY4W4Qv1i),
and the CLI (no -f) applies Disable telemetry + Enable Premium; apkanalyzer shows the six
workers' doWork returning Result.success(), the Singular sender returning Unit, the
Crashlytics enable method's return-void, the analytics read forced to Boolean.TRUE and the
(Z,Z,Z) constructor starting with const/4 p1/p2 = 1; resources.arsc and AndroidManifest.xml
stay byte-identical. 2026-11-03 emulator: cold starts OK, settings no longer say "Free version", the Pro screen says "Thank you for your support."
2026-11-04: updated to version 1.16.35 (versionCode 1641; APKPure universal APK with all four
ABIs, since Google Play still served 1.16.34 to our account; same CN=Peter Huber cert
ccb91800...98ed). Both patches apply unchanged: NiagaraSmokeTest passes, the CLI (no -f)
applies Disable telemetry + Enable Premium, apkanalyzer shows the six workers' doWork
returning Result.success(), the Singular sender returning Unit, the Crashlytics enable
method's return-void, the analytics read forced to Boolean.TRUE and the account state's
(Z,Z,Z) constructor (now b/U1OKOurdkv) starting with const/4 p1/p2 = 1; resources.arsc and
AndroidManifest.xml stay byte-identical. Not run on a device yet.

2026-11-05 (issue #123): added "Fix home screen numbers tile" (1.16.35 manager
b/SW2hvp9pUKPwwbUGc7p, builder qy3WTYmS4Jdr8PX6cXmVN, handler
ebDxmR22bhI68maS9WEy4N9l(Tip)Z). The Channels diagnostic tip's message is a fingerprint of
the channel widgets' concatenated hashCode() integers and was shown as a tile of giant
numbers; the handler now answers false. The patch finds the manager, builder and handler by
shape (no obfuscated names). NiagaraSmokeTest asserts the handler returns false and that the
stock handler was const-true. Emulator (fresh 1.16.35, patched build): cold start OK and the
normal onboarding tips still show; the diagnostic tile did not appear on a fresh install (it
needs the user's state/remote config), so its disappearance was not observed at runtime.

2026-11-22 (issue #173): added "Raise widget stack limit" (opt-in, needs Enable Premium; 1.16.37).
Both anchors are in the same R8-renamed class and found by shape: the suspend add method (the
only one with the "Widget stack at " string; iget-boolean Pro flag, if-eqz, const/4 4 is the
Pro maximum, replaced by const/16 0x14) and the stack-full pre-check (same class; (List,Z,object)
returning Object; List.size, move-result, const/4 4, if-lt): its const stays (the register is
also passed on as a selector) and add-int/lit8 size,size,-16 goes right before the if-lt.
The limit of 20 is a chosen value, not an app constant. NiagaraSmokeTest asserts both edits.
Runtime NOT run: whether more than 4 widgets survive restart, backup/restore and sync is
unverified, and the home-screen stack, adapter, restore and popup widget paths were not read.

2026-12-20 (1.16.41): added Custom weather provider (opt-in; Open-Meteo, no account or key; the extension runs
Niagara's own store/cache write by name inside a try, so a network, Open-Meteo or parse error falls back to
Niagara's own service; extension module niagara with unit tests) and Open Breezy Weather (opt-in:
tapping the weather opens Breezy Weather when installed). NiagaraWeatherSmokeTest PASS; FingerprintProbe 8/8
OK-unique; :extensions:niagara unit tests 5/5. CLI 2.7.0 without -f + full comparison on the final bundle: exactly
the fetch method and the Breezy launch method change, the extension classes are added, resources identical.
Runtime on morphe-test (with Enable Premium, fixed location Copenhagen): the home screen shows the temperature,
the weather2 cache holds the Open-Meteo answer, the forecast sheet shows hourly and daily points; with no network
the extension logged the failure and Niagara simply had no weather (no crash). Breezy not installed: the long
press starts nothing, no crash. Open-Meteo is named in the patch description (CC BY 4.0 attribution).

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 1.16.36 (versionCode 1642): all fingerprints unique on the real matcher; smoke test passed.

2026-11-20: updated to version 1.16.37 (versionCode 1643, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.

2026-12-02: updated to version 1.16.39 (versionCode 1645, same signer, Play universal APK). The 6 Fingerprint objects are unique on the real matcher (FingerprintProbe); the class-scoped widget stack-full fingerprint and the numbers-tile handler/manager/builder (found by shape inside the patches) are covered by NiagaraSmokeTest, not by the probe. Smoke test + CLI without -f + decompile check; runtime not run.

2026-12-03: updated to version 1.16.40 (versionCode 1646, same CN=Peter Huber signer; APK from the developer's GitHub release, Play still listed 1.16.39). R8 renamed most targets but the shape fingerprints still match. Enable Premium re-anchored: the account record constructor changed (4 params now), so the patch anchors on the static JWT parse method (strings "pro", "flg", "eml", "sid") and reads the flags class from its invoke-direct <init>(Z,Z,Z)V call. NiagaraSmokeTest asserts the flags constructor starts with const/4 p1/p2 = 1 and is otherwise stock. Runtime NOT_RUN.

2026-12-17: updated to version 1.16.41 (versionCode 1648, same CN=Peter Huber signer, Play). NiagaraSmokeTest PASS, FingerprintProbe 6/6
OK-unique, CLI 2.7.0 without -f applied all four patches; full comparison: 13 methods changed, all intended (6 telemetry workers, Singular
sender, Crashlytics enable, Firebase switch read, Pro flags constructor, numbers-tile handler, widget stack add/full check), manifest
unchanged, only the baseline profiles differ; semantic review done. Runtime NOT_RUN.

2026-12-24 (1.16.41): opt-in Larger font sizes: the font size enum (its <clinit> holds scale_80 .. scale_140) gets 160% and
180%, with two new strings. The app stores the scale as a float and never reads the ordinals. Opt-in, since it is the
first patch here that rewrites the app's resource table. Seen on the emulator.

2026-12-24: updated to version 1.16.42 (versionCode 1649, same signer). Smoke test and real matcher pass; CLI
without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison of the
defaults: 11 methods in 11 classes, manifest unchanged. Opened on the emulator without a crash; the patched
features were not tried there.

## Newer notes

2026-12-26 (1.16.42): new patch "Hide promotions", off by default (it also hides the changelog tile). One method adds and removes all home screen tiles; for the
listed ones it returns before asking whether they should show. Hidden: PRO_PROMOTION, CHANGELOG, PRICE_CHANGES ("Our
Niagara Pro Prices Are Changing", which leads to an offer), APP_USE_SURVEY, WELLBEING_INITIATIVE_FIRST_SURVEY, USAGE_BREAKER_SURVEY, DISCOVERY_CHANNEL_SURVEY.
Everything else stays: permission, default launcher, purchase, account, update, flashlight, terms and analytics consent,
onboarding. DWI_STUDY (invitation to a research study) stays too, since it may also serve people who joined. The patch
fails when a listed name is gone. Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock
comparison pass. On the emulator the changelog tile goes without a gap and the tips and default launcher tiles stay; the
offer, price and survey tiles could not be made to show in stock.

2026-12-27 (owner): "Hide promotions" is selected in Manager. It hides the seven listed tiles only; permission, purchase, account,
update and terms tiles stay.
