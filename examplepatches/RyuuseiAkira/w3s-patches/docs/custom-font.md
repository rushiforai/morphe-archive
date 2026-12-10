# Custom font

- **Patch name:** `Custom font`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Options (seed initial defaults — also switchable live in Settings → Akira patches):**
  - `uiFont` (`String`, default `"sans"`, values `sans` Clean Sans, `mono` JetBrains Mono, `pixel` Keep OverPixel) — Overrides W3Schools' `--font-pixel` / `--font-font-pixel` display font used for headings, buttons, and tabs (`customFont.ui`).
  - `codeFont` (`String`, default `"jetbrains"`, values `jetbrains` JetBrains Mono, `sysmono` System Monospace, `sans` Clean Sans) — Overrides `--font-mono` / `--font-font-mono` used in code blocks and exercises (`customFont.code`).
- **Runtime toggle:** Settings → Akira patches (`customFont` + live UI and code font selectors, zero reload)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CustomFontPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/CustomFontPatch.kt)

## What It Does

Replaces W3Schools' retro `OverPixel` display typeface and/or `JetBrains Mono` code typeface with cleaner, more readable alternatives across headings, buttons, navigation labels, and code blocks—with instant live switching in **Profile → Settings → Akira patches** and zero impact on SVG icons.

## How It Works

1. **CSS custom-property rules (`CUSTOM_FONT_CSS`):**
   - Appends live root class rules to the primary stylesheet via `CssWorkspace.appendToPrimaryStylesheet`:
     - `html.akira-ui-sans` overrides `--font-pixel` and `--font-font-pixel` to `var(--font-geist,-apple-system,BlinkMacSystemFont,"Segoe UI","Roboto",sans-serif)`.
     - `html.akira-ui-mono` overrides `--font-pixel` and `--font-font-pixel` to `var(--font-mono)`.
     - `html.akira-code-sysmono` overrides `--font-mono` and `--font-font-mono` to `ui-monospace,"Roboto Mono",monospace`.
     - `html.akira-code-sans` overrides `--font-mono` and `--font-font-mono` to `var(--font-geist,-apple-system,BlinkMacSystemFont,"Segoe UI","Roboto",sans-serif)`.
   - Keeps button and heading letter-spacing legible when `OverPixel` is replaced.
2. **Pre-React bootstrap sync (`customFontBootstrapSnippet`):**
   - Registered via `JsChunkWorkspace.registerBootstrapSnippet("customFont", ...)` in `turbopack-*.js` so the selected classes apply to `document.documentElement` before first paint and update instantaneously via `__w3sAkira.sub(...)` whenever the switch or sub-options change.
