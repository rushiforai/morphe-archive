# Third-Party Notices & Data Provenance

All original source code in this repository (Python training/synthesis/evaluation pipeline, C++17/ARM NEON inference runtime, and Android JNI bridge) and the trained neural model weights (`sumire_glide_v1.sgm`, `model_fp32.safetensors`, `cvae_synthesizer.safetensors`) are licensed under the **Apache License 2.0**.

Upstream datasets and dictionaries referenced during training or language-model construction retain their own respective licenses:

## 1. Human Swipe Trajectories (Stage 1 & Trajectory Synthesizer)
- **Dataset**: `futo-org/swipe.futo.org` (https://huggingface.co/datasets/futo-org/swipe.futo.org)
- **License**: **MIT License**
- **Note**: Only the MIT-licensed swipe trajectory dataset was used for training. No FUTO Keyboard application code or non-standard-licensed FUTO model weights were used. Raw trajectories from `futo-org/swipe.futo.org` are not redistributed in this repository or in the companion Hugging Face dataset.

## 2. Japanese Vocabulary & Reading Language Model (`sumire_kana_v1.slm` & Synthetic Dataset)
- **Source**: `KazumaProject/kotlin-kana-kanji-converter` (https://github.com/KazumaProject/kotlin-kana-kanji-converter)
- **Code License**: MIT License
- **Dictionary Data Licenses**: Derived readings combine upstream dictionaries documented in `kotlin-kana-kanji-converter/LICENSE-DATA.md`, including:
  - **Mozc** (BSD-3-Clause; includes IPAdic / NAIST-jdic / ICOT / Okinawa dictionary notices)
  - **Wikipedia / NEologd / JMdict (EDRDG)** (CC BY-SA 4.0)
  - **NGSL 1.2** (CC BY-SA 4.0) and **CMUdict** (BSD-style notice)
- **Distribution**: Accordingly, the companion Hugging Face dataset and reading language model (`KazumaNaka/sumire-glide-ja-synth`) are distributed under **CC BY-SA 4.0** with full attribution preserved.
