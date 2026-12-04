<p align="center"><img src="docs/banner.svg" alt="Rambler Bangla: Bengali-first voice typing & unified 60-patch Morphe suite for Gboard 18.5.4" width="100%"></p>

<h3 align="center">Dictate in Bangla. Get Bangla. A production-grade, 60-patch Morphe suite for Gboard 18.5.4.</h3>

<p align="center">
  Speak Bangla, English, or both in one sentence — and get accurate Bengali script automatically. Built on <b>Morphe 2.1</b> for Gboard 18.5.4, with opt-in <b>SwiftKey Mode</b>, <b>Auto-Learn From Fixes</b>, personalized <code>@mention</code> / email / digit strip suggestions, Hex waveforms, and one-tap backups.
</p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/releases/latest"><img src="https://img.shields.io/github/v/release/muhib-karim/Rambler-Bangla?style=for-the-badge&color=F6B13E&labelColor=0B1F3B" alt="Latest release"></a>
  <a href="https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard"><img src="https://img.shields.io/badge/Morphe-Add%20Patch%20Source-4285F4?style=for-the-badge&logo=android&logoColor=white" alt="Add Source to Morphe"></a>
  <a href="https://muhib-karim.github.io/Rambler-Bangla/"><img src="https://img.shields.io/badge/Website-GitHub%20Pages-2D6FA3?style=for-the-badge" alt="Project Website"></a>
</p>

<p align="center">
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml"><img src="https://github.com/muhib-karim/Rambler-Bangla/actions/workflows/tests.yml/badge.svg" alt="Static test suite"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/muhib-karim/Rambler-Bangla" alt="Licence: GPL-3.0"></a>
  <img src="https://img.shields.io/badge/Gboard-18.5.4%20arm64--v8a-0B1F3B" alt="Targets Gboard 18.5.4">
  <img src="https://img.shields.io/badge/Morphe%20Patches-60%20Included-F6B13E" alt="60 Morphe patches">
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

<p align="center">
  <img src="docs/feature-showcase.svg" alt="Rambler Bangla v35.0.0 feature overview poster" width="100%" />
</p>

---

## Install

Both options install **Rambler Bangla** side-by-side alongside stock Gboard (`com.aidev2024.ramblerbangla`) with its own `র` icon:

- **Option A — Official Release APK (Fastest):** Download `RamblerBangla-v35.0.0-gboard-18.5.4-arm64-v8a.apk` from the **[Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest)** and install it. Signed consistently by the maintainer certificate so **Settings → About → App updates** can download, SHA-256 verify, and install future updates in 1 tap.
- **Option B — Self-Patch with Morphe:** Install [Morphe Manager](https://morphe.software), tap **[Add Patch Source to Morphe](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard)** (or paste `https://raw.githubusercontent.com/muhib-karim/Rambler-Bangla/main/patches-bundle.json`), pick official Gboard `18.5.4.993608717-release-arm64-v8a`, choose your patches, and tap **Patch**. *(Or patch on desktop with `morphe-cli` using `patches-35.0.0.mpp` from Releases.)*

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
| **`English (US)`** | **English / Phonetic Latin** | Stays strictly in English / phonetic Latin even if you speak Bangla (`ami bhalo achi`). |
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **100% Pure Bangla** | Fluent Bengali Unicode (`আমি ভালো আছি।`), converting spoken English loanwords naturally (`company` → `কোম্পানি`) and repairing spellings via the 144,354-word Bengali lexicon. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **True Mixed Bangla + English** | Spoken Bangla words & clauses come out in **বাংলা** while English words & clauses stay in **English** inside the **same sentence**. |

---

## Features

| Feature | What It Gives You Every Day |
| --- | --- |
| **3-Mode Bangla / Mixed / English Voice** | Live active-keyboard Gemini Rambler+ prompts paired with an offline 32,768-word / 160,000-bigram Bengali Context LM, lexicon-guided Phonetic Beam Decoder across 144,354 words, rule-based English G2P (`<English>+<Bengali suffix>` hybrids), 20,642 loanwords + contractions (`don't`, `it's`, `can't`), 25,048 Banglish words, default-ON Bengali numerals (`০-৯`), and natural Bengali dari (`।`) punctuation. |
| **Auto-Learn From Fixes** | Opt-in learner (off by default) that notices consistent repeated manual edits after dictation (two identical corrections, zero contradictions), adds words to your voice dictionary (500-word safety limit), and applies your learned fixes automatically. |
| **SwiftKey Mode (All Off by Default)** | Opt-in migration tools under **Patches → Keyboard**: suggestion-strip Shift case cycling (`word` → `Word` → `WORD`, double-tap Caps Lock untouched), smart space trim before punctuation, text & clipboard shortcuts, and on-device typing stats. |
| **Instant `@Mention`, Email & Digit Strip** | Learns `@handles` (`@username`), `@domains`, full emails (`42alex@example.com`), and digit-starting IDs on-device — typing `4` surfaces matching entries right on Gboard's native strip (matching AMOLED, Material You, Frosted Glass & Custom Themes). |
| **Hex Waveforms & Dictation Haptics** | Smooth Hex Dot Scope, Hex Android Wave, and Gboard Default styles across Android 10–16 (hosted on Android 10–12 as well as Android 13+), plus optional subtle start/stop haptics. |
| **Drag-to-Reorder Clipboard & Power Tools** | Permanent 4-direction tap-and-hold clipboard reordering, quick-paste chip, Web Clipboard + image sync, LAN FTP server, inline Calculator, OCR, AI Writing Tools, Custom Themes, Frosted Glass, AMOLED Dark toggle, and Hide launcher icon. |
| **One-Tap Backup & SHA-256 Auto-Updater** | Export and restore all settings, per-app rules, snippets, Find & Replace rules, Auto-Learn fixes, `@mentions`, SwiftKey shortcuts, and dictionary words via JSON/ZIP, plus cancellable 1-tap `SHA256SUMS.txt`-verified updates under **Settings → About → App updates**. |

<details>
<summary><b>Browse all 60 included Morphe patches (Gboard 18.5.4)</b></summary>

- **Rambler Bangla (4 patches):** `At-Mention & Email Strip Suggestions`, `Clipboard Drag-to-Reorder`, `Rambler Bangla Lite Script Policy`, `Rambler Bangla Phonetic & Multilingual Engine`
- **Dutch App Patches / `nl-morphe-patches` Ports (3 patches):** `AMOLED Dark Keyboard`, `Hidden Flags Override`, `Rambler Toolbar & Revert Extras`
- **Rambler Enhancements (7 patches):** `Rambler App Context`, `Rambler Contact Names`, `Rambler Cursor-Aware Editing`, `Rambler Custom Instructions`, `Rambler Personal Dictionary`, `Rambler Productivity Tools`, `Rambler Waveform Animation`
- **Gboard Patches / GboardWu (46 patches):** `AI Writing Tools`, `Access Points menu style`, `Add Gboard Signature Bypass`, `Advanced Voice Typing`, `Backup & Restore`, `Change emoji size`, `Clipboard Custom Character Limit`, `Clipboard Enhancements`, `Close Proactive Suggestions`, `Custom Symbols`, `Custom Theme`, `Developer options`, `Dictionaries & Predictions`, `Emojis, stickers & GIFs Tab Order`, `Enable Inline Autofill Suggestions`, `Enable OCR / Scan Text`, `Enable accessibility layout`, `Enable cursor trackpad mode`, `Enable split keyboard`, `English QWERTY Up-Flick Uppercase`, `FTP Server`, `Floating Web Search`, `Frosted Glass`, `G Logo on Spacebar`, `Grammar Checker`, `Incognito Mode Toggle`, `Inline Suggestions`, `Key Shape Selection`, `Keypress Vibration Intensity Control`, `Latin Globe Key Ignore Interval`, `Long-Press Editing Shortcuts`, `Package Rename` (`com.aidev2024.ramblerbangla`), `Quick Insert`, `Rounded Keyboard Panel`, `Settings Homepage Override`, `Shift + Backspace Forward Delete`, `Simple Calculator`, `Swipe Down to Dismiss Keyboard`, `Swipeable Custom Top Row`, `Toolbar Editing Buttons`, `Top Toolbar Item Count`, `Use Bluetooth Microphone`, `Web Clipboard`, `Zhuyin Bottom Row Key Sizes`, `Zhuyin Quick Traditional/Simplified Toggle`, `Zhuyin Slide Input` — see [`patches-list.json`](patches-list.json) for full descriptions and compatibility.

</details>

---

## Where Settings Live

| Settings Menu | What You Configure There |
| --- | --- |
| **Settings → Patches → Keyboard** | **AMOLED Dark Keyboard (#000000)** (default OFF), **SwiftKey Mode** (all switches OFF by default), **@Mention, Email & Digit Strip**, **Hide launcher icon**, **Appearance & Theme**, **Layout & Toolbar**, and **Typing Tools & Gestures** |
| **Settings → Patches → Voice & Smart Input** | **AI & Voice Input** (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic) & **Language Models** |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips**, **Quick-paste clipboard chip**, Web Clipboard + image sync, and **LAN FTP Server** |
| **Settings → Patches → System & Preferences** | **Patch UI Language**, **Settings Style**, **Backup & Restore** (full bundle), and **Developer Options** |
| **Settings → Voice typing → Rambler Enhancements** | Bangla script & Bengali numeral (`০-৯`) toggles, **Hex Waveforms**, **Instructions & per-app rules**, **Dictation & reliability** (`250 ms` rotation grace), **Dictation Haptics**, **Voice actions / snippets / replace**, **Voice dictionary + Auto-Learn From Fixes + Contact names**, **Dictation stats & history**, and **JSON Backup** |
| **Settings → About → App updates** | **Auto-check for updates** toggle and **Check for updates now** (`SHA256SUMS.txt`-verified 1-tap install with Cancel support) |

---

## How it works

```mermaid
flowchart LR
    APK[/"Stock Gboard APK<br/>(18.5.4 Morphe · 18.3.1 Legacy)"/] --> G
    PROF[("SHA-256 Fingerprints &amp;<br/>Dynamic Target Bindings")] --> G
    G["1 · Fingerprint guard<br/>hash sweep · method anchors · dataflow trace"]
    G -->|exact match| P["2 · Smali patch<br/>Morphe 2.1 bytecode &amp; resource patches (60)"]
    G -. any miss .-> STOP(["FAIL-CLOSED ABORT · no output written"])
    JAVA["Extensions &amp; Policy Runtime<br/>(Bangla Engine · @Mentions · Rambler+ · GboardWu)"] -->|Gradle / d8| R
    P --> R["3 · Policy runtime<br/>conflict-free .rve / extra DEX injection"]
    R --> V["4 · Verify<br/>apksigner · zipalign · lint · ART smoke"]
    V --> OUT[/"Signed APK<br/>signed with your key"/]
```

Every patcher path verifies exact SHA-256 fingerprints, method signatures, and register dataflow before touching a single instruction — aborting cleanly with no partial output on any unsupported build. Full technical details live in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Safety: fail-closed by design

- **Exact target or nothing:** Unsupported Gboard builds fail closed with zero partial output.
- **No double patching:** Already-patched targets are rejected cleanly.
- **Hash-only fingerprints:** Profiles store SHA-256 digests and minimal anchors — never proprietary prompt text, APKs, DEX files, or signing keys.
- **Strict password & incognito isolation:** Bangla script conversion, Auto-Learn tracking/application, `@mention` learning/suggestions, typing stats, dictation stats, and local dictation history never run inside password, PIN, OTP, or incognito fields (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` / password variations).
- **Zero telemetry:** No analytics or text uploads exist. The toggleable in-app updater communicates only with `api.github.com` / `github.com` release URLs and aborts unless `SHA256SUMS.txt` matches. Security reports: [`SECURITY.md`](SECURITY.md).

---

## Device-free CI

[`ci.yml`](.github/workflows/ci.yml) runs on every push and pull request; [`tests.yml`](.github/workflows/tests.yml) runs the static fixture suite independently.

| Suite | What It Verifies |
| --- | --- |
| **144 Python unit tests** (`tests/python/`, stdlib only) | Patcher helpers, AXML UTF-16 safety, lexicon/loanword/LM table sync, release metadata & version parity (`test_release_metadata.py`), README/Pages integrity (`test_docs_homepage.py`), workflow SHA-pinning, and privacy/hygiene guards |
| **Static suite**, 22 checks (`tests/run_tests.sh`) | 51 JVM policy assertions, synthetic zero-Google fixture APK build, end-to-end hook verification, fail-closed negative tests (exit 2 with no output), v2 signing, astral-label rename round-trip, and `scripts/verify_apk.sh` |
| **Morphe & Android Extensions** (`./gradlew ...`) | `:patches:verifyGboardCapabilityWiring`, **317 `:patches:test`** checks, `:extensions:calculator:testDebugUnitTest`, `:extensions:extension:testDebugUnitTest` (`advancedvoice.*`, `rambler.*`, `swiftkey.*`), `:extensions:rambler-enhancements:testDebugUnitTest` + `lintDebug`, `:patches:buildAndroid`, and `generatePatchesList` |
| **Android 15 KVM Emulator Smoke Test** (`android-smoke.yml`) | Manual workflow testing real ART `cmd package compile -m verify -f` verification and live IME startup |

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

This **git repository is strictly source-only** — it contains zero APKs, DEX dumps, proprietary model files, or signing keys.

On **GitHub Releases**, each release publishes:
1. `patches-<version>.mpp` — for users patching an official Gboard `18.5.4` APK via Morphe Manager or Morphe CLI with their own key.
2. `RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk` — maintainer-signed convenience APK (`679cfdec...`) consumed by the SHA-256-verified in-app updater.
3. `SHA256SUMS.txt` — cryptographic checksums checked before any in-app update installs.

**Legal notice:** Rambler Bangla is an independent open-source project and is **not affiliated with Google LLC**, Microsoft SwiftKey, or the Morphe project. Gboard is a trademark of Google LLC used solely to identify compatibility. Provided under GNU GPL v3.0 without warranty (see [`LICENSE`](LICENSE) and [`docs/LICENSING-AUDIT.md`](docs/LICENSING-AUDIT.md)).

---

## FAQ

**How do I update Rambler Bangla without losing my dictionary or rules?**
Open **Settings → About → App updates** and tap **Check for updates now** (or enable **Auto-check for updates**). Downloads verify against `SHA256SUMS.txt` and update in-place while keeping your settings and learned words. You can also export a JSON/ZIP backup anytime under **Rambler Enhancements → Backup & restore (.json)** or **Patches → System & Preferences → Backup & Restore**.

**Do I need `Bangla (Latin)` enabled for voice typing?**
No. Keeping just **`English (US)`**, **`বাংলা (বাংলাদেশ)` (`বাংলা`)**, and **`বাংলা (বাংলাদেশ)` (`abc → বাংলা`)** covers all three dictation modes cleanly.

**Can I hide the launcher icon or toggle AMOLED Dark black (#000000)?**
Yes — both toggles live under **Settings → Patches → Keyboard**. **AMOLED Dark Keyboard** defaults to OFF so Gboard's Material You dark theme keeps its default contrast until you choose to enable it.

**How do `@mention` and email suggestions stay private?**
Everything learns locally on your device, supports native drag-up-to-remove, never includes canned defaults in the `@` strip, and strictly skips password, PIN, OTP, and incognito fields.

**Why does an in-app update take 20–30 seconds after tapping Update?**
Android verifies and optimizes the ~89 MB full keyboard package in the background before switching keyboards back in. Let it finish before opening Settings.

---

## Roadmap

- **Latest Release — [`v35.0.0`](https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v35.0.0) (2026-12-04):** Foolproof Bangla & Mixed-mode spelling accuracy overhaul — Unicode NFC nukta alignment across all tables & decoders, Bangla Academy & modern `-ো` verb lexicon cleanup (`144,354` valid words), guarded morphological & Context LM repairs, 3-letter VCe English G2P fix, Pure/Mixed collision disambiguation (`20,642` loanwords & `25,048` Banglish entries), ~7x faster cold-start preload, and Voice Dictionary / voice-start sync. Full history: [`CHANGELOG.md`](CHANGELOG.md).
- **Next:** Track Gboard `18.8.x` once upstream targets stabilize (`Lwim → Lauco`), explore optional on-demand offline voice (`sherpa-onnx` + IndicConformer/Parakeet), and expand physical-device regression verification.

---

## Links

| Where | What |
| --- | --- |
| [Website](https://muhib-karim.github.io/Rambler-Bangla/) | Project homepage (GitHub Pages) |
| [Morphe Add Source](https://morphe.software/add-source?github=muhib-karim/Rambler-Bangla&name=Rambler%20Bangla&app=com.google.android.inputmethod.latin&appName=Gboard) | One-click Morphe Manager registration |
| [Releases](https://github.com/muhib-karim/Rambler-Bangla/releases) &amp; [`CHANGELOG.md`](CHANGELOG.md) | `.mpp` bundles, signed APKs, `SHA256SUMS.txt`, and full changelog |
| [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) | Setup, 3-keyboard dictation, troubleshooting & legacy 18.3.1 CLI |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Morphe 2.1 extensions, orthography pipeline & fail-closed design |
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
- **Linguistic corpora & dictionaries:** Avro Keyboard (MPL-2.0), CMU Pronouncing Dictionary (BSD, [`NOTICE-cmudict.txt`](NOTICE-cmudict.txt)), AI4Bharat Aksharantar (CC-BY-4.0), OpenBangla Dictionary (GPL-3.0), LibreOffice `bn_BD` (GPL-2.0+/LGPL/MPL), HermitDave FrequencyWords (MIT/CC-BY-SA), OPUS OpenSubtitles, Leipzig Corpora Collection (`ben_wikipedia_2021_300K`, CC-BY-4.0)

Full notices: [`ATTRIBUTION.md`](ATTRIBUTION.md), [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), [`NOTICE`](NOTICE), and [`LICENSE`](LICENSE). Not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.
