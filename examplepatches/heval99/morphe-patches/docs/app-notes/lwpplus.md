# LWP+

`com.lb.lwp_plus`, `COMPATIBILITY_LWPPLUS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-12-15: new app, LWP+ - Live Wallpaper Plus 3.83 (versionCode 283), Google Play universal APK
(single APK, all four ABIs), SHA-256 746f27c4..., Play App Signing cert (CN=Android). Fully
R8-renamed; anchors are the constant names in three small enums' <clinit>s, the one static
(Context)V reading the ad SDK "Initialization" state, the ad providers' kept manifest class names
and the Firebase manifest keys. Field cross references were checked with dexindex on this APK.
  - Disable ads: the ad state enum's Loading and NotDonated fields point at its Donated instance
    (Loading is read only by the ad LiveData's initial value, NotDonated only by its one writer),
    so the ad state is always Donated; the ad SDK starter returns at once; the Yandex Ads, AdMob
    integrity, Audience Network and Vungle providers' onCreate return true at once. Not traced: whether the
    opt-in "ad-free time" screen asks the never-started SDK for a rewarded ad (runtime risk).
  - Enable Premium: the same ad-free state (shared patch) plus the purchase state enum's
    NotDonatedYet field pointing at Donated (read only by its two compare-then-set writers). The
    app's own signing-certificate check, which blocks a Donated purchase from reaching the ad state
    on a patched build and gates extra crash data, is not forced. The purchase screen's
    per-product rows still show Play's real answer.
  - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    Performance in this build).
  LwpPlusSmokeTest, FingerprintProbe (7 OK-unique), CLI without -f and the full stock-vs-patched
  comparison (12 methods changed, all intended; manifest and resources unchanged) verified;
  runtime NOT_RUN.

## Newer notes

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
