# EasyNotes

`easynotes.notes.notepad.notebook.privatenotes.note`, `COMPATIBILITY_EASYNOTES`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-08-30 against easynotes..._1.3.59.0819-10565 .apkm from APKMirror
(arm64-v8a + armeabi-v7a, Android 6.0+ / minSdk 23). App code is NOT obfuscated:
3,589 readable classes under notes.easy.android.mynotes.

Entitlement is entirely local — there is no license server. Everything routes through
three public static booleans on notes.easy.android.mynotes.App:
  isVip()Z       38 call sites - master gate for premium assets (fonts, backgrounds,
                 stickers, drawing tools). Per-asset flags such as DrawPatternRes.isVip()
                 are only consulted *inside* an `if (!App.isVip())` check.
  isAdFree()Z    4 call sites  - gates banner loading in utils/AdManager
                 (e.g. the "notes_edit_banner" unit) and App$AppOpenAdManager.
  isGoogleVip()Z drives the "Google VIP" badge only.

Both isVip() and isGoogleVip() reduce to
  userConfig.getHasBuyed() || userConfig.getHasSubscribe()
with isVip() additionally early-outing on getBillingMonthlyTestOpen() (false) and
isReferralVip() (true). State lives in SharedPreferences via constant/UserConfig
(keys has_buyed, has_subscribe, has_m_subscribe, has_y_subscribe).

Important: billing/BillingManager runs queryPurchaseState() on startup and its
callbacks (BillingManager$5/$7/$8) write those prefs back from whatever Play reports,
so a non-payer gets them reset to false. That is why we patch the *consumers*
(App.isVip/isAdFree) rather than the writers — forced return values ignore the reset.

SKUs: BILLING_MONTH / BILLING_YEAR / BILLING_LIFETIME / BILLING_MONTH_TO_YEAR /
BILLING_UP_TO_LIFETIME (analytics suffixes "1m", "1y", "lifetime").
Ad SDKs: Google Mobile Ads (app-open), Meta Audience Network, PubMatic.

Re-verified 2026-09-17 on 1.3.61.0907 with morphe-cli -f: both patches still apply.

2026-12-22: updated to version 1.3.69.1218 (versionCode 10576, Play arm64, same signer), no patch code changed.
EasyNotesSmokeTest PASS, CLI 2.7.0 --validate without -f, full comparison: the same 12 methods as 1.3.68.1207.
Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-23: "Disable nags" (rating prompt and tip when leaving a note, What's new). checkRateUs stays: its answer also
decides on an ad. Read in the 1.3.69.1218 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

Verified 2026-10-07 against 1.3.63.0921 (versionCode 10569, APKPure XAPK
merged): both patches apply unchanged; EasyNotesSmokeTest passes.

2026-10-19: older target 1.3.61.0907 dropped (latest version only, owner).

2026-10-25: updated to version 1.3.64.0929 (versionCode 10570; APKPure XAPK merged,
same signer); EasyNotesSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-11-22: updated to 1.3.66.1117 (versionCode 10573, same signer); EasyNotesSmokeTest passes, anchors unchanged. APK from Play via gplay; smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.

2026-12-07: updated to 1.3.67.1118 (10574, Play arm64-v8a, same signer). EasyNotesSmokeTest passed;
CLI without -f applied Disable ads and Enable Premium; runtime NOT_RUN.

2026-12-16: new Disable telemetry on 1.3.67.1118 (same APK and signer): shared Firebase
manifest-switch helper (Analytics, Crashlytics, Sessions; Performance not bundled) plus
Facebook App Events (FacebookSdk getAutoLogAppEventsEnabled / getAdvertiserIDCollectionEnabled
false, publishInstallAsync, the core logEvent by shape + kill-switch log line and the
"fb_mobile_activate_app" enqueue return early). EasyNotesSmokeTest,
FingerprintProbe (8 OK-unique), CLI without -f and the full stock-vs-patched comparison (9
methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-17: updated to version 1.3.68.1207 (Play arm64 build, versionCode 10575, same signer).
EasyNotesSmokeTest PASS; CLI 2.7.0 without -f; full comparison: 12 changed methods (9 telemetry + 3 App
gates), manifest and resources unchanged. Runtime NOT_RUN.

2026-12-24: updated to version 1.3.69.1223 (versionCode 10577, same signer). Smoke test and real matcher
pass; CLI without -f applied the default patches. Stock comparison of the defaults: 15 methods in 9
classes, manifest unchanged. Opened on the emulator without a crash; the patched features were not tried
there.

## Newer notes
