# Changelog

## 1.4.0 — 2026-12-16

- Adapts the existing patches to **Deezer 9.0.29.2** (Android 9+, original XAPK archive).
- Restores the now-playing indicator for playable uploaded MP3s in playlists.
- Adds a separate **Fix crossfade** patch for invalid CPU frequency reports.

## 1.3.0 — 2026-12-11

- Adapts the existing patches to **Deezer 9.0.28.3** (Android 10+).
- Restores lyrics loading.

## Earlier published changes since Deezer 9.0.27.3

### 1.2.4 — 2026-11-25

- Ports the patches to Deezer 9.0.27.4.
- Removes obsolete PairIP startup restoration code, since that app build starts directly with `DZMidlet`.
- Removes the extra audio-quality-choice patch and retains native account quality choices.

### 1.2.3 — 2026-11-25

- Removes the Basic choice from the experimental quality picker. This picker was subsequently removed in 1.2.4.

### 1.2.2 — 2026-11-25

- Restores Deezer's original user-session persistence by removing the preventive empty-user save guard introduced in 1.2.1.

### 1.2.1 — 2026-11-25

- Selects the requested search/history track through the native playback action.
- Preserves the current track when starting its mix and restores on-demand playback after a cold start.
- Updates provider references for the optional package suffix and suppresses the local mandatory welcome-offer redirect.
- Adds a temporary user-save guard and experimental quality choices, later removed as described above.

### 1.2.0 — 2026-11-19

- Adds support for Deezer 9.0.27.3 and restores its protected startup.
