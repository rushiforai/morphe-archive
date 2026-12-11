# Moneta 1.4.0: Unlock Plus

Port of hooman's Moneta 1.2.2 patches (PairIP license-check removal plus local
Plus unlock) to Moneta 1.4.0. **Approved for stable publication** after the
user confirmed Manager patching and working Plus features on the device with a
re-signed install. Static output validation and negative-input rejection were
verified beforehand; see Verification below.

## Supported Input

- Package: `currency.converter.moneta`.
- Version: `1.4.0`, version code `179178627`, minimum Android API 29.
- Flutter app; Dart 3.13.4 AOT snapshot, hash `0451907c2eaa8467e848c0067bfe8ed4`,
  arm64, compressed pointers, product mode.
- Supplied APKS (APKCube) SHA-256:
  `3f4858cf2b2a3520717efb44b062065f37c8f251fec488af8cd79f565eabe38a`.
- Merged universal APK SHA-256:
  `15248c3f08c53145c8217754570ea366ca878851ead6b1bf0cb79e3c302e392c`.
- Original arm64 `libapp.so` SHA-256:
  `6886baad2a0bbd0ec5c176883c4ab04be2d664ae08bcb98322080563d2b49744`.
- Patched arm64 `libapp.so` SHA-256:
  `44cccf15381e5c540b41eacc87a50d0b2d57f0b5d53899a46c18c37fde63732f`.

Merge the APKS with APKEditor (`m`) before patching; the arm64 split carries
`libapp.so`. Package/version/code are checked in `execute`, and every native
signature must match exactly once before any byte is written. An altered
same-version library is rejected without a partial patch.

## Changes

### Disable license check (dependency, DEX)

PairIP `Lcom/pairip/licensecheck/LicenseClient;` is found by its
`com.android.vending.licensing.ILicensingService` string; both
`initializeLicenseCheck()` and `scheduleAppShutdown()` get a leading
`return-void`. Identical layout to 1.2.2; Moneta has no `libpairipcore.so`.

### Unlock Plus (native, `lib/arm64-v8a/libapp.so`)

`SubscriptionRepository` maps RevenueCat CustomerInfo to three local views: the
premium Future (`_loadPremium`), a `BehaviorSubject<bool?>`, and the
SharedPreferences cache (`getCachedIsPremium`). Five instructions/regions are
changed, all resolved from unique signatures:

| Site (1.4.0 file offset) | Change |
| --- | --- |
| `getCachedIsPremium` @ `0x4edb20` + 8 | 16 bytes replaced with constant-true return (own frame teardown) |
| `_applyCustomerInfo` @ `0x4ee6c8` + 0x10 | `ldur x2, [fp, #-8]` becomes `add x2, x22, #0x20`: subject publish is true |
| `_loadPremium` @ `0x4ee580` + 8 | success return branch redirected to the fallback true block |
| `_loadPremium` @ `0x4ee600` + 4 | handled fallback `false` becomes `true` |
| `_loadPremium` @ `0x4ee600` + 0x14 | rethrow (`bl ReThrowStub`) becomes branch to the fallback true block |

`_applyCustomerInfo()` still caches and returns the real RevenueCat value, so
purchase/restore outcomes and server state stay real. Only the local subject
publication, the cached-premium getter, and the `_loadPremium()` result are
forced true.

Difference from the 1.2.2 baseline: the `BehaviorSubject<bool?>` constructor
seed is **not** patched. In 1.4.0 the seed is passed on the stack
(`stp NULL, x16, [SP]` at `0x58c5b8`) and cannot be redirected to the true
singleton in one instruction. Initial UI state instead comes from the patched
`getCachedIsPremium()` (used by `SubscriptionCubit` for its initial
`SubscriptionState`), and the first `_loadPremium()` publishes true to the
subject. 1.4.0 also adds a `_plusExpiresAtSubject` (`BehaviorSubject<DateTime?>`)
that is left untouched.

## Verification

- `buildAndroid` MPP applied with Desktop 1.18.1 `--bytecode-mode FULL`.
- `scripts/check_moneta_patch.py ORIGINAL_APK PATCHED_APK PATCHED_SMALI`:
  the five native mutations reproduce the patched `libapp.so` exactly; every
  non-DEX payload is byte-identical; the two PairIP methods are leading
  `return-void` no-ops. Morphe rewrites DEX containers (3 to 4 dex files here),
  which is container redistribution, not a behavior change.
- Patched APK passes `apksig` v2 verification (local Morphe key).
- Negative inputs: a different app never selects the patch; the APKS base alone
  fails with a clear missing-`libapp.so` error; an altered same-version
  `libapp.so` fails signature resolution with no partial write.
- Re-derivation: blutter (main + local Dart 3.13 unified-snapshot port) on
  `libapp.so`; function offsets from
  `asm/moneta/data/user/subscription_repository.dart`.
