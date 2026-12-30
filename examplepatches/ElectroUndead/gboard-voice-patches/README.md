<div align="center">

# Gboard ASR Standalone

**Independent modular Morphe patches for Gboard (no GboardSamsung fork): offline GigaAM GGUF & TinyASR, cloud ASR, external YDIC dictionary, per-app language, iOS Emoji & Sounds, and cleanup.**

**English** · [Русский](README.ru.md)

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR-Standalone/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR-Standalone?style=flat-square&label=release&color=00ACC1" alt="Latest release" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Support-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR-Standalone?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR-Standalone&amp;name=Gboard%20ASR%20Standalone"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR Standalone** is a clean, independent Morphe patch bundle (`arm64-v8a`) with zero `GboardSamsung` code bundled inside.

You can use it in three ways (no root required):

1. **Directly on stock Gboard** (`com.google.android.inputmethod.latin`, stable or Beta). Enable **Standalone Package Rename** if you want to install it side-by-side as a separate app (`gboardasr.com.google.android.inputmethod.latin`).
2. **Together with official [`vortexnode/GboardSamsung`](https://github.com/vortexnode/GboardSamsung) in one pass:** turn on **Expert Mode** in Morphe Manager and select patches from both sources at once.
3. **In a second pass over an already-patched `GboardSamsung` APK** (`gboardsamsung.com.google.android.inputmethod.latin`), without Expert Mode.

## Install via Morphe Manager

Tap the button below to add **Gboard ASR Standalone** to **Morphe Manager** in one tap:

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR-Standalone&amp;name=Gboard%20ASR%20Standalone"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Or add this repository URL manually in **Morphe Manager** (*Sources -> "+" -> Patch source URL*):

```text
https://github.com/ElectroUndead/Gboard-ASR-Standalone
```

### Beta / Pre-release Channel (`dev`)

No second link is needed. Open the **Gboard ASR Standalone** source card in Morphe Manager and toggle **Pre-release patches** on to switch from `main` (stable) to `dev` (beta features such as the live dictation panel editor).

## Included Patches (`9`)

Every patch is independent and can be toggled on or off in Morphe Manager:

| Patch | Default | What it does |
| :--- | :---: | :--- |
| **GigaAM-Dev & Cloud Voice** | On | Offline `GigaAM` GGUF (`GigaAM-Dev`, `Multilingual v2`), lightweight `TinyASR`, and cloud ASR (`ElevenLabs Scribe v2`, `Deepgram Nova-3`, `Groq Whisper v3 Turbo`) with streaming, dictation history, and JSON backup. Choose `offline_engines` (`all`, `gigaam`, `tinyasr`, `none`) in patch options to control APK size. |
| **Voice Spacebar Trigger** | On | Push-to-talk dictation from the right edge of the spacebar plus an option to hide the header microphone key. |
| **External YDIC Dictionary** | On | Offline `.ydic` suggestion strip with prefix/typo lookup, next-word suggestions, stock strip hiding, and spacebar autocorrect. |
| **Per-app keyboard language** | On | Remembers and automatically switches Gboard input language per installed app. |
| **iOS Emoji** | On | Bundles `AppleColorEmoji.ttf` and enables iOS emoji rendering across Gboard with a toggle in settings. |
| **iOS Keyboard Sounds** | On | Bundles the iOS sound pack (`key`, `back`, `function`). Runs standalone on stock Gboard and automatically extracts the `iOS` pack into `GboardSamsung` Custom Key Sounds when paired with `vortexnode/GboardSamsung`. |
| **Disable telemetry & federated learning** | On | Forces Gboard usage-statistics and federated-learning flags off at startup. |
| **Remove promotional banners** | On | Hides in-keyboard promotional banners. |
| **Standalone Package Rename** | Off | Version-independent package ID and app name override (`gboardasr.com.google.android.inputmethod.latin` / `Gboard ASR`) for installing side-by-side without `GboardSamsung`. Keep off when combining with `GboardSamsung`'s own Package Rename. |

All configurable modules appear inside Gboard Settings under **Gboard ASR Patches**.

## Build Locally

Requirements: JDK 17+, Android SDK, and `GITHUB_ACTOR` / `GITHUB_TOKEN` (for Morphe GitHub Packages).

```bash
./gradlew :extensions:voice:test :patches:test :patches:buildAndroid :patches:generatePatchesList
```

Compiled `.mpp` bundles are written to `patches/build/libs/gboard-asr-standalone-<version>.mpp`.

## Credits & License

- Built for use with **[Morphe Patcher / Morphe Manager](https://github.com/MorpheApp/morphe-patcher)** (see [NOTICE](NOTICE)).
- Offline speech engines powered by **[GigaAM-Dev-GGUF](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF)** (`transcribe.cpp` / `ggml`) and **TinyASR**.
- Designed for seamless standalone and Expert Mode compatibility with **[vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung)** (no `GboardSamsung` source code is included in this repository).
- Looking for the all-in-one bundle with `GboardSamsung` already integrated? See **[ElectroUndead/Gboard-ASR](https://github.com/ElectroUndead/Gboard-ASR)**.

Licensed under [GPL-3.0](LICENSE). Support development on [Boosty](https://boosty.to/electroundead).
