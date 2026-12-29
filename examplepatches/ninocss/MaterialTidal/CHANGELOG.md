# MaterialTidal v0.7.0

A huge update adding **Jam Sessions**, **Last.fm & ListenBrainz scrobbling**, **Smart DJ (AutoMix)**, **custom fonts**, and a major polish pass across the UI.

---

## ✨ What's New

### 🎉 Jam Sessions (Shared Queue)
Listen together in real time without handing your phone around:
- **Zero-install browser guests:** Start a Jam, share the QR code or link, and friends join via a dark Material 3 web app right in their browser — no app or TIDAL account needed. They can search TIDAL, add tracks, play next, and see live cover/progress.
- **App-to-App Jams:** MaterialTidal devices discover nearby sessions automatically over Wi-Fi, or connect over the internet using 6-character room codes (optional self-hosted Cloudflare Worker relay included in `docs/jam-relay/worker.js`).
- **Host controls:** Manage whether guests can control playback, edit the queue, or remove tracks. Active sessions stay alive in the background.

### 📊 Last.fm & ListenBrainz Scrobbling
- Built-in scrobbling with Now Playing updates and configurable scrobble thresholds (`50%` / `75%` / `90%`).
- Supports Last.fm login (password is used once to fetch a session key and never stored) and ListenBrainz tokens, including custom/self-hosted servers.
- Includes a reliable offline queue (up to 500 tracks) with automatic retry and manual sync.

### 🎧 Smart DJ Transitions (AutoMix) *(opt-in)*
An optional dual-player transition engine that replaces classic Crossfade:
- Mix styles: **Auto**, **Club Bass-Swap**, **Filter Sweep**, and **Echo-Out & Cut**, with silence trimming and gapless album preservation.
- Optional **on-device BPM & Camelot key analysis** with ±6% pitch-preserving tempo sync.
- Optional **vocal/stem isolation** (Mid/Side DSP or your own local HTDemucs server).

### 🔤 Custom & System Fonts
Replace TIDAL's bundled font with your Android system font, Roboto, Serif, Monospace, or any custom `.ttf`/`.otf` file — while optionally keeping monospace for timers and technical labels.

### 🛠️ Developer Flags & Telemetry Blocker
- Unlock TIDAL's **32-bit float audio output**, hidden **Debug Menu**, and log export.
- Blocks Datadog telemetry out of the box.

### 🎨 Splash Screen, Loading & Settings Polish
- **Theme-aware splash screen:** Cold starts now match your Light / Dark / System / AMOLED theme using Monet colors.
- **Morphing loading indicators:** Extended across pull-to-refresh and progress indicators with reduced-motion support.
- **Expanded settings:** `Settings → MaterialTidal` now has **96 live options** (up from 67) with dedicated sub-pages for Jam, Scrobbling, Smart DJ, Typography, and Developer & Privacy.
- **Better organization:** All 22 patches are now grouped into clean Morphe Manager categories (`Theme`, `Layout`, `Navigation`, `Audio`, `Gestures`, `Integrations`, `Performance`, `Settings`).

---

## 🔧 Improvements & Fixes
- **Play Queue:** Smoother drag-and-drop (no more bouncing near the top), lifted card animation, better light/dark contrast, and rounded swipe-to-remove slots.
- **Swipe gestures & covers:** Swiped rows now morph into rounded cards over full-row action slots, and `Liked Songs` / `Favorite Tracks` / `Downloaded Tracks` covers now get rounded corners like playlists.
- **Menus & Search:** Sort & Show dialogs now appear as anchored M3 Expressive dropdowns instead of centered popups; search bar padding and centering fixed.
- **Compatibility:** Classic Crossfade is now labeled `Crossfade (classic)` / `Crossfade (Legacy)` and defers to Smart DJ when enabled.
