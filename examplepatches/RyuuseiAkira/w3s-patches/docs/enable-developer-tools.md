# Enable developer tools

- **Patch name:** `Enable developer tools`
- **Category:** `System`
- **Default:** `false` (off by default — enable if you want built-in diagnostics)
- **Options:**
  - `mapDebugOverlay` (`Boolean`, default `false`) — Enable W3Schools' built-in `w3s-map-debug` Phaser telemetry overlay on the curriculum map.
- **Runtime toggle:** Settings → Akira patches (`enableDevTools` toggles `/billing-debug` and `/devconsole` in Settings; sub-option `enableDevTools.mapDebug` controls the Phaser map debug overlay; WebView `chrome://inspect` is applied at APK build time)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Sources:**
  - [`EnableDeveloperToolsPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/EnableDeveloperToolsPatch.kt)
  - [`Fingerprints.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/Fingerprints.kt)

## What It Does

Enables `isDebugToolsEnv` at runtime while leaving `isDevEnv` and production API endpoints untouched, and forces Capacitor's `CapConfig.isWebContentsDebuggingEnabled()` to return `true` so Android WebView remote debugging works over ADB (`chrome://inspect`). This exposes W3Schools' hidden diagnostic screens in **Profile → Settings**:

- **Billing Debug (`/billing-debug`):** Inspects resolved `effectivePlan`, `commercePlan`, RevenueCat entitlements, and backend billing signals.
- **Developer Console (`/devconsole`):** Shows live in-app `w3sConsole` logs, safe-area metrics, and pending local reminder schedules.
- **Phaser Map Debug Overlay (`w3s-map-debug`):** Opt-in sub-option (`enableDevTools.mapDebug`, off by default) that turns on W3Schools' built-in Phaser map telemetry/debug HUD on the curriculum map.
- **WebView Remote Debugging (`chrome://inspect`):** Allows live DOM, console, storage, and JS chunk inspection on connected devices.

## How It Works

1. Resolves `Lcom/getcapacitor/CapConfig;->isWebContentsDebuggingEnabled()Z` via `CapConfigWebContentsDebuggingFingerprint` and stubs it to return `true` (`const/4 v0, 0x1; return v0`), throwing `PatchException` if the method is missing.
2. Registers `EnableDeveloperTools.debugToolsEnv` (`DEBUG_TOOLS_ENV_REGEX`) into `JsChunkWorkspace`, rewriting `function <fn>(<arg>){return"develop"===<arg>||"staging"===<arg>}` to `function <fn>(<arg>){return <enabledCheck>||<origCond>}` via `AkiraRuntime.enabledExpr("enableDevTools")`.
3. Registers `EnableDeveloperTools.mapDebugOverlay` (`MAP_DEBUG_OVERLAY_REGEX`) in `a7ce5bf7446cae27.js` (`1.0.11`) / `a0d797de8a47d864.js` (`1.0.8`), overriding `debugMap:"true"===<var>` when both `enableDevTools` and `enableDevTools.mapDebug` are active.
