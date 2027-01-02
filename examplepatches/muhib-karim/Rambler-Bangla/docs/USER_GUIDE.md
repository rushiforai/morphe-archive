# User guide

Welcome to **Rambler Bangla (`v47.4.0`)** — a Bengali-first voice typing and Gboard enhancement suite built on **Morphe 2.6** for Gboard `18.5.4`.

## Contents

- [Quick install](#quick-install)
- [3-Keyboard Bangla dictation setup](#3-keyboard-bangla-dictation-setup)
- [Reorganized settings map](#reorganized-settings-map)
- [Toolbar, scripts, waveforms & sounds](#toolbar-scripts-waveforms--sounds)
- [Personalized Strip 2.0 (`@`, `#`, `/`, `/snippets` & macros)](#personalized-strip-20----snippets--macros)
- [Auto-Punctuation, Spoken Bangla ITN & Spoken Edit Commands](#auto-punctuation-spoken-bangla-itn--spoken-edit-commands)
- [Live Dictation Playground & Calculator 2.0](#live-dictation-playground--calculator-20)
- [Troubleshooting](#troubleshooting)
- [Legacy Gboard 18.3.1 standalone patcher](#legacy-gboard-1831-standalone-patcher)

---

## Quick install

Choose either install path — both install **Rambler Bangla** side-by-side (`com.aidev2024.ramblerbangla`) without replacing stock Gboard:

1. **Direct APK (Fastest):** Download `RamblerBangla-v47.4.0-gboard-18.5.4-arm64-v8a.apk` from the [Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest) and install it. Signed consistently by the maintainer certificate so future in-app updates under **Settings → About → App updates** (or **Patches → System & Preferences → App Updates**) verify `SHA256SUMS.txt` (with automatic rate-limit-proof web fallback) and update in-place.
2. **Self-Patch via Morphe Manager:** Install [Morphe Manager](https://morphe.software), tap [Add Patch Source to Morphe](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard) (or paste `https://raw.githubusercontent.com/muhib-karim/Rambler-Bangla/main/patches-bundle.json`), pick an official Gboard `18.5.4.993608717-release-arm64-v8a` APK you obtain yourself, select patches, and tap **Patch**.

---

## 3-Keyboard Bangla dictation setup

1. Enable **Rambler Bangla** in Android **System → Languages & input → On-screen keyboard**.
2. Open **Rambler Bangla → Settings → Languages → Add keyboard** and keep only these three keyboards (`Bangla (Latin)` is not needed):
   - **`English (US)` → `QWERTY`**
   - **`বাংলা (বাংলাদেশ)` → `বাংলা`**
   - **`বাংলা (বাংলাদেশ)` → `abc → বাংলা`**
3. Open **Rambler Bangla → Settings → Voice typing** and turn on **Rambler+**.

How dictation behaves by active keyboard:

| Active keyboard | Mode | What happens when you speak |
| --- | --- | --- |
| **`English (US)`** | **English / Phonetic Latin** | Always stays in English / phonetic ASCII Latin — even if you speak Bangla (`ami bhalo achi`). |
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **Mode 0 (`০-৯`) / Mode 2 (`0-9`) Pure Bangla** | Outputs instant (`<1 ms` mean), zero-hallucination Bengali Unicode (`আমি ভালো আছি।`) powered by the offline `150,887`-word Bangladeshi spoken lexicon, `20,607` CMUdict-verified loanwords, **`RBLR v2` Loanword Repair** (`16,412` zero-FP pairs), derivational + Germanic hard-G English G2P, **`RBLM v5` Context LM** (`160k` bigrams + `64k` skip-bigrams + `112,640` trigrams + `1,809` compound merges + `116` BanglaBERT-calibrated zero-FP confusables), **True 4-State PyTorch Viterbi Auto-Punctuation CRF (`RBPN v2`)**, and expanded **Spoken Bangla ITN** — formatting digits as Bengali (`০-৯`) or ASCII (`0-9`) per Settings. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **Mode 1 — True Mixed Bangla + English** | Converts spoken Bangla words & clauses into **বাংলা** while strictly preserving English words, brands, ALL-CAPS acronyms (`OTA`, `API`, `SDK`), URLs, emails, and ASCII digits inside the same sentence — backed by the Pure-Java **Leak-Free Code-Switch Viterbi CRF (`RBCS v2`, `99.73%` held-out acc, `0.024%` EN FP)**. |

---

## Reorganized settings map

`v44.1.0` (completed production release) clearly marks **Offline Voice Mode** as **Beta** (`Offline (Beta)` in Gboard **Settings → Voice typing**, plus a `BETA` badge and notice in **Offline Voice Studio**, **Rambler Hub**, and the **Hex inline menu**), upgrades Bangla Offline ASR to `SayedShaun/bangla-zipformer-onnx` INT8 (`zipformer-bn-v2-int8`, `CC BY-SA 4.0`) with **`Auto (Follows keyboard)`** engine sync (English → Parakeet, Bangla → Zipformer Bangla), fixes Translation & AI Rewrite Undo chip auto-dismiss on typing/edits/cursor moves plus trailing-space Undo revert and compact `↺ Undo:` clearance beside `⇄ <LANG>`, adds a **localized Bengali digits keypad (`১–৯, ০`)** on Bangla symbol/digit pads (`?১২৩` → `১২৩৪`) while keeping ASCII digits on phone/PIN `LatinNumberKeyboard`, and completes Issue **`#191`** opt-in **On-Device Bangla AI** (all toggles OFF by default: `llama.cpp b13510` + Apache-2.0 **Qwen3 0.6B** `378 MB` / **Qwen3 1.7B** `1.03 GB` GGUF downloads with Bangladeshi Bangla few-shot prompts, opt-in RAM-only `NotificationListenerService` with OTP & Android 15 redacted-placeholder filtering, opt-in read-only `AccessibilityService` with UI chrome & incognito browser filtering, context-aware Bangla suggestions grounded in visible messages, full personal writing-style injection, and expanded banking/MFS + OTP/PIN `EditorInfo` privacy guards) — building on `v42.0.0` (unlocked Offline Voice v2, decoupled Auto Translation & Bangla AI v1), `v41.1.1` (temporary safety gate) and `v41.1.0` (R8-resilient selector & Back navigation, TalkBack/48 dp/RTL polish, mobile WebKit & 200%-zoom docs fixes, cloud Playwright/Morphe CLI/Android 15 UX QA) and `v41.0.0`'s engine foundation, building on `v40.23.0` opt-in **System Day / Night & Per-App Custom Themes** (independent Light and Dark slots supporting Rboard packs, `.zip` imports, installed themes, Material You Dynamic/System presets, per-slot Key Borders, and Force Day / Force Night per-app overrides) plus **Separate Day-mode transparency** in **Frosted Glass** — building on `v40.22.1` (suggestion-strip Shift-tap cycling, stale Shift-hold recovery, and mid-word Spacebar shortcut protection), `v40.22.0` strict **1:1 SwiftKey parity** (1-tap Caps Lock unlock via `Keyboard.hasState(J)Z`, `0x60000000063L` clear mask, cursor-jump invalidation, and Spacebar center-prediction commit, plus individual OFF-by-default switches for **Quick prediction insert on Spacebar**, **Backspace undoes last suggestion**, **Auto-capitalize standalone `"I"`**, and **Spacebar shortcut expansion** + per-shortcut removal) — building on `v40.21.0` (1:1 suggestion-strip Shift cycling + flagship Pixel/S25 language model presets ON by default), `v40.20.0` (3 live visual tile galleries in **Voice animations** + high-DPI 3D sphere & Plasma polish across `56` total styles), `v40.19.0` (**15 Full-Area Studio styles** + full-bar ambient glow), `v40.18.0` (**75.2% lighter** extension DEX, zero-copy `mmap` ML caching, pure-Java LAN FTP), `v40.17.0` (**Akkhor** layout under **Bangla (Bangladesh)**, unchecked by default), our polished **Settings → About** page, **Help & feedback → GitHub Issues**, **Emoji Row In Every App** (`Show in all apps` switch + **Stable Emoji Fast-Access Row** staying mounted across language switches), restored **Top-Row Horizontal Swipe** with group selector & interactive QuickJS pop-ups (`34` Host APIs, `15` examples), and **AI Studio 2.0** (whole-bar **Perplexity Liquid**, **Google Gemini**, **Claude Code** Mini Clawd, **Siri Aura**, **Liquid Glass**, **Full-Area Animation & Toolbar Glow**, customizable `⚙` Settings defaulting to normal **Gboard Settings**, Auto-hide `[ ⌫ ]` & `[ ↵ ]` Enter split wings with same-cursor wake, and top-toolbar strip drag-to-remove & live Legacy ↔ Modern sync) across **73 Morphe 2.6 patches**:

| Settings path | What's inside |
| --- | --- |
| **Settings → Patches → Keyboard** | **Appearance & Theme** (**Live Themes & Effects** with 60 presets, 45 scenes, 11 surfaces, 20 tap effects, 10 buddies, 18 sound packs & 7 haptics — off by default; **AMOLED Dark Keyboard (#000000)** default OFF, **Google Sans Flex**, **Frosted Glass** with optional **Separate Day-mode transparency**, **Custom Theme** with **System Day/Night & Per-App** slots, Rounded Panel, Spacebar Logo, Emoji Size, **Emoji Kitchen Browse (`*`) & Frequent Emojis**), **Layout & Toolbar** (**Second Toolbar Row** + Material 3 sliders, Top Toolbar Item Count, Access Points menu style, Split/Accessibility layout), **Typing Tools & Gestures** (**Snippets & Scripts** QuickJS-NG v0.18 panel, **Calculator 2.0**, **Hide Long-Press Accents**, **Row 2 & 3 Swipe Undo & Redo**, **Unlimited Undo History**, **Unlimited Translate**, **Inline Spell Checker Chips**, Cursor Trackpad, OCR, Shift-Delete, Swipe-Down Dismiss), **Personalized Strip (`@`, `/`, `#`, Emails)**, and opt-in **SwiftKey Mode** (all switches OFF by default). |
| **Settings → Patches → Rambler & Voice** | **Rambler Bangla & Voice** (1-tap direct launcher into the **Rambler Enhancements** Hub — no duplicate submenu), **Floating Voice Toolbar & Orb**, **Waveform & Orb Animations**, **Custom Instructions**, **AI & Voice Input** (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic, Bluetooth Earbuds Audio), and **Language Models** (with searchable Language Model About & Dictionary Languages). |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips** (atomic two-phase permanent 4-direction reorder inside Pinned/Recent), **Custom Clipboard Columns (1–10)**, **Quick-paste chip**, Clipboard retention/Select All, Web Clipboard, and **LAN FTP Server**. |
| **Gboard → Emoji, Stickers & GIFs** | **Emoji fast access row** (Gboard's own switch) plus the new **Show in all apps** switch directly underneath it. Gboard only shows the emoji strip inside a fixed messaging whitelist; turn **Show in all apps** on and the row appears in every app, while whitelisted apps behave exactly like stock. The switch is stored in Gboard's own preferences and takes effect the next time the keyboard opens. |
| **Settings → Patches → System & Preferences** | **Settings Style**, **Hide launcher icon**, **Patch UI language**, **Backup & Restore** (canonical 1-tap full archive with interactive diff preview), **App Updates** (rate-limit-proof 1-tap `SHA256SUMS.txt`-verified OTA right inside Patches), **Help & feedback** (1-tap direct launcher to Rambler Bangla GitHub Issues), **Developer options**, and clickable `Rambler Bangla v44.1.0 · GPLv3` footer. |
| **Settings → Voice typing → Rambler+ → Rambler Enhancements** | **Voice Mode (`Rambler+ · Standard · Offline (Beta)`)**, **Offline Voice Studio** (`BETA` badge & notice, `zipformer-bn-v2-int8`, Parakeet, Whisper Small Q5_1, **`Auto (Follows keyboard)`** sync, Essentials + collapsed Advanced), **Auto Translation** (separate top-level section with inline `⇄ <LANG>` + `↺ Undo:` clearance, Undo-on-typing dismiss, trailing-space revert & optional On-Device NMT packs), **On-Device Bangla AI** (opt-in `#191`, OFF by default: optional **Qwen3 0.6B** `378 MB` / **Qwen3 1.7B** `1.03 GB` GGUF via `llama.cpp b13510`, RAM-only Notification & read-only Accessibility context, rewrite/summarize, smart replies, context suggestions & writing-style injection), **Rambler Bangla (engine & modes)** (3-keyboard script correction, Bengali numerals `০-৯`, localized `?১২৩` → `১২৩৪` digit keypad keeping ASCII phone/PIN, **Spoken Bangla ITN**, **Auto-punctuation** Smart/Dari-only), **Live Dictation Playground**, **Voice animations** (29 Listening + 27 Processing = 56 zero-alloc styles — including **15 Full-Area Studio Matrix/Plasma/3D Sphere animations**, **AI Themes**, and **Classic & Stock** picked via 3 live visual galleries, streamlined 2×2 combo cards, pinned stage toggle & preview, and `reduceMotion` support across Android 10–16), **Dictation Sounds & Haptics** (5 procedural 44.1 kHz sounds + stock beep suppression + Cancel/Error cues), **Instructions, Per-Language & App Rules** (`bn`/`bn-bd`/`bn-in` + Strict Name Guard + opt-in Dual-Stream Phonetic Arbitration), **Dictation & reliability** (`2500 ms` rotation grace, Auto Parallel Retry, **Max dictation duration**, and **Rambler auto-stop** silence timeout), **Voice actions, spoken snippets & ReDoS-guarded replace**, **Voice dictionary + Bidirectional Remember Corrected Words + Fix & Learn 2.0 + Contact names**, and **Dictation Insights 2.0** (7-day rolling sparklines, Bangla/Mixed/English split, typing WPM baseline & local history). |
| **Settings → About** | Stock Gboard info stays as-is, followed by a **Rambler Bangla** section in fixed order: **Patch Version**, **Author**, **App updates** (opens the in-app updater, which checks GitHub Releases), and **Buy Me a Coffee** (links to `https://buymeacoffee.com/muhib.karim`). **Help & feedback** in the main Gboard settings opens the Rambler Bangla GitHub Issues page. |
| **Settings → About → App updates** | Toggle **Auto-check for updates** or tap **Check for updates now** for single-flight, `SHA256SUMS.txt`-verified in-app updates directly from GitHub Releases (with live Cancel button, rotation-safe installer handoff, and an automatic alert banner atop Rambler Enhancements whenever a newer release exists). |

---

## Toolbar, scripts, waveforms & sounds

- **Second Toolbar Row & Snippets & Scripts (`QuickJS-NG v0.18.0`):** Enable a persistent second row of Gboard toolbar buttons (with Material 3 sliders for alignment, icon size `50–150%`, row height `0–150%`, and full drag-and-drop editing) under **Patches → Keyboard → Layout & Toolbar → Second Toolbar Row**; drag buttons from the toolbar menu onto the second row to add, hold-drag icons within the row to reorder, and drag them out to remove. Launch the **Snippets & Scripts** floating panel (**34 searchable Host APIs**, **15 built-in examples**, persistent cross-script storage, JSON import/export) under **Patches → Keyboard → Typing Tools & Gestures**.
- **Hide Long-Press Accents, Row Swipe Undo, Unlimited Undo/Translate & Inline Spell Chips:** All toggle cleanly inside **Patches → Keyboard → Typing Tools & Gestures**:
  - **Hide Long-Press Accents:** Hides Latin accent popups while keeping digits, symbols, editing shortcuts, and Bengali layouts intact (10 language presets + custom kept letters).
  - **Row Swipe Undo & Redo:** Swipe left/right across the 2nd & 3rd keyboard rows for Gboard-native Undo/Redo or Bengali-safe Flexboard word delete/restore (strictly password/incognito-private).
  - **Unlimited Undo History & Unlimited Translate:** Bypasses `UndoStack` eviction (+ 10 Proactive Undo flags) and removes Google Translate input length caps with `<=1400`-byte UTF-8/Bangla boundary chunking.
  - **Inline Spell Checker Chips & TalkBack Features Menu Fix:** Restores API 31+ inline spell-check chips and moves TalkBack focus cleanly to the first actionable button in the 4-square grid menu.
- **Bluetooth Earbuds Low-Latency Audio, Ridmik Spacebar Swipe & 1-Tap Custom Instructions (`v40.3.0`):** Configure **Bluetooth Earbuds Audio** under **Patches → Rambler & Voice → AI & Voice Input → Bluetooth Earbuds Audio** (or **Rambler Enhancements → Dictation Behavior**) — choose **Instant phone mic (0 ms, default)** to keep A2DP crystal clear and start dictating instantly, or **Fast earbuds mic (Keep SCO warm)** for rapid back-to-back earbuds dictation. Enable **Spacebar language swipe (Ridmik style)** under **Patches → Keyboard → Typing Tools & Gestures → Row Swipe Undo & Redo** to swipe across the Spacebar to switch languages without affecting Spacebar tap or long-press. Open **Custom Instructions** directly from **Voice typing → Rambler+ → Custom instructions** or **Patches → Rambler & Voice → Custom Instructions** (including Quick starter presets, per-app, and per-language rules).
- **Movable Floating Voice Toolbar, Circular Orb, AI Studio 2.0 & GTA 5 Wheel (`v40.16.0`):** Tap the single **`Voice Toolbar`** button in Gboard's 4-square menu (or pin it to your top strip — dragging icons both into and out of the top strip works cleanly in both Legacy and Modern menu modes) to open a free-drag **Horizontal or Vertical** floating pill with **Full-Bar Toolbar Glow**, a customizable **`⚙` Settings** button (defaults to normal **Gboard Settings**, configurable to **Rambler+ Hub** or **Orb Settings**), **Long-Tap & Drag Reorder Mode** for all 8 buttons, **Language hold → `6 o'clock + Langs`**, and **Swipe-to-Edge Side-Dock Handle**. Tap **`◉`** to shrink into a movable `58dp` **Circular Rambler+ Orb** (`0 ms` single-tap dictation) with **Auto-Hide Split Wings (`[ ⌫ ]` left / `[ ↵ ]` Enter right)** that wake even on exact same-cursor taps, a **`20%–95%` Idle Dim Level Slider**, and a `185 ms` **GTA 5 radial wheel** (**11 o'clock Toolbar**, **1 o'clock Settings**, **6 o'clock Full Keyboard**, all enabled languages, plus optional **`↩ Undo`** & **`↵ Enter`**).
- **56 Zero-Alloc Waveform Styles, 3×5 Full-Area Studio, Procedural Sounds & Per-Language Instructions:** Open **Rambler Enhancements → Waveform animation (Hex)** (or **Floating Voice Toolbar & Orb**) to tap any of the **15 Full-Area Studio animations** (3×5 live gallery: **LED Pixel Matrix**, **Luminous Plasma Fields**, **3D Dotted Particle Spheres/Orbits**), pick a 1-tap studio pack (*Perplexity*, *Gemini*, *Claude*, *Siri Aura*, *Liquid Glass*, *Hex Classic*), or mix any of **29 Listening styles** and **27 Processing styles** with any color theme, pinned live preview, and **280 ms Commit Sweep**; configure **5 procedural 44.1 kHz Dictation Sounds** under **Dictation Sounds & Haptics**; and set locale-scoped **Per-Language Custom Instructions** (`bn`, `bn-bd`, `bn-in`) + **Strict Name Guard** under **Instructions, Per-Language & App Rules**.

---

## Personalized Strip 2.0 (`@`, `#`, `/`, `/snippets` & macros)

Configure under **Settings → Patches → Keyboard → Personalized Strip (`@`, `/`, `#`, Emails)** and manage all saved items via **Manage saved entries, pins & `/snippets`** (the tabbed **Strip Manager** with tabs `All | Pinned | @ | # | / | Mail/Num`):

- **`@mentions`, emails & digit IDs:** Auto-learns `@handles` (`@username`), `@domains`, full emails (`42alex@example.com`), and manually seeded phone/ID numbers; typing `@` or a leading digit surfaces chips right on Gboard's native strip.
- **`#hashtags` (ASCII & Bengali):** Learns `#project`, `#android`, or Bengali `#বাংলা` hashtags on-device and suggests them as soon as you type `#` (can be toggled independently).
- **Built-in dynamic slash macros (evaluated live at tap time):**
  - `/date` → today's ISO date (e.g. `2026-12-05`)
  - `/time` → current 24-hour time (e.g. `18:30`)
  - `/now` → live date and time (e.g. `2026-12-05 18:30`)
  - `/bdate` → today's date in Bengali digits (e.g. `২০২৬-১২-০৫`)
- **Custom `/snippets` with live placeholders:** Open **Strip Manager → + Add `/snippet`** to create trigger → expansion shortcuts up to `512` characters (e.g., `/addr` → your address, `/sig` → `Sent on {{date}} at {{time}}`, `/bnote` → `তারিখ: {{bdate}}`). Supports `{{date}}`, `{{time}}`, `{{now}}`, and `{{bdate}}` placeholders and shows compact strip previews (`/sig → Sent on…`).
- **Pinning & organization:** Pin up to `50` favorites (ranked first on the strip, shown with `★`), search instantly across all 250 saved entries, or multi-select delete without closing the dialog. Strictly disabled in password, PIN, OTP, incognito, and locked Direct Boot sessions, and ignores URLs (`https://...`) and mid-word slashes (`foo/bar`).

---

## Auto-Punctuation, Spoken Bangla ITN & Spoken Edit Commands

- **Auto-Punctuation (`RBPN v2` True 4-State PyTorch Viterbi CRF):** Enabled under **Rambler Bangla (engine & modes) → Auto-punctuation**. Choose **Smart** (restores missing `,`, `।`, and `?` on unpunctuated Bengali sentences ≥ 3 words using 5-word context and learned BOS/EOS transitions) or **Dari-only** (sentence-ending `।` only). Automatically skips search bars, sensitive fields, URLs/emails, non-final `>512`-char chunk splits, and utterances that already end with punctuation.
- **Spoken Bangla ITN:** Enabled under **Rambler Bangla (engine & modes) → Spoken Bangla ITN**. Converts spoken Bengali phrases deterministically into clean numerals (following your `০-৯` / `0-9` setting):
  - **Fractional & standard clock times:** `সাড়ে পাঁচটায়` → `৫:৩০টায়`, `সোয়া তিনটায়` → `৩:১৫টায়`, `পৌনে ছয়টায়` → `৫:৪৫টায়`, `দেড়টায়` → `১:৩০টায়`, `আড়াইটায়` → `২:৩০টায়`.
  - **Scale-bearing currency:** `পাঁচশো টাকা` → `৫০০ টাকা`, `দুই হাজার পাঁচশো টাকা` → `২৫০০ টাকা`, `দেড় হাজার টাকা` → `১৫০০ টাকা`, `এক লাখ টাকা` → `১০০০০০ টাকা` (leaves bare prose like `দুই টাকা` or `হাজার হাজার টাকা` untouched).
  - **Decimals, percentages & Bengali dates:** Formats spoken decimals, percentages (`%`), and Bengali calendar dates cleanly without touching ambiguous prose.
  - **Spoken phone / OTP digits (≥ 5 digits):** `জিরো ওয়ান সেভেন ওয়ান টু` → `০১৭১২`, including `ডাবল` / `ট্রিপল` repeaters.
- **Spoken Edit Commands:** Configure under **Rambler Enhancements → Voice actions, snippets & replace → Spoken edit commands** (with optional **Bangla spoken edit aliases**):
  - **New line (`\n`):** `new line`, `next line`, `নতুন লাইন`, `নেক্সট লাইন`, `নিউ লাইন`
  - **New paragraph (`\n\n`):** `new paragraph`, `next paragraph`, `নতুন প্যারাগ্রাফ`, `নেক্সট প্যারাগ্রাফ`, `নিউ প্যারাগ্রাফ`, `নতুন অনুচ্ছেদ`
  - **Delete last word:** `delete last word`, `শেষ শব্দ মুছো`, `শেষ শব্দটা মুছো`, `আগের শব্দ মুছো`
  - Prose-determiner guards protect everyday sentences like `একটা নতুন লাইন লিখব` or `add a new line here`.

---

## Live Dictation Playground & Calculator 2.0

- **Live Dictation Playground:** Open via **Settings → Patches → Rambler & Voice → Rambler Bangla & Voice → Live Dictation Playground** (or directly from the **Rambler Enhancements** Hub). Pick one of the 4 quick-test samples or type/paste any Bangla, Mixed, or English sentence to see 150 ms debounced live output, expand every pipeline stage's diff and latency, preview Bengali digits or search-bar mode, copy the output, or launch **1-tap Fix & Learn 2.0** (which defaults to whole-word boundaries and immediately re-runs the trace on save).
- **Calculator 2.0:** Enable under **Settings → Patches → Keyboard → Typing Tools & Gestures → Simple Calculator**. Type any inline expression such as `250 * 15%`, `2^10`, `1,250 + 750`, or Bengali numerals `৫০০ + ২৫০` to surface a floating suggestion pill right above the keyboard (tap equation or result to replace, or copy). Automatically adapts to pure-black **AMOLED Dark (#000000)** mode and stays strictly off in password, PIN, OTP, and incognito fields.

---

## Troubleshooting

- **Update takes 20–30 seconds after tapping Update:** Normal on Android 12–16 while Android verifies and optimizes an ~91 MB full keyboard package. Wait until Android finishes before reopening settings.
- **Where are AMOLED Dark, Hide launcher icon, and App Updates located?** **AMOLED Dark Keyboard (#000000)** (default OFF) is the first option inside **Settings → Patches → Keyboard → Appearance & Theme**, while **Hide launcher icon** and 1-tap **App Updates** live inside **Settings → Patches → System & Preferences** (and **Settings → About → App updates**).
- **Upgrading from `v37.0.0` with a cached offline model:** `v37.0.1+` (including `v44.1.0`) automatically removes any leftover `rambler-neural/` cache directory on startup, freeing the ~248 MB download with no manual action needed.
- **Signature conflict when installing over a previous build:** Builds signed with different keys cannot update in place. Export a backup first (**Settings → Patches → System & Preferences → Backup & Restore → Export everything (one tap)**), uninstall the mismatched build, install the new build, and import your backup.
- **Unexpected Bengali conversion or spelling:** Test the exact phrase inside **Live Dictation Playground** to see which stage modified it, or turn off **Bangla script correction** temporarily under **Rambler Bangla (engine & modes)**, then report a bug via [Issues](https://github.com/muhib-karim/Rambler-Bangla/issues/new/choose) (without attaching APKs, keystores, or personal data).
- **No Strip 2.0, Calculator 2.0, Auto-Punctuation, On-Device Bangla AI, or Auto-Learn in passwords/PINs/banking/MFS (or URLs for `/commands`):** Intentional fail-closed privacy protection (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING`, password/OTP/PIN input types, and expanded banking/MFS app guards), RAM-only Notification (OTP & Android 15 redacted filtering) and Accessibility (UI chrome & incognito browser filtering) guards, and Direct Boot CE-only isolation. Slash-command suggestions also ignore URLs (`https://...`) and mid-word slashes (`foo/bar`, `2026/12/05`), triggering only on standalone `/` tokens after whitespace or at the start of text.

---

## Legacy Gboard 18.3.1 standalone patcher

For historical standalone patching of Gboard `18.3.1.977415014 beta` (`arm64-v8a`), Rambler Bangla archives `legacy/standalone-patcher/dex_patch.py`, `legacy/fingerprints/gboard-18.3.1.json`, `legacy/extension-src/`, `legacy/rename/`, `legacy/fixtures/`, `legacy/tools-src/`, and `scripts/verify_apk.sh`:

```bash
bash scripts/bootstrap_tools.sh && source tools/tool-env.sh
mkdir -p build/ext-classes build/ext-dex
javac -d build/ext-classes \
  legacy/extension-src/com/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime.java
java -cp tools/r8-8.3.37.jar com.android.tools.r8.D8 --min-api 24 \
  --output build/ext-dex build/ext-classes/com/akshaykadam/pixelboard/extension/ramblerlite/*.class

python3 legacy/standalone-patcher/dex_patch.py analyze \
  --apk /path/to/gboard-18.3.1.apk --profile legacy/fingerprints/gboard-18.3.1.json
python3 legacy/standalone-patcher/dex_patch.py patch \
  --apk /path/to/gboard-18.3.1.apk --out /path/to/out.apk \
  --profile legacy/fingerprints/gboard-18.3.1.json --extension-dex build/ext-dex/classes.dex
scripts/verify_apk.sh single /path/to/out.apk --profile legacy/fingerprints/gboard-18.3.1.json
```

Exit codes for `dex_patch.py`: `0` on success, `2` on fail-closed abort (`FAIL-CLOSED ABORT: ...`, no APK written), `1` on invalid input/file error. Sign the unsigned output with your own key (or `MiniApkSigner` in `legacy/tools-src/`) before installing.
