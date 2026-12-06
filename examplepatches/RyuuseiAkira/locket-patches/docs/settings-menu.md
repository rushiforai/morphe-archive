# Settings menu

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Native Android bottom-sheet `Dialog` extension (`extensions/extension.mpe`) + Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik entry hooks

## Mechanism

1. **In-app Settings row & single-pass bundle flush (`LocketBundleSession` / `SettingsMenuRewriter`):**
   - Enables `betaFeaturesEnabled()` and clones the Support section's `Cell` block in `AccountManagementSheet` to append a **Locket Patches** row with `ic_settings` and `Linking.openURL.bind(Linking, "com.locket.locket://x/extras")`.
   - Acts as the base dependency of all Hermes patches, applying every queued Hermes mutation in a single buffered read/patch/SHA-1/write pass during `finalize`.
2. **Locket-native GUI (`extensions/extension.mpe`):**
   - `MainActivity.onResume` and `MainActivity.onNewIntent` intercept `com.locket.locket://x/extras` before React Native `Linking` processes it, opening `LocketPatchesDialog` (also reachable via the long-press launcher shortcut).
   - Driven declaratively by the `LocketPatchFeature` enum and rendered with `LocketTheme` + `LocketSheetComponents` (`#171717` / `#242326` / `#FFB800`, bundled `ProximaSoft` fonts, `ic_*` drawables, pinned live multi-keyword search bar that auto-expands matching sub-option trays and synchronizes card dividers, animated `LocketToggleView`, `LIVE` / `RESTART` / `PATCH-TIME` pills, live master **Viewfinder icons** hide/show toggle for the collapsible `^` viewfinder drawer, async **Export log**, **Clear saved logs**, **Copy debug info**, and **Reset to defaults**).
3. **Cached runtime bridge (`LocketPatchesRuntime` & `LocketPatchesSettings`):**
   - `ReactNativeFirebaseConfigModule.getConstants()` publishes toggle booleans from `LocketPatchFeature`; guarded Hermes functions cache the constants snapshot on `global["RNFBConfigModule"]` on first call so subsequent renders incur zero JNI/TurboModule overhead.
   - Live Dalvik hooks (`Remove share watermarks`, `Screenshot & recording privacy`, `Bypass forced updates`, `Disable tracking & analytics` void/boolean/Promise hooks, `Remove ads` Nimbus init) query `LocketPatchesSettings.isActive(featureId)` directly at runtime; `LocketPatchesEntry.install` also clears `FLAG_SECURE` on `MainActivity.onResume` when `Screenshot & recording privacy` is active.
