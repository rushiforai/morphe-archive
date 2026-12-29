# Voice Models & Engines

SwiftKey Reborn bundles three native offline engines (**`sherpa-onnx`**, **`transcribe.cpp`**, and **Telegram `TinyASR`**) plus optional **Cloud ASR APIs**. Model weight files are **not** bundled inside the APK — download only what you need right from **SwiftKey Settings → Mod settings → GigaAM voice input**.

## Telegram TinyASR (~32 MB)

- Engine: native **TinyASR** with Silero VAD and built-in punctuation.
- Languages: 75 languages via compact multilingual packs (e.g. `en-ru-uk`).
- Download size: **~32–33 MB** directly inside voice settings.
- Runs in ultra-fast real-time streaming mode with minimal RAM/CPU usage.

Best choice if you want instant offline dictation with a tiny footprint or need languages beyond Russian/English.

## GigaAM v4 (ONNX)

- [Model page](https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28)
- Engine: `sherpa-onnx`.
- Languages: Russian and English.
- Automatic punctuation and capital letters included.
- Download size: **~247 MB** (`encoder.int8.onnx`, `decoder.onnx`, `joiner.onnx`, `tokens.txt`).

Best choice for high-accuracy everyday Russian and English messages, notes, and casual speech.

## GigaAM-Dev (GGUF)

- [Model page](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF)
- Engine: `transcribe.cpp` / GGUF.
- Languages: Russian and English.
- Fine-tuned on technical vocabulary (`commit`, `GitHub`, `Docker`, `API`, library names).
- Download size: **~255 MB** (`GigaAM-Dev-Q8_0.gguf`).

Best choice for developers and technical mixed RU + EN speech.

## GigaAM Ukrainian (ONNX CTC int8)

- Requires the optional **GigaAM Ukrainian** patch in Morphe Manager (not bundled in prebuilt APKs by default).
- [Repacked ONNX int8 model page](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8) (based on [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr), MIT license, and [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM)).
- Engine: `sherpa-onnx` (`OfflineNemoEncDecCtcModelConfig`).
- Language: Ukrainian only (lowercase, no punctuation — limitation of the source CTC checkpoint).
- Download size: **~225 MB** (`model.int8.onnx`, `tokens.txt`).
- Supports automatic RU/EN ↔ UK switching by active keyboard layout.

## Cloud ASR APIs & `✨ AI` cleanup

- Supported providers: **Deepgram Nova-3**, **Groq Whisper v3 Turbo**, and **ElevenLabs Scribe v2**.
- Configure keys in **Voice settings → API keys** and test connectivity with the built-in **Ping** button.
- A Groq API key also unlocks the 1-tap **`✨ AI`** button inside the built-in dictation panel to clean up and polish dictated or selected text.

## Shared `Download/GigaAM` folder

Enable **Shared models folder (`Download/GigaAM`)** in voice settings to keep downloaded weights outside private app storage. Models survive reinstalls and are shared across standard, clone, and beta builds, with 1-tap migration and cleanup buttons.
