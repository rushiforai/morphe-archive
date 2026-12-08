<p align="center"><img src="docs/banner.svg" alt="Rambler Bangla v40.1.0: Movable Floating Voice Toolbar &amp; Shrinkable Circular Rambler+ Orb, GTA 5 Radial Wheel, Animated Perimeter Waveform Border, 68 Morphe 2.6 Patches &amp; RBLM v5/RBLR v2 for Gboard 18.5.4" width="100%"></p>

<h3 align="center">Dictate in Bangla. Get Bangla. Zero-hallucination 3-mode Bangla &amp; Mixed voice engine (RBLM v5 + RBLR v2 + True Viterbi CRFs), movable Floating Voice Toolbar &amp; Shrinkable Circular Orb with animated perimeter waveform border &amp; GTA 5 radial wheel, and 68 Morphe 2.6 patches for Gboard 18.5.4.</h3>

<p align="center">
  Speak Bangla, English, or both in one sentence — and get accurate Bengali Unicode instantly on-device (&lt;1 ms mean) with <b>zero API keys</b>, <b>zero extra model downloads</b>, and <b>zero LLM hallucinations</b>. Powered by a <b>150,887-word Bangladeshi spoken lexicon</b>, <b>RBLM v5 Context LM</b> (160k bigrams + 64k skip-bigrams + <b>112.6k trigrams</b> + <b>1,809 compound merges</b> + <b>116 BanglaBERT-calibrated zero-FP confusables</b>), <b>RBLR v2 Loanword Repair</b> (<b>16,412 zero-FP pairs</b>), Pure-Java <b>Leak-Free Code-Switch Viterbi CRF (RBCS v2)</b>, and <b>True 4-State PyTorch Viterbi Auto-Punctuation CRF (RBPN v2)</b> in <b>14.43 MB flat primitive arrays (57% lower heap RAM)</b> — plus <b>Second Toolbar Row</b>, <b>Snippets &amp; Scripts (QuickJS-NG v0.18.0)</b>, <b>Hide Long-Press Accents</b>, <b>Unlimited Undo &amp; Translate</b>, <b>Inline Spell Checker Chips</b>, <b>Emoji Kitchen Browse</b>, <b>5 Procedural Dictation Sounds</b>, <b>9 New Zero-Alloc Waveforms + 280 ms Commit Sweep</b>, <b>Upgraded Patches UI with Live Status Badges</b>, <b>Row Swipe Undo &amp; Redo</b>, <b>Personalized Strip 2.0</b>, <b>Calculator 2.0</b>, and a clean 68-patch <b>Morphe 2.6</b> suite for Gboard 18.5.4.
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
  <img src="https://img.shields.io/badge/Bangla%20Engine-RBLM%20v5%20%2B%20RBLR%20v2-8BE3A8?labelColor=071222" alt="RBLM v5 + RBLR v2 + RBCS v2 + RBPN v2">
  <img src="https://img.shields.io/badge/Gboard-18.5.4%20arm64--v8a-0B1F3B" alt="Targets Gboard 18.5.4">
  <img src="https://img.shields.io/badge/Morphe%20Patches-68%20Included-F6B13E" alt="68 Morphe patches">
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

## Live Dictation Examples (`v40.1.0`)

Verified on-device deterministic outputs (`<1 ms` mean latency, zero extra model downloads, zero word drops):

| Active Keyboard / Mode | Raw Voice / ASR Input | Rambler Bangla Output |
| --- | --- | --- |
| **`বাংলা` (Pure Bangla · RBLM v5 & Verb Repair)** | `সে সকালে চলে জে, দুপুরে ঘুমাইতে জে আর রাতে খাইতে জে।` | `সে সকালে চলে যায়, দুপুরে ঘুমাইতে যায় আর রাতে খাইতে যায়।` |
| **`বাংলা` (Pure Bangla · Spoken Bangla ITN)** | `সাড়ে পাঁচটায় পাঁচশো টাকা দিয়ে ভিডিও টা এক সাথে দেখব` | `৫:৩০টায় ৫০০ টাকা দিয়ে ভিডিওটা একসাথে দেখব।` |
| **`বাংলা` (Pure Bangla · Auto-Punctuation CRF RBPN v2)** | `তুমি কি আজকে অফিসে যাবে` | `তুমি কি আজকে অফিসে যাবে?` |
| **`abc → বাংলা` (Mixed · Code-Switch Viterbi CRF RBCS v2)** | `Ami ekta black hat dekhi ar amar hate time nai` | `আমি একটা black hat দেখি আর আমার হাতে time নাই।` |
| **`abc → বাংলা` (Mixed · Tech, Acronyms & Enclitics)** | `আমার laptop-a Google Colab আর OTA update-টা 2026 saler test করবো।` | `আমার laptop-এ Google Colab আর OTA update-টা 2026 সালের test করবো।` |
| **`English (US)` (Bypass)** | `ami bhalo achi` | `ami bhalo achi` *(untouched)* |

---

## Install

Both options install **Rambler Bangla** side-by-side alongside stock Gboard (`com.aidev2024.ramblerbangla`) with its own `র` icon:

- **Option A — Official Release APK (Fastest):** Download `RamblerBangla-v40.1.0-gboard-18.5.4-arm64-v8a.apk` from the **[Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest)** and install it. Signed consistently by the maintainer certificate (`679cfdec...`) so **Settings → About → App updates** (or **Patches → System & Preferences → App Updates**) can download, `SHA256SUMS.txt`-verify, and install future updates in 1 tap.
- **Option B — Self-Patch with Morphe:** Install [Morphe Manager](https://morphe.software), tap **[Add Patch Source to Morphe](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard)** (or paste `https://raw.githubusercontent.com/muhib-karim/Rambler-Bangla/main/patches-bundle.json`), pick official Gboard `18.5.4.993608717-release-arm64-v8a`, choose your patches, and tap **Patch**. *(Or patch on desktop with `morphe-cli` using `patches-40.1.0.mpp` from Releases.)*

> **Upgrading from `v37.0.0`:** `v37.0.1+` (including `v40.1.0`) automatically deletes any leftover `rambler-neural/` cache directory on startup, freeing ~248 MB immediately with zero manual steps.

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
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **Mode 0 (`০-৯`) / Mode 2 (`0-9`) Pure Bangla** | Instant (`<1 ms` mean), zero-hallucination Bengali Unicode (`আমি ভালো আছি।`), backed by the `150,887`-word Bangladeshi spoken lexicon, `20,607` CMUdict-verified loanwords, **`RBLR v2` Loanword Repair** (`16,412` zero-FP pairs), derivational + Germanic hard-G English G2P, **`RBLM v5` Context LM** (`160k` bigrams + `64k` skip-bigrams + `112,640` trigrams + `1,809` compound merges + `116` BanglaBERT-calibrated zero-FP confusables), **True 4-State PyTorch Viterbi Auto-Punctuation CRF (`RBPN v2`)**, and expanded **Spoken Bangla ITN**. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **Mode 1 — True Mixed Bangla + English** | Spoken Bangla words & clauses come out in **বাংলা** while English words, brands, ALL-CAPS acronyms (`OTA`, `API`, `SDK`), URLs, emails & ASCII digits stay in **English** inside the **same sentence**, disambiguated by the Pure-Java **Leak-Free Code-Switch Viterbi CRF (`RBCS v2`, `99.73%` held-out acc, `0.024%` EN FP)**. |

---

## Features

<p align="center">
  <img src="docs/feature-showcase.svg" alt="Rambler Bangla v40.1.0 feature overview poster" width="100%" />
</p>

| Feature | What It Gives You Every Day |
| --- | --- |
| **GboardWu v4.7.0, PixelBoard v1.4.0 & Emoji Kitchen (`v40.0.0`)** | Ships **Second Toolbar Row** (persistent 2nd button bar + Material 3 sliders & drag editor), **Snippets & Scripts** floating panel (**QuickJS-NG v0.18.0** + 32 Host APIs + 14 examples), **Hide Long-Press Accents** (10 presets), **Custom Clipboard Columns (1–10)**, **`Unlimited Undo History`** (+ 10 Proactive Undo flags), **`Unlimited Translate`** (`<=1400 B` UTF-8/Bangla chunking), **`Inline Spell Checker Chips`**, **`TalkBack Features Menu Fix`**, **Emoji Kitchen Browse (`*`)**, **Frequent Emojis Restored**, and **Google Sans Flex** typography on **Morphe 2.6.0**. |
| **9 New Zero-Alloc Waveforms, Commit Sweep & Dictation Sounds (`v40.0.0`)** | Unified lazy `RamblerWaveformEngine` adds **5 new Listening styles** (*Liquid Ribbon*, *Spectrum Bars*, *Aurora Wave*, *Voice Filament*, *Particle Stream*) + **4 new Processing effects** (*Comet Orbit*, *Thinking Wave*, *Harmonic Ripple*, *Prism Shimmer*), a smooth **280 ms Commit Sweep**, pinned live preview in the style picker, **5 procedural 44.1 kHz Dictation Sounds** (with stock beep suppression & Cancel/Error haptics), **Strict Name Guard**, **Per-Language Custom Instructions** (`bn`/`bn-bd`/`bn-in`), **Upgraded Patches UX** (live status badges, named subsections, 1-tap App Updates), and **`-127.6 KB` lossless DEX table compression**. |
| **Compact Engine, Zero-Lag Hot Path & Next-Gen GPU ML (`v39.0.0+`)** | Cuts offline ML heap RAM **57%** (`33.4 MB → 14.43 MB`, `>350K GC objects → ~45 flat arrays`) and plain-keystroke Binder IPC to `<= 1` with zero-alloc 240 Hz touch, 64-entry `FlagHandles` cache, dynamic hidden-flag resolution, and **Live Hub Settings Search**; ships Colab GPU-trained **`RBLM v5`** (`32,768` vocab, `160k` bigrams, `64k` skip-bigrams, `112,640` trigrams, `1,809` merges, **`116`** BanglaBERT zero-FP confusables — 29× expansion), **`RBLR v2`** (**`16,412`** zero-FP loanword repairs — 10.5× expansion), true 4-state PyTorch Viterbi CRF **`RBPN v2`**, leak-free **`RBCS v2`** (`99.73%` held-out acc, `0.024%` EN FP), `150,887`-word Bangladeshi spoken lexicon (trained on `499,308` real BD YouTube/dialect/code-mixed lines), expanded Bangla ITN (decimals, percentages, Bengali dates, clock times, taka, OTP digits), Germanic hard-G + derivational G2P, morphophonemic hyphen joining (`YouTube-এর → ইউটিউবের`), 40 Bangla Academy spellings, Spoken Edit Commands (`new line` / `নতুন লাইন`, `new paragraph` / `নতুন প্যারাগ্রাফ`, `delete last word` / `শেষ শব্দ মুছো`), and opt-in CE-only **AI Cleanup (Tier 3B)** & **Direct BD Audio ASR (Tier 4)** (OFF by default). |
| **Row Swipe Undo & Redo (`v37.4.0+`)** | Swipe left or right anywhere across the **2nd & 3rd keyboard rows** (`A–L` / `Z–M` or Bangla equivalents) without aiming at Backspace — choose **Undo / Redo (Gboard native)** (drives Gboard's built-in `UndoExtension` with Android `InputConnection` context-menu fallback in editors that support it) or **Delete word / Restore (Flexboard)** (Bengali Unicode & ZWJ emoji-safe word deletion + bounded session-scoped restore stack, strictly password/incognito-private). Opt-in toggle (OFF by default), live with zero restart, and configurable for **2nd & 3rd**, **2nd only**, or **3rd only** under **Settings → Patches → Keyboard → Typing Tools & Gestures**. |
| **Floating Voice Toolbar & Shrinkable Circular Orb (`v40.1.0`)** | Replaces `"Seamless voice typing"` with one clean pinnable **`Voice Toolbar`** button in the 4-square grid menu. Drag the **Horizontal or Vertical** pill freely anywhere on screen (zero app jump, zero bottom `[ X \| wave \| ✓ ]` popup), shrink it into a movable **Circular Rambler+ Orb** (`0 ms` tap-to-dictate), **press & hold** the orb for a **GTA 5-style radial selection wheel** (12 o'clock **Expand Toolbar**, 6 o'clock **Full Keyboard**, and radial sectors for all enabled languages with edge-aware auto-shift), and watch your selected **16-style waveform animation + 280 ms Commit Sweep** glow live around the entire toolbar or orb border! Also keeps the clean **Classic All-in-One Grid** default (zero `"Hold and drag to customize"` banner). |
| **Live Dictation Playground & Fix & Learn 2.0** | Interactive sandbox under **Rambler Bangla & Voice → Live Dictation Playground** with 4 quick-test samples, Pure Bangla / Mixed / English mode switcher, `150 ms` debounced stage-by-stage diffs & timings, and 1-tap **Fix & Learn 2.0** (whole-word boundaries by default) alongside opt-in **Auto-Learn From Fixes** and ReDoS-guarded Find & Replace. |
| **Personalized Strip 2.0 & Tabbed Strip Manager** | Auto-learns and suggests `@mentions`, **`#hashtags`** (ASCII & Bengali), `/commands`, custom **`/snippets`** (with `{{date}}`/`{{time}}`/`{{now}}`/`{{bdate}}` placeholders), live built-in dynamic macros (**`/date`**, **`/time`**, **`/now`**, **`/bdate`**), emails, and digit IDs right on Gboard's native strip — with **pinning** (up to `50` pins) and a searchable tabbed **Strip Manager** (`All | Pinned | @ | # | / | Mail/Num`), strictly off in password/PIN/OTP/incognito fields. |
| **Calculator 2.0** | Inline arithmetic directly on the keyboard strip supporting `+ − × ÷`, **`%` percentages**, **`^` exponentiation**, digit-grouping commas, **Bengali numeral (`০-৯`)** input & output, **AMOLED `#000000` pill theming**, and fail-closed **password/PIN/incognito editor isolation**. |
| **Dictation Insights 2.0, 16 Waveforms & Dictation Sounds** | Private on-device **7-day rolling word sparklines**, Bangla/Mixed/English mode splits, customizable typing WPM baseline (`30–60 WPM`), **16 zero-alloc waveform styles** (9 Listening + 7 Processing + 280 ms Commit Sweep & pinned live preview) across Android 10–16 (`reduceMotion`-aware), and **5 procedural 44.1 kHz Dictation Sounds** with Cancel/Error haptics. |
| **SwiftKey Mode, Atomic Drag Clipboard & Zero-Overlap Settings** | Opt-in SwiftKey tools (all off by default, including **Typed Text Shortcuts**), atomic two-phase 4-direction drag-to-reorder clipboard with **Custom Clipboard Columns (1–10)**, quick-paste chip, Web Clipboard + LAN FTP, OCR, AI Writing Tools, Custom Themes, Frosted Glass, AMOLED Dark (under **Appearance & Theme**), Hide launcher icon + 1-tap **App Updates** (under **System & Preferences**), and a 1-tap **Rambler Bangla & Voice** launcher under **Voice & Smart Input**. |
| **Direct Boot CE Safety, Backup & SHA-256 Auto-Updater** | Credential-encrypted (CE) isolation for PII stores before unlock, `5 MB`-capped JSON/ZIP backup & restore (covering Strip 2.0 pins/`/snippets`, ITN, Auto-Punctuation, Spoken Commands, rules, shortcuts & dictionary), and single-flight cancellable 1-tap `SHA256SUMS.txt`-verified updates under **Settings → About → App updates**. |

<details>
<summary><b>Browse all 68 included Morphe patches (Gboard 18.5.4)</b></summary>

- **Rambler Bangla (6 patches):** `At-Mention & Email Strip Suggestions`, `Clipboard Drag-to-Reorder`, `Rambler Bangla Lite Script Policy`, `Rambler Bangla Phonetic & Multilingual Engine`, `Rambler Voice Toolbar`, `Row Swipe Undo & Redo`
- **PixelBoard v1.4.0 Dynamic Ports (4 patches):** `Inline Spell Checker Chips`, `TalkBack Features Menu Fix`, `Unlimited Translate`, `Unlimited Undo History`
- **Dutch App Patches / `nl-morphe-patches` Ports (3 patches):** `AMOLED Dark Keyboard`, `Hidden Flags Override`, `Rambler Toolbar & Revert Extras`
- **Rambler Enhancements (7 patches):** `Rambler App Context`, `Rambler Contact Names`, `Rambler Cursor-Aware Editing`, `Rambler Custom Instructions`, `Rambler Personal Dictionary`, `Rambler Productivity Tools`, `Rambler Waveform Animation`
- **Gboard Patches / GboardWu v4.7.0 (48 patches):** `AI Writing Tools`, `Access Points menu style`, `Add Gboard Signature Bypass`, `Advanced Voice Typing`, `Backup & Restore`, `Change emoji size`, `Clipboard Custom Character Limit`, `Clipboard Enhancements`, `Close Proactive Suggestions`, `Custom Symbols`, `Custom Theme`, `Developer options`, `Dictionaries & Predictions`, `Emojis, stickers & GIFs Tab Order`, `Enable Inline Autofill Suggestions`, `Enable OCR / Scan Text`, `Enable accessibility layout`, `Enable cursor trackpad mode`, `Enable split keyboard`, `English QWERTY Up-Flick Uppercase`, `FTP Server`, `Floating Web Search`, `Frosted Glass`, `G Logo on Spacebar`, `Grammar Checker`, `Hide Long-Press Accents`, `Incognito Mode Toggle`, `Inline Suggestions`, `Key Shape Selection`, `Keypress Vibration Intensity Control`, `Latin Globe Key Ignore Interval`, `Long-Press Editing Shortcuts`, `Package Rename` (`com.aidev2024.ramblerbangla`), `Quick Insert`, `Rounded Keyboard Panel`, `Second Toolbar Row`, `Settings Homepage Override`, `Shift + Backspace Forward Delete`, `Simple Calculator`, `Snippets & Scripts`, `Swipe Down to Dismiss Keyboard`, `Toolbar Editing Buttons`, `Top Toolbar Item Count`, `Use Bluetooth Microphone`, `Web Clipboard`, `Zhuyin Bottom Row Key Sizes`, `Zhuyin Quick Traditional/Simplified Toggle`, `Zhuyin Slide Input` — see [`patches-list.json`](patches-list.json) for full descriptions and compatibility.

</details>

---

## Where Settings Live

| Settings Menu | What You Configure There |
| --- | --- |
| **Settings → Patches → Keyboard** | **Appearance & Theme** (**AMOLED Dark Keyboard (#000000)** default OFF, **Google Sans Flex**, Frosted Glass, Custom Theme, Rounded Panel, Spacebar Logo, Emoji Size & **Emoji Kitchen Browse / Frequent Emojis**), **Layout & Toolbar** (**Second Toolbar Row** + Material 3 sliders, Top Toolbar Count, Access Points, Split/Accessibility layout), **Typing Tools & Gestures** (**Snippets & Scripts** QuickJS-NG v0.18 panel, **Calculator 2.0**, **Hide Long-Press Accents**, **Row 2 & 3 Swipe Undo & Redo**, **Unlimited Undo History**, **Unlimited Translate**, **Inline Spell Checker Chips**, Cursor Trackpad, OCR, Shift-Delete, Swipe-Down Dismiss), **Personalized Strip (`@`, `/`, `#`, Emails)**, and opt-in **SwiftKey Mode** (all switches OFF by default) — all with live status badges and scannable named subsections |
| **Settings → Patches → Voice & Smart Input** | **Rambler Bangla & Voice** (1-tap direct open into the Rambler Enhancements Hub — no duplicate submenu), **AI & Voice Input** (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic), and **Language Models** (with searchable Language Model About & Dictionary Languages) |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips** (atomic two-phase image swap), **Custom Clipboard Columns (1–10)**, **Quick-paste clipboard chip**, Web Clipboard + image sync, and **LAN FTP Server** |
| **Settings → Patches → System & Preferences** | **Settings Style**, **Hide launcher icon**, **Patch UI Language**, **App Updates** (1-tap `SHA256SUMS.txt`-verified update check right inside Patches), **Backup & Restore** (canonical 1-tap full bundle with interactive diff preview), **Developer Options**, and clickable `Rambler Bangla v40.1.0 · GPLv3` footer |
| **Settings → Voice typing → Rambler+ → Rambler Enhancements** | **Rambler Bangla (engine & modes)** (script modes, Bengali numerals `০-৯`, **Spoken Bangla ITN**, **Auto-Punctuation** Smart/Dari-only), **Live Dictation Playground**, **Waveforms & Commit Sweep** (9 Listening + 7 Processing zero-alloc styles with pinned live preview), **Dictation Sounds & Haptics** (5 procedural 44.1 kHz sounds + Cancel/Error cues), **Instructions, Per-Language & App Rules** (`bn`/`bn-bd`/`bn-in` + Strict Name Guard), **Dictation & reliability** (`2500 ms` rotation grace, Auto Parallel Retry, **Max dictation duration**, **Rambler auto-stop**), **Voice actions, spoken snippets & ReDoS-guarded replace**, **Voice dictionary + Bidirectional Remember Corrected Words + Fix & Learn 2.0 + Contact names**, and **Dictation Insights 2.0** (7-day sparklines & history) |
| **Settings → About → App auto-updates** | **Auto-check for updates** toggle and **Check for updates now** (single-flight `SHA256SUMS.txt`-verified 1-tap install with Cancel support; an alert card also appears atop Rambler Enhancements whenever a newer release is available) |

---

## How it works

```mermaid
flowchart LR
    APK[/"Stock Gboard APK<br/>(18.5.4 Morphe · 18.3.1 Legacy)"/] --> G
    PROF[("SHA-256 Fingerprints &amp;<br/>Dynamic Target Bindings")] --> G
    G["1 · Fingerprint guard<br/>hash sweep · method anchors · dataflow trace"]
    G -->|exact match| P["2 · Smali patch<br/>Morphe 2.6 bytecode &amp; resource patches (68)"]
    G -. any miss .-> STOP(["FAIL-CLOSED ABORT · no output written"])
    JAVA["Policy &amp; Orthography Runtime<br/>(150k Lexicon · RBLM v5 · RBLR v2 · RBCS/RBPN v2)"] -->|Gradle / d8| R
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
| **200 Python unit tests** (`tests/python/`, stdlib only) | Patcher helpers, AXML UTF-16 safety, lexicon/loanword/`RBLM v5` LM table sync, V37/V38/V39/V40 benchmark schema & gate scorers, release metadata & version parity (`test_release_metadata.py`), README/Pages integrity (`test_docs_homepage.py`), workflow SHA-pinning, and privacy/hygiene guards |
| **Production Dictation Benchmarks** (`V37` `953` + `V38` `2,653` + `V39` `120` + `V40` `3,000` = `6,726` cases) | Deterministic benchmarks (`2,300` curated C1–C14 + `353` locked `bangla_eval.jsonl` gold lines in V38, `953`-case V37 baseline, `120`-case V39 Spoken BD suite, and **`3,000`-case V40 Real-World Noisy BD ASR suite**) verifying `46/46` hard production gates (`0.00%` pure-English FP, `100%` NFC/well-formed/idempotent, `<0.8 ms` mean latency) alongside 3,150 fuzz + 1,600 idempotency property tests and `RamblerDexAbiVerificationTest` |
| **Static suite, 22 checks** (`tests/run_tests.sh`) | 51 JVM policy assertions, synthetic zero-Google fixture APK build, end-to-end hook verification, fail-closed negative tests (exit 2 with no output), v2 signing, astral-label rename round-trip, and `scripts/verify_apk.sh` |
| **Morphe & Android Extensions** (`./gradlew ...`) | `:patches:verifyGboardCapabilityWiring`, `:patches:test` Dexlib2 contract checks, `:extensions:calculator:testDebugUnitTest` + `lintDebug`, `:extensions:extension:testDebugUnitTest` (`advancedvoice.*`, `rambler.*`, `settings.*`, `swiftkey.*`), `:extensions:rambler-enhancements:testDebugUnitTest` + `lintDebug`, `:patches:buildAndroid`, and `generatePatchesList` |
| **Android 15 KVM Emulator Smoke Test** (`android-smoke.yml`) | Manual workflow verifying `RamblerEnhancementsActivity`, real ART `cmd package compile -m verify -f` + `VerifyError` gates, and live IME startup |

---

## Build from source

Requirements: **JDK 21**, **Android SDK** (`platforms;android-35`, `platforms;android-36`, `build-tools;35.0.0`, `build-tools;36.0.0`), **Python 3.11+**, and GitHub Packages read credentials (`GITHUB_ACTOR` + `GITHUB_TOKEN`) for `app.morphe.patches:2.1.2` (`morphe-patcher:2.6.0`).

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
Open **Settings → About → App updates** (or **Settings → Patches → System & Preferences → App Updates**) and tap **Check for updates now** (or enable **Auto-check for updates**). Downloads verify against `SHA256SUMS.txt` and update in-place while keeping your settings and learned words. You can also export a JSON/ZIP backup anytime under **Rambler Enhancements → Backup & restore (.json)** or **Patches → System & Preferences → Backup & Restore**.

**Do I need `Bangla (Latin)` enabled for voice typing?**
No. Keeping just **`English (US)`**, **`বাংলা (বাংলাদেশ)` (`বাংলা`)**, and **`বাংলা (বাংলাদেশ)` (`abc → বাংলা`)** covers all three dictation modes cleanly.

**Can I hide the launcher icon or toggle AMOLED Dark black (#000000)?**
Yes — **AMOLED Dark Keyboard (#000000)** (default OFF) lives under **Settings → Patches → Keyboard → Appearance & Theme**, and **Hide launcher icon** lives under **Settings → Patches → System & Preferences**.

**Why does an in-app update take 20–30 seconds after tapping Update?**
Android verifies and optimizes the ~91 MB full keyboard package in the background before switching keyboards back in. Let it finish before opening Settings.

---

## Roadmap

- **Latest Release — [`v40.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.1.0) (2026-12-07):** **Movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb — Free-Drag Anywhere, Animated Perimeter Waveform Border (All 16 Styles + Commit Sweep), GTA 5-Style Radial Selection Wheel, Zero Bottom Popup & Seamless Voice Removal** — removes `"Seamless voice typing"` (with an automatic one-time `v40.1.0` migration) in favor of a single clean pinnable **`Voice Toolbar`** button in the 4-square grid menu, hosts a free-drag **Horizontal & Vertical Floating Voice Toolbar** and **Shrinkable Circular Rambler+ Orb** directly inside Gboard's IME window (zero overlay permissions, zero app resize, RTL-safe), animates all **16 waveform styles + 280 ms Commit Sweep** directly around the pill or circular orb border with zero per-frame allocations, introduces a **press-and-hold GTA 5-style radial wheel** (12 o'clock **Expand Toolbar**, 6 o'clock **Full Keyboard**, and all enabled Gboard languages with edge-aware inward shift & haptic ticks), and suppresses Gboard's bottom `[ X | wave | ✓ ]` popup overlay completely while floating. Full history: [`CHANGELOG.md`](CHANGELOG.md).
- **Previous — [`v40.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.0.0) (2026-12-07):** **68-Patch Flagship Suite on Morphe 2.6.0 — Upstream GboardWu v4.7.0, `abotmaker` v2.0, `PixelBoard` v1.4.0, Upgraded Patches UX, 9 Zero-Alloc Waveforms + Commit Sweep & DEX Compression** — adds **Second Toolbar Row** (with Material 3 sliders), **Snippets & Scripts** (QuickJS-NG v0.18.0 + 32 Host APIs + 14 examples), **Hide Long-Press Accents**, **Custom Clipboard Columns (1–10)**, **Unlimited Undo History**, **Unlimited Translate** (UTF-8/Bangla chunking), **Inline Spell Checker Chips**, **TalkBack Features Menu Fix**, **Emoji Kitchen Browse (`*`)**, **Google Sans Flex**, **5 procedural 44.1 kHz Dictation Sounds**, **Strict Name Guard**, **Per-Language Custom Instructions** (`bn`/`bn-bd`/`bn-in`), upgraded Patches settings UI (live status badges, named subsections, 1-tap App Updates), **9 new zero-alloc waveform styles** (5 Listening + 4 Processing) with **280 ms Commit Sweep** & pinned live preview, and **`-127.6 KB` lossless DEX table compression** + hot-path perf hardening.
- **Previous — [`v39.0.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v39.0.1) (2026-12-07):** **Google Native Voice Toolbar (Horizontal & Vertical) with 1:1 Rambler+ / Normal Voice Selector Parity & Real-Device Dictation Polish** — restores Google's draggable horizontal/vertical floating Voice Toolbar option in the 4-square grid menu by default (zero impact on normal full-keyboard typing when off), dynamically redirects toolbar voice launches (`-10042 → -10217` + canonical access-point source marker) whenever **Rambler+** is selected while keeping **Normal Voice** untouched when normal voice is selected, cleanly restores the floating toolbar after dictation across AL and non-AL widget controllers, eliminates spurious mid-sentence punctuation on `>512`-char chunk splits, and fixes real-device Bangla & Mixed dictation slips (`ব্যাঙলাউ → বাংলাও`, `পুরত বাংলা → পুরোটা বাংলা`, `Dekha jakh → দেখা যাক`).
- **Previous — [`v39.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v39.0.0) (2026-12-07):** **Google-Grade Hot-Path Performance, 57% Lower Offline ML RAM, Next-Gen GPU ML (`RBLM v5`, `RBLR v2`, True Viterbi `RBPN v2`, Leak-Free `RBCS v2`), Live Hub Settings Search & 6,726-Case V37–V40 Verification** — flat primitive arrays shrinking offline ML heap from `33.4 MB → 14.43 MB`, `<= 1` IPC/plain keystroke + zero-alloc 240 Hz touch + dynamic hidden-flag resolution, 29× BanglaBERT confusable expansion (`116` zero-FP pairs), 10.5× loanword repair expansion (`16,412` pairs), expanded Bangla ITN & Germanic hard-G G2P, decomposed `RamblerTextPipeline`, live Hub Settings Search, and `46/46` benchmark gates passing across `6,726` V37–V40 cases (`0.00%` pure-English FP).
- **Previous — [`v38.0.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v38.0.1) (2026-12-07):** **Zero-Jank Startup, Clean Settings & Live Bangla/Mixed Fixes** — replaced 7 simultaneous normal-priority startup preload threads with a single deferred `THREAD_PRIORITY_BACKGROUND` loader skipped completely on English keyboards, defaulted experimental Native Voice Toolbar (Seamless voice typing) OFF with an automatic one-time upgrade migration (also clearing unconfigured Cloud AI Spacebar overrides), decluttered **Optional Cloud AI (API Key)** with plain-English progressive disclosure & hidden unpublished model placeholders, and fixed live dictation slips (`worse, man → ওয়ার্স, ম্যান`, `option toption → অপশন টপশন`, `bujhtasi` in Mixed mode, `load UP → লোড আপ`, `thingy → থিংগি`, `আগের চেয়ে বেতার → বেটার`).
- **Previous — [`v38.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v38.0.0) (2026-12-07):** **YouTube & Spoken Bangladeshi ML Engine** — retrained all 5 pure-Java on-device ML models on `499,308` real Bangladeshi YouTube/dialect/code-mixed lines (`150,887`-word lexicon, `RBLM v4` with `112.6k` trigrams & `1,808` merges, `RBCS v2`, `RBPN v2`, new always-on `RBLR v1` with `1,564` zero-FP loanword repair pairs), decoupled Pure Bangla prompt + derivational English G2P + morphophonemic Latin-Bangla hyphen joining, plus opt-in Post-Commit AI Cleanup and Direct Bangladeshi Audio ASR (`100%` across `3,726` V37/V38/V39 benchmark cases, `0.00% FP`).
- **Previous — [`v37.4.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.4.0) (2026-12-06):** Added **`Row Swipe Undo & Redo`** (62nd Morphe patch) — swipe left or right across the 2nd & 3rd keyboard rows to **Undo / Redo** (via Gboard's native `UndoExtension` with Android `InputConnection` fallback) or **Delete word / Restore** (Flexboard style, Bengali Unicode-safe with per-editor restore stack & password privacy), with opt-in live settings right under **Swipeable Custom Top Row** in **Settings → Patches → Keyboard → Typing Tools & Gestures**.
- **Previous — [`v37.3.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.3.1) (2026-12-06):** Fixed **Rambler+** dictation flickering inside Gboard's built-in horizontal & vertical **Voice Toolbar** (dynamic `VoiceKeyboardFacilitator` bytecode fix permitting `VOICE -> RAMBLER` transitions), retired the experimental custom Voice Orb to focus on Gboard's native Voice Toolbar (`Rambler Voice Toolbar` patch), and kept the clean Classic All-in-One Grid default (zero `"Hold and drag to customize"` banner).
- **Previous — [`v37.3.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.3.0) (2026-12-06):** Unlocked Gboard's native **Collapsed Voice Toolbar** right in the quick menu, made the clean **Classic All-in-One Access Points Grid** default (with the permanent `"Hold and drag to customize"` banner removed and toggleable back anytime), and shipped live Bangla dictation improvements (`right or not` → `রাইট অর নট`, `আকুরাতলি` → `অ্যাকিউরেটলি`).
- **Previous — [`v37.2.3`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.3) (2026-12-06):** Comprehensive end-to-end audit & hardening release fixing Clipboard long-press actions inside Android IME windows, OTA & SAF rotation safety, strict backup/migration validation, privacy/incognito enforcement across Strip/SwiftKey/Calculator/Learned-Fixes, `RBLM v3` & `RBCS v1`/`RBPN v1` Bangla/Mixed dictation precision, Morphe patch-order independence, and 16KB-alignment/CI verification.
- **Previous — [`v37.2.2`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.2) (2026-12-06):** Removed the duplicate **Rambler Enhancements** row from the parent **Voice typing** screen (keeping it strictly inside **Voice typing → Rambler+** plus 1-tap under **Patches → Voice & Smart Input**).
- **Previous — [`v37.2.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.1) (2026-12-06):** Zero-Overlap Settings Cleanup — 1-tap direct launcher in **Patches → Voice & Smart Input**, unified **Backup & Restore** in **Patches → System**, single **App Updates** home in **About** (+ dynamic Hub banner), **Rambler auto-stop** paired beside **Max dictation duration**, and auto-closing Strip Manager trampoline.
- **Previous — [`v37.2.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.2.0) (2026-12-05):** Clean Settings Reorganization & Colab-trained pure-Java on-device ML release (`RBLM v3` `104,003` trigrams + `1,663` compound merges + `42` BanglaBERT confusables, `RBCS v1` Code-Switch CRF, `RBPN v1` Auto-Punctuation CRF, Spoken Bangla ITN & Edit Commands, Live Dictation Playground, Personalized Strip 2.0, Fix & Learn 2.0, Insights 2.0, Calculator 2.0, Direct Boot CE safety).
- **Previous — [`v37.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0) (2026-12-05):** Production-grade Bangla & Mixed dictation accuracy release (`150,230`-word BD lexicon, `RBLM v2`, `/command` strip suggestions, atomic clipboard reorder, ReDoS guard, single-flight SHA-256 OTA).
- **Status:** `v40.1.0` extends the flagship Gboard `18.5.4` 68-patch milestone on Morphe `2.6.0` with the redesigned Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb. Future maintenance will track Gboard `18.8.x+` once upstream Morphe target bindings stabilize.

---

## Links

| Where | What |
| --- | --- |
| [Website](https://muhib-karim.github.io/Rambler-Bangla/) | Interactive zero-JS project homepage (GitHub Pages) |
| [Morphe Add Source](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard) | One-click Morphe Manager registration |
| [Releases](https://github.com/muhib-karim/Rambler-Bangla/releases) &amp; [`CHANGELOG.md`](CHANGELOG.md) | Signed APKs, `.mpp` bundles, `SHA256SUMS.txt`, and changelog |
| [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) | Setup, 3-keyboard dictation, troubleshooting & legacy 18.3.1 CLI |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Morphe 2.6 extensions, 3-mode orthography (`RBLM v5` / `RBLR v2` / Viterbi CRFs in `14.43 MB`) & fail-closed design |
| [`docs/SIDE-BY-SIDE.md`](docs/SIDE-BY-SIDE.md) | Side-by-side package ID (`com.aidev2024.ramblerbangla`) details |
| [`docs/RELEASING.md`](docs/RELEASING.md) &amp; [`docs/LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md) | Release checklist and third-party license compliance |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) &amp; [`SECURITY.md`](SECURITY.md) | Pull request guide, private security reporting & [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) |

---

## Credits and licence

Rambler Bangla integrates, modifies (GNU GPL v3.0 §5a), and credits:

- **[Gboard Patches / GboardWu](https://github.com/jasonwu1994/Gboard-patches)** by `@jasonwu1994` (GPL-3.0, v4.7.0 + v5.0 Emoji Kitchen Browse)
- **[Gboard Rambler Enhancements](https://github.com/abotmaker/gboard-rambler-enhancements)** by `@abotmaker` (GPL-3.0, v1.3.8–v2.0.0-dev.2)
- **[`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches)** by `@johninnld` (GPL-3.0, `f5607c15`)
- **[Hex by Anomaly](https://github.com/anomalyco/hex)** (MIT), **[QuickJS-NG](https://github.com/quickjs-ng/quickjs)** v0.18.0 (MIT), **[PixelBoard](https://github.com/Akshayykadam/PixelBoard)** v1.4.0 (GPL-3.0), **[Morphe](https://morphe.software)** 2.6.0 (GPL-3.0 + §7c in [`NOTICE`](NOTICE)), **smali/baksmali** (BSD)
- **Linguistic corpora, dictionaries & offline calibration:** Avro Keyboard (MPL-2.0), CMU Pronouncing Dictionary (BSD, [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt)), AI4Bharat Aksharantar (CC-BY-4.0), OpenBangla Dictionary (GPL-3.0), LibreOffice `bn_BD` (GPL-2.0+/LGPL/MPL), HermitDave FrequencyWords (MIT/CC-BY-SA), OPUS OpenSubtitles (`v2018`/`v2024` EN & BN), Leipzig Corpora Collection (`ben_wikipedia_2021_300K` & `ben_news_2020_300K`, CC-BY-4.0), OpenSLR-53 (Large Bengali ASR Training Data, CC-BY-SA-4.0), and `csebuetnlp/banglabert_generator` (Apache-2.0, offline build-time MLM calibration only; zero weights shipped)

Full notices: [`ATTRIBUTION.md`](ATTRIBUTION.md), [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), and [`LICENSE`](LICENSE). Not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
