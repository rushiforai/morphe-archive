<h1 align="center">Yoosee Morphe Patches</h1>

<p align="center">
  <b>English</b> · <a href="README.vi.md">Tiếng Việt</a>
</p>

<p align="center">
  <a href="https://morphe.software">Morphe</a> patches for the Yoosee camera app (<code>com.yoosee</code>):<br>
  ad blocking, a cleaner UI, camera options, less tracking and Google Sign-In through MicroG-RE.
</p>

<p align="center">
  <a href="https://github.com/longhangoc/yoosee-morphe-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/longhangoc/yoosee-morphe-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/longhangoc/yoosee-morphe-patches/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/longhangoc/yoosee-morphe-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
</p>

## Install

1. Download the original Yoosee **6.48.1** APK (the `.apkm` bundle on APKMirror). Only this version is supported.
2. In Morphe Manager, [add this patch source](https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches), or paste `https://github.com/longhangoc/yoosee-morphe-patches`.
3. Select the APK, keep the default patches, then patch and install.

You can also download the `.mpp` file from [Releases](https://github.com/longhangoc/yoosee-morphe-patches/releases/latest) and use it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

By default the app is installed as `app.morphe.com.yoosee`, so it runs alongside the official Yoosee. To replace the official app instead, set the **Package name** option to `com.yoosee` (uninstall the official app first).

### Google Sign-In

Install [Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases/latest) and add your Google account to it first. If it is missing, the app shows a dialog with a download link. Signing in with email or phone number does not need MicroG.

## Yoosee Mod Settings

Open the **Me** tab and choose **Yoosee Mod Settings** (just above *About*), or long-press the gear icon. The page follows the app language, in Vietnamese or English.

Changes are saved immediately. Some take effect only after you tap **Restart** in the top-right corner.

### Ads and promotions

| Option | Default |
|---|---|
| Block startup and banner ads | On |
| Hide promo banners and floating icons | On |
| Block fullscreen promo popups | On |
| Hide H5 / Mall tab | On |
| Hide "Remove Ads" button | On |
| Block rewarded video ads | **Off** |

### Interface

| Option | Default |
|---|---|
| Hide "Expired" / "Inactive" badges on camera cards | On |
| Declutter the Me tab (equity services, orders, SVIP, coins) | On |
| Hide the support headset icon | **Off** |

### Camera and player

| Option | Default |
|---|---|
| Remove the Yoosee watermark from snapshots and recordings | On |
| Keep the screen awake while viewing cameras | On |
| Hardware video decoding | Depends on the device (on for 64-bit) |
| Use the QPlayer engine | Follows the app's own setting |

### Privacy and system

| Option | Default |
|---|---|
| Fast start | On |
| Disable in-app update checks | On |
| Allow screenshots | On |
| Block ad telemetry | On |
| Block SensorsData | On |
| Block Firebase Analytics and Bugly | On |
| Hide error 10901050 and stop reading the clipboard on launch | On |

The **Utilities** section also has Yoosee's internal Debug menu (translated) and a reset-to-defaults button.

## Good to know

- **Rewarded ads:** with the default settings the ad SDK is still loaded so rewarded videos can work. Turn on "Block rewarded video ads" (with "Block ads" and "Fast start" on) and the app skips the ad SDK on launch.
- **Fast Start:** this patch removes some ad SDK auto-start components from the APK itself. Turning the option off in the app does not restore them. If rewarded videos fail, patch again without **Yoosee Fast Start**.
- **Paid plans:** cloud storage, AI features and other server-verified services **cannot** be unlocked by patches.
- This is a personal project, not affiliated with Yoosee or Gwell. Use it at your own risk.

## Build from source

Requires JDK 21 and the Android SDK (`ANDROID_HOME`).

```bash
./gradlew :patches:buildAndroid   # builds patches/build/libs/*.mpp
./gradlew generatePatchesList     # updates patches-list.json
```

On Windows use `.\gradlew.bat`. GitHub Actions publishes a release when a `fix:` or `feat:` commit lands on `main`.

## License

[GNU General Public License v3.0](LICENSE). Author: [@longhangoc](https://github.com/longhangoc).
