# Engineering Checkpoint — Zalo 26.12.01 Clean-Room 20-Feature Flagship Wave

- **Date:** 2026-12-12
- **Target Package:** `com.zing.zalo` `26.12.01`
- **Branch / Base:** `dev` (rebased onto `origin/dev`)
- **Governance:** 100% original KazeXor clean-room implementation (`AGENTS.md` Rules 1–38; GPL-3.0 + NOTICE; zero external code copying; zero hardcoded R8 descriptors `LX/*`/`Lp/*`/`0x7f......`; zero root/Xposed dependencies; 60 named Morphe studios preserved with `55 default = true`, `5 default = false`).

---

## Clean-Room Feature Matrix (`#1`–`#20`)

| # | Feature | Runtime Java Module(s) | Morphe Patch(es) | Default / Opt-In |
|---:|---|---|---|---|
| 1 | Peek & Pop Read-Only Chat Preview (zero read receipts) | `ChatPeekPreview.java`, `ConversationMenuRegistry.java` | `ChatPeekPreviewPatch.kt` | Patch `default=true`; toggle ON |
| 2 | Protected Chat Capture & Copy Freedom (preserves passcode/PIN/payment) | `ProtectedChatFreedom.java` | `ProtectedChatFreedomPatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 3 | Per-OA Selective Block & 40+ VN Bank/EVN Allowlist | `OfficialAccounts.java` | `HideOfficialAccountsPatch.kt` | Patch `default=true`; allowlist manager in Settings |
| 4 | Self-Recall Retention (`RECALLED_KEEP_OWN`) + Chat Info Inspect/Copy UID | `ZaloRecalledMessageKeeper.java`, `ChatUidInspector.java`, `ChatInfoRows.java` | `RecalledMessageVaultPatch.kt` | Patch `default=true`; self-recall toggle OFF (opt-in) |
| 5 | Quick "Hide Seen" Eye Toggle Button in Chat Header | `ChatOptions.java`, `MarkAsRead.java` | `HideReadReceiptsPatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 6 | Alternate App Name Disguise (`Notes`, `Calculator`, `Calendar`, Custom) | `CustomIcon.java`, `AppIconPage.java` | `CustomAppIconPatch.kt` | Patch `default=true`; selectable launcher alias |
| 7 | Share & Forward Sheet Pinned Chats (+ auto-pin My Cloud, preserves negative headers) | `ShareSheetPinnedChats.java` | `ShareSheetPinnedPatch.kt` | Patch `default=true`; toggle ON |
| 8 | On-Device Voice-to-Text Transcript (16 kHz PCM pipe + outlined API 33+ helper) | `VoiceTranscriptTool.java`, `VoiceTranscriptApi33.java`, `VoiceNoteTools.java` | `VoiceNoteToolsPatch.kt` | Patch `default=true`; toggle ON |
| 9 | Offline Chat History Export + Local Photos as `.zip` (`index.html` + `./media/`) | `ChatExporter.java` | `OfflineChatExporterPatch.kt` | Patch `default=true`; toggle ON |
| 10 | Native Extended Reaction Picker Unlock (`+` button gate resolved structurally) | `ReactionControls.java` | `ReactionControlsPatch.kt` | Patch `default=true`; toggle ON |
| 11 | Local Highlight / Flag Chat (4dp accent edge bar + recycled-row cleanup) | `CleanChatList.java` | `CleanChatListPatch.kt` | Patch `default=true`; via Conversation long-press |
| 12 | Quick Scheduled Template Cards (VN/EN chips + custom JSON persistence) | `MessageReminders.java` | `LocalMessageRemindersPatch.kt` | Patch `default=true`; inside Reminder dialog |
| 13 | Header Self-Avatar Monogram + Circular PrismGlass `"X0R"` Quick-Hub Dock Pill | `LiquidGlassNav.java`, `ZaxorSettingsPage.openQuickHub` | `LiquidGlassNavPatch.kt` | Patch `default=true`; both toggles OFF (opt-in) |
| 14 | Adaptive Dual-Pane Split Messages Layout for Foldables & Tablets (`>=640dp`) | `DualPaneFoldableLayout.java` | `DualPaneFoldablePatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 15 | Compact Inbox Row Layout (`TabMsgCommonItemModuleView` + `$zaxorCompactOrig` trampoline) | `CompactInboxLayout.java` | `CompactInboxLayoutPatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 16 | Hide Quick Media Heart & Share/Forward Buttons (`ChatRow` structural discovery) | `MinimalMediaButtons.java` | `MinimalMediaButtonsPatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 17 | Custom Google Maps API Key (`mapsApiKey` Morphe `stringOption`) | `MapsMicroG.java` | `ZaloFlagshipSuites.kt` (`zaloMicroGMapsLocationBridgePatch`) | Patch `default=true`; optional `mapsApiKey` |
| 18a | Notification Sound Reset Guard (Android 8+ `NotificationChannel` protection) | `NotificationSoundGuard.java` | `CustomSoundsPatch.kt` | Patch `default=true`; toggle ON |
| 18b | Remote-Only Video Call Recording (omit self PiP) + 1-Tap Share & Minimize Tooltip | `CallVideoCapture.java`, `RecordingProgressUi.java` | `CallRecordingPatch.kt` | Patch `default=true`; remote-only toggle OFF (opt-in) |
| 18c | Skip Heavy Video Re-Encode / Pass-Through Ceiling (25 Mbps / 500 MB / ultrafast) | `ZaxorExtras.java` | `ForceHighestVideoQualityPatch.kt` | Patch `default=true`; toggle OFF (opt-in) |
| 19 | Auto Media Cache Janitor (`Off/30/60/90d`, 24h startup sweep, DB/vault/symlink protected) | `AutoCacheJanitor.java`, `WaveVZaloSuite.java` | `WaveVZaloSuitePatch.kt` | Patch `default=true`; interval OFF (opt-in) |
| 20 | Encrypted Full X0R Vault Backup (`.kxbackup`, AES-256-GCM + PBKDF2 120k + GZIP + AAD) | `EncryptedFullBackup.java` | Core Settings Hub (Biometric-guarded) | Always available in X0R General Settings |

---

## Verification Ledger

| Verification Gate | Status | Verified Result |
|---|---|---|
| `:extensions:zalo:test --rerun-tasks` | `PASS` | 517/517 JVM & Robolectric unit tests passed (including `ZaloCleanRoom20WaveTest` covering `#1`–`#20`) |
| `:patches:test` (`ZaloExtensionSyncTest`, `PatchTest`, etc.) | `PASS` | 100% passed (zero bitmask collisions, non-root invariant, 55/60 Recommended defaults invariant) |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | `PASS` | 0 API 26 violations |
| `:patches:buildAndroid` & `:patches:generatePatchesList` | `PASS` | Built `patches-1.108.0.mpp` (`13,960,079` bytes) and synchronized `patches-list.json` |
| `scripts/portfolio_quality_gate.py --strict-warnings` | `PASS` | `prod_files=968 secret_files=1543 so_16kb=1/1 blockers=0 warnings=0` |
| `scripts/provenance_attribution_gate.py --strict` + unit tests | `PASS` | `sources=963 modified_by=0 patches=225 errors=0 warnings=0`; `8/8` tests OK |
| `scripts/localization_quality_gate.py --strict` | `PASS` | `248` locales × `204` keys = `50,592` strings, `0` errors, `0` warnings |
| `scripts/support_center_gate.py --strict` | `PASS` | `5/5` apps verified, `0` errors, `0` warnings |
| `scripts/feature_gap_gate.py --strict` | `PASS` | `apps=5 live_patches=225 blockers=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py --strict` | `PASS` | All `RETURN_VOID` hooks audited safe/guarded |
| `scripts/bytecode_safety_gate.py --strict` | `PASS` | `HIGH=0` across all patch sources |
| `scripts/aurora_performance_gate.py` | `PASS` | All size budgets within threshold |
| Morphe CLI patch validation (`com.zing.zalo` `26.12.01` stock `zalo.apks`) | `PASS` | `55/55` default Zalo patches applied cleanly (`0` failures, `0` warnings, `MORPHE_EXIT=0`, `128,322,065` bytes, `25.3s`) |
| Morphe CLI option validation (`-O mapsApiKey=...` + `-O alternateAppName=...`) | `PASS` | `aapt2 dump xmltree` verified `com.google.android.geo.API_KEY` injection, `bakedMapsKeyMode="custom"`, and `DisguiseNotes/Calculator/Calendar/Custom` aliases |
| Physical Android device runtime smoke test | `REAL_DEVICE_TEST_REQUIRED` | Stock non-root physical device UI/runtime smoke testing required after installing pre-release `.mpp` |
