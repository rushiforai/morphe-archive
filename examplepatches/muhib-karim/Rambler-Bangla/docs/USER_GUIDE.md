# User guide

Welcome to **Rambler Bangla (`v35.0.0`)** — a Bengali-first voice typing & Gboard power-patch suite built on **Morphe 2.1** for Gboard `18.5.4`.

## Contents

- [Quick install](#quick-install)
- [3-Keyboard Bangla dictation setup](#3-keyboard-bangla-dictation-setup)
- [Features & where settings live](#features--where-settings-live)
- [Troubleshooting](#troubleshooting)
- [Legacy Gboard 18.3.1 standalone patcher](#legacy-gboard-1831-standalone-patcher)

---

## Quick install

Choose either install path — both install **Rambler Bangla** side-by-side (`com.aidev2024.ramblerbangla`) without replacing stock Gboard:

1. **Direct APK (Fastest):** Download `RamblerBangla-v35.0.0-gboard-18.5.4-arm64-v8a.apk` from the [Latest Release](https://github.com/muhib-karim/Rambler-Bangla/releases/latest) and install it. Signed consistently by the maintainer certificate so future in-app updates under **Settings → About → App updates** verify `SHA256SUMS.txt` and update in-place.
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
| **`বাংলা (বাংলাদেশ)` — `বাংলা`** | **100% Pure Bangla** | Outputs fluent Bengali Unicode (`আমি ভালো আছি।`), converting spoken English loanwords naturally (`company` → `কোম্পানি`), converting standalone digits to Bengali numerals (`100%` → `১০০%`, toggleable in Settings), and resolving context/spellings via the 144,354-word Bengali lexicon and offline Context LM. |
| **`বাংলা (বাংলাদেশ)` — `abc → বাংলা`** | **True Mixed Bangla + English** | Converts spoken Bangla words & clauses into **বাংলা** while leaving English words & clauses in **English** inside the same sentence. |

---

## Features & where settings live

| Settings path | What's inside |
| --- | --- |
| **Settings → Patches → Keyboard** | **AMOLED Dark Keyboard (#000000)** (default OFF), **SwiftKey Mode** (all sub-toggles OFF by default: strip Shift case-cycling, smart punctuation space trim, custom text & clipboard shortcuts, on-device typing stats), **@Mention, Email & Digit Strip** (`@username`, `42alex@example.com`, native drag-to-remove; strictly off in password/PIN/OTP/incognito fields), **Hide launcher icon**, **Appearance & Theme** (Frosted Glass, Custom Theme, Rounded Panel, Spacebar Logo, Emoji Size), **Layout & Toolbar**, and **Typing Tools & Gestures** (Swipeable Top Row, Cursor Trackpad, OCR, Calculator, Shift-Delete, Swipe-Down Dismiss). |
| **Settings → Patches → Voice & Smart Input** | AI Writing Tools, Advanced Voice Typing, Bluetooth Mic, and Language Models. |
| **Settings → Patches → Clipboard & Sharing** | **Drag-to-reorder clips** (permanent 4-direction reorder inside Pinned/Recent), **Quick-paste chip**, Clipboard retention/columns/Select All, Web Clipboard, and LAN FTP Server. |
| **Settings → Patches → System & Preferences** | Patch UI language, Settings style, Backup & Restore (one-tap full bundle export/import), and Developer options. |
| **Settings → Voice typing → Rambler Enhancements** | Bangla script & Bengali numeral (`০-৯`) toggles, **Hex Waveforms** (Android 10–16), per-app **Instructions & rules**, **Dictation & reliability** (`250 ms` rotation grace, Auto Parallel Retry), opt-in **Dictation Haptics**, **Voice actions / snippets / Find & Replace**, **Voice dictionary + Auto-Learn From Fixes** (two-correction rule, tap **Learned fixes** to pause/promote/delete rules) + **Contact names sync**, **Dictation stats & history**, and portable **JSON Backup & Restore**. |
| **Settings → About → App updates** | Toggle **Auto-check for updates** or tap **Check for updates now** for SHA-256-verified in-app updates directly from GitHub Releases (with live Cancel button and rotation-safe installer handoff). |

---

## Troubleshooting

- **Update takes 20–30 seconds after tapping Update:** Normal on Android 12–16 while Android verifies and optimizes an ~89 MB full keyboard package. Wait until Android finishes before reopening settings.
- **Signature conflict when installing over a previous build:** Builds signed with different keys cannot update in place. Export a backup first (**Settings → Voice typing → Rambler Enhancements → Backup & restore (.json)** or **Settings → Patches → Backup & Restore**), uninstall the mismatched build, install the new build, and import your backup.
- **Unexpected Bengali conversion or spelling:** Turn off **Bangla script correction** temporarily under **Settings → Voice typing → Rambler Enhancements → Rambler Bangla** to compare raw Gboard output against Rambler's post-processor, then report a bug via [Issues](https://github.com/muhib-karim/Rambler-Bangla/issues/new/choose) (without attaching APKs, keystores, or personal data).
- **No `@mentions` or Auto-Learn in passwords/PINs:** Intentional fail-closed privacy protection (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` / password input types).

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
