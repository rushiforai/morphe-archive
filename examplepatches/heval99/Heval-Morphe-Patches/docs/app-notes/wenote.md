# WeNote

`com.yocto.wenote`, `COMPATIBILITY_WENOTE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

WeNote 6.95 (versionCode 695), added 2026-12-15 on the merged Play split set (base + arm64-v8a +
xxhdpi, sha256 0dc57f63...b682f, two R8-renamed dex files). Signer: the Play App Signing certificate
(CN=Android, O=Google Inc.) taken from the original Play base split. Anchors are strings, kept field
names and method shape only:
  - Disable ads: the static ()Z "should display ad" gate (the only method with "ads_enabled_key_v3",
    "ads_activity_launched_count_key" and "ads_app_first_launched_duration_key") answers false; the
    main screen's banner, native and interstitial paths ask it first. The opt-in rewarded "watch an
    ad" free trial in the shop does not ask it and is left alone, as is the lazy MobileAds init it uses.
  - Enable Premium: the Gson-kept options flags premiumUser and paidUser (each getter is a
    non-static ()Z whose body is iget-boolean of that field on its own class) answer true. The
    central feature check asks premiumUser for every feature except Cloud, so ads also go. cloudUser
    stays stock: WeNote Cloud is checked by cloud-storage.wenote.me against the Play purchase token
    (server-side). Google Drive backup sign-in will likely fail on a re-signed build because Google
    ties the OAuth client to the original certificate (server-side, not patchable).
  - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    Performance). The a.wenote.me/app_access ping (random install id + hash, answer only counted,
    sent from MainActivity.onCreate until "SHARED_PREFERENCES_APP_ACCESS_DONE_COUNT" reaches 4) is
    stopped by reading that count as Integer.MAX_VALUE; affiliate signup/claim and the push-token
    signups on notification/cloud-notification.wenote.me are left alone.
No licence, Integrity or PairIP checks found (the signature reads are Google/AndroidX library code).
WeNoteSmokeTest, FingerprintProbe (4 OK-unique), CLI without -f and the full stock-vs-patched comparison
(11 methods changed, all intended; manifest and resources unchanged) verified; runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-23: "Disable nags" (rating dialog, sync reminder after a save). Read in the 6.95 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
