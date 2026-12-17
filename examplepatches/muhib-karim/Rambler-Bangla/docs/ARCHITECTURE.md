# Architecture

Rambler Bangla runs two complementary tracks built around the same **fail-closed** contract:

1. **Primary `v40.x` Morphe 2.6 Suite (`patches/`, `extensions/` — Gboard `18.5.4`)** — 70 composable Kotlin/Dexlib2 patches plus 3 `.rve` Java extensions (`gboard-patches.rve`, `gboard-calculator.rve`, `rambler-enhancements.rve`).
2. **Legacy Standalone Smali Track (`legacy/standalone-patcher/`, `legacy/extension-src/` — Gboard `18.3.1`)** — hash-verified Python smali patcher and pure-Java policy runtime.

## Contents

- [Morphe 2.6 Suite (`patches/` & `extensions/`)](#morphe-26-suite-patches--extensions)
- [Bangla Voice & Orthography Pipeline](#bangla-voice--orthography-pipeline)
- [Fail-Closed Safety & Privacy Architecture](#fail-closed-safety--privacy-architecture)
- [CI & Verification Suites](#ci--verification-suites)
- [Legacy Gboard 18.3.1 Standalone Pipeline](#legacy-gboard-1831-standalone-pipeline)

---

## Morphe 2.6 Suite (`patches/` & `extensions/`)

- **`patches/` (Kotlin / Dexlib2):**
  - Target binding & capability wiring (`:patches:verifyGboardCapabilityWiring`, `patches/src/main/resources/gboard/gboard-port-product-catalog.json`) ensure hooks resolve exact Gboard 18.5.4 targets before generating bytecode.
  - Combines Rambler Bangla patches (`RamblerBanglaPatches.kt`, `NlMorpheGboardPatches.kt`, `RowSwipeUndoPatch.kt`, `RamblerVoiceOrbPatch.kt`) with `Gboard-patches` (`v4.7.0`, 49 patches including Second Toolbar Row, Snippets & Scripts QuickJS-NG v0.18.0, Hide Long-Press Accents, and Stable Emoji Fast-Access Row), `gboard-rambler-enhancements` (`v1.3.8–v2.0`, 7 patches + dynamic bytecode resolver), and `PixelBoard` (`v1.4.0`, 4 dynamic patches: Unlimited Undo History, Unlimited Translate, Inline Spell Checker Chips, TalkBack Features Menu Fix).
  - Hardened bytecode emitters (`resolveItemTouchCallbackBaseMethods` separating concrete `onSelectedChanged` from abstract `onSwiped`, stock `onSelectedChanged`/`clearView` wrapping, `isAmoledDarkKeyboardEnabled` idempotency detection, wide-register clobber & register-aliasing guards, `invoke-*-range` resolver support, trailing bare smali label `nop` guards for Morphe 2.6.0, `findLeadingInvokeInsertIndex` move-result safety, AccessPoint constructor wrapping preserving `p1`, and bit-preserving `NO_IME_PICKER` masking).
  - Packages `patches-<version>.mpp` and generates `patches-list.json` (`70` patches). Dead legacy directories (`scripts/neural/`, `morphe-patch/`, and `integration/`) and dead MP4/retired Voice Orb assets have been removed from the repository.
- **`extensions/extension/` (`gboard-patches.rve`):**
  - Hosts Gboard UI/feature runtimes (`Second Toolbar Row` + Material 3 Expressive sliders, `Snippets & Scripts` floating panel with QuickJS-NG `v0.18.0` + 34 Host APIs (incl. `showSingleChoice`/`showMultiChoice` interactive `GboardScriptChoiceDialog`) + restored classic `GboardTopRowSwipeRuntime` top-row horizontal swipe, `Hide Long-Press Accents`, `Custom Clipboard Columns 1–10`, `GboardUnlockRestart`, `GboardTranslateRuntime` UTF-8/Bangla chunking, `GboardFeaturesMenuAccessibilityRuntime`, `GboardRowSwipeUndoSettingsFeature`), the upgraded `Patches` settings UI (`GboardPatchesSettingsFeatureRegistry`, `GboardPatchesSettingsActivity`, live Direct-Boot-safe status badges, named `SubSection`s, `GboardRamblerUpdatesSettingsFeature` 1-tap App Updates in **System & Preferences**, `GboardSettingsSearchIndexData` covering `66` paths / `266` entries, `GboardRamblerEnhancementsSettingsFeature` Quick Hub under **Rambler & Voice**, **AMOLED Dark Keyboard** under **Appearance & Theme**, **Hide launcher icon** under **System & Preferences**, and **Personalized Strip 2.0** under **Keyboard**), shared preferences bridge (`GboardRamblerKeyboardPrefs`), `SwiftKey Mode` (`GboardSwiftKeyRuntime`, `GboardSwiftKeySettings`, `GboardSwiftKeyTypingStats`), Rambler battery/rotation (`2500 ms` grace) stock policies, and full bundle export/import (`GboardMigrationBundle`, `GboardMigrationCoordinator`).
- **`extensions/rambler-enhancements/` (`rambler-enhancements.rve`):**
  - Hosts the 3-mode deterministic Bengali orthography, phonetic decoder, derivational + Germanic hard-G English G2P, **`RBLM v5`** trigram + compound-merge + BanglaBERT-calibrated Context LM (`GboardRamblerBanglaLM`, `GboardRamblerBanglaLMData`), always-on **`RBLR v2`** Loanword Repair (`GboardRamblerLoanRepair`, `GboardRamblerLoanRepairData`), Pure-Java **Leak-Free Code-Switch Viterbi CRF (`RBCS v2`)** (`GboardRamblerCodeSwitchModel`, `GboardRamblerCodeSwitchData`), Pure-Java **True 4-State PyTorch Viterbi Auto-Punctuation CRF (`RBPN v2`)** (`GboardRamblerPunctuation`, `GboardRamblerPunctuationData`), expanded **Spoken Bangla ITN** (`GboardRamblerBanglaITN`), and **Precision-Guarded Spoken Edit Commands** (`GboardRamblerSpokenCommands`) — packed into compact flat primitive arrays (`CompactAsciiWordSet`, `CompactUtf8Map`, `CompactUtf8ValueSet`, `CompactIntListIndex`, and `-127.6 KB` lossless GZIP+Base64 DEX compression in `GboardRamblerEnglishWords` and `GboardRamblerTier1`) reducing retained offline ML heap by **57%** (`33.40 MB → 14.43 MB`, `>350K` objects → `~45` flat arrays).
  - Hosts the modular text pipeline (`RamblerTextPipeline`, `RamblerRegexSafety`, `RamblerRulesStore`, `RamblerDictationHistoryStore`), interactive **Live Dictation Playground** (`RamblerPlaygroundSection`), **AI Studio 2.0 & Orb Mode 3.1 — Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb** (`RamblerVoiceOrbRuntime`, `RamblerFloatingVoiceToolbarView`, `RamblerRadialWheelView`, `RamblerBorderWaveformRenderer`, `RamblerAiBrandWaveformRenderer.OrbBrandAnimator`, `RamblerVoiceOrbLanguageBridge`, live Light/Dark/AMOLED keyboard theme sync, Full-Bar Toolbar Glow, Auto-Hide Smart Dynamic Split Wings `[ ⌫ ]` & `[ ↵ ]` Enter driven by idempotent `onUpdateSelection` / `onViewClicked` / `onShowInputRequested` Smali hooks + 1-IPC `InputConnection` probing, `OrbEdgeHandleView` Swipe-to-Edge Side-Dock Handle, `20%–95%` Idle Dim Level Slider, 8-button Long-Press & Drag Reorderable Toolbar with customizable `⚙` Settings gear defaulting to normal Gboard Settings, `185 ms` GTA 5 Radial Wheel with top-split `11 o'clock` Toolbar + `1 o'clock` Settings, `6 o'clock + Langs` wedge launching native `android.view.inputmethod.action.IME_LANGUAGE_SETTINGS`, live EN/Bangla voice command feedback chips, optional `↩ Undo` / `↵ Enter` radial wedges, plus dynamic `DefaultRamblerUiManager` bottom-popup suppression & `onComputeInsets` region hooks), **AccessPointsBar Legacy Drag-Remove & Live Style Sync** (`GboardAccessPointsMenuPatch` guarding `AccessPointsBar.h()` and injecting `morpheSyncMenuStyle(ZZ)V` + `Lmwv.morpheSyncBarStyle()V`), **Personalized Strip 2.0** (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `RamblerStripMacroResolver`, `RamblerStripManagerDialog`), **Fix & Learn 2.0** (`RamblerFixAndLearnDialog`, `RamblerLearnedFixes`, `RamblerLearnedFixesTracker`), **Dictation Insights 2.0** (`RamblerDictationStats`, `RamblerStatsCardView`), **5 procedural 44.1 kHz Dictation Sounds & enhanced haptics** (`RamblerDictationSounds`, `RamblerDictationHaptics`), **Per-Language Custom Instructions & Strict Name Guard** (`RamblerCustomInstructionRules`), bidirectional `MUSE_STATS` & Contacts biasing bridges (`RamblerMuseStatsBridge`, `RamblerContactsRuntime`), atomic two-phase image clipboard reorder (`RamblerClipboardReorderRuntime`), unified lazy zero-alloc **`RamblerWaveformEngine`** + **`RamblerFullAreaWaveformRenderer`** + **`RamblerAiBrandWaveformRenderer`** (29 Listening + 27 Processing = 56 styles browsed through 3 live visual tile galleries — **`RamblerFullAreaStyleGridView`** for 15 Full-Area Studio LED Matrix/Luminous Plasma/3D Particle Sphere styles + **`RamblerVisualStyleGridView`** for 5 AI Themes & all Classic/Stock visualizers — across full keyboard bar, Floating Toolbar pill & Orb perimeter, 280 ms Commit Sweep, `reduceMotion`-aware across Android 10–16, pinned `RamblerWaveformPreviewView` + stage toggle pills), Direct-Boot CE-safe `5 MB`-capped JSON Backup/Restore (`RamblerBackupManager`), single-flight SHA-256 GitHub updater (`RamblerAutoUpdater`), and `RamblerEnhancementsActivity` with Live Hub Settings Search & 2×2 style/color combo cards.
- **`extensions/calculator/` (`gboard-calculator.rve`):**
  - Standalone inline **Calculator 2.0** extension (`GboardCalculatorEngine`, `GboardCalculatorSafety` fail-closed password/PIN/incognito guard, `GboardCalculatorSuggestion` supporting `%`, bounded `^`, digit-grouping commas & Bengali `০-৯` numerals, `GboardCalculatorSuggestionView` with Direct-Boot-safe AMOLED `#000000` pill styling, and `GboardCalculatorText` Bengali localization).

---

## Bangla Voice & Orthography Pipeline

```text
Mic tap / Keyboard change
  └─ syncActiveGboardKeyboard() ──► GboardRamblerScriptFix + GboardRamblerLiteScriptRuntime
        ├─ English (US) / bn-Latn ─► Keep English / phonetic Latin untouched
        ├─ বাংলা (bn-BD / bn-IN)   ─► Live Gemini Bangla Academy prompt + Pure Bangla commit path
        └─ abc → বাংলা (bn-XU)     ─► Live Mixed prompt + RBCS v2 leak-free Viterbi code-switch classifier

Voice commit (RamblerTextPipeline.processCommitText — also traceable live in RamblerPlaygroundSection)
  ├─ 1. Sensitive/incognito guard (EditorInfo password / IME_FLAG_NO_PERSONALIZED_LEARNING)
  ├─ 2. GboardRamblerScriptFix.processVoice() (100% offline, <1 ms mean, 14.43 MB flat arrays, zero native .so)
  │     ├─ Protected spans (#hashtags, @handles, TLD-verified URLs, emails, times like 5pm, alphanumeric codes like v40.16.0/500mg/mp3)
  │     ├─ GboardRamblerSentenceLang + GboardRamblerCodeSwitchModel (RBCS v2 Viterbi CRF: 8,192 char buckets, 1,500 lexical priors, 2x2 transitions, 13.5 KB gz)
  │     ├─ GboardRamblerLoanSpell + GboardRamblerLoanRepair (RBLR v2: 16,412 zero-FP pairs) + GboardRamblerEnglishG2P + GboardRamblerPhoneticDecoder
  │     │     (compressed Tier1 2,264 pairs + 20,607 CMUdict-verified loanwords + contractions + beam decoder + derivational/Germanic hard-G G2P)
  │     ├─ GboardRamblerBanglaNormalizer + GboardRamblerBanglaLexicon + GboardRamblerBanglaLM (RBLM v5)
  │     │     (150,887 words incl. Bangladeshi colloquial verbal paradigms; 40 Bangla Academy spellings + voicing/verb-জে/অ্যাজ/ংএর repair;
  │     │      32,768 vocab / 160,000 bigrams / 64,000 skip-bigrams / 112,640 trigrams / 1,809 compound merges [1.07 MB gz];
  │     │      116 csebuetnlp/banglabert_generator-calibrated zero-FP confusable edges + 63 homophone groups + 2-best Viterbi)
  │     └─ GboardRamblerBanglaITN (fractional & standard clock times, scale-bearing taka currency, decimals, percentages, Bengali dates, >=5 spoken phone/OTP digits)
  │           + Bengali dari, numbered-list dot guard & Pure Bangla ০-৯ numerals
  ├─ 3. GboardRamblerPunctuation (RBPN v2 True 4-State PyTorch Viterbi CRF: NONE/COMMA/DARI/QMARK, 79.4 KB gz, 5-word window, Smart / Dari-only, non-final >512-char chunk guard, idempotent)
  ├─ 4. GboardRamblerSpokenCommands (prose-guarded new line / new paragraph / delete last word + Bangla aliases)
  ├─ 5. transformText() ──► Voice Snippets ──► Auto-Learn Fixes (whole-word boundaries; manual Find/Replace wins; ReDoS guard) ──► Find/Replace
  └─ 6. Non-sensitive & CE-unlocked only ──► DictationStats (7-day rolling + mode split) + Local History + async pending dict flush
```

- **Lexicon generation:** `scripts/build_bangla_lexicon.py` deterministically compiles OpenBangla + LibreOffice `bn_BD` + HermitDave FrequencyWords into `150,887` valid words (`90,429` stems + `60,458` generated productive nominal & Bangladeshi colloquial verbal inflections; `293,446 B` gzip prefix-delta) plus `31,853` spoken frequency entries (`153,799 B` gzip).
- **Loanword, Banglish & Loanword-Repair (`RBLR v2`) generation:** `scripts/build_bangla_loan_and_phonetic.py` and `data/loanspell/gen_java.py` compile CMUdict-consonant-verified + Aksharantar data deterministically (`20,607` loanwords + `25,074` Shift-free Banglish entries); `scripts/build_bangla_loan_repair.py` generates `GboardRamblerLoanRepairData.java` (`16,412` zero-FP Bengali-script loanword repair pairs across `3,583` canonical targets; `100,907 B` gzip).
- **Context LM (`RBLM v5`) generation:** `scripts/build_bangla_context_lm.py` compiles OPUS OpenSubtitles (`bn` v2018 + v2024), Leipzig `ben_wikipedia_2021_300K` + `ben_news_2020_300K` (CC-BY 4.0), and Bangladeshi spoken transcripts (`OpenSLR-53`, CC-BY-SA 4.0, plus spoken BD YouTube/dialect lines) strictly against the `150,887`-word lexicon into `GboardRamblerBanglaLMData.java` (`32,768` words, `160,000` bigrams, `64,000` skip-bigrams, `112,640` high-gain trigrams, `1,809` compound merges, and `116` `csebuetnlp/banglabert_generator`-calibrated zero-FP confusable edges; `1,125,288 B` / `~1.07 MB` gzip, pure Java, zero pretrained weights shipped).
- **Code-Switch Viterbi CRF (`RBCS v2`) & Auto-Punctuation CRF (`RBPN v2`) training:** `scripts/train_codeswitch_tagger.py` trains `GboardRamblerCodeSwitchData.java` with strict train/dev vocabulary isolation (`8,192` char buckets, `1,500` lexical priors, `2×2` transitions, `13,549 B` gzip, `99.73%` held-out accuracy, `0.024%` Pure-EN FP) using OpenSubtitles `en` samples + Banglish/Mixed corpora; `scripts/train_bangla_punctuation.py` trains `GboardRamblerPunctuationData.java` as a true 4-state PyTorch linear-chain Viterbi CRF (`3,584` boundary words, 5-word window, `1,024` suffix buckets, `32` dense features, `79,373 B` gzip) on 500k+ punctuated sentences from Leipzig News 2020 + Wikipedia + OpenSubtitles.

---

## Fail-Closed Safety & Privacy Architecture

- **Patch time & bytecode safety:** SHA-256 fingerprint sweeps, exact anchor/register traces, register-bound & register-aliasing guards, wide-register clobber checks, immediate `move-result-object` verification, `findLeadingInvokeInsertIndex` protection, non-static & abstract/concrete method disambiguation, and `invoke-static/range` emission abort immediately (exit status `2` in standalone CLI; `PatchException` in Morphe) rather than guessing or emitting unverifiable Dalvik bytecode.
- **Runtime input isolation, Direct Boot CE safety & resilience:** Password, PIN, OTP, number-password, and incognito fields (`IME_FLAG_NO_PERSONALIZED_LEARNING`) bypass Bangla script conversion, Auto-Punctuation, Auto-Learn, Personalized Strip 2.0 (`@mentions`, `#hashtags`, `/commands`, `/snippets`, dynamic macros), Calculator 2.0 (`GboardCalculatorSafety.isSensitiveEditor`), typing stats, dictation stats, and local dictation history. Sensitive/PII stores (`RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull`) strictly require unlocked credential-encrypted (CE) storage and never fall back to unencrypted device-protected (DE) storage under Direct Boot. Slash-command/hashtag learning rejects URLs, mid-word slashes, multi-segment paths, `//comment`, and `/.env`; user regex Find/Replace rules enforce length limits, paren-depth nested-quantifier rejection, and a 200k-step `BoundedCharSequence` ReDoS guard; Clipboard Drag-to-Reorder executes a ref-counted atomic two-phase non-colliding temporary-timestamp swap with rollback safety; and `RamblerBackupManager.importJson` enforces a `5 MB` cap while excluding dictation stats and local history.
- **Updater isolation:** `RamblerAutoUpdater` enforces single-flight download locking, clock-rollback-safe auto-checks, HTTPS requests exclusively to `api.github.com/repos/muhib-karim/Rambler-Bangla/` and `github.com/muhib-karim/Rambler-Bangla/releases/download/` (plus GitHub CDN redirects checked per hop), depth/escape-aware JSON parsing, and exact `SHA256SUMS.txt` digest verification before installation.

---

## CI & Verification Suites

| Suite | Scope |
| --- | --- |
| **Python Unit Tests (`tests/python/`)** | `232` stdlib unit tests covering helper logic, AXML UTF-16 safety, lexicon/loanword/`RBLM v5` LM generators, V37–V40 benchmark schema & gate scorers, live stats card (`test_stats_card.py`), Orb E2E guards (`test_orb_e2e.py`), metadata/version parity, README/Pages integrity (`test_docs_homepage.py`), workflow SHA pinning, and privacy/hygiene guards (`test_release_metadata.py`) |
| **Production Dictation Benchmarks (`V37`–`V40`, `6,726` cases)** | `RamblerProductionBenchmarkV37Test` (`953` baseline cases) + `RamblerProductionBenchmarkV38Test` (`2,653` deterministic cases = `2,300` curated C1–C14 + `353` locked `tests/dictation/bangla_eval.jsonl` gold lines) + `RamblerProductionBenchmarkV39Test` (`120` spoken BD cases) + `RamblerProductionBenchmarkV40Test` (`3,000` real-world noisy BD ASR cases) verifying `46/46` hard gates (`0.00%` pure-English FP, `100%` NFC/well-formed/idempotent, `<1 ms` mean latency) alongside `RamblerDexAbiVerificationTest` and `RamblerWaveformStylesTest` |
| **Gradle Patch & Extension Suites** | `:patches:verifyGboardCapabilityWiring`, `:patches:test` Dexlib2/contract checks, `:extensions:calculator:testDebugUnitTest` + `lintDebug`, `:extensions:extension:testDebugUnitTest` (`advancedvoice.*`, `rambler.*`, `settings.*`, `swiftkey.*`), `:extensions:rambler-enhancements:testDebugUnitTest` (unit + Robolectric), and `lintDebug` |
| **Legacy Static Suite (`tests/run_tests.sh`)** | `22` checks building a zero-Google synthetic APK (`legacy/fixtures/`), running 51 policy assertions, patching, verifying fail-closed negative exits, v2 signing, astral-label AXML round-trips, and `scripts/verify_apk.sh` |
| **Live Android 15 KVM Emulator Gates (`android-smoke.yml` & `orb-e2e.yml`)** | KVM API 35 emulator install (draft or published release tag, verified against `SHA256SUMS.txt`), `RamblerEnhancementsActivity` registration check, ART `cmd package compile -m verify -f` + `VerifyError` logcat gate, `<512 MB` PSS memory check, and `scripts/orb_e2e.py` end-to-end UI verification of AI Studio 2.0 & Orb (Auto-Hide Split Wings, same-cursor tap wake, Idle Dim Slider, Side-Dock Handle, Top-Split Toolbar/Settings Wheel, Toolbar `⚙` Settings & Reset Order, Language Hold → `+ Langs`, and top-toolbar strip icon drag-to-remove & re-add) |

---

## Legacy Gboard 18.3.1 Standalone Pipeline

For Gboard `18.3.1.977415014 beta`:

1. `legacy/standalone-patcher/dex_patch.py` disassembles `classes*.dex` via `baksmali`, sweeps all unescaped `const-string` values against SHA-256 fingerprints in `legacy/fingerprints/gboard-18.3.1.json`, verifies cleanup-builder and prompt-owner anchors, and traces `{ENABLED_LANGUAGES}` dataflow.
2. Hooks call `legacy/extension-src/.../GboardRamblerLiteScriptRuntime` (`selectHinglishOverrideRule`, `rewriteCleanupPromptScriptGate`), leaving stock strings intact as fail-safe inputs.
3. Only modified DEX files are reassembled with `smali`; the extension DEX is appended as the next `classesN.dex`, leaving output unsigned until the builder signs it. `legacy/rename/` handles package-identity rewrites for side-by-side installs, and `legacy/tools-src/` holds the legacy signing helper sources.
