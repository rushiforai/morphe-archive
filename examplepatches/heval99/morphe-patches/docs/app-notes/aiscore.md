# AiScore

`com.onesports.score`, `COMPATIBILITY_AISCORE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against com.onesports.score 4.3.1 (versionCode 296, APKPure split
bundle merged). VIP is server-authoritative but cached: the server's vip int/expiry are
written to MMKV and every client gate reads UserPreference (name kept): a "logged in AND
vip == 1" getter and the raw vip int getter, both R8-renamed and found by shape. Forcing
them unlocks the VIP UI and removes ads (ad fragments hide for VIP). Premium data the
server delivers (predictions, dropping odds) is validated server-side and stays gated.
Also covered by rushiranpise/morphe-patches (coverage is informational only).

2026-10-13: 4.3.2 (versionCode 297, merged arm64) verified, patch unchanged; AiScoreSmokeTest
passes. 4.3.2 adds direct AdMob units (an AdMob/MAX network switch) next to AppLovin MAX
in the match-detail banner, stats-detail banner and match-list native row, but each sits
in the same VIP-gated block as the MAX path: the match-detail runnable checks a field set
from UserPreference's VIP gate in onCreate, the stats activity checks the gate before
posting its banner runnable, and the list builder inserts native-ad rows only when the
gate (passed as a "no ads" flag) is false. No GMA hooks are needed.

2026-10-14, 4.3.2: added "Spoof signature" (shared builder, on by default) for the reported
"goal alerts never arrive". AiScore's Firebase API key (project aiscore-abb71) is restricted
to the original signing cert (CN=onescore, SHA-1 d34738b4...a84c, read from the bundle's
v2/v3 block), so a re-signed build gets 403 API_KEY_ANDROID_APP_BLOCKED from Firebase
Installations, FCM never gets a token and AppFcmTokenWorker never reports one (POST
v1/app/device/report/fcm). FIS builds X-Android-Cert through AndroidUtilsLight and the
R8-renamed PackageManagerWrapper's getPackageInfo(String, 0x40); the patch routes every
PackageManager.getPackageInfo call through the signature extension. Push is plain FCM and
the VIP patch is unrelated. FotMob's key is unrestricted, which is why it needs no spoof.
No GmsCore patch (works with Play services). Spoof signature was only verified on 4.3.2.

Emulator 2026-10-14 (Play services, fresh installs): Enable Premium alone -> FIS 403
API_KEY_ANDROID_APP_BLOCKED, PersistedInstallation Status 4, no FCM token; with Spoof
signature -> Status 3 with an auth token, "Token successfully retrieved", an FCM token in
appid.xml and AppFcmTokenWorker SUCCEEDED. VIP badge unlocked in both; no crashes.

2026-11-14, 4.3.2: added "Disable ads" and "Disable telemetry" (bytecode and manifest checked
with the real matcher and the smoke test; runtime NOT_RUN). Ads: the ad manager class is the
one holding the "mDisplayAds" string; its only ()Z method with the 86400000L literal is the
ads-allowed gate (returns false) and its only (J, object, Boolean, I) -> object method is the
house-ad factory (returns null), plus the AppLovin MAX load/show hooks and a GONE MaxAdView.
The VIP gate that Enable Premium forces is untouched; GMA classic is obfuscated and
MobileAds.initialize is never called, so no GMA hooks. Telemetry: the one method holding the
"FirebaseLogEvent" string (static void (Bundle, String), the Firebase/Facebook/TikTok event
funnel) returns early; TikTokBusinessSdk.initializeSdk(TTConfig, TTInitCallback) fails its
callback (-1, "disabled") and returns, so the app's init coroutine still completes; the
manifest meta-data switches turn off Analytics, ad ID, Crashlytics, Performance and the
Facebook auto-logging. FCM, Installations, Auth and Remote Config are left alone.

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 4.3.3 (versionCode 298, same signer); smoke test + CLI verified.

2026-12-23: "Disable nags" (rating prompt, optional update check; the required one stays) and the opt-in "Hide main tabs"
(Live, Tips/World Cup, Favorites, Leagues, left out of the tab map by icon). Anchors read in the 4.3.3 dex;
smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-25: updated to 4.3.5 (301, Play arm64-v8a, same signer). The house-ad factory lost its Boolean parameter (now a constant
false inside), so Disable ads looks for (J, object, I). Smoke test, CLI apply without -f and the stock-vs-patched comparison PASS on 2026-12-26.

2026-12-26 (4.3.5, emulator): starts and shows the main screen, no crash; the patched features were not checked.
