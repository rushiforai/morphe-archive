# Gboard Rambler Enhancements

[![Add Source to Morphe](https://img.shields.io/badge/Morphe-Add%20Patch%20Source-4285F4?style=for-the-badge)](https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard)
[![Latest Release](https://img.shields.io/github/v/release/abotmaker/gboard-rambler-enhancements?style=for-the-badge&color=34A853)](https://github.com/abotmaker/gboard-rambler-enhancements/releases/latest)
[![Total Downloads](https://img.shields.io/github/downloads/abotmaker/gboard-rambler-enhancements/total?style=for-the-badge&color=FBBC05&label=Downloads)](https://github.com/abotmaker/gboard-rambler-enhancements/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=for-the-badge)](LICENSE)

Standalone [Morphe](https://morphe.software) patches for **Gboard Rambler** & **AI Rewrite V2**: **[Hex](https://github.com/anomalyco/hex)** custom waveforms, procedural dictation sounds, **AI Rewrite V2 saved prompts & optional BYOK Custom LLM API**, Material You M3 Expressive Settings Hub, and voice productivity tools. Stacks cleanly with **[GboardWu](https://github.com/jasonwu1994/Gboard-patches)** (`v5.0.0+` on Gboard `18.8.3` & `v4.5.0+` on `18.5.4`).

<p align="center">
  <img src="assets/rambler-hex-waveforms-demo.gif" alt="Hex waveform animations demo" width="840" />
</p>

<details open>
  <summary>v3.0.0 Showcase: AI Rewrite V2, Custom LLM API (BYOK) &amp; Material You Hub</summary>
  <p align="center">
    <img src="assets/rambler-v3-ai-rewrite-showcase.png" alt="Gboard Rambler Enhancements v3.0.0 AI Rewrite and BYOK showcase" width="840" />
  </p>
  <p align="center">
    <img src="assets/rambler-v3-byok-comparison.png" alt="Stock Gboard Server vs Custom LLM API BYOK comparison" width="840" />
  </p>
</details>

<details>
  <summary>Settings Hub, Smart Search Bars &amp; Spacebar Quick Access preview</summary>
  <p align="center">
    <img src="assets/rambler-settings-and-rules-showcase.png" alt="Rambler Enhancements settings and rules showcase" width="840" />
  </p>
</details>

<details>
  <summary>v2.0.0 Showcase: Custom Waveforms, Dictation Sounds &amp; Feature Overview</summary>
  <p align="center">
    <img src="assets/rambler-v2-waveforms-and-sounds.png" alt="Gboard Rambler Custom Waveforms and Dictation Sounds v2.0.0" width="840" />
  </p>
  <p align="center">
    <img src="assets/rambler-v2-features-showcase.png" alt="Gboard Rambler Enhancements v2.0.0 feature overview" width="840" />
  </p>
</details>

## Features (8 Patches)

| Patch | What it adds |
|---|---|
| **AI Write & Saved Prompts** | Fixes **"Describe your edit"** on Gboard 18.8.3 (compacted v10 prompt, `<DRAFT>` prefill & truncated draft recovery), adds a `☆` quick-save button and **1-tap saved prompt pills** on the AI Rewrite bar, lets you hide/restore built-in styles, and adds an optional 1-tap **Custom LLM API (BYOK)** backend with presets for **Groq free tier (~250-600 ms default)**, **Gemini (Free)**, **OpenRouter (Free)**, **OpenAI**, and local **Ollama** (direct API key links, live connection tester, Android Keystore AES-256-GCM encrypted per-provider keys excluded from backups, and automatic Gboard Server fallback with toast alert) |
| **Waveform Animation** | Hex Dot Scope & Android Wave *(listening)*, Flow / Pulse / Sweep *(processing)*, Insert Text **Commit Sweep** animation, live **Commit stage preview & 5 curated presets**, custom colors & glow tuning, plus opt-in **Dictation Sounds** *(5 procedural styles, Start & Commit cues, 3 volume tiers, headphones-only mode, Silent/Vibrate protection & stock beep preserved when OFF; requires Productivity Tools)* |
| **Productivity Tools** | **Minimize keyboard button** *(on by default: `⌄⌄` collapse, `⌨️` expand, `✕` cancel & dark/AMOLED contrast fix)*, **Survive screen rotation** *(on by default, 2.5s reconnect + opt-in clipboard rescue)*, **Material You Settings Hub** *(Monet colors, live search, Try Rambler sandbox, starter templates & History Undo)*, Long-press Spacebar trigger *(Smart Hybrid / Hold / Toggle)*, **Dictation Haptics** *(opt-in)*, **Auto-Learn From Fixes** *(opt-in Beta, with toast, review UI & cursor-drag fix)*, **Smart Search Bars** *(auto-strip trailing period including CJK/Hindi/Urdu `。`, `．`, `｡`, `।`, `۔` & per-app Auto-Search)*, Rambler toolbar button, Voice Send/Search, Snippets, Find & Replace, private Stats & History, Auto Retry, Longer Sessions & JSON Backup |
| **Custom Instructions** | Default, per-app & **per-language (BCP-47 locale)** prompts, starter templates, named rules, searchable app picker, disabled apps, per-app behavior overrides, and experimental **Prefer native Indic script** |
| **Personal Dictionary** | Live `MUSE_STATS` voice dictionary with add, `.txt` import/export, remove & clear, bidirectional sync with Gboard's native **"Remember corrected words"** switch, **Strict name & word guard**, and experimental **Dual-stream phonetic arbitration** |
| **Contact Names** | Auto-seeds up to 1,000 phone contacts into `MUSE_STATS` *(requires Personal Dictionary)* |
| **Cursor-Aware Editing** | Cursor/selection edits, **Smart cursor after mid-text edits** *(18.8+)*, **Keep transcript on undo** *(ping-pong "Full transcript" ↔ "Cleaned up")*, Re-select after edit *(off by default)*, and Append-only dictation |
| **App Context** | Shares active app name, input type & field hint with Rambler |

> Settings live at the top of **GboardWu Patches**, in **Gboard Settings → Voice typing → Rambler voice typing**, and via the **Rambler** toolbar icon.

## Quick Setup

1. Add both sources in **Morphe Manager** using the one-tap deep links:
   - **GboardWu:** [Add GboardWu to Morphe](https://morphe.software/add-source?github=jasonwu1994/Gboard-patches&name=GboardWu&app=com.google.android.inputmethod.latin&appName=Gboard)
   - **This pack:** [Add Gboard Rambler Enhancements to Morphe](https://morphe.software/add-source?github=abotmaker/gboard-rambler-enhancements&name=Gboard%20Rambler%20Enhancements&app=com.google.android.inputmethod.latin&appName=Gboard)
2. In **GboardWu**, enable **`Advanced Voice Typing`** *(required for Rambler)* and **`Writing Tools`** *(if you want AI Rewrite V2)*, plus any other GboardWu patches you want.
3. In **Gboard Rambler Enhancements**, select any of the 8 patches above *(don't also enable duplicate Rambler patches from another fork)*.

**Compatibility:** Verified on Gboard **`18.8.3.1022711984-release-arm64-v8a`** (standalone & with GboardWu `v5.0.0+`) and **`18.5.4.993608717-release-arm64-v8a`** (standalone & with GboardWu `v4.5.0+-4.7.x`). Newer builds are best-effort via dynamic fingerprinting. **Android 13+** required for Hex waveforms.

## FAQ & Troubleshooting

Running into issues with Writing Tools V2, BYOK API keys, Rambler speed or languages, on-device AICore/Gemini Nano, or work apps like Microsoft Teams? Check the **[FAQ & Troubleshooting Guide](TROUBLESHOOTING.md)**.

## Translations

Bundled UI languages currently include **English**, **Russian (`ru`)**, **Ukrainian (`uk`)** (contributed by `@MANCrimSon`), and partial **Traditional Chinese (`zh-Hant`)**, selectable from **Data & backup -> UI language** on the Settings Hub. Want to add another language? See [`TRANSLATING.md`](TRANSLATING.md) — you only need to add one XML file under `extensions/extension/src/main/settings-text/values-<locale>/` with no Java/Kotlin edits required.

## Feedback & Issues

If you find these patches useful, consider giving the repo a ⭐, and feel free to open an [issue](https://github.com/abotmaker/gboard-rambler-enhancements/issues) anytime for bug reports, improvements, or feature requests.

## Credits & License

- Waveforms & Auto-Learn From Fixes ported from [Hex by Anomaly](https://github.com/anomalyco/hex); Dictation Sounds concept & style themes inspired by Hex (MIT, see [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md))
- Rambler patches adapted from [`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches) · Built for [Morphe](https://morphe.software) & [GboardWu](https://github.com/jasonwu1994/Gboard-patches) · **[GPL v3.0](LICENSE)**
