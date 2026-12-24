<p align="center">
  <img src="branding/preview-banner.png" alt="BirdyTV" width="480">
</p>

<h1 align="center">Birdy Patches</h1>

<p align="center">
  <strong>Feature-packed, ad-free patches for YouTube on Android TV</strong> (<code>com.google.android.youtube.tv</code>), built for <a href="https://morphe.software">Morphe</a>.
</p>

<p align="center">
  <a href="https://github.com/BIRDY141/Birdy-Patches/releases/latest">
    <img src="https://img.shields.io/github/v/release/BIRDY141/Birdy-Patches?style=for-the-badge&color=ff4f4f&label=Release" alt="Latest Release">
  </a>
  <a href="https://github.com/BIRDY141/Birdy-Patches/releases">
    <img src="https://img.shields.io/github/downloads/BIRDY141/Birdy-Patches/total?style=for-the-badge&color=22c55e&label=Downloads" alt="Total Downloads">
  </a>
  <img src="https://img.shields.io/badge/YouTube%20TV-7.32.300%20%7C%208.02.300%20%7C%208.03.302-202024?style=for-the-badge&logo=youtube&logoColor=ff4f4f" alt="Supported Versions">
  <img src="https://img.shields.io/badge/UI%20Languages-EN%20%C2%B7%20ES%20%C2%B7%20FR%20%C2%B7%20RU%20%C2%B7%20AR-2b2b30?style=for-the-badge" alt="Languages">
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=BIRDY141/Birdy-Patches">
    <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="40">
  </a>
</p>

<p align="center">
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-highlights">Highlights</a> •
  <a href="#%EF%B8%8F-birdytv-settings">All Features</a> •
  <a href="#-custom-branding">Custom Branding</a> •
  <a href="#-patches">Patches</a> •
  <a href="#-credits">Credits</a>
</p>

---

## 📦 Quick Start

1. **Add this repository** as a patch source in **Morphe Manager**:
   - Tap the **Add to Morphe** button above, or paste:
     ```
     https://github.com/BIRDY141/Birdy-Patches
     ```
2. **Select `YouTube for Android TV`** (`com.google.android.youtube.tv`) and choose your desired patches.
3. **Patch & install** on your Android TV!

> [!TIP]
> **MicroG-RE is optional.** By default, **Change package name** lets BirdyTV run side-by-side with stock YouTube TV and sign in via QR code / `yt.be/activate` without MicroG. If you prefer GmsCore integration, enable the optional **GmsCore support** patch and install [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases).

> [!NOTE]
> This repository does **not** distribute YouTube APKs, neither original nor modified.  
> Tested on **YouTube TV 8.03.302**, **8.02.300 (armeabi-v7a)**, and **7.32.300**.

---

## ✨ Highlights

| Category | What You Get |
| :--- | :--- |
| **🚫 Ad-Free & SponsorBlock** | Blocks video, Home, Shorts & QR/shopping ads, Premium promos, and skips or prompts SponsorBlock segments with colored timeline bars. |
| **📖 Chapters & Queue** | Browse & jump between video chapters from the player, manage a session video queue, and add videos via long-press. |
| **🔍 Subscriptions Search** | Instantly search your subscribed channels from the Subscriptions tab with a built-in TV keyboard. |
| **🤖 AiSList AI Filter** | Warn about or hide AI-generated and mass-produced channels using the community AiSList database. |
| **🎨 Themes, Scaling & Clocks** | 5 dark gradient themes + custom color picker, customizable video card & title sizes (4 per row in Subscriptions), live TV clock + video end-time clock. |
| **🎬 Power Playback** | Up to 4K default quality, VP9/H.264 codec lock, Force SDR, custom speeds, Volume Boost (+100%), Sleep Timer, Screen Dimming, PiP & Background Play. |
| **🌍 Global Captions & Audio** | Original audio & titles, Force Captions, grouped auto-generated captions, and **65 auto-translate languages**. |
| **🛡️ Community Tools** | Built-in **Return YouTube Dislike** and **DeArrow** (clickbait-free titles & thumbnails). |

---

## ⚙️ BirdyTV Settings

All in-app features are configured from **Settings → BirdyTV Settings** inside the app — organized into clean tabs with remote-friendly controls. Click any section below to explore every option:

<details open>
<summary><strong>🛡️ Ads &amp; Promos</strong></summary>

- **Hide video ads** — Blocks video advertisements, Home feed ads, Shorts ads, and QR code / shopping overlays in both the main player and Shorts.
- **Hide Premium promotions** — Removes YouTube Premium upsell banners and pop-ups.

</details>

<details open>
<summary><strong>⏭️ SponsorBlock</strong></summary>

- **Master toggle & per-category modes (`Skip` / `Prompt` / `Off`)** — Configure *Sponsor*, *Self-Promotion*, *Interaction Reminder*, *Intro*, *Outro*, *Preview/Recap*, *Non-Music Section*, and *Filler Tangent* individually.
- **In-player skip prompt & auto-hide timeout** — Clean `[OK]` skip prompt mounted inside the player with configurable auto-hide (`Always`, `5s`, `7s`, `10s`, `15s`).
- **Seekbar colors** — Highlights SponsorBlock segments directly on the player timeline with per-category color toggles.

</details>

<details>
<summary><strong>🤖 AiSList (AI Content Filter)</strong></summary>

- **Filter mode (`Off` / `Warn` / `Hide`)** — Uses the community [AiSList](https://github.com/Override92/AiSList) database to display warning badges on AI-generated channels or hide them completely across feeds.
- **Community warnlist** — Optional extra sensitivity toggle to include channels on the AiSList warnlist.

</details>

<details>
<summary><strong>🎮 Player Controls</strong></summary>

- **Scrollable player controls carousel** — Smoothly slides player buttons with matching glass left/right arrows when many buttons are enabled so nothing overflows off-screen.
- **Extra player buttons:**
  - **Video Chapters** — Side drawer listing all video chapters with auto-focus on the active chapter and instant OK-to-seek.
  - **Picture-in-Picture (PiP)** — Shrinks playback into a mini floating window while keeping video live.
  - **Volume Boost (+100%)** — Native audio loudness boost for quiet videos.
  - **Sleep Timer** — `15 / 30 / 60 / 90 min` presets with a live countdown badge.
  - **Screen Dimming button & menu** — Quick app-wide dim toggle plus `Off / 10%–100%` drawer inside player Settings.
  - **Video Queue** — Session queue drawer with auto-play next and Next button support.
  - **Quick actions above suggested** — Connected **Search** and **Home** pills that scroll smoothly in sync with suggested videos, opening a translucent in-player **Home / Subscriptions / Library** browser without stopping playback.
- **Player overlays** — Hide end-screen cards, channel watermarks, and related videos.
- **Hide individual buttons** — Toggle visibility for Captions, Channel, Description, Subscribe, Join, Like, Comments, Ask, Save, Shop, Thanks, Report, and Stats.

</details>

<details>
<summary><strong>🎬 Video &amp; Captions</strong></summary>

- **Playback & Quality:**
  - **Default video quality** — Force a preferred resolution from Auto up to **4K (2160p)**.
  - **Video codec preference** — Choose Auto, Prefer VP9 (avoid AV1 stutter), or Prefer H.264/AVC for older TVs.
  - **Disable HDR (Force SDR)** — Avoid dark or washed-out HDR playback on unsupported displays.
  - **Default playback speed & custom speed menu** — Set a default speed (`0.25x – 4x`, with `1x` naturally ordered) synced with the in-app speed picker.
  - **Seek step interval** — Double-tap Left/Right to jump `Default`, `5s`, `10s`, `15s`, or `30s` while holding scrubs smoothly.
- **Audio, Titles & Captions:**
  - **Original audio track** — Prefer original audio over AI auto-dubbed tracks.
  - **Original title** — Show original video titles instead of auto-translated ones.
  - **Force captions** — Force captions on or off by default for every video (resets cleanly per video).
  - **Grouped auto-generated captions** — Combine word-by-word auto-generated captions into cleaner, readable chunks.
  - **Default caption language** — Auto-select your preferred subtitle language (or match the video's own language).
  - **65 auto-translate languages** — Expands YouTube TV's Captions → Auto-translate list to 65 languages with built-in fallback.
- **Return YouTube Dislike** — Restores community dislike counts in the video details panel.

</details>

<details>
<summary><strong>📱 Shorts</strong></summary>

- **Hide Shorts tab & Home shelf** — Remove Shorts from the sidebar and Home/Subscriptions feeds (off by default).
- **Hide Shorts everywhere** — Also hide Shorts in search results, channel pages, and related videos.
- **Auto-scroll Shorts** — Automatically advance to the next Short when playback ends.
- **Independent Shorts settings** — Separate quality, playback speed, original audio/title, and caption settings for Shorts.

</details>

<details>
<summary><strong>🎨 Appearance &amp; UI</strong></summary>

- **Dark Gradient App Themes** — 5 built-in presets (**Default**, **Pure Black (AMOLED)**, **Midnight Blue**, **Deep Purple**, **Forest Dark**) plus a remote-friendly **Custom color picker** (12 swatches + Hue, Saturation & Intensity sliders with live preview).
- **Video Card Size** — Scale video cards across the app (`Extra small` 70%, `Small` 85%, `Default` 100%, `Large` 112%, `Extra large` 125%). Subscriptions automatically packs **4 videos per row** on Small / Extra small.
- **Independent Card Title Size** — Scale video titles (`70%` – `150%`) independently of the card size.
- **On-screen TV Clock & Video End-Time Clock** — Translucent top-right clock (`12h` / `24h`) plus an optional second hourglass clock showing what time the current video will finish, each with its own *Show in videos* toggle.
- **Sidebar tab order** — Rearrange Search, Home, Subscriptions, Library, Shorts, and topic tabs in the left sidebar in any order you like.
- **Hide topic tabs** — Show or hide individual sidebar tabs (Gaming, Music, News, Sports, Podcasts, Movies & TV).
- **Auto-skip startup profile picker** — Jump straight into your last used profile on launch while keeping manual account switching intact.

</details>

<details>
<summary><strong>🏹 DeArrow</strong></summary>

- **Community titles & thumbnails** — Replace clickbait titles and thumbnails with community-submitted DeArrow entries (off by default), with optional title formatting cleanup and indicator icons.

</details>

<details>
<summary><strong>🧰 Miscellaneous</strong></summary>

- **Launch on specific tab** — Choose which tab BirdyTV opens to on startup (*Home*, *Subscriptions*, *Library*, *Search*, *Gaming*, *Music*, *News*, *Sports*, *Podcasts*, *Movies*).
- **Subscriptions channel search** — Adds a **Search channels** entry above *All* in Subscriptions with a built-in TV keyboard for instant channel filtering.
- **Disable hover autoplay** — Stop videos from auto-playing previews when focused.
- **Play in the background** — Keep audio playing after pressing Home or switching apps (works on low-RAM Android TVs and Android 9/Amlogic).
- **Long-press queue menu** — Adds **Play next** and **Add to queue** directly inside YouTube TV's native long-press menu.
- **Fix YouTube links** — Guided 2-step helper to open `youtube.com` and `youtu.be` links directly in BirdyTV.

</details>

<details>
<summary><strong>🌍 Languages &amp; About</strong></summary>

- **5 built-in UI languages** — `Default (System)`, **English**, **Español**, **Français**, **Русский**, and **العربية** (full RTL support).
- **Version & Credits** — Displays BirdyTV version, YouTube TV version, and project acknowledgments.

</details>

---

## 🎨 Custom Branding

Customize the app name, launcher icon, and Android TV banner directly inside **Morphe Manager**:

1. Create a folder on your device (e.g., `Download/BirdyBranding`) and place your `.png` image(s) inside:
   - `icon.png` — Square app icon (recommended: `512×512` `.png`)
   - `banner.png` — 16:9 Android TV banner (recommended: `320×180` or `640×360` `.png`)
2. In **Morphe Manager**, select **YouTube for Android TV → Select patches** and tap the **⚙️ gear icon** next to **Custom branding**.
3. Pick your folder for **Custom app icon (PNG)** and/or **Custom TV banner (PNG)** — or paste a direct `.png` file path or `https://...png` URL. Leave blank to keep BirdyTV's default artwork.
4. Save your options and tap **Patch**.

---

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v2.10.0](https://github.com/BIRDY141/Birdy-Patches/releases/tag/v2.10.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
<details open>
<summary>📦 YouTube for Android TV&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**Package name:** `com.google.android.youtube.tv`

**🎯 Supported versions:**

| 7.32.300 | 8.02.300 | 8.03.302 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [BirdyTV settings and scripts](#birdytv-settings-and-scripts) | Adds a "BirdyTV" settings menu to YouTube TV. |  |
| [Change package name](#change-package-name) | Changes the package name so the patched app can be installed next to the original YouTube TV app (most Android TVs will not allow installing it with the default package name) and keeps it running when Google Play Services rejects the new package name. Sign in with an activation code (yt.be/activate). |  |
| [Custom branding](#custom-branding) | Changes the app name, icon, TV banner and the logo inside the app to BirdyTV's (or another name). | • App name<br>• Custom app icon (PNG)<br>• Custom TV banner (PNG) |
| [Disable start on boot](#disable-start-on-boot) | Keeps the app (and MicroG-RE) from starting in the background when the TV is switched on. |  |
| [Fix volume keys](#fix-volume-keys) | Lets Android handle short presses and held volume keys instead of sending them to the web input method. |  |
| [GmsCore support](#gmscore-support) | Redirects the app's Google Play Services calls to GmsCore (MicroG-RE) and prompts to install MicroG-RE if missing. Optional: without this patch, Change package name still prevents Google Play Services crashes so you can sign in via QR code with no MicroG popup. |  |
| [Spoof device](#spoof-device) | Reports another TV model to YouTube, so it runs on TVs it calls "not compatible". Default: Google Chromecast. | • Brand<br>• Model<br>• Manufacturer<br>• Chipset |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clone app](#clone-app) | Changes the app package name to allow installing the same app multiple times. By default ".morphe" is appended to the package name. Each cloned install must use a unique package name. Cloning does not work with all apps and using this patch may cause app crashes or other unexpected behavior. | • Package name<br>• Update permissions<br>• Update providers |

</details>

<!-- PATCHES_END -->

---

## 🙏 Credits

- Built upon **Faro Patches** (`FaroTV`) and powered by [Morphe](https://morphe.software).
- Community integrations powered by [SponsorBlock](https://sponsor.ajay.app), [Return YouTube Dislike](https://returnyoutubedislike.com), [DeArrow](https://dearrow.ajay.app), and [AiSList](https://github.com/Override92/AiSList).

*Birdy Patches is an independent community project and is not affiliated with Google, YouTube, or the Morphe project.*
