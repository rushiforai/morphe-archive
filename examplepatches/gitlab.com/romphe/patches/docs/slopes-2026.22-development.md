# Slopes 2026.22 development results

Local patches for `com.consumedbycode.slopes` 2026.22 (code 4091):
**Unlock premium** and **Remove notification pause action**. All prior
supported versions (`2026.16`, `2026.19`, `2026.21`) remain supported.

## Input identity

- Source:
  `com.consumedbycode.slopes_2026.22-4091_4arch_6dpi_24lang_5165177ec4fa3ab60b1eeb2afcfce585_apkmirror.com.apkm`
  (clean input, preserved). SHA-256
  `43a943cc3b0fc6b07d66a22eb145815083b3e0181b272f647f788544db312912`.
- Extracted `base.apk`: SHA-256
  `1019c448344207c4e0255e0d623e99df4da4ceb460147a3113071cc649d916b9`.
- Merged with APKEditor 1.4.9 (`m -validate-modules`): SHA-256
  `6abbf78fe1af0ddac8be6c433b6664f75dd636eed6c543f9e387f60b847f007c`.
- Binary manifest (`aapt2 dump badging` on `base.apk`): package
  `com.consumedbycode.slopes`, version `2026.22`, version code `4091`,
  minimum SDK 32, target SDK 36.

## Analysis

- **Unlock premium** (`patches/src/main/kotlin/app/slopes/patches/PremiumPatch.kt`):
  All three structural fingerprints match uniquely (`1/1`) in 15,176 classes on
  `Lz2;` (`j()Ljava/time/Instant;` with `.locals 2`, `k()Z` with `.locals 2`,
  `i()Z` with `.locals 3`). No PairIP classes are present.
- **Remove notification pause action**
  (`patches/src/main/kotlin/app/slopes/patches/RemoveNotificationPausePatch.kt`):
  `recordingNotificationBuilderFingerprint` matches uniquely (`1/1`) on
  `Lv37;->g(Lm37;)Landroid/app/Notification;`. R8 reordered the notification
  action helper parameters from `(I, I, Ljava/lang/String;)` in `2026.21` to
  `(Ljava/lang/String;, I, I)` in `2026.22` (`invoke-virtual {v0, v3, v9, v8},
  Lv37;->j(Ljava/lang/String;II)Lcr5;`); the patch accepts both parameter
  layouts and removes only the 6-instruction `"command_pause"` block before
  `:goto_9`.

## Verified locally

- `./gradlew buildAndroid generatePatchesList --no-daemon` builds
  `patches/build/libs/patches-1.3.0.mpp` (with `classes.dex` and
  `Patcher-Version: 2.9.1`) and updates `patches-list.json`.
- Morphe Desktop 2.8.0 applies both patches to the clean
  merged `2026.22` input (`Changed 2 of 15176 classes to mutable`).
- `scripts/check_slopes_patch.py` PASS (`Lz2;` returns far-future instant;
  `k()Z` and `i()Z` return true; 15,176 original classes retained).
- `scripts/check_slopes_notification_pause_patch.py` PASS (`Lv37;->g` removed
  Pause action only; Resume/End/Live Update and `RecordingService` intact;
  15,176 original classes retained).
- Android `apksigner verify --verbose` passes (v2 scheme, 1 signer).
- `1.3.0-dev.1` was user-validated on device via Morphe Manager before
  promotion to stable `1.3.0`.

## Limits

Server-synced features may still require a real entitlement. Local pass status
is not a genuine purchase or server entitlement.
