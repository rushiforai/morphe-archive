# Unlock all caption overlays

**Patch name:** `Unlock all caption overlays` · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAPTIONS**, Custom Captions Studio under **TOOLS**)

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + DEX (`UniversalFirebaseConfigModule.getAllValuesForApp`) + `LocketCaptionPresets`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Enable custom caption presets** | `customCaptionPresets` | `true` | Appends your custom gradient caption cards (`⭐ Custom`) inside Locket's in-app caption picker alongside live Firebase overlays (manage cards in **Tools → Custom caption presets**) |
| **Custom gradient captions (optional)** | `customPresets` | `""` | Semicolon-separated custom cards using `emoji\|Text\|#fromHex\|#toHex` (leave blank to configure in-app) |

## Mechanism

- **Music caption sending (`androidMusicCaptionSendEnabled`):** Guards the Remote Config helper to return `true` when `RNFBConfigModule["android_overlay_items_enabled"]` is active.
- **Overlay allowlist & schedule bypass (`isItemEnabled` inside `useOverlays`):** Prepends a cached config check:
  - For `item.source === "local"` overlays (Music, Weather, Location, Review, Time, Standard), delegates directly to `supportedLocalTypes.has(item.caption.type)` so every client-supported local overlay renders without Remote Config gating.
  - For remote decorative/seasonal overlays (Party Time, Good morning, Goodnight, OOTD, Miss you, etc.), returns `true` unconditionally, bypassing `startDate`/`endDate` and `dailyStartHour`/`dailyEndHour` time windows 24/7.
- **Custom caption presets (`UniversalFirebaseConfigModule.getAllValuesForApp` live merge):**
  - Hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)` (`classes4.dex`) right before `return-object` (always ordered after `RemoteConfigExplorerPatch`'s `applyOverridesToRNFBValuesMap` hook) to invoke `LocketCaptionPresets.applyCustomCaptionsToRNFBValuesMap(Map)`.
  - When you have zero custom cards configured (or when **Enable custom caption presets** / **Unlock all caption overlays** is OFF or paused), the hook returns immediately so stock live Firebase Remote Config `overlay_items` runs completely untouched.
  - When you add custom gradient cards in **Akira Patches → TOOLS → Captions & Overlays → Custom caption presets** (or via the `customPresets` patch option), `LocketCaptionPresets` validates the live `overlay_items` JSON array directly from the returned `Bundle` and merges a deduplicated `⭐ Custom` section onto it — working across cold start and live `fetchAndActivate()`, while preserving 100% of live Firebase holiday/seasonal captions and Remote Config Explorer overrides.
- **In-app Captions picker shortcut (`OverlaySheet` `fn#55354`):**
  - Injects a native-styled **Akira Patches** section at the top of Locket's **Captions** sheet (above `General`) with a **`✨ Custom Captions`** capsule pill (`VolumeKeyModule.addListener("locket:open:caption")`) that opens `LocketCustomCaptionsDialog` directly without leaving the photo composer (without modifying `overlayItemsConfig` or swipe overlay indices).
- Enabled by default (`default: true`), toggleable in **Akira Patches → CAPTIONS** (`Restart` required).

## Attribution

Custom gradient caption presets injection concept inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
