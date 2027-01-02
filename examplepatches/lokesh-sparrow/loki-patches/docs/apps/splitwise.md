<!-- HEADER_START -->
# <img src="../../assets/icons/com.Splitwise.SplitwiseMobile.png" width="36" height="36" align="top" alt=""> Splitwise

![version](https://img.shields.io/badge/version-26.12.2-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-7-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APK-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Account%20tab-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.Splitwise.SplitwiseMobile`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.14.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.14.0)

**🎯 Supported versions:** `26.12.1` · `26.12.2`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| ⭐ **Pro features** | Unlimited expenses, receipt scanning, charts, search, currency conversion, itemization, default splits, totals history and export |
| 🚫 **No Pro upsells** | The "Get Pro" cards, banners and Pro rows, and the full-screen ad after adding an expense, are gone |
| ⚫ **AMOLED black** | Real black in dark mode, with a switch in the Loki Patches menu |
| 🛡️ **No analytics** | Firebase Analytics, Crashlytics and advertising-ID collection turned off |
| 🔑 **Google sign-in** | Sign-in, Google Drive and notifications through MicroG-RE (optional patch) |

## How-to

### Open the Loki Patches menu

Open it from the **Account** tab, or long press the Splitwise icon on your home screen → **Loki Patches**.

### Switch AMOLED black on or off

Loki Patches → **Appearance** → **AMOLED black**, then restart Splitwise when the menu offers it. It only changes dark
mode; light mode stays as it is.

### Sign in with Google

1. Install [MicroG-RE](https://github.com/MorpheApp/microg-RE) 8 or newer and sign in to your Google account in it.
2. In Morphe Manager, tick **GmsCore support (Splitwise)** when you patch Splitwise.
3. Use **Continue with Google** in Splitwise as usual.

## FAQ

**Which file do I download?**
The plain **APK** from APKMirror, version 26.11.1.

**Can I keep using my existing account?**
Yes. Sign in with your e-mail and password, or with Google through MicroG-RE.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **AMOLED black (Splitwise)** | Pure black instead of dark grey in dark mode; cards stay a shade lighter. Switch in Loki Patches > Appearance. |  |
| **Enable premium features (Splitwise)** | Treats the account as Pro: unlimited expenses, search, charts, export, currency conversion, reminders, itemization and the other Pro features. |  |
| **GmsCore support (Splitwise)** | Google sign-in, Drive and notifications work through MicroG-RE instead of Google Play services. Needs MicroG-RE 8 or newer, signed in. |  |
| **Hide Pro ads and upsells** | Removes Splitwise's ads, the Pro upsells and cards, the Pro tour, the hiring promo and the rate-the-app prompt. |  |
| **Liquid Glass (Splitwise)** | The bottom bar floats as glass that blurs and bends the list behind it, shrinks on scroll, with sliders. |  |
| **Material You (Splitwise)** | The dark theme takes the neutral colours of your wallpaper instead of its own greys. Switch in Loki Patches > Appearance. Android 12 and newer. |  |
| **Remove analytics and crash reporting** | Turns off Firebase Analytics, Crashlytics and the advertising-ID collection the app declares in its manifest. |  |
<!-- PATCHES_END -->

## Liquid Glass (off by default)

The bottom bar floats as glass that blurs and bends what scrolls behind it, with a gliding selection and a choice of what the bar does while you scroll: stay, shrink to icons, or hide for full screen. Switches, sliders and a live preview are in Loki Patches > Appearance > Liquid Glass. Blur needs Android 12, the bending edge Android 13.
