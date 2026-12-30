# Gboard Voice-First (`gboard-voicefirst`)

A minimal, zero-bloat [Morphe](https://github.com/MorpheApp/morphe-manager) patch bundle that turns stock **Gboard** into a **voice-first keyboard** powered by **Rambler** — keeping Google's native keyboard intact while collapsing full QWERTY out of the way by default.

> **Why?** Mobile keyboards shouldn't eat half the screen with full QWERTY keys every time you tap a text box. With AI voice typing (Rambler), a compact collapsed voice pill is a genuinely better default — and it finally makes **landscape mode** on a phone actually usable.

## Design Philosophy

**Minimal delta over Google:** only intervene where our voice-first philosophy genuinely differs from Google's, defer all surrounding implementation detail to Google's native plumbing, and keep every patch small enough to upgrade effortlessly — or delete the day Google aligns with us.

<p align="center">
  <img src="docs/images/portrait-pill.png" alt="Portrait collapsed voice-first pill with Undo, Full transcript, Action, Backspace, and Rambler mic" width="420" />
</p>

<p align="center">
  <img src="docs/images/landscape-pill.png" alt="Landscape floating vertical thumb pill leaving ~95% of the screen usable" width="640" />
</p>

---

## What's Included (Zero Bloat — v1.4.2)

No custom themes, no font swaps, no clipboard mod packs, no cluttered custom settings screens — just 7 surgical patches using resilient bytecode fingerprints with zero hardcoded R8 names:

1. **Rambler in Standard Voice Toolbar**
   - Routes Rambler into Gboard's rich Standard Voice Toolbar (`[≡] [⌨] [contextual chips] [↵] [⌫] [🎤✨]`) instead of Google's stripped-down empty 2-icon Rambler pill.
   - Suppresses the idle `"Paused"` banner, hides Rambler's blank listening status view instead of posting an empty `""` banner, and lowers Rambler's status priority from `PREEMPTIVE_NON_INTERRUPTIBLE` to `PREEMPTIVE_WITH_SUPPRESSION` so proactive chips (**Clipboard**, **Autofill**, **Undo**, **Full transcript**, **Spell-check**) stay visible and tappable in the strip even with Hot Mic on.
   - Enables Google's native **Action / Enter / Search / Send** button (`[↵]` / `[🔍]`) on the horizontal phone toolbar.
   - Tightens portrait button widths (`36dp` inner / `40dp` outer) and margins to give the center suggestions strip ~80dp more room (leaving the landscape floating vertical pill untouched).
   - Restores the **minimize button (`⏬`)** next to close (`✕`) on the full-keyboard Rambler header.
   - **`[≡]` Overflow Menu Quick Toggles:** adds three native rows at the bottom of the collapsed Voice Toolbar's `[≡]` menu for one-tap **Faithful mode: On/Off**, **Hot mic: On/Off**, and **Voice: Cloud / On-device** switching (persisted to Device-Protected SharedPreferences with short Toast feedback).
2. **Full Transcript Suggestion Chip**
   - Whenever Rambler AI alters what you spoke on a normal dictation turn, surfaces Gboard's native momentary **`Full transcript`** chip alongside **Undo** — backed by universal `ThreadLocal` raw-ASR segment restoration (preserving leading whitespace) so it reliably appears as an escape hatch in both Faithful Mode and stock mode.
3. **Faithful Mode (ON by default)**
   - Replaces the old Verbatim Mode with a bare **Smart Verbatim** directive sent in the Cloud S3 session Bundle: preserves your exact wording, phrasing, nuance, and full length of detail without AI summarizing or paraphrasing, while keeping natural filler cleanup, local self-corrections, and punctuation polish.
   - On-device (`MUSE_LITE`) already follows a faithful cleanup pipeline natively.
   - Toggle it from the **`[≡]` overflow menu** or **Settings → Voice typing → Rambler** (default **ON**).
4. **Auto-Collapse to Voice-First Pill (Hot Mic)**
   - Automatically opens normal text fields directly into the collapsed voice-first pill with Rambler dictation already **listening (hot mic)** — fast ~75ms launch after the input view and Rambler activate, reusing the exact `LAUNCH_JETSON_IME` (`-10217`) event a real mic tap produces so onboarding/quota/permission gates still apply.
   - Toggle Hot Mic on/off from the **`[≡]` overflow menu** or **Settings → Voice typing → Rambler** (default **ON**; when off, the pill still opens collapsed and waits for a mic tap).
   - Cancels pending launches immediately on keyboard deactivation (`onDeactivate`) and wraps hot-mic dispatch in an in-flight guard so it can **never** accidentally toggle off an already-listening session (user taps on the mic still stop dictation normally).
   - Skips passwords, PINs, numbers, phone numbers, emails, URIs, and Gboard's internal emoji/GIF search bar — those fields open normally and never start the mic.
   - Tapping **`[⌨]`** keeps full QWERTY open for the rest of that input session (dictation continues in the Rambler header while expanded, as with a manual mic tap).
5. **Voice-First Phenotype & Flags**
   - Restores stock Gboard baseline Phenotype flags on renamed packages (preventing typing/prediction regressions) and enables Rambler + Voice Toolbar Action key flags, on-device voice-corrections learning (MuseStats cache so words you fix after dictating are remembered and suggested back), and misc voice flags (SBG availability-check coalescing, Bluetooth mic setting, dictation deactivation delay, close-proactive-suggestions button).
6. **Cloud/Local Dictation Backend**
   - Adds a native **Cloud / On-device** selector pair (same row style as Gboard's Rambler/Standard dictation-type selector) at the bottom of the stock Rambler voice typing settings page (**Settings → Voice typing → Rambler**): **Cloud** (default, S3 streaming) or **On-device** (MUSE_LITE: local SODA ASR + local LLM via AICore — ideal on Pixel 10's Tensor TPU for privacy/offline use).
   - Properly persists Google's own override pref (`pref_key_ad_backend_override`) in **Device-Protected (`DE`) storage** so on-device (`MUSE_LITE`) genuinely activates, and enables background download of the on-device Lite models plus the no-network fallback recognizer (`jetson_no_network_fallback_strategy=1`). Switching takes effect on next keyboard start.
7. **Package Rename (`Gboard Voice`)**
   - Installs cleanly **side-by-side without root** as `com.topgboard.voicefirst` (**Gboard Voice**) so your stock `com.google.android.inputmethod.latin` stays completely untouched.

---

## Install via Morphe Manager (On-Device)

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. In Morphe Manager, go to **Settings → Patch sources → Add source** and paste:
   ```text
   https://raw.githubusercontent.com/eggmasonvalue/gboard-voicefirst/main/patches-bundle.json
   ```
3. Select a stock **Gboard** (`com.google.android.inputmethod.latin`) `arm64-v8a` APK (from your phone or APKMirror), apply the 7 **Gboard Voice-First** patches, and install.
4. Enable **Gboard Voice** in **System Settings → Keyboard → On-screen keyboard**, grant Microphone permission, and enable **Rambler** under **Gboard Voice settings → Voice typing**.

> **Note:** Tested on Google Pixel 10 (Android 17, `arm64-v8a`) with stock Gboard `18.8.4`. If your device requires 16 KB page alignment (Android 15+) or split APK merging, the desktop CLI script below handles merging, resource sanitization, 16 KB `zipalign`, and persistent signing automatically.

---

## Build & Install via Desktop CLI (ADB)

Requires Java 17+, Python 3, ADB, `kotlinc` (2.4+), Android SDK `build-tools/35.0.0` (`d8`, `zipalign`, `apksigner`), `platforms/android-35/android.jar`, and Morphe CLI `patcher.jar` under `./tools/`.

```bash
# 1. Build GboardVoiceFirst.mpp, patch your stock Gboard APK, 16KB-align & sign
./gboard-voicefirst-patch/scripts/build-apk.sh --input /path/to/stock-gboard.apk

# 2. Install side-by-side via ADB (preserves settings across rebuilds via local keystore)
./gboard-voicefirst-patch/scripts/install.sh
```

- Pass `--phase1` to `build-apk.sh` to build without the **Full Transcript**, **Auto-Collapse**, and **Faithful Mode** patches.
- Pre-built Gboard APKs are intentionally **not** distributed in this repository — always patch from your own verified stock Gboard APK.

---

## License

[MIT](LICENSE)
