# Chợ Tốt Patches for Morphe

[![Release](https://img.shields.io/github/v/release/dangleh/chotot-patches?sort=semver)](https://github.com/dangleh/chotot-patches/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

Bytecode and resource patches for the **Chợ Tốt** Android app (`com.chotot.vn`), built for the [Morphe](https://github.com/MorpheApp) patcher.

Focus areas: ad removal, telemetry reduction, performance on low-end devices, and quality-of-life UI changes. Every patch can be toggled at runtime, so you never need to re-patch to change a setting.

> [!IMPORTANT]
> Not affiliated with Chợ Tốt, Carousell Group or the Morphe project. Read the [disclaimer](DISCLAIMER.md) before use.

## Usage

**Morphe Manager (Android):** add `https://github.com/dangleh/chotot-patches` as a patch source, or tap:

<a href="https://morphe.software/add-source?github=dangleh/chotot-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

**Morphe Desktop:** download `patches-*.mpp` from [Releases](https://github.com/dangleh/chotot-patches/releases), then:

```sh
java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp chotot.apk
adb install -r out/chotot-patched.apk
adb shell cmd package compile -m speed-profile -f com.chotot.vn   # recommended on low-end devices
```

Cho Tot 5.59.0 and later require Android 12L (API 32). On Android 10–11, keep 5.58.0.

Supply your own APK, pulled from your own device (`adb shell pm path com.chotot.vn`). Split APKs must be merged first (e.g. with [APKEditor](https://github.com/REAndroid/APKEditor)).

**Runtime settings:** *Tài khoản → Khác → Cài đặt patch* (Account → Other → Patch settings), or long-press the app icon.

## Patches

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/dangleh/chotot-patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**11 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Cho Tot**](PATCHES.md#cho-tot-comchototvn) | 11 | `5.58.0`, `5.59.0` | [`com.chotot.vn`](https://play.google.com/store/apps/details?id=com.chotot.vn) |
<!-- PATCHES_END -->

Design notes and hook points: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Scope

These patches do **not**:

- unlock paid features (listing boosts, Pro packages, Đồng Tốt credits) or touch payments;
- interfere with authentication or anti-fraud (reCAPTCHA, Play Integrity, device fingerprinting, root detection);
- collect any data. The extension stores its settings and viewed-ad history locally only.

## Building

Requires JDK 21 and the Android SDK.

```sh
./gradlew buildAndroid
```

Release files are signed with [`morphe-signing.pub`](morphe-signing.pub).

## Support

Donations are voluntary and do not unlock anything. See [.donate/donate.md](.donate/donate.md).

## Contact

Telegram: [@drdanfr](https://t.me/drdanfr). Please use [GitHub issues](https://github.com/dangleh/chotot-patches/issues) for bug reports and feature requests.

## Tiếng Việt

Bộ patch cho app Chợ Tốt dùng với Morphe: chặn quảng cáo và telemetry, tối ưu cho máy yếu, dark mode, tuỳ chỉnh thanh điều hướng, ẩn tin đã xem. Mọi tính năng bật/tắt trong *Tài khoản → Khác → Cài đặt patch*. Không mở khoá tính năng trả phí và không can thiệp thanh toán hay chống gian lận.

## License

[GPLv3](LICENSE). See [NOTICE](NOTICE) for Morphe naming and trademark terms.
