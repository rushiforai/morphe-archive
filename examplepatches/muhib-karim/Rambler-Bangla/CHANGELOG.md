# Changelog

All notable changes to Rambler Bangla. Dates are AEST/AEDT.

## [36.0.0] - 2026-12-04

**Systemic Mixed-mode (`abc → বাংলা`), compound English G2P, loan-table, voicing, and Bengali calendar foolproofing across the entire dictation pipeline.**

### Systemic Mixed-mode (`abc → বাংলা`) & compound English G2P
- **Iterative context wave, Tier-1/PhoneticDecoder classification & comma propagation (`GboardRamblerSentenceLang`, `GboardRamblerScriptFix`):** Moved `eta` to `BN_GRAM` (guarding all-caps `ETA`), added `mas`, `ken`, and 17 Bengali-English collisions to `CONTEXT`/`COLLISION_BANGLA` (guarding capitalized non-initial `Ken`), exempted all 12 Bengali month romanizations from mid-sentence capitalization demotion, replaced single-pass `T_CTX` lookup with fixed-point wave propagation (`eta na এসে` chain stability), promoted multi-collision (`10 mas 10 din`) and `we == 0` short comma clauses (`10 mas,`) inside strongly-Bangla sentences while preserving all English clauses, and wired `GboardRamblerEnglishG2P.isEnglishCompoundOrDerived`, `GboardRamblerTier1`, and `GboardRamblerPhoneticDecoder` into `classify()`.
- **Compound & derivational English G2P (`GboardRamblerEnglishG2P`, `GboardRamblerPhoneticDecoder`):** Tightened `PhoneticDecoder` `'c'` (`স` only before `e/i/y`, `ক` elsewhere, removed `'চ'`) and `'w'` (medial plain `ব` only) rules to block short-English false decodes (`colab→চলব`, `saw/show/blow→সব/বলব`), and added compound/derivational splitting, `-ear` vowel rules, and inflected-compound handling (`foolproof→ফুলপ্রুফ`, `foolproofing→ফুলপ্রুফিং`, `darkmode→ডার্কমোড`, `autolearn→অটোলার্ন`) with `Tier1`/`BanglishData` Banglish guards (`0` false hits across `26,247` native Banglish entries).

### Loan-table, lexicon voicing & calendar context repairs
- **Cleaned loanwords & Banglish calendar overrides (`scripts/build_bangla_loan_and_phonetic.py`, `GboardRamblerLoanSpell`, `GboardRamblerLoanTableData`, `GboardRamblerBanglishData`):** Synced `-ore`/`-oor`/`-ores`/`-oors`, `-ire`, and `আউআ→আওয়া` cleanups (`door/doors`, `core`, `gate`, `fire`, `ago`, `hours`, `release`), strengthened Aksharantar sanity penalties against spurious silent-`e` `ে` and hard-`g`/`-s` `জ`, blocked non-English leaks (`mas`, `doi`, `dei`, `kara`, `nie`), and added Bengali calendar & tech overrides (`bhadro→ভাদ্র`, `bhodro→ভদ্র`, `mash→মাস`, `foolproof`, `colab`, `openai`, `chatgpt`, `touchscreen`, `touchpad`) -> `20,663` loanwords and `25,069` Banglish entries.
- **Spoken-rank OOV voicing & calendar repairs (`scripts/build_bangla_lexicon.py`, `GboardRamblerBanglaLexicon`, `GboardRamblerBanglaNormalizer`):** Purged `8` zero-frequency OOV voicing traps (`জেটা`, `জেগুলো`, `পসন্দ`, `আজবে`, `আসকে`, `বলেস`, `রিলিস`, `শেজ` -> `144,346` valid words, `89,851` stems, `54,495` inflections, `29,724` spoken), added spoken-rank-gated single-char voicing repair (`মানুজ→মানুষ`, `অফিজ→অফিস`, `পুলিজ→পুলিশ`, `বাতাজ→বাতাস`, `আকাজ→আকাশ`, `শেজ→শেষ`), and added `fixBengaliCalendarContext` (`পৌষ মাজ` → `পৌষ মাস`, `শ্রাবণ, ভদ্র, আশ্বিন` → `ভাদ্র`, `জ্যৈষ্ঠ, আসার, শ্রাবণ` → `আষাঢ়`) while preserving `দাঁত মাজ`, `দাঁত মাজে`, `ভদ্র লোক`, `আমার আসার কথা`, and all `275` gold `bn` eval sentences (`0` alterations).

## [35.0.0] - 2026-12-04

**Foolproof Bangla & Mixed-mode voice spelling accuracy overhaul: Unicode NFC nukta alignment across all tables & decoders, Bangla Academy & modern `-ো` verb lexicon cleanup, guarded morphological & collision repairs, 3-letter VCe English G2P fix, ~7x faster cold-start preload, and boot/voice-start runtime synchronization.**

### Systemic Unicode NFC, lexicon & orthography accuracy
- **Systemic Unicode NFC nukta alignment (`GboardRamblerPhoneticDecoder`, `GboardRamblerEnglishG2P`, `GboardRamblerBanglaLexicon`, `GboardRamblerBanglaNormalizer`, `GboardRamblerScriptFix`, `GboardRamblerLoanSpell`, `GboardRamblerTier1`, `scripts/build_bangla_loan_and_phonetic.py`):** Converted all precomposed `\u09dc`/`\u09dd`/`\u09df` code points across runtime decoders, normalizer rules, Tier-1 overrides, and loan/Banglish generators to decomposed NFC (`ড়`, `ঢ়`, `য়`) matching the sorted UTF-8 lexicon, added `\u09bc` nukta handling to consonant classifiers and `repairSingleHomophoneInValid`, and stripped hasanta+ZWNJ artifacts while preserving `র‍্য` ZWJ.
- **Bangla Academy orthography cleanup & modern `-ো` verb coverage (`scripts/build_bangla_lexicon.py`, `scripts/build_bangla_context_lm.py`, `GboardRamblerBanglaLexiconData`, `GboardRamblerBanglaLMData`, `GboardRamblerBanglaNormalizer`):** Purged deprecated Bangla Academy roots/inflections (such as `জরুরী`, `সরকারী`, `গাড়ী`, `কাহিনী`, `ষ্টেশন`, `ব্যাক্তি`, `ব্যাবহার`, `ব্যাবসা`, `ব্যাবস্থা`, `ব্যাথা`) with suffix-aware canonical normalization, added frequency-aware OpenBangla variant filtering (`bn_BD` preference + semantic allowlist), added systemic `-ো` verb admission and everyday spoken forms (`এগুলো`, `বলো`, `বসো`, `করছো`, `বসি`, `খোলো`, `দুর্গাপুজো`, `পুজোয়`) -> `144,354` valid words (`89,856` stems + `54,498` inflections + `29,724` spoken entries) and `32,768`-word / `160,000`-bigram LM (`ও`/`এ` 1-char support).
- **Guarded morphological, homophone & Context LM repairs (`GboardRamblerBanglaLexicon`, `GboardRamblerBanglaLM`):** Removed incorrect `য়→জ` folding from `skeleton2` (`মেঝে→মেয়ে` fix), backfilled `l1Index` across all `144,354` valid words, added `repairExtraAakarAfterJofola`, `repairConjunctOmissionInValid` (`ত্ত→ত্ব`, `ন্ন→ন্য`, initial `্ব`), geminate `-চ্ছি`/`-চ্ছে` & `-তেচি/-চি` recovery, and morphophonemically guarded suffixes; added dental/retroflex/hasanta-guarded `skel3Index` (`isDentalRetroflexOrHasantaDiff`), symmetric `CONFUSABLE_GROUPS` (excluding `ভালো`/`ভাল`), and tightened Tier-B scoring.

### Pure Bangla, Mixed-mode collisions & English G2P
- **3-letter VCe English G2P fix & Pure/Mixed collision disambiguation (`GboardRamblerEnglishG2P`, `scripts/build_bangla_loan_and_phonetic.py`, `GboardRamblerLoanTableData`, `GboardRamblerBanglishData`, `GboardRamblerScriptFix`, `GboardRamblerSentenceLang`, `GboardRamblerLoanSpell`):** Fixed `isEOnlyVowelWord` so 3-letter VCe English words (`age`) transliterate naturally (`এজ` instead of `এজে`); synced `clean_cmu()` (`-শান→-শন`, `-y` `-ী→-ি`) and enforced final-segment consistency guards across `20,642` loanwords + `25,048` Banglish entries (`onek→অনেক`, `ajk→আজকে`); added LM-disambiguated Pure Bangla collision handling (`COLLISION_BANGLA`, `pickCollisionWord`, `loanTableDirect`, `peekNextBanglaWord` lookahead, `"er"` / `ta` / `ti` loanword attachment, `age/take/tar/din/rate/tai`) and `GboardRamblerScriptFix.EXCEPTIONS` Mixed-mode voting.

### Cold-start speed & runtime foolproofing
- **~7x faster cold-start & eager engine preload (`GboardRamblerBanglaLexicon`, `GboardRamblerBanglaLM`, `GboardRamblerLoanSpell`, `GboardRamblerSentenceLang`, `RamblerAtMentionStripRuntime`, `RamblerTextPipeline`, `RamblerSharedPatches`):** Replaced runtime per-chunk decode/regex loops with fast base64 LUTs, direct byte-array encoding, pre-cleaned tables, and eager `onInputViewStarted` async preload (cutting cold load from ~4.7s to ~0.66s on JVM benchmarks); added `onVoiceStart` active-layout sync, one-time boot Voice Dictionary sync, `\p{M}` combining-mark & Bengali dari (`।`/`॥`) snippet/auto-learn boundaries (`RamblerLearnedFixes`), and Bangla Academy prompt cues (`GboardRamblerLiteScriptRuntime`, `RamblerCustomInstructionRules`).

## [34.0.0] - 2026-12-03

**Systemic Bengali & Mixed-mode dictation accuracy overhaul, default-ON Bengali numerals with Settings toggle, and removal of user-facing raw-text diagnostics.**

### Systemic Bangla, Mixed-mode & loanword accuracy
- **Offline Statistical Bengali Context Language Model (`GboardRamblerBanglaLM`, `GboardRamblerBanglaLMData`, `scripts/build_bangla_context_lm.py`):** Compiles a compact quantized Stupid-Backoff unigram + bigram model (`32,768` authoritative words, `160,000` context bigrams, pure Java, zero native `.so` bloat) from OPUS OpenSubtitles (`bn` v2018 + v2024) and Leipzig Corpora Collection (`ben_wikipedia_2021_300K`), strictly filtered against the `144,558`-word Bengali lexicon to resolve homophones and matra slips by adjacent clause context (`করতে পাড়ে` → `করতে পারে`, `সাব কিছু` → `সব কিছু`, `আল্লাহর নেম` → `আল্লাহর নামে`, `বাংলা লেখ হয়েছে` → `বাংলা লেখা হয়েছে`) while preserving valid idioms and names (`নদীর পাড়ে`, `ডিম পাড়ে`, `জনি না আসলে`, `মৃতদেহ উদ্ধারে ব্যস্ত`).
- **Lexicon-guided Phonetic Beam Decoder & Rule-based English G2P (`GboardRamblerPhoneticDecoder`, `GboardRamblerEnglishG2P`):** Decodes arbitrary Romanized Banglish (`poriborton` → `পরিবর্তন`, `somadhan` → `সমাধান`) via prefix-pruned beam search over all `144,558` lexicon entries with agglutinative suffix peeling, and transliterates unseen English words plus `<English stem> + <Bengali suffix>` hybrids (`outpute` → `আউটপুটে`, `keyboarde` → `কিবোর্ডে`, `projecter` → `প্রজেক্টের`) through a rule-based Grapheme-to-Phoneme engine.
- **Audited Aksharantar/CMU tables, 144K morphological recovery & Mixed-mode enclitics (`scripts/build_bangla_loan_and_phonetic.py`, `GboardRamblerBanglaLexicon`, `GboardRamblerLoanSpell`, `GboardRamblerSentenceLang`, `GboardRamblerScriptFix`, `GboardRamblerBanglaNormalizer`, `GboardRamblerLiteScriptRuntime`, `RamblerCustomInstructionRules`):** Purges corrupted/truncated rows via length-ratio, consonant-group, and `র`/`ড়` scoring (`20,640` loanwords + `25,038` Shift-free Banglish entries); adds whole-lexicon aspiration, `-ন্য`, and missing `ো` recovery (`লিখচিলাম` → `লিখছিলাম`, `যনো` → `জন্য`, `লকযন` → `লোকজন`); adds `<English/digit>-enclitic` handling in Mixed mode (`project-টা`, `output-এর`, `keyboard-এ`, `6-টা`) while protecting English hyphen compounds (`up-to-date`, `built-in`); adds Bangladeshi loanword overrides and context-aware `to` (`টু` vs `তো`).

### Bengali numerals (`০-৯`) & privacy hardening
- **Default-ON Bengali numerals on Pure Bangla (`GboardRamblerScriptFix`, `GboardRamblerScriptFixSettings`, `RamblerEnhancementsActivity`, `RamblerBackupManager`, live prompt rules):** Converts standalone ASCII digits and percentages to Bengali numerals (`100%` → `১০০%`, `2026` → `২০২৬`) on the native `বাংলা` keyboard while preserving URLs, emails, `@handles`, `#hashtags`, `am`/`pm` times (`5pm`, `10:30am`), and version/alphanumeric codes (`v34.0.0`); adds a **Bengali numerals (০-৯) on Bangla keyboard** toggle in Settings with full JSON backup/restore parity and synchronized Gemini/Lite prompt rules.
- **Removed user-facing raw-text diagnostics (`GboardRamblerScriptFix`, `GboardRamblerScriptFixSettings`, `RamblerEnhancementsActivity`, `GboardRamblerLoanSpell`, `GboardRamblerSegmentLock`):** Completely removed the Settings diagnostics toggle, `diagBuffer`, `Downloads` text dump, `"ramblerdiag"` text trigger, and logcat text excerpts, enforced by a new regression test in `tests/python/test_release_metadata.py`.
- **`@Mention, Email & Digit Strip` auto-learning & suggestion fixes (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `GboardRamblerKeyboardPrefs`, `RamblerSharedPatches`):** Preserves the full `local@domain.tld` email across unterminated buffer flushes (`onFinishInputView` / `onWindowHidden` / `onStartInputView` / field clear) and `@domain` strip taps; suggests learned plain-letter emails inside email input fields and alphanumeric email locals (`alex42`) while ranking matching full-email domains first; sorts Settings learned-entry previews most-recently-used first; accepts manual numeric IDs in Settings Add; and prevents Direct-Boot fallback storage from poisoning the in-memory cache.

## [33.0.0] - 2026-12-02

**Production-grade overhaul: Bangla dictation & Mixed-mode accuracy, Auto-Learn pipeline & UI management, sensitive-field privacy locks, 60–120 Hz performance, complete backup/restore, cancellable updater, and repository hygiene.**

### Bangla dictation, Mixed mode & Auto-Learn
- **Protected loanwords & English contractions (`GboardRamblerLoanSpell`, `GboardRamblerBanglaNormalizer`, `GboardRamblerScriptFix`):** Prevents the Bengali lexicon from hijacking outputs of the 20,609-word CMU/Aksharantar loanword table (`isKnownLoanOutput`) or the user's personal voice dictionary (`setUserDictionaryWords`); adds English contractions (`don't`, `can't`, `won't`, `it's`, `i'm`, `doesn't`, `didn't`, `isn't`, `that's`) to `CURATED_BANGLA_LOANS`; caps cold-start wait to once per voice commit; and protects time spans (`5pm`, `10:30am`).
- **Lexicon stem guard & Mixed-mode punctuation (`GboardRamblerBanglaLexicon`, `GboardRamblerSentenceLang`, `RamblerTextPipeline`):** Evaluates valid stem+suffix protection ahead of Level-1 homophone snapping (preserving words like `পরতে`), removes the brute-force consonant-insertion loop from `repairRomanizedAakarInValid`, moves ambiguous short English tokens into contextual evaluation so pure English clauses stay untouched, and enables natural Bengali dari (`।`) normalization across both Pure Bangla and Mixed modes (plus `stripMatchingSuffix` and `stripTrailingPeriod` support).
- **Auto-Learn From Fixes end-to-end (`RamblerLearnedFixes`, `RamblerLearnedFixesTracker`, `RamblerTextPipeline`, `RamblerFixAndLearnDialog`, `RamblerEnhancementsActivity`):** Adds NFC + ZWJ (`র‌্যাব`) tokenization, applies active learned fixes during `transformText` (giving manual Find & Replace rules priority and bypassing sensitive/incognito fields), dispatches settled edits off the IME UI thread via a dedicated daemon executor, handles multi-word phrase fix toasts, and makes the **Learned fixes** Settings row clickable to inspect, enable/pause, promote, or delete individual rules.

### Privacy, 60–120 Hz performance & statistics
- **Sensitive-field & bare-number privacy (`RamblerTextPipeline`, `RamblerAtMentionStore`):** Suppresses both Dictation Stats and Local Dictation History inside password/PIN/OTP/incognito fields, and excludes bare 7–15 digit phone/account numbers from automatic `@mention` text learning while keeping explicit manual Settings adds intact.
- **Bengali WPM & non-blocking persistence (`RamblerDictationStats`, `GboardSwiftKeyTypingStats`, `RamblerAtMentionStripRuntime`, `RamblerWaveformSettings`, `RamblerWaveformRuntime`):** Updates `WORD_TOKEN_PATTERN` to count Bengali combining marks and ZWJ/ZWNJ properly, replaces synchronous `.commit()` calls on commit hot paths with `.apply()`, batches SwiftKey typing stats deltas (wired into native suggestion selections too), identity-caches `RamblerWaveformSettings.SettingsSnapshot` with change-listener invalidation, TTL-caches theme/accessibility queries, and reuses `DrawableState` across 60–120 Hz frames.

### Backup, contacts, waveform UI, SwiftKey & updater
- **Complete backup & pending dictionary flush (`RamblerBackupManager`, `RamblerMuseStatsBridge`, `RamblerEnhancementsActivity`):** Exports and restores Bangla script toggles, Auto-Learn fixes & disabled IDs, `@mentions` (cache-coherent via `replaceEntries`), SwiftKey shortcuts & switches, and keyboard preferences alongside existing sections; persists unapplied `voiceDictionaryWords` for rate-limited automatic flushing on future commits and Settings resume; and tightens `runUpdate` success tracking to require actual `MUSE_STATS` mutation completion while syncing `GboardRamblerBanglaNormalizer`.
- **Contacts, waveform, SwiftKey lowercase & depth-aware updater (`RamblerContactsRuntime`, `RamblerEnhancementsActivity`, `RamblerSwiftKeyStripCase`, `RamblerAutoUpdater`):** Prioritizes starred contacts (`STARRED DESC, DISPLAY_NAME_PRIMARY ASC`) and checks remaining `MAX_WORDS` room before recording seeded names; replaces stale `isStock()` checks with `isGboardDefault()`; restores lowercase conversion (`CASE_NONE` → `toLowerCase`) on strip Shift variants; replaces substring JSON matching with a depth/escape-aware parser; preserves verified APK state across rotation; and adds a live **Cancel** button during update downloads.

### Documentation, repository hygiene & tests
- Removed internal workspace/agent notes and stale historical drafts, aligned all documentation and GitHub Pages around the source-only repository + signed GitHub Releases policy, replaced placeholder handle/email examples with `@username` / `42alex@example.com`, strengthened privacy/hygiene guards in `tests/python/test_release_metadata.py`, and expanded unit/Robolectric tests across normalizer, runtime, Auto-Learn, backup, SwiftKey, and updater suites.

## [32.12.0] - 2026-12-02

**Whole-project audit polish, CI & test quality hardening, and documentation/SVG parity.**

### Code, CI & test quality
- **Zero unchecked warnings & clean source headers (`GboardRamblerScriptFix`, `GboardRamblerEnglishWords`, `GboardRamblerSegmentLock`, `GboardRamblerTier1`):** parameterized raw `ArrayList`/`HashMap` declarations and locals in `GboardRamblerScriptFix` and removed stale decompiler headers.
- **Lexicon & Settings Javadoc alignment (`GboardRamblerBanglaLexicon`, `GboardKeyboardAppearanceSettingsGroupFeature`):** updated lexicon counts from `190,405` to the actual `144,558` valid words (`+ 29,424` spoken frequency entries) and corrected the `Appearance & Theme` Javadoc (`AMOLED Dark Keyboard` is registered directly at `Patches → Keyboard`).
- **Morphe patch metadata (`RamblerBanglaPatches.kt`, `patches-list.json`):** updated `Rambler Bangla Phonetic & Multilingual Engine` description to reflect Gemini Rambler+ prompting, `20,609` Aksharantar/CMU loanwords, `25,000` Banglish list, and `144,558`-word lexicon.
- **CI & Python test hygiene (`.github/workflows/ci.yml`, `tests/python/test_release_metadata.py`):** added `:extensions:calculator:testDebugUnitTest` and `:extensions:extension:testDebugUnitTest` (`dev.jason.gboardpatches.extension.swiftkey.*`) to CI; fixed unclosed file handles in `test_release_metadata.py`; and added regression guards for SVG/doc version parity and SHA-pinned GitHub Actions workflows.

### Documentation & visual polish
- Updated homepage, GitHub Pages, SVGs, attribution notices, and contributor guides to reflect `SwiftKey Mode`, `Auto-Learn From Fixes`, opt-in `Dictation Haptics`, and `Gboard-patches v4.6.0` voice battery/rotation fixes.

### Verification status
- **Verified in CI / unit tests / build:** `141` Python unit tests (`python3 -W default`, `0` warnings), CI gate & URL allowlist selftests, `:extensions:calculator:testDebugUnitTest`, `:extensions:extension:testDebugUnitTest`, `:extensions:rambler-enhancements:testDebugUnitTest` + `lintDebug`, `:patches:verifyGboardCapabilityWiring`, `:patches:test`, `60/60` Morphe CLI patch build on Gboard `18.5.4`, DEX duplicate-class check, maintainer APK signing (`679cfdec...`), and published asset SHA-256 verification.

## [32.11.1] - 2026-12-02

**Velar nasal (`ng + vowel → ঙ্গ`) transliteration, medial independent-vowel & Romanized `া` lexicon recovery, general noun classifier (`-তা* → -টা*`) repair, and spoken adverb/phrase fixes.**

- **Velar nasal transliteration (`GboardRamblerScriptFix.transliterate`):** emits `ঙ্গ` (`\u0999\u09cd\u0997`) instead of `নগ` for intervocalic `ng + vowel`, while preserving `-গুলো` / `-গুলা` plural suffixes (`ভবনগুলো`, `দিনগুলো`).
- **Systemic OOV lexicon recovery (`GboardRamblerBanglaLexicon`):**
  - Repairs unmerged nasal conjuncts (`নগ/ন্গ/ংগ → ঙ্গ`, `নক/ন্ক/ংক → ঙ্ক`, `নখ/ন্খ/ংখ → ঙ্খ`, `নঘ/ন্ঘ/ংঘ → ঙ্ঘ`, `নচ/ন্চ → ঞ্চ`, `নছ/ন্ছ → ঞ্ছ`, `নজ/ন্জ → ঞ্জ`, `নঝ/ন্ঝ → ঞ্ঝ`) directly against the valid lexicon.
  - Repairs medial independent vowels after Bengali consonants (`আ → া`, `ই → ি`, `উ → ু`, `এ → ে`, `ও → ো`, `অ → ""`, plus unique single-consonant resolution for collapsed `আ`/`অ` in words `>= 5` chars) and Romanized `া` artifacts (unique subset stripping / dropped intervocalic consonant recovery in words `>= 7` chars excluding loanword clusters).
  - Generalizes colloquial OOV noun classifier repair (`-তা* → -টা*` such as `লেখাতা → লেখাটা`, `কথাতা → কথাটা`, `জায়গাতা → জায়গাটা`) with strict guards preserving abstract `-তা` nouns (`স্বাধীনতাই`) and 2nd-person `-তা` verbs (`বলতা`, `থাকতা`, `আসতা`, `খাইতা`).
- **Normalizer phrase, loanword & context repairs (`GboardRamblerBanglaNormalizer`):** repairs `একুরেত`/`একুরেট`/`একিউরেট` → `অ্যাকিউরেট`, compound adverb enclitics (`সুন্দর ভাবেই → সুন্দরভাবেই`, `ভালো ভাবেই → ভালোভাবেই`, etc.), and clause-final / verb-preceded `জনি না → জানি না` while keeping genuine name subjects (`জনি না আসলে...`).

## [32.11.0] - 2026-12-02

**Upstream Gboard 18.5.4 voice stability & battery fixes, opt-in Dictation Haptics, Auto-Learn backup, Shift-recase cache, and privacy/metadata CI guards.**

### Voice stability & battery fixes (`jasonwu1994/Gboard-patches` v4.6.0 on Gboard 18.5.4)
- **Skip Smart Dictation flag overrides when Rambler is selected (`GboardAdvancedVoiceRuntime`, `GboardAdvancedVoiceStockPolicy`, `GboardRamblerOfficialSelectionRuntime`):** latches `isRamblerSelectedForProcess()` (staying `false` inside voice settings) so the Smart Dictation stack no longer connects the speech recognizer on every keyboard open when Rambler is active, while keeping `enable_agentic_dictation` forced ON so Rambler+ works without restart.
- **Screen-rotation dictation continuity (`GboardRamblerStockPolicy`):** enforces `MIN_DEACTIVATION_DELAY_MS = 250L` for `agentic_dictation_deactivation_delay_ms` so rotating the screen does not drop an active Rambler session.
- **Standard voice typing background savings:** adds `cache_and_coalesce_sbg_availability_checks` to `GboardAdvancedVoiceStockPolicy`.

### Dictation haptics, backup & performance (`abotmaker` v1.3.8 + hardening)
- **Opt-in Dictation Haptics (`RamblerDictationHaptics`, `RamblerDictationStats`, `RamblerEnhancementsSettings`, `RamblerEnhancementsActivity`):** off by default (`DEFAULT_DICTATION_HAPTICS_ENABLED = false`); plays a crisp start click (`PRIMITIVE_CLICK` / `EFFECT_CLICK`) and a softer stop tick (`PRIMITIVE_TICK` / `EFFECT_TICK`), falling back to `VibrationAttributes.USAGE_ALARM` on Android 13+ when system Touch feedback is off so the opt-in cue is not silently muted.
- **Complete JSON Backup/Restore (`RamblerBackupManager`):** now exports and restores `dictationHapticsEnabled`, `autoLearnFixesEnabled`, and `autoLearnToastEnabled`.
- **Zero wasted UI-thread reflection on Shift taps (`RamblerSwiftKeyStripRecase`, `RamblerAtMentionStripRuntime`):** caches `List`/helper `Field[]` per class, checks `findCandidateList` before allocating a probe candidate, and blacklists controllers with no `List` fields after first inspection (`NO_LIST_CONTROLLERS`).

### Privacy, path hygiene & CI release guards
- Made `scripts/build_bangla_lexicon.py` resolve the repository root dynamically (`__file__`).
- Added Python regression tests in `tests/python/test_release_metadata.py` checking `patches-bundle.json` schema + UTC `created_at`, cross-manifest version parity, `download_url` parity, `patches-list.json` integrity, and metadata/path guards (`132 → 138` Python tests), plus `:extensions:extension:testDebugUnitTest` voice/Rambler unit tests in CI.

### Verification status
- **Unit tests & CI:** `138` Python unit tests, CI gate/allowlist selftests, `:extensions:extension:testDebugUnitTest`, `:extensions:rambler-enhancements:testDebugUnitTest` (Robolectric haptics & backup round-trip), `lintDebug`, `:patches:test`, `60/60` Morphe CLI patching, and DEX checks.

## [32.10.0] - 2026-12-02

**Systemic Bangla dictation spelling overhaul, Auto-Learn surrounding-text fix, and stale contact-cap cleanup.**

### Bangla dictation accuracy & orthography
- **Fixed `skeleton2` `্জ` conjunct bug (`GboardRamblerBanglaLexicon`):** moved jofola detection (`consonant + ্ + য`) before `য → জ` folding so `র্জ`/`ঞ্জ`/`জ্জ` conjuncts (`জর্জ`, `চার্জ`, `চেঞ্জ`, `ইঞ্জিন`, `লজ্জা`, 171 spoken words) are no longer misread as `ে`, fixing `জড়ে → জোরে` (instead of `জড়ে → জর্জ`).
- **Colloquial Bangladeshi verb endings (`-সি/-সে/-সো/-সিলাম/-সিলো/-সিল/-সেন → -ছি/-ছে/-ছো/-ছিলাম/-ছিলো/-ছিল/-ছেন`) & `-তাসি/-তাসে`:** generalized OOV verb repair for `বলসি`, `করসি`, `খাইসি`, `গেসি`, `দিসি`, `নিসি`, `দেখসি`, `লাগসে`, `আসসে`, `বলসিলাম`, `করসিলাম`, etc. (preserving valid `বেশে`).
- **Preserved valid colloquial `-ো` verbs and inflected stems:** trailing-`ো` stripping is now restricted strictly to `্রো` conjuncts (`চৈত্রো → চৈত্র`, `মাত্রো → মাত্র`), keeping valid `-ো` forms (`বলো`, `বসো`, `দাবো`, `বলছিলো`) intact; `PROTECT_SUFFIXES` shields valid `stem + suffix` forms (`দইটা`, `কতটায়`, `ডেস্কটপে`, `শুকাতে`) from fuzzy L2/L3/L4 rewrites; Level-4 requires `clean.length() >= 5` so short words (`নানু`, `দাবো`) are never altered.
- **Genitive `-েরতা* → -েরটা*` & space-separated enclitics:** repairs glued `এবারেরতাও → এবারেরটাও` / `বারেরতা → বারেরটা` (preserving abstract `-তা` nouns like `ক্ষমতাই`, `স্বাধীনতাই`, `দেবতাই`), plus word-bounded `কিছু খন → কিছুক্ষণ`, `ইংলিশ এ → ইংলিশে`, `বারের তা → বারেরটা`, `পুরা লেখ তা → পুরা লেখাটা`.
- **Word-bounded context phrase repairs (`GboardRamblerBanglaNormalizer`):** fixed unbounded `String.replace()` so compound words (`ফোন এখন`, `দরবারির`, `নাম তার`) are never corrupted, and added high-precision context guards for `জোরে` (vs `জর্জ`), `আস্তে` (vs `আসতে`), `দিন` (vs `ডিন`), `অনেক` (vs `অনেকের`), `ক্লিন` (vs `কলিন`), `বাড়ি` (vs `বারি`), `কিবোর্ডে` (vs `কিবরদে`).
- **Lexicon cold-start wait (`80 ms` during voice commits only):** prevents first dictation on cold start from skipping the 144,558-word orthography engine.
- **Mixed mode & CMUdict loanwords:** added `moto`/`kobe`/`tor`/`tate` to `GboardRamblerSentenceLang.CONTEXT` (`বাংলা English ভালো moto বুঝে নাকি → ... মতো ...`, while keeping `"Moto phone"` English); fixed systematic CMUdict `-ted → ্টড`, `-ded → ্ডড`, and `transl*/transm* → ট্রানজ*` artifacts (`translated → ট্রান্সলেটেড`, `expected → এক্সপেক্টেড`, `ended → এন্ডেড`) plus curated entries (`clean → ক্লিন`, `whereas → হোয়্যারঅ্যাজ`, `phonetical → ফোনেটিক্যাল`, `rambler → রাম্বলার`).
- **Live Gemini Rambler+ & Lite prompts:** strengthened `GEMINI_PURE_BANGLA_INSTRUCTION`, `GEMINI_MIXED_BANGLA_INSTRUCTION`, `ALL_BANGLA_SCRIPT_RULE`, and `MIXED_BN_EN_SCRIPT_RULE` with homophone and colloquial verb/enclitic guidance.

### Auto-Learn & UI polish
- **Auto-Learn From My Fixes (`f6d0952` + `v32.10.0`):** bound Gboard `18.5.4` `Lpcn;->l(III)Lpdx;` and `Lpdx` getters (`l`, `n`, `m`) via `RamblerDynamicConfig`, replaced unordered `Class.getMethods()` lookup with cached deterministic method handles, added `1,500 ms` initial settle delay before the `10 s` polls, wired `onVoiceStart()` and `onKeyboardHidden()`, and suppressed learning on sensitive fields.
- **Stale contact-cap UI copy:** updated `"up to 1,000"` to `100` (`RamblerContactsRuntime.MAX_NAMES`) in Settings, patch metadata, and `README.md`.

### Verification status
- **Unit, CI & static bytecode:** verified by Python test suite, `GboardRamblerBanglaNormalizerRepairTest`, `RamblerBanglaRuntimeTest`, `RamblerLearnedFixesTest` (Robolectric), `RamblerEnhancementsPatchTest`, Gradle CI (`lintDebug`, `:patches:test`), and `60/60` Morphe CLI build + JADX clean-decompile check on Gboard `18.5.4`.

## [32.9.0] - 2026-12-01

**Rambler now learns from your corrections — safely.**

Ported abotmaker's Auto-Learn From My Fixes engine (v1.3.5) with the protections the recent dictionary
blowout taught us.

- **Two-consistent-corrections rule:** a fix is promoted only when the *same* `heard → meant` correction
  has been seen twice, with **zero contradicting** corrections, and exactly one intended meaning. A
  single correction is a candidate, never a rule.
- **Opt-in, default off.** Setting `Learn from my fixes`, under Voice dictionary (MUSE_STATS).
- **Cannot bloat the dictionary:** it refuses to record once `MAX_WORDS = 500` is reached, every write
  goes through the same bridge (so the ceiling always applies), and it promotes at most **5 words per
  session** (session resets on key hide or field switch).
- **Never learns in sensitive fields** — reuses the existing password/PIN/incognito guard, plus a
  defence-in-depth flag so a span left over from a normal field cannot learn after a PIN field.
- **Visible and clearable:** learned words appear under Stored words, and "Clear all voice dictionary
  words" now also clears the learner's records, so a cleared word cannot come back.
- Deliberate deviation from upstream: deletions are **not** treated as fixes. Deleting dictated text says
  nothing about intended spelling and is how a learner starts inventing rules.
- 13 unit tests: default-off, one-correction-does-nothing, two-corrections-learns, contradiction blocks,
  ceiling refusal, sensitive fields, session budget, failing backend never throws, and more.

### Not verified on device
Whether the surrounding-text reflection resolves on Gboard 18.5.4, the polling cost on the IME thread,
and whether seeding reaches Gboard's UserFeatureCache. The 13 tests have not yet run under Robolectric in
CI at the time of writing.

## [32.8.1] - 2026-12-01

**A bloated biasing dictionary can no longer wreck dictation.**

Root cause of "contact names keep coming into my dictation": `RamblerContactsRuntime.MAX_NAMES`
was **1000**, so a large address book seeded every contact into Rambler's MUSE_STATS dictionary.
A real report measured it: **1004 entries, 867 multi-word contact phrases, 120 single-token names,
zero Bengali words**. Every one competed with the words being spoken, so the recogniser returned
names instead.

- Contact seeding cap **1000 → 100**.
- New hard ceiling on the dictionary itself: **`RamblerMuseStatsBridge.MAX_WORDS = 500`**. Past it,
  adds are refused (and a bulk add is trimmed to the remaining room) instead of silently degrading
  recognition. This also protects against importing a typing dictionary again.
- Settings now shows **"Dictionary is large"** / **"Dictionary is full"** with the stored count and
  the limit, explaining why a big list hurts.
- Tests: `RamblerDictionaryCeilingTest` (3 cases: sane ceilings, refusal at the ceiling, bulk add
  trimmed to exactly the limit).

If you were affected: **Clear all voice dictionary words**, turn **Use dictionary words** off, and
deselect the **Rambler Contact Names** patch so it does not re-seed.

## [32.8.0] - 2026-12-01

**The dictionary now contains everyday inflected words — the real cause of most "spelling mistakes".**

The shipped valid-lexicon had 89,557 stems but almost no inflections: `সন্ধ্যায়`, `রাস্তায়`, `ফোনটা`,
`দামও`, `ঘরটা`, and most `-ের / -টা / -ায় / -ও / -রা` forms were absent. Since the repair engine's first
question is "is this a valid word?", everyday speech kept failing it.

- Lexicon **89,557 → 144,558 words** (+55,001 inflected forms, **0 removed**), produced by
  `scripts/build_bangla_lexicon.py` — never hand-edited. The generator first proved it reproduces the
  previous blob byte-for-byte, and three runs give an identical result.
- Morphophonemics are real, not a suffix glued on: `ঘরের`, `রাস্তার`/`রাস্তায়`, `বাড়ির`/`বাড়িতে`,
  `মেয়ের`. Verb forms are excluded by requiring a nominal-exclusive suffix as evidence, so `খেয়েছে`
  cannot make the verb `খেয়েছ` expansionable.
- **Corpus out-of-vocabulary rate: 6.02% → 2.08%.**
- 13 regression tests for the new stage; suite 119 → 132, all green.

**Gboard's own Voice correction list is now reachable.**
Rambler forced 4 of Gboard's 6 voice-dictionary flags; the two gating the **Voice correction list**
screen and its **Import/Export** menu were missing:
`enable_rambler_voice_correction_list_setting`, `enable_rambler_voice_correction_list_import_export`.
Both are now forced, matching upstream, so you can see and export what the recogniser has learned to
correct.

**Personalization — a correction to the record.** An audit of GboardWu, nl-morphe, PixelBoard and
abotmaker found that **no** project forces Gboard's personalized neural rescoring
(`enable_personalized_neural_rescoring_model`); that flag exists only in Rambler's own withdrawn
patch. The personalization that genuinely ships is the dictionary + contact-biasing family, which is
what this release unlocks.

**Base version:** Gboard 18.5.4 stays the verified target. Upstream has moved to 18.8.0-beta, where a
parameter type changes (`Lwim` → `Lauco`) and produces a silent VerifyError — toolbar and mic vanish
without a crash. Migrating is a separate, larger piece of work.

## [32.7.0] - 2026-11-30

**Dictation accuracy becomes measurable, and Gboard's own personalization becomes available.**

Nine releases of fixes went out judged by ear. This release adds the two things needed to improve
accuracy honestly rather than by guesswork.

### Phase 0 — measurement
- `tests/dictation/bangla_eval.jsonl`: 65 real utterances (50 Bengali, 15 mixed Bangla-English).
- `scripts/score_dictation.py`: stdlib-only scorer reporting word error rate and splitting errors into
  the three classes that matter — **valid-but-wrong word**, **malformed spelling**, **missing token**.
- 19 unit tests, including the shipped-lexicon decode and a fail-closed line-count check.

### Phase 1 — personalized rescoring: designed, not shipped
Gboard 18.5.4 does contain its own on-device personalized neural rescoring for speech
(`enable_personalized_neural_rescoring_model`, `..._loader`), which is the mechanism behind "it gets
better the more you use it". A patch to force those flags was written and then **withdrawn from this
release**: its own fail-closed test did not hold, and it broke the developer-options loader test. It
will ship only once it compiles, its tests prove the fail-closed paths, and the flag override is
confirmed on device. Shipping an unverified flag override would risk changing behaviour for everyone.

### Phase 2 — design, with numbers
- Built and benchmarked a bigram context-repair model on 7.46M Bengali tokens from two
  Leipzig corpora. Findings that changed the plan:
  - a unigram back-off scores **0 % precision** — it always prefers the more frequent homophone;
  - with positive bigram evidence only (count ≥ 5, ratio ≥ 8): **55 % recall at 99.998 % precision**;
  - model cost ≈ **0.87 MB** in the APK, 0.66 µs per decision, so latency is a non-issue;
  - **register mismatch**: `বাড়ি → যাব` occurs once and `বারি → যাব` never in formal corpora, so the
    flagship bug may not be fixable from news text. That is why the model is designed but not shipped.
- Also corrected: `জোরে` is missing from the shipped lexicon while `জর্জ` is present, which is the
  real reason dictation prefers the wrong word.

### Interim repairs
- `বারি` + movement verb → `বাড়ি`; repeated `জর্জ` → `জোরে জোরে` (longest phrase first).

## [32.6.11] - 2026-11-30

**Two transcription repairs for words that are valid Bengali but not what was said.**

Dictation occasionally returns a real word where the intended word was different. Those cannot be
caught by a spell checker, because nothing is misspelt — so these are narrow *pattern* rules, each
firing only where the written form cannot be what was spoken:

- `বারি` (water) before a movement verb becomes `বাড়ি` (home): `বারি যাব → বাড়ি যাব`. A bare
  `বারি` is left alone, because water is a real thing to talk about.
- Repeated `জর্জ` (George) becomes `জোরে জোরে` (loudly): `অনেকের জর্জ জর্জ → অনেক জোরে জোরে`. A
  single `জর্জ` is a name and is preserved.

Regression tests: `GboardRamblerBanglaNormalizerRepairTest`.

## [32.6.10] - 2026-11-30

**Applying a re-cased suggestion now adds the trailing space, like a normal Gboard suggestion.**

The strip commits the re-cased word itself (delete the surrounding word, insert the new casing), so
Gboard's own post-suggestion spacing never ran and consecutive words ended up glued together. A space
is now committed after the word, unless the next character already separates it or is sentence
punctuation that must stay attached (`,` `.` `;` `:` `!` `?` `)` `]` `}` `'` `"` `…` and the Bengali
danda).

- **New switch** under SwiftKey Mode: **Space after an applied suggestion**, on by default so a
  fresh install matches Gboard. It exists because the strip commits the re-cased word itself, which
  bypasses Gboard's own commit path — Gboard's auto-space preference therefore cannot drive it.
  (Gboard's `enable_auto_space_setting` is an experiment flag, not a user preference, so there is
  nothing to read.)

Regression test: `committedWordGetsATrailingSpaceLikeGboardsOwnSuggestions`.

## [32.6.9] - 2026-11-30

**Turning off only the Shift-casing switch leaves every other strip feature working.**

- The one-shot strip restore on disable now runs only when a casing was actually active. Previously
  it could force a needless Gboard re-render the first time a key was pressed even if the casing
  switch had never been used.
- Confirmed by inspection that the restore is scoped: it is guarded by
  `RamblerSwiftKeyStripRecase.hasMutations()` and only rewrites candidates we re-cased, so
  **@-mentions, full-emails, 1-digit prefixes and text-expansion shortcuts are untouched**. Those
  remain gated by their own switches, not by the Shift-casing one.
- Documentation consolidated: README/site/bundle/patch list all read 32.6.9.

## [32.6.8] - 2026-11-30

**SwiftKey Mode is now fully inert when switched off, and labelled experimental.**

- Turning SwiftKey Mode off (or its Shift-casing switch off) now clears the casings we appended
  and restores Gboard's own suggestion strip, then stops touching anything. Previously the enabled
  flags were read correctly but the re-cased entries stayed on the strip, so Gboard's normal Shift /
  Caps Lock behaviour looked broken even with the feature disabled.
- The restore runs once per disable, not on the ordinary third Shift tap — a forced strip recompute
  mid-word is what left the strip blank there.
- The Shift-casing toggle is now explicitly marked **EXPERIMENTAL — still buggy** in Settings, and
  says what it actually does and that leaving it off gives stock Gboard behaviour.

## [32.6.7] - 2026-11-30

**Suggestion strip stays Gboard's own; Shift casings are appended after it.**

Verified across every reachable route that Gboard's rendered candidate list cannot be intercepted in
Gboard 18.5.4 — no `List` field on `AbstractRamblerUiController` or any helper it holds, the
`requestCandidates(IZ)V` hook is `void`, and the `pkr.c(List, owu, Z)` publisher is an interface
whose `PrimeKeyboard` implementation is a 28-byte stub with zero callers. Re-casing Gboard's own
predictions is therefore not achievable from the patch layer.

- Shift now **appends** the casings of the word under the cursor after Gboard's suggestions instead
  of replacing the strip, and stops suppressing Gboard's render.
- The step back to lowercase no longer forces a strip recompute — that asked Gboard for predictions
  mid-word, where it has none, and blanked the whole strip on the third tap.

## [32.6.6] - 2026-11-30

**Fix: tapping Shift left a single suggestion on the strip.**

v32.6.5 tried to re-case the predictions Gboard was already showing. Verified against the real
Gboard classes, that is impossible: `AbstractRamblerUiController` and every helper it owns
(`psy`, `fkl`, `fkw`, `qcl`, the InputBundle wrapper `pbw`, the candidate holder `oxg`) expose
**no `List` field**, so the rendered candidate list is unreachable from the runtime. The re-case
therefore always fell through to the old path, which appended one word — collapsing the strip to a
single cycling entry.

- The strip now offers **every casing of the word under the cursor at once** (`hello · Hello ·
  HELLO`), with the active step first. The strip stays populated and tapping a variant applies it.
- Gboard's own predictions still cannot be re-cased — that would need an exit hook on
  `requestCandidates` in the patch layer, which Gboard overwrites on its next render.

## [32.6.5] - 2026-11-30

**SwiftKey-style Shift now re-cases the whole suggestion strip, and Gboard Default gains its
gradient look.**

- **Whole-strip recasing:** tapping Shift now re-cases every prediction currently shown, the way
  SwiftKey does, instead of appending a single re-cased word. Third tap restores Gboard's originals.
  If Gboard's candidate list cannot be reached safely the old single-word path is used unchanged.
- **Gboard Default (Gradient):** a second stock look. Gboard's own light-bar shader blends between a
  solid colour and its four-colour "GLIF" gradient (`in_gradient_alpha`), and Gboard switches between
  them while it listens. Both looks are now selectable; on Android 13+ the stock bar still draws
  itself, so the gradient is inherited from Gboard.
- Note: no additional listening animations exist in the Pixelboard or GboardWu/Gboard-patches
  projects — verified by reading all three repos. Only these stock looks plus the two Hex
  animations exist.

## [32.6.4] - 2026-11-30

**Fix: "Gboard Default" showed an empty strip on Android 10-12.**

Gboard's own light bar is an AGSL `RuntimeShader`, which only exists on Android 13+. Below that,
selecting *Gboard Default* had nothing to draw, so the strip stayed blank on Android 12 devices.
The legacy host now draws a stock-style bar for that option: a centred rounded band with feathered
ends that widens with the voice, matching the stock look closely enough that the option behaves the
same on every supported Android version.

- Android 13+ is untouched: Gboard still draws its own bar and the runtime stays out of the way.
- Regression tests: `gboardDefaultDrawsAStockStyleBarOnLegacyDevices`,
  `gboardDefaultLeavesAndroid13Alone`.

## [32.6.3] - 2026-11-30

**Fix: SwiftKey-style Shift casing never appeared on the suggestion strip.**

The strip pipeline was gated by `RamblerAtMentionStripRuntime.isStripFeatureActive`, which only
returned true when **@-mention suggestions** or **text shortcuts** were enabled. Both default to
off, so with SwiftKey Mode and Shift-casing switched on, every strip hook bailed out early and the
re-cased word never reached the suggestion strip. Shift casing now counts as strip activity.

- Every Shift tap advances the cycle: `lower → Title → UPPER → lower`. The previous rule only
  reached `UPPER` when the second tap landed within 300 ms, so a normal-paced second tap silently
  reset to lowercase instead of cycling. Gboard's own double-tap Caps Lock still works — those
  events pass straight through, and a fast double tap lands on `UPPER` either way.
- Regression tests: `stripPipelineIsActiveWhileShiftCaseIsEngaged` and the rewritten
  `shiftTapCyclesStripCaseLikeSwiftKey`.

## [32.6.2] - 2026-11-29

**Fix: no waveform at all on Android 10–12.**

Root cause, read straight from the patched APK on an Android 12 device: Gboard's `AbstractRamblerUiController` wraps every light-bar call in `Build.VERSION.SDK_INT >= 33`, because its bar is an AGSL `RuntimeShader` (an Android 13 API). Below Android 13 Gboard never creates the bar, so the Hex draw hook never ran — dictation worked, and the bar stayed empty. It was never a setting, theme, or device-model problem; it hits every phone on Android 10, 11 or 12.

- New `RamblerLegacyWaveformRuntime` + `RamblerLegacyWaveformDrawable`: on API < 33 the patch hooks the controller's session-start, speech-level, processing, done and close methods and hosts the Hex bar itself (the Hex renderers only need a plain `Canvas`). The view's own background is kept underneath and restored when the session ends.
- On Android 13+ every new entry point returns immediately, so the existing path (and stock Gboard) is unchanged.
- "Gboard Default" still means stock: on Android 10–12 that is no bar, as in stock Gboard.
- Hooks use `/range` invokes, so they are valid for any register count; resolution fails closed if the controller shape changes.
- New regression tests in `RamblerLegacyWaveformRuntimeTest`.

## [32.6.1] - 2026-11-29

**Fix: light bar went completely blank while Rambler+ listened on Android 12.**

The patch makes `RamblerWaveformRuntime.maybeDraw` own the light bar whenever it returns `true` — Gboard then skips drawing its own bar. But both Hex renderers begin with `if (opacity <= 0.002f) return;`, painting nothing, while `maybeDraw` still returned `true`. Whenever `externalOpacity` (reflected from Gboard's private `globalAlpha`) read as ~0 for a session, every frame was an empty "I handled it" and the bar showed nothing at all — in light and dark mode alike.

- Renderers now return whether they actually painted, and `maybeDraw` forwards that real result, so an empty frame falls through to Gboard's own bar instead of swallowing it.
- A near-zero `globalAlpha` read is treated as "no external fade" instead of an invisible session, which is what made it permanent on the affected device.
- New regression test `zeroExternalAlphaNeverSuppressesGboardsOwnBar`.

## [32.6.0] - 2026-11-29

**One-tap move to a new phone, and a Hex-waveform fix.**

- **Export everything / Import everything (new):** Settings → Patches → Backup & Restore now starts with a single row pair. "Export everything" writes one `gboard-full-backup.zip` holding Patches settings, Rambler Enhancements (waveform styles/colors, dictation behaviour, voice tools, dictionary, snippets) and Gboard's personal data. "Import everything" restores all three from that one file, showing what it contains first. The separate per-part exports remain for fine-grained control.
- **Waveform fix:** the Hex animation's reflection handles were cached in a single shared slot, so Gboard's two light-bar views could overwrite each other and silently fall back to the stock bar. Handles are now cached per class and never poisoned by a failed lookup. The patch build also warns when no Rambler feature is selected (in that case Rambler+ can only draw Gboard's stock bar).

## [32.5.0] - 2026-11-28

**SwiftKey-exact Shift on the suggestion strip, all toggles off by default, typing stats, clipboard shortcuts & preset removed.**

- **SwiftKey-style Shift on the suggestion strip:** with the cursor touching a word, single-tap Shift cycles its case on the strip (`word` → `Word` → `WORD`) and tap-to-apply, exactly like SwiftKey. Gboard's own Shift and double-tap Caps Lock are never intercepted; the text changes only when a suggestion is tapped. The v32.4.0 in-place text cycling and its single/double-tap style setting are removed.
- **Stock-Gboard defaults:** every SwiftKey Mode toggle is OFF after install; only features Gboard lacks are offered, and Gboard's own settings are no longer mirrored.
- **Removed:** the reversible 1-tap SwiftKey Preset from v32.4.0 (it only flipped native Gboard settings).
- **New:** on-device Typing Stats (words, keystrokes, autocorrections, suggestions, efficiency; Reset button; never counts in password/PIN/incognito fields) and Clipboard shortcuts (give a clip a shortcut, shown on the native strip).

## [32.4.0] - 2026-11-28

**SwiftKey Mode, Instant Full-Email & 1-Digit Prefix Personalized Strip, and Systemic Bangla Loanword & Orthography Overhaul.**

- **New SwiftKey Mode (`Patches → Keyboard → SwiftKey Mode`, `GboardSwiftKeyRuntime` + `GboardSwiftKeySettings` + `GboardSwiftKeySettingsFeature`):**
  - **In-Place Shift-to-Capitalize Word at Cursor:** When the cursor is touching any cased word (`hello|` or `he|llo`) with no selection, cycles `hello` → `Hello` → `HELLO` → `hello` directly in place without highlighting and without turning on Caps Lock (keeps Caps Lock normal after spaces and preserves Shift+Backspace forward delete & mid-word Shift chords). Defaults to **Double-tap Shift** with **Single-tap Shift** selectable inside Settings.
  - **Smart Space Trim Before Punctuation:** Typing `,` `.` `?` `!` `;` `:` right after a trailing space (`hello |`) pulls punctuation cleanly back to `hello,` — working harmoniously with Gboard's native **Auto-space after punctuation**.
  - **Custom Text Expansion Shortcuts (`RamblerSwiftKeyShortcutsStore`):** Map any short trigger (including symbols or numbers like `!email`, `@@`, `addr`, `ph`) to full phrases/emails/addresses surfaced directly on Gboard's native suggestion strip (1 tap to insert).
  - **Reversible 1-Tap SwiftKey Keyboard Preset:** Enables Gboard's native Number Row, Long-Press Symbols, snappy 200 ms long-press delay, Auto-space after punctuation, Double-space period, and Undo auto-correct on backspace plus Swipe-Down Dismiss, Shift+Backspace Forward Delete, and Extended Clipboard — snapshotting every touched preference so toggling OFF restores prior settings cleanly.
- **Instant Full-Email & 1-Digit Prefix Personalization (`RamblerAtMentionStore` + `RamblerAtMentionStripRuntime`):**
  - Extends **@Mention, Email & Digit Strip** to auto-learn completed full email addresses (`42alex@example.com`) and digit-starting alphanumeric IDs (`24x7support`) alongside `@handles` and `@domains`, triggering native strip suggestions from the **very 1st digit** (`4` → `42alex@example.com`) and on dotted email prefixes (`name.k` → `name.k@example.com`) without touching normal prose suggestions.
  - Strictly fail-closed on password, PIN/OTP (`TYPE_CLASS_NUMBER` / `TYPE_CLASS_PHONE`), and incognito fields, and filters out bare numbers, OTPs, and number+unit pairs (`10mb`, `5pm`, `2nd`, `2026`).
- **Systemic Bangla Loanword Phonetic Audit & Full-Lexicon Orthography Overhaul (`scripts/build_bangla_loan_and_phonetic.py` + `GboardRamblerBanglaLexicon` + `GboardRamblerBanglaNormalizer` + `GboardRamblerLoanSpell`):**
  - Cross-checked all AI4Bharat Aksharantar English→Bengali candidates against CMUdict initial consonant groups & English phonetic rules, purging 2,540 noisy Banglish homograph hijacks (`these→ঠেসে`, `will→বলল`, `who→ভিওএ`, `whose→বেশী`, `each→একই`, `vow→হবো`) into a clean **20,609-entry** loanword table + curated function-word overrides (`these→দিজ`, `those→দোজ`, `them→দেম`, `such→সাচ`, `each→ইচ`, `another→অ্যানাদার`, `same→সেম`, `sure→শিওর`, `real→রিয়েল`, `year→ইয়ার`).
  - Added generalized OOV trailing-`ো` stripping (`চৈত্রো→চৈত্র`), full-lexicon single-char homophone repair (`পৌশ→পৌষ`, `শ্রাবন→শ্রাবণ`), and full-lexicon single missing-hasanta conjunct repair (`ফালগুন→ফাল্গুন`, `কারতিক→কার্তিক`) across the entire offline Bengali lexicon with zero extra heap, plus all 12 Bengali calendar months + `মাস`, `আগের চে→আগের চেয়ে`, and `কিবোর্ড এ→কিবোর্ডে`.

## [32.3.0] - 2026-11-28

**Language-Wide Missing-Hasanta Conjunct Repair, `-তেশি` Verbs, Contextual `এখান → এখন`, 25k Mixed Banglish & App Updates 20–30s Note.**

- **Language-Wide Missing-Hasanta Conjunct & `নশ→ংশ` Repair (`GboardRamblerBanglaLexicon` + `GboardRamblerScriptFix`):**
  - Made Level-3 skeleton ignore dropped conjunct hasantas (`্`) and normalize nasal+sibilant (`নস/নশ → ংস`) on OOV words (while 89,556 valid Bengali words exit untouched), plus added `"টুকু"` / `"তুকু"→"টুকু"` suffix repair (`হচছে`→**`হচ্ছে`**, `যাচছে`→**`যাচ্ছে`**, `খাচছে`→**`খাচ্ছে`**, `কিনতু`→**`কিন্তু`**, `আনশতুকু`→**`অংশটুকু`**) and expanded `JOIN_PAIRS` (`chchh`, `nt`, `nsh`, etc.) at the transliterator source.
- **Colloquial `-তেশি / -তেশে / -তেশো` Verb Repair:** Added `শ` variants alongside `স` in `COLLOQUIAL_VERB_ENDINGS` (`বলতেশি`→**`বলতেছি`**, `করতেশি`→**`করতেছি`**, `লিখতেশি`→**`লিখতেছি`**).
- **Contextual `এখান → এখন` & Natural Phrase Spacing (`GboardRamblerBanglaNormalizer`):** Converts standalone `এখান` before verbs/clauses to **`এখন`** (`এখান দেখি`→**`এখন দেখি`**, `এখান দেখা যাক`→**`এখন দেখা যাক`**) while preserving `এখান থেকে` / `এখান পর্যন্ত` / `এখানে`, plus repairs `মনচচে` / `মনেহ হচছে` → **`মনে হচ্ছে`**, `পুরো পুরি` → **`পুরোপুরি`**, and `বাংলা টা` → **`বাংলাটা`**.
- **25,000-Word Banglish Dictionary in Mixed (`abc → বাংলা`) Mode:** Wired `GboardRamblerLoanSpell.banglish(lo)` into `GboardRamblerSentenceLang.classify()` so Romanized Banglish words inside English-heavy mixed clauses (`So, mix language to motamuti ভালোই কাজ করতেছে ja দেখতেছি.`) cleanly convert (`মোটামুটি`, `যা`) while keeping English Latin untouched.
- **Clear 20–30s Install Timing Note on App Updates Screen:** Updated **Settings → About → App updates** footer and update dialogs (`RamblerEnhancementsActivity`) to let users know Android typically takes 20–30 seconds after tapping **Update** / **Install without scanning** to verify and finish updating the ~89 MB keyboard package.

## [32.2.0] - 2026-11-28

**Zero Loanword Cold-Miss, Natural Bangladeshi Loanwords, True Multilingual Mixed Bangla+English & Faster `INSTALL_SCENARIO_FAST` OTA Installs.**

- **Eliminated Loanword Cold-Miss (`client` → `কলিএনত`, `everything` → `এভেরয়থিং`):** Preloaded `GboardRamblerLoanSpell.preload()` immediately on keyboard activation and every mic tap (`RamblerTextPipeline.syncActiveGboardKeyboard`), raised preload thread priority, and added a 150 ms bounded wait on `READY` (loads in ~15–25 ms) so the 17,841-entry loanword table never cold-misses into raw letter-by-letter Avro transliteration on first dictation after boot or update.
- **Natural Bangladeshi English Loanwords Across All 17,841 Entries:** Added 9 systematic CMUdict phoneme repairs in `GboardRamblerLoanSpell.cleanCmuLoanSpelling()` (`up*` `অপ`→`আপ`, `-ted/-ded` `টিড/ডিড`→`টেড/ডেড`, `াইঅন্ট`→`ায়েন্ট`, `*body`→`বডি`, `*one`→`ওয়ান`, `ন্চওয়`→`নচুয়া`, `exp*`→`এক্সপ`, `multi*`→`মাল্টি`, `-nce`→`ন্স`) plus 60+ curated everyday workplace/tech loanwords (`client` → **`ক্লায়েন্ট`**, `everything` → **`এভরিথিং`**, `android` → **`অ্যান্ড্রয়েড`**, `fluency` → **`ফ্লুয়েন্সি`**, `multilingual` → **`মাল্টিলিঙ্গুয়াল`**, `updated` → **`আপডেটেড`**, `downloaded` → **`ডাউনলোডেড`**, `everybody` → **`এভরিবডি`**, `everyone` → **`এভরিওয়ান`**, `eventually` → **`ইভেনচুয়ালি`**).
- **True Multilingual Mixed Bangla + English (`abc → বাংলা`) Even in English-Heavy Clauses:** Updated `GboardRamblerSentenceLang.emitSentence()` so mixed clauses where English words outnumber Bangla words (e.g., `Ajke kalke client meeting and everything.`) still convert definite Bengali words to Bengali Unicode while keeping all English words in English Latin (`আজকে কালকে client meeting and everything.`), while pure English clauses remain 100% untouched.
- **Lexicon-Backed Hyphenated Case-Suffix Auto-Joiner:** Updated `GboardRamblerBanglaNormalizer` to join `<bengali>-<suffix>` (`কে`, `টা`, `টি`, `তে`, `এর`, `রা`, `গুলো`, `ই`, `ও`) whenever `word + suffix` is a valid Bengali word in the 89,556-word lexicon (`কাল-কে` → **`কালকে`**, `আজ-কে` → **`আজকে`**, `কাজ-টা` → **`কাজটা`**) while preserving compound hyphens like `বাংলা-ইংলিশ`.
- **Faster In-App OTA Installation on All Android 12–16 Devices:** Added `PackageInstaller.SessionParams.setInstallScenario(PackageManager.INSTALL_SCENARIO_FAST)` (API 31+) so ART defers heavy synchronous `dex2oat` compilation of Gboard's 32.9 MB DEX to idle time after tapping **Update**, plus 4× larger 256 KB session staging buffer.

## [32.1.0] - 2026-11-28

**Language-Wide L3/L4 Dental-Retroflex, Jofola (`্য় → ্য`), `ৈ → ই` & Colloquial Verb (`-তেসি → -তেছি`) Orthography Upgrade.**

- **Eliminated Illegal Bengali Jofola (`্য়` → `্য`) at Both Source & Post-Commit:** Fixed `GboardRamblerScriptFix.transliterate()` so `HASANTA + y` emits `\u09CD\u09AF` (`্য`) instead of illegal `\u09CD\u09DF` (`্য়`), and added unconditional `fixIllegalJofola` cleanup in `GboardRamblerBanglaNormalizer` (`ব্য়াপার` → **`ব্যাপার`**, `ব্য়বহার` → **`ব্যবহার`**).
- **Level-3 & Level-4 Romanized-ASR Phonetic Skeletons in `GboardRamblerBanglaLexicon` (0 ms blocking, zero false positives on 89,556 valid Bengali words):**
  - **Level-3 (`skeleton3`, top 25,000 spoken words):** Collapses dental ↔ retroflex (`ট/ঠ/ত/থ`, `ড/ঢ/দ/ধ`), initial `আ ↔ অ`, and Avro diphthongs (`ৈ → ই`, `ৌ → উ`), automatically repairing thousands of unseen Romanized-Banglish spelling artifacts (`ফাতাফাতি` → **`ফাটাফাটি`**, `থিকমতো` → **`ঠিকমতো`**, `আবস্থা` → **`অবস্থা`**, `মোটামুতি` → **`মোটামুটি`**, `তারাতারি` → **`তাড়াতাড়ি`**, `কথিন` → **`কঠিন`**, `দুস্তু` → **`দুষ্টু`**, `মিস্তি` → **`মিষ্টি`**, `চেস্তা` → **`চেষ্টা`**, `স্পস্ত` → **`স্পষ্ট`**, `অনুস্থান` → **`অনুষ্ঠান`**).
  - **Level-4 (`skeleton4`, top 10,000 spoken words, guarded by `sk3` edit distance ≤ 1):** Repairs Romanized `a/o/u` vowel-sign drops (`একদাম` → **`একদম`**, `ফতাফাতি` → **`ফাটাফাটি`**, `পরাতা` → **`পুরাটা`**).
  - **Colloquial Bengali Verb Ending & Word-Final `ৈ` Repair:** Automatically fixes OOV `-তেসি/-তেসে/-তেসো/-তেসেন/-তেসিলাম` → `-তেছি/-তেছে/-তেছো/-তেছেন/-তেছিলাম` (`লিখতেসি` → **`লিখতেছি`**, `বলতেসি` → **`বলতেছি`**, `করতেসি` → **`করতেছি`**, `বুঝতেসে` → **`বুঝতেছে`**) and OOV trailing `ৈ` → `ই` (`সবৈ` → **`সবই`**).
- **Real-Phone Dictation Polish & Stronger Gemini Prompt:** Added `কলিরলি` → `ক্লিয়ারলি`, `বেশিভাগ` → `বেশিরভাগ`, `এখান তো` → `এখন তো`, `মাছ অ্যাকিউরেট` → `মাচ অ্যাকিউরেট`, strengthened `GEMINI_PURE_BANGLA_INSTRUCTION` for fast colloquial Bangladeshi speech, and added full unit-test coverage in `RamblerBanglaRuntimeTest`.

## [32.0.0] - 2026-11-28

**Live Gemini Rambler+ Bangla Academy Script Prompt Injection, Zero-Delay Non-Blocking Lexicon, Bulletproof `সব-i` / `হৈতেচে` / `বানানটা` Fixes & ~3.9 MB Slimmer APK.**

- **Live Gemini Rambler+ Active-Keyboard Bangla Script Injection (`RamblerCustomInstructionRules` + `RamblerTextPipeline`):**
  - Refreshes the active Gboard keyboard (`বাংলা` vs `abc → বাংলা` vs `English (US)`) on **every single mic tap** (`captureSessionContext`), not just extension activation.
  - Automatically injects a concise, Bangla Academy **language and script convention** directly into **Google's live Gemini Rambler+ `<custom_instruction>`** (`user_preferences` Bundle, merged cleanly with any user custom rules) whenever `বাংলা` or `abc → বাংলা` is active — so Gemini Rambler+ itself transcribes fluent, context-aware Bangla Academy Bengali (`বানানটা এখনো ভুল হচ্ছে।`, `সবই`, `ঠিকমতো`) directly from audio instead of emitting Romanized Banglish for Avro to guess. Leaves `English (US)` completely untouched.
- **Zero-Delay Non-Blocking Bengali Lexicon (`GboardRamblerBanglaLexicon`):**
  - Removed synchronous commit-thread blocking (`READY.await` / `loadNow` on commit) so voice dictation commits incur **0 ms delay**.
  - Slimmed `GboardRamblerBanglaLexiconData` to a fast **89,556-word** spoken+core valid set (`29,423` frequency-ranked spoken words + core `bn_BD` roots), preloaded asynchronously at extension activation / mic tap in **< 60 ms** (~200 KB smaller).
- **Bulletproof Post-Commit Safety Net Fixes:**
  - Fixed `সব-i` in Mixed mode (`abc → বাংলা`) in both `GboardRamblerSentenceLang` (enclitic check now runs **before** `T_EN_GRAM` skip and handles all Unicode hyphens/dashes `-`, `‐`, `‑`, `–`, `—`, `−`) and `GboardRamblerBanglaNormalizer` (final failsafe for any stray `<Bengali><dash>i/o/e` → `সবই` / `বাংলা-ও`).
  - Fixed broken Avro/ASR forms: `হৈতেচে`/`হৈতেছে`/`hoitese`/`hoiteche` → **`হচ্ছে`**, `ঠিকমত` → **`ঠিকমতো`**, and natural noun+`তা` → `টা` phrases (`বানান তা` → **`বানানটা`**, `কথা তা` → **`কথাটা`**, `জিনিস তা` → **`জিনিসটা`**, etc.).
- **~3.9 MB Slimmer APK (Zero Features Lost):**
  - Optimized all 34 `patches/src/main/resources/settings-previews` PNG/JPG/MP4 previews (`4.55 MB` → `0.89 MB`, **-3.66 MB**) plus the leaner Bengali lexicon (**-0.20 MB**) while keeping all 60 patches and every visual preview crisp and intact.

## [31.9.0] - 2026-11-28

**Full-Language 190,405-Word Offline Bengali Orthography Engine + Android 14–16 In-App Auto-Updater Fix.**

- **Full-Language 190,405-Word Offline Bengali Orthography & Phonetic-Skeleton Engine (`GboardRamblerBanglaLexicon` + `GboardRamblerBanglaLexiconData`):**
  - Generated reproducibly by `scripts/build_bangla_lexicon.py` combining **OpenBangla Keyboard** (`159,384` words, GPL-3.0), **LibreOffice `bn_BD` Hunspell** (`79,224` Bangladesh Bangla Academy roots, GPL-2.0+/LGPL/MPL), and **HermitDave FrequencyWords** (`27,753` spoken frequency ranks, MIT/CC-BY-SA) into ~526 KB gzipped data (~4.5 MB flat UTF-8 byte blob at runtime with binary-search lookup in ~5 µs and zero 190K String GC overhead).
  - **Zero false positives on valid Bengali words:** Every word already in the 190,405-word authoritative dictionary stays untouched (after curated Bangla Academy normalizations).
  - **Level-1 Strict Homophone Skeleton:** Automatically repairs *any* `শ/স/ষ`, `ণ/ন`, `ি/ী`, `ু/ূ`, `য/জ`, `ড়/ঢ়/র`, `ৎ/ত`, `ং/ঙ`, `ঁ` misspelling across the entire Bengali language (`পরিক্ষা` → **`পরীক্ষা`**, `বিস্ববিদ্যালয়` → **`বিশ্ববিদ্যালয়`**, `ভবিস্যত` → **`ভবিষ্যৎ`**, `প্রস্ন` → **`প্রশ্ন`**, `বৈসিস্ট্য` → **`বৈশিষ্ট্য`**, `বাংলাদেস` → **`বাংলাদেশ`**, `জিনীষ` → **`জিনিস`**, `মানুস` → **`মানুষ`**, `পৃথিবি` → **`পৃথিবী`**, `সুনতে` → **`শুনতে`**, `সিক্ষক` → **`শিক্ষক`**).
  - **Level-2 Aspiration, Jofola (`ব্য`↔`বে`) & Geminate Skeleton:** Repairs missing/extra aspiration, jofola shifts, and geminates across the top 22,000 spoken Bengali words (`বেবহার` → **`ব্যবহার`**, `উপস্তিত` → **`উপস্থিত`**, `খাছি` → **`খাচ্ছি`**, `বুযে` → **`বুঝে`**).
  - **Agglutinative Suffix Fallback:** Strips standard Bengali suffixes (`গুলোতে`, `গুলোই`, `গুলোর`, `গুলো`, `দের`, `টা`, `টি`, `কে`, `তে`, `এর`, `ই`, `ও`, etc.), repairs the stem, and re-attaches the suffix (`পরিক্ষাতে` → **`পরীক্ষাতে`**, `অবস্যই` → **`অবশ্যই`**, `বিস্ববিদ্যালয়গুলো` → **`বিশ্ববিদ্যালয়গুলো`**).
- **Fixed Android 14 / 15 / 16 (Samsung One UI) In-App Auto-Updater Install Handoff (`RamblerAutoUpdater` + `RamblerEnhancementsActivity`):**
  - Moved 92 MB `PackageInstaller` APK streaming + `fsync()` completely off the main UI thread into a background thread (`launchPackageInstallerAsync`) with live staging progress (`0%` → `100%`).
  - Replaced `PendingIntent.getActivity(...)` (which Android 14–16 `targetSdk 35` silently suppressed under Background Activity Launch / BAL restrictions) with an explicit package-scoped `PendingIntent.getBroadcast(..., FLAG_MUTABLE)` delivered to a live foreground `BroadcastReceiver` (`RECEIVER_NOT_EXPORTED`) that immediately invokes `startActivity(confirm)` directly from the resumed foreground Activity (and queues for `onResume()` if backgrounded).
  - Added a 10-second OEM safety watchdog, clear error reporting, and a 1-tap **"Save to Downloads"** fallback (`MediaStore.Downloads`) so updates can never silently stall.

## [31.8.0] - 2026-11-28

**Foolproof Pure Bangla & Mixed Orthography Engine (Post-LLM & Post-ASR Spell Normalizer, Enclitic Fix & Bangla Dari).**

- **New Post-LLM & Post-ASR Bengali Orthography Normalizer (`GboardRamblerBanglaNormalizer`):**
  - Runs on **100% of Bengali dictation commits** in Pure Bangla (`বাংলা`) and Mixed (`abc → বাংলা`) modes — even when the on-device Rambler LLM emits pure Bengali Unicode with zero Latin letters (removed the early `!containsLatin(input)` bailout in `GboardRamblerScriptFix`).
  - Repairs 120+ exact token-boundary Bengali & phonetic loanword misspellings without touching valid Bengali words (`শবদেহ`, `শবদাহ`, `শব্দ` preserved): `শবকিছু` → **`সবকিছু`**, `শবকিছু-আই` → **`সবকিছুই`**, `বুযে`/`বুজে` → **`বুঝে`**, `ভালে`/`ভাল` → **`ভালো`**, `শুন্দর` → **`সুন্দর`**, `শময়` → **`সময়`**, `ওয়টেভার` → **`হোয়াটেভার`**, `ফনেটিকস` → **`ফোনেটিকস`**, `ক্লির্লি` → **`ক্লিয়ারলি`**, `খাছি` → **`খাচ্ছি`**, plus natural compound adverb spacing (`সুন্দর ভাবে` → **`সুন্দরভাবে`**, `ভালো ভাবে` → **`ভালোভাবে`**, `রাইট নাউ` → **`রাইট নাও`**).
  - Performs Unicode NFC + double-nukta cleanup (`ড়়` → `ড়`, `ঢ়়` → `ঢ়`, `য়়` → `য়`) and converts sentence-ending ASCII `.` after Bengali letters into standard Bengali dari (`।`) in Pure Bangla mode while preserving ellipses (`...`), URLs, and emails.
- **Fixed Hyphenated `-i` Enclitic Conversion & Expanded Curated Dictionaries:**
  - Fixed `GboardRamblerScriptFix` & `GboardRamblerSegmentLock` so hyphenated `-i` emits Bengali emphatic enclitic **`ই`** (joining native bases like `সবকিছুই`, `সবই`, `এখনই`) instead of English pronoun `আই`.
  - Expanded `GboardRamblerScriptFix.EXCEPTIONS` (120+ `shob*`/`bujh*`/`bhalo*`/`shundor*`/`shomoy*` entries, fixed double-nukta literals) and `GboardRamblerLoanSpell.CURATED_BANGLA_LOANS` (+34 curated everyday English-in-Bangla loanwords: `হোয়াটেভার`, `ফোনেটিকস`, `রাইট`, `নাও`, `সেয়িং`, `রিটেন`, `শুড`, `সাপোজড`, `অ্যাকিউরেট`, `প্রপারলি`, etc.), prioritizing `EXCEPTIONS` → `CURATED_BANGLA_LOANS` → Avro Tier-1 ahead of raw CMUdict phonemes.
  - Strengthened `GboardRamblerLiteScriptRuntime.ALL_BANGLA_SCRIPT_RULE` to explicitly guide the on-device Rambler LLM toward standard Bangla Academy spelling and Bengali dari (`।`).
- **End-to-End Regression Coverage:** Added `pureBanglaOrthographyNormalizerFixesAllScreenshotSpellings()` verifying both 100%-Bengali LLM output and Romanized ASR paths, plus valid-word preservation.

## [31.7.0] - 2026-11-28

**Original Rambler Bangla Patches UI (Zero Upstream Repo Icons), Complete Keyboard/Clipboard Migration & Hardened About App Auto-Updates.**

- **Original Rambler Bangla `Patches` Visual Identity (`GboardPatchesSettingsActivity`):**
  - Replaced upstream `jasonwu1994/Gboard-patches`'s Google Blue Material Expressive styling and circular icon badges with Rambler Bangla's own Deep Navy / Ocean / Amber palette (`#070C14` / `#101927` dark, `#F2F5F9` / `#FFFFFF` light), branded gradient hero banner (`RAMBLER BANGLA · v31.7.0`), crisp `16dp` bordered card containers, tracked uppercase amber-bar section headers, and clean border-card typography (zero upstream repo icons).
- **Complete Keyboard & Clipboard Migration out of `Rambler Enhancements` into `Patches`:**
  - **Patches → Keyboard:** Promoted **AMOLED Dark Keyboard (#000000)**, **@Mention & Email Strip** (new `GboardAtMentionSettingsFeature` including Add custom `@mentions`, Learned preview/clear, and optional Native email provider completion), and **Hide launcher icon** to direct 1-tap switches right inside `Patches → Keyboard`, alongside **Appearance & Theme**, **Layout & Toolbar**, and **Typing Tools & Gestures**.
  - **Patches → Clipboard & Sharing → Clipboard:** Added **Quick-paste direct clipboard chip** alongside **Drag-to-reorder clips** and all clipboard patches.
  - **Pure Voice `Rambler Enhancements`:** Removed `@Mention & email strip` and keyboard/clipboard hidden flags from `RamblerEnhancementsActivity` (`RamblerHiddenFlagOverrideRuntime.voiceEntries()`).
- **Hardened `Settings → About → App auto-updates`:**
  - `GboardAboutPageResourcePatch` now runs in `finalize` and writes explicit `android:targetPackage`, `android:targetClass="dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"`, `android:focusable="true"`, `android:selectable="true"`, and `section="updates"` for rock-solid Android 14–16 launch.
- **Full-Text Search Index & Docs Sync:** Regenerated `GboardSettingsSearchIndexData.java`, updated `README.md`, `docs/index.html`, SVGs, and Morphe manifests (`patches-bundle.json`, `patches-list.json`) with complete GPL-3.0/MIT/MPL-2.0/BSD/§7c credits.

## [31.6.0] - 2026-11-28

**Production Settings Redesign: App Auto-Updates under About, 4-Section Patches Tab & Moved Keyboard/Clipboard/Launcher Controls.**

- **App Auto-Updates moved under Settings → About:**
  - `GboardAboutPageResourcePatch` now adds **App updates** directly under **Settings → About** (right after Author & Patch Version), launching a dedicated **App updates** screen (`RamblerEnhancementsActivity`, `section="updates"`) with the **Auto-check for updates** toggle, **Check for updates now**, SHA-256 `SHA256SUMS.txt` verification, and 1-tap `PackageInstaller` updates.
- **Redesigned 4-Section Patches Tab (Distinct Rambler Bangla Organization):**
  - Replaced upstream's flat generic "Features" + "More settings" layout with 4 clean, purpose-built sections (all 100% searchable with regenerated `GboardSettingsSearchIndexData.java`):
    1. **Keyboard:** *Appearance & Theme* (now including **AMOLED Dark Keyboard (#000000)** alongside Frosted Glass, Custom Theme, Rounded Keyboard, Spacebar Logo, Emoji Size), *Layout, Keys & Toolbar*, *Typing Tools & Gestures*, and a direct 1-tap **Hide launcher icon** toggle.
    2. **Voice & Smart Input:** *AI & Voice Input* and *Dictionaries & Predictions*.
    3. **Clipboard & Sharing:** *Clipboard* (now including **Drag-to-reorder clips** moved from Rambler Enhancements) and *FTP Server*.
    4. **System & Preferences:** *Language*, *Settings Style*, *Backup & Restore*, and *Developer Options*.
- **Focused Rambler Enhancements Tab:** Removed keyboard/launcher/updater controls from `RamblerEnhancementsActivity` so **Rambler Enhancements** stays cleanly dedicated to Rambler+ voice, Bangla script/phonetics, Hex waveforms, per-app rules, dictionary/contacts, snippets/replace, and dictation stats/history.
- **Homepage & Navigation Map:** Updated `README.md`, `docs/index.html`, `docs/banner.svg`, `docs/feature-showcase.svg`, and Morphe manifests (`patches-bundle.json`, `patches-list.json`) with a clear Settings Navigation Map and complete GPL-3.0/MIT/MPL-2.0/BSD/§7c credits.

## [31.5.0] - 2026-11-28

**Pure Bangla Natural Spelling Overhaul, Hyphenated Enclitic Fix, SHA-256 Verified In-App GitHub Auto-Updater & 2-Minute Setup Guide.**

- **Fixed Pure Bangla (`বাংলা`) narration spellings & hyphenated enclitics:**
  - Wired **curated modern Bengali loanwords** (`CURATED_BANGLA_LOANS`: 70+ everyday words including `english` → `ইংলিশ`, `understand`/`understands` → `আন্ডারস্ট্যান্ড`/`আন্ডারস্ট্যান্ডস`, `clearly` → `ক্লিয়ারলি`, `voice` → `ভয়েস`, `mixture` → `মিক্সচার`, `language` → `ল্যাঙ্গুয়েজ`, `settings` → `সেটিংস`, `example` → `এক্সাম্পল`) + the **2,265-word Avro Tier-1 dictionary** (`GboardRamblerTier1`) ahead of raw CMUdict phonemes in Pure Bangla mode (`layout == 1`), plus `wellFormed`/`repair` validation.
  - Added systematic CMUdict cleanup (`GboardRamblerLoanSpell.cleanCmuLoanSpelling`) across all 17,841 table entries fixing initial `un-`/`under-` (`অ` → `আ`), `-ear`/`-eer` (`ির্লি` → `িয়ারলি`), `oi`/`oy` glides (`য়স` → `য়েস`), double-`জজ` plurals (`জেস`), and voiced plural `-s` (`জ` → `স`).
  - Fixed hyphenated Bengali enclitic particles in Mixed mode (`abc → বাংলা`): `সব-i` → **`সব-ই`**, `বাংলা-o` → `বাংলা-ও`, `কাজ-e` → `কাজ-এ` instead of misclassifying `-i` as English `"I"`.
  - Updated Pure Bangla LLM prompt (`GboardRamblerLiteScriptRuntime`) to request natural modern Bengali spellings.
- **In-App GitHub Auto-Updater (`RamblerAutoUpdater`):**
  - Added **Auto-check for updates** toggle (default ON, checks at most once every 12h when opening **Rambler Enhancements**) and **Check for updates now** button under **App updates (GitHub Releases)**.
  - Strictly allowlisted to `api.github.com/repos/muhib-karim/Rambler-Bangla/releases/latest` and `github.com/muhib-karim/Rambler-Bangla/releases/download/`, verifies downloaded APK's **SHA-256** against `SHA256SUMS.txt` fail-closed, and launches Android's native 1-tap `PackageInstaller` update sheet directly inside the app (no browser or GitHub hunting required).
- **Beginner-Friendly Setup & Dictation Guide:** Added a clear step-by-step **How to Set Up & Use Rambler Bangla (2-Minute Guide)** to `README.md` and `docs/index.html`.

## [31.4.0] - 2026-11-28

**True 3-Keyboard Rambler Dictation Modes, Custom Rambler Bangla App Logo (`র`) & Live Hide Launcher Icon Toggle (Issue #39).**

- **3-Keyboard Active-Mode Dictation Overhaul (no `Bangla (Latin)` keyboard required):**
  - Reads Gboard 18.5.4's active `InputMethodEntry` (`Lpev;` → `ImeDef.stringId` + layout variant) alongside `fhv.w()` on `AgenticDictationExtension.onActivateInternal`, cleanly distinguishing `বাংলা (বাংলাদেশ) — বাংলা` (`bn-BD` / `ime_bengali_bangladesh`), `বাংলা (বাংলাদেশ) — abc → বাংলা` (`bn-XU` / `ime_bengali_india_transliteration`), `English (US)` (`en-US`), and optional `Bangla (Latin)` (`bn-XA`).
  - Syncs the active keyboard mode directly into **both** the on-device Rambler LLM prompt (`GboardRamblerLiteScriptRuntime`) and the post-ASR engine (`GboardRamblerScriptFix` / `GboardRamblerSentenceLang`):
    1. **`English (US)` — All English / Phonetic Latin:** Always stays in English / phonetic ASCII Latin even when speaking Bangla (`GboardRamblerLayoutPair` no longer silently hijacks `English (US)` into Bengali conversion).
    2. **`বাংলা (বাংলাদেশ)` — `বাংলা` — 100% Bangla:** Always outputs Bengali Unicode script (including spoken English loanwords), even if a commit already contains partial Bengali characters (fixed `containsBengali()` early-bailout bug).
    3. **`বাংলা (বাংলাদেশ)` — `abc → বাংলা` — True Mixed Bangla + English:** Clause-aware intra-sentence code-switching writes spoken Bangla words/clauses in **বাংলা** while preserving English words & clauses in **English** inside the same sentence (e.g., `"পুরা টা বাংলা আসতেসে, English এ আসে না, and then it should understand Bangla English altogether."`).
- **Custom Rambler Bangla App Launcher Logo:** Bundled adaptive (`mipmap-anydpi-v26` + vertical `#2D6FA3`→`#0B1F3B` background + crisp `র` amber-underline foreground + monochrome themed icon) and legacy `mdpi`–`xxxhdpi` launcher icons generated from the project's brand logo (`docs/assets/2-icon-512.png`), wired in `AndroidManifest.xml` (`android:icon` and `android:roundIcon`).
- **Live `Hide launcher icon` toggle (Issue #39):** Added a live switch under **Rambler Enhancements → Keyboard appearance, clipboard & launcher** that cleanly disables/enables `LauncherActivity` via `PackageManager.setComponentEnabledSetting` (restoring the classic Gboard app-icon hide feature while keeping Settings accessible from the keyboard's gear button and Android System → Keyboard settings).

## [31.3.1] - 2026-11-28

**Hotfix: Fixed ART `VerifyError` crash on keyboard load in `Lrmt;-><init>` & Hardened ART/IME Emulator Verification.**

- **Fixed keyboard not loading after `v31.3.0`:** In Gboard 18.5.4's `Lrmt;-><init>(Context, Z)V`, R8 reuses parameter register `p1` for an `int` color return value (`move-result p1`) right before `return-void`. Passing `p1` to `readAmoledDarkKeyboardEnabled(Context)` triggered an ART `VerifyError` when inflating the keyboard theme. Replaced with zero-arg `RamblerEnhancementsSettings.isAmoledDarkKeyboardEnabled()` (using `RamblerFlagRuntime.resolveContext()`), added a clobbered-`p1` unit test in `RamblerBanglaPatchTest`, added clean-decompilation JADX checks, and hardened `android-smoke.yml` with real ART `cmd package compile -m verify -f` + live IME activation check.

## [31.3.0] - 2026-11-27

**Live `AMOLED Dark Keyboard` Toggle (Default OFF) & Persistent `Clipboard Drag-to-Reorder` (60 Morphe Patches).**

- **Live in-app `AMOLED Dark Keyboard` toggle (default OFF):** Gated Gboard 18.5.4's Material 3 GM3 dark palette override (`Lrmt;-><init>`) on `RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(context)` with default **OFF** so stock Material You dark themes keep normal layered dark-gray contrast out of the box instead of collapsing all 4 surfaces to pitch `#000000`. Users can toggle pure `#000000` AMOLED Dark ON or OFF anytime under **Rambler Enhancements → Keyboard appearance & clipboard**.
- **Persistent `Clipboard Drag-to-Reorder` (new 60th Morphe patch, default ON):** Dynamically patches Gboard 18.5.4's clipboard `ItemTouchHelper.Callback` (`fqi`) via `RamblerClipboardReorderRuntime` to support 4-direction (`UP | DOWN | LEFT | RIGHT`) tap-and-hold drag-to-reorder within **Pinned** or **Recent** sections (works on 1/2/3-column staggered grids, locks section headers, preserves card opacity during drag instead of swipe-fade, and persists the new order permanently to `ClipboardContentProvider` by reassigning sorted descending timestamps and cleanly renaming image clip files via `ClipboardKeyboard.ab`). Stationary tap-and-hold (release without dragging) still opens Gboard's Pin/Paste/Delete popup, swipe left/right still deletes with Undo, and Edit Mode stays untouched. Includes a live Settings toggle under **Rambler Enhancements → Keyboard appearance & clipboard**.
- **Maintainer-signed in-place upgrade:** Signed with the persistent Rambler Bangla maintainer certificate (`679cfdec...`) via `.github/workflows/private-test-build.yml` so `v31.3.0` installs seamlessly over `v31.2.0` with zero data loss.

## [31.2.0] - 2026-11-27

**True Native Gboard Suggestion-Strip Integration for `@Mention` Suggestions (Zero Floating Overlay / Zero White Background).**

- **Native Gboard suggestion strip (`InputBundle` / `IKeyboardDelegate` / `CandidateViewBuilder`):** Replaced the floating custom `HorizontalScrollView` pill bar with direct native `Candidate` (`owu`) injection into Gboard's own suggestion strip (`pbh.K`, `pbo.aa`, `phr.aw`). Personalized `@handles` (`@username`, `@team`, etc.) now render natively inside Gboard's suggestion bar with exact theme matching (AMOLED `#000000`, Material You Dark/Light, Frosted Glass blur, and Custom Themes), native typography/dividers, tap-to-insert (`-10002`), and native long-press/drag-up "Remove suggestion" (`-10031`).
- **Maintainer-signed APK:** Signed via `.github/workflows/private-test-build.yml` (`679cfdec...`) so upgrading from `v31.1.0` installs seamlessly in-place with zero uninstall and zero data loss.

## [31.1.0] - 2026-11-27

**100% Personalized `@Mention` Strip Suggestions & Persistent Maintainer-Key APK Signing.**

- **Personalized `@` suggestions (zero fixed standalone defaults):** Removed hardcoded `DEFAULT_EMAIL_DOMAINS` backfill from standalone `@` mentions and defaulted Gboard's fixed `enable_email_provider_completion` override OFF so typing `@` / `@u` surfaces only your own learned `@handles` (`@username`, `@team`, etc.), ranked by frequency and recency. Common email-domain fallback now applies only in explicit email-address context (`name@g`).
- **Reliable learning across every input flow:** Captures all newly completed `@handles`/`@domains` in the buffer, flushes pending `@tokens` on Send/Enter/field-clear, field-switch (`onStartInputView`), and keyboard close (`onInputWindowHidden`) without false-learning backspaced typos, and learns dictated `@handles` in `RamblerTextPipeline` (strictly fail-closed in password/incognito fields).
- **In-app `@Mention` management:** Added an **Add custom @mentions or domains** dialog and top-learned preview inside Rambler Bangla Settings alongside live toggle and Clear All.
- **Persistent maintainer signing key:** Signed the `v31.1.0` Release APK with the repository's persistent maintainer certificate (`679cfdec...`) via GitHub Actions (`private-test-build.yml`), enabling seamless in-place APK upgrades on Android without uninstalling.

## [31.0.0] - 2026-11-27

**Rambler+ Activation Fix, `nl-morphe-patches` Integration, SwiftKey-Style `@Mention` Strip Suggestions (59 Morphe Patches), Phonetic Bangla Voice Handoff & In-App Branding.**

- **Fixed Rambler+ activation under Voice typing:** Forced `enable_agentic_dictation`, `config_agentic_dictation`, `enable_jetson_in_toolbar`, `enable_rambler_al_toolbar`, `enable_rambler_toolbar_at_cursor_position`, and `ad_activation_type = 2L` unconditionally in both `GboardRamblerStockPolicy` (`oki.g()`) and `RamblerFlagRuntime` (`oki.x()`), matching stock Pixel rollout and `johninnld/nl-morphe-patches` so `ModuleManager` always loads `AgenticDictationExtension` and selecting **Rambler+** activates immediately without restart.
- **Phonetic Bangla voice dictation reliability:** Wired Gboard's live active language tag (`fhv.w()`) into `GboardRamblerScriptFix` on extension activation, defaulted EN/BN multilingual pairing (`GboardRamblerLayoutPair`) ON for any enabled `bn*` keyboard, and added comprehensive E2E phonetic Bangla + CMUdict loanword + multilingual + protected-span unit tests.
- **SwiftKey-style `@Mention & Email Strip Suggestions` (new Morphe patch + live toggle):** Automatically learns typed `@handles` (e.g. `@username`, `@team`) and email domains (e.g. `@gmail.com`) on-device, displays tap-to-insert Material You pill chips on the suggestion strip when typing `@` / `@prefix`, supports long-press to forget and Settings clear/toggle, enables Gboard's native `enable_email_provider_completion` flag, coexists cleanly with Calculator & Manual Incognito, and stays strictly fail-closed in password/incognito fields.
- **Integrated `johninnld/nl-morphe-patches` Gboard features for Gboard 18.5.4 (3 new Morphe patches, 55 → 59 total with `@Mention` strip):**
  - `AMOLED Dark Keyboard` — dynamic Material 3 `rmt` pure `#000000` dark surface override.
  - `Rambler Toolbar & Revert Extras` — floating Rambler toolbar overflow menu, keep rewritten text on revert, and one-tap direct clipboard quick-paste chip.
  - `Hidden Flags Override` — native Gboard 18.5.4 `okf.g(olk.OVERRIDE)` → `okq.e()` live flag override store with toggles inside Settings.
- **In-app author & branding:** Updated in-app author/repo fields (`Patches`, `About`, and `Rambler Bangla` settings) to `muhib-karim` / `Rambler Bangla` while preserving complete, source-license-compliant upstream credits in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, `NOTICE`, `README.md`, and `docs/index.html`.

## [30.0.0] - 2026-11-27

Unified **Morphe Patcher 2.1.0** patch suite targeting Gboard `18.5.4.993608717-release-arm64-v8a` with **55 selectable Morphe patches** in a single `patches-30.0.0.mpp` bundle, combining Rambler Bangla's Bengali-first phonetic/voice engine with all upstream features from `abotmaker/gboard-rambler-enhancements` (v1.3.4) and `jasonwu1994/Gboard-patches` (v4.5.0).

- **Rambler Bangla Lite Script Policy (Morphe patch):** Dynamically resolves Gboard 18.5.4's JetsonLite cleanup builder (`fja.d`) and prompt owner (`ezn.b`) using fail-closed SHA-256 fingerprint verification, supporting both 18.5.4 and 18.3.1 anchor orderings. Preserves Bengali Unicode for `bn-BD`, `bn-IN`, and `bn-Beng` while respecting explicit `bn-Latn` Romanization.
- **Rambler Bangla Phonetic & Multilingual Engine (Morphe patch):** Ports the complete V29.3+/V29.5 Bengali phonetic transliteration engine (`GboardRamblerScriptFix`, `GboardRamblerSegmentLock`, `GboardRamblerSentenceLang`, `GboardRamblerLoanSpell`, `GboardRamblerLoanTable`, `GboardRamblerTier1`, `GboardRamblerEnglishWords`, `GboardRamblerDiag`, `GboardRamblerLayoutPair`) into the Morphe extension, wired ahead of `RamblerTextPipeline` with fail-closed password/sensitive/incognito field bypass and a native Material You **Rambler Bangla (phonetic & script)** Settings page.
- **Gboard Rambler Enhancements (`abotmaker/gboard-rambler-enhancements` v1.3.4, GPL v3.0):** All 7 patches integrated — Hex by Anomaly Waveform Animation (MIT), Custom Instructions & Per-App Rules, Personal Dictionary (`MUSE_STATS`), Contact Names Sync, Cursor-Aware & Append-Only Editing, App Context, and Rambler Productivity Tools (Smart Search Bars, Spacebar Long-Press Rambler, Toolbar quick-access button, Fix & Learn, On-Device Dictation Stats, Hands-Free Voice Send & Search, Voice Snippets, Find & Replace, Dictation History, Auto Parallel Retry, Longer Dictation Sessions, and JSON Backup & Restore).
- **Gboard Patches / GboardWu (`jasonwu1994/Gboard-patches` v4.5.0, GPL v3.0):** All 46 patches integrated — Advanced Voice Typing, AI Writing Tools, Backup & Restore, Clipboard Enhancements & Custom Character Limit, Custom Theme (Rboard/ZIP), Frosted Glass, Web Clipboard, LAN FTP Server, Floating Web Search, Simple Calculator, OCR / Scan Text, Toolbar Editing Buttons, Long-Press Editing Shortcuts, Swipeable Custom Top Row, Swipe Down to Dismiss, Shift + Backspace Forward Delete, Incognito Mode Toggle, Custom Symbols, G Logo on Spacebar, Rounded Keyboard Panel, Keypress Vibration Intensity Control, Dictionaries & Predictions, Package Rename (defaulting to `Rambler Bangla` / `com.aidev2024.ramblerbangla`), Signature Bypass, and all Gboard feature unlocks.
- **Attribution & Notices:** Full third-party credits and licenses documented in `ATTRIBUTION.md`, `THIRD-PARTY-NOTICES.md`, `NOTICE` (Morphe Section 7c), `NOTICE-cmudict.txt`, and `README.md`.
- **Legacy 18.3.1 standalone patcher & CI preserved:** All 88 Python unit tests and 22 static-suite checks remain intact.

## [PR #26] - 2026-10-25

Identity-rename (`rename/`) correctness fix plus its end-to-end gate. No patcher, runtime, fingerprint or signing changes.

- Fix: `rename/axml_pool.py` `StringPool.rebuild` wrote the Python code-point count into the AXML string-pool length prefixes; the format contract is UTF-16 code units, so a replacement value with an astral character (e.g. an emoji in the app label) produced a corrupt pool entry: aapt2 logs "Bad string block" and reads an empty label, androguard raises `ResParserError`. Covered by unit tests in `tests/python/test_axml_pool.py`.
- Static suite gains an end-to-end identity-rename round-trip gate: a label-variant fixture (`android:label="PixelBoard"`) is renamed to a label containing an astral character, and the exact label must read back through aapt2's strict string-pool parser and androguard. The fixture carries no package-identity strings, so the gate exercises the manifest label rewrite only, not package, DEX or arsc renaming. The suite is now 21 checks; README, CONTRIBUTING, RELEASING, ARCHITECTURE and the Pages site quote the new count, and a homepage check fails on any stale quoted suite count.

## [29.5] - 2026-10-24 (Preview)

Clipboard Recent | History preview (static and host-tested).

- The clipboard panel gets a small Recent | History tab row above the clip list. Recent is the stock list, unchanged; ClipOrder, ClipDrag, ClipSmooth and ClipAccess still act on it. History is a scrolling list of the last 50 unique text clips, newest first, above up to 10 pinned clips that do not count towards the 50. Copying the same text again moves it to the top. Tap pastes into the current field; long-press offers Pin or Unpin and Delete.
- History survives keyboard restarts. It lives in one app-private file in the no-backup directory, written atomically, and is never read before the phone is first unlocked. No network code.
- Recording rides on Gboard's own clipboard read, so it works while the panel is closed. It only records live copies (clipboard timestamp within 10 seconds) of plain text up to 32,768 characters. It skips clips marked `IS_SENSITIVE`, clips Gboard masks, Gboard incognito, clipboard opt-in off, and copies made while a password or no-learning field is active, even if focus moves on before the read is handled. Deleting an entry leaves no copy or hash of its text. History is hidden in those fields too.
- New runtime classes in `extension-src/.../rambler/` (`GboardRamblerClipHistory`, `ClipHistoryPanel`, `ClipHistoryStore`, `ClipHistoryPolicy`, `ClipHistoryGboardPrivacy`). Seven hook calls in seven Gboard methods, each pinned by method hash in `fingerprints/clipboard-history-rc4.json`: IME start, finish and destroy (`aeij`), the clipboard read (`kvk.call`), and panel open, close and view discard (`ClipboardKeyboard`).
- `scripts/build_clip_history.sh BASE OUTPUT` refuses anything but the exact rc4 APK. It checks every hooked method's hash and anchor, that every hook calls an existing runtime method with the right number of arguments, and that every Gboard name the runtime reaches by reflection exists. It also checks that untouched classes and APK entries are unchanged. It adds the runtime as `classes6.dex` and writes an unsigned, zipaligned APK. No resource or manifest changes.
- 9 new Python unit tests (49 in total), including a JVM harness for the store and privacy policy, and synthetic hook, guard and ZIP fixtures.

## [29.4.1] - 2026-10-21

Docs only. No patcher, runtime, fingerprint or signing changes, and no APKs.

- README rewritten as the project homepage: what and why, architecture mermaid (fingerprint guard, smali patch, policy runtime, verify), device-free CI, build from source, fail-closed safety, source-only and legal note, FAQ, roadmap and links. Latest release now points at v29.4.
- GitHub Pages landing page restyled to match: mobile-first, WCAG AA colour tokens, skip link and landmarks, native FAQ, no scripts, external fonts or trackers.
- New stdlib unit tests (`tests/python/test_docs_homepage.py`) keep the README and the site honest: required sections, badges, local links, quoted test count, contrast, no trackers. The CI unit job now runs 40 tests.
- CI: `ci.yml` bumps `actions/checkout` 4 to 7, `actions/setup-python` 5 to 7 and `actions/setup-java` 4 to 6 (Dependabot #15, #17, #16).
- Docs index lists the V29.4 release notes and project documentation.

## V29.4 - 2026-10-18

Source-only release. No runtime or conversion changes against V29.3.

- New maintainer signing key (certificate SHA-256 `679cfdec...2e78`); the V29.3 key is retired. Builds signed with the new key cannot install over V29.3 builds: uninstall once first.
- The maintainer key now lives only in GitHub Actions secrets (plus an offline backup kept by the maintainer). New manual workflow `maintainer-key-check.yml` signs the synthetic fixture with it and checks the signer; it publishes no APK.
- Docs: portfolio README, architecture, user guide and releasing docs, docs index; community files (code of conduct, contributing, PR and issue templates, CODEOWNERS, Dependabot).
- CI: `ci.yml` runs 26 Python unit tests for the patcher helpers and the static suite on every push and pull request.
- Patcher fix: array parameters count as one register slot in `dex_patch.py`, whatever the element type.
- Project website (GitHub Pages), banner, brand sheet, icon showcase and favicon (2026-10-05 to 2026-10-08).
- Fixture hygiene: example emails in the v29.3 corpus, target and golden fixtures replaced with `example.com` addresses.
- Removed the temporary clipboard-mask and instrumented-settings diagnostic probes and their workflows.
- Dependency bumps: `actions/checkout` 4.2.2 to 7.0.1, `actions/upload-artifact` 4.6.2 to 7.0.2.

### Maintainer test builds 245 to 253 - October 2026

Private builds, not public downloads, and not part of this source release.

- 253: compatibility update, two static reviews passed.
- 251: removes the pin exemption for the stray "123" label.
- 250: unpinned path clean; pinned still showed "123".
- 247 to 249: spacebar label and list/popup candidates; not shipped.
- Planned: clause segmentation, phonetic typing with EN/BN toggle, Bangla (Latin).

## V29.3 - 2026-09-24

- One language per sentence in multilingual voice typing.
- Real Bangla spellings for English words (CMU Pronouncing Dictionary plus reviewed overrides).
- Protected text: #hashtags, @handles, links, emails and times stay in Latin letters.
- Clipboard drag-to-reorder (in development).
- Host corpus of 292 cases passes all gates.

## V29 - 2026-09-23

- Bangla spelling normalization: garble-resistant English near-match demotion and a 2,265-pair roman-to-script table.

## V28 / v28d

- Segment-locked multilingual dictation. Last stable baseline.
