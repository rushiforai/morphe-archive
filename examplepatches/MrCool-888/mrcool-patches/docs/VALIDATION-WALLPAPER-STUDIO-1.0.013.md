# Wallpaper Studio 1.0 build 013 patch validation

Source update: 2026-12-18.

## Input

- APK, `net.smartlauncher.wallpaperstudio`, version `1.0 build 013`,
  version code `100130`, min SDK 24, target SDK 36.
  SHA-256: `25240d268fc9ede312c09e8a962bb68db8df5e66da1abbe61157f5d911adc258`.

## Patch targets

The paid state is held by an obfuscated license repository (`Lt27`) whose constructor
creates the `ws_lifetime_license` and `ws_subscription_license` shared-preferences
entries. The patch forces its public no-argument `a()Z` getter to return true. The
`LicenseStatus` data class (`Lr27`, found by its generated
`LicenseStatus(hasProAccess=` string) is also constructed with `hasProAccess=true`
for screens that observe the status object instead of the getter.

Several screens and flows bypass the repository and read the two license keys
directly through the shared-preferences helper (`Ll50.a(Context)`): the license
flow builders, the application-level license check, and the third-party wallpaper
dialog (`fp7.J`) that otherwise shows `Get Pro` when opening a community wallpaper
from the library. The patch makes that preferences getter return `true` for both
license keys, so every direct read also sees Pro as owned.

The paywall activity reads `wallpaper_studio.paywall.feature` in `onCreate`. The patch
calls `finish()` and returns immediately after the delegated `onCreate`, so the
paywall UI is never built and every upgrade entry point is a no-op.

The app enables Firebase Analytics at startup through `Lsf5;->e(Z)V` (found by the
`Unable to log analytics event: ` string). `Lsf5` is an R8-merged class, so the
method name remains part of the fingerprint. The patch forces its argument to false,
which disables analytics collection and automatic event collection.

Play Billing and stored purchase data are untouched.

## Verification performed

- `:patches:test` and `:patches:build` pass with the new target.
- A bundle built from this commit loads in Morphe Desktop 1.20.0 and applies
  `Unlock Pro` to the base APK with strict fingerprint validation.
  Morphe reports 5 of 10,978 classes changed, written to one additional DEX.
- The patched DEX was inspected directly: `Lt27.a()Z` returns true and
  `Lr27.<init>` sets `hasProAccess` true, `PaywallActivity.onCreate` calls `finish()`
  and returns after the delegate, `Lsf5.e(Z)V` forces its argument to false, and
  `Ll50.a(Context)` returns `true` for the two license preference keys.
  Non-DEX APK entries are unchanged apart from the stripped original `classes.dex`
  and the added `classes2.dex`.
- The patched APK was installed in place on the connected Android 15 emulator with
  the existing release key and launched without fatal or verifier errors.
  `MainActivity` is the resumed activity, no paywall appears, and the community
  screen has no `Get Pro` or upgrade control.
- A community wallpaper was downloaded into the library, then opened from the
  Library tab. The third-party wallpaper dialog shows `Continue` instead of
  `Get Pro`, and tapping `Continue` opens the wallpaper editor with no paywall.

## Not verified

- A purchase flow was not exercised; Play Billing remains untouched.
- Pro-gated editor behavior was not exhaustively exercised.
- Crashlytics is bundled by the Firebase SDK. Only Firebase Analytics collection is
  disabled by this patch.
