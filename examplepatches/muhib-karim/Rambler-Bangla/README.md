<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/hero-banner.png"><source media="(prefers-color-scheme: light)" srcset="docs/assets/hero-banner.png"><img src="docs/banner.svg" alt="Rambler Bangla v40.12.0 — Floating Voice Orb, 3-Mode On-Device Bangla Dictation &amp; 68 Morphe 2.6 Patches for Gboard 18.5.4" width="100%"></picture></p>

<p align="center"><b>On-device Bangla voice typing, a free-floating Voice Orb &amp; 68 fail-closed Morphe 2.6 patches for Gboard 18.5.4.</b></p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/badge/Download-v40.12.0%20APK-F6B13E?style=for-the-badge&logo=android&logoColor=071222&labelColor=0B192E" alt="Download v40.12.0 Signed APK"></a>
  <a href="https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard"><img src="https://img.shields.io/badge/Morphe-Add%20Source-3B82F6?style=for-the-badge&logo=android&logoColor=white&labelColor=0B192E" alt="Add Patch Source to Morphe"></a>
  <a href="https://muhib-karim.github.io/Rambler-Bangla/"><img src="https://img.shields.io/badge/Website-Live%20Docs-34D399?style=for-the-badge&logoColor=071222&labelColor=0B192E" alt="Live Project Site"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Status-Completed-34D399?labelColor=0B192E" alt="Project Status: Completed">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/github/v/release/muhib-karim/Rambler-Bangla?color=F6B13E&labelColor=0B192E" alt="Latest release"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases"><img src="https://img.shields.io/github/downloads/muhib-karim/Rambler-Bangla/total?label=Downloads&color=38BDF8&labelColor=0B192E" alt="Total Downloads"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/stargazers"><img src="https://img.shields.io/github/stars/muhib-karim/Rambler-Bangla?color=F6B13E&labelColor=0B192E" alt="GitHub Stars"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml/badge.svg" alt="Static test suite"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/muhib-karim/Rambler-Bangla" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="#install"><b>Install</b></a> ·
  <a href="#floating-voice-toolbar-orb--gta-5-wheel"><b>Voice Orb</b></a> ·
  <a href="#3-keyboard-bangla-dictation"><b>3-Mode Bangla</b></a> ·
  <a href="#features"><b>Features</b></a> ·
  <a href="#roadmap"><b>Status</b></a> ·
  <a href="#links"><b>Docs</b></a>
</p>

> **Project Status — Completed (`v40.12.0`):** Feature-complete production release for Gboard `18.5.4` (`arm64-v8a`), signed and verified live on Android 15. Runs on-device by default with zero telemetry, zero required API keys, and zero APKs in git (optional off-by-default AI text polish can send committed text to Gemini or OpenAI only if explicitly enabled and configured).

---

## Install

Installs side-by-side alongside stock Gboard as `com.aidev2024.ramblerbangla` (own **`র`** icon):

- **Signed APK (recommended):** Download `RamblerBangla-v40.12.0-gboard-18.5.4-arm64-v8a.apk` from **[Releases](https://github.com/muhib-karim/Rambler-Bangla/releases/latest)** and install. Future updates verify `SHA256SUMS.txt` in 1 tap under **Settings → About → App updates**.
- **Self-patch via Morphe Manager:** Add **[this patch source](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard)** (`patches-bundle.json`), select official Gboard `18.5.4.993608717-release-arm64-v8a`, and tap **Patch**.

---

## Floating Voice Toolbar, Orb & GTA 5 Wheel

<p align="center">
  <img src="docs/assets/orb-toolbar-showcase.png" alt="Rambler Bangla v40.12.0 — Reorderable Floating Voice Toolbar, Circular Orb with Auto-Hide Split Wings &amp; GTA 5 Radial Wheel" width="100%">
</p>

| Control | Capabilities |
| --- | --- |
| **Floating Toolbar** | Free-drag Vertical/Horizontal pill, 8 drag-reorderable buttons, **Full-Bar Toolbar Glow**, customizable **`⚙` Settings** (defaults to Gboard Settings), `+ Langs` hold shortcut, Light/Dark/AMOLED theme sync, zero bottom popup. |
| **Circular Orb (`58dp`)** | Instant tap-to-dictate, color-coded **`MIX` / `বাংলা` / `EN`** badge, text-aware Auto-Hide Split Wings (**`⌫`** & **`↵` Enter**) with same-cursor tap wake, `20%–95%` idle dim slider, and swipe-to-edge side dock. |
| **AI Studio 2.0 (26 Styles)** | 1-tap studio packs (**Perplexity Liquid** + 3D particle orb, **Google Gemini** plasma mesh, **Claude** Mini Clawd, **Siri Aura**, **Liquid Glass**, **Hex Classic**) — mix any animation with any color theme. |
| **GTA 5 Wheel & Voice Edits** | Hold `185 ms` for top-split **Toolbar / Settings**, Full Keyboard, zero-flash language switching, optional **`↩ Undo` / `↵ Enter`**, plus hands-free EN & Bangla voice commands (`"undo"`, `"পাঠিয়ে দাও"`, `"নতুন লাইন"`). |

---

## 3-Keyboard Bangla Dictation

<p align="center">
  <img src="docs/assets/bangla-modes-waveforms.png" alt="Rambler Bangla v40.12.0 — 3-Mode On-Device Bangla Engine &amp; 26 Zero-Alloc Waveforms" width="100%">
</p>

Enable **Rambler+** under **Settings → Voice typing** and keep just **3 keyboards** under **Languages** (`<1 ms` on-device, zero extra downloads):

| Active Keyboard | Mode | Output Example |
| --- | --- | --- |
| **`বাংলা (বাংলাদেশ)` · `বাংলা`** | **Pure Bangla** (`০-৯` / `0-9`) | `আজকে ৩টা ৩০ মিনিটে অফিসের মিটিং আছে।` |
| **`বাংলা (বাংলাদেশ)` · `abc → বাংলা`** | **Mixed Bangla + English** | `আজকে অফিসের GitHub update test করবো।` |
| **`English (US)` · `QWERTY`** | **Untouched Bypass** | `Ship the v40.11 release today.` |

---

## Features

<p align="center">
  <img src="docs/feature-showcase.svg" alt="Rambler Bangla v40.12.0 — 6-pillar visual feature overview" width="100%">
</p>

| Area | Highlights |
| --- | --- |
| **Voice & Visuals** | Floating Toolbar & Circular Orb, 1-Tap AI Studio 2.0 (26 zero-alloc animations + 5 procedural sounds), Bluetooth low-latency audio, custom instructions, Fix & Learn 2.0, Live Dictation Playground. |
| **Offline Bangla ML** | `150,887`-word BD lexicon, `RBLM v5` Context LM, `RBLR v2` loan repairs, `RBCS v2` & `RBPN v2` Viterbi CRFs, Spoken Bangla ITN — all in `14.43 MB` flat arrays (`<1 ms`, `0.00%` EN FP). |
| **Toolbar & Scripting** | Second Toolbar Row, QuickJS-NG `v0.18` Snippets & Scripts (`34` APIs incl. interactive radio/checkbox pop-ups), restored **Top-Row Horizontal Swipe**, top-toolbar strip drag-to-remove & live Legacy/Modern sync, Emoji Kitchen Browse, Unlimited Undo & Translate. |
| **Productivity & Typing** | Personalized Strip 2.0 (`@`, `#`, `/snippets`, live macros), inline Calculator 2.0, Per-App Autocorrect Disable, Unlimited Clipboard + drag reorder, Row Swipe Undo/Redo, Ridmik Spacebar swipe, opt-in SwiftKey Mode. |
| **Privacy & OTA** | Zero telemetry, fail-closed password/PIN/OTP/incognito & Direct Boot CE isolation, AMOLED `#000000`, 1-tap JSON/ZIP backup, and `SHA256SUMS.txt`-verified in-app updates. |

<details>
<summary><b>Browse all 68 included Morphe 2.6 patches (Gboard 18.5.4)</b></summary>

- **Rambler Bangla (6):** `At-Mention & Email Strip Suggestions`, `Clipboard Drag-to-Reorder`, `Rambler Bangla Lite Script Policy`, `Rambler Bangla Phonetic & Multilingual Engine`, `Rambler Voice Toolbar`, `Row Swipe Undo & Redo`
- **PixelBoard v1.4.0 Dynamic Ports (4):** `Inline Spell Checker Chips`, `TalkBack Features Menu Fix`, `Unlimited Translate`, `Unlimited Undo History`
- **Dutch App Patches / `nl-morphe-patches` (3):** `AMOLED Dark Keyboard`, `Hidden Flags Override`, `Rambler Toolbar & Revert Extras`
- **Rambler Enhancements (7):** `Rambler App Context`, `Rambler Contact Names`, `Rambler Cursor-Aware Editing`, `Rambler Custom Instructions`, `Rambler Personal Dictionary`, `Rambler Productivity Tools`, `Rambler Waveform Animation`
- **Gboard Patches / GboardWu v4.7.0 (48):** `AI Writing Tools`, `Access Points menu style`, `Add Gboard Signature Bypass`, `Advanced Voice Typing`, `Backup & Restore`, `Change emoji size`, `Clipboard Custom Character Limit`, `Clipboard Enhancements`, `Close Proactive Suggestions`, `Custom Symbols`, `Custom Theme`, `Developer options`, `Dictionaries & Predictions`, `Emojis, stickers & GIFs Tab Order`, `Enable Inline Autofill Suggestions`, `Enable OCR / Scan Text`, `Enable accessibility layout`, `Enable cursor trackpad mode`, `Enable split keyboard`, `English QWERTY Up-Flick Uppercase`, `FTP Server`, `Floating Web Search`, `Frosted Glass`, `G Logo on Spacebar`, `Grammar Checker`, `Hide Long-Press Accents`, `Incognito Mode Toggle`, `Inline Suggestions`, `Key Shape Selection`, `Keypress Vibration Intensity Control`, `Latin Globe Key Ignore Interval`, `Long-Press Editing Shortcuts`, `Package Rename` (`com.aidev2024.ramblerbangla`), `Quick Insert`, `Rounded Keyboard Panel`, `Second Toolbar Row`, `Settings Homepage Override`, `Shift + Backspace Forward Delete`, `Simple Calculator`, `Snippets & Scripts`, `Swipe Down to Dismiss Keyboard`, `Toolbar Editing Buttons`, `Top Toolbar Item Count`, `Use Bluetooth Microphone`, `Web Clipboard`, `Zhuyin Bottom Row Key Sizes`, `Zhuyin Quick Traditional/Simplified Toggle`, `Zhuyin Slide Input` — full manifest in [`patches-list.json`](patches-list.json).

</details>

---

## Live Traction & Popularity

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases"><img src="docs/stats-card.svg" alt="Rambler Bangla Live GitHub Traction" width="100%"></a>
</p>

<details>
<summary><b>Star history &amp; stats workflow</b></summary>

Auto-refreshed daily and on every release via [`.github/workflows/update-stats.yml`](.github/workflows/update-stats.yml) (zero user tracking).

[![Star History Chart](https://api.star-history.com/svg?repos=muhib-karim/Rambler-Bangla&type=Date&theme=dark)](https://www.star-history.com/#muhib-karim/Rambler-Bangla&Date)

</details>

---

## Roadmap

**Project Status: Completed (`v40.12.0` — 2026-12-10)** — Final production milestone for Gboard `18.5.4`:

- **Top-Row Horizontal Swipe & Group Selector:** Opt-in classic swipe across the top key row (`STOCK ↔ CUSTOM`) bound to any chosen action group (defaults to **`Default`**, or **`All groups (first 10)`**) alongside the **Snippets & Scripts** toolbar panel, plus non-destructive **`+ Add as new action`** in Examples.
- **Interactive Script Pop-ups (`34` Host APIs, `15` Examples):** Native radio (`showSingleChoice`) and checkbox (`showMultiChoice`) pickers with multi-step chaining over the keyboard.
- **AI Studio 2.0, Customizable `⚙` Settings & Strip Drag-Remove:** 26 zero-alloc animations (Perplexity Liquid, Gemini plasma mesh, Claude Mini Clawd, Siri Aura, Liquid Glass), Gboard Settings default, and full top-toolbar strip drag-to-remove.

Full release log: [`CHANGELOG.md`](CHANGELOG.md).

<details>
<summary><b>Release archive (v40.11.0 → v37.1.0)</b></summary>

- **[`v40.11.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.11.0):** Restored classic Top-Row Horizontal Swipe (Glide-Typing-safe) alongside Snippets & Scripts, plus QuickJS `showSingleChoice` / `showMultiChoice` interactive selection pop-ups (`34` Host APIs, `15` Examples).
- **[`v40.10.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.10.0):** AI Studio 2.0 (Perplexity Liquid + 3D particle orb, Gemini plasma mesh, Siri Aura, Liquid Glass, Full-Bar Glow), customizable `⚙` Settings target, and restored top-toolbar strip drag-to-remove.

- **[`v40.9.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.9.0):** AI Brand Studio (1-tap Gemini/Claude/Perplexity themes + animated Orb centerpieces), unified `Enter` (`↵`) naming, same-cursor tap wake for auto-hidden split wings.
- **[`v40.8.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.8.0):** Orb Mode 3.0 — Auto-hide Split Wings default, top-split Toolbar + Settings wheel, `20%–95%` dim slider, drag-to-reorder toolbar buttons, `+ Langs` hold shortcut.
- **[`v40.6.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.6.0) – [`v40.7.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.7.0):** Smart Dynamic Split Wings, swipe-to-edge side-dock handle, live Android 15 KVM emulator verification.
- **[`v40.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.1.0) – [`v40.5.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.5.0):** Floating Voice Toolbar, Circular Orb, GTA 5 wheel, Bluetooth low-latency audio, Ridmik Spacebar swipe, Per-App Autocorrect Disable, rate-limit-proof SHA-256 OTA.
- **[`v40.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.0.0):** 68-patch Morphe 2.6.0 flagship — GboardWu `v4.7.0`, QuickJS `v0.18`, PixelBoard `v1.4.0`, `abotmaker v2.0`, Emoji Kitchen Browse.
- **[`v37.1.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0) – [`v39.0.1`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v39.0.1):** 57% lower ML heap (`14.43 MB`), `RBLM v5`, `RBLR v2`, Viterbi `RBCS v2` / `RBPN v2`, Strip 2.0, Calculator 2.0, Live Dictation Playground, 6,726-case benchmarks.

</details>

---

<details>
<summary><b>Technical Reference — Settings Map, Architecture, Safety, CI, Build &amp; FAQ</b></summary>

### Where Settings Live

| Menu | Controls |
| --- | --- |
| **Patches → Keyboard** | Appearance & Theme (AMOLED `#000000`, Frosted Glass, Emoji Kitchen), Layout & Toolbar (Second Row, Access Points), Typing Tools (Per-App Autocorrect, Snippets & Scripts, Calculator 2.0, Row Swipe, Unlimited Undo/Translate), Personalized Strip 2.0, SwiftKey Mode |
| **Patches → Voice & Smart Input** | Rambler+ Hub, Floating Voice Toolbar & Orb, Waveform & Orb Animations, Custom Instructions, Bluetooth Earbuds Audio, Language Models |
| **Patches → Clipboard & Sharing** | Unlimited Clipboard, drag-to-reorder clips, Custom Columns (`1–10`), Web Clipboard, LAN FTP |
| **Patches → System & Preferences** | Hide launcher icon, 1-tap App Updates, Backup & Restore, Developer Options |
| **Voice typing → Rambler+ → Enhancements** | 3-Mode Bangla Engine, ITN & Auto-Punct, Live Dictation Playground, 26 Waveforms, 5 Dictation Sounds, Voice Commands, Fix & Learn 2.0, Insights 2.0 |

### How it works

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

Full blueprint: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

### Safety: fail-closed by design

- **Exact target or abort:** Unsupported or pre-patched Gboard APKs abort cleanly with zero partial output.
- **Sensitive-field & CE isolation:** All Bangla processing, Strip 2.0, Calculator 2.0, Auto-Learn, and history are disabled in password, PIN, OTP, and incognito fields; PII stays strictly in Direct Boot CE storage.
- **Zero telemetry & verified OTA:** Zero analytics or text uploads. Updates talk only to official `github.com/muhib-karim/Rambler-Bangla` release URLs with exact `SHA256SUMS.txt` verification ([`SECURITY.md`](SECURITY.md)).

### Device-free CI

| Suite | Scope |
| --- | --- |
| **209 Python unit tests** (`tests/python/`) | Patcher helpers, AXML UTF-16 safety, ML table sync, V37–V40 scorers, stats card, Orb E2E guards, release parity & homepage contracts |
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

Legacy Gboard `18.3.1` instructions: [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md#legacy-gboard-1831-standalone-patcher).

### Official releases & source-only repository

This **git repository is strictly source-only** — it contains **zero APKs**, DEX dumps, model weights, or signing keys. Signed releases publish `RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`, `patches-<version>.mpp`, and `SHA256SUMS.txt` on GitHub Releases. Independent open-source project (`GNU GPL v3.0`, [`LICENSE`](LICENSE)); **not affiliated with Google LLC**, Microsoft SwiftKey, or Morphe.

### FAQ

- **Need an API key or model download?** No — everything runs 100% on-device immediately after install.
- **How do I update without losing my dictionary?** Use **Settings → About → App updates** (allow 20–30 s while Android optimizes the ~91 MB package).
- **Do I need `Bangla (Latin)` enabled?** No — keep only `English (US)`, `বাংলা`, and `abc → বাংলা`.
- **Where are AMOLED Dark and Hide launcher icon?** **Patches → Keyboard → Appearance & Theme** and **Patches → System & Preferences**.

</details>

---

## Links

[Website](https://muhib-karim.github.io/Rambler-Bangla/) · [Releases](https://github.com/muhib-karim/Rambler-Bangla/releases) · [`CHANGELOG.md`](CHANGELOG.md) · [`USER_GUIDE.md`](docs/USER_GUIDE.md) · [`ARCHITECTURE.md`](docs/ARCHITECTURE.md) · [`SIDE-BY-SIDE.md`](docs/SIDE-BY-SIDE.md) · [`RELEASING.md`](docs/RELEASING.md) · [`LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md) · [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`SECURITY.md`](SECURITY.md)

**Licence & Credits (`GNU GPL v3.0`):** Built on [Morphe](https://morphe.software) `2.6.0` (GPL-3.0 + §7c), integrating [Gboard Patches](https://github.com/jasonwu1994/Gboard-patches) `v4.7.0`, [Gboard Rambler Enhancements](https://github.com/abotmaker/gboard-rambler-enhancements) `v2.0`, [`nl-morphe-patches`](https://gitlab.com/johninnld/nl-morphe-patches), [PixelBoard](https://github.com/Akshayykadam/PixelBoard) `v1.4.0`, [Hex by Anomaly](https://github.com/anomalyco/hex), and [QuickJS-NG](https://github.com/quickjs-ng/quickjs) `v0.18.0`. Full notices: [`ATTRIBUTION.md`](ATTRIBUTION.md), [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), [`LICENSE`](LICENSE). Not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
