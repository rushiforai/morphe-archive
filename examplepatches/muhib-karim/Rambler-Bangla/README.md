<p align="center"><img src="docs/banner.svg" alt="Rambler Bangla v38.0.1: YouTube &amp; Spoken BD ML Engine (RBLM v4 + RBLR v1 + RBCS v2/RBPN v2), Zero-Jank Startup, Row Swipe Undo &amp; Redo &amp; 62-patch Morphe suite for Gboard 18.5.4" width="100%"></p>

<h3 align="center">Dictate in Bangla. Get Bangla. Zero-hallucination 3-mode Bangla &amp; Mixed voice engine trained on 499k Bangladeshi YouTube &amp; dialect lines + RBLR v1 + Row Swipe Undo + 62 Morphe patches for Gboard 18.5.4.</h3>

<p align="center">
  Speak Bangla, English, or both in one sentence — and get accurate Bengali Unicode instantly on-device (&lt;5 ms) with <b>zero API keys</b>, <b>zero extra model downloads</b>, and <b>zero LLM hallucinations</b>. Powered by a <b>150,887-word Bangladeshi spoken lexicon</b>, <b>RBLM v4 Context LM</b> (trained across 14.68M tokens including 499,308 real BD YouTube/dialect/code-mixed lines: 160k bigrams + 64k skip-bigrams + <b>112.6k trigrams</b> + <b>1,808 compound merges</b> + <b>16 BanglaBERT-calibrated zero-FP confusables</b>), <b>RBLR v1 Loanword Repair</b> (<b>1,564 zero-FP pairs</b>), Pure-Java <b>Code-Switch Viterbi CRF (RBCS v2)</b>, <b>4-State Auto-Punctuation CRF (RBPN v2)</b>, optional <b>Post-Commit AI Cleanup / Direct BD Audio ASR</b> (OFF by default, CE-only keys), <b>Row Swipe Undo &amp; Redo</b>, <b>Rambler Voice Toolbar</b>, <b>Bangla ITN &amp; Spoken Edit Commands</b>, <b>Live Dictation Playground</b>, <b>Personalized Strip 2.0</b>, <b>Calculator 2.0</b>, and a clean 62-patch <b>Morphe 2.1</b> suite for Gboard 18.5.4.
</p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/github/v/release/muhib-karim/Rambler-Bangla?style=for-the-badge&color=F6B13E&labelColor=071222" alt="Latest release"></a>
  <a href="https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard"><img src="https://img.shields.io/badge/Morphe-Add%20Patch%20Source-4285F4?style=for-the-badge&logo=android&logoColor=white" alt="Add Source to Morphe"></a>
  <a href="https://muhib-karim.github.io/Rambler-Bangla/"><img src="https://img.shields.io/badge/Website-GitHub%20Pages-2D6FA3?style=for-the-badge" alt="Project Website"></a>
</p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml/badge.svg" alt="Static test suite"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/muhib-karim/Rambler-Bangla" alt="Licence: GPL-3.0"></a>
  <img src="https://img.shields.io/badge/Bangla%20Engine-RBLM%20v4%20%2B%20RBLR%20v1-8BE3A8?labelColor=071222" alt="RBLM v4 + RBLR v1 + RBCS v2 + RBPN v2">
  <img src="https://img.shields.io/badge/Gboard-18.5.4%20arm64--v8a-0B1F3B" alt="Targets Gboard 18.5.4">
  <img src="https://img.shields.io/badge/Morphe%20Patches-62%20Included-F6B13E" alt="62 Morphe patches">
</p>

<p align="center">
  <a href="#install"><b>Install</b></a> ·
  <a href="#3-keyboard-bangla-dictation"><b>3-Keyboard Setup</b></a> ·
  <a href="#features"><b>Features</b></a> ·
  <a href="#where-settings-live"><b>Settings Map</b></a> ·
  <a href="#how-it-works"><b>Architecture</b></a> ·
  <a href="#faq"><b>FAQ</b></a> ·
  <a href="#credits-and-licence"><b>Credits</b></a>
</p>

---

## Live Dictation Examples (`v38.0.1`)

Verified on-device deterministic outputs (under 5 ms, zero extra model downloads, zero word drops):

| Active Keyboard / Mode | Raw Voice / ASR Input | Rambler Bangla Output |
| --- | --- | --- |
| **`বাংলা` (Pure Bangla · RBLM v3 & Verb Repair)** | `সে সকালে চলে জে, দুপুরে ঘুমাইতে জে আর রাতে খাইতে জে।` | `সে সকালে চলে যায়, দুপুরে ঘুমাইতে যায় আর রাতে খাইতে যায়।` |
| **`বাংলা` (Pure Bangla · Spoken Bangla ITN)** | `সাড়ে পাঁচটায় পাঁচশো টাকা দিয়ে ভিডিও টা এক সাথে দেখব` | `৫:৩০টায় ৫০০ টাকা দিয়ে ভিডিওটা একসাথে দেখব।` |
| **`বাংলা` (Pure Bangla · Auto-Punctuation CRF)** | `তুমি কি আজকে অফিসে যাবে` | `তুমি কি আজকে অফিসে যাবে?` |
| **`abc → বাংলা` (Mixed · Code-Switch Viterbi CRF)** | `Ami ekta black hat dekhi ar amar hate time nai` | `আমি একটা black hat দেখি আর আমার হাতে time নাই।` |
| **`abc → বাংলা` (Mixed · Tech, Acronyms & Enclitics)** | `আমার laptop-a Google Colab আর OTA update-টা 2026 saler test করবো।` | `আমার laptop-এ Google Colab আর OTA update-টা 2026 সালের test করবো।` |
| **`English (US)` (Bypass)** | `ami bhalo achi` | `ami bhalo achi` *(untouched)* |

---

## Install

Both options install **Rambler Bangla** side-by-side alongside stock Gboard (`com.aidev2024.ramblerbangla`) with its own `র` icon:

- **Option A — Official Release APK (Fastest):** Download `RamblerBangla-v38.0.1-gboard-18.5.4-arm64-v8a.apk` from the **[Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest)** and install it. Signed consistently by the maintainer certificate (`679cfdec...`) so **Settings → About → App updates** can download, `SHA256SUMS.txt`-verify, and install future updates in 1 tap.
- **Option B — Self-Patch with Morphe:** Install [Morphe Manager](https://morphe.software), tap **[Add Patch Source to Morphe](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard)** (or paste `https://raw.githubusercontent.com/muhib-karim/Rambler-Bangla/main/patches-bundle.json`), pick official Gboard `18.5.4.993608717-release-arm64-v8a`, choose your patches, and tap **Patch**. *(Or patch on desktop with `morphe-cli` using `patches-38.0.1.mpp` from Releases.)*

> **Upgrading from `v37.0.0`:** `v37.0.1+` (including `v38.0.1`) automatically deletes any leftover `rambler-neural/` cache directory on startup, freeing ~248 MB immediately with zero manual steps.

---

## 3-Keyboard Bangla Dictation

1. Enable **Rambler Bangla** in Android **System → Languages & input**.
2. Open **Rambler Bangla → Settings → Languages → Add keyboard** and keep only these **3 keyboards** (`Bangla (Latin)` is not needed):
   - **`English (US)`** → `QWERTY`
   - **`বাংলা (বাংলাদেশ)`** → `বাংলা`
   - **`বাংলা (বাংলাদেশ)`** → `abc → বাংলা`
3. Open **Rambler Bangla → Settings → Voice typing** and turn on **Rambler+**.

| Active Keyboard | Mode | What You Speak → What You Get |
| --- | --- | --- |
| **`English (US)`** | **English / Phonetic Latin Bypass** | Completely bypassed. Stays strictly in English / phonetic Latin even if you speak Bangla (`ami bhalo achi`). |
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **Mode 0 (`০-৯`) / Mode 2 (`0-9`) Pure Bangla** | Instant (`<5 ms`), zero-hallucination Bengali Unicode (`আমি ভালো আছি।`), backed by the `150,230`-word Bangladeshi colloquial lexicon, `20,607` CMUdict-verified loanwords, derivational English G2P, **`RBLM v3` Context LM** (`160k` bigrams + `64k` skip-bigrams + `104k` trigrams + `1,663` compound merges + `42` BanglaBERT-calibrated zero-FP confusables), **4-State Auto-Punctuation CRF (`RBPN v1`)**, and **Spoken Bangla ITN**. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **Mode 1 — True Mixed Bangla + English** | Spoken Bangla words & clauses come out in **বাংলা** while English words, brands, ALL-CAPS acronyms (`OTA`, `API`, `SDK`), URLs, emails & ASCII digits stay in **English** inside the **same sentence**, disambiguated by the Pure-Java **Code-Switch Viterbi CRF (`RBCS v1`)**. |

---

## Features

<p align="center">
  <img src="docs/feature-showcase.svg" alt="Rambler Bangla v38.0.1 feature overview poster" width="100%" />
</p>

| Feature | What It Gives You Every Day |
| --- | --- |
| **YouTube & Spoken BD ML Engine (`v38.0.0`)** | Retrains all 5 pure-Java on-device ML models on **499,308 real Bangladeshi YouTube, 10-dialect & code-mixed lines**: `150,887`-word BD lexicon, **`RBLM v4`** (`112,603` trigrams, `1,808` merges, `16` BanglaBERT edges), **`RBCS v2`** (`99.88%` dev acc), **`RBPN v2`**, and always-on **`RBLR v1`** (`1,564` zero-FP loanword repair pairs fixing `অ্যাকুরাতে → অ্যাকিউরেট`, `পদকুস্ত → পডকাস্ট`, `কনভেরসেতিওন → কনভারসেশন`), plus derivational English G2P, morphophonemic hyphen joining (`YouTube-এর → ইউটিউবের`), and opt-in **AI Cleanup (Tier 3B)** & **Direct BD Audio ASR (Tier 4)** with CE-only API keys (OFF by default). |
| **Row Swipe Undo & Redo (`v37.4.0`)** | Swipe left or right anywhere across the **2nd & 3rd keyboard rows** (`A–L` / `Z–M` or Bangla equivalents) without aiming at Backspace — choose **Undo / Redo (Gboard native)** (drives Gboard's built-in `UndoExtension` with Android `InputConnection` context-menu fallback in editors that support it) or **Delete word / Restore (Flexboard)** (Bengali Unicode & ZWJ emoji-safe word deletion + bounded session-scoped restore stack, strictly password/incognito-private). Opt-in toggle (OFF by default), live with zero restart, and configurable for **2nd & 3rd**, **2nd only**, or **3rd only** under **Settings → Patches → Keyboard → Typing Tools & Gestures**. |
| **Native Voice Toolbar (Horizontal & Vertical) & Classic Grid (`v37.3.1`)** | **`Rambler Voice Toolbar`** unlocks Gboard's built-in horizontal & vertical collapsed **Voice Toolbar** right in the quick menu (draggable onto the top strip), fixes **Rambler+** dictation inside both horizontal & vertical Voice Toolbars (`VoiceKeyboardFacilitator` `VOICE -> RAMBLER` guard — zero flicker), offers **Auto-collapse on mic tap** and **Direct-to-Voice Toolbar** toggles, and makes the clean **Classic All-in-One Grid** default (zero `"Hold and drag to customize"` banner, toggleable anytime). |
| **3-Mode Bangla Engine + Colab-Trained On-Device ML (`v37.2.0`)** | 100% offline, `<5 ms` pure-Java pipeline combining the **`150,230`-word Bangladeshi lexicon**, **`RBLM v3` Context LM** (`32,768` vocab, `160k` bigrams, `64k` skip-bigrams, `104,003` trigrams, `1,663` compound merges, `42` BanglaBERT-calibrated zero-FP confusables + `63` homophone groups with 2-best Viterbi), **Code-Switch Viterbi CRF (`RBCS v1`, `8.7 KB` gz)**, **4-State Auto-Punctuation CRF (`RBPN v1`, `34.3 KB` gz)**, **Spoken Bangla ITN** (clock times, taka currency, phone/OTP digits), and **Spoken Edit Commands** (`new line` / `নতুন লাইন`, `new paragraph` / `নতুন প্যারাগ্রাফ`, `delete last word` / `শেষ শব্দ মুছো`). |
| **Live Dictation Playground & Fix & Learn 2.0** | Interactive sandbox under **Rambler Bangla & Voice → Live Dictation Playground** with 4 quick-test samples, Pure Bangla / Mixed / English mode switcher, `150 ms` debounced stage-by-stage diffs & timings, and 1-tap **Fix & Learn 2.0** (whole-word boundaries by default) alongside opt-in **Auto-Learn From Fixes** and ReDoS-guarded Find & Replace. |
| **Personalized Strip 2.0 & Tabbed Strip Manager** | Auto-learns and suggests `@mentions`, **`#hashtags`** (ASCII & Bengali), `/commands`, custom **`/snippets`** (with `{{date}}`/`{{time}}`/`{{now}}`/`{{bdate}}` placeholders), live built-in dynamic macros (**`/date`**, **`/time`**, **`/now`**, **`/bdate`**), emails, and digit IDs right on Gboard's native strip — with **pinning** (up to `50` pins) and a searchable tabbed **Strip Manager** (`All | Pinned | @ | # | / | Mail/Num`), strictly off in password/PIN/OTP/incognito fields. |
| **Calculator 2.0** | Inline arithmetic directly on the keyboard strip supporting `+ − × ÷`, **`%` percentages**, **`^` exponentiation**, digit-grouping commas, **Bengali numeral (`০-৯`)** input & output, **AMOLED `#000000` pill theming**, and fail-closed **password/PIN/incognito editor isolation**. |
| **Dictation Insights 2.0, Hex Waveforms & Dictation Haptics** | Private on-device **7-day rolling word sparklines**, Bangla/Mixed/English mode splits, customizable typing WPM baseline (`30–60 WPM`), 60fps-paced Hex Dot Scope & Android Wave across Android 10–16 (`reduceMotion`-aware), and optional start/stop haptics. |
| **SwiftKey Mode, Atomic Drag Clipboard & Zero-Overlap Settings** | Opt-in SwiftKey tools (all off by default, including **Typed Text Shortcuts**), atomic two-phase 4-direction drag-to-reorder clipboard, quick-paste chip, Web Clipboard + LAN FTP, OCR, AI Writing Tools, Custom Themes, Frosted Glass, AMOLED Dark (under **Appearance & Theme**), Hide launcher icon (under **System & Preferences**), and a 1-tap **Rambler Bangla & Voice** launcher under **Voice & Smart Input**. |
| **Direct Boot CE Safety, Backup & SHA-256 Auto-Updater** | Credential-encrypted (CE) isolation for PII stores before unlock, `5 MB`-capped JSON/ZIP backup & restore (covering Strip 2.0 pins/`/snippets`, ITN, Auto-Punctuation, Spoken Commands, rules, shortcuts & dictionary), and single-flight cancellable 1-tap `SHA256SUMS.txt`-verified updates under **Settings → About → App updates**. |

<details>
<summary><b>Browse all 62 included Morphe patches (Gboard 18.5.4)</b></summary>

- **Rambler Bangla (6 patches):** `At-Mention & Email Strip Suggestions`, `Clipboard Drag-to-Reorder`, `Rambler Bangla Lite Script Policy`, `Rambler Bangla Phonetic & Multilingual Engine`, `Rambler Voice Toolbar`, `Row Swipe Undo & Redo`
- **Dutch App Patches / `nl-morphe-patches` Ports (3 patches):** `AMOLED Dark Keyboard`, `Hidden Flags Override`, `Rambler Toolbar & Revert Extras`
- **Rambler Enhancements (7 patches):** `Rambler App Context`, `Rambler Contact Names`, `Rambler Cursor-Aware Editing`, `Rambler Custom Instructions`, `Rambler Personal Dictionary`, `Rambler Productivity Tools`, `Rambler Waveform Animation`
- **Gboard Patches / GboardWu (46 patches):** `AI Writing Tools`, `Access Points menu style`, `Add Gboard Signature Bypass`, `Advanced Voice Typing`, `Backup & Restore`, `Change emoji size`, `Clipboard Custom Character Limit`, `Clipboard Enhancements`, `Close Proactive Suggestions`, `Custom Symbols`, `Custom Theme`, `Developer options`, `Dictionaries & Predictions`, `Emojis, stickers & GIFs Tab Order`, `Enable Inline Autofill Suggestions`, `Enable OCR / Scan Text`, `Enable accessibility layout`, `Enable cursor trackpad mode`, `Enable split keyboard`, `English QWERTY Up-Flick Uppercase`, `FTP Server`, `Floating Web Search`, `Frosted Glass`, `G Logo on Spacebar`, `Grammar Checker`, `Incognito Mode Toggle`, `Inline Suggestions`, `Key Shape Selection`, `Keypress Vibration Intensity Control`, `Latin Globe Key Ignore Interval`, `Long-Press Editing Shortcuts`, `Package Rename` (`com.aidev2024.ramblerbangla`), `Quick Insert`, `Rounded Keyboard Panel`, `Settings Homepage Override`, `Shift + Backspace Forward Delete`, `Simple Calculator`, `Swipe Down to Dismiss Keyboard`, `Swipeable Custom Top Row`, `Toolbar Editing Buttons`, `Top Toolbar Item Count`, `Use Bluetooth Microphone`, `Web Clipboard`, `Zhuyin Bottom Row Key Sizes`, `Zhuyin Quick Traditional/Simplified Toggle`, `Zhuyin Slide Input` — see [`patches-list.json`](patches-list.json) for full descriptions and compatibility.

</details>

---

## Where Settings Live

| Settings Menu | What You Configure There |
| --- | --- |
| **Settings → Patches → Keyboard** | **SwiftKey Mode** (all switches OFF by default), **Appearance & Theme** (**AMOLED Dark Keyboard (#000000)** default OFF, Frosted Glass, Custom Theme, Rounded Panel, Spacebar Logo, Emoji Size), **Layout & Toolbar**, **Typing Tools & Gestures** (**Calculator 2.0**, Swipeable Top Row, **Row 2 & 3 Swipe Undo & Redo**, Trackpad, OCR, Shift-Delete, Swipe-Down Dismiss), and **Personalized Strip (`@`, `/`, `#`, Emails)** (master toggle, `#hashtags`, dynamic `/date`/`/time`/`/now`/`/bdate` macros, and **Manage saved entries, pins & `/snippets`**) |
| **Settings → Patches → Voice & Smart Input** | **Rambler Bangla & Voice** (1-tap direct open into the Rambler Enhancements Hub — no duplicate submenu), **AI & Voice Input** (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic), and **Language Models** |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips** (atomic two-phase image swap), **Quick-paste clipboard chip**, Web Clipboard + image sync, and **LAN FTP Server** |
| **Settings → Patches → System & Preferences** | **Settings Style**, **Hide launcher icon**, **Patch UI Language**, **Backup & Restore** (canonical 1-tap full bundle for Patches + Rambler + Gboard data, also imports standalone `.json` files), and **Developer Options** |
| **Settings → Voice typing → Rambler+ → Rambler Enhancements** | **Rambler Bangla (engine & modes)** (script modes, Bengali numerals `০-৯`, **Spoken Bangla ITN**, **Auto-Punctuation** Smart/Dari-only), **Live Dictation Playground**, **Hex Waveforms**, **Instructions & app rules**, **Dictation & reliability** (`250 ms` rotation grace, Auto Parallel Retry, **Max dictation duration**, and **Rambler auto-stop** silence timeout), **Dictation Haptics**, **Voice actions, spoken snippets & ReDoS-guarded replace**, **Voice dictionary + Auto-Learn + Fix & Learn 2.0 + Contact names**, and **Dictation Insights 2.0** (7-day sparklines & history) |
| **Settings → About → App auto-updates** | **Auto-check for updates** toggle and **Check for updates now** (single-flight `SHA256SUMS.txt`-verified 1-tap install with Cancel support; an alert card also appears atop Rambler Enhancements whenever a newer release is available) |

---

## How it works

```mermaid
flowchart LR
    APK[/"Stock Gboard APK<br/>(18.5.4 Morphe · 18.3.1 Legacy)"/] --> G
    PROF[("SHA-256 Fingerprints &amp;<br/>Dynamic Target Bindings")] --> G
    G["1 · Fingerprint guard<br/>hash sweep · method anchors · dataflow trace"]
    G -->|exact match| P["2 · Smali patch<br/>Morphe 2.1 bytecode &amp; resource patches (62)"]
    G -. any miss .-> STOP(["FAIL-CLOSED ABORT · no output written"])
    JAVA["Policy &amp; Orthography Runtime<br/>(150k Lexicon · RBLM v3 · RBCS/RBPN · GboardWu)"] -->|Gradle / d8| R
    P --> R["3 · Policy runtime<br/>conflict-free .rve extensions"]
    R --> V["4 · Verify<br/>apksigner · zipalign · lint · JADX · CI"]
    V --> OUT[/"Signed APK<br/>maintainer key or your key"/]
```

Every patcher path verifies exact SHA-256 fingerprints, method signatures, and register dataflow before touching a single instruction — aborting cleanly with no partial output on any unsupported build. Full technical details live in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Safety: fail-closed by design

- **Exact target or nothing:** Unsupported Gboard builds fail closed with zero partial output.
- **No double patching:** Already-patched targets are rejected cleanly.
- **Hash-only fingerprints:** Profiles store SHA-256 digests and minimal anchors — never proprietary prompt text, APKs, DEX files, or signing keys.
- **Strict password, incognito & Direct Boot CE isolation:** Script conversion, Auto-Punctuation, Auto-Learn, Personalized Strip 2.0 (`@mentions`, `#hashtags`, `/commands`, `/snippets`, macros), Calculator 2.0, typing stats, dictation stats, and local dictation history never run inside password, PIN, OTP, or incognito fields (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` / password variations), and PII-bearing stores stay strictly in credential-encrypted (CE) storage before device unlock.
- **Zero telemetry & strict HTTPS allowlists:** No analytics or text uploads exist. The toggleable single-flight in-app updater talks exclusively to official `github.com/muhib-karim/Rambler-Bangla` release URLs (plus GitHub CDN redirects checked on every hop) and aborts unless SHA-256 matches. Security reports: [`SECURITY.md`](SECURITY.md).

---

## Device-free CI

[`ci.yml`](.github/workflows/ci.yml) runs on every push and pull request; [`tests.yml`](.github/workflows/tests.yml) runs the static fixture suite independently.

| Suite | What It Verifies |
| --- | --- |
| **179 Python unit tests** (`tests/python/`, stdlib only) | Patcher helpers, AXML UTF-16 safety, lexicon/loanword/`RBLM v3` LM table sync, production benchmark schema & 12-gate scorer, release metadata & version parity (`test_release_metadata.py`), README/Pages integrity (`test_docs_homepage.py`), workflow SHA-pinning, and privacy/hygiene guards |
| **Production Dictation Benchmarks** (`V37` `953` + `V38` `2,653` + `V39` `120` = `3,726` cases) | Deterministic benchmarks (`2,300` curated C1–C14 + `353` locked `bangla_eval.jsonl` gold lines in V38, `953`-case V37 baseline, and `120`-case V39 Spoken Bangladeshi / RBLR v1 suite) covering Pure Bangla, Mixed (`RBCS v2`), English passthrough, protected spans, numerals/ITN, Auto-Punctuation (`RBPN v2`), Spoken Edit Commands, BD colloquial verbs, `RBLM v4` trigrams/merges/homophones, `RBLR v1` loanword repair, contractions, loanwords/G2P, morphophonemics, Unicode/NFC/idempotency, and real-device regressions under hard production gates |
| **Static suite, 22 checks** (`tests/run_tests.sh`) | 51 JVM policy assertions, synthetic zero-Google fixture APK build, end-to-end hook verification, fail-closed negative tests (exit 2 with no output), v2 signing, astral-label rename round-trip, and `scripts/verify_apk.sh` |
| **Morphe & Android Extensions** (`./gradlew ...`) | `:patches:verifyGboardCapabilityWiring`, `:patches:test` Dexlib2 contract checks, `:extensions:calculator:testDebugUnitTest` + `lintDebug`, `:extensions:extension:testDebugUnitTest` (`advancedvoice.*`, `rambler.*`, `settings.*`, `swiftkey.*`), `:extensions:rambler-enhancements:testDebugUnitTest` + `lintDebug`, `:patches:buildAndroid`, and `generatePatchesList` |
| **Android 15 KVM Emulator Smoke Test** (`android-smoke.yml`) | Manual workflow verifying `RamblerEnhancementsActivity`, real ART `cmd package compile -m verify -f` + `VerifyError` gates, and live IME startup |

---

## Build from source

Requirements: **JDK 21**, **Android SDK** (`platforms;android-35`, `platforms;android-36`, `build-tools;35.0.0`, `build-tools;36.0.0`), **Python 3.11+**, and GitHub Packages read credentials (`GITHUB_ACTOR` + `GITHUB_TOKEN`) for `app.morphe.patches:2.1.0`.

```bash
git clone https://github.com/muhib-karim/Rambler-Bangla.git
cd Rambler-Bangla

# Fast local checks (stdlib Python + CI guards)
python3 -W default -m unittest discover -s tests/python -v
bash .github/scripts/ci_gate_selftest.sh && bash .github/scripts/url_allowlist_selftest.sh

# Full Morphe bundle & Android extensions build
./gradlew --no-daemon \
  :extensions:extension:syncExtension \
  :extensions:calculator:testDebugUnitTest \
  :extensions:calculator:syncExtension \
  :extensions:rambler-enhancements:testDebugUnitTest \
  :extensions:rambler-enhancements:lintDebug \
  :extensions:rambler-enhancements:syncExtension \
  :patches:verifyGboardCapabilityWiring \
  :patches:test \
  :patches:buildAndroid \
  generatePatchesList
```

Legacy Gboard `18.3.1` standalone smali instructions live in [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md#legacy-gboard-1831-standalone-patcher).

---

## Official releases & source-only repository

This **git repository is strictly source-only** — it contains zero APKs, DEX dumps, `.gguf` weights, or signing keys.

On **GitHub Releases**, each release publishes:
1. `RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk` — maintainer-signed convenience APK (`679cfdec...`) consumed by the SHA-256-verified in-app updater.
2. `patches-<version>.mpp` — for users patching an official Gboard `18.5.4` APK via Morphe Manager or Morphe CLI with their own key.
3. `SHA256SUMS.txt` — cryptographic checksums checked before any in-app update installs.

**Legal notice:** Rambler Bangla is an independent open-source project and is **not affiliated with Google LLC**, Microsoft SwiftKey, or the Morphe project. Gboard is a trademark of Google LLC used solely to identify compatibility. Provided under GNU GPL v3.0 without warranty (see [`LICENSE`](LICENSE) and [`docs/LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md)).

---

## FAQ

**Does Rambler Bangla need any extra model download or API key?**
No. Everything runs 100% locally inside the installed keyboard with zero extra downloads and zero API keys. Upgrading from `v37.0.0` automatically removes any leftover cached Gemma-3 model file (~248 MB) on startup.

**How do I update Rambler Bangla without losing my dictionary or rules?**
Open **Settings → About → App updates** and tap **Check for updates now** (or enable **Auto-check for updates**). Downloads verify against `SHA256SUMS.txt` and update in-place while keeping your settings and learned words. You can also export a JSON/ZIP backup anytime under **Rambler Enhancements → Backup & restore (.json)** or **Patches → System & Preferences → Backup & Restore**.

**Do I need `Bangla (Latin)` enabled for voice typing?**
No. Keeping just **`English (US)`**, **`বাংলা (বাংলাদেশ)` (`বাংলা`)**, and **`বাংলা (বাংলাদেশ)` (`abc → বাংলা`)** covers all three dictation modes cleanly.

**Can I hide the launcher icon or toggle AMOLED Dark black (#000000)?**
Yes — **AMOLED Dark Keyboard (#000000)** (default OFF) lives under **Settings → Patches → Keyboard → Appearance & Theme**, and **Hide launcher icon** lives under **Settings → Patches → System & Preferences**.

**Why does an in-app update take 20–30 seconds after tapping Update?**
Android verifies and optimizes the ~89 MB full keyboard package in the background before switching keyboards back in. Let it finish before opening Settings.

---

## Roadmap

- **Latest Release — [`v38.0.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v38.0.1) (2026-12-07):** **Zero-Jank Startup, Clean Settings & Live Bangla/Mixed Fixes** — replaced 7 simultaneous normal-priority startup preload threads with a single deferred `THREAD_PRIORITY_BACKGROUND` loader skipped completely on English keyboards, defaulted experimental Native Voice Toolbar (Seamless voice typing) OFF with an automatic one-time upgrade migration (also clearing unconfigured Cloud AI Spacebar overrides), decluttered **Optional Cloud AI (API Key)** with plain-English progressive disclosure & hidden unpublished model placeholders, and fixed live dictation slips (`worse, man → ওয়ার্স, ম্যান`, `option toption → অপশন টপশন`, `bujhtasi` in Mixed mode, `load UP → লোড আপ`, `thingy → থিংগি`, `আগের চেয়ে বেতার → বেটার`). Full history: [`CHANGELOG.md`](CHANGELOG.md).
- **Previous — [`v38.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v38.0.0) (2026-12-07):** **YouTube & Spoken Bangladeshi ML Engine** — retrained all 5 pure-Java on-device ML models on `499,308` real Bangladeshi YouTube/dialect/code-mixed lines (`150,887`-word lexicon, `RBLM v4` with `112.6k` trigrams & `1,808` merges, `RBCS v2`, `RBPN v2`, new always-on `RBLR v1` with `1,564` zero-FP loanword repair pairs), decoupled Pure Bangla prompt + derivational English G2P + morphophonemic Latin-Bangla hyphen joining, plus opt-in Post-Commit AI Cleanup and Direct Bangladeshi Audio ASR (`100%` across `3,726` V37/V38/V39 benchmark cases, `0.00% FP`).
- **Previous — [`v37.4.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.4.0) (2026-12-06):** Added **`Row Swipe Undo & Redo`** (62nd Morphe patch) — swipe left or right across the 2nd & 3rd keyboard rows to **Undo / Redo** (via Gboard's native `UndoExtension` with Android `InputConnection` fallback) or **Delete word / Restore** (Flexboard style, Bengali Unicode-safe with per-editor restore stack & password privacy), with opt-in live settings right under **Swipeable Custom Top Row** in **Settings → Patches → Keyboard → Typing Tools & Gestures**.
- **Previous — [`v37.3.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.3.1) (2026-12-06):** Fixed **Rambler+** dictation flickering inside Gboard's built-in horizontal & vertical **Voice Toolbar** (dynamic `VoiceKeyboardFacilitator` bytecode fix permitting `VOICE -> RAMBLER` transitions), retired the experimental custom Voice Orb to focus on Gboard's native Voice Toolbar (`Rambler Voice Toolbar` patch), and kept the clean Classic All-in-One Grid default (zero `"Hold and drag to customize"` banner).
- **Previous — [`v37.3.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.3.0) (2026-12-06):** Unlocked Gboard's native **Collapsed Voice Toolbar** right in the quick menu, made the clean **Classic All-in-One Access Points Grid** default (with the permanent `"Hold and drag to customize"` banner removed and toggleable back anytime), and shipped live Bangla dictation improvements (`right or not` → `রাইট অর নট`, `আকুরাতলি` → `অ্যাকিউরেটলি`).
- **Previous — [`v37.2.3`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.3) (2026-12-06):** Comprehensive end-to-end audit & hardening release fixing Clipboard long-press actions inside Android IME windows, OTA & SAF rotation safety, strict backup/migration validation, privacy/incognito enforcement across Strip/SwiftKey/Calculator/Learned-Fixes, `RBLM v3` & `RBCS v1`/`RBPN v1` Bangla/Mixed dictation precision, Morphe patch-order independence, and 16KB-alignment/CI verification.
- **Previous — [`v37.2.2`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.2) (2026-12-06):** Removed the duplicate **Rambler Enhancements** row from the parent **Voice typing** screen (keeping it strictly inside **Voice typing → Rambler+** plus 1-tap under **Patches → Voice & Smart Input**).
- **Previous — [`v37.2.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.1) (2026-12-06):** Zero-Overlap Settings Cleanup — 1-tap direct launcher in **Patches → Voice & Smart Input**, unified **Backup & Restore** in **Patches → System**, single **App Updates** home in **About** (+ dynamic Hub banner), **Rambler auto-stop** paired beside **Max dictation duration**, and auto-closing Strip Manager trampoline.
- **Previous — [`v37.2.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.0) (2026-12-05):** Clean Settings Reorganization & Colab-trained pure-Java on-device ML release (`RBLM v3` `104,003` trigrams + `1,663` compound merges + `42` BanglaBERT confusables, `RBCS v1` Code-Switch CRF, `RBPN v1` Auto-Punctuation CRF, Spoken Bangla ITN & Edit Commands, Live Dictation Playground, Personalized Strip 2.0, Fix & Learn 2.0, Insights 2.0, Calculator 2.0, Direct Boot CE safety).
- **Previous — [`v37.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0) (2026-12-05):** Production-grade Bangla & Mixed dictation accuracy release (`150,230`-word BD lexicon, `RBLM v2`, `/command` strip suggestions, atomic clipboard reorder, ReDoS guard, single-flight SHA-256 OTA).
- **Next:** Track Gboard `18.8.x` once upstream targets stabilize (`Lwim → Lauco`) and continue expanding real-device Bangladeshi Bangla & Mixed dictation accuracy with zero-hallucination deterministic verification.

---

## Links

| Where | What |
| --- | --- |
| [Website](https://muhib-karim.github.io/Rambler-Bangla/) | Interactive zero-JS project homepage (GitHub Pages) |
| [Morphe Add Source](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard) | One-click Morphe Manager registration |
| [Releases](https://github.com/muhib-karim/Rambler-Bangla/releases) &amp; [`CHANGELOG.md`](CHANGELOG.md) | Signed APKs, `.mpp` bundles, `SHA256SUMS.txt`, and changelog |
| [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) | Setup, 3-keyboard dictation, troubleshooting & legacy 18.3.1 CLI |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Morphe 2.1 extensions, 3-mode orthography pipeline & fail-closed design |
| [`docs/SIDE-BY-SIDE.md`](docs/SIDE-BY-SIDE.md) | Side-by-side package ID (`com.aidev2024.ramblerbangla`) details |
| [`docs/RELEASING.md`](docs/RELEASING.md) &amp; [`docs/LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md) | Release checklist and third-party license compliance |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) &amp; [`SECURITY.md`](SECURITY.md) | Pull request guide, private security reporting & [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) |

---

## Credits and licence

Rambler Bangla integrates, modifies (GNU GPL v3.0 §5a), and credits:

- **[Gboard Patches / GboardWu](https://github.com/jasonwu1994/Gboard-patches)** by `@jasonwu1994` (GPL-3.0, v4.6.0 `ac288df`)
- **[Gboard Rambler Enhancements](https://github.com/abotmaker/gboard-rambler-enhancements)** by `@abotmaker` (GPL-3.0, v1.3.8 `e1e7406`)
- **[`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches)** by `@johninnld` (GPL-3.0, `f5607c15`)
- **[Hex by Anomaly](https://github.com/anomalyco/hex)** (MIT), **[QuickJS-NG](https://github.com/quickjs-ng/quickjs)** (MIT), **[PixelBoard](https://github.com/Akshayykadam/PixelBoard)** (GPL-3.0), **[Morphe](https://morphe.software)** (GPL-3.0 + §7c in [`NOTICE`](NOTICE)), **smali/baksmali** (BSD)
- **Linguistic corpora, dictionaries & offline calibration:** Avro Keyboard (MPL-2.0), CMU Pronouncing Dictionary (BSD, [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt)), AI4Bharat Aksharantar (CC-BY-4.0), OpenBangla Dictionary (GPL-3.0), LibreOffice `bn_BD` (GPL-2.0+/LGPL/MPL), HermitDave FrequencyWords (MIT/CC-BY-SA), OPUS OpenSubtitles (`v2018`/`v2024` EN & BN), Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`, CC-BY-4.0), OpenSLR-53 (Large Bengali ASR Training Data, CC-BY-SA-4.0), and `csebuetnlp/banglabert_generator` (Apache-2.0, offline build-time MLM calibration only; zero weights shipped)

Full notices: [`ATTRIBUTION.md`](ATTRIBUTION.md), [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), and [`LICENSE`](LICENSE). Not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
