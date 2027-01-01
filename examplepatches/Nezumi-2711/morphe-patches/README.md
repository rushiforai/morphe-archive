# Nezumi Patches

Community patches for Zalo, compatible with Morphe.

## ❓ About

This repository contains Zalo patches for chat heads, chat reactions and optional privacy controls for delivery receipts, read receipts and typing indicators. Compatibility is limited to the app versions declared by each patch.

## ⚠️ Disclaimer

This repository is created **for learning and research purposes only**. Some patches
(e.g. call/voice recording, privacy controls) touch sensitive functionality.

The author provides these patches "as is", without warranty of any kind, and accepts
**no responsibility or liability** for any misuse, harm, or violation of the law
(including privacy, wiretapping/recording-consent, and terms-of-service rules) by anyone
who uses, modifies, or distributes them. You are solely responsible for complying with
the laws of your jurisdiction and for obtaining consent from all parties where required.
Do not use these patches for malicious, illegal, or unauthorized purposes.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Nezumi-2711/morphe-patches

<a href="https://morphe.software/add-source?github=Nezumi-2711/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Clone package (local development)

The optional `Clone package` patch supports Zalo 26.12.01 on ARM64.
Set `packageName` (default `com.zing.zalo.clone`) and `appName` (default `Zalo Clone`)
in the patch options. Each clone must use a distinct package. It includes the native
signature fix and separates provider authorities, custom permissions, and Android
account types from the original app. Use a different Zalo account in each copy;
this does not change server-side login/session restrictions. Do not combine it
with another package-renaming patch. Login and simultaneous account operation
still require device validation; local APK checks alone do not verify them.

### Calls in Live Updates

`Show calls in Live Updates` uses Android 16's standard Live Updates, so whether a chip appears
depends on the device. If none does, turn on live notifications (vivo: "Hiển thị hoạt động theo
thời gian thực") in the app's notification settings. vivo phones with the Chinese ROM only allow
apps on vivo's own list: use `Clone package` with `packageName` set to `com.example.liveupdatetest`,
which is on that list. Tested on vivo OriginOS 7 with a test app; other brands are untested.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v2.2.0-dev.4](https://github.com/Nezumi-2711/morphe-patches/releases/tag/v2.2.0-dev.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**77 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Zalo**](PATCHES.md#zalo-comzingzalo) | 77 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

  ### Release signing

  To make Morphe Manager show the bundle signer and reject tampered releases:

  1. Run `./gradlew generateSigningKey` once. This creates `morphe-signing.pub` and `morphe-signing.key`.
  2. Commit `morphe-signing.pub`; never commit `morphe-signing.key`.
  3. Store the contents of `morphe-signing.key` in the repository secret `MORPHE_SIGNING_KEY`.

  The release workflow signs every published `.mpp` and publishes its signature alongside the bundle. Keep a secure backup of the private key; replacing it requires users to trust the new signer in Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Nezumi Patches are licensed under the [GNU General Public License v3.0](LICENSE)
