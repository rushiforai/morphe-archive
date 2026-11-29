# 🧩 Vadi's Morphe Patches

Unofficial [Morphe](https://morphe.software) patches for Android apps, focused on
security, privacy and usability.

## ❓ About

This repository contains patches for:

- **MobilKincstár** (`hu.dorsum.clavis.kincstar.mobile`) — root, tamper, screenshot,
  SSL pinning and keyboard detection bypasses.
- **Rivo** (`com.grinch.rivo4`) — ad removal, Pro unlocking and analytics removal.

These patches are unofficial and are not affiliated with the app developers.

### How to use these patches

Add this source to Morphe:

https://morphe.software/add-source?github=csagataj2/morphe-patches

Stable releases are published from `main`. Pre-releases are published from `dev`;
enable the pre-release channel in Morphe to receive them.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/csagataj2/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;9 patches total
<details open>
<summary>📦 Rivo&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 2.4 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass PairIP](#bypass-pairip) | Bypasses the Google Play PairIP license wrapper so re-signed builds can start. |  |
| [Remove ads](#remove-ads) | Removes banner and post-call ads from Rivo. |  |
| [Remove analytics](#remove-analytics) | Disables Aptabase and Firebase/AdMob analytics collection in Rivo. |  |
| [Unlock Pro](#unlock-pro) | Unlocks all Rivo Pro features without a subscription. |  |

</details>

<details open>
<summary>📦 MobilKincstár&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 8.10.1-1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable Keyboard Discrimination](#disable-keyboard-discrimination) | Prevents the app from detecting specific keyboards. |  |
| [Disable Root Detection](#disable-root-detection) | Disables all root detection checks in MobilKincstár. |  |
| [Disable SSL Pinning](#disable-ssl-pinning) | Disables SSL certificate pinning in MobilKincstár, allowing traffic interception. |  |
| [Disable Screenshot Protection](#disable-screenshot-protection) | Allows taking screenshots and screen recording in MobilKincstár. |  |
| [Disable Tamper Protection](#disable-tamper-protection) | Aggressively bypasses the protector's monitoring services and initialization. |  |

</details>

<!-- PATCHES_END -->

## 🛠️ Building locally

The development environment is Docker based, so the host only needs Docker,
Git and `bash`.

```bash
cp .env.example .env
# Add a GitHub token with repo, workflow and read:packages scopes to .env.
./scripts/build-image
./scripts/build
```

The patch bundle is written to `patches/build/libs/patches-*.mpp`.

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for the full workflow, including
Wi-Fi ADB testing, creating patches and publishing releases.

## 📜 License

Vadi Patches are licensed under the [GNU General Public License v3.0](LICENSE).
