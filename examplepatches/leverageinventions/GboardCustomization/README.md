# GboardTweaks

Standalone [Morphe](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2FMorpheApp%2Fmorphe-patcher) add-on patch bundle for **Gboard** (`com.google.android.inputmethod.latin`), designed to run alongside [GboardWu](https://github.com/jasonwu1994/Gboard-patches) without forking the upstream repository.

Inspired by classic jailbreak keyboard tweaks, **GboardTweaks** layers **KeyShortcut** (A–Z editing actions + 0–9 private snippets), **SwipeSelection** (continuous cursor and selection gestures), a native **Custom Settings** hub, and **Snippets & Scripts** theme overrides directly on top of Gboard and GboardWu.

## Installation (Morphe Manager)

1. Make sure **GboardWu** (`jasonwu1994/Gboard-patches`) is already added as a patch source in Morphe Manager.
2. Add this repository's bundle URL as an additional patch source in Morphe Manager:

```text
https://raw.githubusercontent.com/leverageinventions/GboardTweaks/main/patches-bundle.json
```

3. Select **Gboard** (`18.5.4+`), enable the GboardWu patches you use (including **Long-Press Editing Shortcuts** and **Snippets & Scripts**), and enable the patches you want from **GboardTweaks**.
4. Patch and install Gboard as usual.

## Included Patches

### 1. SwipeSelection

Modeled on the classic iOS keyboard tweak **SwipeSelection**, this patch hooks `SoftKeyboardView.dispatchTouchEvent` to provide continuous cursor movement and text selection across the entire Gboard typing surface (letter keys, Spacebar, Shift, and Delete).

### 1. KeyShortcut

Named in homage to the classic iOS keyboard tweak, **KeyShortcut** extends GboardWu's **Long-Press Editing Shortcuts** across all **26 Latin letter keys (A–Z)** and adds dynamic **0–9 number key snippets (`★₀`–`★₉`)** on the `?123` keyboard.

### 3. Custom Settings

Injects a native **Customization** entry directly onto the root screen of Gboard Settings (using Gboard's native `HeaderPreference` styling).

### 4. Snippets & Scripts Panel Custom Colors

Overrides the hardcoded ARGB color constants inside GboardWu's **Snippets & Scripts** floating panel (`GboardTopRowFloatingPanelRuntime$Palette.from`) during Morphe's `finalize` phase.

## Repository Structure

```text
.
├── .github/workflows/build-and-release.yml
├── extensions/extension/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/custom/gboard/extension/
│           ├── CustomSettingsHelper.java
│           ├── KeyShortcutHelper.java
│           └── SwipeSelectionHelper.java
├── gradle/libs.versions.toml
├── patches/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/custom/gboard/
│       ├── CustomSettingsPatch.kt
│       ├── KeyShortcutPatch.kt
│       ├── SnippetsPanelThemePatch.kt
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

- Built to extend [GboardWu](https://github.com/jasonwu1994/Gboard-patches) by `jasonwu1994`.
- Powered by [Morphe Patcher](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2FMorpheApp%2Fmorphe-patcher).
- Inspired by classic iOS keyboard tweaks **SwipeSelection** and **KeyShortcut**.
