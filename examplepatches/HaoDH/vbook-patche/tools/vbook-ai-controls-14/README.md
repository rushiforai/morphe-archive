# vBook 1.3.5 AI14 — ARM64

Base: official vBook 1.3.5/versionCode38. Official SHA256: `4fae0865d3a0e28590410c99baef91637556f5a454bc0fcd060d066dd3092590`. The build also pins the official SHA512.

Ports existing reader AI queue/menu, saved translations, original chapter-title protection, approximate reading position, TTS heading deduplication and bounded segment/next-chapter prefetch. Keeps local Premium state. Server entitlements and provider quotas are unchanged. The upstream local QT AI, multiple API-key import/export and skin preview remain in stock code. Extensions and their settings are unchanged.

The stock `libscript.so` decoder remains primary. If it returns null, a separately named, hash-verified decoder from official1.3.2 can read legacy source formats. Native format/integrity errors remain errors; no diagnostic logging is included. This is not a fix for Community server responses.

## Reproduce

Use a fresh output directory on drive E. `build.py STOCK_DECODED OUTPUT JAVA_BIN ANDROID_BUILD APKTOOL STOCK_APK` verifies input SHA512, applies exact class hashes/deltas and rebuilds production Java helpers. Sign using your existing certificate. `verify.py STOCK_APK SIGNED_APK EXPECTED_DECODED SIGNED_DECODED REPORT` compares all classes and original resources; permits only the three changed DEX files and the one pinned compatibility library.

Run `check.py JAVA_BIN ANDROID_JAR OUTPUT`, `source-check.py DECODED REPORT_DIR`, and the `tests` Python integration checks. `crypto-regression.py` additionally takes JAVA_BIN and OUTPUT. `morphe/build.ps1` prepares guarded payloads, merges the pinned published1.11.1 legacy bundle, actually applies Morphe and verifies every stock class/method plus helpers/resources.

## Validation

All host groups,32 reflection ABI contracts and11,629 native references passed. Morphe roundtrip verified27 replacements,2 approved native additions,25,712 original classes/116,130 original methods and56 helpers. Wrong package/version/code and a tampered native method are rejected. APK v2/v3 signatures and zipalign pass with the existing HaoDH certificate. See `verification.json`.

No phone was connected during1.3.5 validation. Reading, TTS audio continuity, source decoding and Community runtime on1.3.5 still need device confirmation. API settings/data are not cleared by this update; Android requires the installed app to use the same certificate.
