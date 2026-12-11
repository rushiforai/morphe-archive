# Code syntax theme

- **Patch name:** `Code syntax theme`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Options:**
  - `defaultPalette` (`String`, default `"dracula"`) — Initial syntax highlighting palette (`dracula`, `tokyo-night`, `one-dark`, `monokai`, `github-dark`).
  - `defaultFontSize` (`String`, default `"13"`) — Initial code-block font size (`12`, `13`, `14`, `15`, `16` px).
- **Runtime toggle:** Settings → Akira patches (`codeTheme`, live-toggled without reload; sub-options `codeTheme.palette` and `codeTheme.fontSize`)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CodeThemePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/theme/CodeThemePatch.kt)

## What It Does

Overrides W3Schools' built-in highlight.js code-block styles across lessons, quizzes, exams, and Code Duel (`.w3s-code-block` and `.question-code-theme`) with 5 developer syntax palettes (**Dracula**, **Tokyo Night**, **One Dark**, **Monokai**, **GitHub Dark**) and a live `12px`–`16px` code font-size selector.

## How It Works

1. Appends palette rules (`html.akira-code-<palette>`) and font-size rules (`html.akira-codesz-<size>`) to the primary stylesheet via `CssWorkspace.appendToPrimaryStylesheet`.
2. Registers `codeThemeBootstrapSnippet` in `turbopack-*.js` to swap the active palette and font-size classes on `document.documentElement` live via `__w3sAkira.sub(...)` and strip all classes cleanly when disabled.
