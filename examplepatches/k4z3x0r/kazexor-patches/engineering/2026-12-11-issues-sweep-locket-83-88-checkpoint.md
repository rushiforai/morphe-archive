# Engineering Checkpoint — GitHub Issues Sweep & Locket #83 / #88 Fixes

- **Date:** 2026-12-11
- **Target Release:** `v1.106.2` (branch `fix/issues-sweep-75-88` -> `dev` -> `main`)
- **Scope:** Full triage of all 9 open GitHub issues (`#66`, `#75`, `#77`, `#78`, `#82`, `#83`, `#84`, `#85`, `#88`) + clean-room native fixes for both confirmed open Locket bugs (`#83`, `#88`).

## 1. Issue Triage Summary (All 9 Open Issues)

| Issue | App | Status Before Fix | Action |
| :--- | :--- | :--- | :--- |
| `#66` | Google Photos | Already fixed & confirmed by reporter (`v1.105.0-dev.1`) | Reply + close (`completed`) |
| `#75` | Zalo `26.12.01` | Already fixed in `6e502c2f` (`v1.105.0+` Soft Blur & `PrismOpticsRenderer`) | Reply (VI), leave open (Rule 33) |
| `#77` | Zalo `26.12.01` | Already fixed in `6e502c2f` (`v1.105.0+` `USE_LEGACY_MINI_CHAT` runtime toggle) | Reply (VI), leave open (Rule 33) |
| `#78` | Zalo `26.12.01` | Already fixed in `6e502c2f` (`v1.105.0+` `ChatBubbleGlass` AMOLED frost + avatar exclusion) | Reply (VI), leave open (Rule 33) |
| `#82` | Zalo `26.12.01` | Already fixed in `6e502c2f` (`v1.105.0+` `✨ + Any emoji` on all `ReactionPickerView` surfaces, touch isolation, default ON) | Reply (EN), leave open (Rule 33) |
| `#84` | Google Maps X0R | Already fixed & shipped in `v1.106.1` (`e13a740d`) | Reply (EN), leave open (Rule 33) |
| `#85` | Google Maps X0R | Already fixed & shipped in `v1.106.1` (`e13a740d`) | Reply (EN), leave open (Rule 33) |
| `#83` | Locket `1.247.3` | **CONFIRMED UNFIXED BUG** (Android 17 / One UI 9 silent drop of implicit `ACTION_VIEW` on `com.locket.locket://x/extras`) | **FIXED in `v1.106.2`**, reply (VI), leave open (Rule 33) |
| `#88` | Locket `1.247.3` | **CONFIRMED UNFIXED BUG** (DM local badge never cleared under `Chat ghost mode: ON`; `RNVectorDrawable` Fabric top-level `tintColor` missing on `ic_eye_slash`) | **FIXED in `v1.106.2`**, reply (VI), leave open (Rule 33) |

## 2. Root Causes & Implemented Fixes

### Issue #83 — Locket `"Locket Patches"` row silent no-op on Android 17 / One UI 9
- **Root Cause:** `SettingsMenuRewriter` invokes `Linking.openURL("com.locket.locket://x/extras")`. React Native's `IntentModule.openURL` dispatches an implicit `Intent(ACTION_VIEW, uri)` without `setPackage(...)`, which Android 17 (API 37) / One UI 9 drops silently against `<activity-alias android:name="com.locket.Locket.AppEntry">`.
- **Fix:**
  - Hooked `Lcom/facebook/react/modules/intent/IntentModule;->openURL(String, Promise)V` and `canOpenURL(String, Promise)V` at index `0` in `LocketSettingsMenuPatch.kt` (`DexHookEngine.RN_INTENT_MODULE_CLASS`) to call `LocketPatchesEntry.interceptOpenUrl` / `interceptCanOpenUrl`.
  - `LocketPatchesEntry.interceptOpenUrl` intercepts `com.locket.locket://x/extras` and `com.locket.locket://x/tab/{camera,history,chat}` directly in-process on the main looper (with `IntentModule.getCurrentActivity()` reflection fallback and `Promise.resolve(Boolean.TRUE)`), completely bypassing Android implicit intent resolution.
  - Hardened `LocketPatchesEntry.show(Activity)` to always marshal onto the main thread and catch `Throwable` across dialog construction and `show()` with a visible fallback `Toast`.
  - Added pause-immune `LocketBridgeDispatcher.TAG_SETTINGS = "locket:settings:"` secondary bridge.

### Issue #88 — Locket DM unread dot & bottom Chat tab badge never clear under `Chat ghost mode: ON`
- **Root Cause 1:** `ChatGhostRewriter.patchDmMarkAsReadEffect` (`t7`) previously returned `undefined` at function entry without updating local `conversations[uid].isRead`, whereas `useUnreadConversationsCount` and Inbox DM rows all key off `conv.isRead`.
- **Root Cause 2:** `patchChatHeaderRightRenderer` (`fn#56572`) and `patchHistoryCellMetadataView` (`fn#44172`) only passed `tintColor` inside `style` instead of also as a top-level prop on `LocketVectorDrawable` (`RNVectorDrawable` Fabric `VectorDrawableManager` delegate reads top-level `"tintColor"`), and `ghostActionDispatcher` (`fn#56571`) kept `paramCount = 1`.
- **Fix:**
  - Upgraded `patchDmMarkAsReadEffect` (`t7`) to keep stock `isFocused && appState === 'active' && isRead === false` checks, then under `read_receipts` record server-unread state in `S.conversation_uid[uid]`, persist `"uid:" + uid` via `"locket:unread:"`, and dispatch local `conversationsDispatch({ type: "modifyConversations", changedConversations: [{ uid, isRead: true }] })` with zero outbound Firebase `markAsRead` RPC.
  - Added `patchDmModifyConversationsReducer` on `conversationsStateReducer`'s `modifyConversations` `forEach` closure (`fn#44902`), hooking right after `GetById isRead` (keeping the single `Ret` intact for commutative composition with `AntiUnsend` in both orders): preserves `latestMessage` on synthetic local-clear dispatches, keeps `isRead = true` across Firestore refreshes and cold restarts while `S.unread["uid:" + uid] >= latestMessage.createdAt`, restores unread badges immediately when a newer message (`createdAt > seenTs`) arrives, and clears stale keys on server `isRead === true`.
  - Upgraded `patchConversationBaseHeader` (`fn#56574`) to keep manual `ic_eye_slash` active via `S.conversation_uid[uid]` and persisted `S.unread["uid:" + uid]` even after local `isRead` becomes `true`, and updated `ensureUniversalDispatcher` (`MODE_DM_READ`, `newParamCount = 3`) to clear both trackers on manual tap.
  - Added top-level `tintColor` prop on `LocketVectorDrawable` in both `patchChatHeaderRightRenderer` and `patchHistoryCellMetadataView`.

## 3. Verification Matrix (Truthful Statuses — Rule 17)

- `:extensions:locket:testDebugUnitTest` (incl. new `LocketSettingsEntryInterceptTest`): **PASS**
- `:patches:test` with real Locket `1.247.3` HBC v96 bundle (`LOCKET_BUNDLE_PATH` — `ChatGhostModePatchTest` standalone 9 sites, Ghost+Chat 13 sites both orders, AntiUnsend+Chat commutative both orders, `HermesHbc96Test` full single-pass +46 sites): **PASS**
- `:patches:checkAndroidApi` (`AnimalSniffer` API 26): **PASS**
- `:patches:buildAndroid` & `:patches:generatePatchesList`: **PASS**
- All 8 Python CI gates (`portfolio_quality_gate --strict-warnings`, `provenance_attribution_gate --strict` `modified_by=0`, `feature_gap_gate --strict`, `bytecode_safety_gate` `HIGH=0`, `support_center_gate`, `localization_quality_gate`, `verify_return_hooks_audit`, `scripts` 36 unit tests): **PASS**
- Physical Samsung Galaxy A36 / Android 17 One UI 9 runtime test: **REAL_DEVICE_TEST_REQUIRED** (pending reporter verification on `v1.106.2`).
