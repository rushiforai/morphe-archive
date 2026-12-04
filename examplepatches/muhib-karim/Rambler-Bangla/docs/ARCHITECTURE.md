# Architecture

Rambler Bangla runs two complementary tracks built around the same **fail-closed** contract:

1. **Primary `v34.x` Morphe 2.1 Suite (`patches/`, `extensions/` — Gboard `18.5.4`)** — 60 composable Kotlin/Dexlib2 patches plus 3 `.rve` Java extensions (`gboard-patches.rve`, `calculator.rve`, `rambler-enhancements.rve`).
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
  - Packages `patches-<version>.mpp` and generates `patches-list.json` (`60` patches).
- **`extensions/extension/` (`gboard-patches.rve`):**
  - Hosts Gboard UI/feature runtimes, `Patches` settings UI (`GboardPatchesSettingsActivity`), shared preferences bridge (`GboardRamblerKeyboardPrefs`), `SwiftKey Mode` (`GboardSwiftKeyRuntime`, `GboardSwiftKeySettings`, `GboardSwiftKeyTypingStats`), Rambler battery/rotation stock policies, and full bundle export/import (`GboardMigrationBundle`, `GboardMigrationCoordinator`).
- **`extensions/rambler-enhancements/` (`rambler-enhancements.rve`):**
  - Hosts the Bengali dictation/orthography engine, Auto-Learn From Fixes (`RamblerLearnedFixes`, `RamblerLearnedFixesTracker`), `MUSE_STATS` & Contacts biasing bridges (`RamblerMuseStatsBridge`, `RamblerContactsRuntime`), native strip integration (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `RamblerSwiftKeyStripCase`, `RamblerSwiftKeyShortcutsStore`), Hex waveforms (API 33+ and legacy API 29–32 host), Dictation Haptics (`RamblerDictationHaptics`), portable JSON Backup/Restore (`RamblerBackupManager`), depth-safe SHA-256 GitHub updater (`RamblerAutoUpdater`), and `RamblerEnhancementsActivity`.
- **`extensions/calculator/` (`calculator.rve`):**
  - Standalone inline calculator keyboard extension.

---

## Bangla Voice & Orthography Pipeline

```text
Mic tap / Keyboard change
  └─ syncActiveGboardKeyboard() ──► GboardRamblerScriptFix + GboardRamblerLiteScriptRuntime
        ├─ English (US) / bn-Latn ─► Keep English / phonetic Latin untouched
        ├─ বাংলা (bn-BD / bn-IN)   ─► Live Gemini Bangla Academy prompt + Pure Bangla commit path
        └─ abc → বাংলা (bn-XU)     ─► Live Mixed prompt + clause-aware sentence classifier

Voice commit (RamblerTextPipeline.processCommitText)
  ├─ 1. Sensitive/incognito guard (EditorInfo password / IME_FLAG_NO_PERSONALIZED_LEARNING)
  ├─ 2. GboardRamblerScriptFix.processVoice()
  │     ├─ Protected spans (#hashtags, @handles, URLs, emails, times like 5pm, alphanumeric codes)
  │     ├─ GboardRamblerSentenceLang (Pure vs Mixed clause boundary classifier + 25,069 Banglish entries + Mixed enclitics)
  │     ├─ GboardRamblerLoanSpell + GboardRamblerEnglishG2P + GboardRamblerPhoneticDecoder
  │     │     (overrides + 20,663 CMU/Aksharantar loanwords + contractions + beam decoder + compound English G2P)
  │     └─ GboardRamblerBanglaNormalizer + GboardRamblerBanglaLexicon + GboardRamblerBanglaLM
  │           (144,346 words; L1–L4 + voicing + calendar repair; 32,768-word / 160,000-bigram Context LM;
  │            curated loanword & user-dictionary guards; Bengali dari & Pure Bangla ০-৯ numerals)
  ├─ 3. transformText() ──► Voice Snippets ──► Auto-Learn Fixes (manual Find/Replace wins) ──► Find/Replace
  └─ 4. Non-sensitive only ──► DictationStats (Unicode cluster WPM) + Local History + Pending dict flush
```

- **Lexicon generation:** `scripts/build_bangla_lexicon.py` deterministically compiles OpenBangla + LibreOffice `bn_BD` + HermitDave FrequencyWords into `144,346` valid words (`89,851` stems + `54,495` generated morphophonemic inflections) plus `29,724` spoken frequency entries.
- **Loanword & Banglish generation:** `scripts/build_bangla_loan_and_phonetic.py` and `data/loanspell/gen_java.py` compile CMUdict + Aksharantar data deterministically (`20,663` loanwords + `25,069` Banglish words).
- **Context LM generation:** `scripts/build_bangla_context_lm.py` compiles OPUS OpenSubtitles + Leipzig `ben_wikipedia_2021_300K` strictly against the `144,346`-word lexicon into `GboardRamblerBanglaLMData.java` (`32,768` words, `160,000` quantized bigrams).

---

## Fail-Closed Safety & Privacy Architecture

- **Patch time:** SHA-256 fingerprint sweeps and exact anchor/register traces abort immediately (exit status `2` in standalone CLI; `PatchException` in Morphe) rather than guessing on an unsupported Gboard build.
- **Runtime input isolation:** Password, PIN, OTP, number-password, and incognito fields (`IME_FLAG_NO_PERSONALIZED_LEARNING`) bypass Bangla script conversion, Auto-Learn tracking, Auto-Learn application, `@mention` learning/suggestions, typing stats, dictation stats, and local dictation history. Dictation stats and local history are never included in JSON backups.
- **Updater isolation:** `RamblerAutoUpdater` allows HTTPS requests only to `api.github.com/repos/muhib-karim/Rambler-Bangla/` and `github.com/muhib-karim/Rambler-Bangla/releases/download/` (plus GitHub CDN redirects after checking release host/path), parses top-level JSON fields with a depth/escape-aware scanner, and refuses installation without a matching digest in `SHA256SUMS.txt`.

---

## CI & Verification Suites

| Suite | Scope |
| --- | --- |
| **Python Unit Tests (`tests/python/`)** | Helper logic, AXML UTF-16 safety, lexicon/loanword generators, metadata/version parity, README/Pages integrity (`test_docs_homepage.py`), workflow SHA pinning, and privacy/hygiene guards (`test_release_metadata.py`) |
| **Gradle Patch & Extension Suites** | `:patches:verifyGboardCapabilityWiring`, `317` `:patches:test` Dexlib2/contract checks, `:extensions:calculator:testDebugUnitTest`, `:extensions:extension:testDebugUnitTest`, `:extensions:rambler-enhancements:testDebugUnitTest` (unit + Robolectric), and `lintDebug` |
| **Legacy Static Suite (`tests/run_tests.sh`)** | `22` checks building a zero-Google synthetic APK (`fixtures/`), running 51 policy assertions, patching, verifying fail-closed negative exits, v2 signing, astral-label AXML round-trips, and `scripts/verify_apk.sh` |
| **Manual Emulator Smoke (`android-smoke.yml`)** | KVM API 35 emulator install, ART `cmd package compile -m verify -f`, and live IME activation check |

---

## Legacy Gboard 18.3.1 Standalone Pipeline

For Gboard `18.3.1.977415014 beta`:

1. `standalone-patcher/dex_patch.py` disassembles `classes*.dex` via `baksmali`, sweeps all unescaped `const-string` values against SHA-256 fingerprints in `fingerprints/gboard-18.3.1.json`, verifies cleanup-builder and prompt-owner anchors, and traces `{ENABLED_LANGUAGES}` dataflow.
2. Hooks call `extension-src/.../GboardRamblerLiteScriptRuntime` (`selectHinglishOverrideRule`, `rewriteCleanupPromptScriptGate`), leaving stock strings intact as fail-safe inputs.
3. Only modified DEX files are reassembled with `smali`; the extension DEX is appended as the next `classesN.dex`, leaving output unsigned until the builder signs it. `rename/` handles package-identity rewrites for side-by-side installs.
