# Deezer X0R (`deezer.android.app`)

- **Verified Target Versions:** `9.0.27.3`, `9.0.26.3`, `1.0.1.1` (real APK patched & dual-device verified), `experimental`
- **Live Patch Count:** **9 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 8 telemetry/privacy/playback-UX/display/system patches)**
- **Extension Module:** `extensions/deezer/` -> `extensions/deezer.mpe` (`DeezerSettingsActivity`, `zaxor-deezer://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** Deezer `1.0.1.1` Clone `3cb96289...` (`10.15 MB`, `5/5` DEX OK, `9/9` `--validate` PASS) — **Dual-Device FIFO PASS**: Non-Root Android 12L `127.0.0.1:16544` (`SU=NO_SU`, `hub_pid=9436`, `0` fatals) & Physical ARM64 Android 15 `49d8c506` (`hub_pid=19555`, `0` fatals).
- **Strict Policy & Security Boundaries:** Excluded `AudioPatchLab/deezer-morphe-patches` (`NONE` license) and all paid Deezer Premium / HiFi / FLAC / offline-DRM entitlement bypasses.
- **Attributions:** `johninnld/nl-morphe-patches`, `LuckyTheCookie/unison-morphe-patches` (GPL-3.0 / MIT).
