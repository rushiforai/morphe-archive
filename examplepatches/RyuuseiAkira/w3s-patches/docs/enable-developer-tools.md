# Enable developer tools

- **Patch name:** `Enable developer tools`
- **Category:** `System`
- **Default:** `false` (off by default — enable if you want built-in diagnostics)
- **Runtime toggle:** Settings → Akira patches (`enableDevTools` toggles `/billing-debug` and `/devconsole` in Settings; WebView `chrome://inspect` is applied at APK build time)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Sources:**
  - [`EnableDeveloperToolsPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/EnableDeveloperToolsPatch.kt)
  - [`Fingerprints.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/Fingerprints.kt)

## What It Does

Enables `isDebugToolsEnv` at runtime while leaving `isDevEnv` and production API endpoints untouched, and forces Capacitor's `CapConfig.isWebContentsDebuggingEnabled()` to return `true` so Android WebView remote debugging works over ADB (`chrome://inspect`). This exposes W3Schools' hidden diagnostic screens in **Profile → Settings**:

- **Billing Debug (`/billing-debug`):** Inspects resolved `effectivePlan`, `commercePlan`, RevenueCat entitlements, and backend billing signals.
- **Developer Console (`/devconsole`):** Shows live in-app `w3sConsole` logs, safe-area metrics, and pending local reminder schedules.
- **WebView Remote Debugging (`chrome://inspect`):** Allows live DOM, console, storage, and JS chunk inspection on connected devices.

## How It Works

1. Resolves `Lcom/getcapacitor/CapConfig;->isWebContentsDebuggingEnabled()Z` via `CapConfigWebContentsDebuggingFingerprint` and stubs it to return `true` (`const/4 v0, 0x1; return v0`), throwing `PatchException` if the method is missing.
2. Registers `EnableDeveloperTools.debugToolsEnv` (`DEBUG_TOOLS_ENV_REGEX`) into `JsChunkWorkspace`, rewriting `function <fn>(<arg>){return"develop"===<arg>||"staging"===<arg>}` to `function <fn>(<arg>){return <enabledCheck>||<origCond>}` via `AkiraRuntime.enabledExpr("enableDevTools")`.
