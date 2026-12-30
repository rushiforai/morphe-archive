# IrCode Finder

`ru.wasiliysoft.ircodefindernec`, `COMPATIBILITY_IR_CODE_FINDER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Smoke-tested 2026-10-15 against ru.wasiliysoft.ircodefindernec "14.17.0 build 206 InAPP"
(versionCode 206, APKPure XAPK merged with APKEditor, arm64-v8a only). Signer: v3 lineage
from a Play-generated key (bd76d6d6...4849) to CN=Vitaliy Vasilchenko, O=WasiliySoft, SHA-256
79131c22...c2c3 for SDK 33+ (Play app signing key upgrade); Play source stamp. No packer or
shield. The app is R8-renamed; ads are Yandex Mobile Ads 8.3.0 (Google only through Yandex
mediation), whose class and method names are kept. Disable ads:
  - Banners: the banner helper's constructor (14.17.0: m6.<init>(String, LinearLayout, Z, I),
    the only place a BannerAdView is built; found by that shape plus its
    BannerAdSize$a.sticky and BannerAdView.<init> calls) sets the container GONE and returns
    right after storing it, after the super call. That covers all four units
    (R-M-10827245-1/2/3 on PagerFragment, SmartScanActivity, ScanActivity and
    NotFoundIrServiceActivity). Its destroy method null-checks the banner and the job, and
    the refresh coroutine is only launched from the skipped tail.
  - Interstitial: the suspend loader (14.17.0: xd2.a(Activity, String, long, Continuation),
    the only place an InterstitialAdLoader is built; found by its "InterstitialAdLoadResult"
    log tag, the InterstitialAdLoader.<init> call and its (?, String, long, ?) shape) returns
    kotlin.Unit at once, like its own load-failure path. Unit (14.17.0: lp5) is found by
    its toString "kotlin.Unit"; null is the fallback. MainActivity's R-M-10827245-5 is never
    loaded.
The Yandex SDK init, the PREF_PREMIUM / billing logic and Play Integrity are untouched.
CloudActivity sends a Play Integrity token with cloud catalogue requests, so the server
may reject re-signed builds there; that is a signing effect, not caused by the patch.

2026-12-15: "Disable telemetry" added on the same 14.17.0 APK: shared forceFirebaseManifestSwitches
(Analytics deactivated/ad-ID reads, the Crashlytics key holder's only synchronized ()Z getter since
R8 stripped the log line, the Sessions override; no Performance), and AppMetrica's kept static API:
both AppMetricaLibraryAdapter.activate overloads (the Yandex ads SDK's anonymous activation with
session auto-tracking), AppMetricaLibraryAdapter.reportEvent and AppMetrica.activate return at once.
Not covered: the ads SDK's own stats reporter. It calls activateReporter and then getReporter, and
getReporter activates the reporter with a default config by itself, so an activateReporter hook
would change nothing; getReporter must return a usable IReporter, so it is left alone.

2026-12-15 Disable telemetry: IrCodeFinderSmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (9 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
IrCodeFinderSmokeTest asserts the ads and telemetry hooks. 2026-10-15 CLI (no -f, Disable ads) changed only m6
and xd2. Emulator: stock shows Yandex "Test Ad" banners on the Remotes and Excluded tabs and on
the no-IR notice; patched has ad_container GONE, no BannerAdView, and no crash across
rotations. The scan screens need IR hardware and were not reached; the interstitial did not
show on either build.

## Newer notes
