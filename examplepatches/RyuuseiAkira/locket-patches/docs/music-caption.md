# Music caption

**Patch name:** `Caption overlays, polls & copy` *(sub-feature: Music caption)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAPTIONS**)

Brings back the iOS-gated **Now Playing** music caption card inside Locket's Android caption picker.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) — wraps `androidMusicCaptionSendEnabled()` behind `RNFBConfigModule["android_music_caption_send_enabled"]`.

## How it works

Locket gates the Now Playing music caption card behind the `android_music_caption_send_enabled` Remote Config getter. When enabled in Akira Patches Settings (and not Master-Paused), the getter returns `true` so the Music caption card stays available on Android.

## Attribution

Concept and `android_music_caption_send_enabled` discovery by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (commit `79ee42de`, GPL-3.0); re-engineered with runtime Settings gating for Akira Patches.
