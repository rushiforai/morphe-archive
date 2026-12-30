# Installing on a phone

## What you need

- An Android phone with an **arm64-v8a** CPU;
- Microsoft SwiftKey **9.13.21.4** (`main` branch, `v0.8.0`) or **Microsoft SwiftKey Beta 9.13.22.5** (`beta` branch);
- Morphe Manager (if patching yourself);
- ~40 MB of free space for **TinyASR** or ~250–500 MB for **GigaAM v4 / GigaAM-Dev**.

## Step 1. Add the source in Morphe Manager

Tap the button below to add **SwiftKey Reborn** in one tap (toggle **Pre-release patches** on inside the source card to switch between stable `main` and beta `dev`):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/SwiftKey-GigaAM-Offline-Voice&amp;name=SwiftKey%20Reborn"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Or open **Sources → Add → Remote source** in Morphe Manager and paste the URL you need (you can connect both sources at once):

- **Release `9.13.21.4` (`com.touchtype.swiftkey`):**
  ```text
  https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json
  ```
- **Beta `9.13.22.5` (`com.touchtype.swiftkey.beta`):**
  ```text
  https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/beta/patches-bundle.json
  ```

## Step 2. Patch SwiftKey

1. Pick the original standalone APK (`SwiftKey 9.13.21.4` or `SwiftKey Beta 9.13.22.5`; `.apkm` bundles from APKMirror must be merged first with AntiSplit-M or APKEditor so the Russian/other locales are included).
2. Enable **Offline GigaAM v4 voice input** and any optional patches you want from the **27 public patches** in `swiftkey-reborn-patches-0.8.0.mpp`.
3. Run patching and install the resulting APK.

If official SwiftKey is already installed, Android asks you to uninstall it before installing a build signed with a different key. Sync your SwiftKey data first, or enable **Install alongside the original** to build a clone.

## Ready-made APKs without Morphe

Ready-made slim builds (**~102 MB**, `arm64-v8a` only, standard `com.touchtype.swiftkey` & clone `com.touchtype.swiftkey.modded`, plus `.mpp` files) are on Yandex Disk: https://yadi.sk/d/JdJRbO2WQrChTQ

- The stock 153 MB Microsoft Whisper model is stripped automatically, `armeabi-v7a` is removed, and native libraries are compressed (`extractNativeLibs="true"`), while `resources.arsc` and `res/raw/fx_*` remain stored uncompressed so **Sound & vibration** works cleanly.
- Optional heavy/niche patches (**iOS emoji**, **iOS key sounds**, **GigaAM Ukrainian**) are excluded from prebuilt APKs to keep them light and remain available in `.mpp` via Morphe Manager.
- **Standard (`com.touchtype.swiftkey`):** signed with our own key — uninstall the Play Store version once; future updates install cleanly on top while keeping your data and models.
- **Clone (`com.touchtype.swiftkey.modded`):** installs alongside the official SwiftKey. Microsoft account sign-in does not work on the clone by design (Microsoft's server rejects unregistered package `redirect_uri`).

## Step 3. Set up voice input

Open **SwiftKey Settings → Mod settings → GigaAM voice input (ONNX / GGUF)**:

1. Choose your engine:
   - **TinyASR (Telegram, ~32 MB)** — ultra-fast lightweight offline streaming (75 languages, packs like `en-ru-uk`);
   - **GigaAM v4 (ONNX, ~247 MB)** — high-accuracy everyday Russian & English with punctuation;
   - **GigaAM-Dev (GGUF, ~255 MB)** — technical terms & mixed RU + EN speech;
   - **Cloud APIs** (**Deepgram Nova-3**, **Groq Whisper v3 Turbo**, **ElevenLabs Scribe v2**) — enter your API key in **API keys** and verify with **Ping** (Groq also powers the 1-tap **`✨ AI`** text cleanup button inside the dictation panel).
2. Optionally enable **Shared models folder (`Download/GigaAM`)** so downloaded models survive reinstalls and can be shared between standard and clone builds.
3. Tap the download button for your chosen offline model and select it at the top of the screen.

## Step 4. Dictation panel & modes

- **Built-in dictation panel** (enabled by default): opens right inside the keyboard with live waveform, timer, Pause (flushes buffered speech), inline engine picker, `✨ AI` cleanup, Select / Copy / Clear / Newline, and Delete last word.
- **Streaming:** text appears as you speak; choose **Only when tapped (long dictation)** or auto-stop after 3 / 5 seconds of silence.
- **After stopping:** speak with pauses, then tap to transcribe and insert.
- **Hold to dictate** or **Right-side spacebar hold:** hold, speak, release.

If no offline model is downloaded yet, SwiftKey temporarily falls back to its built-in voice input.

## English dictation

Add English to SwiftKey's languages, then switch the language on the dictation panel (or select the desired pack/language for TinyASR). GigaAM v4 ONNX handles bilingual RU/EN speech automatically.
