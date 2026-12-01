# Changelog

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
