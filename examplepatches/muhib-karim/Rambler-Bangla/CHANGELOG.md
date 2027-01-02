# Changelog

All notable changes to Rambler Bangla. Dates are AEST/AEDT.

## [47.4.0] - 2027-01-01

### Added
- **Video-accurate Sage Cat & Blush Cat Live Themes + 60-preset community expansion:** Matches the viral pastel neko typing animation with **Sage Pastel** / **Blush Milk** decks, **Soft White Pill (`pastel_pill`)** rounded keys with subtle drop shadow, **Ink Paw Stamps (`paw_stamp`)**, centered Spacebar paw emblem, and half-lidded deadpan cat eyes with curved rubber-hose Bezier arms. Expands Live Themes & Effects to **60 curated presets**, **45 animated scenes** (adding *Catppuccin Mocha & Latte*, *Tokyo Night*, *Dracula Velvet*, *Nordic Frost*, *Gruvbox Retro*, *Rosé Pine*, *AMOLED Edge RGB*, *Quantum Black Hole*, *Cozy Cat Café*, *Sage Pastel*, *Blush Milk*), **11 keycap surfaces** (adding *Soft White Pill* & *AMOLED Neon Rim*), **20 tap effects** (adding *Ink Paw Stamps*, *Cyber Lightning*, *Cosmic Supernova*, *Heart Pop*, *Bubble Wrap Pop*), **10 interactive buddies** (adding *Calico Stretch Cat*, *Bongo Cat*, *Mochi Bunny*, *Capybara Chill*), **14 accents** (adding *Sage*, *Mauve*, *Crimson*, *Gold*), and **18 procedural sound packs** (adding *Creamy Linear (ASMR)*, *Bubble Wrap Pop*, *Ice Glass Clink*, *Soft Cat Purr / Meow*).

### Fixed
- **Every single tap extends curved reaching arms across all 10 buddies (even muted/stock sound):** Removes the `tapCounter % 3 == 0` and cooldown gate in `RamblerLiveThemeRenderer`, triggers immediate touch-down arm extension from `RamblerLiveThemesRuntime.onKeyboardTouchEvent` with deduplicated `upgradeRecentTapKeyCode` upgrades from `onPressEffectSound` (no double counting or duplicate effects), adds multi-touch `ACTION_POINTER_DOWN` support to `RamblerLiveThemePreviewView`, and upgrades all existing buddies (*Neko Cat*, *Bengal Cub*, *Shiba Pup*, *Android Bot*, *Tok Spacebar*) to the zero-allocation curved Bezier reach-arm helper.

### Changed
- **Cleaner GitHub & Pages homepage:** Removed the detailed `docs/stats-card.svg` traction dashboard embed from `README.md` and `docs/index.html` while keeping the compact top live download badge intact.

### Testing
- Expanded `RamblerLiveThemesTest` (`60` presets, `45` scenes, `11` surfaces, `14` accents, `20` tap effects, `11` buddies, `18` sounds / `16` WAV synth packs, 60-seed Surprise Me harmony, `everyTapExtendsCurvedArmsVideoPresetSurfacesAndTouchDedup`), updated `GboardLiveThemesSettingsFeatureTest`, added negative `stats-card.svg` assertions to `tests/python/test_docs_homepage.py`, updated version assertions in `GboardPatchesMenuModeTest`, `RamblerBanglaRuntimeTest`, and `RamblerEnhancementsTest`, and added `sage_cat_typed_ok` smoke coverage to `scripts/patches_audit_e2e.py`.

## [47.3.1] - 2027-01-01

### Fixed
- **Help & feedback Back navigation (#339):** Tracks `exitOnEmptyBackStack` in `GboardPatchesSettingsOrchestrator` and passes `EXTRA_EXIT_ON_BACK` from `GboardHelpFeedbackRuntime.buildHelpFeedbackScreenIntent()` so tapping Back (toolbar arrow, system Back, or back gesture) from a **Help & feedback** screen launched via Gboard Settings or the Rambler Hub finishes cleanly back to the previous screen instead of dropping into the Patches root screen. Preserves Back-to-Patches when opened from inside Patches, persists across recreation, and clears the live exit policy on unflagged `onNewIntent` reuse.

### Testing
- Added `replacePathWithExitOnEmptyBackStackExitsInsteadOfShowingRoot`, `exitOnEmptyBackStackAppliesOnlyAfterNestedBackStackDrains`, `replacePathOverloadsAndRootOpenManageExitOnEmptyBackStackFlag`, and `setExitOnEmptyBackStackUpdatesLivePolicyWithoutSideEffects` in `GboardPatchesSettingsOrchestratorTest`, updated `GboardHelpFeedbackRuntimeTest`, and added Robolectric end-to-end tests in `GboardSettingsNavigationIntentTest` (system Back, toolbar Up arrow, recreation persistence, unflagged `onNewIntent`, in-Patches root navigation, and unflagged navigation path).

## [47.3.0] - 2027-01-01

### Added
- **Interactive Stretch Cat (Long-Arm Neko) Live Theme (#336):** Expands Live Themes & Effects to **41 curated presets**, **15 tap effects**, **6 interactive buddies**, **10 accents**, and **14 procedural sound packs**. Adds the **Stretch Cat** preset (`matte_3d_light` deck with Berry Rose `#DF4D74` accent, crisp halo outline on dark/AMOLED decks, dual independent stretching arms that fire on every tap, rapid-typing sky-blue sweat drops, angry Delete brow glare with long-press auto-repeat lock, and warm-orange combo streak badges), **Falling Cat Paws (`paw_fall`)** tap effect, and the zero-asset 22.05 kHz **`bubble_pop`** wooden-bubble sound pack.
- **1-tap anonymous diagnostic logs in Help & feedback (#335):** Turns **Help & feedback** (from Gboard Settings, Patches, and the Rambler Hub) into an in-app reporting screen with pre-filled GitHub Issue Forms (`bug_report.yml`, `bangla_voice_report.yml`, `feature_request.yml`), **Include anonymous logs** opt-out toggle (with synchronous opt-out), scrollable monospace **Preview anonymous logs** dialog, Copy, and Export (`.txt`). Collects strictly allowlisted versions, feature toggles, API 30+ `ApplicationExitInfo` summaries, and own-UID allowlisted warning tags, scrubbed on-device (non-ASCII/Bengali text, emails, URLs, paths, IPs, phones, tokens, hex/base64 blobs, and quoted strings) and URL-budgeted to `<= 3800` chars.

### Fixed
- **Bangla Voice ASR contextual repairs (#337):** Adds zero-false-positive context-gated repairs in `GboardRamblerBanglaNormalizer` for Pure Bangla dictation slips `ঢুক` → `দুঃখ` (emotional/possessive contexts, blocking physical-entry verbs), `কোথায়` → `কথা` (preventing false `?` auto-punctuation while keeping interrogative locations untouched), and `ছাই` → `চাই` (infinitive/request contexts, blocking ash/color phrases), with full user-dictionary override support.

### Testing
- Added `issue337VoiceRepairsAndZeroFalsePositives` in `GboardRamblerBanglaNormalizerRepairTest`, plus `GboardAnonymousLogSanitizerTest`, `GboardAnonymousDiagnosticsCollectorTest`, updated `GboardHelpFeedbackRuntimeTest`, `GboardRamblerSettingsOrganizationTest`, `RamblerLiveThemesTest`, `GboardLiveThemesSettingsFeatureTest`, and hardened `scripts/patches_audit_e2e.py` to scroll for **Include anonymous logs** and **Preview anonymous logs** and smoke-test **Stretch Cat**.

## [47.2.0] - 2027-01-01

### Fixed
- **AI Writing Tools server backend (#329):** Replaces the retired `202504090000_writing_tools_config` pin with Google's accepted `202408051448_prod_sd_config` (`composer_stylization_base` for text stylization) and pins `writing_helper_server_target` / `gboard_imagen_api_host` to `gboardimagen-pa.googleapis.com` with a fail-closed preference guard (`GboardAiWritingToolsServerConfig`).
- **Avro & Fixed-layout composing stability (#329):** Routes `SLIDE_UP`/`SLIDE_DOWN` composable chars (such as `English QWERTY Up-Flick Uppercase` letters) into Avro composing, clears composing cleanly on long-press and slide Backspace, and commits active words before non-Avro slide actions.
- **Live Themes scene visibility with Follow Gboard & Rboard themes (#332):** Extends the pre-draw guard and fallback retries to run when a scene is active with `surface = stock`, re-wraps `root.getBackground()` when Gboard/Rboard swaps themes on the same view, clears `.keyboard-background` / `.expression-keyboard-background` / full-deck containers & background `ImageView`s, and enforces scene contrast on translucent stock controls.
- **Bangla Voice ASR repairs (#333):** Repairs garbled mixed-script year tokens (`du0du7` → `২০২৭` / `2027`) prior to alphanumeric protection, adds spoken 4-digit Bengali year ITN (`দুই হাজার সাতাশ সালেও` → `২০২৭ সালেও`, `উনিশশো একাত্তর সালে` → `১৯৭১ সালে`), spells vowelless lowercase acronyms (`ddp` → `ডিডিপি`) in Pure Bangla mode, and adds targeted zero-false-positive repairs (`দ্দপ` → `ডিডিপি`, `ডিডিপি আড্ডা` → `ডিডিপি বাড্ডা`, `করতে চ্যান` → `করতে চান`, `আপ্তই` → `অ্যাপটি`, `আমার সর করা` → `আমার শেয়ার করা`, `কিবোর্ড পুষ্টি` → `কিবোর্ড পোস্টটি`, `জিবোর্ড এর` → `জিবোর্ডের`, `আসা করি` → `আশা করি`).

### Added
- **Borderless (No Keycaps) surface style (#331):** Adds a 9th keycap surface (`borderless`) that hides regular keycap boxes/borders while keeping a soft translucent spacebar pill and contrast-safe action/modifier accent pills.
- **Match Keyboard Theme tap coloring (#330):** Adds `theme` (**Match Keyboard Theme**) accent mode and makes `auto` follow the active Gboard/Rboard Day & Night palette when no scene is selected, harmonizing all 14 tap effects and swipe trails dynamically while keeping preset iconic colors intact.

### Testing
- Added `GboardAiWritingToolsServerConfigTest`, updated `GboardAiWritingToolsRuntimeTest`, `GboardAiWritingToolsRuntimeLoggingTest`, and `GboardFlagGetterFastPathTest`.
- Added Robolectric regression tests in `RamblerRidmikImeRuntimeTest` (up-flick uppercase, long-press/slide Backspace, non-composable slide commit), `RamblerLiveThemesTest` (`stock` + scene clearing & root re-wrap, `borderless` keycaps, dynamic Day pink / Night monochrome tap coloring), `GboardLiveThemesSettingsFeatureTest`, and `GboardRamblerBanglaNormalizerRepairTest` (full #333 utterance + negative guards + user-dict overrides).

## [47.1.0] - 2026-12-31

### Fixed
- **Live Themes header/suggestion-strip button visibility:** Icon & suggestion-text contrast now follows `cfg.isLightSceneOrDeck()` instead of `isLightSurface()`, so dark animated scenes paired with light keycaps keep 4-dot, gear, emoji, clipboard, GIF, and suggestion chips crisp white while keycap labels and mic icon follow the keycap surface. Applies both `imageTintList` and `PorterDuff.Mode.SRC_IN` color filters cleanly and restores them on disable.
- **Enter, Shift/CapsLock & nested `.keytop` double-opacity:** Clears stock `.background-icon.*` pill alpha (`imageAlpha = 0`, restored on disable), styles `.keytop.for-action-key*` / `.keytop.for-capslock-key.for-capslock-active*` / `.keytop.for-modifier-key.for-modifier-active*` even when original background is `null`, tracks `inKeycap` to prevent double-stacked opacity on `A`/`L`/`Spacebar`, and stops drawing base deck behind custom deck fills.
- **Throttled pre-draw guard & harmony-aware Surprise Me:** Adds a `140ms` throttled `PRE_DRAW_GUARD` (removed cleanly on detach) and ensures **Surprise Me** pairs dark scenes with dark surfaces, light scenes with light surfaces, and *Retro Desktop 98* with *Retro Bevel*.

### Added
- **40 curated Live Themes & Effects (`Patches → Appearance & Theme → Live Themes & Effects`):**
  - Expanded from **22 → 40 presets**, **18 → 33 animated scenes** (*Aurora Borealis*, *Matrix Rain*, *Tokyo Cyber Rain*, *Bioluminescent Jellyfish*, *Nothing Dot Matrix*, *Obsidian Magma*, *Winter Snowfall*, *Solar Dune Sunset*, *Walnut*, *Titanium Machined*, *Circuit Board*, *Porcelain Ceramic*, *Sakura Daylight*, *Matcha Paper*, *Retro Desktop 98*), **5 → 8 keycap surfaces** (*Liquid Lens*, *Brushed Metal*, *Retro Bevel*), **10 → 14 tap effects** (*Ember Sparks*, *Frost Crystal*, *Matrix Glyph*, *Prism Ring*), **4 → 6 buddy modes** (*Shiba Pup*, *Android Bot*), and **10 → 13 sound packs** (*Porcelain Chime*, *Vintage Typewriter* with carriage-return ding on Enter, *Marimba* chords).
- **Homepage & project-site spotlight:** Added `docs/live-themes-showcase.svg`, a dedicated **Live Themes & Effects** section in `README.md`, and a zero-JS 4-tab Live Themes explorer on `docs/index.html`.

### Testing
- Expanded `RamblerLiveThemesTest` (40 presets, 33 scenes, 8 surfaces, 14 tap effects, 6 buddies, 11 WAV synth packs, 40-seed Surprise Me harmony, dark-scene/light-surface header contrast, light-scene charcoal contrast, nested `.keytop`, action/Shift pill removal & full restore), updated `GboardLiveThemesSettingsFeatureTest`, and extended `scripts/patches_audit_e2e.py` to test *Koi Under Glass*, *Neko Tactile*, and *Porcelain Ceramic* live on Android 15.

## [47.0.0] - 2026-12-31

### Added
- **Rambler Live Themes & Effects (`Patches → Appearance & Theme → Live Themes & Effects`, off by default):**
  - **22 one-tap presets** inspired by KliKey (*Koi Under Glass*, *Tok Companion*, *Liquid Glass*, *Spectrum Bars*, *Sakura Breeze*, *Firefly Dusk*, *Monsoon Storm*, *Sky Lanterns*, *Saturn Cosmos*, *Night Skyline*, *Neon Drive*, *Lumen RGB*, *Bitpop Arcade*, *Hi-Fi Vintage Amp*, *Lo-Fi Room*, *Kalimba Acoustic*, *Vector HUD*, *Gelato & Jelly*) and One4Keys (*Neko Tactile* with beveled Matte 3D dark keys + orange accent + fading paw-print tap stamps + sleeping/typing/paw-reaching Cat buddy, *Matte 3D Mechanical Dark/Light*), plus Rambler Bangla's exclusive **Bengal Cub** tiger buddy.
  - **Build Your Own & Surprise Me:** Independently mix 18 animated background scenes (adaptive 60/30 fps, optional API 33+ AGSL Liquid Glass shader, 0% idle drain when hidden), 5 keycap surfaces (translucent glass dark/light, beveled Matte 3D mechanical dark/light, stock), key glass opacity slider, 10 touch-reactive tap effects, swipe glow trail, 4 buddy modes, 8 accents, and 3 battery/motion profiles.
  - **Zero-asset procedural audio & haptics:** `PressEffectPlayerImpl` (`playSound` & `performBasicTapEffect`) hook feeds a polyphonic 22.05 kHz `SoundPool` synth (8 packs including *Pebble*, *Thock*, *Click*, *Lo-Fi Chords*, *Kalimba*, *Bitpop*, *Raindrop*, *Woodblock*) and API 26–33 `VibrationEffect.Composition` haptics (*Plip*, *Thock*, *Crisp*, *Bouncy*, *Soft*).
  - **Interactive live preview card:** Tap and swipe a mini keyboard right inside settings to test scenes, buddies, sounds, and haptics before enabling.

### Testing
- Added `RamblerLiveThemesPatchTest`, `RamblerLiveThemesTest` (all 22 presets, 18 scenes, 10 tap effects, 3 buddies, WAV headers, SDK 26–33 haptics, runtime attach/restore & preview touch), and `GboardLiveThemesSettingsFeatureTest`, updated menu/grouping/search-index/metadata tests (`73` patches), and added live Koi + Neko typing verification to `scripts/patches_audit_e2e.py`.

## [46.0.3] - 2026-12-31

### Fixed
- **Swapped Gboard `IImeDelegate` cursor methods (`gh`/`gg`):** `RamblerBanglaRidmikLayoutsPatch` now provably resolves `getTextBeforeCursor` (`gh` on Gboard 18.5.4) and `getTextAfterCursor` (`gg` on Gboard 18.5.4) from `InputConnectionWrapper` trace markers instead of assuming obfuscated names. Fixes Avro/Ridmik auto-space after punctuation, trailing-space trimming before `।` on chip taps, next-word chip spacing after trailing spaces, single-Space absorption, and `..`/`,,` double-tap escapes.
- **Universal Dari (`।`) auto-space across all Bangla layouts:** Wrapped `LatinIme.p(Lohe;)Z` with `RamblerRidmikImeRuntime.afterStockHandleEvent(...)` so `abc → বাংলা` (`bn-XU`), stock `Bangla` (`bn-BD`/`bn-IN`), `Akkhor`, and `?১২৩` Symbols pages follow Gboard's live **Auto-space after punctuation** setting after Dari (`।`) — including single-Space absorption and `। ` + `।` collapsing, while skipping numeric/after-whitespace/sensitive fields.

### Testing
- Corrected `FakeDelegate` cursor directions in `RamblerRidmikImeRuntimeTest`, added dynamic trace-marker cursor resolution & `LatinIme.p` wrapper tests in `RamblerBanglaRidmikLayoutsPatchTest`, added Robolectric regression coverage for real `gh`/`gg` directions and `afterStockHandleEvent`, and extended `scripts/ridmik_e2e.py` to toggle Gboard's **Auto-space after punctuation** ON and verify live Avro + `abc → বাংলা` (`bn-XU`) spacing on Android 15.

## [46.0.2] - 2026-12-31

### Fixed
- **Avro & Ridmik auto-space after punctuation:** `RamblerRidmikImeRuntime` now follows Gboard's live **Settings → Preferences → Auto-space after punctuation** (`enable_autospace_after_punctuation`) toggle without restart across **Avro**, **Probhat**, **Jatiya (2018)**, and **Jatiya** (including long-press `?`/`!`/`;`/`,` and chip-tap-then-punctuation), while absorbing a single muscle-memory Space, keeping Avro double-tap escapes (`..`/`।।` → `.`, `,,` → `্‌`), collapsing `..` and repeated `?`/`!`, and skipping auto-space after digits (`৩.`, `১,`) or before existing whitespace.

### Changed
- **Unified Easy / Detailed menus:** Extended the synced **Detailed menu** toggle (Easy view by default, zero features removed, search always indexes everything) from the Patches root screen into **Layout & Toolbar** (`5` of `14` in Easy view), **Appearance & Theme** (`5` of `8` in Easy view), and the **Rambler Bangla & Voice** Hub (`8` core cards in Easy view; rules, automation, stats & dictionary appear in Detailed view).

### Testing
- Added Robolectric unit tests for Gboard-synced punctuation auto-space (Avro, fixed layouts & `SharedPreferences` fallback), Patches sub-group Easy/Detailed filtering, and synced Rambler Hub Easy/Detailed toggling.

## [46.0.1] - 2026-12-31

### Added
- **Easy / Detailed Patches menu toggle:** Added a live **Detailed menu** switch right beneath the **Patches** hero header. **Easy view** is now the default (showing the 7 core entries: Rambler Bangla & Voice, Floating Voice Toolbar & Orb, Appearance & Theme, Layout & Toolbar, Clipboard, App Updates, and Help & feedback); toggling on reveals all 20 settings (including Patch UI Language and Developer options). Search still indexes all settings in both views.
- **English-keyboard Bangla → Banglish offline fallback:** When both Parakeet English and TinyASR Bangla are installed in Offline Auto mode on the English keyboard, pure English stays on the fast Parakeet-only path while spoken Bangla automatically runs a secondary TinyASR pass and outputs readable phonetic Banglish (keeping real English words intact).

### Fixed
- **Avro, Probhat & Jatiya chip taps, spacing & next-word predictions:** Hooked Gboard 18.5.4's `LatinIme.t(owu, Z)V` text-candidate click dispatch, added smart `afterCursor` spacing and punctuation auto-space trimming, preserved composing across `UNKNOWN` selection echoes, prioritized LM-first typing preload, and kept `RamblerAtMentionStripRuntime` out of active Avro/Ridmik strips.
- **Offline Mix (TinyASR + Parakeet) fusion & pure-Bangla protection:** Enabled TinyASR + Parakeet dual-engine fusion, prevented fuzzy Parakeet hallucinations from overwriting valid native Bangla words on the Mix keyboard (while preserving `bn-BD` loanword rescue), and skipped loanword flipping when dual fusion detected pure Bangla.
- **Offline Voice Studio 3-model clarity:** Clarified the 3-model optional setup UX in Offline Voice Studio.

### Testing
- Added `GboardPatchesMenuModeTest`, fixed-layout chip-tap/spacing/next-word regression tests for `Probhat`, `Jatiya (2018)`, and `Jatiya` in `RamblerRidmikImeRuntimeTest`, Banglish fallback and Mix fusion tests in `RamblerBilingualFusionEngineTest`, and chip-tap + next-word assertions in `scripts/ridmik_e2e.py`.

## [46.0.0] - 2026-12-31

### Added
- **Telegram TinyASR offline speech engine (Issue #315):** Integrates official `dkaraush/tinyasr` (Apache-2.0, pure Rust, statically linked into 16 KiB-aligned `libtinyasr_jni.so.gz` inside `:offline_voice`) and `TelegramMessenger/TinyASR` (`models/bn.tzf.gz`, 34.2 MiB, ~120 MB RAM) as the new recommended default Bangla offline model — natively handling **both Bangla and English Mix** from a single 34 MB pack without requiring Parakeet dual-engine fusion, plus auto-managed Silero VAD v5/v6 (`silero_vad.onnx.gz`, 1.9 MB) and `.gz` single-file decompression.
- **First-time Offline Mode setup & live progress UX:**
  - Selecting **Offline** in Gboard Voice Typing settings (or via the Radial Wheel) with no speech model installed now immediately prompts with a 1-tap **Download TinyASR Bangla (34.2 MB)** dialog/banner showing live percentage, `MB / total MB`, stage status, `Cancel`, and `Run in background`.
  - **Offline Voice Studio** adds a top **First-Time Setup** card when no ASR model is installed, live inline `%` badges on downloading pack rows, and a persistent **Error Card with `Retry`** if a download fails.
  - Tapping the mic in Offline mode with no model installed starts downloading directly from the IME header banner with live progress updates and a 1-tap `Dictate` button once ready.

### Fixed
- **Rambler+ & cross-mode Bengali district/conjunct spelling repairs (Issue #315):** Added hyphenated `-এ`/`-এর` case-suffix joining for `-গঞ্জ` words (`গপালগানয-এ` → `গোপালগঞ্জে`, `গোপালগঞ্জ-এর` → `গোপালগঞ্জের`), zero-false-positive `-গানয`/`-গনয`/`-গানজ`/`-গনজ`/`-গন্জ` → `-গঞ্জ` morphological suffix repair, and curated Bangladesh district/proper-noun ASR repairs across both Pure Bangla and Mixed dictation modes.
- **Offline/Standard/Rambler+ status copy & engine picker clarity:** Updated voice selector summary to reflect live download/ready state (`Setup needed`, `Downloading… 42% · 14.4 / 34.2 MB`, `Ready · TinyASR Bangla`) and replaced stale `Hex × Humming × Shobdo` copy across Studio, inline menu, and settings search.

### Testing
- Added `RamblerTinyAsrAndFirstTimeUxTest`, extended `GboardRamblerBanglaNormalizerRepairTest` (Issue #315 exact sentence, `-গঞ্জ` suffix & district repairs, Pure Bangla & Mixed modes), and updated catalog/UI/patch/E2E assertions for `TinyASR Bangla` and `libtinyasr_jni.so.gz`.

## [45.0.1] - 2026-12-31

### Fixed
- **Avro & fixed-layout button geometry and Number Row:** Replaced the 5-row Indic `res/kop.xml` keyboard group reference (which pulled in `layout_theme=0x7f15038e` and `res/o2z.xml`, forcing `four_or_more_letter_rows=true`, `enable_number_row=false`, and `show_secondary_digits=true`) with clean 3-row keyboard groups (`rambler_keyboard_group_bn_avro.xml` and `rambler_keyboard_group_bn_fixed.xml`). Avro now matches stock English QWERTY button sizes and respects Gboard's Number Row toggle.
- **Avro composing & suggestion bar persistence:** Updated `RamblerRidmikImeRuntime.onSelectionChanged` to ignore self-caused selection echoes (`IME`, `DELETE`, `IGNORE`, and `EXTENSION` change reasons, plus a short 150ms grace window when reason is unknown) instead of wiping `romanBuf` and clearing candidate chips after every keystroke. External cursor moves and text reloads continue to clear cleanly.
- **Richer, faster Avro & fixed-layout suggestions:** Enabled 1-character prefix completions and cold-start fallback tables (`COLD_START_1CHAR` / `COLD_START_NEXT`), prioritized normal-priority typing preload (`preloadForTypingAsync`, parser/autocorrect preload, and LM prefix index warm-up), added multi-candidate phonetic beam decoding and mid-word prefix hypotheses, integrated curated Banglish and lexicon repair alternatives while preserving explicit Shift choices, added post-Space next-word predictions (with coexistence guard on `RamblerAtMentionStripRuntime`), handled `।` (`U+0964`) in auto-dari / double-tap / auto-dari-off logic, and respected `selectTextCandidate(..., commit=false)`.
- **Bengali voice ASR vowel-glide & orthography repairs:** Added lexicon-verified `িআ` → `িয়া` vowel-glide repair in `GboardRamblerBanglaLexicon` and broadened ASR/Romanized Bengali orthography repairs across both Pure Bangla and Mixed dictation modes (preserving user dictionary overrides).

### Testing
- Expanded `RamblerBanglaRidmikLayoutsPatchTest`, `RamblerAvroSuggesterTest`, `RamblerRidmikImeRuntimeTest`, and `GboardRamblerBanglaNormalizerRepairTest` covering clean 3-row keyboard groups, selection-echo handling, 1-char & mid-word phonetic suggestions, next-word predictions, dari key modes, and vowel-glide voice repairs.
- Added `scripts/ridmik_e2e.py` and `.github/workflows/ridmik-e2e.yml` for live Android 15 KVM emulator verification of Avro button geometry vs English QWERTY, composing persistence, Backspace, and suggestion/next-word chips.

## [45.0.0] - 2026-12-31

### Added
- **Avro Phonetic & Ridmik-style Bangla layouts (Issue #313):** Adds four opt-in layouts directly under **Gboard Settings → Languages → Bangla (Bangladesh)** (alongside stock Bangla and Akkhor, all unchecked by default):
  - **Avro (`অভ্র`, `bengali_avro`):** Deterministic OmicronLab Avro Phonetic 5 ruleset compiled from OpenBangla GPL-3.0 (`avrophonetic.json`, 289 patterns, 40 context rules) with live Bangla composing preview in the text box, OpenBangla `autocorrect.json` shortcuts (1,887 filtered entries), 150k lexicon / LM / phonetic-decoder suggestions with NFC deduplication, learned pick promotion (skipped in incognito), 1-tap raw English chip, Roman-character Backspace, Bengali digits (`০–৯`), mobile auto-dari (`.` → `।`, `..` → `.`, literal `.` after digits), and explicit hasanta+ZWNJ (`,,` → `্‌`).
  - **Probhat (`প্রভাত`, `bengali_probhat`)**, **Jatiya (2018) / UniJoy (`জাতীয় (২০১৮)`, `bengali_jatiya_2018`)**, and **Jatiya (`জাতীয়`, `bengali_jatiya`)**: 11-11-9 two-page Shift layouts modeled on OpenBangla GPL-3.0 (`Probhat.json`, `National_Jatiya.json`) and `m17n` LGPL-2.1+ (`bn-unijoy.mim`) with a dedicated fixed-layout engine supporting Automatic Vowel Forming, optional Bijoy/UniJoy pre-base Kar ordering (`ি/ে/ৈ` before consonant, conjunct/phola/nukta aware), Old-Style Reph (`র্`), Zo-phola after র (`র‍্য`), Auto Chandra (`ঁ`), and optional Traditional Kar joining (ZWNJ).
- **Pure Bangla voice dictation default:** All four new layouts resolve to Pure Bangla (`layout3 = 1`, even if Gboard reports `bn-Latn-BD` for Avro) with matching Voice Orb badges (`অভ্র`, `প্রভাত`, `জাতীয়`).
- **Bangla Typing Suite (Avro & Ridmik) settings:** Added under **Patches → Layout & Toolbar → Keyboard Layouts** with a quick shortcut to Gboard Languages, 5 Avro toggles + Clear learned preferences, and 5 Fixed Layout toggles.
- **Coexistence & fail-closed hardening:** Bails out of `RamblerAtMentionStripRuntime` and `GboardSwiftKeyRuntime` while composing in Avro/Fixed layouts; fails closed on password, numeric, phone, datetime, URI, email, and non-prime symbol keyboards.

### Testing
- Added `RamblerAvroPhoneticParserTest`, `RamblerAvroSuggesterTest`, `RamblerFixedBanglaEngineTest`, `RamblerRidmikImeRuntimeTest`, and `RamblerBanglaRidmikLayoutsPatchTest`; updated asset integrity (`9` → `11` assets), patch catalog (`22` → `23` Rambler patches, `71` → `72` total), and settings grouping/organization tests.

## [44.4.14] - 2026-12-30

### Added
- **Opt-in `Spoof Version` Morphe patch (Issue #308 follow-up):** Adds a standalone resource patch (`default = false`) that raises `AndroidManifest` `android:versionCode` (default `2100000000`, presets `2100000000` / `2147483647` / `999999999`, or any valid positive 32-bit integer) while keeping `android:versionName` untouched and stripping `android:versionCodeMajor` if present. Useful when self-patching with the original `com.google.android.inputmethod.latin` package name so Play Store stops showing Gboard updates, without affecting side-by-side `com.aidev2024.ramblerbangla` installs.
- **`PatchCatalog` option publishing:** `patches-list.json` now serializes Rambler patch options using the same schema as Gboard patches (including `Spoof Version`'s `version_code` and `Rambler Waveform Animation`'s `offline_voice_dev_unlock`).

### Fixed
- **Toolbar panel edit button reconciliation (Issues #303, #282):** Disassembly of Gboard 18.5.4 showed `mwv.F()`/`M()` call `AccessPointsPanelV2.q(true)` before `m(list)`, and `f(pageCount)` only calls `o()` when `PageIndicatorView` visibility flips. Single-page panels could therefore leave the edit pencil hidden or fail to hide it on live 1→0 item removal. Added `o()` calls on `AccessPointsPanelV2.m(List)` and `l()` (replacing `return-void` in place so early branches also reconcile) and preferred direct `f` field lookup with `0x7f0b0089` fallback.
- **Bangla AI chips on English switch & cold start (Issue #268):** Switching active keyboard layouts via `setActiveGboardKeyboard` now notifies `RamblerAtMentionStripRuntime.onActiveKeyboardChanged()` to immediately clear stale Bangla AI smart replies on an empty field. Added `physicalSubtypeLayout3()` so cold-start English subtypes block Bangla AI chips even when EN/BN multilingual pairing is enabled, and expanded browser-field smart-reply suppression.
- **SwiftKey Smart Space Trim anchoring (Issues #267, #256):** Anchors the pending space to the preceding 1–3 character word tail so cursor moves, glide/swipe typing, voice dictation, or non-At-Mention commits cannot cause accidental double-deletion on punctuation. Handles both pre-space and post-space event sequences plus auto-capitalized standalone `"I"`.
- **Generalized Bangla voice conjunct repair (Issue #285):** Expands lexicon-gated repair in `GboardRamblerBanglaLexicon` to handle `য` without nukta (`সমস্সযা`), sibilant-homophone geminates (`সমশ্শয়া`, `সমশ্সয়া`, `অবস্সয়`, `উদ্দেস্সয়`), non-geminate `C+য়` (`সমসয়া`), extra gemination before yophola (`কল্ল্যাণ`), and unique-hit spoken geminate → yophola/bophola/mophola assimilations (`সমস্সা`, `অবশ্শ`, `অবশ্শই`, `উদ্দেশ্শ`, `ভবিস্সৎ`, `ভবিস্সত`, `বক্তব্ব`, `সাহাজ্জ`, `বিশ্শাস`, `বিস্সাস`, `আত্তীয়`, `আত্তবিশ্বাস`, `সত্ত`, `সত্তি`, `যোগ্গ`, `অভ্ভাস`, `সাব্বস্ত`, `বন্না`).
- **Bangla/Akkhor ZWNJ/ZWJ runtime optimization (Issues #293, #287):** Caches the `rambler_bangla_body_marker` integer resource ID to avoid per-measure/per-layout `getResourceEntryName` lookups and tracks all observed Bangla/Akkhor body views in a `WeakHashMap` so preference toggles refresh both layouts immediately.
- **Ridmik spacebar swipe cancel-on-backtrack (Issue #283):** Sliding back below the 80% threshold before finger-up now cancels the language switch while keeping touch events swallowed (no accidental space insert). Default Quick short swipe is unchanged.

### Testing
- Added `RamblerSpoofVersionPatchTest`, `AccessPointsPanelV2` `m()`/`l()` branch-target patch contract tests and single-page runtime sequence test, Bangla→English live strip dismissal & cold-start subtype tests, anchored Smart Space Trim tests, expanded Bangla conjunct repair & valid-word preservation tests, dual-body Akkhor toggle test, and Ridmik backtrack cancel test.

## [44.4.13] - 2026-12-29

### Fixed
- **Morphe Manager 2.14 / Patcher 2.10 compatibility (Issue #308):** Patcher 2.10 now compiles `.catch` directives inside `addInstructions()` and supplies the resulting exception metadata automatically. The shared Gboard and Rambler enhancements helper assemblers now accept assembler-supplied try/catch blocks instead of rejecting them, while keeping the manual fallback for older Patcher builds. This resolves the `Helper assembler already supplied exception metadata` failure in Access Points menu style and prevents the same failure in every other catch-bearing patch.

### Testing
- Added regression coverage for assembler-supplied exception metadata in both helper paths and retained coverage for manual catch assembly on older Patcher builds.
- Verified the built `patches-44.4.13.mpp` against Gboard `18.5.4.993608717-release-arm64-v8a` with Morphe CLI / Patcher `2.10.0-dev.3`: all 70 patches applied and 0 failed.

## [44.4.12] - 2026-12-27

### Fixed
- **Bangla/Akkhor keyboard background color now matches the active Gboard theme:** The cloned stock Bangla and Akkhor body layouts no longer set an explicit `android:tag` on the root `SoftKeyboardView`. That tag overrode the `.keyboard-body-area` tag supplied by the view's style, so Gboard's styled inflater stopped applying the active theme's background color and fell back to the stock teal `#263238` while English stayed on the proper theme color. The runtime now identifies Bangla layouts only by the marker view ID, preserving the style tag and theme background.

### Testing
- Updated `RamblerBanglaAkkhorLayoutPatchTest` to assert cloned layouts keep the marker ID without overriding the style-provided `android:tag`.
- Refreshed `RamblerAkkhorLayoutRuntimeTest` and version assertions for `44.4.12`.

## [44.4.11] - 2026-12-27

### Fixed
- **Bangla/Akkhor Spacebar width on first open:** Added the `ExpandedChildLinearLayout.onMeasure` entry hook alongside `SoftKeyboardView.onLayout` so the ZWNJ/ZWJ key is hidden before measurement and `ExpandedChildLinearLayout` immediately gives its weight to Spacebar. This removes the temporary 10% right-side gap after switching to stock Bangla or Akkhor until a later relayout.
- **Toggle still OFF by default and in Patches → Layout & Toolbar → Keyboard Layouts:** The **Bangla ZWNJ/ZWJ Key** page (row: **Show ZWNJ/ZWJ key on Bangla layouts**) remains hidden by default and restores the key when turned ON.

## [44.4.10] - 2026-12-27

### Fixed
- **Bangla ZWNJ/ZWJ key now hidden by default and the toggle works (Issue #293):** The extra Zero-Width Non-Joiner / Joiner key (`◀┆▶`) is now hidden by default on both stock Bangla (`bengali_bangladesh`) and Akkhor layouts, so Spacebar uses the extra width. The runtime marker now uses a proper Android-namespaced tag plus a stable view ID, and the hook runs on `SoftKeyboardView.onLayout` so phone, split, and tablet layouts all apply the hide/restore immediately.
- **Toggle moved and renamed:** The option now lives under **Patches → Layout & Toolbar → Keyboard Layouts → Bangla ZWNJ/ZWJ Key** (renamed **Show ZWNJ/ZWJ key on Bangla layouts**). It applies to both stock Bangla (Bangladesh) and Akkhor layouts; turn it ON to restore the key.
- **Removed the duplicate toggle** from Rambler Bangla → Bengali script & voice engine.

### Testing
- Added coverage for Android-namespaced body tagging/marker ID and the Bangla runtime default-hidden/hide/restore flow (`RamblerBanglaAkkhorLayoutPatchTest`, `RamblerAkkhorLayoutRuntimeTest`).
- Extended settings organization/grouping tests for the Patches → Keyboard Layouts toggle.

## [44.4.9] - 2026-12-27

### Fixed
- **Optional toggle for the Akkhor ZWNJ/ZWJ bottom-row key (Issue #293):** The button between Spacebar and Dari (`।`) / Period (`.`) on the Bangla Akkhor layout is Gboard's stock **Zero-Width Non-Joiner / Joiner** key (`◀┆▶`, U+200C tap / U+200D long-press), not a cursor key. It stays **ON by default** to match the standard Bangla layout. Added **Show ZWNJ/ZWJ key on Akkhor** under **Rambler Bangla → Bengali script & voice engine** so users who prefer a wider Spacebar can turn it off and hide the button cleanly.
- **Restored Akkhor Dari (`।`) long-press punctuation:** Reverted the v44.4.5 bottom-punctuation include removal (`res/KaT.xml`), which had missed the ZWNJ/ZWJ key and instead dropped the long-press punctuation popup on the `।` key.

### Testing
- Added unit tests for Akkhor body layout tagging, `bn` ZWNJ/ZWJ `view_id` lookup, and runtime show/hide/restore isolation (`RamblerBanglaAkkhorLayoutPatchTest`, `RamblerAkkhorLayoutRuntimeTest`).

## [44.4.8] - 2026-12-27

### Fixed
- **Second Toolbar drag now lifts the same overlay as Gboard's primary toolbar:** Long-pressing and dragging a second-row button lifts a floating white pill with the icon and label that tracks your finger. The live insertion gap and sliding neighbors reflow underneath, the plain system drag shadow is suppressed, and the overlay removes cleanly on drop, cancel, or leaving the row.

### Testing
- Added Robolectric coverage for the lifted drag pill (icon + label + white surface) and its finger-offset tracking.

## [44.4.7] - 2026-12-27

### Fixed
- **Second Toolbar drag now reflows live instead of waiting for the drop:** Dragging a button within the second row or into it from Gboard's primary toolbar/menu now moves a live insertion gap under the pointer. Neighboring icons slide together immediately as the gap crosses each icon center, matching the primary toolbar's arrangement feel. Dropping commits the arranged order instantly, including when an existing second-row button is repositioned.

### Testing
- Added unit coverage for live gap movement, first-move indexing of an existing second-row token, and restoring the original order on leave/cancel.

## [44.4.6] - 2026-12-27

### Fixed
- **Second Toolbar drag-and-drop parity:** The persistent second row now accepts Gboard access points dragged from the toolbar menu, with a live insertion marker and drop-position persistence. Long-pressing an icon on the second row drags it to reorder in place, and dragging it out of the row removes it. Hidden toolbar items keep their saved slots, and the Settings button editor remains available for tap-based add/remove.

### Testing
- Added unit coverage for visible-order persistence with hidden items, native drop insertion and removal, and the Gboard native drag-token bridge.

## [44.4.5] - 2026-12-27

### Fixed
- **Akkhor bottom-row cleanup (Issue #287):** Removed the extra unlabeled cursor/dot key between the Spacebar and Enter from the Bangla Akkhor layout by dropping the stock phone punctuation key mapping only for Akkhor. Symbol, emoji, Spacebar, and Enter keys remain unchanged.

## [44.4.4] - 2026-12-27

### Fixed
- **Persistent Second Toolbar row now honors Customize toolbar items (Issue #282 follow-up):** Tokens hidden from **Patches → Layout & Toolbar → Customize toolbar items** are also removed from the persistent Second Toolbar row; when all selected tokens are hidden the row detaches, and toggling visibility refreshes it live.
- **Access-point list filtering hardening:** The visibility filter is now applied both when the controller builds its ordered list and again at the controller list-update entry, covering every path that feeds the main toolbar and four-dot menu.

## [44.4.3] - 2026-12-27

### Fixed
- **Toolbar visibility filtering and live refresh (Issue #282):** Hiding every item in **Patches → Layout & Toolbar → Customize toolbar items** now returns an empty toolbar/menu list instead of falling back to the full list, and toggling any item or tapping **Reset to defaults** immediately refreshes the active Gboard access-point controller (`bar` + overflow menu). The settings note now clarifies that the persistent **Second Toolbar** row is configured separately.
- **Common Bangla word “সমস্যা” repaired (Issue #285):** `সমস্সয়া` (and its precomposed/inflected forms) now normalizes to `সমস্যা` in both Pure Bangla and mixed `BN • EN` voice output. Added direct spelling-map entries plus a lexicon-gated geminate `স্স + য়` → `স্যা` repair, with user-dictionary overrides preserved.

### Added
- **Spacebar language swipe style (Issue #283):** Restores the fast **Quick short swipe** (`28dp`, switches immediately) as the default behavior and adds an opt-in **Ridmik — 80% width, on release** style. Available under **Rambler Enhancements → Quick access → Spacebar swipe style** and **Patches → Keyboard → Row 2 & 3 Swipe Undo & Redo**, with Backup & Restore support.

### Testing
- Added toolbar-visibility tests for hiding every item, keeping one item, and replaying the filtered list into the active controller.
- Added unit tests for quick vs. Ridmik spacebar swipe thresholds/timing, settings persistence, and the exact #285 sentence plus inflected and dictionary-override variants.

## [44.4.2] - 2026-12-26

### Fixed
- **Customize Toolbar Items — Phantom Toggles (Issue #266):** **Patches → Layout & Toolbar → Customize toolbar items** previously appended all optional Rambler buttons (such as **Bangla AI**, **Voice Translate**, and **Voice Toolbar**) even when those features were disabled and absent from Gboard's live catalog. When the keyboard catalog is loaded, the screen now shows only actually registered access points plus any already-hidden items (so nothing can get stuck hidden). On cold start before the keyboard is opened, it falls back to stock items plus already-hidden items only, with a clearer note explaining that optional items appear once enabled in their own settings.
- **Cleanup:** Removed unused `CUSTOM_TOKENS` array and unused import from `GboardAccessPointVisibilitySettingsFeature`.

## [44.4.1] - 2026-12-26

### Changed
- **Native Full-Keyboard Clipboard Search:** Replaced the cramped miniature keypad inside the clipboard panel with Gboard's own `EditTextOnKeyboard` and `InputConnection`-provider swap (`phr.ab(pdb, false)`). Tapping Search now closes the clipboard panel to restore Gboard's full, real keyboard, pins a scrollable results sheet directly above it, and types into a real `EditTextOnKeyboard` with native Bangla phonetic composing, English swipe typing, autocorrect, voice input, key popups, haptics, and hold-backspace. Tapping a result restores the host app's `InputConnection` and commits directly into it (clipboard copy + toast fallback only if direct commit fails).

### Fixed
- **English-Layout Bangla AI Chip Guard (Issue #268):** Hardened the layout guard so Bangla AI smart replies and context chips never appear on English US even when EN/BN multilingual pairing is enabled, nor on non-US English (`en-GB`, etc.) or `bn-XA` Latin layouts, while keeping Bangla layouts (including Akkhor) working normally.
- **Clipboard Search Executor Cleanup:** Shuts down the single-thread loader executor immediately after queuing the clipboard history scan so searches do not leave parked threads behind.

## [44.4.0] - 2026-12-26

### Added
- **Inline Clipboard Search:** The Search button in the clipboard panel now opens a search bar, live scrollable results and a compact search keypad (English and Bangla pages) inside the keyboard area. No new window opens; tap a result to copy it back to the clipboard.
- **Customize Toolbar Items (Issue #266):** New page under Patches → Layout & Toolbar with a visibility switch for every toolbar/four-dot menu item (stock Gboard entries plus Rambler, Snippets & Scripts, Bangla AI, Voice Toolbar, Voice Translate and Second toolbar) and Reset to defaults. Hidden items disappear from the toolbar row and the four-dot menu; re-enabling restores them without a restart.

### Fixed
- **Clipboard Suggestion Contrast (Issue #271):** The clipboard suggestion pill and its ✕ button in the suggestion strip keep their normal contrast; Frosted Glass key opacity no longer fades suggestion chip backgrounds.
- **Ridmik-style Spacebar Swipe:** The opt-in swipe now matches Ridmik's LatinIME gesture (80% of the spacebar width, switch on release; slow slides are kept). Off by default.

### Testing
- Added access-point visibility runtime/settings tests, updated Frosted Glass and clipboard header/search tests, and clipboard/toolbar Android 15 emulator E2E coverage.

## [44.3.2] - 2026-12-26

### Fixed
- **SwiftKey Smart Space Trim After a Picked Suggestion (Issue #256 follow-up):** Smart space trim now pulls back only a space that came from the Space key or a Rambler strip commit. When a word is picked from Gboard's own suggestion strip, Gboard's tracked auto-space is left for Gboard to remove on punctuation, so pressing `.`, `?`, `!` or `,` after a suggestion no longer replaces the word's last letter (e.g. `Information?` instead of `Informatio?`) in browsers and other web editors.
- **Bangla AI Chips on the English Layout (Issue #268):** Bangla AI smart replies and context chips now stay on Bangla and mixed keyboards and no longer appear on the English layout. Generic smart replies without an incoming context are also skipped in browser form fields.

### Testing
- Added `GboardSwiftKeySensitivePunctTrimTest` cases covering Gboard auto-space vs. manual Space vs. Rambler strip commits, and `RamblerBanglaAiAuditFixesTest.banglaAiSmartRepliesStayOffTheEnglishKeyboardLayout`.

## [44.3.1] - 2026-12-26

### Fixed
- **Clipboard Panel Header Buttons (Issue #253 follow-up):** The Search button in the clipboard panel header now responds to taps and opens clipboard history search. The tap fix also repairs the Select-all button in the same header, which previously only reacted to programmatic clicks. The header now delivers the initial press to its own buttons (so they get a real press/click sequence), and hiding the Select-all button no longer cancels an in-flight Search tap.
- **Also fixed in this build:** all Patches-tab toggles, custom theming, Web Clipboard sync and option rows verified on the Android 15 emulator.

### Testing
- Added `GboardClipboardHeaderTapTest` (Robolectric): search tap launches the settings activity with `EXTRA_CLIPBOARD_SEARCH`, search tap still works after the Select-all button was created and hidden, and Select-all tap invokes selection.
- Added `clipboard-search-e2e.yml` + `scripts/clip_search_e2e.py` (Android 15 emulator): taps header Search, filters live, taps a result, pastes it back.

## [44.3.0] - 2026-12-26

### Added
- **Clipboard History Search (Issue #253):** A Search button in the clipboard panel header opens clipboard history search. Results filter live as you type, and tapping a result copies it back to the clipboard.

### Fixed
- **Gboard Theme Picker Marking (Issue #259):** When System Day/Night custom themes are active, Gboard's theme collection now ticks the Rambler slot theme that is actually drawn for the current day/night mode instead of a stale stock or Rboard theme, and follows system day/night changes.

## [44.2.0] - 2026-12-26

### Fixed
- **SwiftKey Punctuation Isolation (Issue #256):** SwiftKey Mode no longer touches the `InputConnection` on punctuation presses unless **Smart space trim before punctuation** or **Auto-capitalize standalone "I"** is enabled. This removes the last remaining Rambler code path during stock Gboard suggestion → punctuation input in web/JS editors. Smart space trim now calls `finishComposingText()` before deleting the separator space so editors cannot fold the trailing space into the word's last glyph.
- **Rambler Patch-Page Scroll Restore (Issue #258):** Scroll positions are preserved across async screen re-renders (feature refreshes, status blocks, voice-language queries) and re-applied after global layout instead of being lost when a rebuilt page is not yet tall enough. User touch cancels any pending restore.

## [44.1.2] - 2026-12-25

### Fixed
- **Per-Language Voice Mode Follows Globe / Keyboard Switches:** Hooked Gboard's `onCurrentInputMethodSubtypeChanged` and input-view start so the active keyboard locale/layout is refreshed immediately when switching via the globe key or language picker. The effective per-language voice backend (`Standard`, `Rambler+`, or `Offline (Beta)`) is re-applied and the Gboard mic access-point icon is refreshed for the new keyboard without reopening the app.

## [44.1.1] - 2026-12-25

### Fixed
- **Bengali Long-Press Currency (`৳` instead of `₹`):** Fixed the QWERTY `d`-key long-press hint on `abc → বাংলা` / `BN • EN` (`res/7Aq.xml`) so `bn-XU`, `bn-BD`, `bn-IN`, and `bn-Latn` map to Taka (`৳`) while non-Bengali Indian locales (`en-IN`, `hi`, etc.) keep `₹`.
- **Issue #235 Follow-up (Mixed Bangla Repairs):** Added `অখন্নতা → অখণ্ডতা`, `স্রিনখলা → শৃঙ্খলা`, `রক্কাকারি → রক্ষাকারী`, `শৃঙ্খলা রাখা করার জন্য → শৃঙ্খলা রক্ষা করার জন্য`, and `যা করার প্রয়োজন টা করতে → যা করার প্রয়োজন, তা করতে`, preserving user-dictionary overrides and ordinary Bangla contexts.
- **Pure Bangla on `abc → বাংলা` (Issue #236):** Added opt-in `Pure Bangla on abc → বাংলা` toggle (`pref_rambler_pure_bangla_on_mixed`, backed up) to dictate pure Bengali script on the mixed keyboard without changing voice routing.
- **Per-Language Voice Mode Entry & Wheel Routing:** Added `Per-language voice mode` to Gboard's Voice typing settings via `rambler_voice_routing`; mic-wheel mode changes now update the active keyboard's override when one is set, and the first override preserves the implicit global mode.
- **English Phrase Completion & Translation Undo Reliability:** English phrase chips append only the missing suffix (never duplicating typed prefixes), support contractions/boundaries, and Undo selection handling replaces only the selected translated text without affecting unrelated composing spans.

## [44.1.0] - 2026-12-25

### Added
- **Opt-In Per-Language Voice Mode Routing (Issue #236):** Added **Per-language voice mode (opt-in)** pickers in **Rambler Enhancements → Bangla engine & modes** for `বাংলা`, `abc → বাংলা`, and `English (US)`. Every keyboard defaults to **Default (Global mode)** so Rambler+ stays Rambler+ unless a user explicitly opts to route a keyboard to **Standard**, **Rambler+**, or **Offline (Beta)**. Backed up in `RamblerBackupManager` and indexed in hub search. (Legacy `"Use Standard voice on Bangla keyboards"` now defaults to OFF.)
- **Offline English Next-Phrase Suggestions (Issue #236):** Added `RamblerEnglishPhraseSuggester` for short offline phrase continuations (e.g., `"I wanted to"` → `"say that"`) on confirmed English (US) keyboards, respecting incognito, sensitive, and phone fields.
- **Standard Mode Delivery Option (`Live dictation` vs `Insert on stop`):** Added `Standard mode delivery` in **Rambler Enhancements → Dictation & reliability** (backed up in JSON export/import and searchable in hub search). Stock live streaming remains the default with finalized Bangla/mixed cleanup in-place; switching to **Insert on stop (buffered)** holds speech in memory during dictation and inserts the full polished transcript atomically once dictation stops.
- **Offline `Live preview` Quick Toggle & IPC Prewarm (`TX_PREWARM_PACK`):** Exposed the opt-in `Live preview` toggle directly inside the in-IME **Hex menu** (default remains OFF) and added `TX_PREWARM_PACK` so `:offline_voice` warms the active ASR model (plus secondary Parakeet for Bangla/Mixed dual mode) on keyboard open and session start in parallel with mic capture.

### Fixed
- **Bengali Keyboard Currency Symbols (`৳` and `$` instead of `₹`):** Fixed `RamblerBanglaLocalizedDigitsPatch` so primary Symbols (`?১২৩`, `res/sXl.xml`) map `bn-BD` (all variants including `qwerty`), `bn-IN`, `bn-Latn`, and `bn-XU` (`abc → বাংলা` / `BN • EN`) to Taka (`৳`) inside the `<if>/<else_if>` chain without touching non-Bengali locales (`en-IN`, `hi`, etc.), and fixed secondary Symbols (`=\<`, `res/8nM.xml` `SUB_CATEGORY_1`) so `bn-BD`, `bn-IN`, `bn-Latn`, and `bn-XU` show `$` and `৳` instead of `₹`.
- **Offline Bilingual Fusion v2 (`bn-XU` Mixed & `bn-BD` Phonetic English):** Replaced the brittle 80% pure-English wholesale takeover with protected-Bangla-anchor and native-Bangla-evidence guards so Parakeet hallucinations never wipe out Zipformer Bangla or overwrite `বাংলা` with `Bangala`/`Bangle`. Added realistic effective word intervals, global CTC-vs-RNN-T clock-skew estimation, single shared Silero VAD segmentation with energy check, standalone SentencePiece word boundaries, `GboardRamblerLoanSpell.restoreOfflineMixedLoans` with standalone Bangla suffixes (`এ`, `এই`, `এর`), Bengali enclitic stripping/preservation (`ফাইলটা` → `file টা`), curated 3-letter English content words, improved `bn-BD` phonetic English rescue, secondary-decoder error fallback preserving Bangla, confirmed `TX_PREWARM_PACK` caching with 30 s TTL, and adjacent echo deduplication.
- **Offline Instant Output & Low-Latency Rolling Decode:** Stopped tearing down warm `:offline_voice` engines on every brief `onInputViewFinished()` (relying on the existing 90 s idle unload + `onTrimMemory(TRIM_MEMORY_RUNNING_LOW)`), halved dual-ASR secondary thread contention, and lowered background clause pause flush to `900 ms` (`14,400` samples / `6,400` min voiced).
- **Standard Mode Mixed Keyboard (`bn-XU`) Output & Mid-Dictation Stop Fix:** Dynamically resolved and wrapped `VoiceImeUtils.getSessionParams` to remap `bn-XU` → `primary=bn-BD` (or `bn-IN`) + `secondary=[en-US]` in Standard Mode (guarded by `hasExplicitActiveKeyboard()`, leaving Rambler+ untouched), guarded `VoiceInputManagerWrapper.f(Lsgp;)V` to ignore `ABORT_COMPOSING` and spurious `SELECTION_CHANGE` events within a 2 s grace window, verified `commitText` return before recording stats/history, added `bn` to `s3_langid_languages_list`, and raised `unified_ime_timeout` from `5 s` to `12 s`.
- **Clipboard Card Contrast Under Frosted Glass (Issue #237):** Removed `.keyboard-clipboard-item` from `GboardFrostedGlassRuntime.KEY_TOKENS` so clipboard text cards remain opaque.
- **Auto Translation "Undo to raw" Reliability (Issue #238):** Added NFC-normalized selection and trailing-space replacement in `RamblerVoiceTranslateRuntime.replaceTranslatedTail` and preserved the Undo chip on failed reverts / active selections so taps remain retryable.
- **Reported Mixed-Mode Dictation Spellings & Collocations (Issue #235):** Normalized `সারবভৌমত্তো` → `সার্বভৌমত্ব`, `শরিনখলা` → `শৃঙ্খলা`, `লিকেন্স` → `লাইসেন্স`, `শান্তি শৃঙ্খলা` → `শান্তি ও শৃঙ্খলা`, `আইন শৃঙ্খলা` → `আইন-শৃঙ্খলা`, and `প্রয়োজন টা টা করার` → `প্রয়োজন, তা করার` (preserving user-dictionary overrides), plus leftover `Bangladesher` → `বাংলাদেশের` and the reported `President Ziaur Rahman` phrase before mixed SegmentLock.

### Deferred (tracked for future work)
- Bypassing Google proofread/rephrase refusals on sensitive political keywords (server-side Google safety filter — not bypassable in client).
- Updating base target from Gboard `18.5.4` to `18.8.3` (requires full stock APK rebase and fingerprint port across 70 patches).

### Testing
- Added `RamblerStandardVoiceRuntimeTest` (buffered commit/cancel/sensitive-field bypass, live `bn-XU`/`bn-BD` cleanup, `sessionParams` remap, 2 s stop-event grace, flag overrides, backup round-trip), expanded `RamblerBilingualFusionEngineTest` with real-world hijack/skew/echo/enclitic/`bn-BD` rescue regressions, added `TX_PREWARM_PACK` & warm-retention checks in `RamblerOfflineEnginesAndIpcTest`, and extended `RamblerEnhancementsPatchTest` for dynamic resolution and idempotent hooks on `VoiceImeUtils` and `VoiceInputManagerWrapper`.

## [44.0.3] - 2026-12-20

### Fixed
- **Standard Mode Clean Reactive Waveform Parity:** `RamblerStandardWaveformHost` now suppresses Gboard's middle header notice (`"Speak now"` / `"Listening..."` / `key_pos_header_notice` / `key_pos_proactive_suggestions` / `softkey_holder_fixed_candidates`) and middle toolbar icons while Standard voice is active—keeping only the left `←` and right Mic edge buttons visible—re-applies suppression on layout changes, speech levels, and pre-draw so Gboard cannot flash text over the animation, calls `RamblerWaveformRuntime.onVoiceStart()` for parity with Rambler+, and restores original `(visibility, alpha)` on stop (leaving views Gboard already hid as `GONE` untouched).
- **Offline Mode Commit-Only-At-End (Unlimited Duration Kept):** Rolling background segments in `RamblerOfflineVoiceController` (`SEGMENT_WORKER`) are now buffered in memory (`bufferedRawSegments`) instead of committing mid-dictation. The complete joined transcript is formatted, translated (if enabled), signed once, and committed once when the user finishes dictating (`✓` / Stop); cancelling (`×`) discards all buffered segments with zero text written.
- **Partial Morphe Patch Selection Parity (Issue #226):** `RamblerSharedPatches.kt` now installs the `SoftKeyboardView.dispatchTouchEvent` hook (powering `RamblerMicWheelRuntime`) whenever `SoftKeyboardView` is present and installs `installAgenticExtensionCaptureHook` unconditionally (keeping `FEATURE_ROW_SWIPE_UNDO` gated on selecting Row Swipe), so custom partial patch selections (such as 15-patch subsets) get working Mic radial wheel switching and active-session guards.
- **Bangla AI Smart Replies & Context-Aware Suggestions (Issue #226):** `RamblerAtMentionStripRuntime.onInputViewStarted` now refreshes the strip immediately on empty chat compose bars when Smart Replies are enabled, and `onNativeAppendTextCandidates` now blends up to 2 deduplicated Bangla AI context chips into slots 1–2 while preserving Gboard's primary suggestion and `bestCandidate` even with `Prioritize Bangla context chips` left OFF. Added a clear strip-patch hint in `RamblerBanglaAiSection` when `At-Mention & Email Strip Suggestions` is not installed.
- **Bengali Localized Digits & Layouts on In-Place Upgrades (`RamblerXmlCacheGuard`):** Added an idempotent `Application.onCreate` cache guard (purging Device-Protected and Credential-Encrypted `auto_clean` / `kb_def` XML caches whenever Rambler Bangla's version or APK update timestamp changes) because stock Gboard `18.5.4` keeps `versionCode=176049702` across releases, which previously caused upgraded phones to serve stale cached English digit pads (`1–9, 0`) instead of Bengali digits (`১–৯, ০`) and updated layouts (`Akkhor`, number row, symbols).

### Testing
- Added `RamblerXmlCacheGuardTest` (DE/CE upgrade purge, idempotent skip on matching version+mtime, reinstall purge on newer mtime) and Kotlin patch test coverage for `installXmlCacheGuardHook`.
- Expanded `RamblerStandardWaveformHostTest` (`"Speak now"` / `"Listening..."` / middle icon suppression, pre-draw re-suppression, teardown restoration).
- Updated `RamblerOfflineVoiceHardeningTest` to assert zero mid-dictation commits past 120s and single joined final commit, plus cancel discard verification.
- Expanded `RamblerBanglaAiAuditFixesTest` for empty-field Smart Replies on keyboard open and blended vs prioritized context chips.
- Extended `scripts/offline_voice_ai_e2e.py` to assert the Standard voice header exposes no overlapping `"Speak now"` / `"Listening..."` notice text.

## [44.0.2] - 2026-12-20

### Fixed
- **Rambler+ Dictation Text Insertion (urgent `v44.0.1` hotfix):** Fixed a double-`fhv.C()` session abort when tapping the active Rambler+ checkmark (`✓`, `push_to_ramble`) that aborted the in-flight recognition session before it could commit text. `RamblerOfflineVoiceSelectorRuntime` now tags only the rewritten idle header Mic `PRESS (-10217)` action with `RAMBLER_MIC_PRESS_MARKER` (`"rambler_mic_press"`) and stamps `mua.a` only for that marker, leaving native `✓` (`push_to_ramble`) `PRESS (-10217)` untouched so only `UP (-10225)` stops recording cleanly and commits the transcript. Standard mode access points without `DOWN`/`UP` are returned completely untouched, and `REWRITTEN_VOICE_DEFS` uses distinct cache keys across Offline / Rambler+ / Standard.
- **Mic Radial Wheel Active-Session Guard:** Added `RamblerStandardWaveformHost.isSessionActive()` and zero-load `RamblerSpacebarTrigger.isActiveRamblerSessionFast()` guards so `RamblerMicWheelRuntime` never intercepts or cancels taps/holds on `key_pos_header_power_key` (`✓` / active voice icon) while Rambler+ or Standard dictation is active or processing.

### Testing
- Expanded `RamblerVoiceTranslateAndOfflineSelectorTest` to verify marker-scoped idle Mic stamping, untouched `✓` (`push_to_ramble`) `PRESS`/`DOWN`/`UP` events, Standard pass-through, and cache invalidation across mode switches.
- Added `micWheelDoesNotInterceptActiveRamblerPlusOrStandardVoiceSession` in `RamblerMicWheelRuntimeTest`.

## [44.0.1] - 2026-12-20

### Fixed
- **Rambler+ Mic Activation (`v44.0.0` emergency regression):** Restored Rambler+ tap-to-dictate after selecting `Rambler+` from the Mic long-press radial wheel by stamping the access-point source marker (`mua.a`) on `-10217` events inside `RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent` (via `RamblerVoiceToolbarRuntime.stampAccessPointSourceForMic`) while keeping `DOWN`/`UP` cleared for smooth 220 ms wheel long-presses. Also refreshes the mic icon & translate tint asynchronously after switching modes.
- **Standard Mode Waveform Animation:** Added `RamblerStandardWaveformHost` hooked dynamically onto Gboard's `UniversalDictationUiManager` (`showDictationUi`, live speech level, stop, destroy) so all 56 Rambler waveform styles and Floating Orb borders animate across **Rambler+**, **Standard**, and **Offline** voice modes with lossless header background restoration.
- **Unlimited / Zero-Drop-Off Offline Dictation:** Removed the hard 120-second capture cap, changed default `Auto-stop on silence` from `2.5s` to `Never (Unlimited)` (with a picker in **Offline Voice Studio → Advanced options**), added continuous rolling FIFO segment commits on natural pauses / 25–30s quiet splits with bounded memory and transparent `AudioRecord.ERROR_DEAD_OBJECT` recovery, raised the `:offline_voice` session safety cap to 10 min, and extended waveform processing idle timeout to 5 min.

### Testing
- Added Robolectric tests for Rambler+ `-10217` source stamping and `RamblerStandardWaveformHost` header attachment/draw/restore/Floating Mode behavior.
- Added Kotlin patch test verifying idempotent `installStandardVoiceWaveformHooks` injection (including high register counts).
- Extended Android 15 KVM E2E (`scripts/offline_voice_ai_e2e.py`) to switch to `Rambler+` and `Standard` directly via the Mic long-press radial wheel and assert animated header pixel diffs in both modes.

## [44.0.0] - 2026-12-19

### Added
- **Dual-Engine Bilingual Offline ASR Fusion (`Zipformer Bangla` + `Parakeet English`):** Runs both already-pinned Sherpa-ONNX packs in parallel (2-slot `:offline_voice` cache, `~0.14–0.17 RTF`, zero new hosted binaries) and fuses time-aligned transcripts in the IME process via `RamblerBilingualFusionEngine` using real English/Bangla lexicons and Bengali phonetic skeleton cross-verification. Produces true mixed **Bangla + English** on the Mix keyboard (`bn-XU`), cleanly routes pure English spoken on the All-Bangla keyboard (`bn-BD`) through `GboardRamblerEnglishG2P` to accurate phonetic Bangla, and rescues garbled loanwords (`অফলাই মুড` → `offline mode` → `অফলাইন মোড`) with zero English leaks on pure Bangla.
- **Mic Long-Press Radial Wheel & Floating Orb Voice/Translate Controls:** Long-pressing Gboard's header microphone key (or the expanded Floating Toolbar mic button) in **Rambler+**, **Standard**, or **Offline** opens a GTA-style radial wheel with **`Rambler+` · `Standard` · `Offline`** on the top half and **`Translate` (direct 1-gesture ON/OFF toggle) · `Settings`** on the bottom half. The Circular Orb radial wheel also exposes voice mode cycling and direct Translate toggling.
- **Bidirectional Translation (`A ⇄ B`):** New opt-in `Bidirectional (A ⇄ B)` toggle (default OFF) in **Auto Translation** settings and the inline **Dictation Translation** sheet auto-flips direction based on spoken script (e.g. `BN ⇄ EN` both online via Google/BYOK and offline via `nmt-bn-en` + `nmt-en-bn`), persists in `RamblerBackupManager`, and renders compact `BN⇄EN` badges on the radial wheel.
- **Multi-Language Whisper Allowlist:** `RamblerHexWhisperEngine.normalizeWhisperLanguage` now preserves up to 3 comma-separated valid Whisper language codes (e.g. `bn,en`) to unlock `libhexspeech.so`'s built-in multi-language detector.

### Changed
- **Fast-Speech Offline Capture & Padded Silero VAD:** Reduced `START_CUE_MUTE_SAMPLES` from `200 ms` (`3,200`) to `60 ms` (`960`) so fast first syllables are not clipped, and added `100 ms` onset/offset padding plus `240 ms` gap-merging to Silero VAD speech ranges in `RamblerSherpaAsrEngine`.
- **Zero-Overlap Mic Translate Indicator:** Removed the floating `[⇄ BN]` overlay pill beside the microphone that could overlap Gboard toolbar icons, replacing it with a non-overlapping accent tint and accessibility state (`", Translate active"`) on the microphone icon itself. Renamed the settings toggle to **Show Translate shortcut in toolbar**.

### Verified
- Head-to-head 17-clip Colab CPU benchmark (`zipformer-bn-v2-int8`, `fp16`, `parakeet-en-int8`, dual fusion, `omikhan-distil-q4_0/q5_0`, `whisper-small`, `whisper-l3-turbo`, `bangla-asr-small`).
- All 495+ Robolectric unit tests, `lintDebug`, Python unit tests, static suite, cross-surface parity, and live Android 15 KVM E2E verification.

## [43.0.0] - 2026-12-19

### Added, Changed & Fixed
- **Offline Voice Mode Marked Beta:** Clearly labels Offline Voice Mode as **Beta** across Gboard **Settings → Voice typing** (`Offline (Beta)`), plus a `BETA` badge and notice in **Offline Voice Studio**, **Rambler Hub**, and the **Hex inline menu**.
- **Upgraded Bangla Offline ASR & Auto Keyboard-Language Engine Sync:** Upgrades the Bangla Offline ASR pack to `SayedShaun/bangla-zipformer-onnx` INT8 (`zipformer-bn-v2-int8`, `CC BY-SA 4.0`) and adds automatic keyboard-language engine sync (**`Auto (Follows keyboard)`**: English → Parakeet, Bangla → Zipformer Bangla).
- **Translation & AI Rewrite Undo Chip Fixes:** Fixes Undo chips to auto-dismiss cleanly on typing, edits, and cursor moves, fixes trailing-space Undo revert, and adds compact `↺ Undo:` clearance beside the inline `⇄ <LANG>` mic badge.
- **Localized Bengali Digits Keypad:** Renders localized Bengali digits (`১–৯, ০`) on Bangla symbol/digit pads (`?১২৩` → `১২৩৪`) while keeping ASCII digits on phone/PIN `LatinNumberKeyboard` fields.
- **Full Issue [#191](https://github.com/muhib-karim/Rambler-Bangla/issues/191) On-Device Bangla AI (Opt-In, OFF by Default):** Adds `llama.cpp b13510` + Apache-2.0 **Qwen3 0.6B** (`378 MB`) and **Qwen3 1.7B** (`1.03 GB`) user-downloaded GGUF packs with Bangladeshi Bangla few-shot prompts, opt-in RAM-only `NotificationListenerService` (OTP + Android 15 redacted-placeholder filtering), opt-in read-only `AccessibilityService` (UI chrome + incognito browser filtering), context-aware Bangla suggestions grounded in visible messages, full personal writing-style injection, and expanded banking/MFS + OTP/PIN `EditorInfo` privacy guards.

## [42.0.0] - 2026-12-19

### Added & Unlocked
- **Offline Voice Mode v2 Publicly Unlocked (`OFFLINE_VOICE_MODE_PUBLIC = true`):** Fully enables **Offline** in **Settings → Voice typing**, **Offline Voice Studio**, and **Auto Translation** after end-to-end Android 15 KVM real-audio verification and real-device testing. Runs inside the isolated `:offline_voice` worker process (`ONNX Runtime 1.28.2`, `sherpa-onnx 1.13.8`, `libhexspeech.so`) with live keyboard mic-icon switching, Floating Voice Toolbar, Circular Orb, and Spacebar Hybrid LP support.
- **Streamlined 3-Model Studio & Clean Listening Waveform:** Trims Offline Voice Studio to 3 clear speech models (**Zipformer Bangla**, **Parakeet English**, **Whisper Small Q5_1**), collapses advanced settings behind **Advanced options**, removes cluttered top overlay pills during listening for a clean waveform header, sets dictation language default to `auto` (following active keyboard language with safe English/Bangla routing), and turns live typing preview OFF by default with composing-span cleanup preventing duplicate text in Flutter/Compose/WebView editors.
- **Decoupled Universal Auto Translation (`SECTION_VOICE_TRANSLATE`):** Moves Auto Translation out of Offline Voice Studio into its own top-level Rambler Enhancements section (with optional collapsible On-Device NMT packs). Uses zero-key **Google Translate** across **Rambler+**, **Standard**, and **Offline** `Auto` mode (explicit **On-Device NMT** stays 100% zero-network), blocks same-language `BN → BN` traps, adds Bengali Unicode retry (`sl=auto → sl=en`), surfaces failure Toasts instead of failing silently, and replaces the bottom horizontal bar with a compact inline **`⇄ <LANG>`** badge beside the mic button whenever Translation is ON.
- **Strictly Opt-In On-Device Bangla AI v1 ([#191](https://github.com/muhib-karim/Rambler-Bangla/issues/191)):** Adds 4 OFF-by-default local CE-only features: 5-mode **Offline Bangla Rewrite & Summarize** (`Proofread`, `Formal`, `Casual`, `Shorter`, `Summarize`), 14-intent/3-tone **Bangla Smart Replies** (`Short`, `Polite`, `Formal` with safe clipboard opt-in), `RBLM v5` **Context-Aware Suggestions**, and **Personal Writing-Style Learning** with View/Remove/Reset profile controls (downloadable neural LLM, notification listener & screen context planned for `v43.0.0`).
- **53% Codebase Compaction Overhaul:** Reduces tracked source code by over 50% (preserving all 70 patches, contracts, and tests) with faster Python/JVM test harnesses and compacted ML/runtime internals.

## [41.1.1] - 2026-12-18

### Changed & Fixed
- **Offline Voice Mode Temporarily Gated as "Coming soon" & Auto-Rescue to Rambler+:** Keeps `Offline` visibly listed in **Settings -> Voice typing**, **Rambler Enhancements** (**Offline Voice Studio**), and the **Voice Translate** sheet, but visibly grayed out and non-activatable with **Coming soon** labels (`RamblerEnhancementsSettings.OFFLINE_VOICE_MODE_PUBLIC = false`) while offline ASR, keyboard mic-icon switching, and unified Rambler+ Floating Voice Toolbar / Circular Orb UI parity are completed and verified end-to-end. Anyone upgrading from `v41.0.0`/`v41.1.0` with `Offline` selected is automatically migrated back to working **Rambler+** (`Rambler+` and `Standard` switching plus system Back navigation remain intact).
- **Cleaned Up Offline Settings Surface (`HexOfflineStudioSection` & `HexInlineMenuView`):** Removed the redundant 3-way `Voice typing mode` selector from `Offline Voice Studio` and the inline Hex menu, and removed the raw JSON `Offline Native Runtime Status` developer dialog from user-facing controls.

## [41.1.0] - 2026-12-18

### Fixed
- **Voice Typing Selector & Back Navigation (Android R8 Resilience):** Dynamically resolved obfuscated AndroidX/Gboard fields (`PreferenceFragmentCompat.d`, `Preference.n`/`Preference.t`, `SelectorWithWidgetPreference.c`/`an`, `TwoStatePreference.k`) at runtime, removed the broken `onDestroyView` sync hook, fixed `findSingleAbstractVoidField` zero-arg selection, preserved fresh-install `Standard` default state, cleared conflicting intent wiring on `Rambler`/`Standard`, and wrapped gear icon click listeners so selecting `Offline` and pressing system Back inside **Settings -> Voice typing** work reliably on obfuscated Gboard `18.5.4`.
- **Accessibility, Touch Targets & RTL Layout Polish:** Added recycle-safe `AccessibilityDelegate` Switch labeling (`BASE_CONTENT_DESCS` / `WRAPPED_DELEGATES`) and `48dp` minimum touch targets across Voice Typing, `GboardPatchesSettingsActivity`, `RamblerEnhancementsActivity`, `RamblerUiFactory`, `RamblerPlaygroundSection`, and overlays; switched hardcoded left/right margins and padding to RTL-aware `setMarginStart`/`setMarginEnd`/`setPaddingRelative` and mirrored chevrons; localized `gboard_patches_search_clear`; and disabled focus/click on disabled master cards.
- **Web Clipboard Portal & Product Website:** Fixed mobile WebKit header menu dismissal when toggling Light/Dark theme (`onSelect:()=>{h(null)}` + updated `PORTAL_ASSETS_SHA256`), resolved `200%` mobile zoom horizontal overflow (`456px` -> `<=390px`) in `docs/index.html`, and fixed the contradictory `"26 waveforms"` label to `"56 waveforms"`.

### Added
- **100% Cloud-Only Agentic E2E QA Layer (#206):** Added additive GitHub Actions workflows for multi-browser Playwright Docs & Web Clipboard persona suites (`web-agent-e2e.yml`), Morphe CLI consumer & cross-surface parity checks (`morphe-cli-consumer-e2e.yml`), and KVM Android 15 UX persona matrix & accessibility/RTL triage (`android-agent-ux-matrix.yml`).

## [41.0.0] - 2026-12-17

### Added — Unified Offline Voice Typing, Native ASR Runtime (`:offline_voice`) & On-Device INT8 ONNX NMT Translation
- **Unified Offline Voice Mode, 3-Way Voice Typing Selector & Anomaly Hex UX ([#200](https://github.com/muhib-karim/Rambler-Bangla/pull/200)):**
  - Added a 3-way voice mode selector (**`Rambler+` · `Standard` · `Offline`**) inside Gboard **Settings → Voice typing** (`VoiceSettingsFragment` dynamic bytecode wiring) plus custom `ic_voice_offline_hex.xml` drawable, Voice Mic keycode interception (`krc`/`fhv`), and **Offline Voice Studio** (`SECTION_OFFLINE_VOICE`) inside Rambler Enhancements.
  - Added Anomaly Hex-inspired deterministic spoken cleanup and formatting (`HexSpokenCleanup`, `HexSpokenText`: 5 formatting styles, spoken lists, numbers, punctuation, casing, custom replacements, Bangla honorifics), `.hexwords` SAF v1/v2 import/export + undo (`HexVocabularyStore`), 2-strike learned fixes (`HexLearnedFixesStore`), zero-focus-loss `HexInlineMenuView`, and Humming-style Silero VAD pause chunking (`HexOfflineVoiceBarView`, `RamblerOfflineVoiceController`).
  - Added **Universal Dictation Translation Mode** (`RamblerVoiceTranslateSettings`, `RamblerVoiceTranslateEngine`, `RamblerVoiceTranslateRuntime`, `RamblerVoiceTranslateSheet`, `RamblerVoiceTranslateStripOverlay`) working across **Offline**, **Rambler+**, and **Standard** voice modes (hooking `LatinIme.j(Laaru;Lsgm;String)` for Standard commits), featuring an in-IME zero-focus-loss language sheet, optional under-strip **Translate** pill, and off-by-default BYOK cloud fallback.
- **Native Offline ASR Runtime & Isolated `:offline_voice` Service ([#201](https://github.com/muhib-karim/Rambler-Bangla/pull/201)):**
  - Bundled 16 KiB-aligned `arm64-v8a` `.so.gz` native payloads extracted & SHA-256-verified on demand into Direct Boot CE storage (`sherpa-onnx v1.13.8`, `ONNX Runtime v1.28.2`, pure-C11 `librambler_shobdo_ort.so` JNI shim).
  - Added isolated `RamblerOfflineInferenceService` (`android:process=":offline_voice"`) + `RamblerOfflineVoiceBackendClient` IPC hosting `RamblerShobdoEarEngine` (Log-Mel + CTC prefix beam decode) and `RamblerSherpaOnnxEngine` (Parakeet 110M / 0.6B EN / 0.6B Multi v3, SenseVoice Small, Whisper Tiny / Base INT8, Silero VAD).
  - Added pure-Java `jbzip2` `.tar.bz2` decompression and 9 curated SHA-256-verified ASR, VAD, and repair model packs in `RamblerOfflineModelCatalog`.
- **On-Device INT8 ONNX NMT Translation Engine ([#202](https://github.com/muhib-karim/Rambler-Bangla/pull/202)):**
  - Added pure-Java `RamblerUnigramTokenizer` (SentencePiece Unigram Viterbi encoder/decoder with NFKC normalization and Bengali nukta canonicalization `ড়`/`ঢ়`/`য়`) and `RamblerOnnxNmtEngine` (greedy MarianMT encoder/decoder execution with step-by-step `<pad>` masking and trigram repeat blocking inside `:offline_voice`).
  - Published 4 SHA-256-verified Apache-2.0 INT8 ONNX translation packs (`nmt-bn-en-int8`, `nmt-en-bn-int8`, `nmt-mul-en-int8`, `nmt-en-mul-int8`) on `offline-nmt-models-v1`, supporting direct & 2-hop English-pivot translation across 38 target languages in **Offline Voice Studio**.

## [40.23.0] - 2026-12-17

### Added — System Day/Night & Per-App Custom Themes + Separate Day-Mode Frosted Glass Transparency ([#193](https://github.com/muhib-karim/Rambler-Bangla/issues/193))
- **Automatic System Day/Night & Per-App Custom Themes (`GboardCustomThemeDayNightPatch`, `GboardCustomThemeDayNightRuntime`, `GboardCustomThemeSettings`, `GboardCustomThemeSettingsFeature`, `GboardCustomThemeInstaller`, `GboardCustomThemeGalleryFeature`, `GboardCustomThemeGalleryView`, `GboardCustomThemeManifestPatch`):**
  - Added opt-in **System Day / Night & Per-App Switching** under **Patches → Keyboard → Custom Theme**, letting Day (Light) and Night (Dark) slots independently use Rboard catalog themes, directly imported `.zip` theme packs, installed `user_theme_*.zip` archives, Material You Dynamic Light/Dark, System Light/Dark, or stock Gboard themes without overwriting each other or forcing restarts mid-configuration.
  - Added per-slot **Key Border Override** choices (`Follow Gboard`, `Always on`, `Always off`) wired fail-closed at `Lvec.bX(Context)Z`.
  - Added **Force Day / Force Night Per-App Overrides** (installed launcher app multi-picker backed by `<queries>` `MAIN+LAUNCHER` manifest visibility + manual reverse-DNS package input + Clear All, with automatic mutual exclusivity).
  - Hooked `Lrmu.v(Context, EditorInfo)`, `Lrmu.a(Context)`, `Lrmq.e(Context)Z`, `Lpit.d(EditorInfo, Z, Z)` → `Lpjh.a()`, and `Lvec.bX(Context)Z` dynamically so theme switching reacts live to system `uiMode`, `EditorInfo.privateImeOptions` (`darkMode`/`lightMode` checked for both stock `com.google.android.inputmethod.latin` and renamed package IDs), and per-app rules without restart loops or Direct Boot CE leaks.
- **Separate Day-Mode Transparency for Frosted Glass (`GboardFrostedGlassSettings`, `GboardFrostedGlassSettingsRuntime`, `GboardFrostedGlassSettingsFeature`, `GboardFrostedGlassRuntime`):**
  - Added opt-in **Separate Day-mode transparency** toggles and independent Day background/key transparency controls (`Follow theme` / custom `%` defaulting to `15%`) under **Patches → Keyboard → Frosted Glass**, reacting live via lock-free `isEffectiveDarkModeForDraw` to eliminate washed-out grey Day-mode blur.
- **Verification & Tests:** Added `GboardCustomThemeDayNightRuntimeTest`, `GboardFrostedGlassDayNightOpacityTest`, `GboardCustomThemeDayNightPatchTest`, and live `cmd uimode night no`/`yes` switching verification in `.github/workflows/android-smoke.yml`.

## [40.22.1] - 2026-12-17

### Fixed — SwiftKey Suggestion-Strip Shift-Tap Rendering & Touch-Down Hold Recovery
- **Restored Suggestion-Strip Shift-Tap Cycling on Gboard 18.5.4 (`RamblerAtMentionStripRuntime`):**
  - Previously in `v40.22.0`, `refreshForStripCaseChange()` pushed candidates directly through `applySnapshotForCaseMode()` (`Lpkr.c` → `Leyo.b`/`Lplt.b`/`Lfag.b`) without calling `triggerNativeStripUpdateWithPendingFlag(service, true)` (`pbh.K(true)` → `Lpkr.l(true)` → `Leyo.a(true)`). Without arming Gboard's internal `pendingClear` flag (`Leyo.o`), the 3-slot `LatinFixedCountCandidatesHolderView` stayed full and silently dropped re-cased suggestions whenever Shift was tapped.
  - Restored `triggerNativeStripUpdateWithPendingFlag(service, true)` as the primary path in `refreshForStripCaseChange()`, signaling completion via `stripCaseRenderApplied` inside `trySupplyNativeCandidatesFromDelegate()` (with `applySnapshotForCaseMode()` retained only as a fallback if Gboard does not re-enter the request).
- **Fixed Stale Shift-Hold Lockout & Shift-Chord Backspace Leakage (`GboardSwiftKeyRuntime`):**
  - Reset `shiftDownDepth`, `chordUsedDuringShift`, and `sawShiftActionInHold` on both `MotionEvent.ACTION_DOWN` and `MotionEvent.ACTION_CANCEL` so a missed `SHIFT_UP` cannot wedge subsequent Shift taps, Spacebar commits, or Backspace undos.
  - Evaluated `KEYCODE_SHIFT_*` depth/action tracking and chord marking ahead of the `stripCaseEnabled` gate so holding Shift while pressing Backspace or typing never accidentally fires Backspace suggestion undo.
- **Hardened Mid-Word Spacebar Shortcut Guard (`RamblerAtMentionStripRuntime`) & Added Regression Tests (`RamblerSwiftKeyStripRecaseTest`, `GboardSwiftKeyRuntimeTest`):**
  - Added an after-cursor word-character check in `tryExpandShortcutOnSpacebar()` so Spacebar shortcut expansion skips when the cursor sits inside a longer word (`brb|other`), updated `FakeController`/`FakeBundle` to enforce Gboard's `Leyo.o` 3-slot clear gate, and added Robolectric regression tests.

## [40.22.0] - 2026-12-17

### Fixed & Improved — Strict 1:1 SwiftKey Shift/Caps Lock Parity & Complete Opt-In SwiftKey Mode
- **Fixed SwiftKey Shift / Caps Lock Lock-Unlock & Cursor Desync (`RamblerAtMentionStripRuntime`, `RamblerSwiftKeyStripCase`, `GboardSwiftKeyRuntime`, `RamblerSharedPatches.kt`):**
  - Resolved Gboard 18.5.4's `Keyboard.hasState(J)Z` (`eA`) alongside `getStates()J` (`en`) and `changeState(JZ)V` (`ev`), updated `KEYBOARD_SHIFT_CLEAR_MASK` to `0x60000000063L` (clearing `autoCap` `0x20000000000L` and `CAPS_LOCK` `0x60000000000L`), and stopped forcing `0x3L` (`SHIFT_LOCK`) onto standard QWERTY layouts — eliminating the infinite Caps Lock unlock ping-pong loop so 1 tap unlocks cleanly.
  - Handled `DOUBLE_TAP` / `LONG_PRESS` (`KEYCODE_CAPS_LOCK`), `KEYCODE_GBOARD_LOCK_SHIFT` / `KEYCODE_GBOARD_UNLOCK_SHIFT`, Auto-Cap (`0x20000000000L`), and post-chord orphan `PRESS` filtering so single Shift taps never skip into Caps Lock and 1 tap cancels Auto-Cap to lowercase cleanly.
  - Validated `activeStripSnapshot.contextKey` and `armedStripCaseContextKey` on cursor moves (`onSelectionUpdated` / `refreshNativeStrip`), live touching-word bounds before commits, hyphenated non-recasable tokens (`e-mail`), cold-start candidate snapshotting before first keypress, and eliminated duplicate Shift renders per tap.
  - **1:1 SwiftKey Spacebar Commit Parity:** Pressing Spacebar while Shift strip-case is active commits the highlighted re-cased center suggestion cleanly (`CASE_TITLE` drops Shift to lowercase `0L`; `CASE_UPPER` keeps `CAPS_LOCK` active until Shift is tapped).
- **Complete Opt-In SwiftKey Features (Individual Toggles, OFF by Default under `Patches → Keyboard → SwiftKey Mode`):**
  - **Quick prediction insert on Spacebar:** Opt-in toggle (`DEFAULT = false`) inserting the bold center suggestion or next-word prediction on Spacebar (fail-closed in password, URL, email, and filter fields).
  - **Backspace undoes last suggestion:** Opt-in toggle (`DEFAULT = false`) restoring the original pre-commit word/trigger on single Backspace right after a strip-case commit, quick-predict Spacebar insert, or shortcut expansion.
  - **Auto-capitalize standalone `"I"`:** Opt-in toggle (`DEFAULT = false`) capitalizing lowercase `i` and contractions (`i'm`, `i'll`, `i've`, `i'd`, curly apostrophes) on Spacebar or punctuation.
  - **Expand text shortcuts on Spacebar & per-shortcut removal:** Opt-in Spacebar auto-expansion for exact typed shortcut triggers (`DEFAULT = false`) plus a **Remove a text shortcut** command in Settings and backup/restore round-trip support (`RamblerBackupManager`).
  - **Typing Stats & Fault Isolation Fixes:** Counted stock Gboard suggestion taps, fixed `addSat` `Integer.MAX_VALUE` saturation, flushed stats on keyboard hide, and isolated SwiftKey soft-key exceptions from disabling Shift+Backspace Forward Delete (`GboardShiftDeleteRuntime`).

## [40.21.0] - 2026-12-16

### Fixed & Improved — 1:1 SwiftKey Suggestion-Strip Shift Cycling (Opt-In) & Flagship Language Models On by Default
- **1:1 SwiftKey Suggestion-Strip Capitalization Cycling (Opt-In, OFF by default):** Hooked Gboard's `IImeDelegate.appendTextCandidates` (`Lpbd.a`) in `RamblerSharedPatches.kt` and replaced in-place candidate list guessing with an immutable `GboardStripSnapshot` + `Candidate.Builder.copyFrom` (`Lowr.b`) clone engine (`RamblerSwiftKeyStripRecase`). Under **Patches → Keyboard → SwiftKey Mode → SwiftKey-style Shift on the suggestion strip**, tapping Shift preserves all 3 Gboard suggestions (`[ Left | *Center* | Right ]`), slot widths, and bold center styling while cycling `lower → Sentence case → ALL CAPS → lower` (plus next-word predictions after spaces, curly apostrophes `how’s`, synced keyboard Shift/Caps Lock icons via `Lpky.en`/`Lpky.ev`, and Caps Lock persistence after tapping an `ALL CAPS` chip), leaving emoji, numbers, and Bangla untouched.
- **Flagship Pixel & S25 Language Model Presets Enabled by Default (`GboardLanguageModelCatalog` + `GboardLanguageModelSettings`):** Because package rename prevents Play Services Phenotype server flag delivery, `Dictionaries & Predictions` now defaults ON (`DEFAULT_ENABLED = true`, badge `On`) using the reviewed flagship presets (`Delight` Pixel `2026102122`, `NWP` S25 Ultra `20240611` with TFLite NWP engine, `Key Correction` S25 Ultra `2024052201` with TFLite triggering, `Grammar` Pixel `2026101600`, `SAFT`, and `Lang-id`), while remaining toggleable back to `APK default` at any time.

## [40.20.0] - 2026-12-16

### Changed — 100% Visual Voice Animations Studio & Crisp High-DPI Renderers
- **100% Visual Animation Picker (`RamblerVisualStyleGridView` + `RamblerWaveformDialogs`):** Replaced the long scrolling text-card list in the animation picker with dark live-animated rounded-square galleries across all **3 studio tiers** (**Full-Area Studio (15)**, **AI Themes (5)**, and **Classic & Stock (9 Listening / 7 Processing)**), paired with a pinned **72dp** live preview bar, active title + 2-line description, and zero per-frame allocations (`235` Python tests + Robolectric bitmap & hit-test coverage).
- **Streamlined Studio Controls (`RamblerEnhancementsActivity`):** Consolidated the Listening/Processing style and color controls into a compact 2×2 interactive combo studio with live circular color swatches and a pinned Listening/Processing stage pill toggle above a **76dp** preview strip, preserving every style combination, custom/auto palette, Full-area glow toggle, Glow & motion tuning, and Floating Toolbar/Orb sync.
- **UI Rename ("Hex" → "Voice animations" / "Dot Scope"):** Renamed all user-facing tab, summary, tuning, and Gboard settings labels/badges (**Voice animations**, **Voice Animations**, **Dot Scope**, **Dot Wave**, **Dot Classic**, **Studio Pearl/Blue**, **Glow & motion tuning**) while preserving internal preference keys, hidden search keywords, and MIT/GPL legal attributions.
- **High-DPI 3D Sphere & Plasma Polish (`RamblerFullAreaWaveformRenderer`):** Fixed density double-scaling inside 3D dotted sphere thumbnails (`sphere_fibonacci` `112` pts, `sphere_meridian` `120` pts, `sphere_swarm` `120` pts, `sphere_gyro` delicate dotted orbital ellipses), upgraded compact Plasma tiles with multi-layer volumetric nebula glow clouds, and stripped `BRAND_*` color tinting from neutral studio tile galleries (`gridPreviewColorSpec`).

## [40.19.0] - 2026-12-16

### Added — Full-Area Dictation Animations & Live 3×5 Visual Studio
- **15 New Full-Area Dictation Animations (`RamblerFullAreaWaveformRenderer` — `56` total visualizer styles: `29` Listening + `27` Processing):**
  - **LED Pixel Matrix Grid (5 styles):** *Matrix Wave* (`matrix_wave`), *Matrix Corner Rise* (`matrix_corner`), *Matrix Frame Chase* (`matrix_frame`), *Matrix Diamond Pulse* (`matrix_diamond`), and *Matrix Starfield* (`matrix_sparkle`) rendering an edge-to-edge glowing rounded-tile LED grid across the entire dictation area.
  - **Luminous Plasma / Nebula Fields (5 styles):** *Plasma Filament* (`plasma_filament`), *Plasma Ripples* (`plasma_ripples`), *Plasma Halo* (`plasma_halo`), *Plasma Vortex* (`plasma_vortex`), and *Plasma Flare Burst* (`plasma_flare`) with multi-cloud volumetric blue-violet plasma washes, electric caustics, and starbursts spanning the full bar.
  - **3D Dotted Particle Spheres & Orbits (5 styles):** *3D Dot Globe* (`sphere_fibonacci`), *3D Morph Cloud* (`sphere_morph`), *3D Meridian Sphere* (`sphere_meridian`), *3D Particle Swarm* (`sphere_swarm`), and *3D Orbital Gyro* (`sphere_gyro`) with depth-sorted 3D perspective projections and panoramic orbital starfield wings.
- **Full-Area Enhancement Across All Classic & AI Styles:** Expanded edge-to-edge canvas bounds in `RamblerWaveformRuntime` (`0` margin for Full-Area Studio styles, softened edge insets when Full-Area Glow is on) and added a zero-allocation `GaussianCloudCache` full-bar ambient glow bed behind classic visualizers inside `RamblerWaveformEngine`, keeping all existing 26 animations intact.
- **Live 3×5 Visual Picker & Unified Toolbar/Orb/Border Integration:** Added `RamblerFullAreaStyleGridView` inside **Rambler Enhancements → Waveform animation (Hex)**, **Floating Voice Toolbar & Orb**, and **RamblerWaveformDialogs**, wired matching perimeter borders into `RamblerBorderWaveformRenderer` (including cached `SweepGradient` for Plasma borders) and live Floating Toolbar / Circular Orb centerpieces via `OrbBrandAnimator`.

## [40.18.0] - 2026-12-16

### Performance & Binary Diet (Zero Feature Removals)
- **75.2% lighter extension DEX (`17.25 MB` → `4.27 MB`):** Excluded unused `kotlin-stdlib` from pure-Java extensions (`gboard-patches`, `rambler-enhancements`, `gboard-calculator`), moved `libgboardpatches_quickjs.so` into `assets/gboardpatches/libgboardpatches_quickjs.so.gz`, moved the 13-locale settings string catalog into `assets/gboard-settings-text/*.bin.gz`, and moved all 9 Bangla ML/dictionary payloads into Zopfli `.bin.gz` assets (`assets/rambler_ml/*.bin.gz`). Reduced `patches-40.18.0.mpp` by **24.7%** and patched Gboard DEX size by **28.8%** (`-10.61 MB` uncompressed).
- **Zero-copy `mmap` ML cache & faster NLP hot paths:** Added Direct-Boot CE-only (`UserManager.isUserUnlocked()` + non-DE guard) unpack-once `MappedByteBuffer` binary index caches under `noBackupFilesDir/rambler_ml_cache/`, cutting cold full NLP load **3.95x** (`1,042 ms` → `264 ms`), lexicon load **11.0x** (`564 ms` → `51 ms`), LM load **16.1x** (`242 ms` → `15 ms`), and V40 real-ASR p95 latency **2.2x** (`3.12 ms` → `1.42 ms`, mean `0.786 ms`).
- **Zero-dependency pure-Java LAN FTP:** Replaced Apache FTPServer, Apache MINA, and SLF4J (`728` classes) with a lean passive RFC 959/2428/3659 FTP runtime preserving all LAN bind, wildcard rejection, rate-limit, read-only, root-jail symlink containment, and immediate teardown safeguards.
- **Single-pass DEX resolver & runtime/UI slimming:** Cached per-context `DexScanIndex` in `RamblerDynamicResolver.kt` with live `MutableClass`/`MutableMethod` re-scans, consolidated reflection handle caching across runtime bridges, and removed `-4,895` net lines of repetitive boilerplate across settings/orb/resolver files.

## [40.17.0] - 2026-12-16

### Added
- **Optional Bangla (Bangladesh) Akkhor Keyboard Layout (`#172`, Patch #70):**
  - Added a standalone fail-closed Morphe patch (**`Rambler Bangla Akkhor Keyboard Layout`**) exposing the two-page **Akkhor** layout (`11-11-9` rows + Shift & Backspace, exact 62 NFC-normalized unshifted/shifted keys) under **Gboard → Settings → Languages → Bangla (Bangladesh)** (`bn-BD` only).
  - Kept **OFF / unchecked by default** after the stock `Bangla` layout so existing users are unaffected unless they explicitly check **Akkhor** (`অক্ষর`).
  - Added Kotlin unit tests (`RamblerBanglaAkkhorLayoutPatchTest`) and live Android 15 KVM emulator E2E verification (`.github/workflows/akkhor-e2e.yml`, `scripts/akkhor_e2e.py`).

## [40.16.0] - 2026-12-15

**Polished About Page — ordered Rambler Bangla section and cleaner labels.**

### About Page Organization
- **Sequential section:** Gboard **Settings → About** keeps the stock rows untouched and appends a single **Rambler Bangla** `PreferenceCategory` in a fixed, logical order: **Patch Version**, **Author**, **App updates**, **Buy Me a Coffee**.
- **Consistent rows:** every Rambler Bangla row is selectable/focusable and clickable, with concise summaries ("Check GitHub Releases for a newer version", "Support Rambler Bangla development") and stable keys (`gboard_about_*`).
- **Idempotent and migration-safe:** existing flat rows from v40.15.0 are moved into the category instead of duplicated; the App updates row is cleanly omitted when the standalone Gboard build has no RamblerEnhancementsActivity.
- Validation tests now assert the exact category order and labels.

### CI Reliability
- **Toolchain downloads:** `scripts/bootstrap_tools.sh` retries Maven Central and falls back to Google's Maven Central mirror when the primary host answers HTTP 429.
- **Gradle & Robolectric:** dependency resolution and Robolectric's runtime SDK fetcher now use the same mirror, avoiding the transient Maven Central rate-limit failures seen on shared GitHub runners.

### Included
- **Help & feedback → GitHub Issues** and **Buy Me a Coffee under About** from v40.15.0, plus the **Show in all apps** emoji-row fix from v40.14.1.

## [40.15.0] - 2026-12-15

**Help & Feedback Opens GitHub Issues, Buy Me a Coffee Under About, and Emoji Row In Every App.**

### Help & Feedback → GitHub Issues
- Tapping **Help & feedback** in Gboard settings now launches `https://github.com/muhib-karim/Rambler-Bangla/issues` instead of Google's support/feedback flow, via a fail-closed bytecode redirect in the settings click listener (`Lfbx;->b` cid 7) under the Settings Homepage Override patch.

### Buy Me a Coffee Under About
- The Gboard **Settings → About** page now includes a **Buy Me a Coffee** row linking to `https://buymeacoffee.com/muhib.karim`, alongside Author, Patch Version, and App auto-updates.

### Included from v40.14.1
- **Show in all apps** switch now reads Gboard's internal `qvt` preference store via the Context supplied at activation, so the emoji row appears in every app.
- Docs, README, GitHub Pages, and release manifests updated through **v40.15.0**.

## [40.14.1] - 2026-12-15

**Fix `Show in all apps` Not Taking Effect — the switch is now read from Gboard's own preference store, the same store the settings screen writes to.**

### Root Cause
- Gboard's settings host installs a `PreferenceDataStore` backed by its internal preference singleton (`qvt`) on every AndroidX preference fragment. The new `Show in all apps` switch therefore persisted into that store, not into the default SharedPreferences file the runtime was reading, so `whitelistOrAllApps()` always saw `false` and the stock app whitelist kept hiding the row.
- The runtime also obtained its context reflectively from `ActivityThread.currentApplication()`; the activation call site already has Gboard's context.

### Fix
- `GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(boolean, Context)` now receives the context directly from `jkw.ai` (via `Lhcp.A()`), and reads the switch through Gboard's preference singleton (`qvt.I(context).k(key, false)`) with a default-SharedPreferences fallback.
- Fail-closed validation covers the new context lookup/result instructions.

## [40.14.0] - 2026-12-15

**Emoji Row In Every App & A Row That Actually Stays Mounted — the emoji fast-access row gains a `Show in all apps` switch on the same Gboard settings screen, the stock app whitelist stops hiding it in every other app, and the 40.13.0 teardown patch is rebuilt so the row is no longer orphaned mid-lifecycle.**

### Show The Emoji Fast-Access Row In Every App
- **Why It Was Missing:** Stock Gboard only activates the emoji fast-access row for a fixed package whitelist (WhatsApp, Messenger, Facebook, Messages, YouTube, Snapchat, Viber, Gmail, Discord). In every other app the extension was refused activation, so enabling the row appeared to do nothing.
- **New `Show in all apps` Switch:** Gboard → **Emoji, Stickers & GIFs** now carries a second switch directly under **Emoji fast access row**. It is stored in Gboard's own default preferences (`rambler_emoji_row_all_apps`), defaults to off, and takes effect the next time the keyboard opens.
- **Whitelist Bypass At The Source:** When the switch is on, the activation path widens the stock whitelist verdict (`obk.w`) instead of replacing it, so whitelisted apps keep behaving exactly like stock while every other app now gets the row too.

### Rebuilt Teardown Patch (40.13.0 regression)
- **No Lost Field Reset:** The 40.13.0 bytecode patch swapped three stock instructions instead of one and dropped the row-controller reset plus the pending-loader cancel in `jlh.h()`. That left a stale controller in the peer after teardown. The replacement now swaps exactly one instruction and the validator asserts the field reset, the loader cancel, and the final `return-void` all survive.
- **Stronger Fail-Closed Checks:** Both emoji patches now refuse to apply when the surrounding stock sequence does not match, instead of writing a half-patched body.

### Docs & Pages
- README, `docs/index.html`, `docs/USER_GUIDE.md`, the release banner set, and `patches-bundle.json` now describe the `Show in all apps` switch and the corrected teardown behaviour.

## [40.13.0] - 2026-12-15

**Stable Emoji Fast-Access Row & Version On The Gboard Settings First Page — the emoji fast-access strip no longer collapses and re-animates on every globe-key or spacebar language switch, and the installed Rambler Bangla version is now visible right on Gboard's first settings page.**

### Stable Emoji Fast-Access Row (Issue #155)
- **No Re-render On Language Switch:** With **Gboard → Emoji, Stickers & GIFs → emoji fast access row** enabled and two or more languages active, every language switch used to tear the strip down and animate it back in. The row now stays mounted while the keyboard itself is still on screen, so switching languages only refreshes the emoji list instead of flickering the whole strip.
- **Collapse Still Honoured When It Should Be:** The guarded collapse only skips teardown while the keyboard view is attached and visible; closing the keyboard, leaving the app, or tapping the strip's own dismiss control still collapses it exactly like stock.
- **New Public Patch (`Stable Emoji Fast-Access Row`):** Applies as `patches-40.13.0.mpp` patch #69, default-on, with the same fail-closed target validation as the rest of the suite.

### Version On The Gboard Settings First Page (Issue #156)
- **Installed Version At A Glance:** The **Patches** row on Gboard's first settings page now shows `Rambler Bangla v40.13.0` directly underneath, on both the modern and legacy settings layouts, so checking the installed version no longer requires navigating to **Patches → System & Preferences → App Updates**.

## [40.12.0] - 2026-12-10

**Top-Row Swipe Group Selector & Non-Destructive Example Import — Bind Horizontal Top-Row Swipe to Any Specific Action Group (Defaulting to `Default`) So Adding or Reordering Scripts in Other Groups Never Displaces Top-Row Emojis, Plus `+ Add as new action` in JavaScript Examples.**

### Top-Row Swipe Group Selector (Issue #138 Follow-up)
- **Dedicated Group Binding (`Top-row swipe group`):** Added a Material 3 selector row inside **Settings → Patches → Keyboard → Typing Tools & Gestures → Snippets & Scripts → Top-row horizontal swipe** letting you bind the swipeable top row to any specific group (defaults to **`Default`**) or **`All groups (first 10)`**. Adding scripts to other groups or reordering groups for the Floating Toolbar Panel no longer displaces or spills into your top-row emojis/snippets.
- **Group-Scoped `Top row #1–#10` Badges & Safe Fallbacks:** Updated **Manage actions & groups** so `Top row #1–#10` badges appear strictly on the slots belonging to the chosen swipe group; deleting the currently bound group cleanly falls back to `Default`; JSON export/import and remote mirror sync preserve `swipeGroupId` while remaining backward-compatible with older backups.
- **Non-Destructive `+ Add as new action` in Examples:** Added a **`+ Add as new action`** card at the top of the **JavaScript Guide → Examples → Apply** picker so users can append any built-in example directly into any group (including newly created empty groups) without overwriting existing top-row emojis.

## [40.11.0] - 2026-12-09

**Restored Classic Top-Row Horizontal Swipe (Coexisting with Snippets & Scripts Toolbar Panel) & QuickJS Interactive Selection Pop-up APIs (`showSingleChoice` Radio + `showMultiChoice` Checkbox with Chaining).**

### Restored Classic Top-Row Swipe (Issue #138)
- **Top-Row Horizontal Swipe Alongside Snippets & Scripts:** Restored the classic horizontal swipe across Gboard's top key row (`STOCK ↔ CUSTOM` with smooth `160 ms` slide transition) so users can swipe the top row for instant 1-tap emojis/snippets while keeping the **Snippets & Scripts** toolbar floating panel for scripts.
- **Opt-In Settings & Per-Layout Controls:** Added a dedicated **Top-row horizontal swipe** section inside **Settings → Patches → Keyboard → Typing Tools & Gestures → Snippets & Scripts** with independent **English QWERTY** (also covers `abc → বাংলা`) and **Zhuyin** layout toggles, `Top row #1–#10` slot badges when active, immediate in-process cache invalidation, backup/restore preservation, and full SoftKey metadata interop across Zhuyin Slide, Zhuyin Bottom Row, English Up-Flick, and Hide Long-Press Accents.

### Interactive QuickJS Selection Pop-up APIs (Issue #139)
- **`showSingleChoice(title, optionsArray, defaultIndex?)`:** Opens a theme-aware native Material 3 radio pop-up over the keyboard (or inside the Settings Slot Editor test runner) and returns the selected string on tap, or `null` if cancelled.
- **`showMultiChoice(title, optionsArray, defaultSelectedArray?)`:** Opens a theme-aware native Material 3 checkbox pop-up with live count confirmation, returning an array of selected strings (`[]` if confirmed empty) or `null` if cancelled.
- **Sequential Chaining, IME Safety & Starter Content:** Supports chaining multiple choice prompts back-to-back in one script with extended interactive timeouts (`120 s`), `FLAG_ALT_FOCUSABLE_IM` focus preservation so active `InputConnection` commits cleanly without closing the keyboard, automatic cancellation on IME hide, plus updated **Host APIs** (`34` built-in APIs) and a new **Interactive Study / AI Prompt** starter in **Examples** (`15` scripts).

## [40.10.0] - 2026-12-09

**AI Studio 2.0, Customizable Settings Target & Top Toolbar Strip Drag-to-Remove Fix — Fixed Gboard Top Toolbar Strip (`AccessPointsBar`) Locking Out Icon Removal/Reordering in Legacy Menu Mode (+ Live Legacy ↔ Modern Sync), Orb & Toolbar `⚙` Settings Button Now Defaults to Normal Gboard Settings (with Customizable Target Selector), Whole-Bar Perplexity Liquid Fluid Wave Shader + 3D Rotating Fibonacci Particle Voice Orb, Editorial Diffused Google Gemini Plasma Mesh + Quarter-Turn Sparkle (Zero Hard Circles or Rim Stickers), New Apple Intelligence `Siri Aura` & Universal `Liquid Glass` Styles (26 Zero-Alloc Animations Total), and Full-Bar Floating Toolbar Surface Glow Across All Combinations.**

### Bug Fix — Top Toolbar Strip Icon Removal & Reordering (`AccessPointsBar`)
- **Restored Drag-to-Remove & Reorder from the Top Toolbar Strip:** Stock Gboard `18.5.4` unconditionally called `AccessPointsBar.h()`, locking the top strip into modern-redesign mode (`F = true`, disabling long-press drag until an Edit button was tapped) even while the classic 4-square menu (`AccessPointsPanel`, which has no Edit button) was active — letting users drag icons *into* the top strip from the menu, while making every icon *on* the top strip impossible to drag out or rearrange. `gboardAccessPointsMenu1853Patch` now guards `AccessPointsBar.h()` with `GboardAccessPointsMenuRuntime.wantsLegacy()` and adds `AccessPointsBar.morpheSyncMenuStyle(ZZ)V` + `Lmwv.morpheSyncBarStyle()V` so dragging icons **both into and out of** the top toolbar strip works immediately in Legacy mode AND stays seamlessly in sync when switching Legacy ↔ Modern in Settings without restarting Gboard.

### Customizable `⚙` Settings Button Destination (Orb Radial Wheel & Floating Toolbar)
- **Normal Gboard Settings by Default (`SettingsActivity`):** Tapping **`⚙`** on the Floating Voice Toolbar or sliding to `1 o'clock` **Settings** on the Circular Orb radial wheel now opens **normal Gboard Settings** (`Languages`, `Preferences`, `Theme`, `Voice typing`, `Patches`) — recreating Settings Home cleanly even if previously parked on a sub-screen like `Languages`.
- **Customizable Destination Picker (`Settings button opens`):** Added a 3-choice selector under **Floating Voice Toolbar & Orb → Orb & wheel controls** (**Gboard Settings (Default)** · **Rambler+ Enhancements Hub** · **Voice Toolbar & Orb Settings**), synced through Backup & Restore.

### AI Studio 2.0 — Whole-Bar Fluid Shaders, Editorial Elegance & Universal Combinations
- **Perplexity Liquid Overhaul (`perplexity_sonar` — Whole-Bar Fluid Instrument + 3D Particle Sphere):**
  - Replaced wireframe rings and center cutout with **edge-to-edge filled translucent liquid-teal wave curtains** (`0`-alloc 4-slot cached vertical `LinearGradient`), golden-ratio drifting bioluminescent Gaussian radial caustics, and a **full-bar Perplexity Comet diagonal light-beam sweep** across both the keyboard dictation bar and the **entire Floating Voice Toolbar pill** (Horizontal & Vertical).
  - Replaced the Circular Orb wireframe emblem with a **real 32-point 3D rotating Fibonacci particle sphere** (2-pass depth brightness, organic voice-reactive spherical harmonics, and a glassy Fresnel crescent highlight).
- **Editorial Google Gemini Overhaul (`gemini_starlight` — Zero Hard Circles, Zero Rim Stickers):**
  - Eliminated flat circle halos, hard bottom ovals, and chunky rim-sticker stars in favor of **true Gaussian `RadialGradient` bottom-up diffused plasma clouds** (Sapphire `#4285F4` → Periwinkle `#669DF6` → Soft Iris `#8B6CE8` → Subtle Orchid `#C96B8C` → Sky Cyan `#5EC8F8`), **5-pass Gaussian-feathered optical borders**, and a **refined cubic-Bézier 4-point Gemini sparkle** executing Google's signature cubic-eased `90°` quarter-turn cadence while processing.
- **Claude Code Polish (`claude_spark`):** Kept Mini Clawd (Listening) & 12-petal terracotta starburst (Processing), upgraded Mini Clawd's ember halo to a smooth Gaussian radial glow, and added a full-bar terracotta-parchment toolbar shimmer curtain.
- **Two New Flagship Studio Styles & Color Themes (Now 14 Listening + 12 Processing = 26 Zero-Alloc Animations):**
  - **Siri Aura (`siri_aura` + `BRAND_SIRI`):** Apple Intelligence chromatic pastel nebula mesh (Periwinkle → Amethyst → Rose Quartz → Warm Apricot → Pearl) across the full bar, Gaussian pastel border glow, and a morphing 3-lobe translucent glass orb.
  - **Liquid Glass (`liquid_glass`):** Frosted optical light-refraction sheen paired with minimalist studio voice micro-capsules — designed to harmonize with **every** color preset, brand theme, or custom hex.
- **Full-Bar Toolbar Glow & Cross-Theme Harmony:** Added a **Full-bar toolbar glow** toggle (ON by default, contrast-clamped for dark/light/AMOLED icon legibility, synced in Backup & Restore) and unified multi-stop brand/analogous gradient resolution so mixing **any** animation style with **any** color theme renders seamlessly across bar, toolbar pill, Orb, and live Settings previews.

## [40.9.0] - 2026-12-09

**AI Brand Studio & Orb Mode 3.1 — 1-Tap Google Gemini, Claude Code & Perplexity Company Theme Packs (Animation + Color Theme Together & Mix-and-Matchable), Live Animated Orb Interior Centerpieces (Morphing Google Gemini Sparkle, Animated Mini Clawd & 12-Petal Starburst, Perplexity Liquid Teal Sonar Prism), Unified Orb `Enter` (`↵`) Naming, and Same-Cursor Tap Wake for Auto-Hidden Split Wings (`onViewClicked` + `onShowInputRequested`).**

### AI Brand Studio — Authentic Company Animations & Selectable Color Themes
- **1-Tap AI Brand Theme Studio (Keyboard Bar + Floating Orb & Toolbar):** Added a 2×2 visual **1-Tap AI Brand Themes** studio (`Gemini`, `Claude`, `Perplexity`, `Hex Classic`) right beneath the live animated preview in both **Waveform & Orb Animations** and **Floating Voice Toolbar & Orb** — applying each company's full authentic animation + signature color palette in 1 tap (and immediately refreshing both the keyboard waveform preview and the live Circular Orb/Toolbar preview).
- **Selectable Brand Color Themes (`Gemini`, `Claude`, `Perplexity`) for Any Animation:** Added first-class `BRAND_GEMINI` (Google Blue → Indigo → Violet → Rose → Cyan), `BRAND_CLAUDE` (Anthropic Terracotta → Copper → Warm Cream), and `BRAND_PERPLEXITY` (Perplexity Ocean Teal → Electric Cyan → Mint → Ice) color palettes with multi-stop gradient swatches in the Color Picker — usable on **any** of the 22 animations (even Hex Dot Scope, Liquid Ribbon, or Aurora Wave), synced in Backup & Restore, and auto-matched cleanly when switching brand animations.
- **Super-Advanced Live Animations on Both the Dictation Bar & Inside the Circular Orb (`OrbBrandAnimator`):**
  - **Google Gemini:** Velvety 3-layer 5-stop Android Gemini plasma aurora glow around the Orb/Toolbar and keyboard bar + a **live animated, voice-morphing 4-point Google Gemini sparkle (`✦`)** shaded with a live rotating 5-stop Gemini gradient and twinkling stardust motes right inside the Orb and dictation bar.
  - **Claude Code:** Replaced the old radial border lines with a silky warm terracotta-to-cream **Claude Code shimmer aurora** (`SweepGradient` + counter-gliding ember arcs) + an **adorable procedural pixel-art Mini Clawd companion** that bounces, perks its arms, steps its legs, and blinks in real time to your voice while listening — smoothly morphing into **Claude Code's rotating 12-petal Anthropic starburst (`✳`)** while processing.
  - **Perplexity:** Replaced cluttered ruler ticks with a sleek **Perplexity Liquid-Teal Voice Shader** (layered Fresnel teal-cyan-mint harmonic waves + soft expanding sonar blooms + **geometric faceted Perplexity sonar prism** pulsing live inside the Orb and bar, transitioning to a focused dual-arc cyan-ice orbital scanner while processing).

### Orb Mode 3.1 — Unified `Enter` (`↵`) & Same-Cursor Tap Wake
- **Unified `Enter` (`↵`) Naming & Iconography:** Renamed the Orb's right split wing, radial wheel quick-action wedge (`Enter`), Settings toggles (`Orb quick chips (⌫ & ↵)`, `Show 1-tap Enter wing on right`, `Quick Undo & Enter in radial wheel`), and feedback pill (`↵ Enter` / `🔍 Search`) back to **Enter** — matching the Floating Toolbar's `Enter` key while keeping full smart IME action dispatch.
- **Wake Auto-Hidden Split Wings on Exact Same-Cursor Tap (`onViewClicked` + `onShowInputRequested`):** Hooked `InputMethodService.onViewClicked(Z)V` and `onShowInputRequested(IZ)Z` in `RamblerSharedPatches.kt` (fail-closed, idempotent, ignoring `configChange=true` and debounced at `120 ms`), so after Auto-Hide folds `[ ⌫ ]` and `[ ↵ ]` after `7 s` idle at the end of a sentence, tapping again on the **exact same cursor position** immediately wakes the Orb and blooms both wings back out (while staying cleanly hidden on empty boxes).

## [40.8.0] - 2026-12-09

**Orb Mode 3.0 — Auto-Hide Split Wings Default, Settings in Both the Orb Radial Wheel (Top-Split Alongside Toolbar) & Floating Toolbar, Idle Orb Dim Level Slider (20%–95%), Perplexity Sonar / Claude Spark / Gemini Starlight Animations (Keyboard Bar & Orb Perimeter), Long-Tap & Drag Toolbar Button Reordering, and Language Button Hold → Direct `+ Langs` Jump to Gboard Languages.**

### Orb Mode 3.0 — Personalization, Power Controls & AI Animations
- **Auto-Hide Split Wings Default (`Smart + auto-hide when idle`):** Promoted **Auto-hide** (`ORB_BACKSPACE_CHIP_AUTO`) to the out-of-the-box default (listed #1 in Settings, followed by `Smart`, `Always visible`, and `Off`): stays a clean single Circular Orb on empty boxes or while speaking, blooms `[ ⌫ ]` (left) and `[ ➤ ]` Send / Search / Enter (right) immediately when text is present (existing drafts, cursor taps, dictation commits, or Orb nudges), and gently folds both wings back inside the Orb after `7 s` idle.
- **Settings in BOTH the Orb Radial Wheel & Floating Voice Toolbar:**
  - Split the top `12 o'clock` area of the Circular Orb's GTA 5 Radial Wheel cleanly into **`11 o'clock` `Toolbar`** (`Expand Toolbar`) and **`1 o'clock` `Settings`** (`Orb Settings`, opening `RamblerEnhancementsActivity` straight to `Floating Voice Toolbar & Orb`) with gap-free `360°` angle coverage across `0–6` languages (both standard and Quick Actions modes).
  - Added a dedicated **`⚙` Settings** button (`BTN_SETTINGS`) directly on the Floating Voice Toolbar pill (both Vertical and Horizontal).
- **Idle Orb Dim Level Slider (`20%`–`95%`):** Added an inline Material `SeekBar` right under **Auto-dim idle Orb** with a live `%` badge (default `72%`, clamped `20%–95%`), scaling idle dimming across the shrunk Orb, visible side wings (`× 0.62`), and docked edge handle (`× 0.94`) — persisted cleanly in Backup & Restore.
- **Perplexity Sonar, Claude Spark & Gemini Starlight Voice Animations (22 Total Styles — Keyboard Bar + Floating Orb/Toolbar Perimeter):**
  - Added **3 zero-per-frame-allocation AI-signature animation styles** for **both Listening (voice-reactive) and Processing (thinking)** — **`Perplexity Sonar`** (teal-cyan concentric sonar rings, radar ticks & dual scanning beams), **`Claude Spark`** (warm terracotta 8-ray organic starburst with breathing silk waves), and **`Gemini Starlight`** (iridescent 4-stop blue-violet-cyan-rose flowing ribbon / rotating `SweepGradient` with twinkling 4-point diamond stars) — bringing the suite to **12 Listening + 10 Processing** styles with live previews in both Keyboard Waveform and Orb Border pickers, authentic brand palettes on `HEX_DEFAULT` (and custom/Material You color override support), reduced-motion fallbacks, and brand-matched Commit Sweeps.
- **Long-Tap & Drag to Rearrange All 8 Floating Voice Toolbar Buttons (`Reorder Mode`):**
  - Long-press (`420 ms`) any non-hold button (`Settings`, `Flip`, `Shrink`, `Enter`, `Keyboard`, `Mic`, or the drag handle) to enter iOS-style **Reorder Mode** without conflicting with `Backspace` hold-repeat, `Language` hold-for-wheel, or normal toolbar dragging/edge-docking.
  - While active, drag **any of the 8 buttons (including `Backspace` and `Language`)** along the pill axis to swap live with haptic ticks, tap the `✓` Done badge (or wait `4.5 s` idle) to lock, persist seamlessly across Vertical ↔ Horizontal flips and Backup & Restore, or restore defaults anytime via **Reset toolbar button order** in Settings.
- **Language Button Long-Press → `+ Langs` Straight to Gboard Languages:** Holding the Floating Voice Toolbar's **Language** button opens the language radial wheel with a dedicated `6 o'clock` **`+ Langs`** wedge (always available even with `0` or `1` enabled languages) that jumps directly to Gboard's native **Languages** screen (`android.view.inputmethod.action.IME_LANGUAGE_SETTINGS` → `SettingsActivity`, with safe fallback) to add or manage keyboards in 1 gesture.

## [40.7.0] - 2026-12-09

**Orb Mode 2.6 — Smart Dynamic Split Wings (Auto-Appear When Text Is Present, Auto-Hide When Empty or Speaking, Asymmetric Cursor-0 Intelligence, Smooth Behind-Orb Wing Glide, and Optional Idle Auto-Hide).**

### Orb Mode 2.6 — Smart Dynamic Split Wings (`RamblerVoiceOrbRuntime` + `onUpdateSelection` Hook)
- **Editor-Aware Auto-Appear & Auto-Hide (New Default — `Smart`):** Hooked `InputMethodService.onUpdateSelection` directly in `RamblerSharedPatches` (`ramblerBanglaVoiceOrbSelection`) and added fast 1-IPC `InputConnection` text probing in `RamblerVoiceOrbRuntime` so the Circular Orb stays a **clean, minimalist single Orb** whenever the text field is empty or while you are actively speaking/transcribing — then smoothly **glides `[ ⌫ ]` (left) and `[ ➤ ]` Send / Search / Enter (right) out from behind the Orb** the instant text is present (on existing drafts/search bars, cursor taps, typing, or dictation commit), and **folds both wings cleanly back inside the Orb** the moment you tap `➤ Send` or backspace to empty.
- **Asymmetric Per-Wing Intelligence & Quirky-App Safety:** When the cursor sits at index `0` before existing text (`|hello`) with no selection, left `[ ⌫ ]` stays tucked (since nothing is deletable before the cursor) while right `[ ➤ ]` remains available; highlighting text or moving past char `0` glides `[ ⌫ ]` right back out. Apps that refuse `InputConnection` text queries (`null` before & after, e.g. raw terminals) automatically keep wings available so you are never stranded.
- **Behind-Orb Glide Physics & Zero Hitbox Clipping:** Placed both wings underneath the Orb in overlay z-order so they literally slide out from behind the Orb with generation-guarded `165–180 ms` bloom and `130 ms` fold animations (resisting mid-bloom cancellation on rapid typing/resume), while reserving full resting wing bounds in `TOUCHABLE_INSETS_REGION` from frame 0 and dropping folded touch rects immediately.
- **4 Clean Wing Modes in Settings:** Upgraded **Floating Voice Toolbar & Orb → Orb quick chips (`⌫` & `➤`)** to **Smart — when box has text *(Recommended default)***, **Smart + auto-hide when idle** (also folds after `7 s` idle and wakes on cursor tap, Orb drag-nudge, or dictation), **Always visible**, and **Off**.

## [40.6.0] - 2026-12-09

**Orb Mode 2.5 — Split Wings (`[ ⌫ ]  ( 🎙️ )  [ ➤ ]`, Always Ready from First Open), Swipe-to-Edge Side-Dock Handle for Both Orb & Floating Voice Toolbar (Samsung Edge Panel Style, Back-Gesture Safe), and Live Android 15 KVM Emulator Release Verification.**

### Orb Mode 2.5 — Ergonomic Split Wings & Bezel Edge-Docking
- **Always-Ready Split Wings (`[ ⌫ ]` on Left, `[ ➤ ]` Send / Search / Enter on Right):** Redesigned the Circular Orb quick wings so **`⌫` Backspace** sits cleanly on the **left** and **`➤` Enter / Send / Search** sits cleanly on the **right** — eliminating accidental Send taps while backspacing and making both controls immediately available the moment you enter Orb Mode (no waiting for a first dictation!). When parked flush against the left or right screen wall, the wall-side wing lifts neatly to `10–11 o'clock` (`⌫`) or `1–2 o'clock` (`➤`) with zero clipping.
- **Gentle Idle Wing Fade:** After `5 s` idle (with **Auto-dim idle Orb** enabled), the Orb dims softly to `72%` and both Split Wings fade gently to `44%` so chat text underneath stays easy to read while remaining 1-tap live (waking instantly to `100%` on touch, voice, or language switch). Users who prefer the bare Orb can still pick **After dictation only** or **Off** under **Floating Voice Toolbar & Orb**.
- **Swipe-to-Edge Side-Dock Handle (`OrbEdgeHandleView`, Both Orb & Floating Toolbar):** Push or flick either the **Circular Orb** or the **Full Floating Voice Toolbar** into the **left or right screen edge** to tuck it flush against the bezel as a sleek, semi-transparent **Side Handle tab** (with your color-coded `MIX` amber / `বাংলা` emerald / `EN` accent indicator, leaving `99.5%` of the screen touch-transparent).
  - **Tap or swipe inward** from the Side Handle to smoothly pop back out into the exact Orb (+ Split Wings) or Full Toolbar you docked.
  - **Drag up/down along the edge** to slide the handle anywhere along the bezel.
  - **Android 10–15 Back-Gesture Safe:** Registers `setSystemGestureExclusionRects` on API 29+ strictly over the `76 dp` handle so swiping inward pulls out your Orb/Toolbar instead of triggering Android's System Back gesture (auto-undocks cleanly if voice dictation starts externally; toggleable via **Swipe to dock on screen edge** and preserved in Backup & Restore).
- **Live Android 15 KVM Emulator Verification:** Upgraded `.github/workflows/android-smoke.yml` and added `.github/workflows/orb-e2e.yml` + `scripts/orb_e2e.py` to test draft & published release APKs directly on a real Android 15 KVM emulator (`dex2oat`, `<512 MB` PSS, Split Wings, Swipe-to-Edge Docking, Zero-Flash language switching, and GTA 5 Radial Wheel).

## [40.5.0] - 2026-12-09

**Orb Mode 2.0 (Zero-Flash Language Switching, Color-Coded `MIX`/`বাংলা`/`EN` Badges, 1-Tap `⌫` + `➤` Quick Chips, Smart Idle Auto-Dim & Edge-Snap), Second Toolbar Icons Per Row, Pinnable QuickJS Snippets + Script Undo/Redo, Wider Frosted Glass Transparency & Hardware/Stylus Fixes, Web Clipboard Pairing Lockout & Custom Codes, and `abotmaker v2.0.0` Keep-Transcript-on-Undo Parity.**

### Orb Mode 2.0 — Live UX Fixes & Ergonomic Overhaul
- **Fix Keyboard Popping Up When Switching Language Through the Orb (`RamblerVoiceOrbRuntime`):** Root-caused Gboard's async `InputMethodEntryManager` → `onCurrentInputMethodEntryChanged()` → `pjz.f(0)` (`InputView.setVisibility(VISIBLE)`) cycle and added a 3-layer zero-frame-flash guard (`ViewTreeObserver.OnPreDrawListener` draw cancel + immediate & async `0/60/200 ms` post-switch suppression + `adjustComputeInsets` guard) so switching languages via the Orb wheel, Floating Toolbar, or voice commands NEVER flashes or opens the full keyboard — while exiting floating mode cleanly restores all `inputArea` views.
- **Unambiguous Color-Coded Small Orb Badges (`abc` → `MIX`):** Replaced the confusing `"abc"` micro-badge on the small circular Orb with bold **`MIX`** (warm amber-gold pill tint), **`বাংলা`** (emerald-teal pill tint), and **`EN`** (neutral theme pill) with auto-fit text sizing, plus clear **`MIX` / `abc→বাং`** two-line labeling on the GTA 5 Radial Wheel and a snappy **`1.5 s` language confirmation pill** (`MIX · Bangla + English` / `বাংলা · Pure Bangla` / `EN · English`) on every switch.
- **1-Tap Contextual Twin Quick Chips (`⌫` Backspace + `➤` Smart Send / Search / Enter):** Right after dictation commits (or always in Always mode), a context-aware **`➤` Send / `🔍` Search / `↵` Enter** satellite chip pairs below `⌫` beside the Orb — letting you send messages or submit searches in 1 tap without opening the radial wheel or full keyboard (configurable under **Floating Voice Toolbar & Orb** and included in Backup & Restore).
- **Smart Idle Auto-Dim, Optional Magnetic Edge-Snap & Snappier `185 ms` Wheel:** Gently dims the idle shrunk Orb to `72%` opacity after `5 s` (waking instantly to `100%` on touch, voice, or language switch) so chat messages underneath stay easy to read, adds optional **Magnetic edge snap** to park the Orb cleanly on the nearest screen edge, and tightens GTA 5 radial wheel hold-to-open latency (`220 ms → 185 ms`).

### Upstream GboardWu `v5.0.0-dev.2` & `v5.0.0-dev.5` Features (Backported Cleanly to Gboard `18.5.4`)
- **Second Toolbar Row — Icons Per Row (`3–10` or `Sync`):** Adds an **Icons per row** slider under **Patches → Keyboard → Layout & Toolbar → Second Toolbar Row** to fit `3–10` icons per row or `Sync` with the primary toolbar.
- **Snippets & Scripts — Pinnable Toolbar Actions & Script Undo/Redo (`GboardSnippetToolbarIcons`, `GboardScriptUndoStack`):** Pin any snippet or QuickJS script directly to Gboard's primary toolbar or Second Toolbar Row with custom auto-badge, borderless text icon, or 15 built-in icons + multi-line short badge text; adds **Undo last** in the floating panel header and unified Script Undo/Redo prioritized before Gboard's native undo/redo and Long-Press Editing Shortcuts.
- **Frosted Glass — Wider Key Transparency & Hardware Keyboard / Stylus Fixes:** Extends **Key transparency** to suggestion chips, toolbar menu items, and clipboard cards; fixes the floating toolbar missing with hardware keyboards or styluses, stops stylus-switch flicker, respects system animation speed on Android 12L+, and removes a redundant window attribute rewrite on every show (while retaining our cached reflection optimizations).
- **Web Clipboard — Wrong Code Brute-Force Lockout & Custom Pairing Codes:** Adds **Wrong code limit** (blocks an IP for 1 minute after 5 failed pairing attempts with a live web-portal countdown, 24-hour **Blocked IP addresses** history, and toggle-reset), adds custom `4–20` alphanumeric pairing codes, and updates the embedded Web Portal bundle and dictionary/grammar model versions (`delight-versions.json`).

### Upstream `abotmaker v2.0.0` Final Parity
- **Keep Transcript on Undo Toggle & Live Biasing Switch Sync:** Surfaces the user-facing **Keep transcript on undo** toggle (`rambler_preserve_rewritten_text_on_revert`) under **Rambler Enhancements → Dictation behavior** (with lossless upgrade & Backup/Restore round-trip) alongside verified bidirectional native "Remember corrected words" switch sync.

## [40.4.0] - 2026-12-08

**Per-App Autocorrect Disable (+ Opt-In Automation Intents), Unlimited Clipboard Character Limit, Upstream `abotmaker v2.0.0` & Portrait Split-Keyboard Fixes, Live Repo Traction Dashboard & Structured Issue Forms.**

### New Features & Typing Power Tools
- **Per-App Autocorrect Disable (`RamblerPerAppAutocorrectRuntime` + `LatinIme` dynamic hook):** Disable Gboard's automatic word replacement inside selected apps (ideal for Banglish/bilingual chats like WhatsApp, Messenger, Telegram, Discord, and terminals like Termux) while keeping the suggestion strip, swipe typing, and Rambler Bangla dictation completely intact.
  - Supports **Disable in selected apps (Blacklist)**, **Only allow in selected apps (Whitelist)**, and **Force OFF in all apps**, with a 1-tap multi-select picker for 14 popular chat/dev apps plus custom package entry under **Patches → Keyboard → Typing Tools & Gestures → Per-App Autocorrect Disable** (fully backed up & restored in `RamblerBackupManager`).
  - **Opt-In Automation Intents (Tasker / MacroDroid / Termux, OFF by default):** When explicitly enabled, responds to `dev.abotmaker.ramblerenhancements.SET_AUTOCORRECT` broadcasts (`enabled` boolean, `mode` `off|per_app|allow_only|stock`, `disable_package`, `enable_package`) using a dynamically registered receiver with zero manifest exposure when disabled.
- **Unlimited Clipboard Character Limit (`GboardClipboardContentLimit*`):** Adds a 1-tap **`Unlimited (No limit)`** option plus quick presets (`Unlimited`, `20,000 Default`, `100,000 Large`, `Custom`) inside **Patches → Clipboard & Sharing → Clipboard Custom Character Limit**, setting `text_clip_item_char_limit` to `Integer.MAX_VALUE` so long text pastes are never truncated.
- **Smart Cursor After Edit (`jetson_position_cursor_after_last_diff`):** Completes full `abotmaker v2.0.0` parity under **Rambler Enhancements → Dictation Behavior** (default ON, persisted in Backup & Restore), keeping the cursor right after modified words following mid-text voice edits.

### Upstream Bugfixes & Quality Hardening
- **Fix Stock Mic Beep When Dictation Sounds Are Off (`RamblerDictationSounds`):** Made `RamblerDictationSounds` `public` so Gboard's default-package `VoiceSoundManager` hook never throws `IllegalAccessError` when custom dictation sounds are turned off (`abotmaker` Issue `#3` / `b74a81c`), clarified the toggle description, and strengthened `RamblerDexAbiVerificationTest` to enforce `public` class visibility for EVERY Smali-hooked runtime class.
- **Multilingual Trailing Period Stripping (`RamblerTextPipeline`):** Extended `stripTrailingPeriod` to strip CJK full stops (`。`, `．`, `｡`) and Arabic/Urdu full stops (`۔`) alongside ASCII `.` and Bengali/Devanagari danda (`।`), while preserving ellipses, repeated/double-dari marks, and ASCII abbreviations (`abotmaker c436eea`).
- **Fix Phone Portrait Auto-Split Regression (`GboardSplitKeyboardRuntime`):** Backported upstream `Gboard-patches` (`bcf770e`) `ThreadLocal` guard so Auto Split evaluates Gboard's native screen-width eligibility (preventing accidental portrait splits on phones while keeping manual Split admitted).

### Live GitHub Popularity Stats & Community Polish
- **Live Traction Badges & Auto-Updated Stats Dashboard (`docs/stats-card.svg`, `.github/workflows/update-stats.yml`):** Added real-time Shields.io popularity badges (Total Downloads, Latest Downloads, Stars, Issues Resolved, Last Commit) and a daily/release-triggered GitHub Action generating a theme-matched, zero-tracker traction & release-momentum SVG card for both `README.md` and GitHub Pages (`docs/index.html`).
- **Structured YAML GitHub Issue Forms:** Upgraded `.github/ISSUE_TEMPLATE/` to structured forms (`bug_report.yml`, `feature_request.yml`, and dedicated `bangla_voice_report.yml` for Bangla/Mixed dictation error reports).

## [40.3.0] - 2026-12-08

**Rate-Limit-Proof GitHub Auto-Updater, Low-Latency Bluetooth Earbuds Audio Engine, Ridmik-Style Spacebar Language Swipe & 1-Tap Rambler Custom Instructions.**

### Community Fixes & Requested Features (`#121`, `#122`)
- **Rate-Limit-Proof GitHub Auto-Updater (Fixes `#121`):** Resolved HTTP `403` update-check errors triggered by GitHub API's 60 req/hr unauthenticated per-IP limit on shared mobile/CGNAT networks. `RamblerAutoUpdater` now sends `If-None-Match` (`ETag` / HTTP `304`) and `X-GitHub-Api-Version: 2022-11-28` headers, tracks `X-RateLimit-Reset` cooldowns, and automatically falls back on `403`/`429`/API failure to the zero-API-quota GitHub Releases redirect (`https://github.com/muhib-karim/Rambler-Bangla/releases/latest`) + `SHA256SUMS.txt` download verification (using zero new hosts and strict tag/filename/SHA-256 validation).
- **Low-Latency Bluetooth Earbuds Audio Engine (`#122`):** Eliminates the 2–4 second voice-typing stall with Bluetooth earbuds caused by Android A2DP→HFP/SCO profile negotiation and Gboard's 2000 ms timeout / immediate SCO teardown on every utterance (`RamblerBluetoothAudioRuntime` + dynamic `MicrophoneInputStream`, `VoiceInputUtils`, and `AudioFocusHandler` hooks):
  - **Instant Phone Mic (`phone_mic`, default):** Pins `AudioRecord.setPreferredDevice(TYPE_BUILTIN_MIC)` whenever Bluetooth audio is connected (preserving wired/USB headset mics) and bypasses Gboard's `setCommunicationDevice(bt)` stall for instant `<50 ms` voice start without degrading A2DP playback.
  - **Fast Earbuds Mic (`earbuds_fast`):** Routes voice through your Bluetooth earbuds mic, tightens Gboard's SCO wait from `2000 ms → 800 ms`, and keeps the SCO link warm across back-to-back utterances for a configurable `15s / 30s / 60s / 120s` grace window (auto-cleared immediately when the keyboard closes).
  - **Stock Gboard (`stock`):** Preserves stock Gboard Bluetooth behavior untouched.
  - Configurable under **Patches → AI & Voice Tools → Bluetooth Earbuds Audio** and **Rambler Enhancements → Dictation Behavior → Bluetooth earbuds audio** (included in Backup & Restore).
- **Ridmik-Style Spacebar Swipe to Switch Language (`#122`):** Swipe left or right directly across the Spacebar (`key_pos_space`) to switch keyboard languages smoothly with subtle haptic feedback — works independently of Row 2/3 Undo, preserves normal Spacebar tap & Spacebar long-press, and supports customizable swipe direction (**Right = next / Left = previous** or **Left = next / Right = previous**) under **Patches → Keyboard → Typing Tools & Gestures → Row Swipe Undo & Redo** and **Rambler Enhancements → Dictation Behavior**.
- **Gboard 18.8-Style Rambler Custom Instructions Shortcuts, Quick Presets & Fail-Safe Delivery (`#122`):** Exposes a direct **`Custom instructions`** row right inside **Gboard Settings → Voice typing → Rambler+** AND a 1-tap **`Custom Instructions`** card directly in **Patches → Rambler & Voice**, adds **Quick starter presets** (Concise, Professional email, Casual chat, Bullet notes, Technical/code terms) inside Custom Instructions, and adds a credential-storage fallback + unconditional `<custom_instruction>` bundle injection so default instructions always apply reliably on both English and Bangla keyboards.

## [40.2.0] - 2026-12-07

**Live Keyboard Theme Sync, Contextual Mini Backspace Chip, Live EN & Bangla Voice Commands, GTA 5 Wheel Undo/Send Wedges, Clean Patches Menu Polish & Visual-First Repo Homepage Overhaul.**

### Floating Voice Toolbar, Circular Orb & GTA 5 Wheel Polish
- **Live Keyboard Theme Sync (`Light`, `Dark`, `AMOLED`):** Floating Voice Toolbar and Shrunk Circular Rambler+ Orb automatically mirror Gboard's active Light, Dark, or AMOLED `#000000` palette and accent colors with crisp vector contrast.
- **Contextual Mini `⌫` Backspace Chip Beside Orb:** A sleek floating mini backspace chip pairs cleanly right beside the `58dp` Circular Rambler+ Orb (tap or hold-repeat to delete without expanding the full toolbar or opening the full keyboard).
- **Live EN & Bangla Voice Commands + Action Feedback Chip:** Real hands-free spoken editing commands (`"delete last word"`, `"undo"`, `"clear"`, `"send"`, `"পাঠিয়ে দাও"`, `"নতুন লাইন"`, `"শেষ শব্দ মুছো"`) execute directly with instant live confirmation chips (`↩ Undid`, `➤ Sent`) while keeping prose-determiner guards active.
- **Optional `↩ Undo` & `➤ Send` GTA 5 Radial Wheel Wedges:** Press-and-hold the Circular Orb (`220 ms`) to slide smoothly across **12h Expand Toolbar**, **6h Full Keyboard**, enabled languages (`EN`, `বাংলা`, `abc→বাং`), and optional quick-action **`↩ Undo`** & **`➤ Send`** radial sectors.
- **Clean Patches Menu & Visual-First Showcase Overhaul:** Refined Patches menu clarity and overhauled the GitHub homepage (`README.md`) and GitHub Pages site (`docs/index.html`) with gallery-grade 2× retina product visuals (`docs/assets/hero-banner.png`, `docs/assets/orb-toolbar-showcase.png`, `docs/assets/bangla-modes-waveforms.png`) and streamlined, scannable copy.

## [40.1.0] - 2026-12-07

**Movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb — Free-Drag Anywhere, Horizontal & Vertical Layouts, Animated Perimeter Waveform Border (All 16 Styles + 280 ms Commit Sweep), GTA 5-Style Hold Radial Wheel, Zero Bottom Popup & Seamless Voice Removal.**

### Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb
- **Single Clean `"Voice Toolbar"` Button (Seamless Voice Typing Removed):** Replaced Gboard's experimental `"Seamless voice typing"` mode and flags (`config_global_direct_to_dictation`, `show_direct_to_dictation_access_point`, `enable_global_direct_to_voice_toolbar`, `auto_collapse_keyboard_on_first_mic_tap`) with a single clean, pinnable **`Voice Toolbar`** access point inside Gboard's 4-square grid menu (`RamblerToolbarAccessPoint`). Includes a CE-unlock-gated one-time `v40.1.0` upgrade migration (`migrateV4010DefaultsIfNeeded`) and backup-import hardening so upgrading `v40.0.0` users automatically lose Seamless voice typing cleanly.
- **Free-Drag Horizontal & Vertical Floating Voice Toolbar (`RamblerFloatingVoiceToolbarView` + `RamblerVoiceOrbRuntime`):** Hosted directly inside Gboard's `SoftInputWindow` (`MATCH_PARENT x MATCH_PARENT`, zero `SYSTEM_ALERT_WINDOW` permission required) with tight `TOUCHABLE_INSETS_REGION` pass-through (`contentTopInsets = visibleTopInsets = decorHeight` — zero app jump) and explicit `Gravity.TOP | Gravity.LEFT` RTL-safe coordinates. Drag smoothly anywhere on screen at 120 fps, flip live between **Vertical** and **Horizontal** pill layouts, and access crisp vector controls: **Rambler+ Mic**, **Backspace** (tap + hold-repeat), **Enter / IME Action**, **Full Keyboard**, **Language Switch** (tap to cycle, long-press for radial wheel), **Orientation Flip**, and **Shrink to Circular Orb**.
- **Shrinkable Circular Rambler+ Orb & GTA 5-Style Radial Selection Wheel (`RamblerRadialWheelView`):** Shrink the full toolbar into a sleek, movable `58dp` circular Rambler+ mic orb with an active-language micro-badge. Single tap toggles Rambler+ dictation with `0 ms` lag; drag moves it freely anywhere on screen; **press & hold (`220 ms`)** blooms a **GTA 5-style radial wheel** (edge-aware inward auto-shift + deliberate-drag neutral guard + `CLOCK_TICK` haptics) with fixed **12 o'clock Expand Toolbar**, **6 o'clock Full Keyboard**, and dynamic symmetric sectors for all enabled Gboard languages (`RamblerVoiceOrbLanguageBridge` synced to `GboardRamblerScriptFix`).
- **Zero-Allocation Animated Perimeter Waveform Border (`RamblerBorderWaveformRenderer`):** Animates directly around the pill contour (Horizontal & Vertical toolbar) OR circular rim (shrunk Orb) using whichever **Listening style (all 9)**, **Processing style (all 7)**, custom color, glow, and `reduceMotion` setting you chose in Rambler Enhancements — complete with live RMS audio feed across Android 10–16 (`API 26–36`) and the **280 ms incandescent Commit Sweep** on dictation commit, with zero per-frame allocations and zero idle CPU ticks.
- **Complete Bottom Dictation Popup Suppression (`DefaultRamblerUiManager` dynamic hook):** Dynamically guards `DefaultRamblerUiManager`'s UI area selector (`Lfln.g()` on Gboard `18.5.4`) while floating mode is active so Gboard's bottom `[ X | waveform | ✓ ]` popup bar (`Lflw`/`Lflv`) never pops up over your app's input box while normal full-keyboard Rambler+ dictation stays 100% untouched. Auto-exits cleanly to full keyboard on password, PIN, OTP, numeric, phone, datetime, and incognito fields.

## [40.0.0] - 2026-12-07

**68-Patch Flagship Suite on Morphe 2.6.0 — Upstream GboardWu v4.7.0 + `abotmaker` v2.0 + `PixelBoard` v1.4.0 + Emoji Kitchen Browse, Upgraded Patches Settings UX, 9 Zero-Alloc Waveform Animations + 280 ms Commit Sweep, Lossless DEX Table Compression & Hot-Path Perf Hardening.**

### Wave 1A — Upstream GboardWu v4.7.0 & Morphe 2.6.0 Compatibility (`#113`)
- **Second Toolbar Row (`gboardSecondToolbarRowPatch`, 63rd patch):** Persistent second row of Gboard toolbar buttons that stays visible even while typing suggestions appear, paired with Material 3 Expressive `GboardPatchesSliderRowView` layout controls (button alignment, icon size `50–150%`, row height `0–150%`, and interactive drag-to-reorder editor).
- **Snippets & Scripts Floating Panel (`gboardCustomTopRowSwipePatch`):** Upgraded from legacy Swipeable Custom Top Row to a toolbar floating panel powered by **QuickJS-NG `v0.18.0`** with **32 searchable Host APIs**, **14 built-in script examples**, persistent cross-script storage, and JSON import/export (cleanly migrating legacy slot keys and backup aliases).
- **Hide Long-Press Accents (`gboardHideLongPressAccentsPatch`, 64th patch):** Hides Latin accented letter variants in long-press popups while preserving digits, symbols, long-press editing shortcuts, and non-Latin/Bangla layouts, with customizable kept letters and 10 language presets.
- **Clipboard, Direct Boot & Settings Diagnostics Upgrades:** Custom Clipboard Columns (`1–10`), multi-line Settings & Keyboard Preview test input, `GboardUnlockRestart` Direct Boot recovery, and searchable Language Model About / Dictionary Languages / Interactive Diff views.
- **Morphe Patcher 2.6.0 / Manager 2.10+ Compatibility:** Upgraded `morphe-patcher` `2.1.0 → 2.6.0`, `app.morphe.patches` `2.1.0 → 2.1.2`, `smali` `5a5249e22f`, migrated `Patch<*>` → `Patch`, and applied trailing bare smali label `nop` hardening fixes.

### Wave 1B — `abotmaker` v1.3.9–v2.0, `PixelBoard` v1.4.0 Dynamic Patches & Emoji Kitchen Browse (`#114`)
- **Procedural Dictation Sounds (`RamblerDictationSounds`):** 5 synthesized 44.1 kHz sound styles (zero audio asset bloat), stock `VoiceSoundManager.playSound` beep suppression, full `onVoiceStop`/`onVoiceError`/`abortVoiceSession` lifecycle hooks, enhanced `Cue.CANCEL`/`Cue.ERROR` + `PRIMITIVE_LOW_TICK` haptics, and Done cues firing even when session stats are disabled.
- **Strict Name & Word Guard, Dual-Stream Phonetic Arbitration & Per-Language Instructions:** Strict name/word preservation enabled by default; experimental dual-stream phonetic arbitration gated behind an `EXPERIMENTAL` badge (OFF by default); locale-scoped Custom Instructions (`experimental_instructions_per_locale`) with CE storage, `<eop>` sanitization, Bangla (`bn`, `bn-bd`, `bn-in`) quick-pick presets, and full backup/restore support; plus bidirectional **Remember corrected words** sync and `MUSE_STATS` `USER_ADDED` proto hardening.
- **4 New Zero-Hardcoded PixelBoard 1.4.0 Patches on Gboard 18.5.4 (65th–68th patches):**
  - **`Unlimited Undo History` (`gboardUnlimitedUndoPatch`):** Live-toggleable `UndoStack.offer` eviction bypass + all 10 verified `18.5.4` Proactive Undo flags.
  - **`Unlimited Translate` (`gboardUnlimitedTranslatePatch` + `GboardTranslateRuntime`):** Removes `EditTextOnKeyboard` maxLength, raises `0x2000 → 0x7fffffff`, and splits oversized UTF-8/Bangla queries into `<=1400` URL-encoded-byte chunks at paragraph/sentence/word boundaries.
  - **`Inline Spell Checker Chips` (`gboardSpellCheckerChipsPatch`):** Dynamic API 31+ delegation with register headroom guards and 3 verified `18.5.4` flags.
  - **`TalkBack Features Menu Fix` (`gboardFeaturesMenuAccessibilityPatch` + `GboardFeaturesMenuAccessibilityRuntime`):** Sets an accessibility pane title and moves TalkBack focus cleanly to the first actionable button when opening Gboard's 4-square features menu.
- **Emoji Kitchen Browse, Frequent Emojis, Google Sans Flex & Rotation Grace:** Unlocked **Emoji Kitchen Browse** across all languages (`*`), **Frequent Emojis Restored** (native `18.5.4` flag), **Google Sans Flex** typography, and `2500 ms` Rambler rotation grace, wired into Patches settings (`en` + `zh-Hant`), Search Index, and Backup/Restore.

### Wave 2 — Upgraded Patches Settings UI, Live Status Badges & P0 Fixes (`#115`)
- **Live Status Badges, Named Subsections & 1-Tap App Updates:** Upgraded `Patches` menus with Direct-Boot-safe live status pills (`On`/`Off`, column counts, `Custom`/`Default`, `Auto`/`New`/`Legacy`, `v40.0.0`), organized `Appearance & Theme`, `Layout & Toolbar`, and `Typing Tools & Gestures` into scannable named `SubSection`s, added 1-tap **App Updates** inside **Patches → System & Preferences** (`GboardRamblerUpdatesSettingsFeature`), added a clickable `Rambler Bangla v40.0.0 · GPLv3` footer, and removed dead/empty `GboardMoreSettingsGroupFeature` rows.
- **Copy, Branding & Search Index Unification:** Prioritized flagship Keyboard groups ahead of experimental opt-in `SwiftKey Mode`, populated all blank `entrySummary` rows in `en` and `zh-Hant`, unified `"Rambler Bangla"` branding across all 12 non-English locales, renamed `"G logo"` → `"Spacebar Logo"`, and deterministically regenerated `GboardSettingsSearchIndexData` (`60` paths, `245` entries).

### Wave 3 — 9 Zero-Alloc Waveform Animations, Commit Sweep, DEX Compression & Bloat/Perf Cleanup (`#116`)
- **Unified Lazy Waveform Engine (`RamblerWaveformEngine`) & 9 New Zero-Alloc Styles:** Shared across `RamblerWaveformRuntime` and `RamblerWaveformPreviewView` with zero per-frame heap allocations across Android 10–16:
  - **5 New Listening Styles:** **Liquid Ribbon** (`liquid_ribbon`), **Spectrum Bars** (`spectrum_bars`), **Aurora Wave** (`aurora_wave`), **Voice Filament** (`voice_filament`), and **Particle Stream** (`particle_stream`), alongside **Hex Dot Scope**, **Hex Android Wave**, **Gboard Default**, and **Gboard GLIF Gradient**.
  - **4 New Standalone Processing Styles:** **Comet Orbit** (`comet_orbit`), **Thinking Wave** (`thinking_wave`), **Harmonic Ripple** (`harmonic_ripple`), and **Prism Shimmer** (`prism_shimmer`), alongside **Flow**, **Pulse**, and **Sweep**.
  - **280 ms Commit Sweep & Pinned Live Preview:** Smooth completion sweep wired to `RamblerDictationStats` and Gboard's native boolean `SHADER_EXIT_FADE_FIELD` (respecting `ANIMATOR_DURATION_SCALE = 0` reduce-motion and fail-false zero-opacity), plus pinned live `RamblerWaveformPreviewView` above scrolling style cards in `RamblerWaveformDialogs`.
- **Lossless DEX Table Compression (`-127.6 KB` DEX, `~250 KB` Heap):** Deterministically GZIP+Base64 compressed `GboardRamblerEnglishWords` (`156 KB → 74.6 KB`, exact `20,020` words streamed into `CompactAsciiWordSet`) and `GboardRamblerTier1` (`73.3 KB → 27.3 KB`, exact `2,264` pairs backed by `CompactUtf8Map`).
- **Dead Asset/Code Removal & Hot-Path Perf Hardening:** Removed dead MP4 raw assets, dead `GboardPatchExtension`, unused drawables/scripts, and retired custom Voice Orb view/hooks (`RamblerVoiceOrbView`, `RamblerVoiceOrbLanguageBridge`, `installVoiceOrbComputeInsetsHook`) while preserving active native Voice Toolbar hooks; eliminated hot-path `SharedPreferences.getAll()` copies, cached reflection/regex/Handler/gradient objects, added monotonic `isUserUnlocked()` latch, and hoisted strip feature gates ahead of Binder IPC.

## [39.0.1] - 2026-12-07

**Google Native Horizontal & Vertical Floating Voice Toolbar with Exact 1:1 Rambler+ / Normal Voice Selector Parity + Real-Device Dictation & Long-Line Punctuation Fixes.**

### Native Voice Toolbar & Rambler+ Parity
- **1:1 Selector Parity Across Keyboard & Floating Toolbar (`RamblerVoiceToolbarRuntime.java`, `RamblerDynamicResolver.kt`, `RamblerSharedPatches.kt`, `RamblerDynamicConfig.java`):** Dynamically fingerprints Gboard's `VoiceImeUtils.sendLaunchVoiceEventToInputBundle`, canonical Rambler selector (`pref_key_switch_to_muse`), `AgenticDictationExtension` `-10217` event source guard, non-AL widget idle controller, and `AccessoryInputModeNotification` stack with zero hardcoded obfuscated names.
  - When **Rambler+** is selected, Google's horizontal & vertical floating Voice Toolbar shows the **Rambler+ icon** and launches **Rambler+** directly (`-10042 → -10217` with Gboard's canonical access-point source marker so `AgenticDictationExtension` accepts it cleanly even under `activation_type = 2L`).
  - When **Normal Voice** is selected, the toolbar shows the **Normal mic icon** and launches **Normal Google Voice** (`-10042` untouched).
  - After dictation finishes, both AL (`RamblerUiAlToolbarController`) and non-AL widget controllers cleanly pop `RAMBLER` back to `VOICE`, preserving the user's docked/dragged horizontal or vertical toolbar position and all native Google animations.
- **Grid (`⊞`) Menu Option Restored by Default + One-Time Upgrade Migration (`RamblerEnhancementsSettings.java`, `RamblerHiddenFlagOverrideRuntime.java`, `RamblerEnhancementsActivity.java`):** Restored `DEFAULT_NATIVE_VOICE_TOOLBAR = true` and `DEFAULT_DIRECT_TO_VOICE_TOOLBAR = true` (keeping `DEFAULT_AUTO_COLLAPSE_ON_MIC = false`) alongside a CE-safe one-time `v39.0.1` upgrade migration (`migrateV3901DefaultsIfNeeded`) so Google's floating horizontal/vertical toolbar option is immediately available in the 4-square grid menu without affecting normal full-keyboard typing when toolbar mode is off.

### Dictation & Punctuation Polish
- **Mid-Sentence >512-Char Split EOS Fix (`GboardRamblerPunctuation.java`):** Non-final chunks from single-line dictations `>512` chars no longer treat the chunk split boundary as utterance EOS (`allowTerminalPunct = false`, disabling EOS transitions/features and forced terminal `?`), eliminating spurious mid-sentence `।`/`?` insertions while keeping final-chunk terminal punctuation and strict idempotency intact.
- **Real-Device Pure Bangla & Mixed Dictation Polish (`GboardRamblerBanglaNormalizer.java`, `GboardRamblerSentenceLang.java`, `GboardRamblerScriptFix.java`):** Added zero-FP Pure Bangla normalizer fixes (`ব্যাঙলাউ → বাংলাও`, `ব্যাঙলা → বাংলা`, `পুরত বাংলা/কথা/লেখা → পুরোটা বাংলা/কথা/লেখা`) and Mixed-mode core Bangla vocabulary (`dekha → দেখা`, `jak`/`jakh → যাক`) so Banglish clause openers like `"Dekha jakh English Bangla mix keyboard..."` convert cleanly to `"দেখা যাক English Bangla mix keyboard..."`.

## [39.0.0] - 2026-12-07

**Google-Grade Hot-Path Performance, 57% Lower Offline ML Heap RAM, Next-Gen Colab GPU Models (`RBLM v5`, `RBLR v2`, True 4-State PyTorch Viterbi `RBPN v2`, Leak-Free Joint CRF `RBCS v2`), Live Hub Settings Search, Clean Architecture & 12,800+ Multi-Tier Verification.**

### Pillar 1 — Zero-Lag Hot Path & 57% Lower Offline ML Heap RAM
- **57% Smaller Retained ML Heap (`33.40 MB → 14.43 MB`, `>350,000 GC objects → ~45 flat arrays`):** Re-engineered all 7 pure-Java offline ML & lexicon engines with compact flat primitive arrays (`CompactAsciiWordSet`, `CompactUtf8Map`, `CompactUtf8ValueSet`, streaming UTF-8 delta lexicon loader, flat CSR `CompactIntListIndex` in `GboardRamblerBanglaLM`, and deduplicated `GboardRamblerEnglishWords` purging 156 KB of dead duplicate tables and 110 spam/typo words). Keeps the full APK lean (~90 MB) with zero native `.so` bloat.
- **Zero-Lag Keystroke & 240 Hz Touch Hot Path (`RamblerAtMentionStore`, `RamblerSwiftKeyShortcutsStore`, `RamblerAtMentionStripRuntime`, `RamblerRowSwipeRuntime`, `GboardSwipeDismissRuntime`, `RamblerFlagRuntime`):** Replaced per-keystroke SharedPreferences/JSON reloads with immutable copy-on-write cached snapshots, cut plain-typing `InputConnection` IPC to `<= 1` call with debounced coalescing, eliminated per-touch allocations via `SparseIntArray` + density-keyed `ViewConfiguration`, and added a 64-entry multi-class `FlagHandles` reflection cache with generation-guarded listener invalidation.
- **Dynamic Hidden-Flag Target Resolution (`RamblerDynamicResolver.kt`, `RamblerDynamicConfig`, `RamblerHiddenFlagOverrideRuntime`, `RamblerSharedPatches.kt`):** Eliminated the last hardcoded obfuscated Gboard class/method names (`okf`/`olk`/`g`/`e`) in favor of dynamic structural bytecode fingerprinting verified across all 119/119 `RamblerDynamicConfig` fields.

### Pillar 2 — Next-Gen Colab GPU ML Models & Linguistic Precision
- **`RBLM v5` Context LM (`GboardRamblerBanglaLMData`):** Expanded BanglaBERT-calibrated zero-FP confusable edges **29×** (`4 → 116` calibrated pairs) alongside `32,768` vocab, `160,000` bigrams, `64,000` skip-bigrams, `112,603` trigrams, and `1,809` compound merges; fixed OOV/inflected lexical guards (`-তম`, `-বার`, `-জন`, `কততম`, `জ্বালাবার`), corpse-context `শব` preservation, and split non-homophone `পরে/পড়ে` vs `পারে/পাড়ে` groups.
- **`RBLR v2` Loanword Repair (`GboardRamblerLoanRepairData`):** Expanded **10.5×** from `1,564 → 16,412` verified zero-FP repair pairs across `3,583` canonical Bengali loanword targets (`0` lexicon/benchmark conflicts, 100% idempotent).
- **`RBPN v2` True 4-State PyTorch Linear-Chain Viterbi CRF (`GboardRamblerPunctuation` + `GboardRamblerPunctuationData`):** Replaced per-token LogReg with full forward-backward PyTorch CRF training (`COMMA` recall `14.7% → 25.4%`, `QMARK` recall `26.2% → 41.7%`, `DARI` `F1=88.1%`), 5-word lexical context, learned BOS/EOS transitions, wider 12-word wh-interrogative window, and direct-question terminal resolution.
- **`RBCS v2` Leak-Free Joint Linear-Chain Code-Switch CRF (`GboardRamblerCodeSwitchModel` + `GboardRamblerCodeSwitchData`):** Retrained with strict train/dev vocabulary isolation (`99.73%` honest held-out accuracy, `0.024%` pure-EN FP), enhanced `GboardRamblerSentenceLang` with sentence-level pure-English vocative/possessive protection and English `-ier`/`-iest`/`-ied`/`-ies` inflections (`300/300` pure-English `0.00% FP` on V40).
- **Expanded Bangla ITN, Germanic Hard-G G2P & 40 Bangla Academy Spellings (`GboardRamblerBanglaITN`, `GboardRamblerEnglishG2P`, `GboardRamblerBanglaNormalizer`):** Added 4 zero-FP Bangla ITN passes (decimals, percentages, Bengali dates, clock times), Germanic hard-G pronunciation (`31/31` words: `get`, `give`, `gear`, `girl`, `gift`, etc.), 40 standard Bangla Academy spelling unifications, and repaired 19 previously unreachable normalizer phrase rules.

### Pillar 3 — Architecture, Live Settings Search & Multi-Tier CI Verification
- **Modular Pipeline Decomposition & Live Hub Settings Search (`RamblerRegexSafety`, `RamblerRulesStore`, `RamblerDictationHistoryStore`, `RamblerEnhancementsActivity`):** Extracted 989 lines out of `RamblerTextPipeline` into cohesive, single-responsibility modules (100% ABI preserved) and added instant live Settings Search with scroll-position preservation inside the **Rambler Enhancements** hub.
- **Multi-Tier Verification Pyramid & Strict CI Gates:** Added the **3,000-case `V40` Real-World Noisy BD ASR Benchmark** (`production_benchmark_v40_real_asr.jsonl`, `10/10` gates, `0.00%` pure-English FP, `3,000/3,000` NFC/well-formed/idempotent, `0.73 ms` mean), `RamblerDexAbiVerificationTest` (verifying 45/45 smali descriptors & 119/119 `RamblerDynamicConfig` fields against compiled `.rve`), `RamblerHotPathPerformanceTest`, `RamblerPropertyAndFuzzTest` (3,150 fuzz + 1,600 idempotency checks), `GboardRamblerSentenceLangTest` (280+ cases), `RamblerUiRotationAndDirectBootTest`, `RamblerV39CompactAndNlpTest`, strict CI enforcement of V38/V39/V40 + the full 323-file `:extensions:extension` suite, and Android 15 KVM emulator activity + PSS memory checks (`android-smoke.yml`).

## [38.0.1] - 2026-12-07

**Snappier Zero-Jank Keyboard Startup, Clean Decluttered Settings UI, Experimental Voice Toolbar Defaulted OFF & Live Bangla/Mixed Dictation Fixes.**

### Performance & Zero-Jank Startup
- **Eliminated Cold Keyboard Open Jank (`RamblerTextPipeline.java`, `RamblerAtMentionStripRuntime.java`, `GboardRamblerScriptFix.java`, `GboardRamblerBanglaLexicon.java`, `GboardRamblerBanglaLM.java`, `GboardRamblerLoanSpell.java`, `GboardRamblerLoanRepair.java`):** Replaced the 6–7 parallel `Thread.NORM_PRIORITY` model-preload threads that previously fired synchronously on every `onInputViewStarted` (competing with Gboard's slide-up animation and RenderThread even on the English keyboard) with a single debounced, post-animation (`1500 ms`) sequential `Thread.MIN_PRIORITY` / `THREAD_PRIORITY_BACKGROUND` loader that is **completely skipped on English/Latin keyboards** (0 Bangla threads & 0 Bangla allocations when opening, typing, or dictating on English).

### Clean Settings UI & Seamless Voice Typing Fix
- **Native Voice Toolbar ("Seamless voice typing") Defaulted OFF + One-Time Upgrade Migration (`RamblerEnhancementsSettings.java`, `RamblerHiddenFlagOverrideRuntime.java`, `RamblerEnhancementsActivity.java`):** Flipped `DEFAULT_NATIVE_VOICE_TOOLBAR` to `false` so Gboard's experimental "Seamless voice typing" prompt and stock-voice bar never hijack Rambler+. Added a CE-safe one-time `v38.0.1` upgrade migration (`migrateV3801DefaultsIfNeeded`) that clears stale Voice Toolbar flags from Gboard's `OVERRIDE` store and automatically resets unconfigured Cloud AI / Spacebar Direct ASR toggles (when no API key is set) back to `OFF` so Spacebar long-press Rambler+ works immediately after upgrading.
- **Decluttered `Optional Cloud AI (API Key)` Screen (`RamblerEnhancementsActivity.java`):** Removed the duplicate top-level `"Neural GER & Direct BD ASR"` card from the main hub, replaced internal jargon (`Tier 3B`, `Neural GER`, `Zero-ANR`, `CE-only`, `Tier 4`) with plain English + progressive disclosure (model/provider/API-key rows stay hidden unless a toggle is explicitly turned ON), and hid unpublished placeholder on-device model-pack rows when no pack/runtime is published.

### Live Bangla & Mixed Dictation Fixes (`0.00% FP`)
- **Comma-Separated English Vocatives (`GboardRamblerScriptFix.java`):** Added sentence-scoped English dominance (`isEnglishDominantSentence`) across commas so `"This looks much worse, man."` converts `"man"` → **`ম্যান`** instead of Bangla `"মান"`, while preserving `"আমি মান রাখব।"`.
- **Unseen English `-tion`/`-sion` Echo & Morphological Loanwords (`GboardRamblerEnglishG2P.java`, `GboardRamblerScriptFix.java`, `GboardRamblerBanglaNormalizer.java`):** Added `looksLikeEnglishMorphology()` routing unseen `-tion`/`-sion`/`-ment`/`-ness`/`-able`/`-ible` tokens through English G2P instead of letter-by-letter Banglish (`"option toption"` / `"অপশন তপ্তিওন"` → **`অপশন টপশন`**).
- **Mixed-Mode Bangladeshi Progressive Verbs (`GboardRamblerSentenceLang.java`):** Added colloquial Bangladeshi progressive & spoken verbs (`bujhtasi`, `kortasi`, `jaitasi`, `dekhtasi`, `hoitase`, `astase`, `bujhsi`, etc.) and extended `BN_SUFFIX`/`BN_DIGRAPH` so English-heavy mixed sentences like `"It doesn't look good and bujhtasi না কেমন কাজ করতেছে"` cleanly convert `"bujhtasi"` to Bangla while keeping English untouched.
- **ALL-CAPS Short Prepositions, `-ngy` Loanwords & Context-Gated `বেতার → বেটার` (`GboardRamblerLoanSpell.java`, `GboardRamblerEnglishG2P.java`, `GboardRamblerBanglaNormalizer.java`):** Stopped spelling ALL-CAPS `"UP"` letter-by-letter as `"ইউপি"` (`"trying to load UP"` / `"লোড ইউপি"` → **`লোড আপ`**) while protecting real acronyms (`GPU`, `ML`, `AI`), fixed `-ngy` loanwords (`"thingy"` / `"থিংয়"` → **`থিংগি`**), and added strictly context-gated `বেতার → বেটার` repair (`"আগের চেয়ে বেতার"` → **`আগের চেয়ে বেটার`**) with `0.00% FP` on genuine radio phrases (`বাংলাদেশ বেতার কেন্দ্র`, `বেতার তরঙ্গ`).

## [38.0.0] - 2026-12-07

**YouTube & Spoken Bangladeshi ML Engine — All 4 Tiers Shipped in Parallel: Prompt Decoupling, 499k-Line Bangladeshi YouTube/Dialect/Code-Mixed Corpus Retraining (`RBLM v4`, `RBCS v2`, `RBPN v2`, `150,887`-word Lexicon), Always-On Pure-Java `RBLR v1` Loanword Repair (`1,564` Zero-FP Pairs), Plus Opt-In Tier 3B Post-Commit Neural GER / BYOK Cleanup and Tier 4 Direct Bangladeshi Audio ASR.**

### Tier 1 — Pure Bangla Prompt Decoupling, Derivational G2P & Spoken BD Repairs
- **Decoupled Pure Bangla Prompt (`GboardRamblerLiteScriptRuntime.java`, `RamblerCustomInstructionRules.java`):** Instructs Gboard's on-device LLM to emit clean Latin for English loanwords so Rambler Bangla's deterministic `LoanSpell + CMUdict + EnglishG2P` pipeline renders canonical Bangladeshi Bengali loanwords instead of LLM phonetic guesswork.
- **Derivational English G2P & Loanword Overhaul (`GboardRamblerEnglishG2P.java`, `GboardRamblerLoanSpell.java`, `GboardRamblerScriptFix.java`):** Added derivational suffix decomposition (`-ly`, `-ous`, `-ive`, `-ity`, `-ist`, `-ize`, `-ise`, `-ful`, `-ally`) with Bengali nukta/conjunct guards, added 40+ curated everyday Bangladeshi loanwords (`প্যারালেল`, `অ্যাগ্রেসিভ`, `অ্যাম্বিশাস`, `মাল্টিপল`, `পাওয়ারফুল`, `অটোনোমাসলি`, `কন্টিনিউয়াসলি`, `ইমপ্লিমেন্টেড`, `রিসোর্সেস`, `ফ্যাক্টরি`, `কোল্যাব`, `সোয়ার্ম`, `বাঞ্চ`, `পডকাস্ট`, `কনভারসেশন`, `ইস্যু`, etc.), fixed `cleanCmuLoanSpelling` (`ম্প্লি`, `ঞ্চ`, `াওয়া`), and routed `hasLoanEntry` / camelCase brands cleanly.
- **Morphophonemic Latin-Bangla Hyphen Joining & Spoken BD Slips (`GboardRamblerScriptFix.java`, `GboardRamblerBanglaNormalizer.java`, `GboardRamblerBanglaLM.java`):** Automatically joins Pure Bangla Latin-stem + Bengali case suffixes (`YouTube-এর → ইউটিউবের`, `podcast-এ → পডকাস্টে`, `phone-এর → ফোনের`, `issue-টা → ইস্যুটা`) while keeping Bengali-left hyphens (`বাংলা-ইংলিশ`, `অফিস-এ`) and Mixed Mode (`YouTube-এর`) untouched; fixed sentence-final `এখান। → এখন।`, strictly context-gated spoken Bangladeshi verb slips (`পায় না`, `দেয়`, `ফালায়`), blocked `আশি → আসি` flips before numeric units, and protected valid in-vocabulary Bengali words (`আষাঢ়`) from Level-3 skeleton overwrites.

### Tier 2 — Real Bangladeshi YouTube, Regional Dialect & Code-Mixed ML Retraining (Colab GPU)
- **499,308-Line Authentic Bangladeshi Spoken Corpus:** Harvested `499,308` real Bangladeshi spoken lines from open HuggingFace Bangladeshi YouTube transcripts (`Suprio85/Bangla_speech_corpus-321` full 401 videos + `IntisarUddin/Bengali_Long_form_ASR` 310h), `bengaliAI/Ben-10` (10 BD regional dialects), `fayez94/code-mixed-bangla-english-asr`, `google/svq` `bn_bd`, `maddi99/bengali-subak_ko`, and `OpenSLR-53`.
- **All 5 On-Device Pure-Java Models Retrained:**
  - **Bangladeshi Lexicon (`GboardRamblerBanglaLexiconData`):** `150,887` authoritative valid words (`31,853` spoken frequency-ranked with `+3x` Bangladeshi YouTube spoken boost across `162,258` unique BD tokens).
  - **`RBLM v4` Context LM (`GboardRamblerBanglaLMData`, `1.12 MB` gz):** Trained across `14.68M` valid Bengali tokens (`3.63M` from real BD YouTube/dialects/speech) with `32,768` vocab, `160,000` bigrams, `64,000` skip-bigrams, **`112,603` trigrams**, **`1,808` compound merges**, and `16` `csebuetnlp/banglabert` GPU-calibrated zero-FP confusable edges.
  - **`RBCS v2` Code-Switch Viterbi CRF (`GboardRamblerCodeSwitchData`, `10.4 KB` gz):** Retrained with `1,132` real Bangladeshi code-mixed sequences (`3.5x` weight) + `70,337` English sentences (`99.88%` dev token accuracy, `0.03%` pure-EN FP).
  - **`RBPN v2` Auto-Punctuation CRF (`GboardRamblerPunctuationData`, `35.2 KB` gz):** Converged (`max_iter=500`) across `168,065` sequences including punctuated BD YouTube sentences.

### Tier 3A — Always-On Pure-Java `RBLR v1` Loanword Repair (`9.8 KB` Gzip, `<0.05 ms`, `0.00% FP`)
- **`GboardRamblerLoanRepair.java` + `GboardRamblerLoanRepairData.java` + `scripts/build_bangla_loan_repair.py`:** Offline `RBLR v1` table (`1,564` zero-FP pairs across `388` canonical targets) repairing LLM/ASR-corrupted Bengali-script loanwords (`অ্যাকুরাতে → অ্যাকিউরেট`, `কনভেরসেতিওন → কনভারসেশন`, `ইম্প্রুভে → ইমপ্রুভ`, `পদকুস্ত → পডকাস্ট`, `আউতনমৌসল্য → অটোনোমাসলি`, `পেরালেল → প্যারালেল`, `আগ্রেসিভ → অ্যাগ্রেসিভ`) with safe enclitic-suffix stripping, strict `0.00%` valid-Bengali FP protection, and strict idempotency.

### Tier 3B & Tier 4 — Opt-In Post-Commit Neural GER / BYOK Cleanup & Direct BD Audio ASR (OFF by Default)
- **Tier 3B (`RamblerByokCleanupEngine.java`):** Opt-in zero-ANR post-commit refinement (Google Gemini Flash-Lite or OpenAI-compatible / localhost loopback Neural GER server) with atomic caret/selection-safe replacement, fail-closed incognito/password/null-editor isolation, CE-only API key storage (never backed up, never logged, single-line password input, control-char header sanitization), and companion Colab GPU `google/byt5-small` Bangla GER training (`-6.33 pts` real BD ASR held-out CER drop).
- **Tier 4 (`RamblerDirectAsrEngine.java`, `RamblerDirectAsrController.java`, `RamblerDirectAsrModelManager.java`):** Opt-in 16 kHz direct audio capture & Spacebar override (Gemini Direct Audio, Whisper Large-v3 API, or SHA-256-verified on-device pack manager under `filesDir/rambler-asr-models/`), routing transcripts cleanly through Rambler Bangla's full Tier 1–3A pipeline without falling through to stock Google ASR, backed by Colab L4 `whisper-small-bn-bd` LoRA (`-30.11 pts` WER / `-34.52 pts` CER on held-out BD code-mixed speech, `-29.72 pts` WER on SUBAK.KO, `-20.55 pts` CER zero-shot on Ben-10 dialects).
- **New Hub Screen & V39 Spoken BD Benchmark:** Added **AI Cleanup & Direct Audio Engine** inside **Rambler Enhancements** plus the 120-case `production_benchmark_v39_spoken_bd.jsonl` suite & `RamblerProductionBenchmarkV39Test` (`10/10` gates, `120/120`, `0.00% FP`).

## [37.4.0] - 2026-12-06

**New 62nd Morphe Patch (`Row Swipe Undo & Redo`): Horizontal Left/Right Swipe Undo, Redo & Optional Flexboard-Style Delete Word on Keyboard Rows 2 & 3 (Closes #93).**

### New Patch: `Row Swipe Undo & Redo` (62nd Morphe Patch)
- **2nd & 3rd Row Horizontal Swipe Gestures (`RowSwipeUndoPatch.kt`, `RamblerRowSwipeGesture.java`, `RamblerRowSwipeRuntime.java`):**
  - Swipe left on the 2nd letter row (`C01..C13`, e.g. `A–L` / Bangla middle row) or 3rd letter row (`B00..B12`, e.g. `Z–M` / Bangla lower row) to **Undo** (or **Delete previous word**, Flexboard style) and swipe right to **Redo** (or **Restore deleted word**).
  - Works seamlessly across English QWERTY, Bangla (Phonetic, Alphabetical, Probhat, InScript), and Symbol layouts while leaving **Swipeable Custom Top Row**, **Shift** (`key_pos_shift`), **Backspace swipe-to-delete** (`key_pos_del`), **Spacebar cursor-glide** (`key_pos_space`), **Long-Press Quick Actions**, accented letter popups, fast two-thumb typing, and diagonal Glide Typing completely untouched.
- **Native Gboard `UndoExtension` Engine + Android Editor Fallback (`RamblerDynamicResolver.kt`, `RamblerSharedPatches.kt`):**
  - Dynamically fingerprints Gboard's own built-in `UndoExtension` / `UndoStack` / `UndoRange` (zero hardcoded obfuscated names) and captures the live instance on creation to drive Gboard's native undo stack, automatically falling back to `InputConnection.performContextMenuAction(android.R.id.undo / redo)` in editors that support it whenever Gboard's stack is empty or suspended.
  - **Flexboard-Style Delete Word / Restore Mode:** Optional swipe-left mode deletes the active selection or previous word with full Bengali Unicode & ZWJ emoji safety (preserving matras, hasanta conjuncts, candrabindu, ZWJ/ZWNJ, and English contractions) and caches deleted words in a bounded session-scoped restore stack (strictly skipping password/incognito fields and clearing on session changes) so swipe-right restores them safely without overwriting new text.
- **Live Settings UI & Backup (`GboardRowSwipeUndoSettingsFeature.java`, `GboardKeyboardToolsSettingsGroupFeature.java`, `RamblerBackupManager.java`):**
  - Located right under **Swipeable Custom Top Row** at **Settings → Patches → Keyboard → Typing Tools & Gestures → Row 2 & 3 Swipe Undo & Redo** (opt-in OFF by default to preserve horizontal Glide Typing unless enabled; takes effect immediately with zero restart, with **Action mode** and **Active rows** pickers plus Settings Search Index and Backup & Restore parity).

## [37.3.1] - 2026-12-06

**Fixes Rambler+ Dictation Flickering Inside Gboard's Built-In Horizontal & Vertical Voice Toolbar and Simplifies the Voice Toolbar Experience.**

### Native Voice Toolbar Rambler+ Fix
- **Root-Cause Bytecode Fix for `VOICE -> RAMBLER` Flicker (`RamblerDynamicResolver.kt`, `RamblerSharedPatches.kt`, `RamblerEnhancementsPatchTest.kt`):**
  - When tapping **Rambler+** inside Gboard's built-in horizontal (`0x7f0b0718`) or vertical (`0x7f0b071a`) Native Voice Toolbar, `VoiceKeyboardFacilitator`'s companion-widget `KeyboardViewListener` callback (`Lkrt.gi` on `18.5.4`) checked `startedMode == VOICE && currentMode != VOICE` and immediately called `VoiceInputManager.stopListeningVoice(USER_TERMINATED)` — causing a 1-frame flicker before dictation could start.
  - Dynamically fingerprints `VoiceKeyboardFacilitator`, `AccessoryInputModeNotification`, its `VOICE`/`RAMBLER` enum fields, and the widget-mode guard (zero hardcoded obfuscated names) to allow the `VOICE -> RAMBLER` transition and update the facilitator's active mode to `RAMBLER`, while keeping stock cancellation untouched for non-Rambler mode exits (`PK`, `STYLUS`, etc.).

### Simplified Voice Toolbar UX
- **Built-In Horizontal & Vertical Voice Toolbar Focus (`RamblerVoiceOrbPatch.kt`, `RamblerToolbarAccessPoint.java`, `RamblerEnhancementsActivity.java`, `RamblerEnhancementsSettings.java`):**
  - Renamed the 61st Morphe patch from `Rambler Voice Orb` to **`Rambler Voice Toolbar`** and retired the experimental custom floating Voice Orb entry from Gboard's quick menu and Settings (automatically pruning any stale `rambler_voice_orb` token for users upgrading from `v37.3.0`).
  - Keeps Gboard's built-in horizontal & vertical **Voice Toolbar** unlocked in the quick menu by default (with live **Auto-collapse keyboard on first mic tap** and **Open directly into Voice Toolbar** toggles under **Rambler Enhancements → Voice Toolbar**) and preserves the clean **Classic All-in-One Grid** default with the permanent `"Hold and drag to customize"` banner (`0x7f0b020a`) removed.

## [37.3.0] - 2026-12-06

**New Signature Morphe Patch (`Rambler Voice Orb` — 61st patch), Native Gboard Collapsed Voice Toolbar Unlocked in Quick Menu, Clean Classic All-in-One Access Points Grid Default (Zero Banner), and Live Phone Dictation Polish.**

### New Patch: `Rambler Voice Orb` (61st Morphe Patch)
- **Minimized Circular Audio-Reactive Voice Orb (`RamblerVoiceOrbPatch.kt`, `RamblerVoiceOrbRuntime`, `RamblerVoiceOrbView`, `RamblerVoiceOrbLanguageBridge`, `RamblerToolbarAccessPoint`):**
  - Registers a native, draggable **`Voice Orb`** Access Point right inside Gboard's Classic Grid menu (draggable onto your top toolbar strip for 1-tap access).
  - Cleanly minimizes Gboard's full keyboard body inside `SoftInputWindow` and shrinks Android IME insets via `onComputeInsets(Insets)` — freeing **~85% of your screen** for full-paragraph reading and zero-dead-zone app scrolling, with zero Android overlay permissions.
  - **60fps Audio-Reactive Circular Animation:** Concentric pulsing outer halo + 24-bar radial circular spectrum ring + subtle breathing core driven directly by live microphone RMS intensity (`0..100`) on Android 8–16, matching your Hex Waveform palette/Material You accent & Light/Dark/AMOLED theme (and respecting Reduce Motion), plus a rotating arc during transcription.
  - **Tap to Dictate · Press, Hold & Swipe-to-Release Language Switcher:** Tap the orb to start/stop Rambler dictation; press & hold (`220 ms`) to pop up all enabled Gboard languages (`বাংলা`, `abc→বাং`, `EN`, etc.) right above the orb, slide your thumb across pills with crisp haptic ticks, and release to switch Gboard's active keyboard immediately (`InputMethodEntryManager`) while syncing Rambler's active script engine.
  - Includes 1-tap **`⌨` Expand keyboard**, **`◫` Native Voice Toolbar**, optional **`⌫` (hold-repeat) & `↵` Send**, and automatic full-keyboard restore on password/PIN/OTP/numeric/incognito fields.

### Native Gboard Voice Toolbar & Classic All-in-One Grid Default
- **Native Gboard Collapsed Voice Toolbar (`RamblerFlagRuntime`, `RamblerHiddenFlagOverrideRuntime`, `RamblerEnhancementsActivity`, `RamblerEnhancementsSettings`, `RamblerBackupManager`):** Unlocked Gboard `18.5.4`'s dormant native Voice Toolbar flags (`config_global_direct_to_dictation`, `show_direct_to_dictation_access_point`, `enable_voice_widget`, `enable_action_key_on_voice_toolbar`, `gradient_animation_on_collapse_button`) plus live Settings toggles under **Rambler Enhancements → Voice Orb & Toolbar** for **Auto-collapse keyboard on first mic tap** and **Open directly into Voice Toolbar** (with full JSON backup round-trip).
- **Classic All-in-One Access Points Grid Default + Zero Banner (`GboardAccessPointsMenuSettings`, `RamblerVoiceOrbRuntime`, `RamblerSharedPatches.kt`):** Flipped **Access Points menu style** (`GboardAccessPointsMenuSettings.DEFAULT_ENABLED`) to `false` so every user starts on the classic 4-column all-buttons-on-one-screen grid (still toggleable to the redesigned paginated view under **Patches → Keyboard → Layout & Toolbar → Access Points menu style**), and hid the hardcoded `"Hold and drag to customize"` banner (`0x7f0b020a`) + tightened grid vertical padding via `AccessPointsPanel.onMeasure` so all icons fit cleanly on one screen without vertical cutoff.

### Live Dictation Improvements
- **Pure Bangla English `"or"` & ASR Typo Fixes (`GboardRamblerLoanSpell`, `GboardRamblerScriptFix`, `GboardRamblerBanglaNormalizer`):** Spells English-flanked `"or"` in Pure Bangla as `"অর"` (`right or not` → `রাইট অর নট`) while preserving Bengali `"or bari"` → `"ওর বাড়ি"`, and normalizes upstream Bangla ASR phonetic slips `"আকুরাতলি"` / `"আকুরেটলি"` → `"অ্যাকিউরেটলি"`.

## [37.2.3] - 2026-12-06

**Comprehensive End-to-End Audit & Hardening Release — fixes every P0, P1, and P2 finding across Settings/OTA/Migration, Bangla & Mixed Dictation NLP, Keyboard Runtime/Privacy/UI, and Morphe Patches/CI.**

### Settings, OTA Rotation Safety, Backup & Migration
- **Rotation-safe in-app OTA & dialog teardown (`RamblerEnhancementsActivity`, `RamblerStripManagerDialog`):** Promoted active OTA download/staging state to a WeakReference-coordinated static controller so rotating mid-download or mid-staging never aborts installation or leaks dialogs (`onDestroy` cleanly dismisses both OTA progress and Strip Manager dialogs), disabled Cancel once install staging begins, atomically consumed `pendingInstallConfirmIntent`, and removed dead `SECTION_BACKUP` code.
- **Honest backup/migration validation & SAF rotation safety (`GboardMigrationCoordinator`, `GboardPatchesSettingsActivity`, `RamblerBackupManager`, `RamblerEnhancementsSettings`):** Enforced strict top-level JSON schema validation on legacy single-part restores, rejected empty `"{}"` Rambler exports, checked `RestoreResult.isSuccess()` and gateway errors before reporting success (adding partial/failure warnings), preserved `Entry.kind` across Strip 2.0 JSON backups, persisted navigation path and SAF tokens across Activity rotation (zero `Activity` refs retained), persisted launcher-icon toggle only after `PackageManager` succeeds, surfaced failure toasts on unavailable target headers, and fixed a full-width comma in English Settings text.

### Bangla & Mixed Dictation Engine (`RBLM v3`, `RBCS v1`, `RBPN v1`, ITN, Spoken Commands & Pipeline)
- **Code-Switch CRF & `RBLM v3` precision (`GboardRamblerSentenceLang`, `GboardRamblerBanglaLM`, `GboardRamblerBanglaNormalizer`, `GboardRamblerScriptFix`, `GboardRamblerTier1`):** Preserved contiguous Bengali words as real-adjacency CRF anchors and recognized Bengali possessives before `hate→হাতে`; blocked 4 `RBLM v3` false positives (`বাসে→বসে`, clothing `পরতে/পরে→পড়তে/পড়ে`, `খেলা→খোলা`) while adding guarded `আসি/আছি`, `আসো/আছো`, `পড়ি/পরি`, `পড়েছি/পরেছি` and study/reading `পরতে→পড়তে` repair; fixed English homographs `ache`/`eta` and demonstrative `ta→তা`; routed pure-Bangla ALL-CAPS acronyms (`GPU`/`LLM`/`AWS`/`JSON`/`ML`/`CAD`) to loanword spelling while preserving ALL-CAPS Banglish; fixed `chittagong→চট্টগ্রাম` and `owo`; and hardened `ENGLISH` & `Tier1` safe publication with `volatile` unmodifiable snapshots.
- **Auto-Punctuation, ITN, Spoken Commands & Pipeline parity (`GboardRamblerPunctuation`, `GboardRamblerBanglaITN`, `GboardRamblerSpokenCommands`, `GboardRamblerLoanSpell`, `GboardRamblerBanglaLexicon`, `RamblerTextPipeline`):** Allowed digit-flanked ITN colons (`৫:৩০টায়`) and line-by-line `\n` auto-punctuation; guarded ITN spoken currency ranges (`পাঁচশো ছয়শো টাকা`, `আড়াই তিন হাজার টাকা`) and enabled bare `দেড়টা`/`আড়াইটা` before clock verbs; blocked spoken line-break commands in search/single-line fields while preserving trailing sentence punctuation and left-to-right EN/BN `delete last word`; aligned live vs Playground `processVoice(Context, String)` execution; cached send/search triggers and reflected `InputMethodEntry` field; and added 5-second retry cooldowns to `LoanSpell` and `Lexicon`.

### Keyboard Runtime, Clipboard, Privacy, Strip 2.0, Playground, Calculator 2.0, Waveform & SwiftKey
- **IME Clipboard long-press & privacy fixes (`RamblerClipboardReorderRuntime`, `RamblerLearnedFixesTracker`, `RamblerAtMentionStripRuntime`, `GboardSwiftKeyTypingStats`, `GboardCalculatorRuntime`):** Removed `hasWindowFocus()` checks that blocked stationary long-press Pin/Delete/Paste inside Android's non-focusable `SoftInputWindow`; wired `RamblerLearnedFixesTracker.onFieldChanged()`/`finishTracking()` on every editor switch and re-checked live `EditorInfo` + Manual Incognito on every poll; stopped passive auto-learning from shadowing built-in `/date`/`/time`/`/now`/`/bdate` macros; gated SwiftKey typing stats on master switch + typing-stats toggle + privacy flags + CE-only storage; and added sensitive-editor guards to Calculator 2.0 `copySuggestion()`.
- **UI & runtime polish (`RamblerStripManagerDialog`, `RamblerFixAndLearnDialog`, `RamblerPlaygroundSection`, `RamblerWaveformPreviewView`, `RamblerWaveformDialogs`, `GboardSwiftKeyRuntime`, `RamblerDictationStats`, `GboardCalculatorSuggestionView`):** Prevented Strip Manager IME/landscape clipping and cleared search filter on save; fixed Fix & Learn nested chip scrolling and `Activity` leak; fixed Playground Clear debounce race; fixed Gboard Default (Gradient) waveform preview; gated SwiftKey `isAutoSpaceEnabled()` on master toggle and cleared stuck `CASE_UPPER`; fixed Strip chip usage double-counting (`+2`→`+1`); fixed Bengali weekday labels in Insights 2.0; and detected dark keyboard surfaces for the Calculator AMOLED pill under system Light mode.

### Morphe Patches, Package Rename, Bytecode & CI Hardening
- **Patch-order independence & bytecode safety (`RamblerEnhancementsPatches.kt`, `RamblerSharedPatches.kt`, `GboardAboutPageResourcePatch.kt`, `GboardPackageRenameResourcePatch.kt`, `GboardPatchesSettingsPatch.kt`, `GboardRamblerAutoStopPatch.kt`, `RamblerCustomInstructionRules.java`, `RamblerFlagRuntime.java`):** Deferred `Lflb;->i(Z)V` hooking to `ramblerSharedExtensionPatch.finalize` to eliminate cross-patch fingerprint collisions with `GboardRambler1803OfficialSelectorPatch`; gated `gboard_about_app_updates` on `RamblerEnhancementsActivity` registration and made both `setting_about.xml` and `BackupRestoreInitProvider` resilient to finalize ordering with `GboardPackageRenameResourcePatch`; tightened `PRODUCTIVITY_TOOLS` vs `BANGLA_PHONETIC` hook gating; added `invoke-direct/range` support for `registerCount > 16` in `GboardRamblerAutoStopPatch`, fail-closed `super.<init>` check, and unconditional `exported="false"` on `GboardPatchesSettingsActivity`.
- **Verification & CI hardening (`scripts/verify_apk.sh`, `.github/workflows/private-test-build.yml`, `.github/workflows/ci.yml`, `.github/workflows/android-smoke.yml`):** Failed closed on compressed `.so` entries when `extractNativeLibs="false"`, verified `zipalign -c -P 16 4` on both aligned and final signed APKs, added `backuprestore.*` tests to CI, and expanded Android 15 smoke assertions for `RamblerEnhancementsActivity`, `ime-dump.txt`, and ART API 35 verifier errors.

## [37.2.2] - 2026-12-06

**Removes the duplicate `Rambler Enhancements` row from the parent `Voice typing` screen.**

- **Single `Voice typing → Rambler+` entry (`RamblerSharedPatches.kt`, `RamblerEnhancementsPatchTest.kt`):** Stopped injecting a duplicate `Rambler Enhancements` row onto Gboard's parent `Voice typing` screens (`setting_voice_unified.xml` / `setting_voice.xml`) when `setting_jetson_voice.xml` (**Rambler+**) is present — keeping **Rambler Enhancements** strictly inside **Voice typing → Rambler+** (plus 1-tap under **Patches → Voice & Smart Input** and the toolbar `Rambler` icon), with fallback only if a future build lacks `setting_jetson_voice.xml`.

## [37.2.1] - 2026-12-06

**Zero-Overlap Settings Cleanup — eliminates every remaining overlapping menu across `Patches`, `Rambler Enhancements`, `Voice typing`, and `About` so every setting has one clear home.**

### Settings Deduplication & UX Polish
- **1-tap `Rambler Bangla & Voice` launcher in `Patches` (`GboardRamblerEnhancementsSettingsFeature`, `GboardSettingsSearchIndexData`):** Replaced the duplicate 6-row intermediate submenu under **Patches → Voice & Smart Input → Rambler Bangla & Voice** with a direct `openRootEntry` launcher straight into `RamblerEnhancementsActivity` (matching `Developer Options`, and keeping search-bar hits 1-tap direct).
- **Single clean `Voice typing → Rambler voice typing` entry (`RamblerSharedPatches.kt`):** Collapsed `setting_jetson_voice.xml` from 3 redundant rows down to 1 clean **Rambler Enhancements** link matching `setting_voice_unified.xml` / `setting_voice.xml`.
- **Single Backup & Restore home (`Patches → System & Preferences → Backup & Restore`):** Removed the duplicate static `Backup & restore (.json)` row from the `Rambler Enhancements` Hub and clarified the **Export everything (one tap)** / **Import everything (one tap)** descriptions so users know one tap covers Patches, Rambler Bangla/Voice/Strip/SwiftKey/AMOLED, and Gboard personal data (and also restores legacy standalone `.json` files).
- **Single App Updates home (`Gboard Settings → About → App auto-updates` + dynamic Hub alert):** Removed the duplicate static `App updates` rows from `Patches` and `Rambler Enhancements → Maintenance`, keeping **Settings → About → App auto-updates** as the manual updater home while retaining the top Hub alert banner whenever a newer verified release is available.
- **Paired Rambler Voice Timers (`RamblerEnhancementsSettings`, `RamblerProductivityDialogs`, `RamblerEnhancementsActivity`, `RamblerBackupManager`, `GboardAdvancedVoiceSettingsFeature`):** Moved **Rambler auto-stop (silence timeout)** out of **Patches → Voice & Smart Input → AI & Voice → Advanced Voice Typing** into **Rambler Enhancements → Dictation & reliability → Session & reliability** right beside **Max dictation duration**, sharing the exact `gboard_patches_settings` / `pref_rambler_auto_stop_seconds` CE store (100% compatible with existing values, `GboardRamblerAutoStopRuntime`, and backups).
- **Auto-closing Personalized Strip Manager trampoline (`RamblerStripManagerDialog`, `RamblerEnhancementsActivity`):** Tapping **Patches → Keyboard → Personalized Strip → Manage saved entries, pins & `/snippets`** now auto-finishes the trampoline Activity as soon as the Strip Manager dialog closes (rotation-safe via `isChangingConfigurations()`), returning directly to `Patches` with zero stub screen or extra Back press.
- **Intra-Hub cleanup & clear shortcut labels:** Removed the duplicate **Live Dictation Playground** row from inside **Rambler Bangla (engine & modes)** (keeping it strictly on the Hub), and differentiated **Typed Text Shortcuts** (SwiftKey Mode), **Personalized Strip `/snippets`**, and **Spoken voice snippets** (Rambler voice actions).

## [37.2.0] - 2026-12-05

**Settings Menu Reorganization & Deduplication, Colab-Trained On-Device ML (`RBLM v3` trigrams + compound merges + BanglaBERT confusables, Pure-Java Code-Switch Viterbi CRF `RBCS v1`, 4-State Auto-Punctuation CRF `RBPN v1`), Spoken Bangla ITN & Edit Commands, Live Dictation Playground, Personalized Strip 2.0 (`#hashtags`, `/snippets`, dynamic macros, pinning & Strip Manager), Fix & Learn 2.0, Insights 2.0, Calculator 2.0, Direct Boot CE safety, and Morphe bytecode & CI hardening.**

### Settings Menu Reorganization & Deduplication
- **Clean, deduplicated Settings hierarchy (`GboardPatchesSettingsFeatureRegistry`, `GboardKeyboardAppearanceSettingsGroupFeature`, `GboardLauncherIconSettingsFeature`, `GboardAtMentionSettingsFeature`, `GboardSettingsSearchIndexData`, `gboard_settings_strings.xml`):**
  - Nested **AMOLED Dark Keyboard (#000000)** as the first child inside **Patches → Keyboard → Appearance & Theme** (removing root-level Keyboard clutter while keeping the toggle default OFF).
  - Relocated **Hide launcher icon** from Keyboard to **Patches → System & Preferences** alongside Settings Style, Backup & Restore, and Developer Options.
  - Added the new **Rambler Bangla & Voice** Quick Hub (`GboardRamblerEnhancementsSettingsFeature`) as the first entry under **Patches → Voice & Smart Input**, providing one-tap package-scoped navigation into the Rambler Hub, Bangla Engine & Modes, Live Dictation Playground, Hex Waveform Animation, Instructions/Rules/Dictionary, and Backup & Updates.
  - Unified **Personalized Strip (`@`, `/`, `#`, Emails)** controls under **Patches → Keyboard** with dedicated `#hashtags` and dynamic `/macros` switches plus direct launch into the Strip Manager, updated Settings search index records, and added Robolectric organization tests (`GboardRamblerSettingsOrganizationTest`, wired into CI).

### Colab-Trained On-Device ML (`RBLM v3`, `RBCS v1`, `RBPN v1`), Bangla ITN & Spoken Edit Commands
- **`RBLM v3` Trigram + Compound-Merge Context LM (`FORMAT_VERSION=3`, `scripts/build_bangla_context_lm.py`, `GboardRamblerBanglaLM`, `GboardRamblerBanglaLMData`):** Upgraded the offline pure-Java statistical Bengali Context LM to `RBLM v3` (`32,768` lexicon-validated words, `160,000` bigrams, `64,000` skip-bigrams, **`104,003` high-gain trigrams**, **`1,663` corpus-verified 2-to-1 compound merges** such as `ভিডিও টা → ভিডিওটা`, `ঠিক মতো → ঠিকমতো`, `এক সাথে → একসাথে`, and **`42` `csebuetnlp/banglabert_generator`-calibrated zero-FP confusable edges** alongside the `63` symmetric homophone groups + 2-best Viterbi; `~1.06 MB` / `1,114,780 B` gzip, zero native `.so` binaries), trained offline across OPUS OpenSubtitles (`bn` v2018 + v2024), Leipzig `ben_wikipedia_2021_300K` + `ben_news_2020_300K` (CC-BY 4.0), and Bangladeshi spoken transcripts (`OpenSLR-53`, CC-BY-SA 4.0).
- **Pure-Java Code-Switch Viterbi CRF (`RBCS v1`, `scripts/train_codeswitch_tagger.py`, `GboardRamblerCodeSwitchModel`, `GboardRamblerCodeSwitchData`, `GboardRamblerSentenceLang`):** Added a Colab-trained 2-state linear-chain Viterbi tagger (`EN` vs `BN`) for Mixed Mode (`abc → বাংলা`) using `8,192` FNV-1a hashed char 2–4-gram buckets, `32` contextual neighbor/dictionary features, `1,500` lexical priors, and a `2×2` transition matrix (`8.7 KB` gzip, `~100 KB` heap, `<0.12 ms/utt`, `99.98%` dev accuracy, `0.030%` Pure-EN FP) to disambiguate EN/BN homograph collisions (`black hat` vs `amar hat`, `black hole` vs `bhalo hole`, `flash sale` vs `oi sale`, `status bar` vs `ekta bar`, `I hate` vs `amar hate`, `goto week`).
- **Pure-Java 4-State Auto-Punctuation CRF (`RBPN v1`, `scripts/train_bangla_punctuation.py`, `GboardRamblerPunctuation`, `GboardRamblerPunctuationData`, `GboardRamblerBanglaNormalizer`, `RamblerTextPipeline`):** Trained on 500k+ punctuated Bengali sentences across Leipzig News 2020 + Wikipedia + OpenSubtitles to predict `{NONE, COMMA (,), DARI (।), QMARK (?)}` (`3,072` boundary words, `1,024` hashed suffix buckets, `24` dense structural features; `34.3 KB` gzip, `<0.10 ms/utt`, strictly idempotent), supporting **Smart** and **Dari-only** modes under **Bangla Engine & Modes** while skipping search bars, sensitive fields, URLs/emails, and already-punctuated text.
- **Spoken Bangla ITN & Precision-Guarded Spoken Edit Commands (`GboardRamblerBanglaITN`, `GboardRamblerSpokenCommands`, `RamblerTextPipeline`, `RamblerEnhancementsSettings`):**
  - Added deterministic, word-bounded, idempotent Bangla ITN normalizing fractional clock times (`সাড়ে পাঁচটায় → ৫:৩০টায়`, `সোয়া তিনটায় → ৩:১৫টায়`, `পৌনে ছয়টায় → ৫:৪৫টায়`, `দেড়টায় → ১:৩০টায়`, `আড়াইটায় → ২:৩০টায়`), scale-bearing spoken currency (`পাঁচশো টাকা → ৫০০ টাকা`, `দুই হাজার পাঁচশো টাকা → ২৫০০ টাকা`, `দেড় হাজার টাকা → ১৫০০ টাকা`, `এক লাখ টাকা → ১০০০০০ টাকা`), and ≥5 spoken phone/OTP digit runs with `ডাবল`/`ট্রিপল` repeaters while preserving bare prose idioms.
  - Added precision-guarded spoken edit commands (`new line` / `নতুন লাইন`, `new paragraph` / `নতুন প্যারাগ্রাফ`, `delete last word` / `শেষ শব্দ মুছো`) with English and Bengali prose-determiner guards so natural sentences (`একটা নতুন লাইন লিখব`, `add a new line here`) stay untouched.

### Live Dictation Playground, Personalized Strip 2.0, Fix & Learn 2.0 & Insights 2.0
- **Interactive Live Dictation Playground (`RamblerPlaygroundSection`, `RamblerTextPipeline`, `RamblerEnhancementsActivity`):** Added an interactive stage-by-stage pipeline playground supporting Pure Bangla, Mixed `abc → বাংলা`, and English (US) layouts with 4 quick-test sample chips (`Pure Bangla`, `Mixed abc→বাংলা`, `Context LM`, `Voice Send`), `150 ms` debounced async tracing, expandable per-stage diffs and timing readouts, Bangla-numeral & mock search-field preview toggles, Copy output, and 1-tap **Fix & Learn** that immediately re-runs the trace on save.
- **Personalized Strip 2.0 & Tabbed Strip Manager (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `RamblerStripMacroResolver`, `RamblerStripManagerDialog`, `RamblerBackupManager`):** Extended native Gboard suggestion-strip learning and ranking beyond `@mentions`, `/commands`, emails, and digits with **`#hashtags`** (ASCII & Bengali), custom **`/snippets`** (trigger → expansion up to `512` chars with `{{date}}`, `{{time}}`, `{{now}}`, `{{bdate}}` placeholders and compact chip previews), live built-in dynamic macros (**`/date`**, **`/time`**, **`/now`**, **`/bdate`** evaluated at commit time), entry **pinning** (up to `50` pins ranked first across `250` stored entries), and a searchable tabbed **Strip Manager** (`All | Pinned | @ | # | / | Mail/Num`) with inline snippet creation and single-tap/multi-select delete — strictly fail-closed in password/PIN/OTP/incognito/Direct-Boot-locked sessions with full JSON backup parity.
- **Fix & Learn 2.0 & Dictation Insights 2.0 (`RamblerFixAndLearnDialog`, `RamblerLearnedFixes`, `RamblerDictationStats`, `RamblerStatsCardView`):** Defaulted Fix & Learn plain-text Find & Replace rules to safe whole-word boundaries (`wholeWord = true`) with Bengali combining-mark boundary safety; added 7-day rolling daily word sparkline bars, Pure Bangla / Mixed / English mode word splits, and customizable typing WPM baseline presets (`30–60 WPM`) in the private on-device Dictation Insights card.

### Calculator 2.0 (`extensions/calculator/`)
- **Sensitive-editor guard, `%` / `^`, Bengali digits & AMOLED pill (`GboardCalculatorSafety`, `GboardCalculatorEngine`, `GboardCalculatorSuggestion`, `GboardCalculatorSuggestionView`, `GboardCalculatorRuntime`, `GboardCalculatorLifecycleRuntime`, `GboardCalculatorText`):** Added fail-closed `isSensitiveEditor` protection blocking calculator suggestions in password, visible-password, web-password, number-password, incognito (`IME_FLAG_NO_PERSONALIZED_LEARNING`), and null-`EditorInfo` fields; added percentage (`%`, `％`), bounded exponentiation (`^`, `MAX_POWER_EXPONENT = 1000`, `MAX_RESULT_EXPONENT = 3000`), digit-grouping commas, Bengali numeral (`০-৯`) expression parsing with matching Bengali digit output, Direct-Boot-safe pure-black `#000000` AMOLED suggestion pill theming, and localized Bengali labels.

### Direct Boot CE Safety, Waveform/Clipboard Hardening, Cleanup & Morphe/CI Hardening
- **Direct Boot CE-only privacy boundary (`RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull`, `RamblerTextPipeline`, `RamblerBackupManager`, `RamblerAtMentionStore`, `RamblerSwiftKeyShortcutsStore`, `RamblerContactsRuntime`):** Restricted PII-bearing stores (dictation history, learned fixes, Strip 2.0 entries, SwiftKey shortcuts, and backup export/import) strictly to credential-encrypted (CE) storage so nothing leaks to unencrypted device-protected (DE) storage while locked in Direct Boot.
- **60fps Waveform, Clipboard & Runtime hardening (`RamblerWaveformRuntime`, `RamblerLegacyWaveformDrawable`, `RamblerLegacyWaveformRuntime`, `RamblerClipboardReorderRuntime`, `RamblerAutoUpdater`, `RamblerSpacebarTrigger`, `RamblerDictationHaptics`):** Hardened 60fps frame pacing, `reduceMotion` redraw pausing & `30 s` idle stop on Android 10–12 legacy waveforms, optimistic-drag rollback consistency in clipboard reordering, and Direct-Boot / lifecycle guards across extension runtimes.
- **Morphe bytecode & CI hardening (`NlMorpheGboardPatches.kt`, `RamblerBanglaPatches.kt`, `RamblerDynamicResolver.kt`, `RamblerSharedPatches.kt`, `.github/workflows/ci.yml`, `.github/workflows/android-smoke.yml`, `.github/workflows/private-test-build.yml`, `scripts/verify_apk.sh`):** Added `resolveItemTouchCallbackBaseMethods` (separating concrete `onSelectedChanged` from abstract `onSwiped`) and stock `onSelectedChanged`/`clearView` wrapping; tightened AMOLED idempotency checks to match `isAmoledDarkKeyboardEnabled`; added wide-register clobber checks, register-aliasing checks, and immediate `move-result-object` verification in `RamblerBanglaPatches.kt`; added `invoke-*-range` support and register invalidation in `RamblerDynamicResolver.kt`; added `findLeadingInvokeInsertIndex` (never splitting `invoke` from `move-result*`), AccessPoint constructor wrapping preserving `p1`, and a bit-preserving `NO_IME_PICKER` (`-0x10000000001L`) mask in `RamblerSharedPatches.kt`; added `--tests "dev.jason.gboardpatches.extension.settings.*"` to CI `morphe-patches`; enforced HTTPS-only `--proto =https --proto-redir =https` in smoke workflow downloads; and removed dead legacy directories (`scripts/neural/`, `morphe-patch/`, `integration/`).

## [37.1.0] - 2026-12-05

**Production-grade Bangla & Mixed dictation accuracy, `RBLM v2` skip-bigram Context LM + Bangladeshi colloquial verbal lexicon, native `/command` strip suggestions alongside `@mentions`, and deep Android runtime, Morphe bytecode & CI hardening.**

### Bengali Corpus & Statistical Context LM (`RBLM v2`)
- **Bangladeshi colloquial verbal lexicon (`150,230` words — `scripts/build_bangla_lexicon.py`, `GboardRamblerBanglaLexicon`, `GboardRamblerBanglaLexiconData`):** Expanded the offline authoritative Bengali lexicon from `144,346` to `150,230` valid words (`89,851` stems + `60,379` productive nominal & Bangladeshi colloquial verbal inflections covering everyday forms like `ঘুমাইতে`, `খাইতেছে`, `পারতেছে`, `নিতেছি`, `হইতেছি`, `খাইলাম`, `পাঠাইছি`, `বানাইতেছি`, plus `29,724` spoken frequency entries), and added `modernOrthoPenalty` tie-breaking in L1 index backfill so modern spelling wins over archaic `ণ`/`ষ` alphabetical bias.
- **`RBLM v2` Skip-Bigram Context LM & 63 BanglaBERT-Calibrated Homophone Groups (`scripts/build_bangla_context_lm.py`, `GboardRamblerBanglaLM`, `GboardRamblerBanglaLMData`):** Trained on `16.68M` blended tokens across Leipzig Wikipedia (`ben_wikipedia_2021_300K`), OPUS OpenSubtitles (`v2018` + `v2024`), and clean Bangladeshi spoken transcripts (`OpenSLR-53`, CC-BY-SA 4.0) to compile `32,768` lexicon-validated words, `160,000` bigrams, and `64,000` distance-2 skip-bigrams (`725 KB` gzip, pure Java, zero native `.so` bloat) with flat `BACKOFF_FLOOR_LOG_P` skip-miss backoff. Calibrated symmetric acoustic `CONFUSABLE_GROUPS` offline against `csebuetnlp/banglabert` to **`63` zero-FP homophone groups** and added guarded clause-level 2-best Viterbi disambiguation for joint adjacent confusable pairs.
- **CMUdict-consonant-verified loanwords & Banglish consistency (`scripts/build_bangla_loan_and_phonetic.py`, `GboardRamblerLoanSpell`, `GboardRamblerLoanTableData`, `GboardRamblerBanglishData`):** Compiled `20,607` CMUdict-consonant-verified English→Bangla loanwords and `25,074` Shift-free Banglish entries with verbal-person consistency and `NATIVE_BN_HOMOGRAPHS` collision protection.

### Mixed-Mode (`abc → বাংলা`), English G2P & Orthography Hardening
- **English-heavy Mixed clauses, ALL-CAPS acronyms & protected spans (`GboardRamblerSentenceLang`, `GboardRamblerScriptFix`):** Hardened Mixed-mode (`abc → বাংলা`) classification so English-heavy Bangla clauses (`Ami new dark mode update test korbo`, `Amar phone er battery low`, `New dark mode feature ta test korte hobe`, `Meeting er pore ami jabo`) and clause-initial Bangla possessives (`Or nam ki?`) convert Bangla tokens accurately while keeping pure English clauses, ALL-CAPS acronyms (`OTA`, `DAO`, `AMI`, `JAR`, `TAR`, `API`, `SDK`, `ETA`, `ER`), TLD-verified URLs (without freezing `ami jabo.Tumi asho`), emails, handles, hashtags, `am`/`pm` times, and alphanumeric codes (`V37.1.0`, `500mg`, `mp3`, `1st`) untouched; added `FORCE_BANGLA` / `T_BN_GRAM` shielding against broad English web-word leaks, numbered-list dot preservation (`১. প্রথম`), English contraction & curly-apostrophe handling (`wouldn't`, `shouldn't`, `we're`, `they're`, `let's`, `Google's`), and hyphenated `-i`/`-o` enclitics (`update-ই`, `feature-ও`) alongside protected English hyphen compounds (`face-to-face`, `end-to-end`, `up-to-date`).
- **Derivational English G2P, morphophonemic recovery & pipeline hardening (`GboardRamblerEnglishG2P`, `GboardRamblerPhoneticDecoder`, `GboardRamblerBanglaNormalizer`, `RamblerTextPipeline`):** Upgraded English G2P vowel/derivational suffix rules (`-able`, `-ible`, `-ment`, `-ness`, `-less`, `-wise`, `-ware`, silent plural `-es` + `C-les`, long VCe, short/long `w/qu+i`, `-que`, `-gn`, `-ed`), added morphophonemic suffix recovery (`মিটিংয়ের`, `বিদ্যুতের`, `ভবিষ্যতের`, `ভালোর`) and `ৃ` beam decoding (`krishti → কৃষ্টি`), and added Direct-Boot unlock checks, paren-depth `hasUnsafeRegexQuantifier` + 200k-step `BoundedCharSequence` ReDoS protection (`MAX_REGEX_PATTERN_LEN = 256`, `MAX_REGEX_INPUT_LEN = 8192`), and single-flight async pending dictionary flushing in `RamblerTextPipeline`.

### Native `/Command` Strip Suggestions & Android Runtime Reliability
- **Native `/commands` slash-command suggestions (`RamblerAtMentionStore`, `RamblerAtMentionStripRuntime`, `RamblerEnhancementsActivity`, `RamblerBackupManager`):** Extended the on-device personalized suggestion strip alongside `@mentions`, emails, and digit/phone IDs to auto-learn and suggest standalone `/command` tokens (`/[A-Za-z0-9][A-Za-z0-9_.-]{0,63}`, such as `/help`, `/plan`, `/review`, `/test`, `/compact`) at start-of-text or after whitespace — isolating `/` filtering from `@` and digit suggestions, strictly rejecting URLs (`https://...`), mid-word slashes (`foo/bar`, `2026/12/05`), multi-segment paths, `//comment`, `/.env`, and password/PIN/OTP/incognito fields, adding a dedicated **Personalized strip (@mentions, /commands, emails & numbers)** section in Settings with manual add/remove, reading live `latestSelectionStart` on refresh, and preserving `/` entries across JSON backup/restore.
- **Atomic two-phase clipboard image reorder (`RamblerClipboardReorderRuntime`):** Replaced in-place image timestamp rewrites during 4-direction clipboard drag-reorder with a ref-counted, atomic two-phase non-colliding temporary-timestamp swap and rollback fallback below the section minimum (never pinning clips into the future on partial failure).
- **SwiftKey Mode, Updater, Backup, Settings UX & Waveform hardening (`RamblerSwiftKeyStripCase`, `GboardSwiftKeyRuntime`, `RamblerSwiftKeyShortcutsStore`, `RamblerAutoUpdater`, `RamblerBackupManager`, `RamblerEnhancementsActivity`, `RamblerEnhancementsSettings`, `RamblerWaveformRuntime`):** Synchronized SwiftKey suggestion-strip Shift casing across keyboard sessions (`onKeyboardSessionReset`) with a `pushingCaseModeToStrip` re-entrancy guard and zero blank-strip recomputes on return to lowercase; added Direct-Boot storage safety, `5 MB` fail-closed `importJson` size cap, and SwiftKey backup parity (`PREF_KEY_SWIFTKEY_*`); enforced single-flight download locking, clock-rollback-safe auto-check, and cancellable `SHA256SUMS.txt` + APK connections in `RamblerAutoUpdater`; added in-app section back-stack navigation (`onBackPressed` + API 33+ `OnBackInvokedCallback`), a static leak-free `InstallResultReceiver`, and a Hub update-available banner in `RamblerEnhancementsActivity`; hardened obfuscated `SharedPreferences` listener registration; and prevented exit-fade flash on collapsing frames in `RamblerWaveformRuntime`.
- **Morphe bytecode & CI verification hardening (`RamblerSharedPatches.kt`, `RamblerEnhancementsPatches.kt`, `RamblerDynamicResolver.kt`, `private-test-build.yml`, `android-smoke.yml`):** Added fail-closed register-bound guards (`3..16` draw, `4..16` requestCandidates, `>=3` handleEvent, `invoke-static/range` for `>15` registers and `installNativeTextCandidatesUpdatedHook`), non-static method disambiguation, `nullglob` workflow safety, and strict `RamblerEnhancementsActivity` + ART `VerifyError` / `Verifier rejected class` emulator smoke gates.

### Production Dictation Benchmark & Verification
- **953-case deterministic production benchmark (`tests/dictation/production_benchmark_v37.jsonl`, `scripts/score_production_benchmark.py`, `RamblerProductionBenchmarkV37Test.java`):** Added `600` curated non-duplicate dictation cases across `12` categories (Pure Bangla, Mixed, English passthrough, protected spans, numerals/lists, BD colloquial verbs, Context LM homophones positive + negative traps, contractions, loanwords/G2P, morphophonemics, NFC/well-formedness/idempotency, and real-device regressions) paired with all `353` locked `bangla_eval.jsonl` lines (`275` `bn` + `78` `mixed`) under `12` hard production gates.
- **Verification status:** `953/953` benchmark PASS (`12/12` gates, `0.00%` FP on all `275` gold `bn` lines, `953/953` NFC / well-formed / idempotent, `mean 0.27 ms` / `p95 0.72 ms` / `max 2.16 ms`), `126/126` `:extensions:rambler-enhancements:testDebugUnitTest` (`162/162` combined Rambler + SwiftKey JUnit), `0` Android Lint issues, `13/13` `:extensions:calculator:testDebugUnitTest`, `:patches:verifyGboardCapabilityWiring` + `313/313` `:patches:test`, and `157` stdlib Python unit tests (`0` warnings).

## [37.0.1] - 2026-12-05

**Urgent hotfix removing the Gemma 3 270M offline neural engine (with automatic legacy cache cleanup on upgrade) and delivering real-device Bangla & Mixed dictation accuracy fixes on the deterministic 3-mode orthography engine.**

### Gemma 3 270M Removal & Automatic Storage Cleanup
- **Withdrawn `neural-v1` (`rambler-gemma3-270m.gguf`) & stripped native JNI bloat:** Live on-device A/B testing showed the 270M generative model caused hallucinations, word drops, and Mixed-mode English corruptions compared to the deterministic engine. Removed `RamblerNeuralBanglaEngine`, `RamblerNeuralModelManager`, `RamblerNeuralLibraryLoader`, `librambler_neural_jni.so` (~5 MB APK savings), sharded native payload DEX classes, neural IME lifecycle hooks, and the neural settings UI, and unpublished the `neural-v1` release asset so no user can accidentally download it.
- **Automatic legacy cache cleanup (`RamblerTextPipeline`):** Added a Direct-Boot-safe one-shot background sweep on startup that deletes any leftover `files/rambler-neural/` directory from `v37.0.0`, immediately reclaiming ~248 MB of storage for upgrading users.

### Real-Device Bangla & Mixed (`abc → বাংলা`) Dictation Fixes
- **Pure Bangla (`বাংলা`) verb, loanword & ASR normalizer repairs (`GboardRamblerScriptFix`, `GboardRamblerLoanSpell`, `GboardRamblerBanglaNormalizer`):**
  - Added `"jay" → "যায়"` and `"hay" → "হয়"` to `COLLISION_BANGLA` and added contextual verb+`জে`/`বোঝা যে` → `যায়` repair (fixing `চলে জে`, `খাইতে জে`, `ঘুমাইতে জে`, `বোঝা জে`, `বোঝা যে নাকি` while preserving standalone names like `জে কে রাউলিং` and subordinate clauses like `বোঝা যে কত কঠিন`).
  - Added curated modern tech/dictation loanwords (`gboard → জিবোর্ড`, `colab → কোল্যাব`, `colabe → কোল্যাবে`, `ready → রেডি`, `gemini`, `gemma`, `claude`, `chatgpt`, `openai`, `deepseek`, `pixel`, `python`, `kotlin`, `java`, `docker`, `linux`, `morphe`, `paragraph`, `switching`, `completely`, `phonetically`, `improvement`) and ASR garble repairs (`গবআরদ → জিবোর্ড`, `রাডি → রেডি`, `হায়ি → হয়ে`, `দন্ত মাজ* → দাঁত মাজ*`, `গুগল খুলবে মডেল/কোড/... → গুগল কোল্যাবে ...`).
  - Added systemic `ংএর → ংয়ের` suffix normalization (`টাইপিংএর → টাইপিংয়ের`), standalone `আ` demonstrative/label repair (`আ পার্টটা → এই পার্টটা`, `আ পুরো → এই পুরো`, `আ ১: → এ ১:`, `A 1: → এ ১:`), and native-sentence `অ্যাজ → আজ` disambiguation while preserving English-in-Bangla idioms (`অ্যাজ ওয়েল`, `অ্যাজ ইন`).
- **Mixed (`abc → বাংলা`) clause weighting & short Bangla grammar repairs (`GboardRamblerSentenceLang`):**
  - Counted actual Bengali word runs (`existingBnWords`) instead of a flat single-word bonus so Bengali-heavy Mixed clauses are never misclassified as English.
  - Promoted lowercase `"ar"` (`আর`) anywhere inside a Bangla-containing clause (preserving uppercase `"AR"`), added `"hay"` (`হয়`) to `CONTEXT` and `"saler"`/`"shaler"` (`সালের`) to `BN_CONTENT`, and prevented rare 2-letter English abbreviations (`ar`, `ki`, `na`, `ta`, `ra`, `re`, `se`) from trapping short Bangla words in Latin next to English tokens (`বাংলা ar English → বাংলা আর English`, `long paragraph-এ ki hay. → long paragraph-এ কি হয়।`, `2026 saler update-টা → 2026 সালের update-টা`) while keeping pure English sentences (`Farmers dry hay in summer.`, `AR glasses...`, `Please check my GitHub pull request...`) 100% untouched.

## [37.0.0] - 2026-12-05

**Offline Rambler Neural Bangla Engine (`unsloth/gemma-3-270m-it` via universal `arm64-v8a` 16 KB-aligned `llama.cpp` JNI) with zero-config Wi-Fi auto-download, fail-closed heuristic fallback, and full 3-mode Bangla / Mixed / English voice typing.**

### Offline Neural Bangla Engine (`llama.cpp` JNI + Gemma 3 270M)
- **On-device 3-mode neural spelling & dictation corrector (`RamblerNeuralBanglaEngine`, `rambler_neural_jni.cpp`):** Fine-tuned `unsloth/gemma-3-270m-it` (`imatrix` `Q5_K_M` with `Q8_0` token embeddings, `247.98 MiB`, `20/20` PyTorch BF16 ↔ GGUF parity) supporting exact 3-mode routing — Mode 0 (Pure Bangla + Bengali digits `০-৯`), Mode 1 (Mixed Bangla+English + ASCII digits `0-9`, strictly preserving English words/brands/acronyms), Mode 2 (Pure Bangla + ASCII digits `0-9`), with English (`US`) and Unset layouts completely bypassed.
- **Universal `arm64-v8a` JNI build & tokenization parity (`librambler_neural_jni.so`, `rambler_neural_jni.cpp`):** Compiled with Android NDK r27c strictly targeting baseline `-march=armv8-a` (`-DGGML_CPU_ALL_VARIANTS=OFF -DGGML_NATIVE=OFF -DGGML_LLAMAFILE=OFF`, `-DANDROID_STL=c++_static`, `-Wl,-z,max-page-size=16384`; `NEEDED` strictly `liblog.so`/`libm.so`/`libdl.so`/`libc.so`, `0x4000` LOAD alignment, exact 4 JNI exports). Fixed SentencePiece leading-space tokenization parity across prompt-injection-isolated 3-segment tokenization (`28/28` token-ID parity) and added Mode-0/2 Bengali-only vocab logit-bias guard to prevent out-of-script hallucinations in Pure Bangla modes.
- **Zero-config Wi-Fi auto-download & fail-closed safety (`RamblerNeuralModelManager`, `RamblerNeuralLibraryLoader`, `RamblerTextPipeline`):** Automatically downloads, HTTP-Range-resumes, GGUF-magic-checks, and SHA-256-verifies `rambler-gemma3-270m.gguf` from GitHub Release `neural-v1` over Wi-Fi (`MODEL_EXPECTED_SHA256 = caddd4f8...`) with zero API keys, strict HTTPS host allowlisting, Direct Boot safety, sentinel masking (`__P0__`..`__P2__`) for URLs/emails/`@handles`/`#hashtags`/emoji, timeout cancellation, and instant fail-closed fallback to `GboardRamblerScriptFix.processVoice()`.
- **1,516-item holdout benchmarks (`rambler-gemma3-270m.gguf`, `Q5_K_M` + `Q8_0` emb, `leakage=0`):** `eval_user_real` `96.00%` exact (`24/25`, CER `0.082%` from `28.28%`, EN `100%`, sentinels `100%`), `eval_bn_clean` `99.27%` (`273/275`, CER `0.022%`), `eval_bn_noisy` CER `2.436%` (from `36.221%`), `eval_mixed_clean` `100.00%` (`78/78`, EN `100%`), `eval_mixed_noisy` WER `4.430%` (from `41.614%`, EN `99.21%`), `eval_pure_english` `99.50%` (`199/200`, CER `0.013%`, EN `99.87%`), `eval_fp_traps` `100.00%` (`85/85`), and `eval_openslr_whisper` WER `47.17%` (down from `54.84%`, CER `16.97%` vs source `16.34%`).

### Training, parity fixes & third-party licensing
- **HF→GGUF conversion & training scripts (`scripts/neural/`):** Fixed `transformers 5.24.0` tokenizer/config serialization bug by unconditionally restoring base `unsloth/gemma-3-270m-it` config/tokenizer files and exporting via `--outtype f32` (eliminating `user\n` prefixes and Gemma-3 FP16 overflow), added chunked checkpointed masked LM loss for 24 GB BF16 GPUs, and added full PyTorch BF16 holdout evaluator (`eval_pytorch_holdout.py`) and parity diagnostic (`diagnose_gguf_parity.py`).
- **Licensing notices (`THIRD-PARTY-NOTICES.md`, `ATTRIBUTION.md`, `docs/LICENSING-AUDIT.md`):** Added `llama.cpp` (MIT), `Gemma 3 270M` (Gemma Terms of Use), and `OpenSLR-53` (CC-BY-SA-4.0).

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
