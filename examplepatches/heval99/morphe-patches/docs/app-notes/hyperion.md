# Hyperion Launcher

`projekt.launcher`, `COMPATIBILITY_HYPERION`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-15 against projekt.launcher 2.2.7 (versionCode 20207, APKMirror bundle
merged with APKEditor; signer O=projekt, SHA-256 b83ad17c...f603, same bytes on APKPure).
Launcher label "hyperion". No PairIP, packer or self-signature check; no ad SDKs (Firebase
Analytics/Crashlytics only). App code is R8-renamed into hype/* and the premium-related
strings are encrypted, so Enable Premium anchors on shape: the holder class is the one whose
static (Context, String, String, String)String token signer calls SecretKeySpec.<init>,
Mac.getInstance and Base64.encodeToString (the app's only Mac user) and whose <clinit> seeds
the premium MutableStateFlow<Boolean> from Boolean.FALSE. Every premium reader collects that
one flow. The patch seeds it TRUE, loads 1 into the boolean App.onCreate boxes with
Boolean.valueOf before its cold-start write into the flow (found by the flow's
sget-object + (Object, Object)Z compare-and-set shape), and makes the holder's static
no-arg reset (the void that writes FALSE into the flow) return at once. The token signer,
the shared StateFlow class, Firebase and the Launcher Key AIDL are untouched.
HyperionSmokeTest asserts all three hooks. The CLI (no -f) rewrites exactly two classes
(App and the holder), and apkanalyzer shows the TRUE seed, the return-void reset and
const/4 1 before valueOf; a full stock-vs-patched smali diff confirms only those two classes
change. Emulator (morphe-test, API 35): stock shows the "plus users" upgrade dialog on
Typography; patched opens it with no badge or dialog, and premium survives a force-stop
and a reboot. No crashes.

2026-10-25: updated to version 2.2.13 (versionCode 20213; APKPure XAPK merged, same signer);
HyperionSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-11-07: updated to 2.2.16 (Play arm64 build via gplaydl, versionCode 20216, same signer), all patches apply unchanged; smoke + CLI without -f.
Runtime not run yet; smoke test and CLI run only.

## Until 25 December 2026, from inside the entry

2026-11-18: updated to version 2.2.17 (versionCode 20217, same signer).

2026-11-20: updated to version 2.2.19 (versionCode 20219, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.

2026-12-07: updated to 2.2.20 (20220, Play arm64-v8a, same signer). The reset filter was broadened to the new boolean setter; HyperionSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-15: Disable telemetry added on 2.2.20 (Firebase Analytics, Crashlytics, Sessions via forceFirebaseManifestSwitches;
the arbiter getter is the single synchronized ()Z of the class whose constructor reads the Crashlytics key, log line
stripped). HyperionSmokeTest, FingerprintProbe (2 OK-unique), CLI without -f and the full comparison (5 methods changed,
manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-17 updated to 2.2.22 (20222): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 8 intended premium and telemetry hooks only. Runtime NOT_RUN.

2026-12-20 (2.2.22, no target change): new Extend grid and icon size ranges. The Grid page factory (literals
70/130 + the "grid" key) and the four page factories that load string/iconography_drawer_icon_size_title get
new bounds in the Kotlin IntProgression(III) calls' own registers ("Step must be non-zero." anchors the
class), with the stock values restored after each call because R8 shares the registers: desktop/drawer
columns and rows 4..12 -> 3..16 (not 2: Launcher3 drops items that no longer fit), dock icons 4..8 -> 2..10,
icon size 60..140 -> 40..200; row height, dock pages and label size stay. integer/iconography_size_min/max
60/140 -> 40/200 widens the runtime coerceIn. No clamp on the grid prefs. Smoke test, real matcher (new
fingerprints OK-unique) and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
aapt2 dump resources, stock vs patched: only integer/iconography_size_min/max change; the duplicate
xml/accessibility_service_config names come back as xml/xml_0x7f160000 / _0x7f16001b (same ids and file, no
lookup by name in the dex).
Emulator: sliders reach 3-16 / dock 2-10 (stock 4-12 / 4-8), a 3x3 grid with a 2-icon dock relays the home
screen, icons resize at 40% and 200%.

2026-12-24 (2.2.22): Extend grid and icon size ranges also widens Label size 60..140 -> 60..160 on the same four pages
(the range after string/iconography_drawer_text_size). Seen on the emulator; near 200 a folder label was cut off.

## Newer notes
