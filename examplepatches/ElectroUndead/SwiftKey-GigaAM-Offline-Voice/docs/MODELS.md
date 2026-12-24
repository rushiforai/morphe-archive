In source builds from 0.7.28, Ukrainian requires the optional **GigaAM Ukrainian** patch. The punctuation indicator reports model capabilities. It does not insert punctuation.

# Models

The patch contains the libraries of two local engines (`sherpa-onnx` and `transcribe.cpp`) that run three offline models. The weight files are downloaded separately from Hugging Face through the SwiftKey settings screen.

## GigaAM v4 (ONNX)

- [Model page](https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28)
- Engine: `sherpa-onnx`.
- Languages: Russian and English.
- Punctuation and capital letters included.
- Runs offline in full-context mode.
- Download size: about 247 MB.
- The app uses `encoder.int8.onnx`, `decoder.onnx`, `joiner.onnx` and `tokens.txt`.

This is a good choice for everyday messages, notes and casual speech.

## GigaAM-Dev (GGUF)

- [Model page](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF)
- Engine: `transcribe.cpp` / GGUF.
- Languages: Russian and English.
- Fine-tuned on technical vocabulary for developers and AI engineers.
- The app downloads `GigaAM-Dev-Q8_0.gguf`, about 255 MB.

This is a good choice for words like `commit`, `GitHub`, `Docker`, `API` and library names. The trade-off: on ambiguous everyday phrases it may sometimes prefer the technical spelling.

## GigaAM Ukrainian (ONNX CTC int8)

- [Repacked ONNX int8 model page](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8)
- Source checkpoint and authorship: [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr) (**MIT** license), fine-tuned on top of [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM) (Conformer CTC).
- Engine: `sherpa-onnx` (`OfflineNemoEncDecCtcModelConfig`).
- Language: Ukrainian only (a 38-character lowercase Ukrainian vocabulary).
- No punctuation or capital letters (a limitation of the source CTC model).
- Download size: about 225 MB (`model.int8.onnx` and `tokens.txt`).
- In GigaAM settings you can keep **"Auto-switch to Ukrainian by keyboard layout"** enabled: then switching the layout to "Українська" switches dictation to this model, and switching back to Russian or English returns to the main engine.

## A note on size

The APK contains the JNI libraries and the glue code. Model weights are not in the APK. If you need several models, download them separately in SwiftKey settings and switch between them there (or use RU/EN ↔ UK auto-switching by layout).
