# 🧩 SmartLife Patches

Morphe patches for the SmartLife app (`com.tuya.smartlife`): hide the AI assistant, remove ads and disable telemetry.

## ❓ About

SmartLife 7.0 rebuilt the app around the "Hey Tuya" AI assistant. These patches get it out of the way:

- 🤖 Hide the "Hey Tuya" AI assistant and the "Smart App" tab
- 🚫 Remove in-app ads and promotional banners
- 🔒 Disable analytics, log upload and attribution tracking
- 🧹 Hide recommendations on the home screen and under your scenes

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/Fuku856/smartlife-patches

<a href="https://morphe.software/add-source?github=Fuku856/smartlife-patches">
  <img src="https://raw.githubusercontent.com/MorpheApp/morphe-patches-template/main/.github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### 📲 Installation

1. Install [Morphe Manager](https://morphe.software) and add these patches using the button above.
2. Download a [supported version](#-patches-list) of SmartLife, for example from APKMirror (it comes as an `.apkm` bundle).
3. In Morphe Manager, select the downloaded file and patch it.
4. Uninstall the original SmartLife app. The patched app has a different signature, so it cannot be installed over it.
5. Install the patched app and sign in with your email or phone number and password.

### ⚙️ In-app settings

Long-press the settings button at the top of the profile tab (or the toolbar of the Settings screen) to open **SmartLife Patches**. There you can turn these on or off:

- Hide AI assistant
- Hide home recommendations
- Hide Smart App tab
- Hide scene recommendations

Fully close and reopen the app to apply a change. Ads and telemetry are removed while patching, so they have no in-app switch.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.2.1](https://github.com/Fuku856/smartlife-patches/releases/tag/v1.2.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
<details open>
<summary>📦 SmartLife&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 7.12.6 | 7.12.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable telemetry](#disable-telemetry) | Disables Firebase Analytics/Crashlytics and automatic page tracking, and stops the app's analytics, log-upload and attribution subsystems from starting. | • Disable Firebase<br>• Disable page tracking<br>• Stop tracking subsystems |
| [Hide AI assistant](#hide-ai-assistant) | Hides the "Hey Tuya" AI assistant added in app 7.0 (the AI bar on the home and smart tabs, the device-panel floating ball, the launcher shortcut and the other entry points). This is a runtime toggle: it can be turned on and off in the in-app "SmartLife Patches" settings screen (long-press the settings button in the profile tab, or the Settings screen toolbar). Hidden by default. |  |
| [Hide Smart App tab](#hide-smart-app-tab) | Hides the "Smart App" tab (AI app builder) at the top of the smart tab. This is a runtime toggle in the in-app "SmartLife Patches" settings screen. Hidden by default. |  |
| [Hide ads](#hide-ads) | Disables in-app ads (including the AdMob native ad on the home screen), promotional banners, ad push, and ad-related attribution. Stops the corresponding advertising subsystems and removes Home/Profile ad entries. | • Stop ad subsystems<br>• Remove Home/Profile ad entries<br>• Remove ad services (experimental) |
| [Hide home recommendations](#hide-home-recommendations) | Hides the "おすすめ" (Recommended) cards on the home screen. This is a runtime toggle in the in-app "SmartLife Patches" settings screen. Hidden by default. |  |
| [Hide scene recommendations](#hide-scene-recommendations) | Hides the recommended scenes ("お勧め") shown under the automation and tap-to-run lists of the smart tab. This is a runtime toggle in the in-app "SmartLife Patches" settings screen. Hidden by default. |  |
| [SmartLife Patches settings](#smartlife-patches-settings) | Adds two ways to open the in-app "SmartLife Patches" settings screen: long-press the settings button at the top of the profile tab, or long-press the toolbar of the app's Settings screen. |  |
| [Spoof signature](#spoof-signature) | Keeps the original APK signature visible to the app after re-signing, so the app's integrity self-check passes instead of showing "integrity check failed" and quitting, and so email/phone + password login keeps working. Enabled by default because the app does not start without it. |  |

</details>

<!-- PATCHES_END -->

## 🐛 Bug reports and requests

Please [open an issue](https://github.com/Fuku856/smartlife-patches/issues/new/choose).

## 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

SmartLife Patches are licensed under the [GNU General Public License v3.0](LICENSE), with additional conditions described in [NOTICE](NOTICE).
