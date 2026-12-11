## [1.2.1](https://github.com/balu100/GoogleDialerEnableCallRecording/compare/v1.2.0...v1.2.1) (2026-12-11)

The current bundle contains one patch, **Clone Google Phone and enable call recording (248 test)**. Use the original Google Phone `248.0.1022333004` ARM64 APK, version code `20264708`. Refresh the existing patch source in Morphe to get v1.2.1. This release removes the older patch options that could be selected for the wrong APK.

> [!CAUTION]
> **Two-sided call recording currently fails on my POCO X8 Pro Max.** HyperOS denies the clone access to `VOICE_CALL` (`missing perms for source 4`). The patch applies the clone and enables the Record button. [Android documentation](https://developer.android.com/reference/android/media/MediaRecorder.AudioSource#VOICE_CALL)

## [1.2.0](https://github.com/balu100/GoogleDialerEnableCallRecording/compare/v1.1.0...v1.2.0) (2026-12-08)

### Google Phone 248 support

- Added **Clone Google Phone and enable call recording (248 test)** for Google Phone `248.0.1022333004` (version code `20264708`). It creates the separate `com.google.android.dialer.morphe` app and applies the manual Record button and clone fixes in one step.
- The previous Google Phone 241 patches are included. In Morphe, update the existing GitHub source and select the patch for your APK version.

> [!CAUTION]
> **Two-sided call recording currently fails on my POCO X8 Pro Max.** On HyperOS `OS4.0.7.0.XPLEUXM`, Android denies the renamed clone access to the direct `VOICE_CALL` stream (`missing perms for source 4`), even when it is the default phone app. [Android documentation](https://developer.android.com/reference/android/media/MediaRecorder.AudioSource#VOICE_CALL)

The 248 clone uses the app's built-in recorder. The published bundle was applied successfully to the original 241 and 248 APKs in Morphe Desktop. The 248 recording limitation comes from the earlier phone test.

## [1.1.0](https://github.com/balu100/GoogleDialerEnableCallRecording/compare/v1.0.0...v1.1.0) (2026-10-14)

### ✨ New Features

* handle rejected DroidGuard connections in Google Phone clones ([5e45b16](https://github.com/balu100/GoogleDialerEnableCallRecording/commit/5e45b1653ac5637ac396ac2aa679e602a4971b53))

## 1.0.0 (2026-10-14)

### ✨ New Features

* add Google Phone call recording patch ([5f59ac0](https://github.com/balu100/GoogleDialerEnableCallRecording/commit/5f59ac0fda8404b9fff636cb8b8ce3f52b381194))
