# jetAudio

`com.jetappfactory.jetaudio`, `COMPATIBILITY_JETAUDIO`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-19 against com.jetappfactory.jetaudio 13.1.2 (versionCode 261320)
from APKMirror. Purchase state lives in one obfuscated class (default-package "uy",
compiled from JInAppInfo.java) holding per-plugin static booleans. The class is
located by its unique inline literal (IAB: QueryInventory info: ...) instead of its rotating
name. Leaf boolean getters (no args or a Context) are forced true; the compound
getters and the inverted upsell check OR those leaves and flip by themselves.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

## Until 25 December 2026, from inside the entry

2026-11-03: updated to 13.2.0 (versionCode 261370, Play build via gplaydl, same
signer), Enable Pro applies unchanged; smoke + CLI without -f.

2026-11-03 emulator: two patched cold starts reach the main screen, no crash.

## Newer notes
