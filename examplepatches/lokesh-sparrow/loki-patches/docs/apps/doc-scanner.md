<!-- HEADER_START -->
# <img src="../../assets/icons/com.cv.docscanner.png" width="36" height="36" align="top" alt=""> Doc Scanner

![version](https://img.shields.io/badge/version-6.9.16-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-5-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Side%20menu-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.cv.docscanner`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.12.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.12.0)

**🎯 Supported versions:** `6.9.14` · `6.9.16`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| ⭐ **Full version** | Unlimited scans, cloud upload, OCR, PDF passwords, compression, signatures and themes |
| 🚫 **No ads** | Banners, full-screen and rewarded ads (its own patch, works without the full version) |
| 🧹 **Declutter** | The home-screen promo banner, and the cross-promotion and cloud-login cards after saving, are removed |
| 👯 **Allow clone** | Runs next to the original app when you also tick **Change package name** |
| 🔑 **Google sign-in** | Cloud sign-in, Google Drive and notifications through MicroG-RE (optional patch) |

## How-to

### Open the Loki Patches menu

Open it from the side menu, or long press the Doc Scanner icon on your home screen → **Loki Patches**.

### Install next to the original app

Tick **Change package name** (it adds `.loki` to the package name) together with **Allow clone**. Without Allow
clone, the app notices the new name and closes itself at start-up.

### Sign in with Google

1. Install [MicroG-RE](https://github.com/MorpheApp/microg-RE) 8 or newer and sign in to your Google account in it.
2. In Morphe Manager, tick **GmsCore support (Doc Scanner)** when you patch Doc Scanner.
3. Use **Continue with Google** in Doc Scanner as usual.

## FAQ

**Which file do I download?**
The **APKM** bundle from APKMirror, version 6.9.9.

**Text recognition (OCR) fails with "Download failed".**
Doc Scanner downloads its OCR engine from Google Play services. MicroG-RE can't provide it, so OCR needs real Play
services on the phone; scanning and everything else work without it.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Allow clone** | Lets the app run under a package name changed by Change package name; otherwise it shuts itself down. |  |
| **Declutter** | Removes the promo banner on the home screen and the cross-promotion and cloud-login cards on the save-success screen. |  |
| **Enable premium features (Doc Scanner)** | Turns on the paid features: unlimited scans, cloud upload, OCR, PDF passwords, compression, signatures and themes. |  |
| **GmsCore support (Doc Scanner)** | Google sign-in, Drive and notifications work through MicroG-RE instead of Google Play services. Needs MicroG-RE 8 or newer, signed in. |  |
| **Hide ads (Doc Scanner)** | Removes Doc Scanner's ads (Google AdMob and ironSource): banners, full-screen ads and rewarded ads. Works on its own, with or without premium. |  |
<!-- PATCHES_END -->
