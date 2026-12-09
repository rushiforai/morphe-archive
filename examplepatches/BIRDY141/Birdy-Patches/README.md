<p align="center">
  <img src="branding/preview-banner.png" alt="BirdyTV" width="480">
</p>

# Birdy Patches

Unofficial patches for **YouTube on Android TV** (`com.google.android.youtube.tv`), compatible with [Morphe](https://morphe.software).

Built upon **Faro Patches** (`FaroTV`) with additional features, UI overhaul, and customizations.  
*Birdy Patches is an independent community project and is not affiliated with Google, YouTube, or the Morphe project.*

Tested and confirmed working on **YouTube TV 8.03.302**, **8.02.300 (armeabi-v7a)**, and **7.32.300**.

## 📦 How to Use in Morphe Manager

1. Install [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) on your Android TV.
2. Add this repository as a patch source in Morphe Manager:
   `https://github.com/BIRDY141/Birdy-Patches`

   <a href="https://morphe.software/add-source?github=BIRDY141/Birdy-Patches">
     <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="36">
   </a>

3. Select **YouTube for Android TV** (`com.google.android.youtube.tv`) and patch!

This repository does **not** distribute YouTube APKs, neither original nor modified.

## ⚙️ BirdyTV Settings

All in-app features are configured from the **BirdyTV** section inside YouTube TV's native Settings menu (with clean section headers and automatic greying-out of disabled sub-options):

- **SponsorBlock**
  - **Enable SponsorBlock** — Master toggle for SponsorBlock segment handling.
  - **Per-category mode (Skip / Prompt / Off)** — Configure Sponsor, Self-Promotion, Interaction Reminder, Intro, Outro, Preview/Recap, Non-Music Section, and Filler Tangent individually.
  - **In-player skip prompt & notice** — Mounted directly inside the video player so `[OK]` skip prompts and notices appear cleanly over the video.
  - **Seekbar Colors** — Highlight SponsorBlock segments directly on the player timeline with per-category color toggles.

- **Ads & Promos**
  - **Hide video ads** — Block video advertisements, Home feed ads, Shorts ads, and QR code / shopping ad overlays in both the main video player and Shorts.
  - **Hide Premium promotions** — Hide YouTube Premium upsell banners and pop-ups.

- **Player Controls**
  - **Extra Player Buttons** — Add **Picture-in-Picture (PiP)**, **Volume Boost (+100%)**, **Sleep Timer** (`15 / 30 / 60 / 90 min` with live countdown), **Screen Dimming button** (quick app-wide dim toggle), **Screen Dimming menu** (`Off / 10%–100%` inside player Settings), **Video Queue button** (session queue drawer with auto-play next and Next button support), **Long-press queue menu** (**Play next** and **Add to queue** inside YouTube TV's native long-press menu), and **Quick actions above suggested** (**Search** overlay + full-screen translucent **Home, Subscriptions & Library** overlay with 60fps scrolling and long-press actions so you can browse, queue, and save to playlists without stopping the video).
  - **Player Overlays** — Hide end-screen cards, channel watermarks, and related videos.
  - **Hide Control Buttons** — Individual toggles to hide Channel, Description, Subscribe, Join, Like, Comments, Ask, Save, Shop, Thanks, Report, and Stats buttons.

- **Video**
  - **Playback & Quality**
    - **Default video quality** — Force a preferred resolution (Auto up to 4K 2160p).
    - **Video codec preference** — Choose Auto, Prefer VP9 (block AV1 lag), or Prefer H.264/AVC for older TVs.
    - **Disable HDR (Force SDR)** — Force SDR playback to avoid dark or washed-out HDR on some TVs.
    - **Default playback speed & Custom speed menu** — Force a default speed (`0.25x – 4x`) and unlock custom speeds inside the player.
    - **Seek step interval** — Double-tap Left/Right to skip by your chosen interval (`Default`, `5s`, `10s`, `15s`, `30s`) while holding Left/Right scrubs the timeline smoothly.
    - **Play in the background** — Keep audio playing after pressing Home or switching apps (works even on low-RAM Android TVs and Android 9/Amlogic).
  - **Audio, Titles & Captions**
    - **Original audio track** — Prefer the original audio instead of AI auto-dubbed tracks.
    - **Original title** — Show original video titles instead of auto-translated ones.
    - **Default caption language** — Automatically select your preferred subtitle language (including matching the video's own language).
    - **More auto-translate languages** — Expands YouTube TV's native Captions → Auto-translate menu to **65 languages** with instant selection sync and built-in translation fallback when YouTube rate-limits.

- **Shorts**
  - **Hide Shorts tab & Home shelf** — Remove Shorts from the sidebar and Home/Subscriptions feeds (off by default).
  - **Hide Shorts everywhere** — Hide Shorts across search results, channel pages, and related videos as well (off by default).
  - **Auto-scroll Shorts** — Automatically advance to the next Short when the current one finishes playing.
  - **Shorts Playback, Audio & Captions** — Independent quality, speed, original audio/title, and caption preferences for Shorts.

- **UI Tweaks**
  - **Hide topic tabs** — Hide or show individual topic tabs in the sidebar (Gaming, Music, News, Sports, Podcasts, Movies & TV).
  - **Auto-skip startup account picker** — Automatically signs into your last used profile on launch so you go straight to Home, while still letting you switch accounts manually anytime.

- **Appearance**
  - **Dark Gradient App Themes** — Choose from 5 built-in presets (**Default**, **Pure Black (AMOLED)**, **Midnight Blue**, **Deep Purple**, **Forest Dark**) or **Custom color** with a remote-friendly color picker (12 quick swatches + Hue, Saturation, and Intensity sliders with live preview).
  - **On-screen TV Clock** — Show a translucent top-right clock across menus and active player controls (automatically hides during fullscreen playback unless **Always show clock** is enabled), with **12-hour** and **24-hour** format options.

- **Return YouTube Dislike**
  - **Restore dislike counts** — Bring back dislike counts in the video details panel.

- **DeArrow**
  - **Replace titles & thumbnails** — Replace clickbait titles and thumbnails with community-submitted DeArrow entries (off by default), with optional title cleanup and indicator icons.

- **About**
  - **Language** — Switch the BirdyTV interface language (`Default (System)`, English, Español, Français, Русский, العربية).
  - **Fix YouTube links** — Guided 2-step flow to redirect `youtube.com` and `youtu.be` links to BirdyTV (opens Android 12+ Open-by-default settings directly, or triggers Android TV's native *"Open with → BirdyTV → Always"* picker).
  - **Version & Credits** — Displays the current BirdyTV version, YouTube TV version, and acknowledgments.

## 🎨 Custom Branding (Icon & TV Banner)

You can customize the app name, launcher icon, and Android TV banner directly in **Morphe Manager**:

1. Create a folder on your device (e.g., `Download/BirdyBranding`) and place your `.png` image(s) inside:
   - **`icon.png`** — Square app icon (recommended: `512×512` `.png`).
   - **`banner.png`** — 16:9 Android TV home-screen banner (recommended: `320×180` or `640×360` `.png`).
2. In **Morphe Manager**, select **YouTube for Android TV** → **Select patches** → tap the **⚙️ gear icon** next to **Custom branding**.
3. Pick your folder for **Custom app icon (PNG)** and/or **Custom TV banner (PNG)** — you can pick the same folder for both, or paste a direct `.png` file path or `https://...png` URL instead. Leave either field blank to keep BirdyTV's default artwork.
4. Save your options and tap **Patch**.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v2.8.0](https://github.com/BIRDY141/Birdy-Patches/releases/tag/v2.8.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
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
