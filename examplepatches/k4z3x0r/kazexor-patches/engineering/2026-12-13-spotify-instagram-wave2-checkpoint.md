# Engineering Checkpoint — Spotify Hidden Labs & Instagram Wave 2 (2026-12-13)

## Summary
Completed and verified two major clean-room upgrades across the KazeXor 8-app portfolio (**524 total modular patches**):

1. **Spotify (`47` patches, target `9.2.8.2987`):**
   - Added 4 standalone Hidden Lab patches (`SpotifyHiddenLabPatches.kt`, 18 bytecode-verified RemoteConfig flags):
     - `Karaoke Vocal Isolation Lab`
     - `Podcast Transcript & Video PiP Lab`
     - `Playback Speed v2, Queue Peek & Fade Lab`
     - `AI DJ Persona v2 & Car Lossless Badge Lab`
   - Real-APK Morphe patch (`45/45` applied in `9.2s`, `0` errors) + signed clone `com.spotify.music.x0r` installed and cold-started on Xiaomi `22081212G` (`49d8c506`, Android 15): `PID=24133`, `zaxor-spotify://settings` deep-link fired, `0` FATAL / `0` VerifyError.

2. **Instagram (`42` patches, target `458.0.0.58.163`):**
   - Wired `TigonRequestBuilder.<init>(String, String)` in `InstagramHookEngine.ensureInstagramTigonFilterHook()` to `InstagramHooks.filterTigonUrl(String)` (zero hardcoded obfuscated `LX/*` names; preserves `/live/` and `broadcast/` endpoints 100%).
   - Wired `ClipboardManager.OnPrimaryClipChangedListener` in `InstagramRuntime` to `InstagramHooks.sanitizeClipboardText(String)` with recursion guard.
   - Added 5 clean-room Wave 2 patches (`InstagramPowerWave2Patches.kt`):
     - `Instagram Reels Auto-Mute & Volume Guard`
     - `Instagram High-Res Media Upload Enabler`
     - `Instagram Clipboard Tracking Auto-Sanitizer`
     - `Instagram Explore & Search History Purge`
     - `Instagram Hardware AV1 & HEVC Reels Decode`
   - Added `InstagramHooksTest.java` (JUnit 4).
   - Real-APK Morphe patch (`41/41` applied in `6.6s`, `0` errors) + signed clone `com.instagram.android.x0r` installed and cold-started on `49d8c506`: `PID=13358`, `zaxor-instagram://settings` deep-link fired, `0` FATAL / `0` VerifyError.

3. **Portfolio & Device Version Audit (`49d8c506`):**
   - Verified all 8 apps (`Zalo 26.12.01`, `Locket 2.2.3`, `Messenger 590.0.0.61.199`, `Netflix 9.95.0 build 3 74836`, `Maps 26.49.00.1032234246`, `Spotify 9.2.8.2987`, `Photos 8.4.0.1038368332`, `Instagram 458.0.0.58.163`) match latest official Stable releases.
   - Cold-started all 6 installed clone packages on `49d8c506` with `0` FATAL / `0` VerifyError (`Locket` & `Netflix` stock-only on device, untouched per `AGENTS.md` Rule 15).

## Verification Status
- `.\gradlew.bat :patches:test :patches:checkAndroidApi :extensions:instagram:test :extensions:spotify:test :extensions:zalo:testDebugUnitTest :patches:generatePatchesList :patches:jar`: **PASS** (`BUILD SUCCESSFUL`, 524 unique patches).
- `python scripts/provenance_attribution_gate.py --strict`: **PASS** (`sources=1237`, `modified_by=0`, `patches=524`, `errors=0`, `warnings=0`).
- `python scripts/bytecode_safety_gate.py --strict`: **PASS** (`HIGH=0`).
- `python scripts/portfolio_quality_gate.py`: **PASS** (`prod_files=1245`, `so_16kb=1/1`, `blockers=0`, `warnings=0`).
- Physical device interactive UI/network testing beyond cold-start & deep-link launch: `MANUAL_TEST_REQUIRED` / `REAL_DEVICE_TEST_REQUIRED` (for stock-only Locket/Netflix).
