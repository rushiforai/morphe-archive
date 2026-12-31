# 🎬 Anixart patches

Watch anime without ads and distractions. 🍿

Release v2.3.0 supports **Anixart 11.1**. Previous releases remain available for **Anixart 10.5** (v2.1.1) and **Anixart 10.0** (v1.0.0).

Patch bundle created by **Error404rt** using Morphe Patches.

[🇷🇺 Русский](README.md) | [🇬🇧 English](README.en.md)

[![Add to Morphe](https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge)](https://morphe.software/add-source?github=saneclacibos19/Anixart-patches)

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v2.3.0](https://github.com/saneclacibos19/Anixart-patches/releases/tag/v2.3.0)** &nbsp;•&nbsp; main &nbsp;•&nbsp; 3 patches total
<details open>
<summary>📦 Anixart &nbsp;•&nbsp; 3 patches</summary>
<br>

**🎯 Supported versions:**

| 11.3 | 11.1 |
| :---: | :---: |

| 💊 Patch | 📜 Description | ⚙️ Options |
|----------|----------------|-----------|
| [Always show other sources](#always-show-other-sources) | Always shows the **Search for other options** button. | — |
| [Remove ads](#remove-ads) | Watch anime without distracting ad banners. | • Banner ads<br>• Interstitial ads<br>• Kodik ads |
| [Remove telemetry](#remove-telemetry) | Disables analytics and telemetry collection: AppMetrica, Firebase Analytics, playback telemetry and ads SDK initialization. | — |

</details>

<!-- PATCHES_END -->

### Always show other sources

This patch shows **Search for other options** even when the app would list only official services. The button starts Anixart's built-in search. The patch does not change network settings or guarantee that a provider's videos are reachable.

### Remove telemetry

The patch leaves watch history and watched episode synchronization intact.

This patch disables analytics and telemetry collection: AppMetrica initialization and event reporting, Firebase Analytics registration, Anixart's own playback telemetry and Yandex Mobile Ads SDK initialization. Push notifications keep working through Firebase Cloud Messaging and AppMetrica Push (a device token is still sent to those push services for delivery).

## 📱 Compatibility

- **Current release:** v2.3.0
- **App:** Anixart
- **Version:** 11.1
- **Patches:** Always show other sources, Remove ads, Remove telemetry

For Anixart 10.5, use the previous [v2.1.1 release](https://github.com/saneclacibos19/Anixart-patches/releases/tag/v2.1.1). For Anixart 10.0, use the [v1.0.0 release](https://github.com/Error404rt/Anixart-patches/releases/tag/v1.0.0).

## 🚀 Installation

1. Install the original **Anixart 11.1**.
2. Open Morphe Manager.
3. Click [Open in Morphe](https://morphe.software/add-source?github=saneclacibos19/Anixart-patches) or add https://github.com/saneclacibos19/Anixart-patches manually.
4. Select **Always show other sources**, **Remove ads** and **Remove telemetry**.
5. Build and install the patched application.

## 🛠️ Development

This project uses the Morphe Patches Template and is built through GitHub Actions.

To build the MPP locally:

```bash
./gradlew buildAndroid
```

The output file is generated under patches/build/libs/patches-*.mpp.

## 📜 License

GPLv3.

**Anixart patches**

Maintained by [Error404rt](https://github.com/Error404rt).
