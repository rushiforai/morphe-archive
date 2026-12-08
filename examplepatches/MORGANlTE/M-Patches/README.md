<div align="center">

# 🩹 M-Patches

**Community patches for [Morphe](https://github.com/MorpheApp/morphe-manager) - currently focused on VTM GO.**

[![Release](https://img.shields.io/github/v/release/MORGANlTE/M-Patches)](../../releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

</div>

&nbsp;

## ❓ About

M-Patches is a standalone third-party patch bundle for the
[Morphe](https://morphe.software) patcher. It is based on
[Morphe Patches](https://github.com/MorpheApp/morphe-patches) (GPLv3).

Currently patched app:

- **VTM GO** (`be.vmma.vtm.zenderapp`) - the Belgian streaming app

&nbsp;

## ⬇️ How to use

1. Get a VTM GO **`.apkm` bundle** (e.g. from APKMirror).
2. **Merge the splits into a single APK** with [APKEditor](https://github.com/REAndroid/APKEditor/releases):
   `java -jar APKEditor.jar m -i <folder-with-apks> -o merged.apk`
   (or use [SAI](https://github.com/Aefyr/SAI) on-device to merge).
3. In **Morphe**, add this repository as a **GitHub patch source** (`MORGANlTE/M-Patches`)
   or import the `.mpp` bundle from the [latest release](../../releases/latest) directly.
4. Select **VTM GO**, choose your patches, patch `merged.apk`, and **sign with your own key**.
5. Install the signed APK.

> **Note:** do not patch a base-only APK. The base APK's resource table is incomplete
> without the density/ABI config splits and will crash at startup.

&nbsp;

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.3](https://github.com/MORGANlTE/M-Patches/releases/tag/v1.2.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;19 patches total
<details open>
<summary>📦 VTM GO&nbsp;&nbsp;•&nbsp;&nbsp;19 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;28.261118 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED pure-black theme](#amoled-pure-black-theme) | Replaces VTM GO's dark purple backgrounds and surfaces with pure black (`#000000`) for OLED screens. Toggleable at runtime in M-Patches settings. |  |
| [Aspect ratio & zoom toggle](#aspect-ratio--zoom-toggle) | Adds Fit, Fill, Zoom, 4:3, and 16:9 aspect ratio modes to the video player, switchable live from the player overlay or M-Patches settings. |  |
| [Auto-accept consent](#auto-accept-consent) | Skips the privacy/cookies popup when you first open the app, as if you answered "no to everything". You can still change this later in the app's privacy settings. |  |
| [Background play](#background-play) | Video and audio keep playing when you switch to another app or turn off the screen, instead of pausing. Use it together with Picture-in-picture to keep the video visible in a small window. |  |
| [Bypass forced-update gate](#bypass-forced-update-gate) | Skips the "update the app before you can continue" screen that VTM GO shows when the makers mark your version as too old. Warning: if the servers really do require a newer version, some things may still not work. |  |
| [Custom seek interval](#custom-seek-interval) | Lets you customize the forward/backward skip and double-tap seek interval (5s, 10s, 15s, 20s, or 30s) in M-Patches settings. |  |
| [Disable auto-play next & end promos](#disable-auto-play-next--end-promos) | Lets you disable automatic countdown to the next episode and hide end-of-episode promotional recommendations. Both can be toggled independently in M-Patches settings. |  |
| [Force max quality & resolution selector](#force-max-quality--resolution-selector) | Forces the highest available bitrate/resolution or lets you pick a manual resolution cap (Auto, Force Max, 1080p, 720p, 480p, 360p) from the player or settings. |  |
| [Hide VTM GO+ upsells & paywalled rows](#hide-vtm-go-upsells--paywalled-rows) | Hides the large VTM GO+ top promo banner, mid-page banners, marketing billboards, and "Exclusief met VTM GO+" rows from storefront screens (while keeping proper top spacing below the status bar), and optionally hides paywalled catalog rows. |  |
| [M-Patches settings](#m-patches-settings) | Adds an in-app M-Patches settings menu (accessible via the M-Patches banner in Profile/Settings or by long-pressing the Profile tab) to toggle player, UI, theme, navigation, and QoL features at runtime. |  |
| [Navigation tabs & startup tab](#navigation-tabs--startup-tab) | Hide unwanted bottom navigation tabs (Trending, Live, or Downloads) live at runtime and choose a custom startup tab in M-Patches settings. |  |
| [Picture-in-picture](#picture-in-picture) | Minimize the app while watching and the video keeps playing in a small floating window. Only works while a video is actually playing on the player screen, so small preview videos elsewhere in the app never trigger it. Closing the floating window keeps the sound playing. |  |
| [Remove Firebase/GTM tracking](#remove-firebase-gtm-tracking) | Also turns off Google's analytics inside the app. Push notifications and the basics the app needs to start are left alone, because they depend on the same Google services. |  |
| [Remove ads](#remove-ads) | No more ads in VTM GO. Ads that play before, during or after a video and on the pause screen are never loaded or shown anymore. |  |
| [Remove pop-ups](#remove-pop-ups) | Removes the "Mis niks van je favoriete programma's" screen at startup (the one with "Dit doe ik later") and promotional pop-ups that VTM can switch on remotely. The normal login screens are left alone. |  |
| [Remove tracking](#remove-tracking) | Stops the app from sending your viewing data to analytics and audience measurement services. A few anonymous playback pings to the video servers are kept, because playback itself stops working without them. |  |
| [Standalone base install](#standalone-base-install) | Makes the merged VTM GO APK install on its own. VTM GO normally only installs as a bundle of split files from the Play Store; this removes the "needs the other pieces" flag so Android accepts the single merged file. |  |
| [Subtitle persistence & styling](#subtitle-persistence--styling) | Remembers your subtitle on/off state and preferred language across episodes, and lets you customize subtitle text size (75%–200%) and background opacity. |  |
| [Unlock free rotation](#unlock-free-rotation) | Unlocks portrait and landscape rotation restrictions across phones and tablets so every screen rotates freely with your device sensor. Toggleable in M-Patches settings. |  |

</details>

<!-- PATCHES_END -->

&nbsp;

## 🛠️ Building

```bash
./gradlew :patches:generatePatchesList
# bundle: patches/build/libs/patches-<version>.mpp
```

&nbsp;

## 📄 License

M-Patches is licensed under [GPLv3](LICENSE), inherited from Morphe Patches / ReVanced.
Patches modify app behaviour locally; no app binaries are distributed in this repository.
