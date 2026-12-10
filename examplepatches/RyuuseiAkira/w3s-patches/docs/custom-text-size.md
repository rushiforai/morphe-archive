# Custom text size

- **Patch name:** `Custom text size`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Option:**
  - `textScale` (`String`, default `"1.15"`, values `85%`, `100%`, `115%`, `130%`, `System`) — Initial native WebView text scale; also adjustable live inside **Settings → Akira patches** (`customTextSize.scale`).
- **Runtime toggle:** Settings → Akira patches (`customTextSize` + 5-pill live scale selector)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CustomTextSizePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/CustomTextSizePatch.kt)

## What It Does

Activates W3Schools' bundled native `@capacitor/text-zoom` plugin (`com.capacitorjs.plugins.textzoom.TextZoomPlugin`) on Android so you can scale lesson and UI text via Android's native `WebSettings.setTextZoom(percent)` (`85%`, `100%`, `115%`, `130%`, or Android `System` font size) with instant live switching in Settings.

> **Known limitation:** `WebSettings.setTextZoom` scales text glyphs without resizing fixed-height containers, so fixed-height pixel buttons (`h-10` / `h-11`) and tab labels may clip at `130%`.

## How It Works

Rewrites the `TextZoom` `RootLayout` effect (`d3d59dff26455314.js` on `1.0.11`, `0fcff5840ab5df0b.js` on `1.0.8`), which stock W3Schools restricted to iOS (`"ios" !== getPlatform()`). The patched effect runs on any native platform, subscribes to `__w3sAkira.sub(...)` alongside `visibilitychange`, applies the selected scale (or `getPreferred()` for `System`), and resets Android back to `100%` (`1.0`) when toggled off.
