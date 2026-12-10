# Clean top bar

- **Patch name:** `Clean top bar`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Options (seed initial defaults — also toggleable live in Settings → Akira patches):**
  - `hideXp` (`Boolean`, default `false`) — Initial default for hiding the **XP** top-bar pill (`cleanTopBar.hideXp`).
  - `hideStreak` (`Boolean`, default `true`) — Initial default for hiding the **Streak** top-bar pill (`cleanTopBar.hideStreak`).
  - `hideEnergy` (`Boolean`, default `false`) — Initial default for hiding the **Energy** top-bar pill (`cleanTopBar.hideEnergy`).
- **Runtime toggle:** Settings → Akira patches (`cleanTopBar` + 3 independent per-pill sub-switches, live)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CleanTopBarPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/CleanTopBarPatch.kt)

## What It Does

Declutters W3Schools' top status bar by independently hiding the **XP**, **Streak**, and/or **Energy** counter pills while keeping all remaining pills clickable and layout-balanced. Composes cleanly with [`Unlimited energy`](unlimited-energy.md) in any patch combination.

## How It Works

1. Targets both TopBar chunks (`26a1774f33444e11.js` and `8e2102b297ec4e60.js`, verified on both `1.0.11` and `1.0.8`), which construct the status-pill array containing `key: "xp"`, `key: "streak"`, and `key: "energy"`.
2. Appends a `.filter(...)` pass strictly after the closing `]` of the pill array (leaving the inner `energy` object entry untouched so `UnlimitedEnergyPatch.TOPBAR_ENERGY_REGEX` and `CleanTopBarPatch` have zero regex overlap and compose in either order).
3. Evaluates `cleanTopBar` alongside the three independent boolean sub-options (`cleanTopBar.hideXp`, `cleanTopBar.hideStreak`, `cleanTopBar.hideEnergy`) at render time so toggles apply immediately across screens.
