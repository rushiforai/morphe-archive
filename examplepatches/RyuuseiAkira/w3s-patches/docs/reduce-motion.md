# Reduce motion

- **Patch name:** `Reduce motion`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`reduceMotion`, off by default in Settings; live-toggled without reload)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`ReduceMotionPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/ReduceMotionPatch.kt)

## What It Does

Eliminates CSS transitions and UI animations (while preserving `.animate-spin` loading indicators) and reports `prefers-reduced-motion: reduce` to app code that honors it (Code Clash map badges and the Code Duel ticker).

> **Known limitation:** Phaser canvas tweens (Lynx map walking and camera pans) ignore CSS and `matchMedia`, so they continue animating.

## How It Works

1. Appends `html.akira-reduce-motion *:not(.animate-spin), ... { animation-duration: 0.001ms !important; transition-duration: 0.001ms !important; scroll-behavior: auto !important }` to the primary stylesheet via `CssWorkspace.appendToPrimaryStylesheet`. Using `0.001ms` instead of `0s` ensures `animationend` and `transitionend` callbacks still fire.
2. Registers `REDUCE_MOTION_BOOTSTRAP_SNIPPET` in `turbopack-*.js` to toggle `html.akira-reduce-motion` live via `__w3sAkira.sub(...)` and wrap `window.matchMedia` with a `Proxy` so `(prefers-reduced-motion: reduce)` reports `matches: true` whenever the toggle is active.
