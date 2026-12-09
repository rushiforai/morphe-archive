# Gboard Voice-First (`gboard-voicefirst`)

A minimal, zero-bloat [Morphe](https://github.com/MorpheApp/morphe-manager) patch bundle that turns stock **Gboard** into a **voice-first keyboard** powered by **Rambler** — keeping Google's native keyboard intact while collapsing full QWERTY out of the way by default.

> **Why?** Mobile keyboards shouldn't eat half the screen with full QWERTY keys every time you tap a text box. With AI voice typing (Rambler), a compact collapsed voice pill is a genuinely better default — and it finally makes **landscape mode** on a phone actually usable.

<p align="center">
  <img src="docs/images/portrait-pill.png" alt="Portrait collapsed voice-first pill with Undo, Full transcript, Action, Backspace, and Rambler mic" width="420" />
</p>

<p align="center">
  <img src="docs/images/landscape-pill.png" alt="Landscape floating vertical thumb pill leaving ~95% of the screen usable" width="640" />
</p>

---

## What's Included (Zero Bloat)

No custom themes, no font swaps, no clipboard mod packs, no cluttered custom settings screens — just 5 surgical patches using resilient bytecode fingerprints:

1. **Rambler in Standard Voice Toolbar**
   - Routes Rambler into Gboard's rich Standard Voice Toolbar (`[≡] [⌨] [contextual chips] [↵] [⌫] [🎤✨]`) instead of Google's stripped-down empty 2-icon Rambler pill.
   - Suppresses the idle `"Paused"` banner and lowers Rambler's widget banner priority from `PREEMPTIVE_NON_INTERRUPTIBLE` to `PREEMPTIVE_WITH_SUPPRESSION` so proactive chips (**Undo**, **Full transcript**, **Clipboard**, **Autofill**, **Spell-check**) show up immediately.
   - Enables Google's native **Action / Enter / Search / Send** button (`[↵]` / `[🔍]`) on the horizontal phone toolbar.
   - Tightens portrait button widths (`36dp` inner / `40dp` outer) and margins to give the center suggestions strip ~80dp more room (leaving the landscape floating vertical pill untouched).
   - Restores the **minimize button (`⏬`)** next to close (`✕`) on the full-keyboard Rambler header.
2. **Full Transcript Suggestion Chip**
   - Whenever Rambler AI alters what you spoke on a normal dictation turn, surfaces Gboard's native momentary **`Full transcript`** chip alongside **Undo** — one tap swaps in your verbatim spoken transcript, and Undo toggles back.
3. **Auto-Collapse to Voice-First Pill**
   - Automatically opens normal text fields directly into the collapsed voice-first pill (mic **off**), even after you previously expanded to QWERTY or visited a password/PIN field.
   - Skips passwords, PINs, numbers, phone numbers, emails, URIs, and Gboard's internal emoji/GIF search bar.
   - Tapping **`[⌨]`** keeps full QWERTY open for the rest of that input session.
4. **Voice-First Phenotype & Flags**
   - Restores stock Gboard baseline Phenotype flags on renamed packages (preventing typing/prediction regressions) and enables Rambler + Voice Toolbar Action key flags.
5. **Package Rename (`Gboard Voice`)**
   - Installs cleanly **side-by-side without root** as `com.topgboard.voicefirst` (**Gboard Voice**) so your stock `com.google.android.inputmethod.latin` stays completely untouched.

---

## Install via Morphe Manager (On-Device)

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. In Morphe Manager, go to **Settings → Patch sources → Add source** and paste:
   ```text
   https://raw.githubusercontent.com/eggmasonvalue/gboard-voicefirst/main/patches-bundle.json
   ```
3. Select a stock **Gboard** (`com.google.android.inputmethod.latin`) `arm64-v8a` APK (from your phone or APKMirror), apply the 5 **Gboard Voice-First** patches, and install.
4. Enable **Gboard Voice** in **System Settings → Keyboard → On-screen keyboard**, grant Microphone permission, and enable **Rambler** under **Gboard Voice settings → Voice typing**.

> **Note:** Tested on Google Pixel 10 (Android 17, `arm64-v8a`) with stock Gboard `18.8.3`. If your device requires 16 KB page alignment (Android 15+) or split APK merging, the desktop CLI script below handles merging, resource sanitization, 16 KB `zipalign`, and persistent signing automatically.

---

## Build & Install via Desktop CLI (ADB)

Requires Java 17+, Python 3, ADB, `kotlinc` (2.4+), Android SDK `build-tools/35.0.0` (`d8`, `zipalign`, `apksigner`), `platforms/android-35/android.jar`, and Morphe CLI `patcher.jar` under `./tools/`.

```bash
# 1. Build GboardVoiceFirst.mpp, patch your stock Gboard APK, 16KB-align & sign
./gboard-voicefirst-patch/scripts/build-apk.sh --input /path/to/stock-gboard.apk

# 2. Install side-by-side via ADB (preserves settings across rebuilds via local keystore)
./gboard-voicefirst-patch/scripts/install.sh
```

- Pass `--phase1` to `build-apk.sh` to build without the **Full Transcript** and **Auto-Collapse** patches.
- Pre-built Gboard APKs are intentionally **not** distributed in this repository — always patch from your own verified stock Gboard APK.

---

## License

[MIT](LICENSE)
