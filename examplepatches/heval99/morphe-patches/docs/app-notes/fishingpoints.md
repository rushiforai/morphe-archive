# Fishing Points

`com.gregacucnik.fishingpoints`, `COMPATIBILITY_FISHINGPOINTS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against com.gregacucnik.fishingpoints 4.7.3 (versionCode 410,
APKPure). Premium is client-side: RevenueCat entitlements are pushed into four tier
flags on AppClass (the Application, name kept), and every gate plus the ad manager
reads aggregate getters that OR those flags (A/B/K in this build, R8-renamed, found by
shape). The forecast/weather API sends no entitlement, so the unlock is real. Ads
(AdMob + Pangle/Meta mediation) are skipped for premium users. Play Integrity is only
the Billing library's transitive dependency and gates nothing. No PairIP.

2026-10-25: updated to version 4.8.0 (versionCode 411; APKPure APK, same signer);
FishingPointsSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-11-11: updated to version 4.8.1 (versionCode 412; Play build via gplaydl, same signer);
anchors unchanged; FishingPointsSmokeTest passes.

2026-12-02, 4.8.2: added "Spoof signature" (on by default) and "GmsCore support" (opt-in, no
clone) for the blank map after re-signing (issue #212). The map key
(com.google.android.geo.API_KEY) is validated by Google Play services against the real signing
certificate, so only MicroG RE's Maps module draws it; same recipe as GPS Map Camera. Anchors:
the manifest-kept launcher com.gregacucnik.fishingpoints.onboarding.WelcomeActivity.onCreate
(name + Bundle parameter), every PackageManager.getPackageInfo call, and the GmsCore string
constants; the spoofed certificate is the developer's (SHA-1 0e6e3acf...fe42) read from the
APK's v2 block. No other certificate path exists in the dex (no hasSigningCertificate,
checkSignatures or getPackageArchiveInfo; getInstallSourceInfo/getInstallerPackageName only
read the installer). Verified 2026-12-02: smoke test (all three patches together);
WelcomeActivityOnCreateFingerprint OK-unique on the real matcher (FingerprintProbe); the shared
GooglePlayUtility/ServiceCheck fingerprints are proven by the smoke test's exactly-one asserts
(GmsTestSupport), not by a probe row; CLI without -f Applied for each patch and both; the resource table keeps
every string value (aapt2 dump) with only the expected manifest additions (meta-data,
<queries>, c2dm renames); decompile check of the changed methods (all 112 stock getPackageInfo
callers redirected or returned early, credential routing, manifest, string values identical).
GmsCore support also moves push (FCM) to MicroG RE, so push needs
MicroG RE. NOT verified (no runtime): the base map under MicroG RE (expected from GPS Map
Camera), satellite/hybrid, the chart TileOverlay, radar, Play Billing/RevenueCat restore and
Google sign-in under MicroG. "Enable Premium" is unaffected.

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 4.8.2 (versionCode 413, same signer); smoke test + CLI verified.

2026-12-13: updated to 4.8.3 (414, Play arm64 via the gplay source, same signer). FishingPointsSmokeTest,
FingerprintProbe, CLI without -f for all three patches (GmsCore support enabled explicitly) and a full
stock-vs-patched comparison (218 methods changed, all intended; manifest only the GmsCore additions) verified;
runtime NOT_RUN.

2026-12-15, 4.8.3: added "Disable ads" (ad manager's consent entry and SDK starter return at once, found
from the AdMob app-ID coroutine; Audience Network provider off) and "Disable telemetry" (Firebase switches,
Adjust initSdk/trackEvent, Amplitude opt-out reads, Facebook auto-log/advertiser-ID getters, core logEvent and
install ping; CleverTap kept for push). FishingPointsSmokeTest, FingerprintProbe (8 OK-unique), CLI without -f
and the full stock-vs-patched comparison (16 methods changed, all intended; no resource change from these
patches) verified; runtime NOT_RUN.

2026-12-23: opt-in "Hide menu entries" (rows of the side menu layout). Read in 4.8.3; matcher not needed; smoke test
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-26, 4.8.3: "Disable rating prompts": the check with the log text "rate eligible" (the only way to the app's star
dialog and one of two to Play's sheet) and the method that opens Play's sheet (the main screen also calls it directly).
The rate entries the user taps, the debug menu, CleverTap and Superwall are not touched. Stock lacks it: none of the
settings_ keys and no text in resources.arsc turns the question off (only the dialog itself, "Enjoying Fishing Points?").
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator it
starts without a crash; the prompt itself was not made to show.
