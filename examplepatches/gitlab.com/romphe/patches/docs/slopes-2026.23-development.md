# Slopes 2026.23 development results

Local patches for `com.consumedbycode.slopes` 2026.23 (code 4131):
**Unlock premium** and **Remove notification pause action**. All prior
supported versions (`2026.16`, `2026.19`, `2026.21`, `2026.22`) remain supported.

## Input identity

- Source:
  `com.consumedbycode.slopes_2026.23-4131_4arch_6dpi_24lang_b074f1e33010d250e983fc0348c6ed19_apkmirror.com.apkm`
  (clean input, preserved). SHA-256
  `626ccebf60e3cfdf2a54c5b62a7a3e9a86d88817fe090c07c0d254fbc9ddfcc1`.
- Merged with APKEditor 1.4.9 into
  `artifacts/verification-2026-12-29/slopes-2026.23-original.apk`.
- Binary manifest (`aapt2 dump badging`): package `com.consumedbycode.slopes`,
  version `2026.23`, version code `4131`, minimum SDK 32, target SDK 36.

## Analysis

- **Unlock premium** (`patches/src/main/kotlin/app/slopes/patches/PremiumPatch.kt`):
  All three structural fingerprints match uniquely (`1/1`) in 15,178 classes on
  `Lz2;` (`j()Ljava/time/Instant;` with `.locals 2`, `k()Z`, and `i()Z`).
- **Remove notification pause action**
  (`patches/src/main/kotlin/app/slopes/patches/RemoveNotificationPausePatch.kt`):
  `recordingNotificationBuilderFingerprint` matches uniquely (`1/1`) on
  `Lx37;->g(Lo37;)Landroid/app/Notification;`. The 6-instruction
  `"command_pause"` block calls `Lx37;->j(Ljava/lang/String;II)Lfr5;` and adds
  the action to the `ArrayList`. `"android.requestPromotedOngoing"` and
  `RecordingService`'s in-app `"command_pause"` handling remain intact.

## Verified locally

- `./gradlew buildAndroid --no-daemon` succeeds (`patches/build/libs/patches-1.5.0.mpp`).
- Morphe Desktop 2.6.3 applies both patches to the clean merged `2026.23` input
  (`Changed 2 of 15178 classes to mutable`).
- `scripts/check_slopes_patch.py` PASS: `Lz2;` returns far-future instant;
  `k()Z` and `i()Z` return true; 15,178 original classes retained.
- `scripts/check_slopes_notification_pause_patch.py` PASS: `Lx37;->g` removed
  Pause action only; Resume/End/Live Update and `RecordingService` intact;
  15,178 original classes retained.
- `apksigner verify --print-certs` passes (CN=Morphe).

## Limits

Patched 2026.23 was validated on device via `1.6.0-dev.1` on 2026-12-29.
Server-synced features may still require a real entitlement. Local pass status
is not a genuine purchase or server entitlement.
