# GPS Map Camera Editor

`com.gkfriend.gpsmapcameraeditor`, `COMPATIBILITY_GPSMAPCAMERA`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-03 against com.gkfriend.gpsmapcameraeditor 1.0.31 (versionCode 89, Google
Play arm64-v8a split set merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc.,
cert SHA-256 ad0e1988...8d37 - the Play app-signing key, confirmed by Play and APKPure only).
Kotlin app whose own classes keep their names (a keep rule; only R8's synthetic lambdas get
letters), so the anchors are those kept names plus PairIP's library API (GitHub issue #118).
  - Disable license check: PairIP is the licence-check wrapper only (Application subclass,
    LicenseActivity, CHECK_LICENSE; no VMRunner, SignatureCheck or libpairipcore), so
    LicenseClient.checkLicense(Context) returns at its entry.
  - Disable ads: Google Mobile Ads only (the other networks are mediation adapters). The
    canShowAds() gate of AdManager and AppOpenAdManager answers false, the app's own
    subscriber/no-consent path: no MobileAds.initialize, no loads, banner containers empty
    or GONE, and the rewarded "Advanced search" step reports "Ad failed" at once. The shared
    GMA load hooks are neutered as a backstop. The splash waits on no ad.
  - Enable Premium: SubscriptionManager.isSubscribed() answers true; every gate reads it
    (the Remote Config customize / photo EXIF switches are ANDed with it). The daily
    place-search limit applies to subscribers too and is not touched.
  - Spoof signature: the Play certificate is injected for every getPackageInfo call, so the
    Places SDK and Firebase send the original X-Android-Cert. The Google Maps tiles are
    authorised inside Google Play services, not in the app dex, so the re-signed map stays
    blank ("Authorization failure", emulator 2026-11-03); place search works. Emulator 2026-11-03 (stock vs patched): the PairIP licence screen is gone, no premium locks, no crash; with GmsCore support the map renders through MicroG RE.
  - GmsCore support (added 2026-11-03, opt-in, pulls in Spoof signature): the shared builder
    with the MicroG RE check at the start of SplashActivity.onCreate (the manifest
    MAIN/LAUNCHER class). The Maps module then loads from MicroG RE, which draws its own map
    without Google's key check. No clone option (the Places key is tied to the package).
GpsMapCameraSmokeTest asserts every hook.

2026-11-12: updated to version 1.0.32 (versionCode 90; same signer). All four fingerprints are
OK-unique on the real matcher; bytecode only, the emulator checks above were run on 1.0.31.

2026-11-25: updated to version 1.0.34 (versionCode 92; Play arm64-v8a, same signer). The five
anchor methods (both canShowAds, isSubscribed, LicenseClient.checkLicense, SplashActivity.onCreate)
were diffed against 1.0.32 with dexindex: same kept names and shape, only obfuscated or synthetic
references inside them changed. GpsMapCameraSmokeTest passes; bytecode only, no runtime check.

## Until 25 December 2026, from inside the entry

2026-12-11: updated to 1.0.35 (93, Play arm64, same signer). GpsMapCameraSmokeTest 1/0;
CLI 2.1.1 without -f applied all five (output BB295B935256FB7163380BB6296FB6F73721AB3CEEB969F1B69A3856FE194CD5);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

## Newer notes

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
