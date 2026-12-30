# Bergfex 4.22.5 development results

Local premium support for `com.bergfex.mobile.android` 4.22.5 (code 520).
Existing Bergfex targets and mutation logic are unchanged.

## Input identity

- Clean root bundle: `bergfex-Ski-Pistes-Tracker_4.22.5_apkcube.apks`, SHA-256
  `431370aa30eaa5a2e7e394866434de9e6c3617c4842759c18616d764e2c470c0`.
- Merged with APKEditor 1.4.9 into
  `artifacts/verification-2026-12-29/bergfex-4.22.5-original.apk`.
- Binary manifest (`aapt2 dump badging`): package `com.bergfex.mobile.android`,
  version `4.22.5`, version code `520`, minimum SDK 29, target SDK 36.

## Port result

4.22.5 retains the 4.20.0+ dedicated mapper shape. The existing structural
fingerprint resolves `Lnsd;->c(Lsx8;Lisd;)Lisd;` uniquely. The mapper loads the
three self-typed Pro-status enum fields, and the `Lisd;` static initializer maps
them to `Free` (`a`), `Lifetime` (`b`), and `Subscription` (`c`).

The only source changes are the exact `4.22.5`/`520` compatibility target,
version guard entry, and associated text. The patch still replaces only the
Free and Lifetime loads with Subscription.

## Verified locally

- `./gradlew buildAndroid --no-daemon` succeeds (`patches/build/libs/patches-1.5.0.mpp`).
- Morphe Desktop 2.6.3 applies `Unlock premium` to the clean merged input,
  changing 1 of 27,733 classes.
- `scripts/check_premium_patch.py` PASS: `Lnsd;` maps Free/Lifetime to
  Subscription; other branches unchanged; 27,733 original classes retained; no
  `libyrf.so`.
- `apksigner verify --print-certs` passes (CN=Morphe).

## Limits

Patched 4.22.5 was validated on device via `1.6.0-dev.1` on 2026-12-29. Local
Pro status is not a genuine purchase or server entitlement.
