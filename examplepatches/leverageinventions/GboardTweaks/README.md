# Gboard Tweaks

Standalone [Morphe](https://github.com/MorpheApp/morphe-patcher) patch bundle for **Gboard** (`com.google.android.inputmethod.latin`), designed to work standalone or alongside [GboardWu](https://github.com/jasonwu1994/Gboard-patches) without forking the upstream repository.

Inspired by classic jailbreak keyboard tweaks, **Gboard Tweaks** adds **SwipeSelection** (continuous cursor and selection gestures), **KeyShortcut** (A–Z editing actions + 0–9 private snippets), and **Favemoji** (pinned favorite emojis), with an auto-included native **Tweaks** settings screen inside Gboard Settings.

## Installation (Morphe Manager)

1. *(Optional)* Add **GboardWu** (`jasonwu1994/Gboard-patches`) as a patch source **only if** you plan to enable **KeyShortcut** (which requires GboardWu's **Long-Press Editing Shortcuts** patch). **SwipeSelection** and **Favemoji** work completely standalone on stock Gboard.
2. Add this repository's bundle URL as a patch source in Morphe Manager:

```text
https://raw.githubusercontent.com/leverageinventions/GboardTweaks/main/patches-bundle.json
```

3. Select **Gboard** (`18.5.4+`), enable the patches you want from **Gboard Tweaks** (plus **Long-Press Editing Shortcuts** from GboardWu only if you enable **KeyShortcut**).
4. Patch and install Gboard as usual.

## Included Patches

> **Note:** The native **Tweaks** settings page (`CustomSettingsPatch`) is automatically included whenever **KeyShortcut** or **Favemoji** is selected, and only shows settings for the patches you installed (plus JSON file backup/restore).

### 1. SwipeSelection

Modeled on the classic iOS keyboard tweak **SwipeSelection**, this patch hooks `SoftKeyboardView.dispatchTouchEvent` to provide continuous cursor movement and grapheme-accurate text selection across the Gboard typing surface (letter keys, Spacebar, Shift, Delete, and the Emoji panel, including tap-to-space on emoji category headers and empty grid slots).

### 2. KeyShortcut

Named in homage to the classic iOS keyboard tweak, **KeyShortcut** extends GboardWu's **Long-Press Editing Shortcuts** across all **26 Latin letter keys (A–Z)** and adds dynamic **0–9 number key snippets (`★₀`–`★₉`)** on the `?123` keyboard, plus optional **Hide Undo/Redo suggestions**, configured via **Gboard Settings → Tweaks**.

### 3. Favemoji

Pins your favorite emojis in Gboard's Recent Emojis tab in exact order, renames **Recent Emoji** to **Favorite Emoji** when active, supports custom emoji grid column counts, and optionally keeps **Emoji Kitchen** collapsed at the top of the emoji panel, configured via **Gboard Settings → Tweaks**.

## Repository Structure

```text
.
├── .github/workflows/build-and-release.yml
├── extensions/extension/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/custom/gboard/extension/
│           ├── CustomSettingsActivity.java
│           ├── CustomSettingsHelper.java
│           ├── FavemojiHelper.java
│           ├── KeyShortcutHelper.java
│           └── SwipeSelectionHelper.java
├── gradle/libs.versions.toml
├── patches/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/custom/gboard/
│       ├── CustomSettingsPatch.kt
│       ├── FavemojiPatch.kt
│       ├── KeyShortcutPatch.kt
│       └── SwipeSelectionPatch.kt
├── gradle.properties
├── patches-bundle.json
└── settings.gradle.kts
```

## Building & Automated Releases

This project builds with **JDK 21**, **Gradle 9.3.1**, and the `app.morphe.patches` Gradle plugin (`2.1.2` / `morphe-patcher` `2.6.0`).

Every push to `main` triggers `.github/workflows/build-and-release.yml`, which automatically:

1. Bumps the patch version in `gradle.properties`.
2. Compiles the Morphe extension (`.mpe`) and patch bundle (`.mpp`).
3. Generates commit-based release notes and publishes a GitHub Release.
4. Updates `patches-bundle.json` on `main` so Morphe Manager picks up the new version automatically.

## Credits

- Built to run standalone or alongside [GboardWu](https://github.com/jasonwu1994/Gboard-patches) by `jasonwu1994`.
- Powered by [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher).
- Inspired by classic iOS keyboard tweaks **SwipeSelection** and **KeyShortcut**.
