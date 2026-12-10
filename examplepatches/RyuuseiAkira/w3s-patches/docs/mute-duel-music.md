# Mute Code Duel music

- **Patch name:** `Mute Code Duel music`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`muteDuelMusic`, off by default in Settings)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`MuteDuelMusicPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/MuteDuelMusicPatch.kt)

## What It Does

Starts Code Duel / Code Clash background music muted by default when no explicit preference has been saved yet, while still honoring the in-game audio mute/unmute button (`"true"` / `"false"` in `w3s-duel-music-muted`) and preserving your audio choice across sign-out.

## How It Works

1. **Default-mute fallback (`MuteDuelMusic.defaultMuted`):**
   - Rewrites the `STORAGE_KEYS.duelMusicMuted` initialization promise in `115cfd76b17db542.js` (`1.0.11`) / `c710362f17c95802.js` (`1.0.8`) so `null` (unset key) and storage read errors resolve to `AkiraRuntime.enabledExpr("muteDuelMusic")`, whereas explicit `"true"` or `"false"` values set via the in-game speaker button continue to take precedence.
2. **Sign-out persistence:**
   - Registers `"w3s-duel-music-muted"` via `JsChunkWorkspace.registerPreservedStorageKey(...)` so signing out or switching accounts does not wipe the saved mute preference.
