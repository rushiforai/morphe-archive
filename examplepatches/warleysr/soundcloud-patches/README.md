# SoundCloud Morphe Patches

Custom [Morphe](https://morphe.software) patches for SoundCloud (`com.soundcloud.android`).

## Patches

### Double-tap to seek
- **Double-tap left** on the player artwork to rewind **10s** (`« 10s`)
- **Double-tap right** on the player artwork to fast-forward **10s** (`10s »`)
- **Keep tapping** within 800ms to accumulate seek time (`20s`, `30s`, `40s`, ...) — YouTube-style overlay & ripple animation
- **Single tap** still pauses/resumes playback normally (after double-tap confirmation)
- Configurable `seekSeconds` option (default: `10`)

## Supported Versions
- SoundCloud `2026.12.04-beta` (APKM, Android 12L+ / minSdk 32)

## Using in Morphe Manager
Add this remote patch source URL in Morphe Manager:
```text
https://raw.githubusercontent.com/warleysr/soundcloud-patches/main/patches-bundle.json
```
Or download the latest `patches-*.mpp` directly from [Releases](https://github.com/warleysr/soundcloud-patches/releases/latest).
