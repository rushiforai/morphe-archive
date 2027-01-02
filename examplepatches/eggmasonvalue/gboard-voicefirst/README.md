# Gboard Voice-First (`gboard-voicefirst`)

A [Morphe](https://github.com/MorpheApp/morphe-manager) patch bundle that turns stock **Gboard** into a **voice-first keyboard** powered by **Rambler**, collapsing full QWERTY into a compact voice pill by default while keeping Google's native keyboard intact.

> Mobile keyboards shouldn't eat half the screen with full QWERTY keys every time you tap a text box. With AI voice typing, a collapsed voice pill is a better default — and it makes landscape mode on a phone actually usable.

<p align="center">
  <img src="docs/images/portrait-pill.png" alt="Portrait collapsed voice-first pill with Undo, Full transcript, Action, Backspace, and Rambler mic" width="420" />
</p>

<p align="center">
  <img src="docs/images/landscape-pill.png" alt="Landscape floating vertical thumb pill leaving ~95% of the screen usable" width="640" />
</p>

## What It Does

- **Collapsed voice pill by default** — Normal text fields open into the compact voice pill instead of full QWERTY. Passwords, PINs, numbers, phone numbers, emails, URLs, and Gboard's emoji/GIF search still open the full keyboard normally. Tapping `[⌨]` expands full QWERTY for the rest of that input session.
- **Optional Hot Mic (on by default)** — Automatically starts Rambler listening as soon as the pill opens so you can tap a field and talk immediately, while staying quiet if media playback or a call is already active (manual mic tap still works). Turn it off if you want the collapsed pill by default without auto-listening.
- **Full Voice Toolbar for Rambler** — Routes Rambler into Gboard's full Voice Toolbar (`[≡] [⌨] [suggestions] [↵] [⌫] [🎤✨]`) instead of Rambler's bare 2-icon pill, with the Action/Enter key enabled, tighter portrait spacing, and the minimize button (`⏬`) restored on the expanded header. Suppresses idle/blank status banners so proactive chips (**Clipboard**, **Autofill**, **Undo**, **Full transcript**, **Spell-check**) stay visible and tappable even while listening.
- **Faithful Mode (on by default)** — Preserves your exact wording, phrasing, and full detail instead of letting AI summarize or paraphrase, while still handling filler cleanup, self-corrections, and punctuation.
- **Full transcript escape hatch** — Whenever Rambler alters what you spoke, surfaces Gboard's native **Full transcript** chip alongside **Undo** to restore your raw speech in one tap.
- **Cloud or On-device backend** — Choose between **Cloud** (default) and **On-device** (local ASR + local LLM via AICore, with offline fallback) in settings.
- **Voice corrections & Custom instructions** — Unlocks Gboard's native **Voice corrections** dictionary (manual word list + import/export) and exposes Rambler's native **Custom instructions** (`pref_key_rambler_custom_instruction`) in **Settings → Voice typing → Rambler**. Supports natural-language rules for exact spellings, spoken programming/CLI terms, and formatting (works on both Cloud and On-device).
- **Quick toggles & side-by-side install** — Toggle **Faithful mode**, **Hot mic**, and **Cloud / On-device** from the pill's `[≡]` overflow menu or **Settings → Voice typing → Rambler**. Installs side-by-side without root as **Gboard Voice** (`com.topgboard.voicefirst`), leaving stock Gboard untouched.

> **Upcoming in stock Gboard:** Google already has native groundwork in Gboard `18.8.4` for **Custom instructions** (backend live, UI not exposed yet) and per-word voice samples (**"Record how you say it"** in the Voice corrections add-word dialog, currently a disabled placeholder). Once Google wires those up natively, `gboard-voicefirst` will drop its temporary settings row and defer directly to Google's UI.

## Design Philosophy

**Minimal delta over Google:** only intervene where voice-first differs from Google's defaults, defer everything else to Gboard's native plumbing, and keep all 7 patches small and resilient (bytecode fingerprints, zero hardcoded R8 names) so they upgrade cleanly across Gboard releases.

## Install via Morphe Manager (On-Device)

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. Go to **Settings → Patch sources → Add source** and paste:
   ```text
   https://raw.githubusercontent.com/eggmasonvalue/gboard-voicefirst/main/patches-bundle.json
   ```
3. Select a stock **Gboard** (`com.google.android.inputmethod.latin`) `arm64-v8a` APK (from your phone or APKMirror), apply all 7 **Gboard Voice-First** patches, and install.
4. Enable **Gboard Voice** in **System Settings → Keyboard → On-screen keyboard**, grant Microphone permission, and enable **Rambler** under **Gboard Voice settings → Voice typing**.

> **Note:** Tested on Pixel 10 (Android 17, `arm64-v8a`) with stock Gboard `18.8.4`. If your device requires 16 KB page alignment (Android 15+) or split APK merging, use the desktop CLI script below.

## Build & Install via Desktop CLI (ADB)

Requires Java 17+, Python 3, ADB, `kotlinc` (2.4+), Android SDK `build-tools/35.0.0` (`d8`, `zipalign`, `apksigner`), `platforms/android-35/android.jar`, and Morphe CLI `patcher.jar` under `./tools/`.

```bash
# 1. Build GboardVoiceFirst.mpp, patch your stock Gboard APK, 16KB-align & sign
./gboard-voicefirst-patch/scripts/build-apk.sh --input /path/to/stock-gboard.apk

# 2. Install side-by-side via ADB (preserves settings across rebuilds via local keystore)
./gboard-voicefirst-patch/scripts/install.sh
```

Pre-built Gboard APKs are not distributed in this repository — always patch from your own stock Gboard APK.

## License

[MIT](LICENSE)
