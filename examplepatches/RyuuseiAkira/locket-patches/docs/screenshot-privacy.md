# Screenshot & recording privacy

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik DEX (`MainActivity`, `ScreenshotEventProcessor`, `LocketPatchesEntry`) + Hermes HBC v96 (`assets/index.android.bundle`)

## Mechanism

Live-guarded behind `LocketPatchesSettings.isActive("screenshot_privacy")`:

1. **Android 14+ screenshot callback shield (`Activity.registerScreenCaptureCallback`):** Guards existing `MainActivity.registerScreenCaptureCallback(Executor, Activity$ScreenCaptureCallback)` overrides or any DEX call site inside its API 34+ branch when active, without synthesizing API-34 method descriptors onto `MainActivity` on API 26–33.
2. **`FLAG_SECURE` sanitizer (`LocketPatchesEntry.install` on `MainActivity.onResume`):** Clears `WindowManager.LayoutParams.FLAG_SECURE` whenever active so screenshots and screen recordings are never blacked out.
3. **Sentry UI bitmap capture shield (`ScreenshotEventProcessor` + HBC `captureScreenshot`):** Short-circuits `ScreenshotEventProcessor.process(Event, Hint)` (returning the event untouched) and its `Bitmap -> byte[]` helper (returning `null`) in DEX without deadlocking `CountDownLatch` callers, and guards JS `captureScreenshot()` behind `RNFBConfigModule["captureScreenshot"]` (live-synced via `CommandChannel`) so toggling OFF or enabling Master Pause restores stock `captureScreenshot()` immediately.

- Enabled by default (`default: true`), **Live-toggleable** in **Akira Patches** (takes effect immediately without restarting).
