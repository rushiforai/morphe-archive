<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/hero-banner.png"><source media="(prefers-color-scheme: light)" srcset="docs/assets/hero-banner.png"><img src="docs/banner.svg" alt="Rambler Bangla v44.4.2 — Offline Voice (Beta), On-Device Bangla AI (Qwen3), Localized Digits &amp; 70 Morphe 2.6 Patches for Gboard 18.5.4" width="100%"></picture></p>

<p align="center"><img src="docs/assets/install-banner.png" alt="Install Rambler Bangla — signed APK, Morphe patch, Obtainium auto-updates, and Orion Store" width="100%"></p>

<p align="center"><b>On-device 3-mode Bangla voice typing, a free-floating Voice Orb, and 70 fail-closed Morphe 2.6 patches for Gboard 18.5.4.</b></p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><b>Download APK</b></a> ·
  <a href="https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard"><b>Add to Morphe</b></a> ·
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.aidev2024.ramblerbangla%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmuhib-karim%2FRambler-Bangla%22%2C%22author%22%3A%22muhib-karim%22%2C%22name%22%3A%22Rambler%20Bangla%22%7D"><b>Add to Obtainium</b></a> ·
  <a href="https://orionstore.net/"><b>Orion Store</b></a> ·
  <a href="https://muhib-karim.github.io/Rambler-Bangla/"><b>Live Site</b></a>
</p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/github/v/release/muhib-karim/Rambler-Bangla?color=F6B13E&labelColor=0B192E" alt="Latest release"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases"><img src="https://img.shields.io/github/downloads/muhib-karim/Rambler-Bangla/total?label=Downloads&color=38BDF8&labelColor=0B192E" alt="Total Downloads"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/stargazers"><img src="https://img.shields.io/github/stars/muhib-karim/Rambler-Bangla?color=F6B13E&labelColor=0B192E" alt="GitHub Stars"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml/badge.svg" alt="Static suite"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/muhib-karim/Rambler-Bangla" alt="License: GPL-3.0"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/network/members"><img src="https://img.shields.io/github/forks/muhib-karim/Rambler-Bangla?style=for-the-badge&color=38BDF8&label=Forks" alt="GitHub Forks"></a>
  <a href="https://buymeacoffee.com/muhib.karim"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-Support-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=071222&labelColor=0B192E" alt="Buy Me a Coffee"></a>
</p>

> **`v44.4.2` (Production Complete)** for Gboard `18.5.4` (`arm64-v8a`), verified on Android 15. Runs 100% on-device by default with zero telemetry, zero required API keys, and zero APKs in git (core 3-mode Bangla voice typing needs zero downloads; **Offline Voice Mode** is clearly labeled **Beta** (`Offline (Beta)`) using upgraded `SayedShaun/bangla-zipformer-onnx` INT8 + automatic keyboard-language engine sync, **Auto Translation** works out-of-the-box via zero-key Google Translate or optional On-Device NMT packs with Undo-on-typing cleanup beside `⇄ <LANG>`, Bangla symbol/digit pads localize `১–৯, ০`, and full opt-in **On-Device Bangla AI (#191)** adds optional `llama.cpp b13510` + Apache-2.0 **Qwen3 0.6B/1.7B** GGUF downloads with opt-in RAM-only Notification/Accessibility context and writing-style injection; optional off-by-default BYOK AI sends text only if explicitly enabled).

## Install

Installs side-by-side alongside stock Gboard as `com.aidev2024.ramblerbangla` with its own **`র`** icon:

| Method | Best for | Link / steps |
| --- | --- | --- |
| **Signed APK** (recommended) | One-tap install | Download `RamblerBangla-v44.4.2-gboard-18.5.4-arm64-v8a.apk` from **[Releases](https://github.com/muhib-karim/Rambler-Bangla/releases/latest)**; future updates verify `SHA256SUMS.txt` in **Settings → About → App updates** |
| **Obtainium** | Automatic updates | **[One-tap add to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.aidev2024.ramblerbangla%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmuhib-karim%2FRambler-Bangla%22%2C%22author%22%3A%22muhib-karim%22%2C%22name%22%3A%22Rambler%20Bangla%22%7D)**, or add `https://github.com/muhib-karim/Rambler-Bangla` in Obtainium |
| **Morphe Manager** | Self-patching Gboard | **[Add patch source](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard)** (`patches-bundle.json`), pick Gboard `18.5.4.993608717-release-arm64-v8a`, tap **Patch**; or grab [`patches-44.4.2.mpp`](https://github.com/muhib-karim/Rambler-Bangla/releases/latest) |
| **Orion Store** | Community app catalog | **[Orion Store](https://orionstore.net/)** — patched-app listing submitted; pending catalog review |

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/badge/Download-Signed%20APK-F6B13E?style=for-the-badge&logo=android&logoColor=071222&labelColor=0B192E" alt="Download signed APK"></a>
  <a href="https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard"><img src="https://img.shields.io/badge/Add%20to-Morphe-38BDF8?style=for-the-badge&logo=github&logoColor=0B192E&labelColor=0B192E" alt="Add to Morphe"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.aidev2024.ramblerbangla%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmuhib-karim%2FRambler-Bangla%22%2C%22author%22%3A%22muhib-karim%22%2C%22name%22%3A%22Rambler%20Bangla%22%7D"><img src="https://img.shields.io/badge/Add%20to-Obtainium-34D399?style=for-the-badge&logo=android&logoColor=071222&labelColor=0B192E" alt="Add to Obtainium"></a>
  <a href="https://orionstore.net/"><img src="https://img.shields.io/badge/Orion%20Store-Catalog-8B5CF6?style=for-the-badge&logo=android&logoColor=FFFFFF&labelColor=0B192E" alt="Orion Store catalog"></a>
</p>

## 3-Keyboard Bangla Dictation

<p align="center"><img src="docs/assets/bangla-modes-waveforms.png" alt="Rambler Bangla v44.4.2 — 3-Mode On-Device Bangla Engine &amp; 56 Zero-Alloc Waveforms" width="100%"></p>

Enable **Rambler+** under **Settings → Voice typing** and keep just **3 keyboards** under **Languages** (`<1 ms` on-device, zero extra downloads):

| Active Keyboard | Mode | Output Example |
| --- | --- | --- |
| **`বাংলা (বাংলাদেশ)` · `বাংলা`** | **Pure Bangla** (`০-৯` / `0-9`) | `আজকে ৩টা ৩০ মিনিটে অফিসের মিটিং আছে।` |
| **`বাংলা (বাংলাদেশ)` · `abc → বাংলা`** | **Mixed Bangla + English** | `আজকে অফিসের GitHub update test করবো।` |
| **`English (US)` · `QWERTY`** | **Untouched Bypass** | `Ship the v40.16 release today.` |

## Features

<p align="center"><img src="docs/assets/orb-toolbar-showcase.png" alt="Rambler Bangla v44.4.2 — Reorderable Floating Voice Toolbar, Circular Orb with Auto-Hide Split Wings &amp; GTA 5 Radial Wheel" width="100%"></p>

| Area | Capabilities |
| --- | --- |
| **Offline Voice Mode (Beta) & Auto Translation** | Clearly marked **`Offline (Beta)`** (`BETA` badge & notice in Studio, Hub & Hex menu) inside the unified Rambler+ Floating Voice Toolbar, Circular Orb & clean waveform bar (`:offline_voice` worker, upgraded **`zipformer-bn-v2-int8`** `CC BY-SA 4.0`, **Parakeet English**, **Whisper Small Q5_1**, **`Auto (Follows keyboard)`** engine sync, live preview OFF by default); **Auto Translation** sits in its own top-level section with compact **`⇄ <LANG>`** + **`↺ Undo:`** clearance, Undo-on-typing/cursor-move dismiss & trailing-space revert, zero-key Google Translate, and optional On-Device NMT packs. |
| **On-Device Bangla AI (#191)** | Strictly opt-in (all toggles OFF by default): **`llama.cpp b13510`** + optional Apache-2.0 **Qwen3 0.6B** (`378 MB`) / **Qwen3 1.7B** (`1.03 GB`) GGUF downloads with Bangladeshi Bangla few-shot prompts, RAM-only `NotificationListenerService` (OTP + Android 15 redacted filtering), read-only `AccessibilityService` (UI chrome + incognito browser filtering), context-aware Bangla suggestions, personal writing-style injection, and expanded banking/MFS + OTP/PIN `EditorInfo` guards (plus zero-download 5-mode rewrite/summarize, 14-intent smart replies & `RBLM v5` suggestions). |
| **Voice Orb & AI Studio 2.0** | Free-drag Vertical/Horizontal Floating Toolbar (8 reorderable buttons, Full-Area Glow, customizable `⚙` Settings defaulting to Gboard Settings, `+ Langs` hold, Light/Dark/AMOLED theme sync, zero bottom popup), `58dp` Circular Orb with text-aware Auto-Hide Split Wings (`⌫` & `↵` Enter, same-cursor wake, `20%–95%` dim, side dock), `185 ms` GTA 5 wheel, **56 zero-alloc animations** (`29` Listening + `27` Processing incl. **15 Full-Area Studio styles** — 5 LED Matrix, 5 Luminous Plasma, 5 3D Particle Spheres/Orbits + Perplexity Liquid, Gemini plasma mesh, Claude Mini Clawd, Siri Aura, Liquid Glass, Dot Classic — browsed across 3 live visual tile galleries under **Voice animations** with 2×2 style/color combo cards), 5 procedural sounds, Bluetooth low-latency audio, and live EN & Bangla voice commands. |
| **Offline Bangla ML** | `150,887`-word BD lexicon, `RBLM v5` Context LM, `RBLR v2` (`16,412` loan repairs), Viterbi `RBCS v2` & `RBPN v2` CRFs, Spoken Bangla ITN, Live Dictation Playground, and Fix & Learn 2.0 in `14.43 MB` flat arrays (`<1 ms`, `0.00%` EN FP). |
| **Toolbar & QuickJS Scripting** | Second Toolbar Row, QuickJS-NG `v0.18` Snippets & Scripts (`34` Host APIs incl. interactive `showSingleChoice`/`showMultiChoice` pop-ups, `15` examples), Top-Row Horizontal Swipe with group selector, top-toolbar strip drag-to-remove & Legacy/Modern sync, Emoji Kitchen Browse, Unlimited Undo & Translate. |
| **Productivity & Typing** | Localized Bengali digits keypad (`১–৯, ০` on Bangla `?১২৩` → `১২৩৪`, preserving ASCII phone/PIN `LatinNumberKeyboard`), Personalized Strip 2.0 (`@`, `#`, `/snippets`, live macros), inline Calculator 2.0, flagship Pixel/S25 Language Model predictions ON by default, Per-App Autocorrect Disable, Unlimited Clipboard + drag reorder (`1–10` columns) + in-keyboard live clipboard search, Row Swipe Undo/Redo, Ridmik Spacebar swipe, and full opt-in SwiftKey Mode (1:1 strip Shift/Caps Lock cycling, Spacebar center commit/quick predict, Backspace suggestion undo, auto-cap "I", shortcuts & stats). |
| **Privacy, Theme & OTA** | Zero telemetry, fail-closed password/PIN/OTP/incognito/banking/MFS & Direct Boot CE isolation, AMOLED `#000000`, Frosted Glass, 1-tap JSON/ZIP backup, and `SHA256SUMS.txt`-verified in-app updates. |

<p align="center"><img src="docs/feature-showcase.svg" alt="Rambler Bangla v44.4.2 — 6-pillar visual feature overview" width="100%"></p>

<details>
<summary><b>Browse all 70 included Morphe 2.6 patches (Gboard 18.5.4)</b></summary>

- **Rambler Bangla (7):** `At-Mention & Email Strip Suggestions`, `Clipboard Drag-to-Reorder`, `Rambler Bangla Akkhor Keyboard Layout`, `Rambler Bangla Lite Script Policy`, `Rambler Bangla Phonetic & Multilingual Engine`, `Rambler Voice Toolbar`, `Row Swipe Undo & Redo`
- **PixelBoard v1.4.0 Dynamic Ports (4):** `Inline Spell Checker Chips`, `TalkBack Features Menu Fix`, `Unlimited Translate`, `Unlimited Undo History`
- **Dutch App Patches / `nl-morphe-patches` (3):** `AMOLED Dark Keyboard`, `Hidden Flags Override`, `Rambler Toolbar & Revert Extras`
- **Rambler Enhancements (7):** `Rambler App Context`, `Rambler Contact Names`, `Rambler Cursor-Aware Editing`, `Rambler Custom Instructions`, `Rambler Personal Dictionary`, `Rambler Productivity Tools`, `Rambler Waveform Animation`
- **Gboard Patches / GboardWu v4.7.0 (49):** `AI Writing Tools`, `Access Points menu style`, `Add Gboard Signature Bypass`, `Advanced Voice Typing`, `Backup & Restore`, `Change emoji size`, `Clipboard Custom Character Limit`, `Clipboard Enhancements`, `Close Proactive Suggestions`, `Custom Symbols`, `Custom Theme`, `Developer options`, `Dictionaries & Predictions`, `Emojis, stickers & GIFs Tab Order`, `Enable Inline Autofill Suggestions`, `Enable OCR / Scan Text`, `Enable accessibility layout`, `Enable cursor trackpad mode`, `Enable split keyboard`, `English QWERTY Up-Flick Uppercase`, `FTP Server`, `Floating Web Search`, `Frosted Glass`, `G Logo on Spacebar`, `Grammar Checker`, `Hide Long-Press Accents`, `Incognito Mode Toggle`, `Inline Suggestions`, `Key Shape Selection`, `Keypress Vibration Intensity Control`, `Latin Globe Key Ignore Interval`, `Long-Press Editing Shortcuts`, `Package Rename` (`com.aidev2024.ramblerbangla`), `Quick Insert`, `Rounded Keyboard Panel`, `Second Toolbar Row`, `Settings Homepage Override`, `Shift + Backspace Forward Delete`, `Simple Calculator`, `Snippets & Scripts`, `Stable Emoji Fast-Access Row`, `Swipe Down to Dismiss Keyboard`, `Toolbar Editing Buttons`, `Top Toolbar Item Count`, `Use Bluetooth Microphone`, `Web Clipboard`, `Zhuyin Bottom Row Key Sizes`, `Zhuyin Quick Traditional/Simplified Toggle`, `Zhuyin Slide Input` — full manifest in [`patches-list.json`](patches-list.json).

</details>

## Roadmap

**Status: Completed (`v44.4.2`, 2026-12-26)** — latest production release for Gboard `18.5.4`:

- **Customize Toolbar Items — Live Catalog Filtering ([`v44.4.2`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.4.2)):** Fixes phantom ON toggles in **Patches → Layout & Toolbar → Customize toolbar items** (`#266`): shows only actually registered access points (plus any already-hidden items so they can always be unhidden) and clarifies that optional Rambler items such as **Bangla AI** and **Voice Translate** appear once enabled in their own settings.
- **Native Full-Keyboard Clipboard Search & English AI Chip Guard ([`v44.4.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.4.1)):** Replaces the cramped v44.4.0 miniature keypad with Gboard's own `EditTextOnKeyboard` and `InputConnection`-provider swap: tapping Search closes the clipboard panel back to the full native keyboard, shows a scrollable results sheet directly above it, gives full Bangla composing, swipe, autocorrect, voice, and hold-backspace, and pastes tapped results directly into the host field. Also hardens the English-layout guard for Bangla AI smart replies and context chips (`#268`) across EN/BN pairing ON, non-US English, and `bn-XA`.
- **Inline Clipboard Search, Customize Toolbar Items & Clipboard Suggestion Contrast ([`v44.4.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.4.0)):** The clipboard Search button now opens a search bar, live scrollable results and a compact English/Bangla search keypad inside the keyboard area (no separate window). Adds per-item visibility switches for the toolbar and four-dot menu under Patches → Layout & Toolbar → Customize toolbar items, stops Frosted Glass dimming the clipboard suggestion pill/✕, and aligns the opt-in Ridmik-style spacebar swipe (80% width, switch on release).
- **Clipboard History Search & Gboard Theme Picker Marking ([`v44.3.2`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.3.2)):** Adds live clipboard history search from a Search button in the clipboard panel header (tap a result to copy it back to the clipboard), and syncs Gboard's theme picker checkmark with the active Rambler Day/Night theme slot so it marks the theme that is actually drawn.
- **SwiftKey Punctuation Isolation & Patch-Page Scroll Restore ([`v44.2.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.2.0)):** SwiftKey-mode punctuation presses no longer read the InputConnection unless Smart space trim or Auto-capitalize "I" is enabled, and space trimming finishes composing text before deleting a separator; Rambler patch-page scroll positions survive async re-renders and are restored after layout.
- **Offline Voice (Beta), Zipformer2 Bangla, Undo Fixes, Bengali Digits Keypad & Full On-Device Bangla AI ([`v44.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v44.1.0)):** Marks Offline Voice Mode clearly as **Beta** (`Offline (Beta)` selector, `BETA` badge & notice in Studio, Hub & Hex inline menu); upgrades Bangla Offline ASR to `SayedShaun/bangla-zipformer-onnx` INT8 (`zipformer-bn-v2-int8`, `CC BY-SA 4.0`) with **`Auto (Follows keyboard)`** engine sync; fixes Translation & AI Rewrite Undo chip auto-dismiss on typing/edits/cursor moves, trailing-space Undo revert, and compact `↺ Undo:` clearance beside `⇄ <LANG>`; localizes Bengali digits (`১–৯, ০`) on Bangla symbol/digit pads (`?১২৩` → `১২৩৪`) while keeping ASCII phone/PIN `LatinNumberKeyboard`; and completes Issue **`#191`** opt-in **On-Device Bangla AI** (`llama.cpp b13510` + Apache-2.0 **Qwen3 0.6B/1.7B** GGUF downloads, RAM-only Notification & read-only Accessibility context, context-aware Bangla suggestions, personal writing-style injection, and expanded banking/MFS + OTP/PIN guards).
- **Offline Voice Mode v2 Unlocked, Decoupled Auto Translation, On-Device Bangla AI v1 & 53% Overhaul ([`v42.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v42.0.0)):** Publicly unlocks **Offline Voice Mode v2** with 3 clear speech models (`Zipformer Bangla`, `Parakeet`, `Whisper Small Q5_1`), clean pill-free waveform header, isolated `:offline_voice` worker, live preview OFF by default + Flutter composing hygiene, and auto keyboard-language routing; decouples **Auto Translation** into its own top-level section with zero-key Google Translate fallback, optional On-Device NMT packs, Bengali Unicode retry, and a compact inline **`⇄ <LANG>`** badge beside the mic; adds strictly opt-in **On-Device Bangla AI v1 (#191)**; and compacts tracked source code by over 50% with full parity.
- **Offline Voice Mode Temporarily Gated as "Coming soon" & Auto-Rescue ([`v41.1.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v41.1.1)):** Keeps `Offline` visibly placed but grayed out and non-activatable as **Coming soon** in **Settings → Voice typing**, **Rambler Enhancements**, and the Translate sheet while Offline ASR, keyboard mic-icon switching, and unified Rambler+ Floating Voice Toolbar / Circular Orb UI parity are completed end-to-end; automatically rescues anyone previously set to `Offline` back to **Rambler+**; and removes the redundant 3-way mode selector inside Offline Studio plus the raw JSON runtime status dialog.
- **R8-Resilient Voice Typing Selector, Accessibility/RTL Polish & Multi-Surface Agentic QA ([`v41.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v41.1.0), [#206](https://github.com/muhib-karim/Rambler-Bangla/pull/206)):** Dynamically resolves obfuscated AndroidX/Gboard fields so **Settings → Voice typing → Offline** selects cleanly, gear taps work, and system Back returns cleanly; adds TalkBack switch labels, 48 dp touch targets, and RTL mirroring across Settings & Playground; closes mobile WebKit Web Clipboard menus on theme change; fixes `docs/index.html` 200%-zoom mobile overflow (`<=390px`) and 56-waveform copy parity; and adds cloud-only Playwright, Morphe CLI, and Android 15 KVM agentic UX E2E gates.
- **Unified Offline Voice Mode, Native `:offline_voice` ASR & On-Device INT8 NMT Translation ([`v41.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v41.0.0), [#200](https://github.com/muhib-karim/Rambler-Bangla/pull/200), [#201](https://github.com/muhib-karim/Rambler-Bangla/pull/201), [#202](https://github.com/muhib-karim/Rambler-Bangla/pull/202)):** Adds a 3-way Voice Typing selector (`Rambler+ · Standard · Offline`), isolated `:offline_voice` `sherpa-onnx v1.13.8` + `ONNX Runtime v1.28.2` inference service with 9 SHA-256-verified ASR/VAD model packs (Shobdo Ear/Sense, Silero VAD, Parakeet 110M/0.6B, SenseVoice, Whisper Tiny/Base), Anomaly Hex cleanup/styles + `.hexwords` + 2-strike learned fixes + Humming VAD chunk streaming, and **Universal Dictation Translation Mode** powered by 4 Apache-2.0 INT8 ONNX MarianMT packs (`38` languages + English pivot) across Offline, Rambler+, and Standard modes.

- **Automatic System Day/Night & Per-App Custom Themes + Separate Day-Mode Frosted Glass ([`v40.23.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.23.0), [#193](https://github.com/muhib-karim/Rambler-Bangla/issues/193)):** Adds opt-in independent Day (Light) and Night (Dark) slots under **Patches → Keyboard → Custom Theme** (Rboard catalog packs, direct `.zip` imports, installed `user_theme_*.zip` archives, Material You Dynamic/System presets, per-slot Key Borders, and Force Day / Force Night per-app overrides reacting live to system `uiMode`, `privateImeOptions`, and app rules) plus opt-in **Separate Day-mode transparency** controls in **Frosted Glass** to keep light-mode glass crisp.
- **Restored Suggestion-Strip Shift Cycling, Stale Hold Recovery & Shortcut Boundary Fix ([`v40.22.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.22.1)):** Fixes opt-in SwiftKey Shift-tap suggestion-strip cycling on Gboard 18.5.4 by arming Gboard's strip clear gate (`triggerNativeStripUpdateWithPendingFlag` / `Leyo.o`) before replacing 3-slot chips, clears wedged Shift-hold state on `MotionEvent.ACTION_DOWN` and Shift-chord Backspace before Typing Stats, and blocks mid-word Spacebar shortcut expansion.
- **Exact 1:1 SwiftKey Shift/Caps Lock Parity & Complete Opt-In SwiftKey Mode ([`v40.22.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.22.0)):** Fixes Caps Lock 1-tap unlock (`Keyboard.hasState(J)Z` + `0x60000000063L` clear mask), Auto-Cap (`0x20000000000L`), `DOUBLE_TAP`/`LONG_PRESS`/post-chord Shift handling, cursor-move invalidation, and Spacebar center-prediction commits; and adds individually toggleable opt-in **Quick prediction insert on Spacebar**, **Backspace undoes last suggestion**, **Auto-capitalize standalone "I"**, and **Spacebar shortcut expansion** + per-shortcut removal under **Patches → Keyboard → SwiftKey Mode**.
- **1:1 SwiftKey Suggestion-Strip Cycling (Opt-In) & Flagship Language Model Defaults ([`v40.21.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.21.0)):** Fixes opt-in **SwiftKey-style Shift** so all 3 live Gboard suggestions (`[ Left | *Center* | Right ]`) and next-word predictions stay intact and cycle `lower → Sentence case → ALL CAPS → lower` with live keyboard Shift/Caps Lock icon sync and Caps Lock persistence on tap; and enables reviewed flagship Pixel/S25 presets (`Delight`, `NWP` TFLite, `Key Correction` TFLite, `Grammar`, `SAFT`, `Lang-id`) by default under **Dictionaries & Predictions** (toggleable back to `APK default`).
- **Visual Voice Animations Studio & High-DPI Polish ([`v40.20.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.20.0)):** Replaced text lists in the **Voice animations** picker with live animated visual galleries across all 3 tiers (**Full-Area Studio (15)**, **AI Themes (5)**, **Classic & Stock**) + streamlined 2×2 style & color combination cards, renamed `"Hex"` out of user-facing tabs/labels (**Voice animations**, **Dot Scope**, **Dot Classic**, **Glow & motion tuning**), fixed high-DPI 3D sphere dot scaling & Plasma glow clouds, and stripped brand tints from neutral tile galleries.
- **Full-Area Dictation Animations & 3×5 Live Visual Studio ([`v40.19.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.19.0)):** Adds **15 new Full-Area Studio styles** across 3 families (**5×5 LED Pixel Matrix Grid**, **Luminous Blue-Violet Plasma Fields**, and **3D Dotted Particle Spheres & Orbital Gyros**, bringing the suite to **56 total styles**: `29` Listening + `27` Processing), expands edge-to-edge full-area glow across existing styles when Full-Area Glow is enabled, and adds a live **3×5 visual tile picker** synced across the dictation bar, Floating Voice Toolbar, Circular Orb, and perimeter borders with zero per-frame allocations.
- **75% Lighter Extension DEX, Zero-Copy `mmap` ML Cache & Pure-Java LAN FTP ([`v40.18.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.18.0)):** Trims extension DEX by **75.2%** (`17.25 MB` → `4.27 MB`, `-10.61 MB` patched APK DEX), moves ML/QuickJS/settings payloads out of DEX into compressed APK assets with CE-only `mmap` binary index caches (**3.95x–16.1x faster** cold load, **-54.4%** V40 real-ASR p95 latency), replaces 728 Apache FTPServer/MINA classes with pure-Java LAN FTP, and caches single-pass DEX scans with zero feature loss.
- **Optional Bangla (Bangladesh) Akkhor Layout ([`v40.17.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.17.0), [#172](https://github.com/muhib-karim/Rambler-Bangla/issues/172)):** Adds the two-page **Akkhor** layout (`11-11-9` rows + Shift & Backspace) under **Gboard → Languages → Bangla (Bangladesh)**, unchecked by default so existing users keep their stock layout until enabled.
- **Polished About Page & GitHub Issues Help ([`v40.15.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.15.0)–[`v40.16.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.16.0)):** **Settings → About** keeps stock Gboard rows and adds an ordered **Rambler Bangla** section (`Patch Version`, `Author`, `App updates`, `Buy Me a Coffee`); **Help & feedback** opens [GitHub Issues](https://github.com/muhib-karim/Rambler-Bangla/issues) directly.
- **Emoji Row In Every App & Stable Fast-Access Row ([`v40.13.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.13.0)–[`v40.14.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.14.1)):** Adds a `Show in all apps` switch under **Gboard → Emoji, Stickers & GIFs → emoji fast access row** lifting the messaging whitelist, keeps the strip mounted across language switches (Gboard `qvt` pref fix), and shows the installed version on Gboard's first settings page.

<p align="center"><a href="https://github.com/muhib-karim/Rambler-Bangla/releases"><img src="docs/stats-card.svg" alt="Rambler Bangla Live GitHub Traction" width="100%"></a></p>

<details>
<summary><b>Earlier releases (v40.12.0 → v37.1.0) &amp; star history</b></summary>

- **[`v40.10.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.10.0) – [`v40.12.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.12.0):** AI Studio 2.0, customizable `⚙` Settings, top-toolbar drag-remove, restored Top-Row Horizontal Swipe + group selector, and QuickJS interactive pop-ups.
- **[`v40.6.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.6.0) – [`v40.9.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.9.0):** AI Brand Studio, Auto-Hide Split Wings with same-cursor wake, dim slider, side-dock handle, drag-reorder toolbar, and Android 15 KVM E2E gates.
- **[`v40.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.0.0) – [`v40.5.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.5.0):** 68-patch Morphe 2.6.0 suite (GboardWu `v4.7.0`, QuickJS `v0.18`, PixelBoard `v1.4.0`), Floating Voice Toolbar/Orb/GTA 5 wheel, Bluetooth low-latency audio, Ridmik Spacebar swipe, SHA-256 OTA.
- **[`v37.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0) – [`v39.0.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v39.0.1):** 57% lower ML heap (`14.43 MB`), `RBLM v5`, `RBLR v2`, Viterbi `RBCS v2` / `RBPN v2`, Strip 2.0, Calculator 2.0, Live Dictation Playground, 6,726-case benchmarks. Full log: [`CHANGELOG.md`](CHANGELOG.md).

Stats card auto-refreshed daily via [`.github/workflows/update-stats.yml`](.github/workflows/update-stats.yml) (zero user tracking).

[![Star History Chart](https://api.star-history.com/svg?repos=muhib-karim/Rambler-Bangla&type=Date&theme=dark)](https://www.star-history.com/#muhib-karim/Rambler-Bangla&Date)

</details>

<details>
<summary><b>Technical Reference — Settings Map, Architecture, Safety, CI, Build &amp; FAQ</b></summary>

### Where Settings Live

| Menu | Controls |
| --- | --- |
| **Patches → Keyboard** | Appearance & Theme (AMOLED `#000000`, Frosted Glass, Emoji Kitchen), Layout & Toolbar (Second Row, Access Points), Typing Tools (Per-App Autocorrect, Snippets & Scripts, Calculator 2.0, Row Swipe, Unlimited Undo/Translate), Personalized Strip 2.0, SwiftKey Mode |
| **Patches → Rambler & Voice** | Rambler+ Hub, Floating Voice Toolbar & Orb, Waveform & Orb Animations, Custom Instructions, AI & Voice Input (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic, Bluetooth Earbuds Audio), Language Models |
| **Patches → Clipboard & Sharing** | Unlimited Clipboard, drag-to-reorder clips, Custom Columns (`1–10`), Web Clipboard, LAN FTP |
| **Patches → System & Preferences** | Hide launcher icon, 1-tap App Updates, Backup & Restore, Help & feedback, Developer Options |
| **Voice typing → Rambler+ → Enhancements** | Voice Mode (`Rambler+ · Standard · Offline (Beta)`), **Offline Voice Studio** (`BETA` badge, 3-model ASR incl. `zipformer-bn-v2-int8` + `Auto (Follows keyboard)` + Essentials + collapsed Advanced), **Auto Translation** (separate top-level section, inline `⇄ <LANG>` + `↺ Undo:` clearance & optional NMT packs), **On-Device Bangla AI** (opt-in `#191`: Qwen3 0.6B/1.7B GGUF, RAM-only Notification/Accessibility context, Rewrite/Summarize, Smart Replies, Context Suggestions & CE Style Profile), 3-Mode Bangla Engine, ITN & Auto-Punct, Live Dictation Playground, 56 Waveforms (3×5 Full-Area Studio), 5 Dictation Sounds, Voice Commands, Fix & Learn 2.0, Insights 2.0 |

### How it works

```mermaid
flowchart LR
    APK[/"Stock Gboard APK<br/>(18.5.4 Morphe · 18.3.1 Legacy)"/] --> G
    PROF[("SHA-256 Fingerprints &amp;<br/>Dynamic Target Bindings")] --> G
    G["1 · Fingerprint guard<br/>hash sweep · method anchors · dataflow trace"]
    G -->|exact match| P["2 · Smali patch<br/>Morphe 2.6 bytecode &amp; resource patches (70)"]
    G -. any miss .-> STOP(["FAIL-CLOSED ABORT · no output written"])
    JAVA["Policy &amp; Orthography Runtime<br/>(150k Lexicon · RBLM v5 · RBLR v2 · RBCS/RBPN v2)"] -->|Gradle / d8| R
    P --> R["3 · Policy runtime<br/>conflict-free .rve extensions"]
    R --> V["4 · Verify<br/>apksigner · zipalign · lint · JADX · CI"]
    V --> OUT[/"Signed APK<br/>maintainer key or your key"/]
```

Full blueprint: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

### Safety: fail-closed by design

- **Exact target or abort:** Unsupported or pre-patched Gboard APKs abort cleanly with zero partial output.
- **Sensitive-field & CE isolation:** Bangla processing, Strip 2.0, Calculator 2.0, Auto-Learn, and history are disabled in password, PIN, OTP, and incognito fields; PII stays strictly in Direct Boot CE storage.
- **Zero telemetry & verified OTA:** Zero analytics or text uploads. Updates talk only to official `github.com/muhib-karim/Rambler-Bangla` release URLs with exact `SHA256SUMS.txt` verification ([`SECURITY.md`](SECURITY.md)).

### Device-free CI

| Suite | Scope |
| --- | --- |
| **265 Python unit tests** (`tests/python/`) | Patcher helpers, AXML UTF-16 safety, ML table sync, V37–V40 scorers, stats card, Orb, Akkhor &amp; Bangla currency E2E guards, release parity, store-sync contracts &amp; homepage contracts |
| **6,726-Case Benchmarks** (`V37`–`V40`) | `46/46` hard gates (`0.00%` pure-English FP, `100%` NFC/idempotent, `<1 ms` mean) + 3,150 fuzz & 1,600 idempotency tests |
| **Static suite, 22 checks** (`tests/run_tests.sh`) | 51 JVM assertions, fixture APK build, fail-closed negative tests, v2 signing & `verify_apk.sh` |
| **Morphe & Android Extensions** (`./gradlew`) | Capability wiring, `:patches:test`, Robolectric suites, Android Lint, `.mpp` packaging |
| **Android 15 KVM Release Gates** (`workflow_dispatch` / `workflow_call`) | Maintainer-dispatched pre-publish emulator verification (`android-smoke.yml`, `orb-e2e.yml`) |

### Build from source

Requires **JDK 21**, **Android SDK 35/36**, **Python 3.11+**, and GitHub Packages credentials (`GITHUB_ACTOR` + `GITHUB_TOKEN`) for `app.morphe.patches:2.1.2`:

```bash
git clone https://github.com/muhib-karim/Rambler-Bangla.git && cd Rambler-Bangla
python3 -W default -m unittest discover -s tests/python -v
bash .github/scripts/ci_gate_selftest.sh && bash .github/scripts/url_allowlist_selftest.sh
./gradlew --no-daemon \
  :extensions:extension:syncExtension \
  :extensions:calculator:testDebugUnitTest :extensions:calculator:syncExtension \
  :extensions:rambler-enhancements:testDebugUnitTest :extensions:rambler-enhancements:lintDebug :extensions:rambler-enhancements:syncExtension \
  :patches:verifyGboardCapabilityWiring :patches:test :patches:buildAndroid generatePatchesList
```

Archived legacy Gboard `18.3.1` tooling lives under `legacy/` (`legacy/standalone-patcher/`, `legacy/extension-src/`, `legacy/rename/`, `legacy/fixtures/`, `legacy/fingerprints/`, `legacy/tools-src/`): [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md#legacy-gboard-1831-standalone-patcher).

### Official releases & source-only repository

This **git repository is strictly source-only** — it contains **zero APKs**, DEX dumps, model weights, or signing keys. Signed releases publish `RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`, `patches-<version>.mpp`, and `SHA256SUMS.txt` on GitHub Releases. Independent open-source project (`GNU GPL v3.0`, [`LICENSE`](LICENSE)); **not affiliated with Google LLC**, Microsoft SwiftKey, or Morphe.

### FAQ

- **Need an API key or model download?** No for core 3-mode Bangla voice typing — `RBLM v5`, `RBLR v2`, `RBCS v2`, and `RBPN v2` run 100% on-device immediately after install with zero downloads or API keys. **Offline Voice Mode** is live in **`v44.1.0`** as **`Offline (Beta)`** inside the unified Rambler+ Floating Voice Toolbar & Circular Orb interface (optional SHA-256-verified ASR/NMT packs including `zipformer-bn-v2-int8`), and optional **On-Device Bangla AI (#191)** supports user-downloaded **Qwen3 0.6B/1.7B** GGUF packs via `llama.cpp b13510`.
- **How do I update without losing my dictionary?** Use **Settings → About → App updates** (allow 20–30 s while Android optimizes the ~91 MB package).
- **Do I need `Bangla (Latin)` enabled?** No — keep only `English (US)`, `বাংলা`, and `abc → বাংলা`.
- **Where are AMOLED Dark and Hide launcher icon?** **Patches → Keyboard → Appearance & Theme** and **Patches → System & Preferences**.

</details>


## Support

<p align="center">
  If <strong>Rambler Bangla</strong> saves you time, consider supporting ongoing development:
</p>
<p align="center">
  <a href="https://buymeacoffee.com/muhib.karim" target="_blank" rel="noopener noreferrer">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="48">
  </a>
</p>
## Links

[Website](https://muhib-karim.github.io/Rambler-Bangla/) · [Releases](https://github.com/muhib-karim/Rambler-Bangla/releases) · [Buy Me a Coffee](https://buymeacoffee.com/muhib.karim) · [`CHANGELOG.md`](CHANGELOG.md) · [`USER_GUIDE.md`](docs/USER_GUIDE.md) · [`ARCHITECTURE.md`](docs/ARCHITECTURE.md) · [`SIDE-BY-SIDE.md`](docs/SIDE-BY-SIDE.md) · [`RELEASING.md`](docs/RELEASING.md) · [`LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md) · [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`SECURITY.md`](SECURITY.md)

**Licence & Credits (`GNU GPL v3.0`):** Built on [Morphe](https://morphe.software) `2.6.0` (GPL-3.0 + §7c), integrating [Gboard Patches](https://github.com/jasonwu1994/Gboard-patches) `v4.7.0`, [Gboard Rambler Enhancements](https://github.com/abotmaker/gboard-rambler-enhancements) `v2.0`, [`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches), [PixelBoard](https://github.com/Akshayykadam/PixelBoard) `v1.4.0`, [Hex by Anomaly](https://github.com/anomalyco/hex), [QuickJS-NG](https://github.com/quickjs-ng/quickjs) `v0.18.0`, [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) `v1.13.8`, [ONNX Runtime](https://github.com/microsoft/onnxruntime) `v1.28.2`, [Humming Keyboard](https://github.com/muhib-karim/humming-keyboard), and [Shobdo](https://github.com/muhib-karim/shobdo). Full notices: [`ATTRIBUTION.md`](ATTRIBUTION.md), [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), [`LICENSE`](LICENSE). Not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
