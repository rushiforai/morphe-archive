# Chess X0R — Non-Root Production Compatibility Architecture

## 1. Zero-Root Design Guarantee

`Chess X0R` (`com.chess` 4.10.33-googleplay) is engineered from the ground up as a **100% Non-Root production APK patch suite**:

- **Standard APK Installation**: Installs directly on stock, unrooted Android 9–16+ devices (`minSdk 28`, `targetSdk 36`) via standard `PackageInstaller` / Morphe Manager with a single merged universal/arm64 APK signed with APK Signature Scheme v2.
- **Zero Privileged APIs**: Does NOT invoke `su`, Magisk, KernelSU, LSPosed, Xposed, Frida, `adb`, or `/data/local/tmp`. Enforced automatically on every build by `ChessExtensionSyncTest` (`extension contains no root or Xposed runtime dependencies`).
- **Non-Root Native Stockfish 19 Execution**:
  - Android 10+ (W^X SELinux policy) blocks executing binaries written to `/data/data/<pkg>/files/`.
  - `StockfishPatch` packages the GPL-3.0 Stockfish 19 ELF executable as `lib/<abi>/libstockfish.so` and sets `android:extractNativeLibs="true"` in `AndroidManifest.xml`.
  - Android's `PackageManager` natively extracts `libstockfish.so` with `r-xr-xr-x` SELinux `apk_data_file` permissions into `context.getApplicationInfo().nativeLibraryDir`, allowing standard unprivileged `ProcessBuilder` execution on every non-rooted device.
- **Non-Root Storage, Backup & Cache Management**:
  - Settings persist in standard app-private `SharedPreferences` (`morphe_chess_prefs.xml`).
  - JSON settings backup/restore uses standard Android `ClipboardManager` (zero `WRITE_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE` permission needed).
  - Cache inspection/cleanup operates strictly on `context.getCacheDir()` and `context.getExternalCacheDir()`.
- **Non-Root Deep Link & Entry Points**:
  - `More` tab native entry (`ZAXOR_CHESS_X0R` row)
  - Deep link `zaxor-chess://settings` declared directly in `AndroidManifest.xml`
  - Top-bar long-press Quick Menu gesture (`GestureInterceptor`)
- **Non-Root Privacy & Permissions**:
  - Manifest patching removes `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, and `DETECT_SCREEN_CAPTURE` at build time — zero root firewall or Xposed hook needed.
  - Biometric/PIN Lock uses standard Android `BiometricPrompt` (API 28+) with in-app PIN dialog fallback.
  - Recents Privacy Shield uses standard `WindowManager.LayoutParams.FLAG_SECURE`.

## 2. Role Separation Between Testing Environments

| Environment | Purpose | Allowed Operations | Production Acceptance? |
| :--- | :--- | :--- | :--- |
| Rooted Physical Device (`49d8c506`, Xiaomi 12T Pro) | Development, deep diagnostics, `shared_prefs` inspection, real hardware 120Hz/Biometric/Stockfish performance check | Standard install + root-assisted `shared_prefs` verification | **Development / Diagnostic Verification** |
| Non-Root Emulator (`127.0.0.1:16544`, `ASUS_AI2205_A`) | Genuine non-root end-user validation (`su` absent/unprivileged) | Normal non-root APK install, cold/warm launch, Studio UI, toggles, persistence, Stockfish/Analysis, Logcat verification | **Mandatory Production Release Gate** |
