# Changelog

## [2.0.0] - 2026-12-29

### Added
- Full 9-patch modular Gboard ASR Standalone suite (no GboardSamsung fork):
  - **GigaAM-Dev & Cloud Voice** with selectable offline native engines (`all`, `gigaam`, `tinyasr`, `none`), GigaAM GGUF (`GigaAM-Dev` / `Multilingual v2`), lightweight `TinyASR`, and cloud ASR (`ElevenLabs Scribe v2`, `Deepgram Nova-3`, `Groq Whisper v3 Turbo`).
  - **Voice Spacebar Trigger** (push-to-talk on the right edge of the spacebar + hide header mic option).
  - **External YDIC Dictionary** with full-dictionary prefix/typo lookup, next-word suggestions, stock strip hiding, and native toolbar reveal on dismiss.
  - **Per-app keyboard language** automatic language switcher per installed app.
  - **iOS Emoji** (`AppleColorEmoji.ttf`) and **iOS Keyboard Sounds** (standalone SoundPool + automatic pack extraction for upstream `vortexnode/GboardSamsung`).
  - **Disable telemetry & federated learning** and **Remove promotional banners**.
  - **Standalone Package Rename** (optional, default off) for installing side-by-side without `GboardSamsung`.
- Automated `patches-list.json` generation and one-link Morphe Manager `main` / `dev` channel support.

### Fixed
- Expert Mode 1-pass compatibility with unmodified upstream `vortexnode/GboardSamsung` (`SoftKeyView` post-bind helper hook leaves `SoftKeyView.bind` untouched so `GboardSoftKeyFamilyComposer` passes in any patch order).
- UTC timestamp format in `patches-bundle.json` for accurate relative time display in Morphe Manager.

## [1.5.0] - 2026-12-26

### Added
- Synced cloud ASR (ElevenLabs, Deepgram, Groq), live streaming transcript buffer, ping test, and Morphe dark settings UI.
