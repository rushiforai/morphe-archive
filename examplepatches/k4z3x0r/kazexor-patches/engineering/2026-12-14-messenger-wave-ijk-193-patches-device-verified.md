# Engineering Checkpoint — Messenger Wave I, J, K (`151 -> 193` Patches, Portfolio `566`)

- **Date**: 2026-12-14
- **Branch**: `dev`
- **Target App**: Meta Messenger (`com.facebook.orca` / clone `com.facebook.orca.x0r`) `590.0.0.61.199`
- **Bundle**: `patches/build/libs/patches-1.137.0-dev.16.mpp`

## Summary of Changes

1. **42 New Clean-Room Messenger Patches (`151 -> 193` total, 0 external name collisions)**:
   - **Wave I — Tab Navigation & Layout Studio (14)** (`MessengerWaveIPatches.kt`):
     - `X0R Hide Notifications bottom tab`, `X0R Hide People bottom tab`, `X0R Reveal Instants bottom tab`, `X0R Reveal Menu bottom tab`, `X0R Reveal People bottom tab`, `X0R Reveal Settings bottom tab` (all wired into `MessengerTabConfigurationCreator` via `ensureTabConfigHooked()` + `MessengerAppearanceNavHelpers.filterAndInjectTabs()`).
     - `X0R Slim Story ring stroke` (`ensureStoryRingHooked()` + `drawStoryRingArc()` stroke scaling), `X0R Compact Stories & Notes row`, `X0R Squircle & square contact avatars`, `X0R Translucent ghost action buttons`, `X0R Custom bottom tab icon studio`, `X0R Photo caption above media`, `X0R Classic emoji drawer layout` (KillSwitch hooks), `X0R Pin emoji search to emoji tab`.
   - **Wave J — Deep Declutter & KillSwitch Surgeon (19)** (`MessengerWaveJPatches.kt`):
     - `X0R Collapse composer tools into + drawer`, `X0R Strip Avatar 3D sticker tray`, `X0R Suppress business quick-reply chips`, `X0R Suppress business typing suggestions`, `X0R Hide header audio & video call buttons` (`ensureCallButtonsHooked()` + `filterCallButtonsFromList()`), `X0R Clean thread info menu rows`, `X0R Hide Chat Moments cards`, `X0R Hide Customize theme shortcuts`, `X0R Suppress chat event prompts`, `X0R Disable games & challenges in calls`, `X0R Hide joined community folders`, `X0R Hide Mark as read in chat menu` (`ensureChatLongPressMenuHooked()` + `filterChatLongPressRows()`), `X0R Mask avatars on Blocked list`, `X0R Clean Profile & Drawer menu rows`, `X0R Hide recent Reels in Search` (`ensureSearchSectionsHooked()`), `X0R Hide compose new-message button` (`ensureTitleBarButtonsHooked()` + `filterTitleBarButtons()`), `X0R Hide recent photo tray card`, `X0R Hide Your Story in share sheet`, `X0R Disable Quicksnap & Instants surfaces`.
   - **Wave K — Power Utilities, Contacts & Deep Telemetry Firewall (9)** (`MessengerWaveKPatches.kt`):
     - `X0R Send Instants from device Gallery`, `X0R Direct Remove Contact action`, `X0R Unlock E2EE Secure Storage reset`, `X0R In-app patch update checker` (Zero-PII GitHub Releases check), `X0R Custom Gallery picker package` (`default = false`, `stringOption("pickerPackage")`), `X0R Block attention-time telemetry`, `X0R Block inbox & ad-click logging`, `X0R Block live connection telemetry`, `X0R Block installed-app & device-ID scan`.

2. **5 Full-Feature Upgrades to Existing Patches**:
   - `Anti-expiry version code guard` (`SpoofPackageVersionPatch.kt`): added optional `versionName` `stringOption`.
   - `Stealth typing status blocker`: added live toggle for incoming typing indicator suppression (`MessengerSettings.isHideIncomingTypingEnabled()`).
   - `X0R Thread time-machine jump`: added `DatePickerDialog` target-date jump in X0R Settings Hub.
   - `X0R Custom chat audio studio`: added separate `incoming` / `outgoing` / `reaction` sound event triggers.
   - `X0R Live call subtitles & car bridge`: added `MessengerWave14Helpers.isMicroGOrGmsCorePresent()` safe detection helper.

3. **Runtime Engine & SSOT Sync**:
   - Added `MessengerWave14Helpers.java` (100% API 26 safe, non-root, exception-isolated).
   - Synced `MessengerConstants.kt`, `MessengerPatchFeature.java` (bilingual pure VI/EN), `MessengerExtensionSyncTest.kt` (`193/193`), `PatchNameOriginalityTest.kt` (`566/566`), and `patches-list.json`.

## Verification Results

| Check | Status | Details |
| :--- | :---: | :--- |
| `:extensions:messenger:test` | **PASS** | 100% pass (193 features, VI/EN purity, Wave 14 telemetry & settings tests) |
| `:patches:checkAndroidApi` (AnimalSniffer API 26) | **PASS** | 0 API violations |
| `:patches:test` | **PASS** | 164/164 pass (`MessengerExtensionSyncTest` 193/193, `PatchNameOriginalityTest` 566/566, 0 collisions, 0 raw reflection) |
| `scripts/provenance_attribution_gate.py --strict` | **PASS** | `sources=1241 patches=566 errors=0 warnings=0` |
| `scripts/bytecode_safety_gate.py` | **PASS** | 0 blockers |
| `scripts/portfolio_quality_gate.py` | **PASS** | `prod_files=1249 blockers=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py` | **PASS** | 0 unguarded return hooks |
| Morphe CLI `patch --validate` (`590.0.0.61.199` + Clone) | **PASS** | 189/189 patches applied cleanly in 38.5s, 0 errors |
| `apksigner verify --print-certs` | **PASS** | SHA-256: `8770E69380A76378490E7BAB88E73C682ABEDA2C3A1DBE94487C9BEE70EC7341` |
| Physical Device Smoke Test (`49d8c506`) | **PASS** | Device: Xiaomi 12T Pro (`22081212G`, `diting`), Android 15 (API 35), rooted test device (non-root compatibility verified statically; separate non-root device test still recommended per Rule 15). Installed cleanly over `com.facebook.orca.x0r`; `Messenger X0R initialized (applied=189, safeMode=false)`; opened `MessengerSettingsActivity` & returned to `MainActivity` with PID `31635` alive and 0 `FATAL EXCEPTION` / `VerifyError` / `AndroidRuntime:E` logs. |
