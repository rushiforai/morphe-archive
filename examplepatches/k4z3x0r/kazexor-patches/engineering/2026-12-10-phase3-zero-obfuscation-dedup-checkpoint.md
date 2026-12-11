# Phase 3 Clean-Room Hardening, Deduplication & Structural Anchor Checkpoint

- **Date:** 2026-12-10
- **Branch:** `dev` (base commit `52473618`, `main` untouched per Rule 25/26)
- **Scope:** Full-portfolio clean-room structural deduplication, Zero-Hardcoded-Obfuscation enforcement, `ZaloReflectCache` hot-path rollout, Locket DEX anchor consolidation, and upstream filename remnant removal across all 4 apps (**Zalo**, **Locket Widget**, **Netflix**, **Google Photos**).

## 1. Architectural Upgrades Landed

### 1.1 Zalo Unified Boilerplate, Shared Anchors & Policy Kernel
- **Unified `ZALO_COMPATIBILITY` + `ZALO_EXTENSION_FILE` across all 127 remaining Zalo Kotlin patch files** (`118` inline `Compatibility(...)` blocks + `9` per-file `private val ...Compatibility` blocks -> `0` remaining repo-wide).
- **Created `patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloSharedAnchors.kt`** consolidating all duplicated Zalo DEX anchors and structural resolvers:
  - `ZaloChatViewAnchor`: unified `ChatView.onViewCreated(View, Bundle)` hook (deduplicated across 7 patches: `BiometricAppLock`, `ChatFocusReader`, `CustomChatWallpaper`, `KeepScreenOnInChat`, `LocalMessageReminder`, `MessageShield`, `QuickRenameInChatHeader`) + `resolvePresenterConvIdGetter(...)` (deduplicated across `BiometricAppLock` & `LocalMessageReminder`).
  - `ZaloMessagesViewAnchor`: unified `MessagesView.onCreateView` + `MessagesListFilterFingerprint` with high-register-safe `invoke-static/range` (deduplicated across `MessageShield`, `HideOfficialAccounts`, `InboxFilterChips`).
  - `ZaloImageViewerAnchor`: unified `BaseImageViewer` / `ItemAlbumMobile` / `MediaStoreItem` / `BaseChatImageViewer` structural metadata resolver & lifecycle hooks (eliminating ~250 lines of duplicate code between `ImageOcrPatch` & `MediaInfoPatch`).
  - `ZaloConversationMenuAnchor`: structural `PopoverView`-returning create-method & `List`-builder resolution (deduplicated across `ConversationContextMenuHook` & `ConversationGlassMenuPatch`, eliminating `"X6"`, `"Z6"`, `"Lxeq;"`).
  - `ZaloReactionAndComposerAnchor`: shared `ChatInputBarInitFingerprint`, `ReactionPickerInitFingerprint`, and `MessageId`-verified `ChatRow` quick-heart resolver (deduplicated across `RichTextFormatting`, `ReactionControls`, `ReadOnlyChats`).
  - `ZaloVoipAndMessageAnchor`: shared `CallService.onDestroy`, `EstablishCallFingerprint` + `resolvePeerHolderChain()`, and `RichTextMessageGateFingerprint` + `resolveMessageEntityClass()`.
- **Expanded `ZaloPolicyKernel.kt`** with `wrapVoidMethodWithPostHook(...)` (eliminating duplicate trampoline helpers in `CleanChatListPatch` & `ReactionControlsPatch`) and `isV0UnusedBeforeFirstWrite(...)`.

### 1.2 Zero-Hardcoded-Obfuscation Structural Upgrades (Zalo)
Reduced hardcoded short R8 class descriptors across main patches from **10 files (63 occurrences)** to **1 file (4 occurrences)**:
- **Eliminated 100% (`0` remaining)** in 9 files:
  - `ConversationContextMenuHook.kt`, `ConversationGlassMenuPatch.kt` (`Lxeq;`, `X6`, `Z6` removed)
  - `ChatAvatarCometPatch.kt` (`Lt3h;`, `Lhx0;`, `Lddc;`, `V`, `t` removed; dynamic `setMAvatar` & super-draw discovery)
  - `CleanChatListPatch.kt` (`Lxeq;` x4 removed; dynamically driven by `ZaloConversationMenuAnchor.resolveConversationRowType()`)
  - `ReactionControlsPatch.kt` & `ReadOnlyChatsPatch.kt` (`Ln84;`, `Lgb4;`, `Lvo7;`, `Ls9l;`, `Lv9h;`, `Lh04;` removed)
  - `SaveMediaPatch.kt` (`Lyr7;`, `Ljgp;`, `Lvf2;`, `Luf2;`, `Lx69;` removed; structural dataflow & dynamic string-stub baking into `ZaloVideoSave.java` and `PostVideoSave.java`)
  - `UnlimitedQuickMessagesPatch.kt` (`17 -> 0`; all 12 quick-message types resolved structurally from unobfuscated RequestPacket command IDs `2085/2086/2087/2088`)
  - `CallRecordingPatch.kt` (`26 -> 0`; peer holder, message entity, Kotlin `KClass`, send-file DI pipeline, group callback/model/peer holders structurally resolved and baked into `CallRecorder.java`, `RecordingSender.java`, `GroupCallRecorder.java`; 0-arg `GroupCallRecorder.forceJavaAudio()` removes `Lf9t;->B:Z` from Smali)
- **Partially upgraded (3 conservative Global Search V3 anchors retained):**
  - `SearchRecentContactsGridPatch.kt`: eliminated `Lpc5;` (`CollectionsKt.take`), `Lade;` / `Lw9b;` (`ListAdapter.submitList`), and RecyclerView `LayoutManager`/`ItemDecoration` class/method hardcoding (baked into `SearchRecentContactsGrid.java`); conservatively retained the 3 Global Search V3 RecyclerView class anchors (`Lecl;`, `Lwub;`, `Lytb;`) pending live Zalo 26.12.01 APK verification rather than guessing potentially ambiguous ViewHolder signatures.
- Fixed remaining Kotlin compiler warning (`ChatHeadsPatch.kt:545` unnecessary `!!`) -> **0 Kotlin compiler warnings** across the entire repository.

### 1.3 Lock-Free Reflection Cache Rollout (`ZaloReflectCache`)
Wired `ZaloReflectCache` (lock-free `ConcurrentHashMap` with negative-lookup sentinels) into 6 additional hot Zalo runtime classes:
- `OfficialAccounts.java` (eliminates per-row `Class.forName("g74")` and `getField` storms in `filterOfficialAccounts`)
- `MarkAsRead.java`
- `ImageOcrTool.java` (negative-caches absent optional ML Kit / GMS Vision / ZXing classes)
- `NavigationTabs.java`
- `InboxFilter.java`
- `WallCommentPhotoPicker.java`

### 1.4 Locket Shared DEX Anchor Consolidation & Filename Cleanup
- **Created `patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketSharedDexAnchors.kt`**, consolidating all 3 duplicated Locket Fingerprint clusters + `extractNotificationRegFromNotifyCall(...)` across 8 patches (`AutoSaveSentMomentsPatch`, `UploadSizeDebugPatch`, `PrivacyExifScrubberPatch`, `CameraExposureAndFocusPatch`, `NightBoostAndOpticalProPatch`, `ZoomTapStopsPatch`, `FriendNotificationMutePatch`, `NotificationPrivacyShieldPatch`) -> **0 duplicate Fingerprints** across Locket, Netflix, and Google Photos.
- Replaced legacy upstream default filenames in Locket runtime (`LocketBackupManager.DEFAULT_FILENAME = "kazexor-locket-backup.json"` and `LocketPatchesLogger` export prefix `"kazexor-locket-"`), preserving full backward compatibility on JSON backup import.
- Preserved honest GPL-3.0 provenance & attribution (`libnfkill.so`, `PatchListGenerator.kt`, `shared-ui` inspiration notices) per Rules 7–8, 12, and 36.

## 2. Empirical Verification Matrix (Rule 17 Honest Statuses)

| Check / Gate | Status | Evidence |
| :--- | :--- | :--- |
| Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | **PASS** | `BUILD SUCCESSFUL in 57s` (210 tasks), **0 Kotlin compiler warnings**, AnimalSniffer API 26 PASS |
| `scripts/portfolio_quality_gate.py --strict-warnings` | **PASS** | `prod_files=806 secret_files=1320 so_16kb=1/1 blockers=0 warnings=0` |
| `scripts/provenance_attribution_gate.py --strict` | **PASS** | `sources=802 modified_by=0 patches=398 errors=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py --strict` | **PASS** | All `RETURN_VOID` hooks verified safe/guarded |
| `scripts/feature_gap_gate.py --strict` | **PASS** | `apps=4 live_patches=398 candidates=244 blockers=0 warnings=0` |
| `scripts/localization_quality_gate.py --strict` | **PASS** | `248 offline locales (17 RTL) x 204 keys = 50,592 verified strings; errors=0 warnings=0` |
| `scripts/translation_review_gate.py` | **PASS** | `invalid_records=0` |
| `scripts/support_center_gate.py --strict` | **PASS** | `4/4 apps verified; errors=0 warnings=0` |
| `scripts/aurora_performance_gate.py` | **PASS** | All generated Java, pack, and artifact size budgets within limits |
| `scripts/portfolio_compatibility_report.py` & `patch_health_report.py` | **PASS** | `apps=4 patches=398` |
| Python script unit tests (`test_provenance_attribution_gate`, `test_patch_health_report`, `test_device_coordinator`, `test_crash_triage_engine`, `test_diagnostic_processor`, `test_apk_device_smoke`, `test_workflow_dispatch_security`) | **PASS** | All 7 suites green (`36/36` tests) |
| `node --check scripts/upstream_version_watch.mjs` | **PASS** | Exit 0 |
| Morphe CLI `--validate` against live stock APKs (Zalo 26.12.01 / Locket 1.247.3 / Netflix / Photos) | **NOT_RUN** | Authorized stock APKs not present in this local environment |
| Physical Android device smoke / ARM64 runtime verification (incl. `libnfkill.so` & Zalo structural hooks) | **REAL_DEVICE_TEST_REQUIRED** | No connected ADB Android test device in this workspace |
