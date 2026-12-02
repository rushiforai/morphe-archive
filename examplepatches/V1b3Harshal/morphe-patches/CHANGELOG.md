# Changelog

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
