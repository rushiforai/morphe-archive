# AMOLED dark theme

- **Patch name:** `AMOLED dark theme`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Option:**
  - `defaultPalette` (`String`, default `"amoled"`, values `amoled`, `midnight`, `nord`, `catppuccin`, `gruvbox`) — Initial dark theme palette applied when Dark mode is active; also switchable live inside **Settings → Akira patches** (`amoledDarkTheme.palette`).
- **Runtime toggle:** Settings → Akira patches (`amoledDarkTheme` + 5-preset live `Theme preset` selector, zero reload)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`AmoledDarkThemePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/theme/AmoledDarkThemePatch.kt)

## What It Does

Replaces W3Schools' charcoal dark-mode surfaces (`#2c2c2c`, `#3e3b3a`, `hsl(24 10% 6%)`) with your choice of **5 live dark palettes** while preserving text contrast, pixel borders, shadows, brand green (`#04aa6d`), and Light mode. Also syncs the native Android Capacitor `StatusBar` background color live whenever Dark mode is enabled or you switch presets—with zero page reload.

| Preset value | Label | Base / StatusBar hex | CSS class |
|---|---|---|---|
| `amoled` | **AMOLED Black** *(default)* | `#000000` | `html.dark.akira-amoled` |
| `midnight` | **Midnight Navy** | `#0b1120` | `html.dark.akira-theme-midnight` |
| `nord` | **Nord** | `#2e3440` | `html.dark.akira-theme-nord` |
| `catppuccin` | **Catppuccin Mocha** | `#1e1e2e` | `html.dark.akira-theme-catppuccin` |
| `gruvbox` | **Gruvbox Dark** | `#1d2021` | `html.dark.akira-theme-gruvbox` |

## How It Works

1. **Build-time multi-palette CSS generation (`generateDarkThemeCssOverrides` / `generateAmoledCssOverride`):**
   - Scans `.dark{...}` blocks across `assets/public/_next/static/chunks/*.css` (`f744d361e2fcd2f1.css` + `cbf50dc378f40335.css` on `1.0.11`, `1098af7b1b28772d.css` on `1.0.8`).
   - Generates one higher-specificity override block per palette (`html.dark.akira-amoled`, `html.dark.akira-theme-midnight`, `html.dark.akira-theme-nord`, `html.dark.akira-theme-catppuccin`, `html.dark.akira-theme-gruvbox`) so Light mode (`html:not(.dark)`) is never affected.
   - Remaps `--background`, `--base-background`, `--clash-bg`, and neutral low-lightness surface variables (hex `#RGB`/`#RRGGBB` and bare HSL triplets) to each palette's base and tinted elevation tiers (`L * 0.25` for AMOLED Black, slate-blue for Midnight Navy, Polar Night for Nord, Mocha for Catppuccin Mocha, and warm dark charcoal for Gruvbox Dark).
   - Preserves semantic contrast/chrome variables (`*-text*`, `*-ink*`, `*-foreground*`, `*-icon*`, `*-shadow*`, `*-border*`, `*-outline*`, `*-ring*`, `*-thumb*`) and saturated brand accents untouched.
2. **Pre-React bootstrap class sync (`amoledBootstrapSnippet` / `AMOLED_BOOTSTRAP_SNIPPET`):**
   - Registered via `JsChunkWorkspace.registerBootstrapSnippet` in `turbopack-*.js` so the active palette class is applied to `document.documentElement` before first paint (no charcoal flash) and swaps cleanly whenever `amoledDarkTheme` or `amoledDarkTheme.palette` changes via `__w3sAkira.sub(...)`.
3. **Live Capacitor `StatusBar` sync (`AmoledDarkTheme.statusBarColor`):**
   - Rewrites the status-bar theme helper in `5fd20c524085bd6d.js` (`1.0.11`) / `0fcff5840ab5df0b.js` (`1.0.8`) to resolve the active palette's exact hex color (`#000000`, `#0b1120`, `#2e3440`, `#1e1e2e`, `#1d2021`, or stock `#2c2c2c` when disabled) and subscribes once to `globalThis.__w3sAkira?.sub(...)` so switching presets or toggling the theme updates the native Android StatusBar immediately without reloading.
