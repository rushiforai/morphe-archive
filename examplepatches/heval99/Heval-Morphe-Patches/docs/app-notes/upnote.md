# UpNote

`com.getupnote.android`, `COMPATIBILITY_UPNOTE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-27 against com.getupnote.android 9.22.8 (versionCode 360, APKPure XAPK merged
with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 2b546d93...d196 - the
Play app-signing key). Small Kotlin app, R8-renamed, Play Billing and Play Integrity present, no
ads. Premium is the account's subscription record (valid / cancelled / expiresDateMs from the
UpNote API): a no-arg Boolean getter in the record class (9.22.8: mo3.h(), one Long and two
Boolean fields) answers "premium", and the settings singleton copies it once at startup.
Enable Premium makes that getter return Boolean.TRUE. Local only: cloud sync still needs a real
account and is left to the server. UpNoteSmokeTest asserts the hook.

## Until 25 December 2026, from inside the entry

2026-12-15: Disable telemetry added on 9.22.8 (Crashlytics arbiter getter false and Firebase Sessions override false via
forceFirebaseManifestSwitches; no Analytics). App.onCreate force-enables Crashlytics at every start, the forced getter
still wins; App has no synchronized ()Z, so the holder search stays unique. UpNoteSmokeTest,
FingerprintProbe (1 OK-unique), CLI without -f and the full comparison (2 methods changed, manifest and resources
unchanged) verified; runtime NOT_RUN.

## Newer notes
