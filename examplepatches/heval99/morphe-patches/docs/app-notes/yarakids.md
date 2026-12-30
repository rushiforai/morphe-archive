# Yara Kids

`com.yarakids.game_learning_kids`, `COMPATIBILITY_YARAKIDS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Yara Kids 44 (versionCode 44), verified 2026-12-04 on the merged Play split set (arm64-v8a,
sha256 df5be5a5...7191, one R8-renamed dex); issue #202 asks for a premium unlock.
Signer: a Play App Signing certificate (CN=Android, O=Google Inc.), first-use pinned by the owner's
decision 2026-12-04; it is not corroborated against a published developer certificate.
Anchors are strings, library calls and method shape only (all OK-unique on the real Morphe matcher):
  - Enable Premium: premium is client-side, SharedPreferences "name_is_subscribed" / boolean
    "key_is_subscribed", written only by the Play Billing listener (the writer is never touched). Three
    methods read it: the static (Context)Z getter (many callers: locked list items, the interstitial), the
    banner constructor (Activity)V and an (Activity, int)V method, both of which call getBoolean
    directly. The patch asserts exactly 3 readers, forces the getter true and overwrites the
    getBoolean result with 1 in the two direct readers. Locked content is on the device.
  - Disable ads (works without Premium): AdMob only, no mediation. The interstitial loader (static
    (Activity)V with "req_ad_type", "interstitial", "admob_requested" and FirebaseAnalytics.getInstance)
    returns at once; the show method is unchanged (with no stored ad it runs its navigation callback, then
    the empty loader). The banner constructor's subscribed read is forced true, so its container stays
    gone and no banner loads. The opt-in rewarded-interstitial "watch an ad to unlock" flow is left alone,
    and so is MobileAds.initialize (hence rule 9 does not apply): the flow is user-started and a no-op
    initialize leaves its screen waiting with no callback (its load-failed handler would also NPE on a null error).
  - Disable telemetry: Firebase Analytics, Crashlytics and Sessions (forceFirebaseManifestSwitches);
    no Performance SDK and no first-party tracker; Messaging left alone. The splash's
    app_state_is_leg events are analytics only.
No LVL, Integrity or PairIP checks found. Runtime NOT_RUN (no emulator approved); the evidence is the
smoke test and the bytecode.

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 47 (47, Play arm64-v8a, same signer). The interstitial loader is now instance OooO0Oo(Context); all six premium readers are forced true. YaraKidsSmokeTest and CLI without -f verified; runtime NOT_RUN.

## Newer notes
