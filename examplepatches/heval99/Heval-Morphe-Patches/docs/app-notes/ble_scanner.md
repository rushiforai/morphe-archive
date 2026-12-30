# BLE Scanner

`com.macdom.ble.blescanner`, `COMPATIBILITY_BLE_SCANNER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Smoke-tested 2026-10-15 against com.macdom.ble.blescanner 4.8 (versionCode 74, single APK,
same file on APKMirror and APKPure; signer CN=Ashok Domadiya, SHA-256 bdfa4f78...0a977).
App class names are kept; ads use the next-gen GMA SDK. Disable ads: AdmobBanner (found by
its live unit "ca-app-pub-9113721270828121/8819258755") loadBanner(Context, RelativeLayout)
sets the container GONE and returns, which covers all 6 banner screens.
AdmobInterstitial (live unit "ca-app-pub-9113721270828121/2787645901")
loadInterstitialAds(Context) returns at once, and HomeActivity's no-arg caller of it
(4.8: loadInterADS) returns before it creates the AdmobInterstitial, so the field stays null
and showAd/showAdForHelp/showAdHistoryData open the radar, help or export screen directly.
The show paths, MobileAds initialization, UMP consent and billing are untouched.
BleScannerSmokeTest asserts all three hooks and the unchanged showInterstitialAds. CLI (no -f)
changes only AdmobBanner, AdmobInterstitial and HomeActivity. Emulator (after answering the
UMP form, which ads wait for): stock shows "Test Ad" banners in all six containers and 8
/mads/gma requests; patched has every container GONE, 0 ad requests, and Radar and Help
open at once.

## Until 25 December 2026, from inside the entry

2026-12-11: updated to 4.9 (76, Play, same signer). BleScannerSmokeTest 1/0; CLI 2.1.1
without -f applied Disable ads (output 8F199643EDBD286B6CA186ACA2CCD390D5C0470556BB2B955E0EF9997B87AD5B);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

## Newer notes
