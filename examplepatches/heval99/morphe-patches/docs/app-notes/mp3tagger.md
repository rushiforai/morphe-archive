# Automatic Tag Editor

`com.fillobotto.mp3tagger`, `COMPATIBILITY_MP3TAGGER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Automatic Tag Editor 2.4.7 (versionCode 809), verified 2026-11-29 on the merged Play split set
(arm64-v8a); signer O=fillobotto, developer self-signed. R8-obfuscated; anchors are strings and
method shapes only (next-generation Google Mobile Ads SDK).
  - Enable Premium: purchases live in AutomaTag.db, table "setting", key "map_api_key_" + sku
    (adsfree, premium, fingerprint, pro). The root lookup (the (Context, String)Z holding
    "getSpecialSetting:") answers true for every sku except "fingerprint". The sku gate (the
    (Context, String)Z holding premium/fingerprint/adsfree/pro, which lets premium and
    fingerprint inherit from adsfree or pro) answers "fingerprint" with whether the stored
    purchase token reader (static (Context) returning the token holder, holding AutomaTag.db,
    map_api_key_ and purchaseToken; it only reads the database) finds a real token for
    fingerprint, pro or adsfree. Real pro/adsfree buyers keep fingerprint matching, which runs
    on the developer's server and answers 403 purchase_missing without a real token, so
    without a purchase that gate keeps the stock upsell (fingerprint is NOT unlocked). The
    token reader calls the row check forced true for pro/adsfree, so a stored pro or adsfree
    row with a purchaseToken opens the gate even when its orderId is not "GPA" (the server
    still decides); a row without a token keeps it closed. Batch credits and the
    other local premium gates open.
  - Disable ads: the ads-free check ((Context)Z holding adsfree/premium/fingerprint) answers
    true (banner never built; the startup consent flow behind it is skipped); the consent step
    (static (Activity, X)V in the SDK-start class that calls the SDK start; the rewarded
    helper reaches it with no ads-free check) and the SDK start (static (Context)V with
    AtomicBoolean.getAndSet and Thread.start) return at once; the banner and rewarded loads
    (the const-strings of the developer's two ad unit ids in one runnable) end before the
    request. The next-generation
    SDK throws without init, so nothing reaches it any more. The rewarded ad that earns batch
    credits is gone: credits need Enable Premium. Runtime NOT_RUN.
  - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions,
    Performance) plus the app's only Firebase event and user-property senders (static
    (Context, String, Bundle)V and (Context, String, String)V calling
    FirebaseAnalytics.getInstance). The Crashlytics custom-key sender is left alone: it only
    queues to Crashlytics, which the collection switch stops.
  - Disable nags: the in-app review request (static (Activity, String)V holding
    "review_last_request" and "review_request") returns at once.

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 2.4.8 (810, Play arm64-v8a, same signer). The native helpers.Auth.isOriginal launch check is bypassed by "Disable signature check" (issue #224); Mp3TaggerSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-16: issue #261: tag saving failed with errorCode 24 from lib/arm64-v8a/libtaglib.so's own signer-certificate gate (FUN_001f37e4, file offset 0xf37e4). "Disable signature check" now also applies the dependent arm64 native patch, rewriting the gate entry to return true; Mp3TaggerSmokeTest and CLI without -f verified; runtime NOT_RUN.

## Newer notes

2026-12-26 (2.4.8): What's new after an update is left alone. Only the start-up code creates that dialog, so without it
the changelog could not be opened from anywhere.
