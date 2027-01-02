# Validation — 2026-11-19

- Bundle compiled and registered with Morphe Desktop 2.2.0 / Patcher 2.4.0.
- Public patch targets: original YouTube 21.30.216 and 21.35.448, package com.google.android.youtube. Seek entry points and resource IDs are detected/resolved at patch and runtime instead of hardcoded, so both versions share one patch.
- Real one-pass patching completed successfully from the original APK with the official Morphe Patches 2.3.0 bundle and SharkLatan AirPlay selected together. Custom branding was disabled.
- Shared mutable method objects are preserved for other patch finalizers.
- Source timestamps use UTC yyyy-MM-ddTHH:mm:ss, without fractional seconds or an offset, matching the format accepted by Morphe Manager.
- The original ReVanced 20.40.45 code and APK baseline remain separate and unchanged.
- End-to-end behavior on receivers other than Hisense 50A6NU is not certified.

No copyrighted test APK, signing key, account data or device log is distributed with this repository.
