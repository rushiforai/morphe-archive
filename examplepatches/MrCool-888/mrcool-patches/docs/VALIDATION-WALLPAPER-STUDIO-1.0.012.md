# Wallpaper Studio 1.0 build 012 patch validation

Source update: 2026-11-29.

## Input

- APK, `net.smartlauncher.wallpaperstudio`, version `1.0 build 012`,
  version code `100120`, min SDK 24, target SDK 36.
  SHA-256: `07b5ba99f3d014d503f1d4c9e556c2be081f27158671facb797a6622672a9afe`.

## Patch targets

The paid state is held by an obfuscated license repository (`qu6`) whose constructor
creates the `ws_lifetime_license` and `ws_subscription_license` DataStore entries.
The patch forces its public no-argument `a()Z` getter to return true. The
`LicenseStatus` data class (`ou6`, found by its generated
`LicenseStatus(hasProAccess=` string) is also constructed with `hasProAccess=true`
for screens that observe the status object instead of the getter.

The paywall activity reads `wallpaper_studio.paywall.feature` in `onCreate`. The patch
calls `finish()` and returns immediately after the delegated `onCreate`, so the
paywall UI is never built and every upgrade entry point is a no-op.

The app enables Firebase Analytics at startup through `Lox7;->g(Z)V` (found by the
`Unable to log analytics event: ` string). The patch forces its argument to false,
which disables analytics collection and automatic event collection.

Play Billing and stored purchase data are untouched.

## Verification performed

- `:patches:test` and `:patches:build` pass with the new target.
- A bundle built from this commit loads in Morphe Desktop 1.20.0 and applies
  `Unlock Pro` to the base APK with strict fingerprint validation.
  Morphe reports 4 of 10,731 classes changed, written to one additional DEX.
- The result is byte-identical to the already exercised test build
  (`ws-signed-new.apk`) for all four patched classes:
  `PaywallActivity`, `Lox7`, `Lou6` and `Lqu6`.
- The patched APK was installed in place on the connected emulator with the existing
  release key and launched without fatal or verifier errors. Onboarding completes
  without showing a paywall, and the community screen has no `Get Pro` or upgrade
  control.

## Not verified

- A purchase flow was not exercised; Play Billing remains untouched.
- Pro-gated editor behavior was not exhaustively exercised after onboarding.
- Crashlytics is bundled by the Firebase SDK. Only Firebase Analytics collection is
  disabled by this patch.
