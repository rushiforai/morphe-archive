# Third-Party Notices & Credits

This repository is licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)).
It combines, modifies, and explicitly credits the following open-source projects in full
compliance with their respective licenses (GNU GPL v3.0 Sections 5(a)/5(b)/7(c), Apache-2.0,
MIT, MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD). Modification notices with source commit
snapshots and dates are also preserved in [`NOTICE`](NOTICE).

---

## 1. Gboard Patches / GboardWu (`jasonwu1994/Gboard-patches`)

Provides the 46 Gboard keyboard, clipboard, theme, Frosted Glass, Web Clipboard, LAN FTP,
Calculator, Advanced Voice Typing, OCR, Backup & Restore, Package Rename, and Signature Bypass
Morphe patches, target-binding compiler, and extension framework:

- **Repository:** https://github.com/jasonwu1994/Gboard-patches
- **Author:** Jason Wu (`@jasonwu1994`)
- **Upstream Snapshot:** commit `ac288df` (v4.6.0, 2026-12-01)
- **License:** **GNU General Public License v3.0** (with Morphe Section 7c notice)
- **Modifications (2026-11-27 to 2026-12-05, muhib-karim):** Unified into Rambler Bangla (`v30.0.0`–`v37.2.0`),
  forced `enable_agentic_dictation` unconditionally true in `GboardRamblerStockPolicy`,
  added Rambler battery fix (`isRamblerSelectedForProcess()`), `250 ms` rotation deactivation grace,
  SwiftKey strip Shift session synchronization, and SBG coalescing, reorganized and deduplicated
  `Patches` settings (nesting AMOLED Dark under Appearance & Theme, moving Hide launcher icon to
  System & Preferences, and adding the Rambler Bangla & Voice Quick Hub under Voice & Smart Input),
  hardened Calculator 2.0 with fail-closed password/incognito isolation, `%`/`^`, Bengali numerals,
  and AMOLED pill theming, defaulted `Package Rename` to `Rambler Bangla` /
  `com.aidev2024.ramblerbangla`, and updated in-app package metadata.

---

## 2. Gboard Rambler Enhancements (`abotmaker/gboard-rambler-enhancements`)

Provides the 7 Rambler enhancement Morphe patches (Waveform Animation, Custom Instructions &
Per-App Rules, Personal Dictionary `MUSE_STATS`, Contact Names Sync, Cursor-Aware &
Append-Only Editing, App Context, and Rambler Productivity Tools), native Material You
settings hub, and dynamic bytecode resolver:

- **Repository:** https://github.com/abotmaker/gboard-rambler-enhancements
- **Author:** `@abotmaker`
- **Upstream Snapshot:** commit `e1e7406` (v1.3.8, 2026-11-28)
- **License:** **GNU General Public License v3.0**
- **Modifications (2026-11-27 to 2026-12-05, muhib-karim):** Unified into Rambler Bangla (`v30.0.0`–`v37.2.0`),
  extended `RamblerFlagRuntime`, `RamblerTextPipeline`, `RamblerEnhancementsActivity`, and
  `RamblerSharedPatches` with Bengali phonetic/orthography, `RBLM v3` trigram + compound-merge
  Context LM, Pure-Java `RBCS v1` Code-Switch & `RBPN v1` Auto-Punctuation CRFs, Spoken Bangla ITN
  & Spoken Edit Commands, Interactive Live Dictation Playground, `nl-morphe-patches` 18.5.4 ports,
  native Personalized Strip 2.0 (`@mentions`, `#hashtags`, `/commands`, `/snippets`, dynamic
  `/date`/`/time`/`/now`/`/bdate` macros, pinning & Strip Manager), Fix & Learn 2.0 whole-word
  boundaries, Insights 2.0 7-day sparklines, opt-in Dictation Haptics, Direct-Boot CE-only & ReDoS
  hardening, 60fps waveform & atomic two-phase clipboard image reorder hardening, single-flight
  SHA-256 auto-updater, and Settings hub back stack & update banner.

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
**Hex Android Wave** (`VoiceVisualizer` 7-row scrolling sine dot wave), and **Processing**
(`Flow`, `Pulse`, `Sweep`) waveform animations were ported to Android Canvas from **Hex by
Anomaly** (via `abotmaker/gboard-rambler-enhancements`):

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

The `Swipeable Custom Top Row` script evaluator bundles a prebuilt native QuickJS-NG runtime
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

Original patch-layer extension-carrier conventions and 18.3.1 Rambler foundation:

- **Repository:** https://github.com/Akshayykadam/PixelBoard
- **Author:** Akshay Kadam (`@Akshayykadam`)
- **License:** **GNU General Public License v3.0**
- **Modifications (2026-09 to 2026-11-27, muhib-karim):** Extended with Bengali Unicode script
  preservation, V29.3+ phonetic & loanword engine, and Morphe 18.5.4 integration.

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
  (https://mozilla.org/MPL/2.0/) — V29 Tier-1 Bangla normalization table (2,265 pairs).
- **CMU Pronouncing Dictionary** (Carnegie Mellon University) — **BSD-style license**
  (full notice verbatim in [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt)) — V29.3+ English
  loanword spelling table.
- **smali / baksmali** (JesusFreke) — **BSD License** — build-time tools fetched on demand
  (not vendored).
- **OpenBangla Keyboard Dictionary** (`OpenBangla/OpenBangla-Keyboard`) — **GNU GPL v3.0**
  (https://github.com/OpenBangla/OpenBangla-Keyboard) — 159,384 authoritative Bengali words
  compiled into `GboardRamblerBanglaLexiconData.java` (`v31.9.0`; 150,230 valid words including
  60,379 productive nominal & Bangladeshi colloquial verbal inflections + 29,724 spoken frequency
  entries as of `v37.1.0`).
- **LibreOffice `bn_BD` Hunspell Dictionary** (`LibreOffice/dictionaries`) — **GNU GPL v2.0+ / LGPL / MPL**
  (https://github.com/LibreOffice/dictionaries/tree/master/bn_BD) — Bangladesh Bangla Academy
  dictionary roots compiled into `GboardRamblerBanglaLexiconData.java` (`v31.9.0+`).
- **HermitDave FrequencyWords (`bn_full.txt`, `en_50k.txt`)** (`hermitdave/FrequencyWords`) — **MIT / CC-BY-SA**
  (https://github.com/hermitdave/FrequencyWords) — spoken Bengali & English frequency rankings for
  phonetic-skeleton candidate ranking (`v31.9.0+`) and top-25k loanwords (`v32.2.0`).
- **AI4Bharat Aksharantar (`ben`)** (`ai4bharat/Aksharantar`) — **CC-BY-4.0**
  (https://huggingface.co/datasets/ai4bharat/Aksharantar) — human-verified Roman-to-Bengali
  transliteration dataset compiled into `GboardRamblerLoanTableData.java` (20,607
  CMUdict-consonant-verified entries as of `v37.1.0`) and `GboardRamblerBanglishData.java`
  (25,074 Shift-free entries, `v37.1.0`).
- **OPUS OpenSubtitles (`v2018` & `v2024` EN & BN corpora)** (`OPUS`) — https://opus.nlpl.eu/OpenSubtitles.php —
  conversational Bengali (`bn`) dialogue compiled offline with Leipzig Corpora Collection and
  OpenSLR-53 into `GboardRamblerBanglaLMData.java` (`RBLM v3`, `FORMAT_VERSION=3`: `32,768` words,
  `160,000` bigrams, `64,000` skip-bigrams, `104,003` high-gain trigrams, `1,663` compound merges,
  and `42` BanglaBERT-calibrated zero-FP confusable edges; `~1.06 MB` gzip, `v37.2.0`) and
  `GboardRamblerPunctuationData.java` (`RBPN v1`, `34.3 KB` gzip, `v37.2.0`); conversational
  English (`en`) samples (`opensub_v2018_en_sample`) used offline during build-time training of
  `GboardRamblerCodeSwitchData.java` (`RBCS v1` Pure-Java Viterbi CRF, `8.7 KB` gzip, `v37.2.0`).
- **Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`)** (Leipzig University) — **CC-BY-4.0**
  (https://wortschatz.uni-leipzig.de/en/download/Bengali) — standard Bengali encyclopedia and news
  prose compiled offline into `GboardRamblerBanglaLMData.java` (`RBLM v3`) and
  `GboardRamblerPunctuationData.java` (`RBPN v1`, `v37.2.0`).
- **OpenSLR-53 (Large Bengali ASR Training Data)** (Google / Kjartansson et al.) — **CC-BY-SA-4.0**
  (https://www.openslr.org/53/) — clean Bangladeshi spoken Bengali transcripts blended offline into
  the training corpus for `GboardRamblerBanglaLMData.java` (`RBLM v3`, `v37.2.0`).
- **`csebuetnlp/banglabert_generator`** (CSE BUET NLP) — **Apache License 2.0**
  (https://huggingface.co/csebuetnlp/banglabert_generator) — used **strictly offline during
  build-time MLM calibration** (`scripts/build_bangla_context_lm.py`) to validate the `42`
  zero-FP confusable edges in `RBLM v3` (`v37.2.0`). **Zero pretrained neural weights, tokenizers,
  or native binary blobs are shipped in the APK or committed to this repository.**

> **License & binary-blob confirmation:** All upstream licenses (GNU GPL v3.0, Apache-2.0, MIT,
> MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD) are 100% compatible with Rambler Bangla's GNU GPL v3.0
> distribution. The shipped `rambler-enhancements.rve` extension is 100% pure Java with zero
> third-party native binary blobs or pretrained model weights.
