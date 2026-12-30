# Add Music

`kgs.com.addmusictovideos`, `COMPATIBILITY_ADDMUSIC`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-05 against kgs.com.addmusictovideos 9.5 (versionCode 121; Google Play arm64
splits via gplaydl, merged with APKEditor; app label Add Music; signer CN=Android, OU=Android,
O=Google Inc., the Play app-signing key, cert SHA-256 f84527d6...f3cd). Native Kotlin app,
249k methods over 5 dex, no PairIP or packer. Ads use the next-gen Google Ads SDK
(com.google.android.libraries.ads.mobile.sdk, R8-repackaged as ads_mobile_sdk.*), 156 refs;
Play Billing 376, Qonversion 3534, Firebase 31.
Premium: Qonversion entitlement "premium", synced by an R8-renamed manager into the
"premium_access" SharedPreferences flag "is_premium" and a StateFlow; the app seeds the flow
from the cached flag at startup and then re-checks Qonversion. Enable Premium returns true
from the manager's static ()Z getter, forces the mapper's Boolean.valueOf input true and
seeds the startup cache read true. A re-signed stock build starts (no app-level signature
check; the Lucky Patcher crash is not reproduced by re-signing alone).

Verified 2026-11-05: AddMusicSmokeTest passes; the CLI (no -f) applies Enable Premium;
apkanalyzer shows the getter returning const/4 v0,1, the mapper's const/4 v0,1 before
Boolean.valueOf and the startup seed const/4 v2,1 after getBoolean("is_premium"). Emulator:
re-signed stock opens the paywall (kgs.billings.PurchaseActivity) after onboarding; the
patched build (same test key and data) goes straight to the main screen with the "PRO"
badge. The interstitial helpers (p5.m.b, p5.n.b) return before loading when W3.c.d() answers
true, so premium also suppresses those ads; the remaining native units are next-gen GMA and
are not patched separately.

2026-11-12: updated to version 9.6 (versionCode 122; Google Play arm64 merged, same signer).
The patch has no Fingerprint objects (shape lookups in execute), so AddMusicSmokeTest and a
CLI patch run (no -f) are the evidence; bytecode only, no runtime check on 9.6.

## Until 25 December 2026, from inside the entry

2026-11-27: updated to version 9.7 (versionCode 123, Google Play arm64 merged, same signer). AddMusicSmokeTest + CLI patch run (no -f) done; bytecode only.

2026-12-03: updated to version 9.8 (versionCode 124, Google Play arm64 merged, same signer). The patch has no Fingerprint objects
(shape lookups in execute): the CLI applied Enable Premium on 9.8 (-f, only because the target was still 9.7; 2 classes), the
entitlement manager body is identical (R8 rename only). Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run. Ads: see the Disable ads
note below.

2026-12-03: added Disable telemetry (forceFirebaseManifestSwitches: Analytics deactivated TRUE + ad id FALSE, Crashlytics getter false,
Sessions override FALSE, Performance off). R8 stripped the Crashlytics log line, so the arbiter's synchronized isAutomaticDataCollectionEnabled()
is found by its shape (CrashlyticsDataCollectionFingerprint, OK-unique on the real matcher, 1 match). Remote Config, Messaging and
Qonversion (the Premium entitlement source and its attribution) are left alone. AppMetrica (Yandex) is left alone: the app never calls
AppMetrica.activate or the Varioqub config API; the 19 call sites are the AppMetrica library itself, its Varioqub adapter and the Yandex Mobile
Ads reporter (yads, AppMetrica.activateReporter), i.e. an ads-SDK internal, so it is covered by the Disable ads patch below (Yandex never starts). AddMusicSmokeTest asserts
the forced reads register-matched (fresh run passed); CLI without -f + whole-APK method diff verified; runtime not run.

2026-12-03: added Disable ads (owner decision: includes the rewarded ads, like Mp3Tagger). Google's next-gen SDK is R8-renamed and started
by one merged Runnable (found by the "APPLICATION_ID missing from the manifest" text; return-void goes in front of the exact
"com.google.android.gms.ads.APPLICATION_ID" read, so MobileAds.initialize and the app's own "initialized" flag never run; the only writer of
that flag). Every preload/show reads that flag, and the loads that do not (banner, native, the preload runnables) go through the static
(Context, Runnable)V "run when ready" queue, which the patch ends (shape: static, AtomicBoolean + ArrayList in its class, "context" string),
so nothing is parked in a list that nothing drains. Yandex Mobile Ads keeps its names: YandexAds.initialize, the manifest provider's
onCreate (returns true) and RewardedAdLoader.loadAd(AdRequest, listener) end at once (both init listeners are empty). The suspend loadAd overload
has no app caller. All five fingerprints OK-unique on the real matcher. AddMusicSmokeTest (fresh) asserts each cut; CLI without -f and the
whole-APK method diff change exactly those 5 methods (also together with Enable Premium + Disable telemetry); runtime not run.
Side effects: a free user without Enable Premium never gets a rewarded ad. The rewarded check (V4/p.a) reports "not available", so the
callers take their own no-ad branch (the audio picker raises NO_AD_OPEN_PURCHASE_ACTIVITY, which opens the purchase screen) and the
reward callback is not called with true; a few screens have their own fallback (e.g. DenoisePreview "ad_vanished_fallback"), not
checked per screen. Banner slots keep their reserved height but stay empty. The UMP consent form is not an ad and is left alone.

2026-12-17: updated to version 9.9 (versionCode 125, Google Play arm64 merged, same signer). AddMusicSmokeTest PASS, FingerprintProbe
6/6 OK-unique, CLI 2.7.0 without -f applied all three patches; full stock-vs-patched comparison: 16 methods changed, all intended
(5 ads cuts, 3 premium edits, 8 telemetry reads incl. the Firebase switch reads), manifest unchanged, only the baseline profiles differ;
semantic review of that comparison done. Runtime NOT_RUN.

## Newer notes
