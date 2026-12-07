<div align="center">

# 🧩 jakubiakfr Patches

Patches for the reMarkable Android app, for use with [Morphe](https://morphe.software).

![App version](https://img.shields.io/badge/reMarkable-3.29.1-black)
![Architecture](https://img.shields.io/badge/arch-arm64--v8a-blue)
[![License](https://img.shields.io/badge/license-GPLv3-green)](LICENSE)

<a href="https://morphe.software/add-source?github=jakubiakfr/morphe_patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

</div>

## ❓ About

An unofficial set of patches for `com.remarkable.mobile`. This project is not affiliated with,
authorised or endorsed by reMarkable AS or the Morphe project. The repository contains the patches
only, no part of the app. You supply your own copy of the app.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/jakubiakfr/morphe_patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**6 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**reMarkable**](PATCHES.md#remarkable-comremarkablemobile) | 6 | `3.29.1` | [`com.remarkable.mobile`](https://play.google.com/store/apps/details?id=com.remarkable.mobile) |
<!-- PATCHES_END -->

## 📲 Installing

1. Install [Morphe Manager](https://morphe.software).
2. Add this repository as a patch source with the button above, or enter
   `https://github.com/jakubiakfr/morphe_patches`.
3. Select your reMarkable 3.29.1 `.xapk`, choose the patches and install the result.

> [!WARNING]
> A patched app is signed with a different key, so you have to uninstall the official app first.
> **Uninstalling erases the app's local data.** Make sure your documents are synced or exported.
> Keep the signing key of your patcher: updating with another key requires uninstalling again.

Only version 3.29.1 (arm64-v8a) is supported, because most patches edit native libraries of that
exact build. Sign-in methods that check the app signature may not work in a patched app.

## 🔧 Notes on the patches

### Custom cloud server

Connects the app to a self-hosted server such as [rmfakecloud](https://github.com/ddvk/rmfakecloud).

1. Open **Cloud server** from the login screen (the version line below the login button), from the
   app's settings, or from the shortcut shown when long pressing the app icon.
2. Enter the address and port of your server, then press **Save and restart**.
3. Log in. The pairing page opens on your server.

- Log out before switching to another server.
- Without HTTPS, your documents and login tokens are sent unencrypted.
- The app refuses to start if the redirect cannot be set up, so that nothing is sent to the
  official cloud by mistake. The launcher shortcut still opens the settings.
- On GrapheneOS, the app crashes on start with a custom server unless you relax the hardening
  options for it in the system's app settings.
- For a certificate from a private authority, or a self-signed one, also select
  **Trust user certificates** (off by default) and install the certificate on the device. It makes
  the app trust every certificate authority you have installed.

### Dark and black themes

Choose **Light**, **Dark** or **Black** under **Settings > Theme**. Document pages stay white.

### Insert pictures

Adds a button to the text toolbar of a notebook page, with **Take photo**, **Choose from gallery**
and **Scan documents**. Pictures are inserted into the text at the cursor.

### Scan into current folder

Moves a scanned document into the folder you scanned from. Files added with **Import** or through
Android's share menu still go to the top level of My files.

### Fix back navigation

For Android 16 and later, where the system back button or gesture closes the app instead of going
back inside it.

## 🛠️ Building

Requires JDK 21, the Android SDK with an NDK, and a GitHub token with the `read:packages` scope in
`~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`).

```bash
source scripts/env.sh                      # JDK 21 and ANDROID_HOME
./gradlew buildAndroid                     # patches/build/libs/patches-*.mpp
scripts/patch.sh path/to/remarkable.xapk   # build, then patch with Morphe Desktop
```

`scripts/patch.sh` expects the [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) CLI
jar in `../bin/` and writes the patched app to `../out/`.

## 🤝 Contributing

Bug reports and feature requests are welcome in the
[issues](https://github.com/jakubiakfr/morphe_patches/issues). Include your device, Android version
and the patches you selected.

For pull requests, target the `dev` branch and use
[semantic commit messages](https://www.conventionalcommits.org). Read
[the notes on reverse engineering the app](docs/reverse-engineering.md) before writing a patch.
Never commit app packages, decompiled code or keys.

## 🙏 Credits

- [Morphe](https://github.com/MorpheApp) for the patcher and the project template.
- [ShadowHook](https://github.com/bytedance/android-inline-hook), bundled with the cloud server patch.
- [RMHook-Android](https://github.com/NohamR/RMHook-Android) and
  [xovi-rmfakecloud](https://github.com/asivery/xovi-rmfakecloud) for the redirection approach.

See the [third party notices](THIRD_PARTY_NOTICES.md).

## 📜 License

jakubiakfr Patches are licensed under the [GNU General Public License v3.0](LICENSE), with the
additional conditions in [NOTICE](NOTICE).

reMarkable is a trademark of reMarkable AS.
