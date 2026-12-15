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

No custom themes, no font swaps, no clipboard mod packs, no cluttered custom settings screens — just 7 surgical patches using resilient bytecode fingerprints:

1. **Rambler in Standard Voice Toolbar**
   - Routes Rambler into Gboard's rich Standard Voice Toolbar (`[≡] [⌨] [contextual chips] [↵] [⌫] [🎤✨]`) instead of Google's stripped-down empty 2-icon Rambler pill.
   - Suppresses the idle `"Paused"` banner and lowers Rambler's widget banner priority from `PREEMPTIVE_NON_INTERRUPTIBLE` to `PREEMPTIVE_WITH_SUPPRESSION` so proactive chips (**Undo**, **Full transcript**, **Clipboard**, **Autofill**, **Spell-check**) show up immediately.
   - Enables Google's native **Action / Enter / Search / Send** button (`[↵]` / `[🔍]`) on the horizontal phone toolbar.
   - Tightens portrait button widths (`36dp` inner / `40dp` outer) and margins to give the center suggestions strip ~80dp more room (leaving the landscape floating vertical pill untouched).
   - Restores the **minimize button (`⏬`)** next to close (`✕`) on the full-keyboard Rambler header.
2. **Full Transcript Suggestion Chip**
   - Whenever Rambler AI alters what you spoke on a normal dictation turn, surfaces Gboard's native momentary **`Full transcript`** chip alongside **Undo** — one tap swaps in your verbatim spoken transcript, and Undo toggles back.
3. **Verbatim Mode**
   - When ON, Rambler commits **exactly what you said** (the raw transcript) instead of AI-rewritten text on Cloud — the Cloud session also receives a strict verbatim directive (preserve self-corrections word-for-word), and the raw ASR segment is restored even when the cloud already applied an edit — and the chip flips to a momentary **`Cleaned up`** chip whenever AI altered the text: one tap swaps in the AI-cleaned version, Undo toggles back. On-device (MUSE_LITE) it skips the second-stage local LLM cleanup entirely, so raw ASR commits with lower latency and no bogus chip.
   - Toggle it via the **Verbatim mode** switch in **Settings → Voice typing → Rambler** (default OFF = stock AI behavior).
4. **Auto-Collapse to Voice-First Pill (Hot Mic)**
   - Automatically opens normal text fields directly into the collapsed voice-first pill with Rambler dictation already **listening (hot mic)** — no tap on the mic needed, even after you previously expanded to QWERTY or visited a password/PIN field. (The launch fires ~300ms after the field opens, letting the input view and Rambler activate first; it reuses the exact LAUNCH_JETSON_IME event a real mic tap produces, so onboarding/quota/permission gates still apply.)
   - Skips passwords, PINs, numbers, phone numbers, emails, URIs, and Gboard's internal emoji/GIF search bar — those fields open normally and never start the mic.
   - Tapping the mic (✓) stops dictation for that field and it stays off until the next field; tapping **`[⌨]`** keeps full QWERTY open for the rest of that input session (dictation continues in the Rambler header while expanded, as with a manual mic tap).
5. **Voice-First Phenotype & Flags**
   - Restores stock Gboard baseline Phenotype flags on renamed packages (preventing typing/prediction regressions) and enables Rambler + Voice Toolbar Action key flags, on-device voice-corrections learning (MuseStats cache so words you fix after dictating are remembered and suggested back), and misc voice flags (SBG availability-check coalescing, Bluetooth mic setting, dictation deactivation delay, close-proactive-suggestions button).
6. **Cloud/Local Dictation Backend**
   - Adds a native **Cloud / On-device** selector pair (same row style as Gboard's Rambler/Standard dictation-type selector) at the bottom of the stock Rambler voice typing settings page (**Settings → Voice typing → Rambler**): **Cloud** (default, S3 streaming) or **On-device** (MUSE_LITE: local SODA ASR + local LLM via AICore — ideal on Pixel 10's Tensor TPU for privacy/offline use).
   - Uses Google's own override pref (`pref_key_ad_backend_override`, read by the agentic dictation provider ahead of the `agentic_dictation_backend_type` flag), and enables background download of the on-device Lite models plus the no-network fallback recognizer (`jetson_no_network_fallback_strategy=1`). The first on-device session may wait for the model download; switching takes effect on next keyboard start.
7. **Package Rename (`Gboard Voice`)**
   - Installs cleanly **side-by-side without root** as `com.topgboard.voicefirst` (**Gboard Voice**) so your stock `com.google.android.inputmethod.latin` stays completely untouched.

<p align="center">
  <img src="docs/images/rambler-voice-typing.png" alt="Rambler voice typing settings: Contact names, Verbatim mode, Remember corrected words, Voice corrections, Clear all corrected words, and the Cloud/On-device selector pair" width="420" />
</p>

---

## Install via Morphe Manager (On-Device)

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. In Morphe Manager, go to **Settings → Patch sources → Add source** and paste:
   ```text
   https://raw.githubusercontent.com/eggmasonvalue/gboard-voicefirst/main/patches-bundle.json
   ```
3. Select a stock **Gboard** (`com.google.android.inputmethod.latin`) `arm64-v8a` APK (from your phone or APKMirror), apply the 7 **Gboard Voice-First** patches, and install.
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

- Pass `--phase1` to `build-apk.sh` to build without the **Full Transcript**, **Auto-Collapse**, and **Verbatim Mode** patches.
- Pre-built Gboard APKs are intentionally **not** distributed in this repository — always patch from your own verified stock Gboard APK.

---

## License

[MIT](LICENSE)
