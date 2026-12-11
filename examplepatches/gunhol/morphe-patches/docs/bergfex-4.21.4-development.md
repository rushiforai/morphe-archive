# Bergfex 4.21.4 development results

On December 9, 2026, the user supplied a clean 4.21.4 APKS and requested
porting the Unlock premium patch to it. 4.13.0/code 358 and 4.20.0/code 468
support is unchanged. Static validation passed locally; the user confirmed
the patched build on-device the same day, so 4.21.4 is promoted to stable.

## Input identity

- Source: `bergfex-Ski-Pistes-Tracker_4.21.4_apkcube.apks` (user supplied,
  preserved). SHA-256
  `234975a4d09f8183f6f5995713221d3f3ccdbd30cb9ded4585919444973f9377`.
- Binary manifest of the merged APK: package `com.bergfex.mobile.android`,
  version `4.21.4`, version code `481`, minimum SDK 29, target SDK 36.
- Merged with APKEditor 1.4.9 (`m -validate-modules`) into
  `analysis/bergfex/bergfex-4.21.4-merged.apk`, SHA-256
  `c2342da1aa0d61f612041124890aa96873d52b73d1ed9b6d2a900cbc4614d944`.

## Port result

4.21.4 keeps the 4.20.0 mapper shape: a dedicated two-parameter method
returning its second parameter's Pro-status enum type, loading exactly three
distinct self-typed enum fields. The existing structural fingerprint matches
exactly once in 26,608 classes, so the patch source change is limited to the
compatibility target list and the version guard. The mutation is unchanged:
redirect only the Free and Lifetime `SGET_OBJECT` loads to the Subscription
field, resolved through the enum `<clinit>` string constants.

R8 renamed the participants again: the mapper is
`Lgdd;->c(Lso8;Lbdd;)Lbdd;`, the enum is `Lbdd;` with `a/b/c` holding
Free/Lifetime/Subscription. The body is instruction-for-instruction identical
to 4.20.0's, and the same three call sites pattern is retained.

## Verified locally

- `patches-1.5.0.mpp` (with the added target) builds for JVM and Android;
  Desktop 2.6.3 applies it to the clean merged 4.21.4 input.
- `scripts/check_premium_patch.py` passes with apktool-disassembled original
  and patched smali: the complete mapper body differs only by the two
  intended field-reference substitutions, all 26,608 classes retained, enum
  unchanged, no `libyrf.so`.

  ```sh
  python3 scripts/check_premium_patch.py analysis/bergfex/smali-4.21.4 \
    analysis/bergfex/smali-4.21.4-patched \
    artifacts/port-4.21.4/bergfex-4.21.4-patched.apk
  ```

- All 3,411 non-DEX payload entries of the output are byte-for-byte identical
  to the input; the changes are the rewritten `classes.dex`, a redistributed
  `classes4.dex`, and the regenerated baseline profiles (Morphe DEX rewrite
  artifacts, not app code changes).
- Android `apksigner` verification passes (v2, local Morphe key).
- The shared bundle was re-validated against 4.20.0 and 4.13.0: both
  regression checks pass unchanged (26,248 / 22,597 classes retained).
- A clean 4.7.1 input is not selected, and is rejected with a clear version
  guard error under `--force`.

## Remaining verification

Device confirmation 2026-12-09: the user tested the patched 4.21.4 build
successfully. Coverage of every premium feature and server-backed operation
is not claimed. Local Pro status is not a genuine purchase or server
entitlement.
