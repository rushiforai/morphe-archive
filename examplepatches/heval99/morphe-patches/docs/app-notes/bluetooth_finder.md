# Bluetooth Scanner

`com.pzolee.bluetoothscanner`, `COMPATIBILITY_BLUETOOTH_FINDER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Smoke-tested 2026-10-15 against com.pzolee.bluetoothscanner 1.9.3 (versionCode 93, APKPure
single APK, the only source checked; signer CN=Zoltan Pallagi, SHA-256 62799dca...0e380).
Launcher label "Bluetooth Scanner". The whole app, GMA included, is R8-renamed. Disable ads:
MainActivity's MobileAds init-complete listener (1.9.3: ib0.a(q40)), the one place that loads
both the banner and the interstitial, returns at once. It is found by the live interstitial
unit "ca-app-pub-9043738977093939/5919566899" plus its (one param)V shape and its check-cast
to the kept GMA AdView (the unit's only other holder, the no-arg reload after a dismissed
interstitial, has neither). The banner AdView is GONE in the layout and only its onAdLoaded
makes it VISIBLE; both interstitial shows are null-guarded. MobileAds.initialize is untouched.
BluetoothFinderSmokeTest asserts the hook. CLI (no -f) changes only that class. Emulator:
stock shows a live "Test Ad" banner; patched has myAdView GONE and no ad requests, and
scanning, Settings and Filters work. The interstitial trigger was not reached at runtime.

## Until 25 December 2026, from inside the entry

2026-11-13: updated to 1.9.4 (versionCode 94, same signer). No re-anchor needed:
BluetoothFinderSmokeTest green on the new APK, the CLI without -f applied Disable ads and
changed 1 class, and the disassembled listener (still ib0.a(q40)) starts with return-void.
Runtime not run on 1.9.4.

2026-12-13: updated to 1.9.5 (95). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.

## Newer notes
