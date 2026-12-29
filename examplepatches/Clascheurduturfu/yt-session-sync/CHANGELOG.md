# Changelog

## v0.1.5 (2026-12-28)

- **Android (`patches-0.1.5.mpp`):**
  - Added **Ignore Shorts** toggle (default **ON**) under **Settings → Morphe → Player → Miniplayer → Cross-device session sync**.
  - Blocks Morphe's `PlaybackSessionPatch.update()` from overwriting your saved video and queue with a Short (`kind == "SHORT"`) or clearing it when *Disable Shorts resuming on startup* triggers on a Short.
  - Also skips incoming remote `SHORT` sessions on pull when **Ignore Shorts** is enabled.
  - Verified compatibility with Morphe patches `v2.8.0` and `v2.9.0-dev.4`.

## v0.1.4 (2026-12-16)

- **Android (`patches-0.1.4.mpp`):**
  - Default `Device name` to `android.os.Build.MODEL` (e.g. `SM-S948B`, `SM-X810`) when left blank, so multiple Android devices (phone + tablet) get distinct labels automatically.
  - Removed the same-device warm-resume skip; monotonic `updatedAt` comparison (`remoteTs > localTs`) now allows warm-resume sync cleanly across multiple Android devices.
  - Added cold/warm pull diagnostics in logcat (`YtSessionSync`).
- **Browser extension (`v0.1.2`):**
  - Auto-reinjects `content.js` into open `youtube.com` tabs on install/reload with proper listener cleanup.
  - Added manual **⬆ Push Tab** button in the popup.
  - Uses `optional_host_permissions` requested cleanly on Save/Test for user-supplied sync domains.
- **Reference server (`server-example/server.py`):**
  - Added zero-dependency Python 3 `GET`/`PUT`/`DELETE` reference implementation with bearer auth, CORS, monotonic `updatedAt` guard, and atomic `0600` persistence.

## v0.1.3 (2026-12-15)

- Fixed Miniplayer switch persistence bug where re-adding preferences reset `BooleanSettingPreference` save state; preferences are now ordered in-place without calling `removeAll()`.
- Fixed startup-deadline race when fast remote `GET` completed before `onActivityResumed`.

## v0.1.2 (2026-12-15)

- Positioned the Cross-device session sync UI directly below **Continue watching on startup** inside **Player → Miniplayer**.
- Added `Utils.getContext()` fallback when **Continue watching on startup** is enabled mid-session.

## v0.1.1 (2026-12-15)

- Fixed ART register verifier type safety by hooking `PlaybackSessionPatch` methods at index 0 / immediately after call sites reusing `registersUsed`.

## v0.1.0 (2026-12-15)

- Initial standalone multi-bundle add-on patch implementing HTTP `GET`/`PUT` sync on top of Morphe's `PlaybackSessionPatch`.
