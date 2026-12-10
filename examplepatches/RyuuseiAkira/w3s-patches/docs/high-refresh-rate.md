# High refresh rate

- **Patch name:** `High refresh rate`
- **Category:** `System`
- **Default:** `false` (off by default)
- **Option:**
  - `refreshMode` (`String`, default `"max"`, values `max` Max available, `120` 120 Hz, `90` 90 Hz) — Upper refresh-rate ceiling requested from the Android display subsystem.
- **Runtime toggle:** Build-time only (`classes.dex` / `classes2.dex`)
- **Dependency:** `pairipLicenseBypassPatch`
- **Sources:**
  - [`HighRefreshRatePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/HighRefreshRatePatch.kt)
  - [`Fingerprints.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/Fingerprints.kt)

## What It Does

Requests your display's highest supported refresh rate (up to `max`, `120` Hz, or `90` Hz) at the active physical screen resolution whenever W3Schools resumes, preventing Android WebView / OEM frame-rate throttling from capping lessons and scrolling at 60 Hz on high-refresh-rate panels.

## How It Works

1. Injects a self-contained static helper method `Lcom/w3schools/app/MainActivity;->akiraApplyRefreshRate(Landroid/app/Activity;)V` directly onto `MainActivity` (pure-JDK dexlib2 injection—no Android extension module required):
   - Exits early if `activity == null`, `isFinishing()`, or `isDestroyed()`.
   - Resolves the active `Display` (`activity.getDisplay()` on Android 11+ / API 30+, falling back to `activity.getWindowManager().getDefaultDisplay()` on older API levels).
   - Reads the current `Display.Mode` physical width and height, iterates `display.getSupportedModes()`, and picks the matching-resolution mode with the highest `getRefreshRate()` at or below the configured ceiling (`Float.MAX_VALUE` for `max`, `121.5f` for `120`, `91.5f` for `90`).
   - Applies `preferredDisplayModeId` and `preferredRefreshRate` on `window.getAttributes()` via `window.setAttributes(lp)` inside a `try/catch (Throwable)` guard so OEM display quirks never crash the app.
2. Hooks `Lcom/getcapacitor/BridgeActivity;->onResume()V` (`BridgeActivityOnResumeFingerprint`) with a single `invoke-static {p0}, Lcom/w3schools/app/MainActivity;->akiraApplyRefreshRate(Landroid/app/Activity;)V` at index `0`. Because this hook uses zero extra local registers in `onResume()`, it composes cleanly with [`Keep screen awake`](keep-screen-awake.md).
