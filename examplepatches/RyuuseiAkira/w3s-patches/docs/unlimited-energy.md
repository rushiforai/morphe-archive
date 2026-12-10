# Unlimited energy

- **Patch name:** `Unlimited energy`
- **Category:** `Learning`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`unlimitedEnergy`, enabled by default)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`UnlimitedEnergyPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/energy/UnlimitedEnergyPatch.kt)

## What It Does

Bypasses client-side energy consumption in the bundled Next.js frontend, always reports a full `3/3` energy snapshot, and updates energy UI surfaces to display the unlimited infinity state without mutating global `isFreeUser`.

## How It Works

Registers 6 declarative `ChunkRule`s into `JsChunkWorkspace` (executed in a single pass by [`JsChunkEngine.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/shared/JsChunkEngine.kt)), each guarded by `AkiraRuntime.enabledExpr("unlimitedEnergy")` (`globalThis.__w3sAkira?.g("unlimitedEnergy",!0)??!0`):

### 1. API Module Stubs (`/competency-api/user-energy`)

- `UnlimitedEnergy.getEnergy` (`GET_ENERGY_REGEX`) and `UnlimitedEnergy.consumeEnergy` (`CONSUME_ENERGY_REGEX`) prepend an early `if(...) return <full 3/3 snapshot>` before each original function body so neither hits `/competency-api/user-energy` or `POST .../decrement` when enabled, while toggling off in **Settings → Akira patches** restores live stock energy behavior.

### 2. Unlimited Energy UI Surfaces

Without changing global `isFreeUser` (which would cause unrelated server-gated UI like Code Duel or League boosts to misreport free accounts as paid), the patch wraps each energy UI widget:

- **`/energy` page (`ENERGY_PAGE_REGEX`):** Forces the `/energy` route component (`Get unlimited energy!` chunk) into the unlimited infinity view with polling disabled.
- **`AppTopBar` (`TOPBAR_ENERGY_REGEX`):** Replaces numeric `currentEnergy` / loading skeleton with `BatteryIcon` + `InfinityIcon`.
- **Curriculum player header (`CURRICULUM_HEADER_ENERGY_REGEX`):** Switches the lesson header energy badge to `BatteryIcon` + `InfinityIcon`.
- **Profile stats tile (`PROFILE_ENERGY_REGEX`):** Displays `InfinityIcon` in the `"Energy charges"` card once loaded.

## Error Handling & Version Resilience

- Captures minified identifiers dynamically via shared `Constants.IDENT` (`[A-Za-z_$][\w$]*`).
- All 6 `ChunkRule`s enforce `minHits = 1` in `JsChunkEngine`, throwing a `PatchException` naming the exact rule ID if a future APK changes any energy API or UI anchor.

## Scope & Limitations

- Only client-side lesson energy checks, decrements, and energy UI views are patched.
- Separate server-enforced rate limits (such as **Code Duel** daily quota or paid **Full Access** / **Hero** membership endpoints) are unaffected.
