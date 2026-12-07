# User guide

Welcome to **Rambler Bangla (`v38.0.1`)** — a Bengali-first voice typing & Gboard power-patch suite built on **Morphe 2.1** for Gboard `18.5.4`.

## Contents

- [Quick install](#quick-install)
- [3-Keyboard Bangla dictation setup](#3-keyboard-bangla-dictation-setup)
- [Reorganized settings map](#reorganized-settings-map)
- [Personalized Strip 2.0 (`@`, `#`, `/`, `/snippets` & macros)](#personalized-strip-20----snippets--macros)
- [Auto-Punctuation, Spoken Bangla ITN & Spoken Edit Commands](#auto-punctuation-spoken-bangla-itn--spoken-edit-commands)
- [Live Dictation Playground & Calculator 2.0](#live-dictation-playground--calculator-20)
- [Troubleshooting](#troubleshooting)
- [Legacy Gboard 18.3.1 standalone patcher](#legacy-gboard-1831-standalone-patcher)

---

## Quick install

Choose either install path — both install **Rambler Bangla** side-by-side (`com.aidev2024.ramblerbangla`) without replacing stock Gboard:

1. **Direct APK (Fastest):** Download `RamblerBangla-v38.0.1-gboard-18.5.4-arm64-v8a.apk` from the [Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest) and install it. Signed consistently by the maintainer certificate so future in-app updates under **Settings → About → App updates** verify `SHA256SUMS.txt` and update in-place.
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
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **Mode 0 (`০-৯`) / Mode 2 (`0-9`) Pure Bangla** | Outputs instant (`<5 ms`), zero-hallucination Bengali Unicode (`আমি ভালো আছি।`) powered by the offline `150,230`-word Bangla lexicon, `20,607` CMUdict-verified loanwords, compound English G2P, **`RBLM v3` Context LM** (`160k` bigrams + `64k` skip-bigrams + `104k` trigrams + `1,663` compound merges + `42` BanglaBERT-calibrated zero-FP confusables), **Auto-Punctuation CRF (`RBPN v1`)**, and **Spoken Bangla ITN** — formatting digits as Bengali (`০-৯`) or ASCII (`0-9`) per Settings. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **Mode 1 — True Mixed Bangla + English** | Converts spoken Bangla words & clauses into **বাংলা** while strictly preserving English words, brands, ALL-CAPS acronyms (`OTA`, `API`, `SDK`), URLs, emails, and ASCII digits inside the same sentence — backed by the Pure-Java **Code-Switch Viterbi CRF (`RBCS v1`)**. |

---

## Reorganized settings map

`v38.0.1` combines zero-jank deferred keyboard startup with the `v38.0.0` on-device ML stack (**`RBLM v4`**, **`RBCS v2`**, **`RBPN v2`**, and always-on **`RBLR v1`** trained on `499,308` real Bangladeshi YouTube/dialect/code-mixed lines), plus a decluttered **Optional Cloud AI (API Key)** screen tucked inside **Rambler Bangla** (OFF by default; CE-only API key storage), **Row 2 & 3 Swipe Undo & Redo** under **Typing Tools & Gestures**, optional experimental **Voice Toolbar** (OFF by default), and the clean **Classic All-in-One Grid** default:

| Settings path | What's inside |
| --- | --- |
| **Settings → Patches → Keyboard** | **SwiftKey Mode** (all switches OFF by default, including **Typed Text Shortcuts**), **Appearance & Theme** (**AMOLED Dark Keyboard (#000000)** default OFF, Frosted Glass, Custom Theme, Rounded Panel, Spacebar Logo, Emoji Size), **Layout & Toolbar**, **Typing Tools & Gestures** (**Calculator 2.0**, Swipeable Top Row, **Row 2 & 3 Swipe Undo & Redo**, Cursor Trackpad, OCR, Shift-Delete, Swipe-Down Dismiss), and **Personalized Strip (`@`, `/`, `#`, Emails)** (master toggle, `#hashtags`, dynamic `/date`/`/time`/`/now`/`/bdate` macros, Quick Add, Clear, and **Manage saved entries, pins & `/snippets`** which opens the tabbed Strip Manager and returns directly to `Patches` on close). |
| **Settings → Patches → Voice & Smart Input** | **Rambler Bangla & Voice** (1-tap direct launcher into the **Rambler Enhancements** Hub — no duplicate submenu), **AI & Voice Input** (AI Writing Tools, Advanced Voice Typing, Bluetooth Mic), and **Language Models**. |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips** (atomic two-phase permanent 4-direction reorder inside Pinned/Recent), **Quick-paste chip**, Clipboard retention/columns/Select All, Web Clipboard, and **LAN FTP Server**. |
| **Settings → Patches → System & Preferences** | **Settings Style**, **Hide launcher icon**, **Patch UI language**, **Backup & Restore** (canonical 1-tap full archive covering Patches, Rambler Bangla/Voice/Strip/SwiftKey/AMOLED, and Gboard personal data — also imports legacy standalone `.json` backups), and **Developer options**. |
| **Settings → Voice typing → Rambler+ → Rambler Enhancements** | **Rambler Bangla (engine & modes)** (3-keyboard script correction, Bengali numerals `০-৯`, **Spoken Bangla ITN**, **Auto-punctuation** Smart/Dari-only), **Live Dictation Playground**, **Hex Waveforms** (Android 10–16, `reduceMotion`-aware), **Instructions & app rules**, **Dictation & reliability** (`250 ms` rotation grace, Auto Parallel Retry, **Max dictation duration**, and **Rambler auto-stop** silence timeout), **Dictation Haptics**, **Voice actions, spoken snippets & ReDoS-guarded replace**, **Voice dictionary + Auto-Learn + Fix & Learn 2.0 + Contact names**, and **Dictation Insights 2.0** (7-day rolling sparklines, Bangla/Mixed/English split, typing WPM baseline & local history). |
| **Settings → About → App auto-updates** | Toggle **Auto-check for updates** or tap **Check for updates now** for single-flight, `SHA256SUMS.txt`-verified in-app updates directly from GitHub Releases (with live Cancel button, rotation-safe installer handoff, and an automatic alert banner atop Rambler Enhancements whenever a newer release exists). |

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

- **Auto-Punctuation (`RBPN v1` CRF):** Enabled under **Rambler Bangla (engine & modes) → Auto-punctuation**. Choose **Smart** (restores missing `,`, `।`, and `?` on unpunctuated Bengali sentences ≥ 3 words) or **Dari-only** (sentence-ending `।` only). Automatically skips search bars, sensitive fields, URLs/emails, and utterances that already end with punctuation.
- **Spoken Bangla ITN:** Enabled under **Rambler Bangla (engine & modes) → Spoken Bangla ITN**. Converts spoken Bengali phrases deterministically into clean numerals (following your `০-৯` / `0-9` setting):
  - **Fractional clock times:** `সাড়ে পাঁচটায়` → `৫:৩০টায়`, `সোয়া তিনটায়` → `৩:১৫টায়`, `পৌনে ছয়টায়` → `৫:৪৫টায়`, `দেড়টায়` → `১:৩০টায়`, `আড়াইটায়` → `২:৩০টায়`.
  - **Scale-bearing currency:** `পাঁচশো টাকা` → `৫০০ টাকা`, `দুই হাজার পাঁচশো টাকা` → `২৫০০ টাকা`, `দেড় হাজার টাকা` → `১৫০০ টাকা`, `এক লাখ টাকা` → `১০০০০০ টাকা` (leaves bare prose like `দুই টাকা` or `হাজার হাজার টাকা` untouched).
  - **Spoken phone / OTP digits (≥ 5 digits):** `জিরো ওয়ান সেভেন ওয়ান টু` → `০১৭১২`, including `ডাবল` / `ট্রিপল` repeaters.
- **Spoken Edit Commands:** Configure under **Rambler Enhancements → Voice actions, snippets & replace → Spoken edit commands** (with optional **Bangla spoken edit aliases**):
  - **New line (`\n`):** `new line`, `next line`, `নতুন লাইন`, `নেক্সট লাইন`, `নিউ লাইন`
  - **New paragraph (`\n\n`):** `new paragraph`, `next paragraph`, `নতুন প্যারাগ্রাফ`, `নেক্সট প্যারাগ্রাফ`, `নিউ প্যারাগ্রাফ`, `নতুন অনুচ্ছেদ`
  - **Delete last word:** `delete last word`, `শেষ শব্দ মুছো`, `শেষ শব্দটা মুছো`, `আগের শব্দ মুছো`
  - Prose-determiner guards protect everyday sentences like `একটা নতুন লাইন লিখব` or `add a new line here`.

---

## Live Dictation Playground & Calculator 2.0

- **Live Dictation Playground:** Open via **Settings → Patches → Voice & Smart Input → Rambler Bangla & Voice → Live Dictation Playground** (or directly from the **Rambler Enhancements** Hub). Pick one of the 4 quick-test samples or type/paste any Bangla, Mixed, or English sentence to see 150 ms debounced live output, expand every pipeline stage's diff and latency, preview Bengali digits or search-bar mode, copy the output, or launch **1-tap Fix & Learn 2.0** (which defaults to whole-word boundaries and immediately re-runs the trace on save).
- **Calculator 2.0:** Enable under **Settings → Patches → Keyboard → Typing Tools & Gestures → Simple Calculator**. Type any inline expression such as `250 * 15%`, `2^10`, `1,250 + 750`, or Bengali numerals `৫০০ + ২৫০` to surface a floating suggestion pill right above the keyboard (tap equation or result to replace, or copy). Automatically adapts to pure-black **AMOLED Dark (#000000)** mode and stays strictly off in password, PIN, OTP, and incognito fields.

---

## Troubleshooting

- **Update takes 20–30 seconds after tapping Update:** Normal on Android 12–16 while Android verifies and optimizes an ~89 MB full keyboard package. Wait until Android finishes before reopening settings.
- **Where did AMOLED Dark and Hide launcher icon move in `v37.2.0`?** **AMOLED Dark Keyboard (#000000)** is now the first option inside **Settings → Patches → Keyboard → Appearance & Theme**, and **Hide launcher icon** is now inside **Settings → Patches → System & Preferences**.
- **Upgrading from `v37.0.0` with a cached offline model:** `v37.0.1+` (including `v37.2.0`) automatically removes any leftover `rambler-neural/` cache directory on startup, freeing the ~248 MB download with no manual action needed.
- **Signature conflict when installing over a previous build:** Builds signed with different keys cannot update in place. Export a backup first (**Settings → Patches → System & Preferences → Backup & Restore → Export everything (one tap)**), uninstall the mismatched build, install the new build, and import your backup.
- **Unexpected Bengali conversion or spelling:** Test the exact phrase inside **Live Dictation Playground** to see which stage modified it, or turn off **Bangla script correction** temporarily under **Rambler Bangla (engine & modes)**, then report a bug via [Issues](https://github.com/muhib-karim/Rambler-Bangla/issues/new/choose) (without attaching APKs, keystores, or personal data).
- **No Strip 2.0, Calculator 2.0, Auto-Punctuation, or Auto-Learn in passwords/PINs (or URLs for `/commands`):** Intentional fail-closed privacy protection (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` / password input types) and Direct Boot CE-only isolation. Slash-command suggestions also ignore URLs (`https://...`) and mid-word slashes (`foo/bar`, `2026/12/05`), triggering only on standalone `/` tokens after whitespace or at the start of text.

---

## Legacy Gboard 18.3.1 standalone patcher

For historical standalone patching of Gboard `18.3.1.977415014 beta` (`arm64-v8a`), Rambler Bangla retains `standalone-patcher/dex_patch.py`, `fingerprints/gboard-18.3.1.json`, `extension-src/`, and `scripts/verify_apk.sh`:

```bash
bash scripts/bootstrap_tools.sh && source tools/tool-env.sh
mkdir -p build/ext-classes build/ext-dex
javac -d build/ext-classes \
  extension-src/com/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime.java
java -cp tools/r8-8.3.37.jar com.android.tools.r8.D8 --min-api 24 \
  --output build/ext-dex build/ext-classes/com/akshaykadam/pixelboard/extension/ramblerlite/*.class

python3 standalone-patcher/dex_patch.py analyze \
  --apk /path/to/gboard-18.3.1.apk --profile fingerprints/gboard-18.3.1.json
python3 standalone-patcher/dex_patch.py patch \
  --apk /path/to/gboard-18.3.1.apk --out /path/to/out.apk \
  --profile fingerprints/gboard-18.3.1.json --extension-dex build/ext-dex/classes.dex
scripts/verify_apk.sh single /path/to/out.apk --profile fingerprints/gboard-18.3.1.json
```

Exit codes for `dex_patch.py`: `0` on success, `2` on fail-closed abort (`FAIL-CLOSED ABORT: ...`, no APK written), `1` on invalid input/file error. Sign the unsigned output with your own key (or `MiniApkSigner`) before installing.
