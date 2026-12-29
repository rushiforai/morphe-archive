# AGENTS.md — `D:\repos\morphy`

Unified Morphe patches repository (`https://github.com/rukh-debug/morphy`) for Waze (`com.waze`), YouTube Music (`com.google.android.apps.youtube.music`), and future custom patches.

## Core Commands (Windows PowerShell 5.1)

```powershell
# Build .mpp bundle (lands in patches\build\libs\patches-<version>.mpp)
.\gradlew.bat buildAndroid --no-daemon

# Rebuild bundle + regenerate patches-list.json
.\gradlew.bat clean generatePatchesList --no-daemon
```

## Non-Negotiable Rules

1. **Config overrides for Waze go through `Overrides` / `ConfigOverridesPatch`** — never stack separate smali hooks into the same typed config getter.
2. **Keep extensions lambda-free & R8-safe** (`-dontobfuscate`, `-repackageclasses 'me.rukh.cardj.internal'`, reflection for API 34 `getSentFromPackage()` / `BroadcastOptions`) so no synthetic root-package classes collide with obfuscated host APKs.
3. **Never commit or push** until tested locally on phone (and Android Auto DHU for car changes) and explicitly approved by the user (see `D:\APK-Workspace\AGENTS.md`).
