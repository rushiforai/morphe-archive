<div align="center">

<img src=".github/assets/banner.svg" alt="LiquidMusic — Native Liquid Glass for Apple Music on Android" width="100%">

<br>

**English** · [Türkçe](README.tr.md)

<br>

**Clean, native Android Liquid Glass for Apple Music — packaged as [Morphe](https://morphe.software) patches.**<br>
Built from scratch using pure Android Framework APIs (`RuntimeShader`, `RenderEffect`, `RenderNode`, native `View`) with zero injected Compose runtime, zero external UI libraries, and zero telemetry.

<br>

[![Release](https://img.shields.io/github/v/release/EnesCevikdogan/LiquidMusic?style=for-the-badge&label=release&color=fa2d48)](https://github.com/EnesCevikdogan/LiquidMusic/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/EnesCevikdogan/LiquidMusic/release.yml?branch=main&style=for-the-badge&label=build)](https://github.com/EnesCevikdogan/LiquidMusic/actions/workflows/release.yml)
[![Morphe](https://img.shields.io/badge/Morphe-2.1.0-0a84ff?style=for-the-badge)](https://morphe.software)
[![Android](https://img.shields.io/badge/Android-12%2B-30d158?style=for-the-badge&logo=android&logoColor=white)](#android-compatibility)
[![License](https://img.shields.io/github/license/EnesCevikdogan/LiquidMusic?style=for-the-badge&color=8e8e93)](LICENSE)
[![Stars](https://img.shields.io/github/stars/EnesCevikdogan/LiquidMusic?style=for-the-badge&color=ffd60a)](https://github.com/EnesCevikdogan/LiquidMusic/stargazers)

<br>

<a href="https://morphe.software/add-source?github=EnesCevikdogan/LiquidMusic">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="52">
</a>

</div>

---

## Install

1. Tap **Add to Morphe** above, or manually add this repository URL in **Morphe Manager → Patch Sources**:
   ```text
   https://github.com/EnesCevikdogan/LiquidMusic
   ```
2. Download an **Apple Music** (`com.apple.android.music`) **APKM** bundle — built for **7.0.0-beta**, with newer **7.x** versions supported as experimental.
3. Select **Liquid Glass** (and optionally **Accent color** / **Liquid Glass icon**) in Morphe Manager and patch.
4. Uninstall the official Apple Music app (different signature) and install the patched APK.

> [!WARNING]
> Because Morphe re-signs the APK, Play Integrity checks during sign-in or subscription checkout may behave differently across devices. Test signing in and playback before deleting offline downloads from the official app.

---

## Included Patches

| Patch | Default | Description |
|---|:---:|---|
| **Liquid Glass** | Enabled | Replaces `BlurView` blur with real-time AGSL edge refraction, vibrancy, specular rim highlights, a draggable **Liquid Tab Bar**, and a live in-app settings dialog (long-press the tab bar). |
| **Accent color** | Optional | Replaces Apple Music's red accent (`key_color_dark`, `key_color_light`, `color_primary_disabled`) with a custom color separately for dark and light themes. |
| **Liquid Glass icon** | Optional | Replaces the launcher icon with a custom Liquid Glass adaptive icon and Android 13+ themed monochrome icon. |

---

## Why From Scratch?

- **Zero Compose injection:** Unlike patches that bundle a second Jetpack Compose runtime into Apple Music's R8-shrunk APK, `LiquidMusic` uses only standard Android SDK classes (`RenderNode`, `RenderEffect`, `RuntimeShader`, `View`, `Dialog`).
- **Safe fallback:** Every `BlurTarget` / `RenderNode` lookup is cached and null-safe. On unsupported Android versions or if an unexpected layout is encountered, the patch cleanly falls back to Apple Music's original blur.
- **Fully auditable & offline:** Small, readable Java/Kotlin codebase with no third-party binaries, no network permissions, and no tracking.

---

## Liquid Glass Options

All visual parameters can be configured at patch time in Morphe Manager **and** adjusted live inside Apple Music by **long-pressing the tab bar**:

| Option | Default | Description |
|---|---|---|
| `blurRadius` | `0` dp | Background blur behind the glass (`0` keeps it clear). |
| `refractionHeight` | `24` dp | Width of the refracted lens band along the edges (Android 13+). |
| `refractionAmount` | `24` dp | Inward lens displacement strength at the edges (Android 13+). |
| `saturation` | `150` % | Color vibrancy boost behind the glass (`100` = unchanged). |
| `tintOpacity` | `40` % | Opacity kept from Apple Music's translucent overlay. |
| `highlight` | `100` % | Specular rim reflection intensity. |
| `chromaticAberration` | `false` | Subtle RGB prism dispersion along refracted edges (Android 13+). |
| `applyToSearchBar` | `true` | Apply Liquid Glass to the floating search bar and tablet top bar. |
| `applyToSidebar` | `true` | Apply Liquid Glass to the tablet sidebar. |
| `liquidTabBar` | `true` | Draggable glass drop pill over the active tab with spring snap. |
| `tabLabels` | `true` | Show tab titles under icons in the liquid tab bar. |
| `hideNewTab` / `hideRadioTab` | `false` | Hide the *New* or *Radio* tabs from the liquid tab bar. |
| `startTab` | `home` | Initial tab opened on launch (`home`, `new`, `radio`, `library`, `search`). |
| `tabHaptics` | `true` | Light haptic tick when switching tabs. |

---

## Android Compatibility

| Android Version | Behavior |
|:---:|---|
| **Android 13+ (API 33+)** | Full effect: AGSL `RuntimeShader` refraction, chromatic aberration, vibrancy, specular rim, and liquid tab bar. |
| **Android 12 (API 31–32)** | `RenderEffect` vibrancy, optional blur, Canvas specular rim, and liquid tab bar (no AGSL refraction). |
| **Android 11 and below** | Inactive — falls back safely to Apple Music's original appearance. |

---

## Project Status

> [!NOTE]
> I no longer have an active Apple Music subscription, so active feature development and device testing are currently paused. The repository remains open-source under **GPL-3.0** — bug reports and Pull Requests from the community are welcome!

## Building Locally

Requires **JDK 21** and a GitHub Personal Access Token (`read:packages`) for Morphe's GitHub Packages registry:

```bash
export GITHUB_ACTOR=<your-github-username>
export GITHUB_TOKEN=<your-github-token>
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

The built `.mpp` bundle is output to `patches/build/libs/`.
