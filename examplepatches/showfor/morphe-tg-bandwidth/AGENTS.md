# morphe-tg-bandwidth — Subproject Agent Guide

## Local Toolchain
- Portable toolchain lives outside this repo in `D:\android-tools\` (`jdk\current`, `sdk`, `avd`, `jadx`, `morphe`).
- `local.properties` (gitignored) points `sdk.dir=D\:\\android-tools\\sdk`.
- Persistent local test signing keystore lives outside repo at `D:\google\_runtime\tg-keystore\morphe-dev.keystore`.

## Build & Verification Commands
```powershell
# Compile DEX extension + .mpp bundle + AnimalSniffer Android API 26 check
.\gradlew.bat :patches:buildAndroid :patches:generatePatchesList --no-daemon

# Patch official Telegram APK with unique fingerprint validation + SDK DEX verification
.\scripts\dev-loop.ps1 -Coexist -Validate

# Install onto running AVD emulator (tg_test_api34) and monitor runtime logs
.\scripts\dev-loop.ps1 -Coexist -Install
D:\android-tools\sdk\platform-tools\adb.exe logcat -s MorpheTG-BW:V
```

## Guardrails & Red Lines
- **Never commit** `*.apk`, `*.apks`, `*.keystore`, `*.jks`, `morphe-signing.key`, or `local.properties`.
- **No hardcoded R8 obfuscated names**: All hooks in `patches/` must resolve `FileLoadOperation`, `FileStreamLoadOperation`, `DefaultLoadControl`, and `PhotoViewer` via invariant literals/strings/types so patches survive Telegram major version bumps (verified across `12.10.1` and `13.4.6`).
- **Isolated process safety**: `ApplicationLoader.onCreate()` runs in Telegram's sandboxed isolated widget process too — always keep `Process.isIsolated()` + `try/catch` guards before touching `SharedPreferences`.
- **No paywall/DRM bypasses**: Do not add Telegram Premium entitlement spoofing or restricted-channel content-protection bypasses to this repository.
