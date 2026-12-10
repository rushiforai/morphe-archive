# Settings menu

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Native Android bottom-sheet `Dialog` extension (`extensions/extension.mpe`) + Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik entry hooks

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Default diagnostic logging mode** | `defaultLogMode` | `standard` | Initial logging level on first launch: `off` (no bug logs or crash recording), `standard` (default), or `detailed` (verbose hook, bridge & video traces). Also switchable live anytime in **Akira Patches → Diagnostics**. |

## Mechanism

1. **In-app Settings row & single-pass bundle flush (`LocketBundleSession` / `SettingsMenuRewriter`):**
   - Enables `betaFeaturesEnabled()` and clones the Support section's `Cell` block in `AccountManagementSheet` to append an **Akira Patches** row (repurposing a verified 13-byte exclusive HBC donor string) with `ic_settings` and `Linking.openURL.bind(Linking, "com.locket.locket://x/extras")`.
   - Acts as the base dependency of all Hermes patches, applying every queued Hermes mutation in a single buffered read/patch/SHA-1/write pass during `finalize`.
2. **Locket-native GUI (`extensions/extension.mpe`):**
   - `MainActivity.onResume` and `MainActivity.onNewIntent` intercept `com.locket.locket://x/extras` before React Native `Linking` processes it, opening `LocketPatchesDialog` (also reachable via the long-press **Akira Patches** launcher shortcut).
   - Driven declaratively by the `LocketPatchFeature` enum and rendered in clean English with `LocketTheme` + `LocketSheetComponents` (`#171717` / `#242326` / `#FFB800`, bundled `ProximaSoft` fonts, `ic_*` drawables, pinned diacritic-insensitive multi-keyword search bar that auto-expands matching sub-option trays and synchronizes sub-group headers and card dividers, animated `LocketToggleView`, and `LIVE` / `RESTART` / `PATCH-TIME` pills).
   - Sections are organized cleanly from top to bottom:
     - **TOOLS** *(first, right under the search bar)* — split into 4 labeled sub-groups (**Captions & Overlays**: Custom caption presets, Weather & Location spoofer, Now Playing Music & Auto-Sync, Custom font; **Moments & Media**: Saved drafts, Recipient presets, Bulk save moments, Manage VIP auto-save friends, Search & Filter History, Bookmarks Vault; **Friends & Chats**: Export chat conversations, Manage muted friends, Clear saved unsent messages; **Storage & Backup**: versioned JSON **Backup & restore settings** via SAF `LocketResultActivity` / share sheet / clipboard, **Manage cache & storage** via `LocketCacheDialog` / `LocketCacheManager`), with zero diagnostic clutter.
     - **MASTER** — **Pause all patches** switch, **Viewfinder icons** toggle with an expandable sub-option tray controlling each applied viewfinder drawer button independently (**Grid**, **Self-timer**, **Microphone**, **Exposure (EV)**, **Saved drafts**), and **Quick-action pill** toggle with an expandable sub-option tray controlling the History & Viewfinder pill icons (**Bookmark** tap-to-save / hold-for-feed, **Search**, **Add to VIP**).
     - **5 aligned feature sections**: **APPEARANCE**, **CAPTIONS**, **CAMERA & MEDIA**, **FEED & PRIVACY**, and **WIDGETS & SYSTEM**.
     - **DIAGNOSTICS** — **Diagnostic logging**, async **Export log**, **Clear saved logs**, **Copy debug info**, and **Remote Config explorer**.
     - **ACTIONS** — **Restart Locket**, **Reset to defaults**.
     - **CREDITS** — `Path`-rendered **GitHub** (`RyuuseiAkira/locket-patches`), **Discord** (`@_4k1ra1310`), `k4z3x0r/kazexor-patches`, and `toidicakhia/morphe-app-patches` links.
3. **Session-wide Native→JS command channel (`LocketJsChannel` & `CommandChannel`) & Lifecycle (`LocketLifecycle`):**
   - Subscribes to `DeviceEventEmitter.addListener("VolumeKeyEvent", ...)` inside `MainNavigator`'s `AppState` `useEffect` (`fn#36103`) and routes structured `{ type, key, value }` command objects inside `MainNavigator`'s handler (`fn#36102`) with direct `navigationRef` access (`"navigate"`, live `"config"` updates to `globalThis.RNFBConfigModule[key]`, live `"cellular"` state, `"friends"` mute sync, chunked `"moments"` / `"conversations"` snapshots, and `globalThis.commands[type]`), remaining completely disjoint from `useVolumeKeys` (`VolumeZoomAndTimer`).
   - Registers a non-exported translucent `LocketResultActivity` in `AndroidManifest.xml` for SAF document picker/save and API 26–28 device-credential confirmation, hooks `MainActivity.onCreate(Bundle)` to classify plain cold launcher starts, and attaches a single `Application.ActivityLifecycleCallbacks` (`LocketLifecycle`) for pause/resume subsystems.
4. **Cached runtime bridge (`LocketPatchesRuntime` & `LocketPatchesSettings`):**
   - `ReactNativeFirebaseConfigModule.getConstants()` publishes toggle booleans from `LocketPatchFeature`; guarded Hermes functions cache the constants snapshot on `global["RNFBConfigModule"]` on first call so subsequent renders incur zero JNI/TurboModule overhead.
   - Live Dalvik hooks (`Remove share watermarks`, `Screenshot & recording privacy`, `Bypass forced updates`, `Disable tracking & analytics` void/boolean/Promise hooks, `Remove ads` Nimbus init) query `LocketPatchesSettings.isActive(featureId)` directly at runtime; `LocketPatchesEntry.install` also clears `FLAG_SECURE` on `MainActivity.onResume` when `Screenshot & recording privacy` is active.
