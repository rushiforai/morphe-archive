# Remote Config explorer

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`classes3.dex` & `classes4.dex`) + `LocketRemoteConfigStore` + `LocketRemoteConfigDialog`

## Mechanism

Guarded live behind `LocketPatchesSettings.isActive("remote_config_explorer")`:

1. **Dynamic Discovery:** Resolves `UniversalFirebaseConfigModule`, `FirebaseRemoteConfig`, and `FirebaseRemoteConfigValue` at patch time from `ReactNativeFirebaseConfigModule.module` with zero hardcoded R8 names, registering the fingerprinted `getAll()` and `getSource()` names in `MainApplication.onCreate`.
2. **Native Live Overrides (`FirebaseRemoteConfig`):** Captures the live singleton and intercepts `getBoolean(String)`, `getString(String)`, and `getLong(String)` live so native callers immediately reflect local overrides.
3. **JS Snapshot Overrides (`UniversalFirebaseConfigModule`):** Merges active overrides as `{ value, source: "remote" }` bundles into the RNFB `values` map only (never colliding with top-level patch flags), applying to JS after restarting Locket.
4. **In-App Explorer UI:** Adds a **Remote Config explorer** row under **DIAGNOSTICS** in **Akira Patches** Settings (toggleable under **WIDGETS & SYSTEM**) with search, `All` / `Modified` / `Bool` / `JSON` filter chips, inline boolean toggles, validated number/JSON/string editors, per-key reset, and Reset all.

## Notes

- Overrides persist in an isolated `locket_patches_rc` preferences file.
- Toggling **Remote Config overrides** OFF or enabling **Pause all patches** restores stock pass-through immediately for native getters and after restart for JS.
