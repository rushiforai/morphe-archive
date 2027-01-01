# Third-Party Notices & Credits

This repository is licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)).
It combines, modifies, and explicitly credits the following open-source projects in full
compliance with their respective licenses (GNU GPL v3.0 Sections 5(a)/5(b)/7(c), Apache-2.0,
MIT, MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD). Modification notices with source commit
snapshots and dates are also preserved in [`NOTICE`](NOTICE).

---

## 1. Gboard Patches / GboardWu (`jasonwu1994/Gboard-patches`)

Provides the 49 Gboard keyboard, clipboard, theme, Frosted Glass, Web Clipboard, LAN FTP,
Calculator, Advanced Voice Typing, OCR, Backup & Restore, Second Toolbar Row, Snippets & Scripts,
Hide Long-Press Accents, Stable Emoji Fast-Access Row, Package Rename, and Signature Bypass Morphe patches, target-binding
compiler, and extension framework:

- **Repository:** https://github.com/jasonwu1994/Gboard-patches
- **Author:** Jason Wu (`@jasonwu1994`)
- **Upstream Snapshot:** v4.6.0 (`ac288df`) through v4.7.0 + v5.0 Emoji Kitchen Browse (2026-12-07)
- **License:** **GNU General Public License v3.0** (with Morphe Section 7c notice)
- **Modifications (2026-11-27 to 2026-12-19, muhib-karim):** Unified into Rambler Bangla (`v30.0.0`–`v44.1.0`),
  forced `enable_agentic_dictation` unconditionally true in `GboardRamblerStockPolicy`,
  added Rambler battery fix (`isRamblerSelectedForProcess()`), `2500 ms` rotation deactivation grace,
  SwiftKey strip Shift session synchronization, and SBG coalescing, upgraded `Patches` settings
  with live Direct-Boot-safe status badges, named subsections, 1-tap App Updates in System &
  Preferences, AMOLED Dark under Appearance & Theme, Hide launcher icon under System & Preferences,
  and the Rambler Bangla & Voice Quick Hub under Rambler & Voice, hardened Calculator 2.0 with
  fail-closed password/incognito isolation, `%`/`^`, Bengali numerals, and AMOLED pill theming,
  integrated Second Toolbar Row, Snippets & Scripts (QuickJS-NG v0.18.0), Hide Long-Press Accents,
  Custom Clipboard Columns (1–10), `GboardUnlockRestart`, and Emoji Kitchen Browse (`*`), defaulted
  `Package Rename` to `Rambler Bangla` / `com.aidev2024.ramblerbangla`, and updated in-app package
  metadata.

---

## 2. Gboard Rambler Enhancements (`abotmaker/gboard-rambler-enhancements`)

Provides the 7 Rambler enhancement Morphe patches (Waveform Animation, Custom Instructions &
Per-App Rules, Personal Dictionary `MUSE_STATS`, Contact Names Sync, Cursor-Aware &
Append-Only Editing, App Context, and Rambler Productivity Tools), native Material You
settings hub, and dynamic bytecode resolver:

- **Repository:** https://github.com/abotmaker/gboard-rambler-enhancements
- **Author:** `@abotmaker`
- **Upstream Snapshot:** v1.3.8 (`e1e7406`) through v1.3.9–v2.0.0-dev.2 (2026-12-07)
- **License:** **GNU General Public License v3.0**
- **Modifications (2026-11-27 to 2026-12-19, muhib-karim):** Unified into Rambler Bangla (`v30.0.0`–`v44.1.0`),
  extended `RamblerFlagRuntime`, `RamblerTextPipeline`, `RamblerEnhancementsActivity`, and
  `RamblerSharedPatches` with Bengali phonetic/orthography, `RBLM v5` Context LM (`116` BanglaBERT
  zero-FP confusables), `RBLR v2` Loanword Repair (`16,412` pairs), Pure-Java leak-free `RBCS v2`
  Code-Switch & true 4-state PyTorch Viterbi `RBPN v2` Auto-Punctuation CRFs in `14.43 MB` flat
  primitive arrays, `-127.6 KB` lossless DEX table compression, expanded Spoken Bangla ITN & Spoken
  Edit Commands, Live Dictation Playground, Live Hub Settings Search, `nl-morphe-patches` 18.5.4
  ports, Movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb (live keyboard theme sync + mini backspace chip + live EN/Bangla voice commands + GTA 5 radial wheel + animated perimeter waveform border + bottom-popup suppression), Personalized Strip 2.0 (`@mentions`, `#hashtags`,
  `/commands`, `/snippets`, dynamic `/date`/`/time`/`/now`/`/bdate` macros, pinning & Strip
  Manager), Fix & Learn 2.0, Insights 2.0, 5 procedural 44.1 kHz Dictation Sounds + Cancel/Error
  haptics, Strict Name Guard, Per-Language Custom Instructions (`bn`/`bn-bd`/`bn-in`), unified lazy
  zero-alloc `RamblerWaveformEngine` with 9 new waveform styles + 280 ms Commit Sweep & pinned live
  preview, Direct-Boot CE-only & ReDoS hardening, atomic two-phase clipboard image reorder, and
  single-flight SHA-256 auto-updater.

---

## 3. `nl-morphe-patches` / Dutch App Patches (`johninnld/nl-morphe-patches`)

Provides the **AMOLED Dark Keyboard** Material 3 dark-surface override design, **Rambler
Toolbar & Revert Extras** (`enable_rambler_al_toolbar_overflow_menu`,
`rambler_preserve_rewritten_text_on_revert`, `enable_system_clipboard_direct_paste_for_quick_paste`),
**Hidden Flags Override** native `OVERRIDE` flag-store architecture, unconditional **Rambler
voice typing** flag activation pattern (`GboardRamblerCloudRuntime`), and original inspiration
for Rambler Custom Instructions, `UserFeatureCache` `MUSE_STATS` Personal Dictionary, Contact
Names syncing, Cursor-Aware Editing, and App Context:

- **Repository:** https://gitlab.com/johninnld/nl-morphe-patches
- **Documentation:** https://nl-morphe-patches-ed90fa.gitlab.io/apps/gboard/
- **Author:** `@johninnld`
- **Upstream Snapshot:** commit `f5607c15c12448e923dcbc3059bbe3f0b53fe3c4` (2026-11-26)
- **License:** **GNU General Public License v3.0** (with Morphe Section 7c notice)
- **Modifications (2026-11-27, muhib-karim):** Ported to Gboard `18.5.4.993608717-release-arm64-v8a`
  in `NlMorpheGboardPatches.kt` and `RamblerHiddenFlagOverrideRuntime.java` (`v31.0.0`–`v31.2.0`).

---

## 4. Hex by Anomaly (`anomalyco/hex`)

The **Hex Dot Scope** (`DotScopeSimulation` + `DotScopeShader` Strip trace & iOS halo looks),
**Hex Android Wave** (`VoiceVisualizer` 7-row scrolling sine dot wave), **Processing**
(`Flow`, `Pulse`, `Sweep`) waveform animations, and **Android Offline Dictation UX & Post-Processing**
(`HexOfflineVoiceBarView`, `HexInlineMenuView`, `HexSpokenCleanup`, `HexSpokenText`, `.hexwords`
vocabulary import/export, and 2-strike learned fixes) were ported/adapted from **Hex by
Anomaly**:

- **Repository:** https://github.com/anomalyco/hex
- **License:** **MIT License**

```text
MIT License

Copyright (c) 2026 Christopher Langton

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 5. QuickJS / QuickJS-NG (`quickjs-ng/quickjs`)

The `Snippets & Scripts` script evaluator bundles a prebuilt native QuickJS-NG v0.18.0 runtime
(`extensions/extension/native-payload/arm64-v8a/libgboardpatches_quickjs.so`, inherited from
`jasonwu1994/Gboard-patches`):

- **Repository:** https://github.com/quickjs-ng/quickjs
- **License:** **MIT License**

```text
MIT License

Copyright (c) 2017-2021 Fabrice Bellard
Copyright (c) 2017-2021 Charlie Gordon
Copyright (c) 2023-present QuickJS-NG Contributors (Ben Noordhuis, Saúl Ibarra Corretgé, et al.)

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 6. PixelBoard (`Akshayykadam/PixelBoard`)

Original patch-layer extension-carrier conventions, 18.3.1 Rambler foundation, and v1.4.0
dynamic Gboard 18.5.4 patches (`Unlimited Undo History`, `Unlimited Translate`,
`Inline Spell Checker Chips`, `TalkBack Features Menu Fix`, `Google Sans Flex`, and
`Frequent Emojis Restored`):

- **Repository:** https://github.com/Akshayykadam/PixelBoard
- **Author:** Akshay Kadam (`@Akshayykadam`)
- **License:** **GNU General Public License v3.0**
- **Modifications (2026-09 to 2026-12-07, muhib-karim):** Extended with Bengali Unicode script
  preservation, V29.3+ phonetic & loanword engine, Morphe 18.5.4 integration, and v40.0.0
  zero-hardcoded dynamic 18.5.4 ports of PixelBoard v1.4.0 features.

---

## 7. Morphe (`MorpheApp`)

Built with the **Morphe Patcher** toolchain and compatible with **Morphe Manager** (subject to
the Morphe Section 7c Project Name Restriction preserved verbatim in [`NOTICE`](NOTICE)):

- **Website:** https://morphe.software
- **Repository:** https://github.com/MorpheApp/morphe-patcher
- **License:** **GNU General Public License v3.0** (with Section 7c Project Name Restriction)

---

## 8. Rboard Theme Repository (`GboardThemesV3`)

The `Custom Theme` patch (inherited from `jasonwu1994/Gboard-patches`) optionally imports
community keyboard themes from the Rboard Theme repository (`GboardThemesV3`):

- **Repository:** https://github.com/GboardThemesV3/Themes

---

## 9. Avro Keyboard Phonetic Dictionary, CMU Pronouncing Dictionary & smali/baksmali

- **Avro Keyboard** (`OthmanAhmad/Avro`) — **Mozilla Public License 2.0**
  (https://mozilla.org/MPL/2.0/) — V29 Tier-1 Bangla normalization table (`2,264` pairs, compressed
  into `CompactUtf8Map` in `GboardRamblerTier1.java`).
- **CMU Pronouncing Dictionary** (Carnegie Mellon University) — **BSD-style license**
  (full notice verbatim in [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt)) — V29.3+ English
  loanword spelling table.
- **smali / baksmali** (JesusFreke) — **BSD License** — build-time tools fetched on demand
  (not vendored).
- **OpenBangla Keyboard Dictionary** (`OpenBangla/OpenBangla-Keyboard`) — **GNU GPL v3.0**
  (https://github.com/OpenBangla/OpenBangla-Keyboard) — 159,384 authoritative Bengali words
  compiled into `GboardRamblerBanglaLexiconData.java` (`150,887` valid words including `60,458`
  productive nominal & Bangladeshi colloquial verbal inflections from `90,429` stems + `31,853`
  spoken frequency entries as of `v38.0.0`–`v40.0.0`).
- **LibreOffice `bn_BD` Hunspell Dictionary** (`LibreOffice/dictionaries`) — **GNU GPL v2.0+ / LGPL / MPL**
  (https://github.com/LibreOffice/dictionaries/tree/master/bn_BD) — Bangladesh Bangla Academy
  dictionary roots compiled into `GboardRamblerBanglaLexiconData.java` (`v31.9.0+`).
- **HermitDave FrequencyWords (`bn_full.txt`, `en_50k.txt`)** (`hermitdave/FrequencyWords`) — **MIT / CC-BY-SA**
  (https://github.com/hermitdave/FrequencyWords) — spoken Bengali & English frequency rankings for
  phonetic-skeleton candidate ranking (`v31.9.0+`) and top-25k loanwords (`v32.2.0`).
- **AI4Bharat Aksharantar (`ben`)** (`ai4bharat/Aksharantar`) — **CC-BY-4.0**
  (https://huggingface.co/datasets/ai4bharat/Aksharantar) — human-verified Roman-to-Bengali
  transliteration dataset compiled into `GboardRamblerLoanTableData.java` (`20,607`
  CMUdict-consonant-verified entries) and `GboardRamblerBanglishData.java` (`25,074` Shift-free
  entries).
- **OPUS OpenSubtitles (`v2018` & `v2024` EN & BN corpora)** (`OPUS`) — https://opus.nlpl.eu/OpenSubtitles.php —
  conversational Bengali (`bn`) dialogue compiled offline with Leipzig Corpora Collection and
  OpenSLR-53 into `GboardRamblerBanglaLMData.java` (`RBLM v5`: `32,768` words, `160,000` bigrams,
  `64,000` skip-bigrams, `112,640` high-gain trigrams, `1,809` compound merges, and `116`
  BanglaBERT-calibrated zero-FP confusable edges; `~1.07 MB` gzip) and
  `GboardRamblerPunctuationData.java` (`RBPN v2` true 4-state PyTorch Viterbi CRF, `79.4 KB` gzip);
  conversational English (`en`) samples (`opensub_v2018_en_sample`) used offline during build-time
  training of `GboardRamblerCodeSwitchData.java` (`RBCS v2` leak-free Pure-Java Viterbi CRF, `13.5 KB` gzip).
- **Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`)** (Leipzig University) — **CC-BY-4.0**
  (https://wortschatz.uni-leipzig.de/en/download/Bengali) — standard Bengali encyclopedia and news
  prose compiled offline into `GboardRamblerBanglaLMData.java` (`RBLM v5`) and
  `GboardRamblerPunctuationData.java` (`RBPN v2`).
- **OpenSLR-53 (Large Bengali ASR Training Data)** (Google / Kjartansson et al.) — **CC-BY-SA-4.0**
  (https://www.openslr.org/53/) — clean Bangladeshi spoken Bengali transcripts blended offline into
  the training corpus for `GboardRamblerBanglaLMData.java` (`RBLM v5`).
- **`csebuetnlp/banglabert_generator`** (CSE BUET NLP) — **Apache License 2.0**
  (https://huggingface.co/csebuetnlp/banglabert_generator) — used **strictly offline during
  build-time MLM calibration** (`scripts/build_bangla_context_lm.py`) to validate the `116`
  zero-FP confusable edges in `RBLM v5`. **Zero pretrained neural weights, tokenizers, or native
  binary blobs are shipped in the APK or committed to this repository.**

---

## 10. Bundled Apache-2.0 Runtime & Patch Libraries

The following Apache License 2.0 libraries are compiled into the shipped `gboard-patches.rve`
extension (`extensions/extension/build.gradle.kts`) or bundled with the Morphe patch module
(`patches/build.gradle.kts`, declared in `gradle/libs.versions.toml`):

- **LSPosed AndroidHiddenApiBypass** (`org.lsposed.hiddenapibypass:hiddenapibypass:4.3`) —
  https://github.com/LSPosed/AndroidHiddenApiBypass — **Apache License 2.0**.
  Embedded in `gboard-patches.rve` for Android hidden-API reflection compatibility in `Frosted Glass`
  (`GboardFrostedGlassRuntime`, inherited from `jasonwu1994/Gboard-patches`).
- **Google Gson** (`com.google.code.gson:gson:2.14.0`) —
  https://github.com/google/gson — **Apache License 2.0**.
  Bundled in `patches/` (`patches-<version>.mpp`, target-binding compiler, and patch metadata
  generator) for JSON parsing and serialization.

### Apache License 2.0 Notice

```text
Licensed under the Apache License, Version 2.0 (the "License");
you may not use these files except in compliance with the License.
You may obtain a copy of the License at

    https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

> **License & binary-blob confirmation:** All upstream licenses (GNU GPL v3.0, Apache-2.0, MIT,
> MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD) are 100% compatible with Rambler Bangla's GNU GPL v3.0
> distribution. Additional Apache-2.0 / MIT runtime components and inspirations incorporated in
> `Offline Voice Studio` include `muhib-karim/humming-keyboard` (Apache-2.0), `muhib-karim/shobdo`
> (Apache-2.0), `k2-fsa/sherpa-onnx` (`v1.13.8`, Apache-2.0), `microsoft/onnxruntime` (`v1.28.2`
> C/C++ runtime + `rambler_ort_abi.h` ABI v26 subset, MIT), `ggml-org/llama.cpp` (`b13510`, MIT),
> `jbzip2` (`org.itadaki:bzip2:0.9.1`, MIT), `OpenBangla/OpenBangla-Keyboard` (GPL-3.0:
> `avrophonetic.json`, `autocorrect.json`, `Probhat.json`, `National_Jatiya.json`, and `riti`
> fixed-layout transforms), `m17n-db` `bn-unijoy.mim` (LGPL-2.1+: classic UniJoy layout reference), user-downloaded speech model packs (`snakers4/silero-vad` MIT;
> NVIDIA Parakeet TDT CC-BY-4.0; FunAudioLLM SenseVoice Apache-2.0; OpenAI Whisper MIT;
`SayedShaun/bangla-zipformer-onnx` CC-BY-SA-4.0, icefall/k2 Zipformer2 trained on IndicVoices,
OpenSLR-53, OpenSLR-37, Vaani, Kathbath, Common Voice, Shrutilipi, and FLEURS — on-demand download only,
not bundled), INT8 ONNX
> offline translation packs exported from Helsinki-NLP OPUS-MT (`opus-mt-bn-en`, `opus-mt-mul-en`,
> `opus-mt-en-mul`) and `shhossain/opus-mt-en-to-bn` (Apache-2.0), and optional user-downloaded GGUF
> packs (`unsloth/Qwen3-0.6B-GGUF` and `unsloth/Qwen3-1.7B-GGUF`, Apache-2.0 — never
> bundled in git or APK); ZERO code is copied from non-GPL-compatible sources.

---

## 11. llama.cpp (`ggml-org/llama.cpp`) & Optional Qwen3 GGUF Packs

- **llama.cpp:** https://github.com/ggml-org/llama.cpp — release tag `b13510` — **MIT License**.
  Provides the native on-device GGUF LLM runtime (`libhexllm.so.gz`, running inside `:offline_voice`).
- **Qwen3-0.6B-GGUF & Qwen3-1.7B-GGUF:**
  https://huggingface.co/unsloth/Qwen3-0.6B-GGUF (revision `50968a4468ef4233ed78cd7c3de230dd1d61a56b`,
  SHA-256 `ac2d97712095a58e31573f62f466a3f9d93990898b0ec79d7c974c1780d524a`) and
  https://huggingface.co/unsloth/Qwen3-1.7B-GGUF (revision `d7f544eead698dbd1f15126ef60b45a1e1933222`,
  SHA-256 `b139949c5bd74937ad8ed8c8cf3d9ffb1e99c866c823204dc42c0d91fa181897`) — **Apache License 2.0**.
  Optional user-downloaded quantized GGUF packs verified by pinned revision and SHA-256 checksum;
  never bundled in git or APK.

```text
MIT License

Copyright (c) 2023-2026 The ggml authors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 12. Telegram TinyASR (`dkaraush/tinyasr` & `TelegramMessenger/TinyASR`)

- **Runtime:** https://github.com/dkaraush/tinyasr — commit `c2e03f26442ab2e4b9e14c3919a85eede2f86d84` — **Apache License 2.0**.
  Pure-Rust INT4 speech recognition library statically linked into `libtinyasr_jni.so.gz` inside `:offline_voice`.
- **Weights:** https://huggingface.co/TelegramMessenger/TinyASR — revision `0b8ad96c026b90e3d47e20fa2b3d7b0c87a68239` — **Apache License 2.0**.
  Optional user-downloaded `models/bn.tzf.gz` (Bangla + English Mix, SHA-256 `acf676cdf33b97072f83224a5af7af105f1a4d86d7e448b6a4afc5d387cba791`)
  and `models/silero_vad.onnx.gz` (Silero VAD v5/v6, SHA-256 `4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13`).
  Never bundled in git or APK; verified by pinned revision and SHA-256 checksum on download.
