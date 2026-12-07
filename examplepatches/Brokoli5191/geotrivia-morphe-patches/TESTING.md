# Test report (v1.9.8)

Tested on 2026-12-01.

## Environment

- Morphe Desktop 2.5.0
- Morphe patcher 2.7.0 (used by the patch bundle)
- JDK 21 (Temurin)
- Android SDK 36
- Android 15 / API 35 x86_64 emulator with arm64 NDK translation
- Test inputs:
  - `Geotrivia - v3.3.1.apk` (provided base split, no native libraries)
  - Complete Geotrivia 3.3.1 installed APK pulled from the test phone (arm64 libraries)

## Results

| Test | Result |
|---|---|
| Build `patches-1.9.8.mpp` | PASS |
| Patch bundle signature (`MorpheSig1`) | PASS |
| Public GitHub source resolves `patches-bundle.json` | PASS |
| Remote source downloads and verifies v1.9.8 | PASS |
| Apply both patches to 3.3.1 | PASS |
| Apply both patches to 3.2 with `--force` | PASS |
| 3.2 without `--force` | Patches correctly skipped as incompatible |
| Control: 3.2 with no patches | FAILS as expected: `LicenseActivity`, license error |
| 3.2 with PairIP patch | App starts; React Native main runs; no `LicenseActivity` |
| Repeated PairIP check window | No license/close event after >15 minutes |
| `EntitlementInfosMapperKt.map` on patched 3.3.1 DEX | PASS: active map contains `Geotrivia Pro` |
| `EntitlementInfosMapperKt.map` on patched 3.2 DEX | PASS: active map contains `Geotrivia Pro` |
| Tampered `.mpp` | Rejected while loading |
| Archive video button patch on 3.3.1 bundle | PASS: byte table verified, SHA-1 footer updated, disassembly shows `archive.watch_video`, watchVideo closure and Play icon |
| Full 3.3.1 app runtime | PASS: full APK pulled from the test phone (including arm64 libraries) starts on the emulator |
| Unlock Pro patch | PASS: guest home screen shows no Pro banner; local `geotrivia-home-pro-status` becomes `free:false`; ads are disabled without the Pro + ads patch |
| Archive UI with new patch | PASS: the archive screen shows the large `Watch video` action without the undertext; no `Pro access unavailable` button |
| Ad privacy patch | PASS: app starts without the UMP consent form; ad SDK initializes and requests are forced non-personalized |
| AMOLED patch | PASS: dark-mode settings/screen background is pure black; cards keep their colors |
| Remove randomize button patch | PASS: one archive button per game row; it fills the freed width |
| Hide game action buttons patch | PASS: the complete randomize/archive row is gone; the game cards remain playable |
| Pro + rewarded ads patch | PASS: with Pro active, the ad SDK still initializes. Real rewarded ad fill must be tested on a device with Play services |
| Combined all patches | PASS: PairIP + Pro + archive video + ad privacy + Pro + ads + AMOLED + remove randomize apply together; app starts without a crash; one wide archive button per row; dark background is pure black; archive shows the large `Watch video` action without undertext; no UMP form |
| Hide action buttons combined | PASS: the same build with Hide game action buttons also starts cleanly; the home screen shows only the game cards |
| Material You icon patch | PASS: blue ocean and white eye backgrounds are transparent; green land and the face are opaque as the themed foreground. The launcher background therefore shows through the ocean instead of using a hardcoded gray. Stored as `drawable/geotrivia_monochrome` and verified in an `AdaptiveIconDrawable` render with a simulated themed background. |
| Material You icon on 3.3.1 | PASS: the patch no longer depends on the `ic_resume` drawable, which only exists in 3.2 |
| Release workflow | PASS; v1.9.8 published and downloadable from the public source |

## Limitations

- The provided 3.3.1 file is a base split without native libraries. The full
  3.3.1 runtime test used the complete installed APK pulled from a test phone,
  including its arm64 native libraries.
- The archive test used the real 3.3.1 app on an Android 15 x86_64 emulator with
  arm64 NDK translation. The archive screen showed the restored `Watch video`
  action. The actual rewarded-video playback was not completed in the emulator.
- RevenueCat was not configured on the emulator because its Play services are
  outdated. The Pro patch therefore also forces the local `hasPro` flag in the
  Hermes bundle, and the native entitlement map hook is still applied. The
  guest-session Pro state and the removed Pro banner were verified at runtime.
- The normal per-puzzle ad unlock and the server-side archive check are not
  bypassed by design. An archived game can still return HTTP 403 without a real
  server-side Pro entitlement.
- The emulator launcher did not recolor any app when its Themed icons toggle was
  enabled, so the icon patch was verified by rendering the patched
  `AdaptiveIconDrawable` monochrome layer in the emulator with a theme tint, not
  by a launcher screenshot.
