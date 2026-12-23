# Changelog

## 1.0.9

Add **Google Sign-In support** for Imou Life 10.10.0. The patch routes Google Play Services actions, permissions, authorities and URIs to MicroG RE (`app.revanced.android.gms`), injects package visibility and account permissions, and declares Imou's original package name and signing cert SHA-1 (`109a1c07668d09687eb6cbae693d811cae4bd03b`) for MicroG signature spoofing, so classic Google Sign-In works after Morphe re-signs the APK. GMS availability checks return success and Firebase Installations reports the original cert hash after re-signing. Requires MicroG RE installed; Google-side app/audience checks still apply.

Add **Spoof signature verification** and **Spoof installer source** patches for Imou Life 10.10.0. The signature patch returns Imou's original certificate SHA-1 to the startup Splash check, preventing the "Please download the official version of the Imou Life App" toast and delayed `System.exit(0)` on re-signed standalone APKs. The installer patch mirrors Morphe's `ChangePackageInstallerPatch`, reporting `com.android.vending` (source 2) from installer-source lookups. Signature and installer spoof behavior adapted from Morphe's `SpoofSignaturePatch` and `ChangePackageInstallerPatch` (`MorpheApp/morphe-patches-library`, PR #61); Google Sign-In targets MicroG RE (`app.revanced.android.gms`). Other Imou and VPN Gate patches unchanged.

## 1.0.8

Add Imou Life 10.10.0 (500601) patch support. Six patches: Enable Imou premium (VAS rights), Lock main stream and UHD quality, Disable trackers (SensorsData/Facebook), Block telemetry and promo pushes (FCM alarm/ring/SOS preserved), Disable tracker providers and register evidence receiver, and Capture raw .dav evidence (pre-combine hook and DUMP-protected trigger). Bundle ships extensions/imou-evidence.mpe. VPN Gate patches unchanged.

## 1.0.7

Support VPN Gate 20270101 (supersedes 1.0.6). Only this app version is offered: the 20262028 target is obsolete now that the app has updated, and older APKs are skipped as incompatible.

All three patches (Enable premium, Remove anti-robot prompt, Mark used servers) match the new build unchanged. Verified with Morphe CLI: the APKS bundle merges and all three patches apply, and the patched bytecode keeps the premium gate, ad stubs, startup redirects, connect-log stub, robot-check bypass and used-server marks.

## 1.0.6

Support VPN Gate 20262028 (supersedes 1.0.5). Only this app version is offered: the older targets carried over from earlier releases are obsolete now that the app has updated, and older APKs are skipped as incompatible.

New patches:

- **Remove anti-robot prompt** — skips the "Input secure num" dialog that appeared on every connect, list reload and custom-server add.
- **Mark used servers** — adds a ★ to servers found in the app's local connection history. The mark is rebuilt on every list load, so it stays after reloading, and it disappears with app data like the rest of the local state.

Verified on device: all three patches apply, premium is active with no ads, the VPN connects and stays connected, and previously used servers show the ★ on both their IPv4 and IPv6 rows.

## 1.0.5

Support VPN Gate 20261212 (supersedes 1.0.4).

Fixes a crash right after connecting: the connect-log stub returned Kotlin's Unit singleton by its obfuscated class name, which 20261212 renamed, causing NoSuchFieldError. The stub now returns null instead, so it no longer depends on R8 names.

Verified on device: patch applies, VPN connects and stays connected. 20261111 and 20261202 still apply.

## 1.0.4

Support VPN Gate 20261212.

The startup ad-SDK fingerprint no longer depends on the "Initializing..." status string, which this build changed to "Booting...". No other patch behaviour change; 20261111 and 20261202 still match.

## 1.0.3

Fix the bundle format for Morphe Manager 2.8+: every release now ships `classes.dex` alongside the class files, so the source loads its patch and app list instead of failing with "missing dex entries". No patch behaviour change.

## 1.0.2

Fix bundle metadata: proper bundle name and author, real patcher version (2.6.0) and Java 11 class target.

## 1.0.1

Rebuild with the portable toolchain (Morphe 2.4.0). No patch behaviour change.

## 1.0.0

### ✨ New Features

- **VPN Gate** (`com.giamping.sevpn`) 20261111 and 20261202: **Enable premium** patch.
  - Removes banner, native, interstitial, app-open and rewarded ads.
  - Unlocks unlimited VPN session time.
  - Keeps startup working when the Google ads service is unavailable.
  - Keeps the tunnel alive after connect on 20261202.
