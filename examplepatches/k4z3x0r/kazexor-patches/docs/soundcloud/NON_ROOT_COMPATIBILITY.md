# Non-Root Production Compatibility Audit (`com.soundcloud.android`)

## Production Runtime Invariant

Every single patch and runtime helper in the **SoundCloud X0R** suite (**62 patches**: 1 base Settings Hub + 61 feature patches) operates strictly inside the standard Android application sandbox (API 26–35+).

**Zero production dependencies on:**
- Root access (`su`, `/system/bin/su`, `Runtime.getRuntime().exec`)
- Magisk, KernelSU, APatch, LSPosed, Xposed, or external hooking frameworks
- Privileged helper apps, system partition changes, disabled SELinux, or active ADB

## Automated Static Audit Enforcement

`SoundCloudExtensionSyncTest.kt` automatically scans every `.java` file in `extensions/soundcloud/src/main/java` and every `.kt` file in `patches/src/main/kotlin/app/zaxor/patches/soundcloud` on every `:patches:test` run and fails the build if any forbidden root, DRM, or security-bypass token appears (`su -c`, `/system/bin/su`, `Runtime.getRuntime().exec`, `CertificatePinner`, `HostnameVerifier`, `co.datadome.sdk`, `ShortLivedLicenseRepository`, `DeviceManagement`, `ExternalDownloadMenuItem`, `bypass_ssl_pinning`).

## Android API Level & Permission Footprint

- **Minimum Extension API**: Android 8.0 (API 26), verified via `AnimalSniffer` (`:patches:checkAndroidApi`) on D8-desugared bytecode.
- **No additional dangerous Android permissions added** to `AndroidManifest.xml` (and `RemovePhonePermissionPatch` strips `READ_PHONE_STATE`).
- **Android 13+ (API 33+) BroadcastReceiver safety**: `SoundCloudNoisyGuard` passes `Context.RECEIVER_NOT_EXPORTED` on API 33+.
- **Android 13+ (API 33+) AGSL Shaders**: `LiquidGlassTabBar` gates `RuntimeShader` / `RenderEffect` behind API checks with clean fallback on older versions.
- **AudioDeviceCallback (API 26+)**: `SoundCloudDeviceAudioProfile` observes Bluetooth/Wired/Speaker routing strictly via public `AudioManager.registerAudioDeviceCallback`.
- **BiometricPrompt (API 29+)**: `SoundCloudAppLock` uses platform `BiometricPrompt` with automatic pass-through on unsecured devices (`!km.isDeviceSecure()`).
- **Android 14–17 Foreground Service resilience**: `SoundCloudForegroundGuard` uses public `Service.getForegroundServiceType()` (API 29+) to keep standard `mediaPlayback` active without root or exemptions.

## Verified Real-Device & Genuine Non-Root Execution

- **Stock APKM Verified**: `com.soundcloud.android_2026.12.03-release-384050` (`SHA-256: CEFD78A60F5EF0191E0AC297AC8A99647FC49EDB2F9E1789DF434172ED85A4BC`)
- **Rooted Development Hardware**: Physical Android 15 `arm64-v8a` (`49d8c506`, standard unprivileged user install `adb install -r`).
- **Clean Genuine Non-Root Environment**: Unrooted Android 12 (`127.0.0.1:16544`) — full `61/62` stock-package APK installed via user-space `adb install -r`, ART-verified, cold-launched, Settings Hub & Wave B features verified with **0 fatals**. See [`TEST_RESULTS.md`](TEST_RESULTS.md).
