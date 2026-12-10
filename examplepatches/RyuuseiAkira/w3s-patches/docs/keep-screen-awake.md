# Keep screen awake

- **Patch name:** `Keep screen awake`
- **Category:** `System`
- **Default:** `false` (off by default)
- **Runtime toggle:** Build-time only (`classes.dex`)
- **Dependency:** `pairipLicenseBypassPatch`
- **Sources:**
  - [`KeepScreenAwakePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/KeepScreenAwakePatch.kt)
  - [`Fingerprints.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/Fingerprints.kt)

## What It Does

Keeps the Android display awake while W3Schools is in the foreground so reading long lessons, code blocks, or multi-step exercises does not dim or lock the screen.

## How It Works

Hooks `Lcom/getcapacitor/BridgeActivity;->onResume()V` (which has 2 free local registers `v0` and `v1` on both `1.0.11` and `1.0.8`), verifies `localRegisters >= 2`, and prepends a null-safe call to `getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)` (`0x80`).
