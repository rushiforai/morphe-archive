# Keep holiday captions

**Patch name:** `Caption overlays, polls & copy` *(sub-feature: Keep holiday captions)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAPTIONS**)

Keeps holiday and other dated Remote Config caption overlays available year-round outside their seasonal date and daily hour windows.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) — structurally locates `GetById(..., "startDate")` inside `isItemEnabled` (after the `source === "local"` branch) and splices a non-clobbering `RNFBConfigModule["isItemEnabled"]` trampoline returning `true`.

## How it works

1. Leaves the `source === "local"` branch untouched so local captions follow normal rules.
2. When enabled, bypasses the `startDate`, `endDate`, `startAt`, `endAt`, and daily hour-window checks for remote decorative/holiday captions.
3. Composes cleanly in both directions with **Unlock all caption overlays**.

## Attribution

Concept and `isItemEnabled` date-window discovery by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (commit `79ee42de`, GPL-3.0); structurally re-engineered with runtime Settings gating for Akira Patches.
