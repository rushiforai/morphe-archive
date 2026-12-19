<!-- HEADER_START -->
# <img src="../../assets/icons/com.voidware.voidcaller.png" width="36" height="36" align="top" alt=""> Voidcaller

![version](https://img.shields.io/badge/version-3.1.1.031226-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-3-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Settings%20%C2%B7%20Premium-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.voidware.voidcaller`&nbsp;&nbsp;•&nbsp;&nbsp;[v1.10.5](https://github.com/official-Arvind/Jigar-Morphe/releases/tag/v1.10.5)

**🎯 Supported versions:** `3.2.0.151226` · `3.1.1.031226`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| 💎 **Unlock Voidcaller Premium** | Forces `PremiumManager`'s static client-side premium check (`(Context)Z`) to return `true` for local Premium UI features. |
| 🧩 **Menu Integration** | Registers `Unlock Voidcaller Premium` status row (`app.jigar.menu.vcpremium`) in the Jigar Morphe menu. |

> Note: Server-side AI summaries and cloud quotas (`voidcaller-vercel-api.vercel.app`) may still enforce backend authentication.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Bypass Voidcaller Play check** | Neutralizes PairIP licensecheck (LicenseClient / LicenseActivity) and spoofs getInstallerPackageName to com.android.vending in Voidcaller classes. |  |
| **Unlock Voidcaller Premium** | Forces PremiumManager checks true, blocks revocation, and short-circuits billing emitters. |  |
| **Voidcaller menu integration** | Registers Voidcaller menu flags for Jigar Morphe status reporting. |  |
<!-- PATCHES_END -->
