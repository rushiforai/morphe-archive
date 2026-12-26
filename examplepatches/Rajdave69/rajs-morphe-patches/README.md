# Raj's Morphe Patches


## ❓ About

This repository contains patches for these apps:

- **Canon Camera Connect** (`jp.co.canon.ic.cameraconnect`)
  - Use this APK: https://www.apkmirror.com/apk/canon-inc/canon-camera-connect/canon-camera-connect-3-6-11-7-release/canon-camera-connect-3-6-11-7-android-apk-download/
- **Track it** (`co.trkit.trackit`)
  - Use this XAPK: Track it 1.4.6 (`versionCode` 215), arm64-v8a XAPK (APKPure)
  - Track it 1.4.5 (`versionCode` 212, armeabi-v7a) is also accepted by the current protection patches


### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/RajDave69/rajs-morphe-patches

<a href="https://morphe.software/add-source?github=RajDave69/rajs-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/RajDave69/rajs-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;7 patches total
<details open>
<summary>📦 Track it&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `co.trkit.trackit`

**🎯 Supported versions:**

| 1.4.5 | 1.4.6 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass PairIP license check](#bypass-pairip-license-check) | Skip PairIP's local installer and Play licensing check so a re-signed Track it XAPK can launch. |  |
| [Disable Firebase telemetry collection](#disable-firebase-telemetry-collection) | Opt out of Firebase Analytics, Crashlytics and Performance data collection via AndroidManifest metadata flags. |  |
| [Disable Talsec freeRASP checks](#disable-talsec-freerasp-checks) | Prevent Talsec/freeRASP from starting integrity, root, hook and debugger checks while still acknowledging the Dart start call. |  |
| [Remove AliExpress promotions and Save More](#remove-aliexpress-promotions-and-save-more) | Remove the AliExpress promotion share target, Save More tab and swipe page, bottom navigation bar, drawer Extras and unread dot, Force AliExpress and promo settings, promo slides/popups/sync/routes and the disclaimer countdown. |  |
| [Suppress outdated-version notification prompt](#suppress-outdated-version-notification-prompt) | Disable the notification openPage fallback that shows 'Please use the last update of the app to use this feature.' |  |

</details>

<details open>
<summary>📦 Canon Camera Connect&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `jp.co.canon.ic.cameraconnect`

**🎯 Supported versions:**

| 3.6.11.7 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Choose Canon ID sign-in browser](#choose-canon-id-sign-in-browser) | Use the selected Custom Tabs browser for both service binding and browser launch. | • Custom Tabs browser package |
| [Optional Canon ID Login](#optional-canon-id-login) | Add Continue without login, remember an explicit offline choice, and preserve genuine Canon ID login. |  |

</details>

<!-- PATCHES_END -->

&nbsp;



### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Raj's Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
