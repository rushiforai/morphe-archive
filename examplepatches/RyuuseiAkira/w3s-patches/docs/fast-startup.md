# Fast startup

- **Patch name:** `Fast startup`
- **Category:** `System`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`fastStartup`, reload required)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`FastStartupPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/startup/FastStartupPatch.kt)

## What It Does

Switches `W3SConfigProvider` cold-start initialization to stale-while-revalidate so launches after the first run render immediately from cached `w3s-mobile-app-config` instead of blocking on `GET /core-api/mobile-app-config`.

**Trade-off:** Remote configuration updates are still fetched in the background on launch, but take effect starting on the next cold launch (first launch with an empty cache still awaits the network response with fallback to base config).

## How It Works

Registers `FastStartup.configInit` (`CONFIG_INIT_REGEX`) into `JsChunkWorkspace`:

1. Targets the config bootstrapper function (`E()`) in the chunk containing `"Fetching initial W3SConfig"`.
2. Checks `AkiraRuntime.enabledExpr("fastStartup")` — on cache hit, triggers the background API refresh with `.catch(()=>{})` (preventing unhandled WebView promise rejections) and returns the cached config immediately; when toggled off in **Settings → Akira patches**, falls through to stock network-first startup.

## Error Handling

Enforces `minHits = 1` in `JsChunkEngine`, throwing `PatchException` if the `W3SConfigProvider` loader changes.
