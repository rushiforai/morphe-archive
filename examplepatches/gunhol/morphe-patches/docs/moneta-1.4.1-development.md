# Moneta 1.4.1: Unlock Plus

Port of the 1.4.0 native patch to Moneta 1.4.1. 1.4.0/code 179178627 support
is unchanged and its patched `libapp.so` is byte-identical to the previously
verified build (`44cccf15...`). Static validation passed locally; the user
confirmed the patched 1.4.1 build on-device, so 1.4.1 is promoted to stable.

## Supported Input

- Package: `currency.converter.moneta`.
- Version: `1.4.1`, version code `179645989`, minimum Android API 29.
- Flutter app; Dart 3.13.4 AOT snapshot, hash `0451907c2eaa8467e848c0067bfe8ed4`
  (unchanged from 1.4.0), arm64, compressed pointers, product mode.
- Supplied APKS (APKCube) SHA-256:
  `1465d1681fbfc31aadf32c3e46bf21d6709f8996ab287885f028178eef02a3aa`.
- Merged universal APK SHA-256:
  `fdce334eed025ea9cf19aed21c94d61000ed9ae4c91aa9277465e60d71e1e622`.
- Original arm64 `libapp.so` SHA-256:
  `9e7f9705f5735fc98c773cdb8950f05f75e862dfa4ea1720c162e7bdcc3e8074`.
- Patched arm64 `libapp.so` SHA-256:
  `284b6f1f2715472d83c252e5e397fba88b2f44f3697ae436c30ca934e6518130`.

## Re-derivation

The 1.4.0 raw signatures match nothing in 1.4.1: the build shifted code and
object-pool offsets. The five sites were re-derived with masked-signature
scanning (branch targets and pool offsets ignored) plus manual disassembly
review, not with Blutter — no Blutter checkout was available on this machine.
The evidence for site identity:

- The same Dart snapshot hash pins the AOT format and stub conventions.
- All four sites sit in one cluster with the exact 1.4.0 relative layout:
  `_loadPremium` success @ `0x5330f0`, fallback @ `0x533170` (`+0x80`),
  `_applyCustomerInfo` @ `0x533194` (`+0xa4`, called from the success block),
  publish site @ `0x533238` (`+0xa4` into the helper);
  `getCachedIsPremium` @ `0x520498`.
- The full `_applyCustomerInfo` body is instruction-for-instruction identical
  to 1.4.0 (frame size and pool slots aside), including the entitlement
  lookup, the false selector (`add x4, x22, #0x30`), and the publish call.
- Every mutation point carries the same instruction as 1.4.0: the frame-setup
  prologue, `ldur x2, [fp, #-8]` (publish value), `b ReturnAsyncNotFuture`
  (success return), `add x0, x22, #0x30` (fallback false), `bl ReThrowStub`,
  and the trailing `brk #0`.
- Each 1.4.1 raw signature is unique in the 1.4.1 library and absent in 1.4.0.

Mutation-point notes for 1.4.1: the BehaviorSubject field moved from
`[x0, #0x1b]` to `[x0, #0x1f]` and the SharedPreferences key string from pool
slot `0x1d68` to `0x1da8`; both are inside signature bytes only, not at
mutation offsets. The `_loadPremium` platform-exception class id changed
(`0x5e0` to `0x60b`), outside the patched regions.

## Changes

The same five mutations as 1.4.0, at the re-derived sites:

| Site (1.4.1 file offset) | Change |
| --- | --- |
| `getCachedIsPremium` @ `0x520498` + 8 | 16 bytes replaced with constant-true return (own frame teardown) |
| `_applyCustomerInfo` @ `0x533238` + 0x10 | `ldur x2, [fp, #-8]` becomes `add x2, x22, #0x20`: subject publish is true |
| `_loadPremium` @ `0x5330f0` + 8 | success return branch redirected to the fallback true block |
| `_loadPremium` @ `0x533170` + 4 | handled fallback `false` becomes `true` |
| `_loadPremium` @ `0x533170` + 0x14 | rethrow (`bl ReThrowStub`) becomes branch to the fallback true block |

The PairIP license-check removal (DEX) is unchanged: 1.4.1 keeps the same
`Lcom/pairip/licensecheck/LicenseClient;` layout, and the string fingerprint
plus the two method no-ops apply unmodified.

## Verification

- `buildAndroid` MPP applied with Desktop 2.6.3.
- The generalized `scripts/check_moneta_patch.py` passes for both builds: the
  five native mutations reproduce the patched `libapp.so` exactly, every
  non-DEX payload is byte-identical (baseline-profile regeneration excepted),
  and the two PairIP methods are leading `return-void` no-ops.

  ```sh
  python3 scripts/check_moneta_patch.py analysis/moneta/moneta-1.4.1-merged.apk \
    artifacts/port-1.4.1/moneta-1.4.1-patched.apk analysis/moneta/smali-1.4.1-patched
  ```

- The 1.4.0 regression passes with the shared bundle; its patched `libapp.so`
  SHA-256 is unchanged.
- Patched APK passes `apksigner` v2 verification (local Morphe key).
- Negative inputs: an altered same-version `libapp.so` fails signature
  resolution with no partial write; a base-only APK without the arm64 split
  fails with a clear missing-`libapp.so` error.

## Remaining verification

Device confirmation 2026-12-09: the user tested the patched 1.4.1 build
successfully (same expected behavior as 1.4.0: full asset catalog, camera
price scanning on a re-signed install). Purchases, restore, and server
account state remain real; a local Plus status is not a genuine purchase.
