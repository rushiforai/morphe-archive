<div align="center">

# 🫧 Jellyfinsta Morphe

**Translucent Liquid Glass navigation, Ghost chat previews & essential Instagram patches for [Morphe](https://morphe.software)**

<p>
  <a href="https://github.com/Sayan201/jellyfinsta-morphe/releases/latest">
    <img src="https://img.shields.io/github/v/release/Sayan201/jellyfinsta-morphe?style=for-the-badge&color=0ea5e9&label=Release" alt="Latest Release">
  </a>
  <a href="https://github.com/Sayan201/jellyfinsta-morphe/releases">
    <img src="https://img.shields.io/badge/Instagram-458.0.0.58.163-fc483c?style=for-the-badge&logo=instagram&logoColor=white" alt="Target Instagram Version">
  </a>
  <img src="https://img.shields.io/badge/Android-9%2B%20(arm64--v8a)-3ddc84?style=for-the-badge&logo=android&logoColor=white" alt="Android 9+ arm64-v8a">
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-3b82f6?style=for-the-badge" alt="GPL-3.0 License">
  </a>
</p>

<p>
  <a href="#features">Features</a> •
  <a href="#quick-start">Quick Start</a> •
  <a href="#in-app-settings">In-App Settings</a> •
  <a href="#patch-details">Patches</a> •
  <a href="#credits">Credits</a>
</p>

<a href="https://morphe.software/add-source?github=Sayan201/jellyfinsta-morphe">
  <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="50">
</a>

</div>

---

<a id="features"></a>
## ✨ Features

| Module | What it does |
| :--- | :--- |
| 🫧 **Liquid Glass Navigation Dock** | Replaces the bottom navigation bar across all tabs with a floating translucent capsule (or full-width edge-to-edge bar) powered by **Android 13+ AGSL refraction** and **Android 12+ RenderEffect blur**. Includes an animated spring droplet indicator, interactive finger-glide tab scrubber, flush Reels seekbar clearance with touch guard, and real-time appearance sliders. |
| 🎞️ **Force Video Seekbar & Glow Dot** | Forces an interactive seekbar onto every Reel and video—including short clips and saved-audio Reels—with an optional glowing white playhead dot that tracks playback progress. |
| ↩️ **Reset Refresh Pull** | Prevents accidental refreshes with a Liquid Glass **undo droplet** on Home (1–10s timer, default 3s, off by default) and a rimless frosted Liquid Glass **confirm popup** on Reels swipe-to-refresh or tab re-tap, both animated with a metaball unfold from the dock edge. |
| 💬 **Preview Chats (Ghost Mode)** | Long press any DM thread and tap **Preview** to read recent messages in Instagram-styled bubbles without triggering *Seen*. Supports quick replies, *Mark as read*, timestamps, system notice filtering, and tapping shared Reels/Posts or **Open chat** in temporary Ghost Mode (`Ghost preview • Read receipts paused` → `Exited Ghost preview • Read receipts resumed`). |
| 🧩 **Piko-Compatible Architecture** | Isolated namespace (`app.jellyfinsta.extension.*`), preferences (`jellyfinsta_settings`), system-font UI, and dual entry points (**Profile → Jellyfinsta settings** + launcher icon long-press shortcut) so Jellyfinsta runs smoothly standalone or alongside [Piko](https://github.com/crimera/piko). |
| 🛡️ **Essential Instagram Patches** | Includes updated `458.0.0.58.163` support for **Hide ads**, **Bypass signature check**, **Clone** (`com.instagram.android.jellyfinsta` / `Jellyfinsta`), **Hide Instants**, and **Hide Threads profile button**. |

---

<a id="quick-start"></a>
## 🚀 Quick Start

### Compatibility

| Target App | Package Name | Version | Version Code | Format | Min Android | ABI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Instagram** | `com.instagram.android` | `458.0.0.58.163` | `386421780` | `.apkm` | Android 9 (`API 28`) | `arm64-v8a` |

### Morphe Manager

1. Tap **[Add to Morphe](https://morphe.software/add-source?github=Sayan201/jellyfinsta-morphe)** above (or manually add the source URL `https://raw.githubusercontent.com/Sayan201/jellyfinsta-morphe/main/patches-bundle.json`).
2. Select **Instagram** in Morphe Manager and load the original `.apkm` for **`458.0.0.58.163`**.
3. Choose the patches you want and start patching, then install the output APK.

> [!TIP]
> **Using alongside Piko:** Enable **Expert Mode** in Morphe Manager to combine Jellyfinsta patches with [Piko](https://github.com/crimera/piko) patches. Jellyfinsta keeps its own **Jellyfinsta settings** screen so preferences never collide.

> [!CAUTION]
> When using the **Clone** patch, do **not** enable Morphe's universal *"Change package name"* patch at the same time.

### Morphe CLI

Download the latest `patches-*.mpp` from [Releases](https://github.com/Sayan201/jellyfinsta-morphe/releases/latest) and patch directly:

```sh
java -jar morphe-cli.jar patch \
  --patches patches-3.16.0.mpp \
  instagram-458.0.0.58.163.apkm
```

---

<a id="in-app-settings"></a>
## ⚙️ In-App Settings

Open **Jellyfinsta settings** from your Instagram **Profile menu** or by long-pressing the **app icon** on your launcher.

<details>
<summary><b>Browse all available settings in Jellyfinsta settings</b></summary>
<br>

| Section | Setting | Description |
| :--- | :--- | :--- |
| **Navigation bar** | `Liquid glass navigation dock` | Enable translucent liquid glass dock with animated spring droplet |
| | `Edge-to-edge dock` | Switch between floating capsule and full-width edge-to-edge dock |
| | `Lift Reels UI above dock` | Lift Reels captions, buttons, and seekbar cleanly above the dock |
| | `Height` / `Maximum width` / `Button spacing` | Fine-tune capsule proportions and tab icon spacing |
| | `Frost` / `Rim brightness` | Adjust glass blur frost level and outer glass edge highlight |
| | `Reset glass dock settings` | Restore all dock sliders and toggles to defaults |
| **Reels & Video** | `Force video seekbar` | Show an interactive seekbar on every Reel and video |
| | `Seekbar playhead glow dot` | Draw a glowing white dot at the current playback position |
| **Feed & Refresh** | `Reset refresh pull` | Guard accidental pull-to-refresh gestures and tab re-taps on Home and Reels |
| | `Home undo button` | Liquid Glass undo droplet above dock on Home refresh (off by default) |
| | `Undo timer` | Seconds before Home refreshes automatically (`1–10s`, default `3s`) |
| | `Reels Liquid Glass confirm popup` | Confirm popup above dock on Reels pull-to-refresh or tab re-tap |
| **Messages** | `Preview chats` | Long press chats to preview messages without sending *Seen* |
| | `Open media & chat in Ghost Mode` | Open shared Reels, Posts, or full threads without read receipts |
| | `Quick reply box` | Reply directly from inside the preview sheet |
| | `Mark as read button` | Explicitly send *Seen* up to the newest previewed message |
| | `Show timestamps` | Display grouped message timestamps in preview |
| | `Hide system notices` | Filter reaction/system action logs from preview |
| | `Keep chat menu above dock` | Open long-press menus cleanly above the navigation dock |
| | `Hide Instagram Plus upsell` | Remove Instagram Plus preview promotions from chat menus |
| **About** | `Info` / `Patched features` | View target Instagram version, maintainer, and active module status |

</details>

---

<a id="patch-details"></a>
## 📦 Patch Details

<!-- PATCHES_START EXPANDED -->
> **[v3.16.1](https://github.com/Sayan201/jellyfinsta-morphe/releases/tag/v3.16.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;9 patches total
<details open>
<summary>📦 Instagram&nbsp;&nbsp;•&nbsp;&nbsp;9 patches</summary>
<br>

**🎯 Supported versions:**

| 458.0.0.58.163 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass signature check](#bypass-signature-check) |  |  |
| [Clone](#clone) | Changes the package name and the app name. This allows you to install the patched app alongside the original Instagram app.<br>Caution: Do not select the official Morphe's "Change package name" universal patch. | • Package name<br>• App name |
| [Force video seekbar](#force-video-seekbar) | Forces every Reel and video (including short clips and saved-audio Reels) to display an interactive seekbar |  |
| [Hide Instants](#hide-instants) | Hides Instants from DMs page. |  |
| [Hide Threads profile button](#hide-threads-profile-button) | Hides the Threads button from the profile page action bar (top right of the profile page). |  |
| [Hide ads](#hide-ads) |  |  |
| [Liquid glass navigation dock](#liquid-glass-navigation-dock) | Replaces Instagram's bottom navigation bar across all tabs with translucent liquid glass and an animated selection droplet |  |
| [Preview chats](#preview-chats) | Long press a chat in your messages and tap Preview to read its newest messages without opening it or sending Seen, with configurable quick reply, mark as read, timestamps, and menu placement. |  |
| [Reset refresh pull](#reset-refresh-pull) | Prevents accidental refreshes on Home (off by default, Liquid Glass undo droplet above dock with 1-10s timer) and Reels (Liquid Glass confirm menu above dock) |  |

</details>

<!-- PATCHES_END -->

---

<a id="credits"></a>
## 🙏 Credits

- **[Sayan201](https://github.com/Sayan201/jellyfinsta-morphe)** — Maintainer, Liquid Glass navigation dock, Force video seekbar & Preview chats implementation
- **[crimera/piko](https://github.com/crimera/piko)** — Base framework & Instagram patches foundation

---

## 📜 License

[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

These patches are fully FOSS redistributable and modifiable under the [GNU General Public License v3](https://www.gnu.org/licenses/gpl.html) or later.
