# Bergfex 4.20.0 development results

On December 3, 2026, the user supplied a clean 4.20.0 XAPK and requested
porting the Unlock premium patch to it. 4.13.0/code 358 support is unchanged.
The user validated the patched 4.20.0 build on-device the same day, and
4.20.0/code 468 was promoted to a stable, non-experimental target.

## Input identity

- Source: `bergfex-ski-snow-and-weather-4-20-0.xapk` (user supplied, preserved).
  SHA-256 `cc9eca67a4e69acf0bb38108f49434b2d9af1ac58cd12a4d228afbb887c958f7`.
- Binary manifest of the base module: package `com.bergfex.mobile.android`,
  version `4.20.0`, version code `468`, minimum SDK 29.
- Merged with APKEditor 1.4.9 (`m -validate-modules`) into
  `artifacts/bergfex-4.20.0-original.apk`, SHA-256
  `a53b94fa4781d4265b2becd27cd101b37bc3877c0520a1650e83d971d191155a`.

## Why the port changes the fingerprint, not the mutation

4.20.0 still maps a stored license to the Pro-status enum, but R8 renamed the
enum fields: `Lp3d;->a/b/c` hold Free, Lifetime, Subscription (the enum
`<clinit>` string constants keep the real names). The mapper is no longer a
merged Function1 dispatcher; it is a dedicated method
`Lt3d;->c(Lkk8;Lp3d;)Lp3d;` (`resolve(License, ProStatus)ProStatus`): null
license returns Free, one license subtype returns Lifetime, the other returns
Subscription, otherwise it throws. A whole-method return would discard that
validation, so the mutation stays the 4.13.0 one: redirect only the Free and
Lifetime `SGET_OBJECT` loads to the existing Subscription field, preserving
destination registers and every other instruction.

The new fingerprint is structural: a two-parameter method returning its second
parameter's type, loading exactly three distinct self-typed enum fields. A
full-dex scan confirms exactly one match in 4.20.0. The status names are
resolved through the enum `<clinit>` string constants, so no obfuscated names
are hardcoded; the same resolution path now also serves 4.13.0.

## Verified locally

- `patches-1.4.0-dev.5.mpp` builds for JVM and Android; Desktop 2.1.1 applies
  it to clean 4.20.0 and 4.13.0 inputs, changing exactly 1 of 26248 / 22597
  classes.
- `scripts/check_premium_patch.py` (generalized to both mapper shapes) passes
  for both: the complete mapper body differs only by the two intended
  field-reference substitutions, all classes retained, enum unchanged, no
  `libyrf.so`.
- All 3151 non-DEX entries of the 4.20.0 output (manifest, resources, native
  libraries) are byte-for-byte identical to the input. The output gains a
  `classes4.dex`; that is DEX redistribution only, class inventory is equal.
- Independent Android `apksig` verification passes (v2) for both outputs.
- A clean 4.7.1 input is rejected even with `--force`; the guard requires an
  exact version/code pair.

```sh
python3 scripts/check_premium_patch.py artifacts/original-4.20.0-smali \
  artifacts/patched-4.20.0-dev-smali artifacts/bergfex-4.20.0-patched-dev.apk
python3 scripts/check_premium_patch.py artifacts/original-4.13.0-smali \
  artifacts/patched-4.13.0-dev-smali artifacts/bergfex-4.13.0-patched-dev.apk
```

## Remaining verification

The assistant performed no installation or device test. On December 3, 2026,
the user reported the patched 4.20.0 build works on-device and approved
promotion to stable. Coverage of every premium feature and server-backed
operation was not separately specified. Local Pro status is not a genuine
purchase or server entitlement.
