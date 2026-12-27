# Bergfex 4.22.2 development results

Local premium support for `com.bergfex.mobile.android` 4.22.2
(code 513), validated on device. Existing Bergfex targets and mutation logic are unchanged.

## Input identity

- Clean root bundle: `bergfex-Ski-Pistes-Tracker_4.22.2_apkcube.apks`, SHA-256
  `e0f1a2605e624d4c80dba0389e353ada36a7a89e2c017a21ec0a18767309292e`.
- Merged with APKEditor 1.4.9 using `m -validate-modules`: SHA-256
  `1f02f1df98676f76b3aa5cb7b9082a091fdcabe76cbabcbb15bb41b9402812db`.
- Binary manifest: package `com.bergfex.mobile.android`, version `4.22.2`,
  version code `513`, minimum SDK 32, target SDK 36.

## Port result

4.22.2 retains the 4.20.0+ dedicated mapper shape. The existing structural
fingerprint resolves `Lsod;->c(Lsu8;Lood;)Lood;` uniquely. The mapper loads the
three self-typed Pro-status enum fields, and the `Lood;` static initializer
maps them to `Free`, `Lifetime`, and `Subscription`.

The only source changes are the exact `4.22.2`/`513` compatibility target,
version guard entry, and associated text. The patch still replaces only the
Free and Lifetime loads with Subscription.

## Verified locally

- `./gradlew buildAndroid generatePatchesList --no-daemon --offline` succeeds.
- Morphe Desktop 2.8.0 with `--prerelease` applies `Unlock premium` to the clean
  merged input, changing one of 27,459 classes.
- `scripts/check_premium_patch.py` passes on original and patched smali: exactly
  two status loads change, all 27,459 original classes remain, the enum is
  unchanged, and no `libyrf.so` is present.
- `apksigner verify --verbose --print-certs` passes with APK signature scheme
  v2 and one signer.

## Limits

Patched 4.22.2 was validated on device on 2026-12-26. Local Pro status is not a
genuine purchase or server entitlement.
