# Unlock all caption overlays

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- **Music caption sending (`androidMusicCaptionSendEnabled`):** Guards the Remote Config helper to return `true` when `RNFBConfigModule["android_overlay_items_enabled"]` is active.
- **Overlay allowlist & schedule bypass (`isItemEnabled` inside `useOverlays`):** Prepends a cached config check:
  - For `item.source === "local"` overlays (Music, Weather, Location, Review, Time, Standard), delegates directly to `supportedLocalTypes.has(item.caption.type)` so every client-supported local overlay renders without Remote Config gating.
  - For remote decorative/seasonal overlays (Party Time, Good morning, Goodnight, OOTD, Miss you, etc.), returns `true` unconditionally, bypassing `startDate`/`endDate` and `dailyStartHour`/`dailyEndHour` time windows 24/7.
- Enabled by default (`default: true`), toggleable in **Locket Patches** (`Restart` required).
