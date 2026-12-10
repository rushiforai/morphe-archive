# Unlock all caption overlays

**Patch name:** `Caption overlays, polls & copy` *(sub-feature: Unlock all caption overlays)* · **Default:** `ON` · **In-App Settings:** `Restart` for the main unlock toggle (under **CAPTIONS**); Custom Caption Card Studio edits apply **Live** with zero restart (under **TOOLS** or the in-app Captions picker)

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + DEX (`UniversalFirebaseConfigModule.getAllValuesForApp`) + `LocketCaptionPresets` + `LocketCustomCaptionsDialog` + `LocketColorPickerView`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Unlock Now Playing Music caption** | `unlockMusicCaption` | `true` | Brings back the iOS-gated Now Playing music caption card in the Android caption picker (independently toggleable in Settings under **Music caption**) |
| **Keep holiday & seasonal captions year-round** | `keepHolidayCaptions` | `true` | Keeps holiday and dated Remote Config captions available year-round outside their seasonal date and daily hour windows (independently toggleable in Settings under **Keep holiday captions**) |
| **Enable custom caption presets** | `customCaptionPresets` | `true` | Appends your custom 2-stop & 3-stop gradient caption cards (`⭐ Custom`) inside Locket's in-app caption picker alongside live Firebase overlays (manage cards live in **Tools → Custom caption presets**) |
| **Custom gradient captions (optional)** | `customPresets` | `""` | Semicolon-separated custom cards using `[emoji]\|Text\|#fromHex\|#toHex[\|#midHex\|#textColorHex]` (omit emoji for text-only, e.g. `\|Minimal\|#FF512F\|#F09819`; 4-field legacy specs remain 100% compatible; leave blank to configure live in-app) |
| **Unlock Interactive Poll caption** | `includePollCaption` | `true` | Adds Locket's native 2-emoji interactive voting Poll creator to the caption overlay drawer |
| **Unlock Live Streak Flame caption** | `includeStreakCaption` | `true` | Adds Locket's native live flame streak badge to the caption overlay drawer |
| **Unlock Zodiac Star Sign caption** | `includeStarSignCaption` | `true` | Adds Locket's seasonal Zodiac star-sign overlay card to the caption overlay drawer |
| **Default Zodiac Star Sign** | `zodiacOverrideSign` | `"auto"` | Overrides the seasonal Star Sign caption card to any of the 12 Zodiac signs year-round |

## Mechanism

- **Music caption sending (`androidMusicCaptionSendEnabled`):** Guards the Remote Config helper exclusively once under `RNFBConfigModule["android_music_caption_send_enabled"]` (controlled independently by the **Music caption** switch in Settings — never double-wrapped under `android_overlay_items_enabled`).
- **Overlay allowlist & schedule bypass (`isItemEnabled` inside `useOverlays`):** Prepends a cached config check:
  - For `item.source === "local"` overlays (Music, Weather, Location, Review, Time, Standard), delegates directly to `supportedLocalTypes.has(item.caption.type)` so every client-supported local overlay renders without Remote Config gating.
  - For remote decorative/seasonal overlays (Party Time, Good morning, Goodnight, OOTD, Miss you, etc.), returns `true` unconditionally, bypassing `startDate`/`endDate` and `dailyStartHour`/`dailyEndHour` time windows 24/7.
- **Custom Caption Card Studio (`LocketCustomCaptionsDialog` + `LocketColorPickerView`):**
  - **2-stop & 3-stop vertical (`TOP_BOTTOM`) custom gradients:** Matches Locket's native `<LinearGradient colors={...} />` vertical rendering and `formatOverlayForUpload` schema so friends on stock iOS/Android Locket see your 2-stop and 3-stop gradient cards natively.
  - **Interactive color picker & gradient toolbar:** Embedded 2D Saturation × Value pad, 360° Hue slider, `#RRGGBB` hex input, quick anchor swatches, `+ 3rd stop` / `Remove mid`, `⇅ Flip`, and harmonious `Shuffle`.
  - **Auto-contrast & custom text colors:** Choose `Auto` (live WCAG relative-luminance contrast switching between `#101010E6` and `#FFFFFFE6`), `White`, `Dark`, or `Custom` text color (`#RRGGBB` / `#RRGGBBAA`).
  - **Optional emoji & full saved-card management:** Choose an emoji from the quick strip or tap `None` / leave the emoji field blank for a clean text-only pill (omits `icon` from `caption` JSON cleanly). Tap any saved card pill to load it back into the Studio for instant editing, reorder with `↑` / `↓`, or remove with `×` (up to 16 cards). Backwards-compatible 2-to-6-field spec serialization (`[emoji]|text|fromHex|toHex[|midHex|textColorHex]`) preserves existing configs and backups with zero migration.
- **Custom caption presets (`UniversalFirebaseConfigModule.getAllValuesForApp` live merge):**
  - Hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)` (`classes4.dex`) right before `return-object` (always ordered after `RemoteConfigExplorerPatch`'s `applyOverridesToRNFBValuesMap` hook) to invoke `LocketCaptionPresets.applyCustomCaptionsToRNFBValuesMap(Map)`.
  - Always caches the validated live Firebase `overlay_items` base JSON (stripped of any prior `⭐ Custom` section) before early returns, so creating your very first card live preserves 100% of Firebase seasonal/holiday overlays and Remote Config Explorer overrides.
  - When zero custom cards are configured (or when **Enable custom caption presets** / **Unlock all caption overlays** is OFF or paused), stock `overlay_items` passes through untouched.
- **Instant zero-restart live apply (`LiveReloadCaptionOverlays` + `CommandChannel`):**
  - `LocketCaptionPresets.pushLiveOverlayItemsToJs()` recomputes the merged `overlay_items` JSON (or reverts to stock when empty) and emits `{ type: "overlays", key: mergedJson }` over `LocketJsChannel`.
  - `CommandChannel` (`fn#36102`) stores `globalThis.overlay_items = event.key` and invokes `globalThis.overlayItems()` (registered by `useOverlays`'s `useEffect` mount closure `fn#54439` and cleared on unmount in `fn#54441`).
  - Calling `globalThis.overlayItems()` triggers `fn#54440` (`setNow(new Date())`), causing `useOverlays` (`fn#54438`) to re-run its memoized parse block where our trampoline passes a truthy `globalThis.overlay_items` into `parseOverlayItemsConfig` (without clobbering the stock `rawJson` register, so `""` cleanly reverts to stock). Both `OverlaySheet` and `CaptureOverlaysSection` update live in `< 16 ms` with zero app restart and zero edits to `Home` (`fn#52236`).
- **In-app Captions picker shortcut (`OverlaySheet` `fn#55354`):**
  - Injects a native-styled **Akira Patches** section at the top of Locket's **Captions** sheet (above `General`) with a **`✨ Custom Captions`** capsule pill (`VolumeKeyModule.addListener("locket:open:caption")`) that opens `LocketCustomCaptionsDialog` directly without leaving the photo composer (without modifying `overlayItemsConfig` or swipe overlay indices).
- Enabled by default (`default: true`); toggling the main patch in **Akira Patches → CAPTIONS** requires a `Restart`, while custom caption card edits and preset toggles apply **Live**.

## Attribution

Custom gradient caption presets injection concept inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
