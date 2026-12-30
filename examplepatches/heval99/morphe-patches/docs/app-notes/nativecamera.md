# Native Camera

`com.rawcam.app`, `COMPATIBILITY_NATIVECAMERA`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against com.rawcam.app 1.4.3 (versionCode 55, APKPure split bundle
merged). Method adapted from the WaggBR and franticg33k Native Camera patches (GPL-3.0,
last targeting 1.4.2): premium is the local "is_premium" flag in "rawcam_prefs". 1.4.3
moved the read/write into shared helpers o()/p(SharedPreferences, String, Z), so the
patch persists true right before the CameraViewModel constructor reads the flag (instead
of flipping the read's default register, which R8 may reuse) and forces the setter's
argument true. PairIP license check only (Application wrapper, no VM shield). No ads.

Device-tested 2026-10-07 by the owner on a Galaxy S25 Ultra (Android 17, arm64-only;
Play Store 1.4.3 base + splits, base patched, all re-signed): app starts without the
license wall and all premium features work. Note APKPure's bundle only carries the
armeabi-v7a split, which arm64-only phones cannot install.

Verified 2026-10-13 against 1.4.4 (versionCode 56; same signing certificate as 1.4.3):
NativeCameraSmokeTest passes unchanged (commit 4884eb6); not device-tested on 1.4.4.
Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).

2026-10-19: older target 1.4.3 dropped (latest version only, owner).

2026-10-23: target moved to 1.4.5 (versionCode 57; APKPure, same signing certificate).
The premium class and setter were renamed by R8 (R1/q -> R1/r, U -> W); the "is_premium" +
"rawcam_prefs" anchors and the PairIP LicenseClient.checkLicense still match uniquely.
Smoke test and CLI decompile (no -f; exactly the 3 hooked methods change) pass; not run on
the emulator (the APKPure bundle is armeabi-v7a only, which the emulator cannot install).

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 1.4.8 (versionCode 60, same signer; APKPure XAPK, now arm64-v8a, so
the armeabi-v7a-only remarks above no longer apply); smoke test + CLI verified, including the PairIP
licence-check bypass. The premium setter now has 24 registers, so its forced argument uses const/16.

## Newer notes
