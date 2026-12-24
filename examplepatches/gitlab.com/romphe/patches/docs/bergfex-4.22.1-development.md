# Bergfex 4.22.1 development results

Local premium patch for `com.bergfex.mobile.android` 4.22.1 (code 509).
4.13.0/code 358, 4.20.0/code 468, 4.21.4/code 481, and 4.22.0/code 507 support
is unchanged.

## Input identity

- Source: `bergfex-Ski-Pistes-Tracker_4.22.1_apkcube.apks` (clean input,
  preserved). SHA-256
  `aa4cb477b42c89d4193b6897659d29c22d796564053988271141875e22cd6d16`.
- Extracted `base.apk`: SHA-256
  `94fb4e2230faf015841129249133824f1e128441c34f88ba53e362568961eec5`.
- Merged with APKEditor 1.4.9 (`m -validate-modules`): SHA-256
  `bd572a78999e53ec2453ca7fb6df18d6f1aad8819b92646142802b03051f2be5`.
- Binary manifest (`aapt2 dump badging` on `base.apk`): package
  `com.bergfex.mobile.android`, version `4.22.1`, version code `509`,
  minimum SDK 29, target SDK 36.

## Port result

4.22.1 keeps the 4.20.0+ mapper shape: a dedicated two-parameter method
returning its second parameter's Pro-status enum type, loading exactly three
distinct self-typed enum fields. The existing `premiumStatusMapper4200`
structural fingerprint matches uniquely (`1/1`) in 27,426 classes, so the patch
source change is limited to adding the `4.22.1`/`509` experimental target and
updating the version guard.

R8 renamed the participants: the mapper is `Lhod;->c(Lmu8;Lcod;)Lcod;`, the
enum is `Lcod;` with `a/b/c` holding `Free`/`Lifetime`/`Subscription`. No PairIP
classes are present.

## Verified locally

- `./gradlew buildAndroid generatePatchesList --no-daemon` builds
  `patches/build/libs/patches-1.3.0.mpp` (with `classes.dex` and
  `Patcher-Version: 2.9.1`) and updates `patches-list.json`.
- Morphe Desktop 2.8.0 applies `Unlock premium` to the clean
  merged `4.22.1` input (`Changed 1 of 27426 classes to mutable`).
- `scripts/check_premium_patch.py` passes on apktool-disassembled original and
  patched smali: `Lhod;` maps Free/Lifetime to Subscription, other branches are
  unchanged, all 27,426 original classes are retained, enum is unchanged, and
  no `libyrf.so` is present.
- Android `apksigner verify --verbose` passes (v2 scheme, 1 signer).
- `1.3.0-dev.1` was user-validated on device via Morphe Manager before
  promotion to stable `1.3.0`.

## Limits

Coverage of every premium feature and server-backed operation is not claimed.
Local Pro status is not a genuine purchase or server entitlement.
