# Felicity

`app.simple.felicity`, `COMPATIBILITY_FELICITY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-12-20 (Morphe request board) on app.simple.felicity 0.0.37_alpha-play (versionCode 37, Play arm64-v8a
split set merged; Play App Signing key, DN CN=Android, O=Google Inc., cert SHA-256 fc634848...59fdd). No PairIP,
no ad or analytics SDK (the only Firebase code is the encoders bundled with Play Billing), so no Disable ads or
Disable telemetry. The full version is a local flag: every reader calls the kept encrypted-prefs library's
getBoolean("is_full_version_", false) and only the purchase flow writes it; without it the 14-day trial from the
first launch (stock Purchase screen: "14 days remaining in the trial period.") ends in the TrialExpired screen.
Enable Premium makes the library's getDecryptedObject return Boolean.TRUE for that one key (getBoolean itself has
no spare register). FelicitySmokeTest, real probe (OK-unique) and CLI 2.7.0 without -f pass. Runtime (emulator):
with the clock 20 days past install, stock shows "Trial Expired" (screenshot) and the patched build's UI tree is the
library home screen; at install time the patched Settings has no Purchase entry (screenshot). The app reads its
signing certificate in a few places; no effect after re-signing, recheck on updates.

2026-12-22: updated to version 0.0.38_alpha-play (versionCode 38, Play, same signer), no patch code changed.
FelicitySmokeTest PASS, CLI 2.7.0 --validate without -f changed only getDecryptedObject. Runtime NOT_RUN on
0.0.38.

## Newer notes
