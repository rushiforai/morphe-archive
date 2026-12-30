# NotiAlarm

`com.soosu.notialarm`, `COMPATIBILITY_NOTIALARM`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-05 against com.soosu.notialarm 1.3.29 (versionCode 350103236; Google Play
arm64 splits via gplaydl, merged with APKEditor; app label NotiAlarm; signer CN=soosu,
OU=soosu studio, O=soosu studio, cert SHA-256 5848c223...2df3). Native Kotlin app (no
Flutter/RN), 247k methods over 5 dex. Ads are a large mediation stack (GMA 2927 hits, Meta
1115, AppLovin/MAX 20, Unity/IronSource/Vungle/Pangle/InMobi 24921); Play Billing 628,
Firebase, Play Integrity.
PairIP is the license-check wrapper only: the manifest Application is
com.pairip.application.Application, which calls LicenseClient.checkLicense(Context) from
attachBaseContext (and LicenseContentProvider, which is registered, calls it too), but there
is no libpairipcore.so and no VMRunner/SignatureCheck. Re-signed builds fail the check, get
LicenseActivity and exit, so Disable license check returns from checkLicense.
Premium is local: AppPreference.isPremiumUser() reads the "is_premium_user" boolean from the
"app_preference" SharedPreferences file, and every premium gate calls it (the BillingClient
wrapper d10 seeds its cached premium state from it, the billing UI state k10 starts from it,
MainActivity and DetailActivity check it). Enable Premium returns true from that getter; the
Play Billing client, the product premium_upgrade_2026 and setPremiumUser stay intact.

Verified 2026-11-05: NotialarmSmokeTest passes; the CLI (no -f) applies both patches;
apkanalyzer shows checkLicense's return-void first and isPremiumUser starting with
const/4 v0, 0x1; return v0. Emulator (x86_64, same test key): re-signed stock fails
LicenseClient ("Licensing service could not process request") and stays on
SplashScreenActivity; a license-only build starts and Settings shows "Premium Upgrade" plus
an ad banner; the full patched build reaches MainActivity, Settings shows "Premium User" and
the banner is gone.

2026-12-22: updated to version 1.3.54 (versionCode 350103261, Play, same signer), no patch code changed.
NotialarmSmokeTest PASS, CLI 2.7.0 --validate without -f applied the four patches, full comparison: 9 changed
methods. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-11-25: updated to version 1.3.35 (versionCode 350103242, Play arm64, same signer). The two anchors
(LicenseClient.checkLicense(Context), AppPreference.isPremiumUser()) were looked up in 1.3.31 and 1.3.35
with dexindex; smoke test passed; CLI patched without -f.

2026-11-27: updated to version 1.3.37 (versionCode 350103244). Smoke test passed; CLI without -f applied every patch. Runtime not run. 1.3.35 dropped.

2026-11-29: updated to 1.3.40 (350103247), Play arm64-v8a, same signer; anchors unchanged (dexindex diff), smoke-tested
and CLI without -f; runtime NOT_RUN. 1.3.37 dropped.

2026-12-03: updated to version 1.3.44 (versionCode 350103251, Play arm64 merged, same signer). IsPremiumUserFingerprint
OK-unique on the real matcher; LicenseClient.checkLicense unchanged. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.

2026-12-03: Disable telemetry added (forceFirebaseManifestSwitches): the unshrunk Firebase Analytics (+ad id), Crashlytics
(arbiter log line present), Sessions and Performance (ConfigurationConstants flags) SDKs are all bundled and read as off.
Remote Config / ABT (shared analytics connector), Play Integrity, Play Billing and isPremiumUser are not touched.

2026-12-03: Disable ads added. Ads are only Google's next-generation Mobile Ads SDK (+ UMP) through the developer's wrapper
com.soosu.nextgen.admobnative (all names kept); no mediation adapters are bundled (the "com.google.ads.mediation.*" strings
are the SDK's adapter-name registry). Every surface (splash and foreground app-open, detail interstitial, native alert ad,
exit banner) is gated by AdmobConsentManager.getCanRequestAds (ow2.a()/b(), AppApplication.d()), and the SDK is only
initialized from ow2.c() when it is true. The patch makes getCanRequestAds return false and gatherConsent (suspend,
resolves to Boolean) return Boolean.FALSE at once, so the SDK is never initialized, no ad loads and the UMP consent form is
not shown (the user-opened privacy options form is untouched). Every other MobileAds static the wrapper calls
(setUserMutedApp, setRequestConfiguration) is only reached after initialize, so none can throw. Side effects: the consent
answer reads false for the whole session (analytics event field), MainActivity runs the instant consent coroutine on each
resume, and FullAlertActivity sends one UMP consent-info request (no form) per alert. Both anchors OK-unique on the real
matcher; bytecode checked by a whole-APK method diff (2 changed methods); runtime NOT_RUN.

2026-12-11: updated to 1.3.46 (350103253, Play arm64, same signer). NotialarmSmokeTest 1/0;
CLI 2.1.1 without -f applied all four (output 0633C62939A37F99B41068AE068FDF517ECD94A4740B1ABAD9C7691DFCE997BB);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

2026-12-13: updated to 1.3.51 (350103258). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (main-session); runtime NOT_RUN.

2026-12-19: updated to version 1.3.52 (versionCode 350103259, Play, same signer), no patch code changed.
Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.

2026-12-24: updated to version 1.3.56 (versionCode 350103263, same signer). Smoke test and real matcher pass;
CLI without -f applied the default patches. Stock comparison of the defaults: 9 methods in 7 classes,
manifest unchanged. Runtime NOT_RUN.

## Newer notes
