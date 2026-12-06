# Architecture

Rambler Bangla runs two complementary tracks built around the same **fail-closed** contract:

1. **Primary `v37.x` Morphe 2.1 Suite (`patches/`, `extensions/` — Gboard `18.5.4`)** — 60 composable Kotlin/Dexlib2 patches plus 3 `.rve` Java extensions (`gboard-patches.rve`, `gboard-calculator.rve`, `rambler-enhancements.rve`).
2. **Legacy Standalone Smali Track (`standalone-patcher/`, `extension-src/` — Gboard `18.3.1`)** — hash-verified Python smali patcher and pure-Java policy runtime.

## Contents

- [Morphe 2.1 Suite (`patches/` & `extensions/`)](#morphe-21-suite-patches--extensions)
- [Bangla Voice & Orthography Pipeline](#bangla-voice--orthography-pipeline)
- [Fail-Closed Safety & Privacy Architecture](#fail-closed-safety--privacy-architecture)
- [CI & Verification Suites](#ci--verification-suites)
- [Legacy Gboard 18.3.1 Standalone Pipeline](#legacy-gboard-1831-standalone-pipeline)

---

## Morphe 2.1 Suite (`patches/` & `extensions/`)

- **`patches/` (Kotlin / Dexlib2):**
  - Target binding & capability wiring (`patches/verifyGboardCapabilityWiring`, `patches/src/main/resources/gboard/gboard-port-product-catalog.json`) ensure hooks resolve exact Gboard 18.5.4 targets before generating bytecode.
  - Combines Rambler Bangla patches (`RamblerBanglaPatches.kt`, `NlMorpheGboardPatches.kt`) with `Gboard-patches` (`v4.6.0`, 46 patches including Rambler battery/rotation fixes) and `gboard-rambler-enhancements` (`v1.3.8`, 7 patches + dynamic bytecode resolver).
  - Hardened bytecode emitters (`resolveItemTouchCallbackBaseMethods` separating concrete `onSelectedChanged` from abstract `onSwiped`, stock `onSelectedChanged`/`clearView` wrapping, `isAmoledDarkKeyboardEnabled` idempotency detection, wide-register clobber & register-aliasing guards, `invoke-*-range` resolver support, `findLeadingInvokeInsertIndex` move-result safety, AccessPoint constructor wrapping preserving `p1`, and bit-preserving `NO_IME_PICKER` masking).
  - Packages `patches-<version>.mpp` and generates `patches-list.json` (`60` patches). Dead legacy directories (`scripts/neural/`, `morphe-patch/`, and `integration/`) have been removed from the repository.
- **`extensions/extension/` (`gboard-patches.rve`):**
  - Hosts Gboard UI/feature runtimes, the clean reorganized `Patches` settings UI (`GboardPatchesSettingsFeatureRegistry`, `GboardPatchesSettingsActivity`, `GboardSettingsSearchIndexData`, `GboardRamblerEnhancementsSettingsFeature` Quick Hub under **Voice & Smart Input**, **AMOLED Dark Keyboard** nested under **Appearance & Theme**, **Hide launcher icon** under **System & Preferences**, and **Personalized Strip 2.0** under **Keyboard**), shared preferences bridge (`GboardRamblerKeyboardPrefs`), `SwiftKey Mode` (`GboardSwiftKeyRuntime`, `GboardSwiftKeySettings`, `GboardSwiftKeyTypingStats`), Rambler battery/rotation stock policies, and full bundle export/import (`GboardMigrationBundle`, `GboardMigrationCoordinator`).
- **`extensions/rambler-enhancements/` (`rambler-enhancements.rve`):**
  - Hosts the 3-mode deterministic Bengali orthography, phonetic decoder, compound English G2P, **`RBLM v3`** trigram + compound-merge Context LM (`GboardRamblerBanglaLM`, `GboardRamblerBanglaLMData`), Pure-Java **Code-Switch Viterbi CRF (`RBCS v1`)** (`GboardRamblerCodeSwitchModel`, `GboardRamblerCodeSwitchData`), Pure-Java **4-State Auto-Punctuation CRF (`RBPN v1`)** (`GboardRamblerPunctuation`, `GboardRamblerPunctuationData`), **Spoken Bangla ITN** (`GboardRamblerBanglaITN`), and **Precision-Guarded Spoken Edit Commands** (`GboardRamblerSpokenCommands`).
  - Hosts the interactive **Live Dictation Playground & Pipeline Stage Inspector** (`RamblerPlaygroundSection`), **Personalized Strip 2.0** (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `RamblerStripMacroResolver` for `/date`/`/time`/`/now`/`/bdate` and `{{...}}` snippet placeholders, and `RamblerStripManagerDialog` tabbed manager), **Fix & Learn 2.0** whole-word boundaries (`RamblerFixAndLearnDialog`, `RamblerLearnedFixes`, `RamblerLearnedFixesTracker`), **Dictation Insights 2.0** 7-day rolling sparklines & mode splits (`RamblerDictationStats`, `RamblerStatsCardView`), `MUSE_STATS` & Contacts biasing bridges (`RamblerMuseStatsBridge`, `RamblerContactsRuntime`), atomic two-phase image clipboard reorder (`RamblerClipboardReorderRuntime`), 60fps-paced Hex waveforms (API 33+ and `reduceMotion`-aware API 29–32 legacy host), Dictation Haptics (`RamblerDictationHaptics`), Direct-Boot CE-safe `5 MB`-capped JSON Backup/Restore (`RamblerBackupManager`), single-flight SHA-256 GitHub updater (`RamblerAutoUpdater`), and `RamblerEnhancementsActivity`.
- **`extensions/calculator/` (`gboard-calculator.rve`):**
  - Standalone inline **Calculator 2.0** extension (`GboardCalculatorEngine`, `GboardCalculatorSafety` fail-closed password/PIN/incognito guard, `GboardCalculatorSuggestion` supporting `%`, bounded `^`, digit-grouping commas & Bengali `০-৯` numerals, `GboardCalculatorSuggestionView` with Direct-Boot-safe AMOLED `#000000` pill styling, and `GboardCalculatorText` Bengali localization).

---

## Bangla Voice & Orthography Pipeline

```text
Mic tap / Keyboard change
  └─ syncActiveGboardKeyboard() ──► GboardRamblerScriptFix + GboardRamblerLiteScriptRuntime
        ├─ English (US) / bn-Latn ─► Keep English / phonetic Latin untouched
        ├─ বাংলা (bn-BD / bn-IN)   ─► Live Gemini Bangla Academy prompt + Pure Bangla commit path
        └─ abc → বাংলা (bn-XU)     ─► Live Mixed prompt + RBCS v1 Viterbi code-switch classifier

Voice commit (RamblerTextPipeline.processCommitText — also traceable live in RamblerPlaygroundSection)
  ├─ 1. Sensitive/incognito guard (EditorInfo password / IME_FLAG_NO_PERSONALIZED_LEARNING)
  ├─ 2. GboardRamblerScriptFix.processVoice() (100% offline, <5 ms, zero native .so, zero hallucinations)
  │     ├─ Protected spans (#hashtags, @handles, TLD-verified URLs, emails, times like 5pm, alphanumeric codes like V37.2.0/500mg/mp3)
  │     ├─ GboardRamblerSentenceLang + GboardRamblerCodeSwitchModel (RBCS v1 Viterbi CRF: 8,192 char buckets, 1,500 lexical priors, 2x2 transitions, 8.7 KB gz)
  │     ├─ GboardRamblerLoanSpell + GboardRamblerEnglishG2P + GboardRamblerPhoneticDecoder
  │     │     (overrides + 20,607 CMUdict-consonant-verified loanwords + contractions + beam decoder + derivational/compound English G2P)
  │     ├─ GboardRamblerBanglaNormalizer + GboardRamblerBanglaLexicon + GboardRamblerBanglaLM (RBLM v3, FORMAT_VERSION=3)
  │     │     (150,230 words incl. Bangladeshi colloquial verbal paradigms; L1–L4 + voicing + calendar + verb-জে/অ্যাজ/ংএর repair;
  │     │      32,768 vocab / 160,000 bigrams / 64,000 skip-bigrams / 104,003 trigrams / 1,663 compound merges [~1.06 MB gz];
  │     │      42 csebuetnlp/banglabert_generator-calibrated zero-FP confusable edges + 63 homophone groups + 2-best Viterbi)
  │     └─ GboardRamblerBanglaITN (fractional clock times, scale-bearing taka currency, >=5 spoken phone/OTP digits)
  │           + Bengali dari, numbered-list dot guard & Pure Bangla ০-৯ numerals
  ├─ 3. GboardRamblerPunctuation (RBPN v1 4-State Auto-Punctuation CRF: NONE/COMMA/DARI/QMARK, 34.3 KB gz, Smart / Dari-only, idempotent, skipped on search bars & sensitive fields)
  ├─ 4. GboardRamblerSpokenCommands (prose-guarded new line / new paragraph / delete last word + Bangla aliases)
  ├─ 5. transformText() ──► Voice Snippets ──► Auto-Learn Fixes (whole-word boundaries; manual Find/Replace wins; ReDoS guard) ──► Find/Replace
  └─ 6. Non-sensitive & CE-unlocked only ──► DictationStats (7-day rolling + mode split) + Local History + async pending dict flush
```

- **Lexicon generation:** `scripts/build_bangla_lexicon.py` deterministically compiles OpenBangla + LibreOffice `bn_BD` + HermitDave FrequencyWords into `150,230` valid words (`89,851` stems + `60,379` generated productive nominal & Bangladeshi colloquial verbal inflections) plus `29,724` spoken frequency entries.
- **Loanword & Banglish generation:** `scripts/build_bangla_loan_and_phonetic.py` and `data/loanspell/gen_java.py` compile CMUdict-consonant-verified + Aksharantar data deterministically (`20,607` loanwords + `25,074` Shift-free Banglish entries).
- **Context LM (`RBLM v3`, `FORMAT_VERSION=3`) generation:** `scripts/build_bangla_context_lm.py` compiles OPUS OpenSubtitles (`bn` v2018 + v2024), Leipzig `ben_wikipedia_2021_300K` + `ben_news_2020_300K` (CC-BY 4.0), and Bangladeshi spoken transcripts (`OpenSLR-53`, CC-BY-SA 4.0) strictly against the `150,230`-word lexicon into `GboardRamblerBanglaLMData.java` (`32,768` words, `160,000` bigrams, `64,000` skip-bigrams, `104,003` high-gain trigrams, `1,663` compound merges, and `42` `csebuetnlp/banglabert_generator`-calibrated zero-FP confusable edges; `1,114,780 B` / `~1.06 MB` gzip, pure Java, zero pretrained weights shipped).
- **Code-Switch Viterbi CRF (`RBCS v1`) & Auto-Punctuation CRF (`RBPN v1`) training:** `scripts/train_codeswitch_tagger.py` trains `GboardRamblerCodeSwitchData.java` (`8,192` char buckets, `1,500` lexical priors, `2×2` transitions, `8,864 B` gzip, `99.98%` dev accuracy, `0.030%` Pure-EN FP) using OpenSubtitles `en` samples + Banglish/Mixed corpora; `scripts/train_bangla_punctuation.py` trains `GboardRamblerPunctuationData.java` (`3,072` boundary words, `1,024` suffix buckets, `24` dense features, `35,124 B` gzip) on 500k+ punctuated sentences from Leipzig News 2020 + Wikipedia + OpenSubtitles.

---

## Fail-Closed Safety & Privacy Architecture

- **Patch time & bytecode safety:** SHA-256 fingerprint sweeps, exact anchor/register traces, register-bound & register-aliasing guards, wide-register clobber checks, immediate `move-result-object` verification, `findLeadingInvokeInsertIndex` protection, non-static & abstract/concrete method disambiguation, and `invoke-static/range` emission abort immediately (exit status `2` in standalone CLI; `PatchException` in Morphe) rather than guessing or emitting unverifiable Dalvik bytecode.
- **Runtime input isolation, Direct Boot CE safety & resilience:** Password, PIN, OTP, number-password, and incognito fields (`IME_FLAG_NO_PERSONALIZED_LEARNING`) bypass Bangla script conversion, Auto-Punctuation, Auto-Learn, Personalized Strip 2.0 (`@mentions`, `#hashtags`, `/commands`, `/snippets`, dynamic macros), Calculator 2.0 (`GboardCalculatorSafety.isSensitiveEditor`), typing stats, dictation stats, and local dictation history. Sensitive/PII stores (`RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull`) strictly require unlocked credential-encrypted (CE) storage and never fall back to unencrypted device-protected (DE) storage under Direct Boot. Slash-command/hashtag learning rejects URLs, mid-word slashes, multi-segment paths, `//comment`, and `/.env`; user regex Find/Replace rules enforce length limits, paren-depth nested-quantifier rejection, and a 200k-step `BoundedCharSequence` ReDoS guard; Clipboard Drag-to-Reorder executes a ref-counted atomic two-phase non-colliding temporary-timestamp swap with rollback safety; and `RamblerBackupManager.importJson` enforces a `5 MB` cap while excluding dictation stats and local history.
- **Updater isolation:** `RamblerAutoUpdater` enforces single-flight download locking, clock-rollback-safe auto-checks, HTTPS requests exclusively to `api.github.com/repos/muhib-karim/Rambler-Bangla/` and `github.com/muhib-karim/Rambler-Bangla/releases/download/` (plus GitHub CDN redirects checked per hop), depth/escape-aware JSON parsing, and exact `SHA256SUMS.txt` digest verification before installation.

---

## CI & Verification Suites

| Suite | Scope |
| --- | --- |
| **Python Unit Tests (`tests/python/`)** | `169` stdlib unit tests covering helper logic, AXML UTF-16 safety, lexicon/loanword/`RBLM v3` LM generators, benchmark schema & 12-gate scorer (`test_score_production_benchmark.py`), metadata/version parity, README/Pages integrity (`test_docs_homepage.py`), workflow SHA pinning, and privacy/hygiene guards (`test_release_metadata.py`) |
| **Production Dictation Benchmarks (`RamblerProductionBenchmarkV37Test` & `RamblerProductionBenchmarkV38Test`)** | `RamblerProductionBenchmarkV37Test` (`953` baseline regression cases) + `RamblerProductionBenchmarkV38Test` (`2,653` deterministic cases = `2,300` curated C1–C14 + `353` locked `tests/dictation/bangla_eval.jsonl` gold lines) covering Pure Bangla, Mixed (`RBCS v1`), English passthrough, protected spans, Bangla ITN, Auto-Punctuation (`RBPN v1`), Spoken Edit Commands, BD colloquial verbs, `RBLM v3` trigrams/merges/homophones, contractions, loanwords/G2P, morphophonemics, NFC/well-formedness/idempotency, and real-device regressions |
| **Gradle Patch & Extension Suites** | `:patches:verifyGboardCapabilityWiring`, `:patches:test` Dexlib2/contract checks, `:extensions:calculator:testDebugUnitTest` + `lintDebug`, `:extensions:extension:testDebugUnitTest` (`advancedvoice.*`, `rambler.*`, `settings.*`, `swiftkey.*`), `:extensions:rambler-enhancements:testDebugUnitTest` (unit + Robolectric), and `lintDebug` |
| **Legacy Static Suite (`tests/run_tests.sh`)** | `22` checks building a zero-Google synthetic APK (`fixtures/`), running 51 policy assertions, patching, verifying fail-closed negative exits, v2 signing, astral-label AXML round-trips, and `scripts/verify_apk.sh` |
| **Manual Emulator Smoke (`android-smoke.yml`)** | KVM API 35 emulator install (HTTPS-only `--proto =https`), `RamblerEnhancementsActivity` registration check, ART `cmd package compile -m verify -f` + `VerifyError` logcat gate, and live IME activation check |

---

## Legacy Gboard 18.3.1 Standalone Pipeline

For Gboard `18.3.1.977415014 beta`:

1. `standalone-patcher/dex_patch.py` disassembles `classes*.dex` via `baksmali`, sweeps all unescaped `const-string` values against SHA-256 fingerprints in `fingerprints/gboard-18.3.1.json`, verifies cleanup-builder and prompt-owner anchors, and traces `{ENABLED_LANGUAGES}` dataflow.
2. Hooks call `extension-src/.../GboardRamblerLiteScriptRuntime` (`selectHinglishOverrideRule`, `rewriteCleanupPromptScriptGate`), leaving stock strings intact as fail-safe inputs.
3. Only modified DEX files are reassembled with `smali`; the extension DEX is appended as the next `classesN.dex`, leaving output unsigned until the builder signs it. `rename/` handles package-identity rewrites for side-by-side installs.
