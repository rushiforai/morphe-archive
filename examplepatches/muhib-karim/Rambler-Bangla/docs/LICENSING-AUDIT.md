# Licensing audit (`v40.10.0`)

Scope: the Rambler Bangla source repository (`patches/`, `extensions/`, `standalone-patcher/`, `extension-src/`, scripts, and data) and all upstream open-source dependencies integrated through `v40.10.0`.

## Open-source & third-party compliance

| Item | Upstream / Author | License | Compliance status |
| --- | --- | --- | --- |
| Rambler Bangla original code (3-mode Bangla/Mixed/English dictation, phonetic & lexicon engine, Pure-Java `RBLM v5` / `RBLR v2` / `RBCS v2` / `RBPN v2` runtimes in 14.43 MB flat arrays, expanded Bangla ITN & Spoken Commands, Live Dictation Playground, Personalized Strip 2.0, Insights 2.0, Calculator 2.0 enhancements, 16 zero-alloc waveform styles + 280 ms Commit Sweep, Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb with live keyboard theme sync, mini backspace chip, live EN/Bangla voice commands, GTA 5 radial wheel & animated perimeter waveform border, upgraded Patches UI with live status badges, Row Swipe Undo & Redo, brand icon, Hide launcher icon, SwiftKey Mode, SHA-256 in-app updater, Clipboard Drag-to-Reorder) | `muhib-karim` & contributors | **GNU GPL v3.0** (`LICENSE`) | Compatible with all GPL-3.0, Apache-2.0, MIT, MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, and BSD upstreams. |
| Gboard Patches / GboardWu (48 patches, binding compiler & extension framework) | Jason Wu (`jasonwu1994/Gboard-patches`, v4.7.0 + v5.0 Emoji Kitchen Browse) | **GNU GPL v3.0** + Morphe §7c | Full attribution, snapshot commit, and GPL §5a modification notices in `NOTICE`, `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, `README.md`, and `docs/index.html`. |
| Gboard Rambler Enhancements (7 patches, dynamic resolver, Settings hub, Dictation Sounds/Haptics, Auto-Learn) | `@abotmaker` (`abotmaker/gboard-rambler-enhancements`, v1.3.8–v2.0.0-dev.2) | **GNU GPL v3.0** | Full attribution, snapshot commit, and GPL §5a modification notices preserved. |
| `nl-morphe-patches` (AMOLED Dark, Rambler Extras, Hidden Flags, cloud activation pattern) | `@johninnld` (`johninnld/nl-morphe-patches`, `f5607c15`) | **GNU GPL v3.0** + Morphe §7c | Full attribution, snapshot commit, docs link, and GPL §5a modification notices preserved. |
| PixelBoard (legacy 18.3.1 carrier, runtime ABI & v1.4.0 dynamic 18.5.4 patches) | Akshay Kadam (`Akshayykadam/PixelBoard`, v1.4.0) | **GNU GPL v3.0** | Full attribution and GPL §5a modification notices preserved. |
| Hex by Anomaly (waveform animations) | Christopher Langton (`anomalyco/hex`) | **MIT License** | Verbatim MIT notice in `THIRD-PARTY-NOTICES.md`; credited in `ATTRIBUTION.md` and UI. |
| QuickJS / QuickJS-NG v0.18.0 (`libgboardpatches_quickjs.so`) | Fabrice Bellard, Charlie Gordon & QuickJS-NG contributors | **MIT License** | Verbatim MIT notice in `THIRD-PARTY-NOTICES.md` and `ATTRIBUTION.md`. |
| Morphe Patcher 2.6.0 & CLI (`app.morphe.patches:2.1.2`) | `MorpheApp` (`morphe.software`) | **GNU GPL v3.0** + Section 7c | Verbatim Section 7c Project Name Restriction preserved in `NOTICE`; distinct product name used. |
| Avro Keyboard phonetic dictionary | `OthmanAhmad/Avro` | **MPL 2.0** | Compatible with GPL-3.0 (MPL-2.0 §3.3); credited in notices and README. |
| CMU Pronouncing Dictionary | Carnegie Mellon University | **BSD-style** | Verbatim notice in `NOTICE-cmudict.txt`. |
| OpenBangla Keyboard Dictionary | `OpenBangla/OpenBangla-Keyboard` | **GNU GPL v3.0** | Credited in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, and README. |
| LibreOffice `bn_BD` Hunspell Dictionary | `LibreOffice/dictionaries` | **GNU GPL v2.0+ / LGPL / MPL** | Credited in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, and README. |
| HermitDave FrequencyWords (`bn_full.txt`, `en_50k.txt`) | `hermitdave/FrequencyWords` | **MIT / CC-BY-SA** | Credited in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, and README. |
| AI4Bharat Aksharantar (`ben`) | `ai4bharat/Aksharantar` | **CC-BY-4.0** | Credited in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, and README. |
| OPUS OpenSubtitles (`v2018`/`v2024` EN & BN corpora) | OPUS (`opus.nlpl.eu/OpenSubtitles.php`) | **Open corpus** | Bengali (`bn`) dialogue compiled offline into `RBLM v5` (`GboardRamblerBanglaLMData.java`) & `RBPN v2` (`GboardRamblerPunctuationData.java`); English (`en`) sample used offline to train `RBCS v2` (`GboardRamblerCodeSwitchData.java`). Credited in `THIRD-PARTY-NOTICES.md`, README, and Pages. |
| Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`) | Leipzig University | **CC-BY-4.0** | Compiled offline into `GboardRamblerBanglaLMData.java` (`RBLM v5`) & `GboardRamblerPunctuationData.java` (`RBPN v2`); credited in `THIRD-PARTY-NOTICES.md`, README, and Pages. |
| OpenSLR-53 (Large Bengali ASR Training Data, `SLR53`) | Google / Kjartansson et al. (`openslr.org/53`) | **CC-BY-SA-4.0** | Clean Bangladeshi spoken Bengali transcripts compiled offline into `GboardRamblerBanglaLMData.java` (`RBLM v5`); credited in `THIRD-PARTY-NOTICES.md`, README, and Pages. |
| `csebuetnlp/banglabert_generator` (build-time MLM calibration only) | CSE BUET NLP (`huggingface.co/csebuetnlp/banglabert_generator`) | **Apache License 2.0** | Used strictly offline during Colab build-time MLM calibration of the `116` zero-FP confusable edges in `RBLM v5` (`scripts/build_bangla_context_lm.py`). Zero pretrained model weights or native binaries are shipped in the APK or git repo; 100% GPL-3.0 compatible. |
| smali / baksmali | JesusFreke | **BSD License** | Fetched at build time via SHA-256 checksums (`scripts/bootstrap_tools.sh`), not vendored. |
| Proprietary Gboard binaries, DEX dumps, models, keys | Google LLC (Proprietary) | **Not in git** | `.gitignore` and CI keep `.apk`, `.apks`, `.dex`, `.mpp`, `.rve`, and keystores out of version control. Target prompt checks use SHA-256 hashes and minimal anchors only. |

## Repository vs release distribution boundary

- **Git repository:** 100% open-source source code, linguistic build scripts, synthetic test fixtures, and documentation. Contains zero APKs, DEX dumps, pretrained model weights, or signing keys.
- **Zero third-party ML binary blobs in the shipped extension:** All `v40.0.0` on-device ML components (`RBLM v5`, `RBLR v2`, `RBCS v2`, `RBPN v2`) run as pure Java over compact flat primitive arrays (`14.43 MB` retained heap) compiled offline from GPLv3 / Apache-2.0 / CC-compatible resources — zero native `.so` ML engines or pretrained neural weights are shipped in `rambler-enhancements.rve`.
- **GitHub Releases:** Publish both `patches-<version>.mpp` (for users self-patching an official Gboard 18.5.4 APK via Morphe Manager or CLI) and signed convenience APKs (`RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`) with `SHA256SUMS.txt` for the SHA-256-verified in-app updater, with full corresponding GPL-3.0 source hosted in this repository.
- **Non-affiliation:** Rambler Bangla is an independent open-source project and is not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
