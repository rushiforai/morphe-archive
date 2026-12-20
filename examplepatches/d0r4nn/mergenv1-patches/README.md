<div align="center">

<img src=".github/assets/mergenv1-banner.png" alt="MergenV1 UI Enhancer Banner" width="100%">

<br><br>

# MergenV1 Patches

**Modern UI & interaction enhancer for TikTok & TikTok You — 120Hz spring animations, gesture shortcuts, radial action menu, quick controls, Danmaku comments, and switchable visual themes** — *built for use with Morphe.*

[![Android 13+](https://img.shields.io/badge/Android-13%2B%20(API%2033%2B)-000000?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-000000?style=flat-square)](LICENSE)
[![Languages: EN / TR](https://img.shields.io/badge/UI%20Language-EN%20%2F%20TR%20Auto-000000?style=flat-square)](#-localization--zero-lock-access)
[![Compatible with Morphe](https://img.shields.io/badge/Compatible%20with-Morphe-000000?style=flat-square)](https://morphe.software)

<br>

<a href="https://morphe.software/add-source?github=d0r4nn/mergenv1-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="52">
</a>

<br><br>

Add manually in **Morphe Manager** / **Morphe Desktop**: `https://github.com/d0r4nn/mergenv1-patches`

</div>

---

## 📸 Visual Preview

| Feed · Kinetic Seekbar & Telemetry Ring | 6-Node Radial Action Menu | Swiss-Kinetic Welcome & `TT YOU` Shortcut |
| :---: | :---: | :---: |
| <img src=".github/assets/screenshots/feed-seekbar.jpg" width="240" alt="Feed with Kinetic Seekbar and Telemetry Ring"> | <img src=".github/assets/screenshots/radial-menu.jpg" width="240" alt="6-Node Radial Action Menu"> | <img src=".github/assets/screenshots/welcome-settings.jpg" width="240" alt="Swiss-Kinetic Welcome and TT YOU Shortcut"> |

---

## 🎯 Supported Apps — Stock TikTok & TikTok You

| Target App | Package Name | Status | Notes |
| --- | --- | --- | --- |
| **Stock TikTok** | `com.zhiliaoapp.musically` | ✅ Supported (`47.9.3` · `47.4.3`) | Dynamic player singleton fingerprint + version-safe view resolution |
| **TikTok You** | `com.zhiliaoapp.musically` | ✅ Supported (`v5.2 / 47.9.3` · `v5.0 / 47.4.3`) | Auto-detects TikTok You settings activity and surfaces a **`TT YOU`** shortcut next to **`MERGENV1`** |
| **TikTok (Asia)** | `com.ss.android.ugc.trill` | 🧪 Experimental | Compatible host bootstrap hook (Android 13+) |

> **Stacking on top of TikTok You:** Because MergenV1 injects cleanly via a single post-`super.onCreate()` hook inside `AwemeHostApplication` and isolates all runtime classes under `com.sarp.*`, you can patch **either a clean stock TikTok APK or an already-patched TikTok You APK** without class collisions or broken settings.

---

## ✨ What Changes Inside the App?

### 1. 120Hz Spring Animations 2.0 & Motion Profiles
- Driven by a centralized `Choreographer` spring solver (`MergenSpringEngine`) with live mid-flight interruption, velocity handoff, momentum projection, and boundary rubber-banding across sheets, drawers, and overlays.
- **3 Selectable Profiles in Settings:** `FLUID` (silky natural overshoot), `SNAPPY` (tight high-response feel), and `REDUCED` (accessible gentle fades, minimal motion).

### 2. Gestures, Radial Menu & Smart Overlays
| Action | Gesture / Trigger | Result |
| --- | --- | --- |
| **Quick Controls Sheet** | Swipe **UP** from bottom bar | Volume & brightness sliders, Clean Screen toggle, Auto-Scroll, instant theme flip |
| **Creator Peek Drawer** | Swipe **LEFT** from creator avatar | Right-docked creator stats (`Following / Followers / Likes / Videos`), Bio, Follow, Share, Sound, `@Copy`, Not Interested |
| **Radial Action Menu** | **Long-press** center of video | 6-node rotary dial (`Save`, `Share`, `Auto Scroll`, `Not Interested`, `Clean Screen`, `Speed · Menu`) with draggable `Full Menu` hub & haptic snap |
| **Kinetic Seekbar & Ring** | Above bar / Top-right corner | Responsive scrub slider + live player telemetry ring (auto-hides during comment sheets) |
| **Dynamic Notch Alerts** | Front camera punch-hole | Zero-footprint alerts that bloom directly from your calibrated camera position |
| **Danmaku Comments** | Top overlay lanes | Live scrolling video comments with `LOW / MID / HIGH` density & **1:1 reversible finger scrub** on vertical feed swipes |
| **MergenV1 Settings** | App Settings → `MERGENV1` pill | Animated Welcome onboarding on first tap + full live UI & motion customization panel |

### 3. Switchable Visual Themes (Instant Live Toggle)
- **Mergen Swiss-Kinetic Obsidian:** Clean zero-radius `0dp` high-contrast black-and-white panels, 1px hairline dividers, inverted CTAs, and crisp telemetry typography.
- **Kyant0 Liquid Glass:** Optional hardware AGSL `RuntimeShader` refractive bottom navigation bar, frosted overlays, and toggleable edge dispersion lens.

---

## 🌐 Cloud Sync, Preset Hub & Zero-Lock Access
- **Immediate Full Access:** No mandatory login gate — every Mergen visual, gesture, and animation feature works out of the box.
- **Mergen Studio (`mergen-core.web.app/studio`) & Cloud Sync:** Optional MergenCore sign-in backs up your theme, motion profile, camera notch offset, Danmaku density, and custom 6-slot radial menu layout across APK updates and re-patches.
- **6-Char Preset Hub:** Import any community UI layout via a 6-character code directly inside Settings (works even without logging in).
- **Smart Language Detection (`AUTO / EN / TR`):** Defaults to **English** globally, switches automatically to **Turkish** when the device/region/timezone is Turkey, and includes an instant in-app **`OTO / EN / TR`** override in Settings.

---

## 📱 Requirements
- **Android 13 (API 33) or higher** — required for hardware AGSL `RuntimeShader` & `RenderEffect` motion blur.
- **Morphe Manager** or **Morphe Desktop** (`v2.x+`).

---

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/d0r4nn/mergenv1-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.zhiliaoapp.musically" width="24" height="24" alt=""> [**TikTok**](PATCHES.md#tiktok-comzhiliaoappmusically) | 1 | `47.9.3`, `47.4.3` | [`com.zhiliaoapp.musically`](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically) |
| 2 | <img src=".github/assets/blank-app-icon.svg" width="24" height="24" alt=""> [**TikTok (Asia)**](PATCHES.md#tiktok-asia-comssandroidugctrill) | 1 | — | [`com.ss.android.ugc.trill`](https://play.google.com/store/apps/details?id=com.ss.android.ugc.trill) |
<!-- PATCHES_END -->

---

## 🛠️ Building locally

```bash
./gradlew :patches:buildAndroid
```

Compiled `.mpp` bundles are generated under `patches/build/libs/patches-*.mpp` and can be applied directly via [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or [Morphe Manager](https://github.com/MorpheApp/morphe-manager).

## 📜 License

MergenV1 Patches are licensed under the [GNU General Public License v3.0](LICENSE).
