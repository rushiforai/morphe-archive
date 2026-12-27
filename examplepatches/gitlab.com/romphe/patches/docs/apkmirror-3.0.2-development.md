# APKMirror Installer 3.0.2 development results

Local Ultimate support for `com.apkmirror.helper.prod`
`3.0.2 (44-17ea75d)` (code 44), validated on device with the official universal
Spoof signature patch. The copied 2.0.3 implementation was used as a behavioral
reference, but its obfuscated targets do not exist in 3.0.2 and were not ported.

## Input identity

- Clean 3.0.2 root APKM: SHA-256
  `3731ae4684a0d03d68d731ed4bac666724d5abaebe9ff5c411001ddede407bf8`.
- Merged with APKEditor 1.4.9 using `m -validate-modules`: SHA-256
  `d86890801bc5e8ca8ec4e84583078f7e181645c83e04140dc011f7ea9d3a6b0c`.
- Binary manifest: package `com.apkmirror.helper.prod`, version
  `3.0.2 (44-17ea75d)`, version code `44`, minimum SDK 32, target SDK 37.
- Clean 2.0.3 reference APKM: SHA-256
  `85887eb263c1081298e56a1bb9c6874fcbc46643df1fa095af2b4511d123a7a4`.
  Its merged APK has SHA-256
  `0c62b1bd1ce4b86bc86f02ac8a1a79e042e5c61ed524cf3911b4d87c1bf9ddb8`.

## Patch design

The structural fingerprint requires a public static method with two `List`
parameters, all six monthly/yearly SKU strings in its owning class initializer,
one subscription `String` constructor, an allowed-SKU list field, and the
coupon expiration clock. It resolves uniquely to
`Loy4;->c(Ljava/util/List;Ljava/util/List;)Lxx4;` in 3.0.2.

The patch dynamically resolves `Lwx4;`, verifies that it implements `Lxx4;`,
and prepends four instructions that return `Lwx4;("yearly_3")`. The original
resolver body remains unchanged after this early return. No ad loader, install
continuation, coroutine dispatcher, resource, manifest, or native code changes
are made.

The existing entitlement flows consume this subscription object: `oy4.j` feeds
the normal no-ads state, `oy4.k` feeds the premium tier, and `e6` returns false
for the rewarded-ad requirement when the entitlement is a subscription.

## Verified locally

- `./gradlew buildAndroid generatePatchesList --no-daemon --offline` succeeds.
- Morphe Desktop 2.8.0 with `--prerelease` applies `Unlock Ultimate` to the
  clean merged input, changing one of 12,552 classes.
- `scripts/check_apkmirror_patch.py` passes on original and patched smali:
  exactly the intended resolver receives the four-instruction prefix, its
  original body remains, and all 12,552 original classes are retained.
- Clean 2.0.3 is reported incompatible and `appliedPatches` is empty.
- An altered same-version 3.0.2 APK with `yearly_3` changed to `yearly_4` in the
  SKU initializer is rejected by the expected fingerprint guard.
- `apksigner verify --verbose --print-certs` passes with APK signature scheme
  v2 and one signer.

## Device integration requirement

A device report against the dev prerelease found that 3.0.2 shows a signature
mismatch at launch unless the official Morphe Patches universal **Spoof
signature** patch is also selected. Keep that implementation upstream and
document the companion selection. A Kotlin `dependsOn` would require packaging
its patch implementation with this bundle rather than referencing the separate
official patch source.

## Limits

Patched 3.0.2 was validated on device on 2026-12-26 with the official universal
Spoof signature patch enabled. Local Ultimate status is not a genuine purchase
or server entitlement.
