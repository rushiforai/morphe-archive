# Icon Pack Studio 2.5 build 007 patch validation

Source update: 2026-12-09. Replaces the previous build 005 target.

## Input

- APK, `ginlemon.iconpackstudio`, version `2.5 build 007 Unrestricted`,
  version code `250070`, min SDK 24, target SDK 36.
  APK SHA-256: `4e0743068c9bfec52cba12edfdb5cf1b97fd9cbb1b030fd4179d44c73d728265`.
- Signed by the publisher certificate `CN=vincenzo colucci`, SHA-256:
  `dbc3effb13da2f7447a07f29b9e9c605e301d001196301897a1656c75b22de60`
  (the certificate used by the build 005 APK).
- Universal APK with `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64` libraries;
  no split APKs.

## Patch target

The De-Vanced patch matches `IPSPurchaseRepository` by class name. R8 renames the class;
in builds 003, 005, and 007 it is `ginlemon/flower/ipsLicense/billing/a`. The patch finds
the purchase-item holder by the three products initialized in its static constructor
(`lifetime`, `subscription`, `iconstudio.fx.pack1`) and selects its public static
no-argument `Z` method. In build 007 that method is still `a()Z` and ORs the three
persisted purchase flags.

The patch prepends `const/4 v0, 0x1` / `return v0`, matching De-Vanced's behavior of
forcing the paid state without altering the stored purchase data or Play Billing.

The community header decides whether to show the `Get Pro` pill from a billing
`StateFlow`, which still reports no purchase. The patch locates the header composable
(`ginlemon/iconpackstudio/features/community/b`, found by the `drawable/btn_get_pro`
resource id, now `0x7f0800ce`) and makes it read the premium flag as true. The field read
is now `Lch0;->c:Z` (it was `Ldh0;->c:Z` in 005), so the hardcoded reference was updated.

Pro packs show "This setup requires Pro" and disable Download through
`PackDetailsState` (`Lfu3` in 007, found by the `PackDetailsState(pack=` toString
prefix); its no-argument `Z` method is forced to return false.

## Verification performed

- `:patches:test` passes with the new target.
- The bundle built from this commit loads in Morphe Desktop 1.20.0, passes the version
  check for `2.5 build 007 Unrestricted` without `--force`, and applies with full DEX
  rebuilding. Morphe reports 3 of 19,155 classes changed.
- DEX comparison retains all 19,155 original classes; no classes were removed. The
  purchase check (`Lginlemon/flower/ipsLicense/billing/a;->a()Z`) now returns true, the
  community header field read at the `Get Pro` branch now yields true, and the pack
  details check (`Lfu3;->a()Z`) now returns false.
- Every non-DEX APK entry (resources, assets, manifest) is unchanged; only the DEX files
  differ (the patched APK is re-split into four DEX files).

## Not verified

- The Pro UI, export, Drive backup, sign-in and purchase flows were not exercised at
  runtime.
- Purchases are not simulated: Play Billing remains untouched, and a real subscription
  is not expected to be affected.
- The patched APK was not installed on a device this round.
