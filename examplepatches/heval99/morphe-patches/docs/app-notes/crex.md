# CREX

`in.cricketexchange.app.cricketexchange`, `COMPATIBILITY_CREX`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-13 against in.cricketexchange.app.cricketexchange 26.10.06 (versionCode
667, APKMirror bundle merged with APKEditor: BNDLTOOL-signed, all four ABIs). App classes
keep their names, methods are R8-renamed. Premium (ad-free) is client-side: the server's
plan is cached as "expiry_date" in the "payment" prefs, and two checks compare it with
today, both meaning "expired, show ads": MyApplication's no-arg boolean getter (found by
"expiry_date" + "0000-00-00" + Date.after; ~160 call sites incl. the ad managers, app-open,
floating score and the adsVisibility flags passed between screens) and HomeActivity's
static copy (the "payment" + "expiry_date" + Date.after method that stores it; default true
in <clinit>). Enable Premium forces both to false. The purchase screen reads the prefs
itself and still shows no plan; FanCode stream entitlements are server-side. Disable ads
is a library-level backstop: GMA next-gen load entry points (kept classes, matched by
load-callback parameter), Parth Ads AdRequest (CREX's own exchange) public loads and Meta
AdView.loadAd. No PairIP, no signature check (libnative-lib.so only returns config
strings); Play Integrity is only used by Cashfree, AppsFlyer, Firebase Auth and reCAPTCHA.
Emulator (logged out, both patches): stock showed test-fill ads (in-feed native, bottom
banner, an interstitial while switching tabs); the patched app showed none on Home, the
live match screen, Series, stats/points table, Social and Videos, with no gaps, and no
interstitial over 12 tab switches. The pinned floating score starts the Premium service
with no ad; no crashes. The menu's "CREX PREMIUM" row opens a login sheet. Live/Upcoming
tabs and the quiz were not reached.

2026-10-17: updated to version 26.10.07 (versionCode 668, APKMirror universal bundle,
merged). Signer CN=Purushotam Rawat, cert SHA-256 b9e623fa...ea07 (the same as 26.10.06).
Every anchor is unchanged and the anchored method bodies are identical. 26.10.06 dropped
(latest verified version only). CLI decompile-checked (30 hooks, nothing dropped). Emulator
2026-10-17 (stock control): stock shows GMA test banners, native cards on Series and a
PubMatic ad in the Live list; patched shows none with no gaps, and ad network events drop from
277 to 3; no crash. A plain re-signed build gets no Firebase 403, so no notification fix is
needed (no FCM token line was seen either way).

2026-11-07: updated to 26.11.01 (Play arm64 build via gplaydl, versionCode 674, same signer
CN=Purushotam Rawat), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start, onboarding skipped, home
with live scores and no ad slots, no crash log.

## Until 25 December 2026, from inside the entry

2026-10-28: updated to 26.10.09 (versionCode 673, arm64-v8a, same signer). Enable Premium
and Disable ads apply unchanged: smoke test green and CLI without -f applied both.

2026-11-20: updated to version 26.11.04 (versionCode 679, same signer). Re-anchored Disable
ads: R8 removed the interface-level static load on the GMA next-gen InterstitialAd, AppOpenAd
and NativeAdLoader (their Companion keeps it), so each format now needs a load on at least
one of its owners (still matched by the load-callback parameter). Parth AdRequest now has 9
public load methods (was 14: R8 merged the overloads and the integrated-prediction and
prediction-polls loaders no longer sit on it). Those two widgets load through their own app
classes (ads.IntegratedPredictionAdLoader and ads.PredictionPollsAdLoader, kept names, one
(Activity, Context, JSONObject)V load each: new com.parth.ads.a, then parthadex.com
getAdForAdUnit); they are the only constructors of com.parth.ads.a (dexindex xrefs) and are
now neutered too. Smoke test + CLI without -f + whole-APK method diff of the real APK; runtime not run.

2026-11-22: updated to 26.11.07 (versionCode 682, APKPure because Play only has 26.11.04, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 23-method whole-APK diff done; not run on a device.

2026-11-25: updated to version 26.11.08 (versionCode 684, Play arm64 via gplaydl, same signer). Smoke test and CLI without -f; not run on a device.

2026-12-07: updated to 26.12.01 (685, Play arm64-v8a, same signer). CrexSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-10: updated to 26.12.02 (686, Play arm64-v8a, same signer); smoke test passed; CLI
without -f applied all patches (output E42BFD69AE5BF6A5C01DE209E57D85EBE9FEB48315AA14F9A4074522475AEDBF);
independent apply byte-identical, 38 intended methods; merged split set keeps the original
signer in provenance. Runtime NOT_RUN.

2026-12-13: updated to 26.12.04 (688). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (main-session); runtime NOT_RUN.

2026-12-24: updated to version 26.12.06 (versionCode 692, same signer). Smoke test and real matcher pass; CLI
without -f applied the default patches. Stock comparison of the defaults: 39 methods in 17 classes, manifest
unchanged. In about 35 fresh patched starts on the emulator the app crashed at least 5 times (20 stock starts: never),
in the bundled Moloco ad SDK (ktor finds no HTTP engine), which the patches do not touch. With Disable ads
the SDK no longer starts the mediation adapters (docs/patch-candidates.md has the result).

## Newer notes
