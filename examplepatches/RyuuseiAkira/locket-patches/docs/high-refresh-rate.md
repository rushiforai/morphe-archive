# High refresh rate & fast gallery

**Patch name:** `Display, blur & haptics` *(sub-feature: High refresh rate & fast gallery)* · **Default:** `ON` · **In-App Settings:** `Live` / `Restart` for FlashList (under **APPEARANCE**)

Locks Locket's display window to your screen's highest supported refresh rate (or a chosen target cap) to prevent OEM skins such as HyperOS, MIUI, and OneUI from throttling React Native surfaces down to 60 Hz, and enables Locket's high-performance FlashList gallery grid recycler for smoother History scrolling.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`LocketLifecycle` + `LocketDisplayRefresh.applyTo(Activity)`) + Hermes HBC v96 (`androidGalleryFlashListEnabled` guarded by `RNFBConfigModule["android_gallery_flash_list_enabled"]`)

## Options

| Option | Key | Default | Values / Apply |
|---|---|---|---|
| **Default target refresh rate** | `refreshMode` | `max` | `max` (Max available), `120` (120 Hz), `90` (90 Hz), `system` (System default) (`Live`) |
| **FlashList fast gallery** | `flashListGallery` | `true` | `true` / `false` (`Restart`) — enables Locket's FlashList gallery grid recycler in History |

Display refresh rate can be toggled and switched live inside **Akira Patches → APPEARANCE** without restarting; changes to **FlashList fast gallery** take effect on restart.

## How it works

1. On `Activity` resume (and immediately whenever toggled in Settings via `LocketLifecycle.refreshWindowFlags()`), `LocketDisplayRefresh.applyTo(Activity)` queries the display's supported `Display.Mode` list matching the active physical resolution.
2. Selects the mode matching the requested target (`max`, `120`, `90`, or `system` reset to `0`) and updates `WindowManager.LayoutParams.preferredDisplayModeId` and `preferredRefreshRate`.
3. When disabled, paused, or set to `system`, clears the preference cleanly so Android's system refresh-rate policy takes over.
4. Guards `androidGalleryFlashListEnabled()` in the Hermes bundle behind `RNFBConfigModule["android_gallery_flash_list_enabled"]` (published when **High refresh rate & fast gallery** and **FlashList fast gallery** are active) so History gallery grids use FlashList view recycling.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
