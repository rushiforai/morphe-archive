# 👋🧩 Media Patches

Morphe patches for media apps.

## ❓ About

Patches that remove ads, unlock premium features and stop background bandwidth sharing in
CinemaHQ, MovieBox and MovieBox TV.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/AbShaheen184/Media-Patches

<a href="https://morphe.software/add-source?github=AbShaheen184/Media-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0](https://github.com/AbShaheen184/Media-Patches/releases/tag/v1.4.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;18 patches total
<details open>
<summary>📦 MovieBox TV&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**Package name:** `com.community.mbox.tv`

**🎯 Supported versions:**

| 1.2.3.1113.03 | 1.2.4.1214.03 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Custom skip length](#custom-skip-length) | Adds skip lengths from 10 seconds to 10 minutes to the player's speed settings. |  |
| [Disable update prompts](#disable-update-prompts) | Removes update prompts and forced updates. |  |
| [Fix quality selection](#fix-quality-selection) | Makes the quality choices in the player switch the stream to 480p, 720p or 1080p. |  |
| [Prefer highest resolution](#prefer-highest-resolution) | Starts videos at the highest available quality until you pick one in the player. |  |
| [Remove ads](#remove-ads) | Removes ads. |  |
| [Unlock premium](#unlock-premium) | Unlocks full-length playback and VIP titles, and removes region blocks. |  |

</details>

<details open>
<summary>📦 CinemaHQ&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.app.mlounge`

**🎯 Supported versions:**

| 9.2 | 9.1 | 8.9 | 8.7 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable background service relaunch receivers](#disable-background-service-relaunch-receivers) | The app's BootReceiver and Hopmn's NetworkStateReceiver no longer relaunch the background services on boot or on connectivity change. |  |
| [Neutralize EarnFM bandwidth sharing](#neutralize-earnfm-bandwidth-sharing) | Stops the EarnFM (FleetSdk) SDK from sharing the device's spare network bandwidth. The SDK stays present, but initialize() and startSdk() return false so no native harvester or foreground sharing is started. |  |
| [Neutralize Hopmn bandwidth sharing](#neutralize-hopmn-bandwidth-sharing) | Stops the Hopmn SDK from selling your upload bandwidth. The service stays declared so the app does not crash, but it acquires no wake lock, registers nothing and stops itself immediately. |  |

</details>

<details open>
<summary>📦 MovieBox&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**Package name:** `com.community.oneroom`

**🎯 Supported versions:**

| 4.0.03.1020.03 | 4.0.04.1127.03 | 4.0.05.1214.03 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update prompts](#disable-update-prompts) | Removes update prompts and forced updates. |  |
| [Hide BuzzBox](#hide-buzzbox) | Removes the BuzzBox tabs from the bottom navigation bar and the home screen. |  |
| [Hide Midnight tab](#hide-midnight-tab) | Removes the Midnight 18+ tab from the home screen. |  |
| [Hide permanent notification](#hide-permanent-notification) | Hides the permanent notification. |  |
| [Reduce background activity](#reduce-background-activity) | Stops the push poller, the network report and the notification refresh service from waking MovieBox in the background. Downloads keep running. |  |
| [Remove ads](#remove-ads) | Removes ads. |  |
| [Save downloads to phone](#save-downloads-to-phone) | Adds Save to phone to Downloads. It copies finished movies and episodes to Movies/MovieBox, where any video player can open them. |  |
| [Unlock premium](#unlock-premium) | Unlocks premium, unlimited playback time, unlimited downloads, every resolution and the Laboratory menu, and removes membership offers. |  |

</details>

<details open>
<summary>📦 Monet&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.klevico.monet`

**🎯 Supported versions:**

| 1.1.2 | 1.1.6 | 1.1.9 | 1.1.10 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock premium](#unlock-premium) | Unlocks all Premium features in Monet. |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Media Patches are licensed under the [GNU General Public License v3.0](LICENSE)
