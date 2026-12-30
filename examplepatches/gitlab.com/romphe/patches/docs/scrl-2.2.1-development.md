# SCRL 2.2.1 development results

Local premium support for `com.appostrophe.scrl` 2.2.1 (code 330).
SCRL 2.1 (code 324) remains supported.

## Input identity

- Clean root bundle:
  `com.appostrophe.scrl_2.2.1-330_4arch_6dpi_24lang_add96ac736d3502410401027d451f532_apkmirror.com.apkm`.
  SHA-256 `ab5f8bc5d59a0a64e3e7739a71ce14022544d8537e3d9012562c0bc4b997a2a5`.
- Merged with APKEditor 1.4.9 into
  `artifacts/verification-2026-12-29/scrl-2.2.1-original.apk`.
- Binary manifest (`aapt2 dump badging`): package `com.appostrophe.scrl`,
  version `2.2.1`, version code `330`, minimum SDK 32, target SDK 36.

## Port result

2.2.1 retains the exact three-input flow combiner structure from 2.1. The
existing `premiumStateCombiner` fingerprint matches uniquely (`1/1`) on
`Ltz0;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;` (`.locals 3`), with
synthetic fields `r:Ljava/lang/Boolean;`, `s:Z`, and `t:Z`.

`scripts/check_scrl_patch.py` was updated to check both pinned targets (`Lcz0;`
for 2.1 and `Ltz0;` for 2.2.1) by synthetic field signature and to ignore
harmless `.line` debug directive renumbering by the smali writer.

## Verified locally

- `./gradlew buildAndroid --no-daemon` succeeds (`patches/build/libs/patches-1.5.0.mpp`).
- Morphe Desktop 2.6.3 applies `Unlock premium` to the clean merged `2.2.1` input
  (`Changed 1 of 39545 classes to mutable`).
- `scripts/check_scrl_patch.py` PASS: SCRL premium combiner `Ltz0;` returns
  `Boolean.TRUE`; all other classes unchanged.
- `apksigner verify --print-certs` passes (CN=Morphe).

## Limits

Patched 2.2.1 was validated on device via `1.6.0-dev.1` on 2026-12-29. Local
premium state is not a genuine purchase or server entitlement.
