<div align="center">

<img src="patches/src/main/resources/gboard/appicon/ic_gboardsamsung_dark.png" width="96" height="96" alt="Gboard ASR" />

# Gboard ASR

**Offline & Cloud Speech Recognition (GigaAM, TinyASR, ElevenLabs, Deepgram, Groq) + Offline YDIC Dictionary + All GboardSamsung Patches**

**English** · [Русский](README.ru.md)

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR?style=flat-square&label=release&color=00ACC1" alt="Latest release" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Support-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR** is a Morphe patch bundle for Gboard (`18.8.3`, `arm64-v8a`) that adds fast offline and cloud speech recognition, an external offline YDIC dictionary, and the full set of `GboardSamsung` patches in the style of Samsung One UI and Keys Cafe. No root required.

## Installation via Morphe Manager

Tap the button below to add **Gboard ASR** to **Morphe Manager** in one tap (toggle **Pre-release patches** on inside the source card for the `dev` beta channel):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Or add this patch source manually in **Morphe Manager** to patch your own Gboard APK:

```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

Precompiled `.mpp` patch bundles are attached to every [GitHub Release](https://github.com/ElectroUndead/Gboard-ASR/releases). No APKs are hosted or linked in this repository.

| Patch Mode | Package Name | Behavior |
| :--- | :--- | :--- |
| **Clone (with Package Rename)** | `gboardasr.com.google.android.inputmethod.latin` | Installs alongside stock Gboard as a separate **Gboard ASR** keyboard. |
| **Standalone (without Package Rename)** | `com.google.android.inputmethod.latin` | Patches the original package name (requires uninstalling stock Gboard first). |

### Modular Gboard ASR Patches (Added on Top of GboardSamsung)

All Gboard ASR patches are independent and version-agnostic, so you can combine them with GboardSamsung patches or apply them directly onto stock Gboard:
- **`GigaAM-Dev & Cloud Voice`**: offline and cloud speech recognition; includes the `offline_engines` option (`GigaAM + TinyASR`, `GigaAM only`, `TinyASR only`, or `Cloud only` with zero `.so` overhead).
- **`Voice Spacebar Trigger`**: right-edge spacebar push-to-talk and option to hide the header microphone.
- **`External YDIC Dictionary`**: offline `.ydic` suggestion strip and autocorrect (works independently of Voice).
- **`Per-app keyboard language`**: automatically switches to your chosen keyboard language per app.
- **`iOS Emoji`**: Apple Color Emoji rendering across emoji picker, popups, keys, and suggestions (toggleable in settings).
- **`iOS Keyboard Sounds`**: built-in iOS sound pack (works both with Samsung Custom Key Sounds and standalone on stock Gboard).
- **`Disable telemetry & federated learning`** and **`Remove promotional banners`**: turns off Gboard usage telemetry / federated learning and hides in-keyboard promos.
- **`Standalone Package Rename`** (off by default): clones stock Gboard without GboardSamsung patches.

---

## Voice Input, Dictionary & Add-ons

Configured in **Gboard ASR Settings -> Gboard ASR Patches** (only installed modules are shown):

### Offline Speech Recognition (No Internet Needed)
Models are downloaded on demand inside keyboard settings so the APK stays lightweight:
- **GigaAM Multilingual v2 (GGUF, 21 languages + auto-detect, automatic punctuation & capitalization):**
  - `Q4_K_M` (~445 MB): best everyday choice for most phones (fast, lower RAM usage).
  - `Q8_0` (~795 MB): maximum accuracy for devices with 12+ GB RAM.
  - Languages: auto-detect, `ru`, `en`, `kk`, `ky`, `uz`, `be`, `tg`, `tk`, `az`, `hy`, `ka`, `ba`, `tt`, `de`, `fr`, `es`, `it`, `nl`, `pl`, `pt`, `ro`.
- **GigaAM-Dev & GigaAM-Dev 10K (GGUF):** Russian offline models via `transcribe.cpp`.
- **TinyASR (~32 MB):** ultra-light offline engine with live streaming and 14 language packs (`en-ru-uk`, `uz`, `kk-ky`, `tr-az`, and more).
- **Shared folder `/sdcard/GigaAM`:** keep downloaded models across reinstalls and updates.

### Cloud ASR Providers (Bring Your Own API Keys)
- **ElevenLabs Scribe v2**, **Deepgram Nova-3**, and **Groq Whisper v3 Turbo**.
- Built-in connection ping test to verify all configured API keys.
- One-tap fallback to stock Google voice typing anytime.

### Dictation Controls & Utilities
- **Two dictation modes:** **On "Done"** (recommended for `Multilingual v2` and cloud providers, with quick copy, edit, and provider switch) and live **Streaming** (`-> Field` direct typing without duplicates or `-> Window` preview).
- **Microphone Sensitivity (`High` / `Auto` / `Low`):** adaptive speech gate with silence-safe software gain for quiet microphones without hallucinating on background noise.
- **Right-edge spacebar push-to-talk:** hold the right side of the spacebar to dictate; release to insert text.
- **Quick-access GigaAM tile:** tap for full settings, long-press for a quick mode/provider switcher.
- Hide stock microphone icon in the top bar, auto-copy every recognized phrase to clipboard, browse dictation history, and export/import all voice settings and API keys to JSON.
- Stock promotional banners and telemetry inside Gboard are removed.

### External Offline Dictionary (YDIC)
- Fast offline prefix and next-word suggestions plus spacebar autocorrect (tap Backspace to undo a correction) using `yandex_max_ru.ydic` (~52 MB).
- Optional toggle to hide stock Gboard suggestions while YDIC is active (keeps Gboard toolbar shortcuts intact).
- **Setup:** place `yandex_max_ru.ydic` into `/sdcard/GigaAM/` or `/sdcard/Download/` (auto-detected) or import it manually via **Gboard ASR Patches -> Add-ons & Dictionary -> Pick .ydic**.

---

## GboardSamsung Features (One UI & Keys Cafe)

Configured in **Gboard ASR Settings -> Patches**:

- **Keys Cafe Visual Effects & Sounds:** 8 keyboard background effects + 6 key color effects with custom HSV palettes (also works alongside Liquid Glass), built-in iOS keyboard sounds, custom `.zip` sound pack import, Delete hold sound/haptic repeat, and 6 smooth suggestion animations.
- **Samsung Spacebar Gestures & 2D Cursor:** 3 language-switch swipe modes, long-press 2D cursor in all directions with cursor control overlay (works cleanly inside Gboard Translate too), selected-text web search with browser picker, and toggleable `< Language >` chevrons.
- **Themes & Layout:** pure `#000000` AMOLED Black theme (including navigation bar) with Material You accents, Frosted Glass & Liquid Glass live blur with optional dense key grid, custom ZIP / Rboard theme import, key shape and panel corner radius controls, emoji size, split keyboard, top toolbar item count (3 to 8) with round chips, and swipe-down to dismiss.
- **Samsung-Style Clipboard:** keeps copied text as a single block instead of splitting links/phones/dates, 1-tap smooth clear with instant list refresh, floating Backspace in clipboard, and extended history limit.
- **Productivity Tools:** case-sensitive text shortcuts, WhatsApp Enter key (newline instead of send), 1-tap Autofill button (Bitwarden, Google, Samsung Pass), built-in calculator in the suggestion strip, long-press editing shortcuts, Incognito toggle, AI Writing Tools, grammar checker, Bluetooth mic support, full backup/restore, and 1-tap global patch reset.

---

## Building from Source

```powershell
# Build the unified Morphe patch bundle (.mpp)
.\gradlew.bat :patches:buildAndroid

# Run voice module unit tests
.\gradlew.bat :extensions:voice:test

# Patch, zipalign, and sign an APK locally
powershell -ExecutionPolicy Bypass -File .\scripts\build-apk.ps1
```

---

## Author & Support

Author of the GigaAM / Gboard ASR mod: **ElectroUndead**

- **GitHub Repository:** https://github.com/ElectroUndead/Gboard-ASR
- **GitHub Profile:** https://github.com/ElectroUndead
- **Boosty:** https://boosty.to/electroundead
- **4PDA Profile:** https://4pda.to/forum/index.php?showuser=1951052

## Credits & License

- Built on top of [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) and [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches).
- Offline speech models powered by [GigaAM](https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf), `transcribe.cpp`, and [TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR).
- Licensed under [GPL-3.0](LICENSE).
