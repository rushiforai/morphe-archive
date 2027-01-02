# Attribution and licensing

Rambler Bangla v47.4.0 is a unified **GNU GPL v3.0** Morphe 2.6 patch suite for Gboard 18.5.4+.
It builds on, integrates, modifies, and explicitly credits the following open-source projects
in full compliance with their respective source licenses (GNU GPL v3.0 Sections 5a/5b/7c, Apache-2.0,
MIT, MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD):

## Core Upstream Patch Suites

- **Gboard Patches / GboardWu** by Jason Wu (`@jasonwu1994`) —
  https://github.com/jasonwu1994/Gboard-patches — **GNU GPL v3.0**
  (upgraded from v4.6.0 `ac288df` through v4.7.0 + v5.0 Emoji Kitchen Browse, 2026-12-07; modified 2026-11-27 to 2026-12-19 by `muhib-karim` for Rambler Bangla `v30.0.0`–`v44.4.14`: Second Toolbar Row + Material 3 sliders, Snippets & Scripts QuickJS-NG v0.18.0 floating panel, Hide Long-Press Accents, Custom Clipboard Columns 1–10, `GboardUnlockRestart`, Emoji Kitchen Browse (`*`), upgraded `Patches` settings with live status badges, named subsections & 1-tap App Updates, flagship Pixel/S25 Language Model defaults enabled out-of-the-box, Rambler battery/rotation fixes, Day/Night & Per-App Custom Themes + Separate Day-mode Frosted Glass transparency, full 1:1 SwiftKey Mode suite with Spacebar commit, Backspace undo & auto-cap I, SBG availability caching, Calculator 2.0, and 3-way Voice Typing selector + Offline Voice Studio wiring).
  All 49 Gboard keyboard, clipboard, theme, Frosted Glass, Web Clipboard, LAN FTP,
  Calculator, Advanced Voice Typing, OCR, Backup & Restore, Toolbar Editing, Second Toolbar Row,
  Snippets & Scripts, Hide Long-Press Accents, Package Rename, and Signature Bypass patches, along
  with the target-binding compiler and extension framework.
- **Gboard Rambler Enhancements** by `@abotmaker` —
  https://github.com/abotmaker/gboard-rambler-enhancements — **GNU GPL v3.0**
  (upgraded from v1.3.8 `e1e7406` through v1.3.9–v2.0.0-dev.2, 2026-12-07; modified 2026-11-27 to 2026-12-19 by `muhib-karim` for Rambler Bangla `v30.0.0`–`v44.4.14`: Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb with live keyboard theme sync, mini backspace chip, live EN/Bangla voice commands, GTA 5 radial wheel & animated perimeter waveform border, 5 procedural 44.1 kHz Dictation Sounds + Cancel/Error haptics, Strict Name & Word Guard, Dual-Stream Phonetic Arbitration, Per-Language Custom Instructions with Bangla presets, bidirectional Remember Corrected Words + `MUSE_STATS` `USER_ADDED` sync, unified lazy `RamblerWaveformEngine` with 9 new zero-alloc waveform styles + 280 ms Commit Sweep & pinned preview, lossless DEX table compression, `RBLM v5` + `RBLR v2` + true Viterbi `RBPN v2` + leak-free `RBCS v2` in 14.43 MB flat primitive arrays, Live Hub Settings Search, Live Dictation Playground, Personalized Strip 2.0, strict 1:1 SwiftKey Shift/Caps Lock cycling + Spacebar center commit, Backspace suggestion undo & Keyboard `hasState` bridge, Fix & Learn 2.0, Insights 2.0, Direct-Boot CE-only & ReDoS hardening, atomic two-phase clipboard reorder, single-flight SHA-256 OTA, and Unified Offline Voice Mode + Universal Dictation Translation Mode powered by isolated `:offline_voice` `sherpa-onnx` + ONNX Runtime INT8 NMT).
  All 7 Rambler power-user patches (Hex Waveform Animation, Custom Instructions & Per-App
  Rules, Personal Dictionary `MUSE_STATS`, Contact Names Sync, Cursor-Aware & Append-Only
  Editing, App Context, and Rambler Productivity Tools including Smart Search Bars, Spacebar
  Long-Press Rambler, Dictation Haptics, Auto-Learn From Fixes, Toolbar button, Fix & Learn,
  On-Device Dictation Stats, Voice Send/Search, Snippets, Find & Replace, Dictation History,
  Auto Parallel Retry, and JSON Backup/Restore) and the dynamic bytecode resolver.
- **`nl-morphe-patches` (Dutch App Patches)** by `@johninnld` —
  https://gitlab.com/johninnld/nl-morphe-patches (docs: https://nl-morphe-patches-ed90fa.gitlab.io/apps/gboard/) — **GNU GPL v3.0**
  (snapshot `f5607c15`, 2026-11-26; adapted for Gboard 18.5.4 on 2026-11-27 by `muhib-karim`).
  AMOLED Dark Keyboard (`#000000` Material 3 dark palette override), Rambler Toolbar & Revert
  Extras (`enable_rambler_al_toolbar_overflow_menu`, `rambler_preserve_rewritten_text_on_revert`,
  `enable_system_clipboard_direct_paste_for_quick_paste`), unconditional Rambler cloud flag
  activation pattern (`GboardRamblerCloudRuntime`), native `OVERRIDE`-layer Hidden Flags
  architecture, and original inspiration for Rambler Custom Instructions, `MUSE_STATS` Personal
  Dictionary, Contact Names syncing, Cursor-Aware Editing, and App Context.
- **PixelBoard** by Akshay Kadam (`@Akshayykadam`) —
  https://github.com/Akshayykadam/PixelBoard — **GNU GPL v3.0**
  (modified 2026-09 to 2026-12-07 by `muhib-karim`, incorporating v1.4.0 features ported with dynamic 18.5.4 target resolution).
  Original extension-carrier architecture, runtime-ABI conventions, early 18.3.1 Rambler
  foundation, and `v40.0.0` dynamic Gboard 18.5.4 ports (`Unlimited Undo History`,
  `Unlimited Translate` with UTF-8/Bangla chunking, `Inline Spell Checker Chips`,
  `TalkBack Features Menu Fix`, `Google Sans Flex`, and `Frequent Emojis Restored`).

## Embedded & Compatible Open-Source Components

- **Hex by Anomaly** by Christopher Langton —
  https://github.com/anomalyco/hex — **MIT License**.
  Hex Dot Scope, Hex Android Wave, Processing (`Flow`, `Pulse`, `Sweep`) waveform animations,
  in-IME Offline Voice Bar & Inline Menu UX, deterministic spoken cleanup (`HexSpokenCleanup`,
  `HexSpokenText` 5 styles/lists/numbers/punctuation/case), `.hexwords` vocabulary/replacements
  import/export, and 2-strike learned fixes ported/extended in Java. Full MIT notice in [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
- **Humming Keyboard** by `muhib-karim` —
  https://github.com/muhib-karim/humming-keyboard — **Apache License 2.0**.
  Streaming Silero-VAD pause chunking architecture, voice edit commands, and low-latency local
  dictation design integrated into Rambler Offline Voice Mode.
- **Shobdo** by `muhib-karim` —
  https://github.com/muhib-karim/shobdo — **Apache License 2.0**.
  Bangladeshi Bengali ASR & punctuation post-processing integration architecture.
- **sherpa-onnx & Silero VAD** (`k2-fsa/sherpa-onnx` **Apache License 2.0**; `snakers4/silero-vad` **MIT License**) —
  pinned `v1.13.8` native on-device speech & Silero VAD runtime integrated into Offline Voice Mode.
- **ONNX Runtime** (`microsoft/onnxruntime` **MIT License**) —
  C-API runtime (`libonnxruntime.so` v1.28.2 / `ORT_API_VERSION = 26`) powering `sherpa-onnx`, Shobdo Ear,
  Shobdo Sense, and offline INT8 NMT models via our custom C11 JNI shim (`librambler_shobdo_ort.so`).
- **llama.cpp** (`ggml-org/llama.cpp`, `b13510`, **MIT License**) —
  https://github.com/ggml-org/llama.cpp — on-device LLM inference runtime (`libhexllm.so`) bundled as a
  16 KiB-aligned `.so.gz` payload for optional local Bangla rewrite/summarize/smart-reply inference inside
  `:offline_voice`. Full MIT notice in [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
- **Qwen3 GGUF (`unsloth/Qwen3-0.6B-GGUF`, `unsloth/Qwen3-1.7B-GGUF`)** — **Apache License 2.0** —
  optional user-downloaded quantized GGUF model packs verified by pinned revision and SHA-256 checksum
  (`unsloth/Qwen3-0.6B-GGUF` rev `50968a4468ef4233ed78cd7c3de230dd1d61a56b`, SHA-256
  `ac2d97712095a58e31573f62f466a3f9d93990898b0ec79d7c974c1780d524a`; `unsloth/Qwen3-1.7B-GGUF` rev
  `d7f544eead698dbd1f15126ef60b45a1e1933222`, SHA-256
  `b139949c5bd74937ad8ed8c8cf3d9ffb1e99c866c823204dc42c0d91fa181897`; never bundled in this repository or APK).
- **Itadaki `jbzip2`** (`org.itadaki:bzip2:0.9.1` **MIT License**) —
  pure-Java BZip2 decompressor for streaming `.tar.bz2` sherpa-onnx model pack installation.
- **NVIDIA Parakeet, Alibaba SenseVoice & OpenAI Whisper** (`CC-BY-4.0` / `Apache-2.0` / `MIT`) —
  user-initiated downloadable on-device speech model weights verified by SHA-256 checksum.
- **Bangla Zipformer2 ONNX** (`SayedShaun/bangla-zipformer-onnx`, pinned `d3698b7410692c27d99592235fca2bfa824d0940` —
  **CC BY-SA 4.0**) — https://huggingface.co/SayedShaun/bangla-zipformer-onnx — optional user-downloaded
  INT8 non-streaming icefall/k2 Zipformer2 Bangla ASR pack verified by SHA-256 checksum (not bundled in this
  repository or APK; trained on IndicVoices, OpenSLR-53, OpenSLR-37, Vaani, Kathbath, Common Voice,
  Shrutilipi, and FLEURS).
- **Telegram TinyASR** (`dkaraush/tinyasr`, commit `c2e03f26442ab2e4b9e14c3919a85eede2f86d84`, and
  `TelegramMessenger/TinyASR`, rev `0b8ad96c026b90e3d47e20fa2b3d7b0c87a68239` — **Apache License 2.0**) —
  https://github.com/dkaraush/tinyasr & https://huggingface.co/TelegramMessenger/TinyASR —
  recommended lightweight offline speech engine (`libtinyasr_jni.so`, statically linked pure-Rust INT4 runtime)
  plus user-downloaded `models/bn.tzf.gz` (34.2 MiB Bangla + English Mix pack, SHA-256
  `acf676cdf33b97072f83224a5af7af105f1a4d86d7e448b6a4afc5d387cba791`) and `models/silero_vad.onnx.gz`
  (1.9 MiB Silero VAD v5/v6, SHA-256 `4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13`).
  Never bundled in git or APK; verified by pinned revision and SHA-256 on user download.
- **Helsinki-NLP OPUS-MT & `shhossain/opus-mt-en-to-bn`** (`Helsinki-NLP/opus-mt-bn-en`,
  `Helsinki-NLP/opus-mt-mul-en`, `Helsinki-NLP/opus-mt-en-mul`, `shhossain/opus-mt-en-to-bn` —
  **Apache License 2.0**) — user-initiated downloadable INT8 ONNX offline translation packs verified
  by SHA-256 checksum in `Offline Voice Studio`.
- **QuickJS / QuickJS-NG** (Fabrice Bellard, Charlie Gordon, QuickJS-NG contributors) —
  https://github.com/quickjs-ng/quickjs — **MIT License**.
  Native JavaScript engine (`libgboardpatches_quickjs.so`, QuickJS-NG v0.18.0) used by `Snippets & Scripts`
  (inherited from `jasonwu1994/Gboard-patches`). Full MIT notice in [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
- **LSPosed AndroidHiddenApiBypass** (`org.lsposed.hiddenapibypass:hiddenapibypass:4.3`, LSPosed contributors) —
  https://github.com/LSPosed/AndroidHiddenApiBypass — **Apache License 2.0**.
  Embedded in `gboard-patches.rve` for Android hidden-API reflection access in `Frosted Glass` (`GboardFrostedGlassRuntime`,
  inherited from `jasonwu1994/Gboard-patches`). Apache-2.0 notice in [`NOTICE`](NOTICE) and [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
- **Google Gson** (`com.google.code.gson:gson:2.14.0`, Google LLC) —
  https://github.com/google/gson — **Apache License 2.0**.
  Bundled in `patches/` (`patches-<version>.mpp`, target-binding compiler, and patch metadata generator) for JSON parsing
  and serialization. Apache-2.0 notice in [`NOTICE`](NOTICE) and [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
- **Morphe** (`MorpheApp/morphe-patcher`, `MorpheApp/morphe-cli`) —
  https://morphe.software — **GNU GPL v3.0** (with Section 7c Project Name Restriction,
  see [`NOTICE`](NOTICE)).
- **Rboard Theme Repository** (`GboardThemesV3/Themes`) — community keyboard themes supported
  by the `Custom Theme` patch.
- **smali / baksmali** (JesusFreke) — **BSD License** (fetched at build time, not vendored).

## Rambler Bangla Linguistic Data

- **Avro Keyboard phonetic dictionary** (`OthmanAhmad/Avro Keyboard`,
  **Mozilla Public License 2.0**) — the romanized-Bangla to Bengali Unicode spelling pairs
  underlying the V29 Tier-1 normalization table (`2,264` pairs, losslessly GZIP+Base64 compressed
  into `CompactUtf8Map` in `GboardRamblerTier1.java`). MPL 2.0 text: https://mozilla.org/MPL/2.0/
- **CMU Pronouncing Dictionary** (Carnegie Mellon University, **BSD-style license**) —
  pronunciations used by `data/loanspell/gen_java.py` to generate the V29.3+ English-to-Bangla
  loanword table (`data/loanspell/loan-table.tsv` and `GboardRamblerLoanTable.java`).
  Full notice: [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt).
- **OpenBangla Keyboard Dictionary, Avro Phonetic Rules & Fixed Layouts** (`OpenBangla/OpenBangla-Keyboard`, **GNU GPL v3.0**) —
  https://github.com/OpenBangla/OpenBangla-Keyboard — 159,384 authoritative Bengali words used
  by `scripts/build_bangla_lexicon.py` to build `GboardRamblerBanglaLexiconData.java`, plus
  `avrophonetic.json` and `autocorrect.json` compiled by `scripts/build_avro_data.py` into
  `avro_phonetic.bin.gz` and `avro_autocorrect.bin.gz`, `Probhat.json` / `National_Jatiya.json`
  fixed keymaps, and fixed-layout typing transform design (`riti/src/fixed/method.rs`).
- **`m17n-db` `bn-unijoy.mim`** (M17N / GNU Savannah, **GNU LGPL v2.1+**) —
  classic UniJoy layout reference used for the optional `Jatiya (2018)` (`bengali_jatiya_2018`) layout.
- **LibreOffice `bn_BD` Hunspell Dictionary** (`LibreOffice/dictionaries`, **GNU GPL v2.0+ / LGPL / MPL**) —
  https://github.com/LibreOffice/dictionaries/tree/master/bn_BD — 79,224 Bangladesh Bangla Academy
  root entries combined into the `150,887`-word offline valid Bengali lexicon (including `60,458` productive
  nominal & Bangladeshi colloquial verbal inflections from `90,429` stems, plus `31,853` spoken frequency entries).
- **HermitDave FrequencyWords (`bn_full.txt`, `en_50k.txt`)** (`hermitdave/FrequencyWords`, **MIT / CC-BY-SA**) —
  https://github.com/hermitdave/FrequencyWords — OpenSubtitles spoken Bengali & English frequency rankings
  used to rank phonetic-skeleton spell-correction candidates (`v31.9.0+`) and top-25k loanwords (`v32.2.0`).
- **AI4Bharat Aksharantar (`ben`)** (`ai4bharat/Aksharantar`, **CC-BY-4.0**) —
  https://huggingface.co/datasets/ai4bharat/Aksharantar — human-verified Roman-to-Bengali transliteration
  pairs compiled by `scripts/build_bangla_loan_and_phonetic.py` into `GboardRamblerLoanTableData.java`
  (20,607 CMUdict-consonant-verified English→Bengali loanwords) and
  `GboardRamblerBanglishData.java` (25,074 Shift-free Banglish entries validated against
  OpenBangla + `bn_BD`).
- **OPUS OpenSubtitles (`v2018` & `v2024` EN & BN corpora)** (`OPUS`, **open-subtitles corpus**) —
  https://opus.nlpl.eu/OpenSubtitles.php — conversational Bengali (`bn`) dialogue frequencies compiled
  offline with Leipzig Corpora Collection and OpenSLR-53 by `scripts/build_bangla_context_lm.py` into
  `GboardRamblerBanglaLMData.java` (`RBLM v5`: `32,768` lexicon-validated words,
  `160,000` bigrams, `64,000` skip-bigrams, `112,640` high-gain trigrams, `1,809` compound merges, and
  `116` BanglaBERT-calibrated zero-FP confusable edges; `~1.07 MB` gzip) and
  `GboardRamblerPunctuationData.java` (`RBPN v2` true 4-state PyTorch Viterbi CRF, `79.4 KB` gzip);
  conversational English (`en`) samples (`opensub_v2018_en_sample`) used offline during build-time
  training of `GboardRamblerCodeSwitchData.java` (`RBCS v2` leak-free Pure-Java Viterbi CRF, `13.5 KB` gzip).
- **Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`)** (Leipzig University, **CC-BY-4.0**) —
  https://wortschatz.uni-leipzig.de/en/download/Bengali — standard Bengali encyclopedia and news prose
  compiled offline into `GboardRamblerBanglaLMData.java` (`RBLM v5`) and
  `GboardRamblerPunctuationData.java` (`RBPN v2`).
- **OpenSLR-53 (Large Bengali ASR Training Data)** (Google / Kjartansson et al., **CC-BY-SA-4.0**) —
  https://www.openslr.org/53/ — clean Bangladeshi spoken Bengali transcripts blended offline with
  OpenSubtitles and Leipzig corpora by `scripts/build_bangla_context_lm.py` into the
  `RBLM v5` `GboardRamblerBanglaLMData.java` (`32,768` lexicon-validated words, `160,000` context bigrams,
  `64,000` distance-2 skip-bigrams, `112,640` trigrams, `1,809` compound merges, and `116`
  BanglaBERT-calibrated zero-FP confusable edges; `~1.07 MB` gzip).
- **`csebuetnlp/banglabert_generator`** (CSE BUET NLP, **Apache License 2.0**) —
  https://huggingface.co/csebuetnlp/banglabert_generator — used **strictly offline during build-time MLM
  calibration** (`scripts/build_bangla_context_lm.py`) to validate the `116` zero-FP confusable edges in
  `RBLM v5` (`v39.0.0`–`v40.0.0`). **Zero pretrained neural weights, tokenizers, or native binary blobs are shipped
  in the APK or committed to this repository.**

## Licensing & Non-Affiliation

This repository is licensed under the **GNU General Public License v3.0** (see [`LICENSE`](LICENSE)),
with full third-party notices and GPL v3.0 Section 5(a)/7(c) notices preserved in
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), and
[`docs/LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md).

Rambler Bangla is an independent open-source project and is **not affiliated with Google LLC**
nor with the **Morphe** project. No Google Gboard APKs, DEX dumps, smali dumps of Google
classes, model files, or signing keys are committed to this repository.
