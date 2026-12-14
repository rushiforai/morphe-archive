# Gboard Tweaks

[![Latest Release](https://img.shields.io/github/v/release/leverageinventions/GboardTweaks?style=flat-square)](https://github.com/leverageinventions/GboardTweaks/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=flat-square)](https://github.com/leverageinventions/GboardTweaks/blob/main/LICENSE)
[![Gboard](https://img.shields.io/badge/Gboard-18.5.4%20|%2018.8.3-4788F4?style=flat-square)](https://github.com/leverageinventions/GboardTweaks)
[![Add to Morphe](https://img.shields.io/badge/Morphe-2.9.0%2B-00AFAE?style=flat-square)](https://morphe.software/add-source?github=leverageinventions/GboardTweaks)

Standalone [Morphe](https://github.com/MorpheApp/morphe-patcher) patch bundle for **Gboard** (`com.google.android.inputmethod.latin`), designed to work completely standalone on stock Gboard or alongside [GboardWu](https://github.com/jasonwu1994/Gboard-patches) without forking the upstream repository.

Inspired by classic jailbreak keyboard tweaks, **Gboard Tweaks** adds **SwipeSelection** (continuous cursor and selection gestures), **KeyShortcut** (standalone A–Z editing + 0–9 private snippets), and **Favemoji** (pinned favorite emojis), with an auto-included native **Tweaks** settings screen inside Gboard Settings.

## Installation (Morphe Manager)

1. Tap **[Add to Morphe](https://morphe.software/add-source?github=leverageinventions/GboardTweaks)** on your Android device, or manually add this repository's bundle URL as a patch source in Morphe Manager:

```
https://raw.githubusercontent.com/leverageinventions/GboardTweaks/main/patches-bundle.json
```

2. Select **Gboard** (`18.5.4` or `18.8.3`) and enable the patches you want from **Gboard Tweaks**. All three patches work completely standalone (if you also use **GboardWu**, leave GboardWu's **Long-Press Editing Shortcuts** disabled when using **KeyShortcut**).

3. Patch and install Gboard as usual.

## Included Patches

> **Note:** The native **Tweaks** settings page (`CustomSettingsPatch`) is automatically included whenever **KeyShortcut** or **Favemoji** is selected, and only shows settings for the patches you installed (plus JSON file backup/restore).

### 1. SwipeSelection

Modeled on the classic iOS keyboard tweak **SwipeSelection**, this patch hooks `SoftKeyboardView.dispatchTouchEvent` to provide continuous cursor movement and grapheme-accurate text selection across the Gboard typing surface (letter keys, Spacebar, Shift, Delete, and the Emoji panel, including tap-to-space on emoji category headers and empty grid slots).

### 2. KeyShortcut

Named in homage to the classic iOS keyboard tweak, **KeyShortcut** provides a standalone long-press editing suite across all **26 Latin letter keys (A–Z)** (including customizable Gemini AI actions), dynamic **0–9 number key snippets (`★₀`–`★₉`)** on the `?123` keyboard, and optional **Hide Undo/Redo suggestions**, configured via **Gboard Settings → Tweaks**.

### 3. Favemoji

Pins your favorite emojis in Gboard's Recent Emojis tab in exact order, renames **Recent Emoji** to **Favorite Emoji** when active, supports custom emoji grid column counts, and optionally keeps **Emoji Kitchen** collapsed at the top of the emoji panel, configured via **Gboard Settings → Tweaks**.

## Repository Structure

```
.
├── .github/workflows/build-patches.yml
├── extensions/extension/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/leverageinventions/gboardtweaks/extension/
│           ├── CustomSettingsActivity.java
│           ├── CustomSettingsHelper.java
│           ├── FavemojiHelper.java
│           ├── GeminiHelper.java
│           ├── KeyShortcutHelper.java
│           ├── KeyShortcutRuntime.java
│           └── SwipeSelectionHelper.java
├── gradle/libs.versions.toml
├── patches/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/leverageinventions/gboardtweaks/
│       ├── CustomSettingsPatch.kt
│       ├── FavemojiPatch.kt
│       ├── KeyShortcutPatch.kt
│       └── SwipeSelectionPatch.kt
├── .gitignore
├── LICENSE
├── README.md
├── gradle.properties
├── patches-bundle.json
└── settings.gradle.kts
```

## Building & Automated Releases

This project builds with **JDK 21**, **Gradle 9.3.1**, and the `app.morphe.patches` Gradle plugin (`2.1.2` / `morphe-patcher` `2.6.0`).

Running `.github/workflows/build-patches.yml` manually via GitHub Actions (`workflow_dispatch`) automatically:

1. Bumps the version in `gradle.properties` (none/patch/minor/major).

2. Compiles the Morphe extension (`.mpe`) and patch bundle (`.mpp`).

3. Generates release notes and publishes a GitHub Release.

4. Updates `patches-bundle.json` on `main` so Morphe Manager picks up the new version automatically.

## Credits

* Built to run standalone or alongside [GboardWu](https://github.com/jasonwu1994/Gboard-patches) by `jasonwu1994`.

* Powered by [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher).

* Inspired by classic iOS keyboard tweaks **SwipeSelection** and **KeyShortcut**.
