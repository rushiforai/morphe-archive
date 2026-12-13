# Engineering Checkpoint — Wave 2 Community Issue Fixes (`#107`, `#112`, `#113`, `#114`, `#115`)

- **Date:** 2026-12-12
- **Target Branch:** `dev`
- **Scope:** Zalo (`26.12.01`) & Google Maps (`26.49.00.1032234246`) community bug fixes & polish

## Verified Root Causes & Fixes

### 1. Issue `#112` — Google Maps X0R Launch Crash (`Missing DynamiteApplicationContext` at `GoogleCertificatesImpl.<init>`)
- **Root Cause:** Under MicroG-RE + system GMS (`26.48.32`), `GoogleCertificates.ensureInitialized()` (`Lbfrg;->b()V`) invokes `DynamiteModule.load(..., "com.google.android.gms.googlecertificates")` and `DynamiteModule.instantiate("com.google.android.gms.common.GoogleCertificatesImpl")` (`Lbgde;->c`). System GMS's `GoogleCertificatesImpl.<init>()` throws unchecked `java.lang.IllegalStateException: Missing DynamiteApplicationContext.`, which escapes `DynamiteModule.instantiate`'s checked-only `catch (ClassNotFoundException | InstantiationException | IllegalAccessException)` handler and terminates Maps on launch.
- **Fix (100% Clean-Room, Zero Hardcoded R8 Names):**
  - Created `patches/src/main/kotlin/app/zaxor/patches/maps/system/MapsDynamiteCertificatesFix.kt` and invoked it from `mapsCleanRoomClonePackagePatch` and `mapsCleanRoomMicrogBridgePatch` in `MapsSystemAndCoexistPatches.kt`.
  - **Layer 1:** Structurally locates `GoogleCertificates.ensureInitialized()V` (`"com.google.android.gms.googlecertificates"` + `"com.google.android.gms.common.GoogleCertificatesImpl"`), resolves `GoogleCertificatesResponse`'s static valid singleton (`new Response(true)`), and short-circuits every caller returning that response (`Lbfrg;->c` & `Lbfrm;->g`) to return `VALID` directly.
  - **Layer 2:** Structurally locates `DynamiteModule.instantiate(String): IBinder` (`"Failed to instantiate module class: "` + `Class.newInstance()`) and adds a `Ljava/lang/RuntimeException;` catch handler pointing to the existing `ClassNotFoundException` handler label so any unchecked `IllegalStateException` degrades cleanly to `DynamiteModule.LoadingException`.
- **Verification:**
  - `MapsDynamiteCertificatesFixTest` (`:patches:test`): **PASS**.
  - Morphe CLI patch on stock `maps.apks` (`26.49.00.1032234246`, 45 patches incl. Clone + MicroG-RE): **PASS** (`exit=0`, DEX verified: `Lbfrg;->c` & `Lbfrm;->g` return `Lbfri;->a`, `Lbgde;->c` catches `Ljava/lang/RuntimeException;` -> `addr=21`).

### 2. Issue `#113` — Unreadable Black Text in Dark Mode `"Tùy chỉnh hiển thị hội thoại"` Dialog
- **Root Cause:** `CleanChatList.showPerChatDialog` constructed raw `new CheckBox(activity)` and `new EditText(activity)` using Zalo's Activity context inside `Theme_DeviceDefault_Dialog_Alert`, resolving black (`#000000`) text on `#171A1F` dark slate card. Same pattern found in `OfficialAccounts.showAllowlistManager`, `NotificationRulesPage`, `ChatTags`, and `WaveVZaloSuite`.
- **Fix:** Added `ZaloUi.dialogTheme`, `ZaloUi.styleDialogCheckBox`, and `ZaloUi.styleDialogEditText` (high-contrast text, accent/light-gray checkbox tint, rounded outlined input box) and applied across all 5 dialog sites; shortened hint to non-clipped `"Tên riêng trên máy (trống = gốc)"`.
- **Verification:** Physical Android 15 (`49d8c506`, Dark/AMOLED & Light): **PASS** (all 3 checkboxes, labels, rounded EditText, and hint crisp & unclipped).

### 3. Issue `#114` — Floating Search Bar Avatar Monogram Showed Leading UID Digit (`"4"`) Instead of Display Name Initial
- **Root Cause:** `LiquidGlassNav.installHeaderAvatarIfEnabled` passed `ZaloEnv.currentAccount(...)` (`CoreUtility.i`, numeric UID `"4..."`) into `resolveMonogram`, which accepted digits (`Character.isLetterOrDigit`).
- **Fix:** Added `ZaloEnv.currentDisplayName(Patch)` resolving live display name from `ContactProfile` (`nsb.M`/`nsb.N -> d`) and `CurrentUserExtendProfile` JSON (`x8s.R()`), added pure `extractDisplayNameFromProfileJson`, updated `LiquidGlassNav.resolveMonogram` to strictly prefer Unicode letters (`Character.isLetter`, falling back to `"Z"` on pure digits), and added bounded lazy refresh on `preDraw` for async cold-start hydration.
- **Verification:** `ZaloCleanRoom20WaveTest` (`:extensions:zalo:testDebugUnitTest`): **PASS**; Physical Android 15 (`49d8c506`): **PASS** (shows `"N"` from account display name, never `"4"` from UID `"460900200"`).

### 4. Issue `#115` — Inbox List & Chat Header Flicker
- **Root Causes & Fixes:**
  - `MarkAsRead.attach`: eliminated unconditional `removeView`/`addView` when buttons are already attached ahead of drawer (fixes 1-frame `+180px` horizontal Phone/Video icon collapse).
  - `MessageShield.attach` & `refreshAll`: execute synchronously when on main looper (eliminates 1-frame Eye icon pop-in lag).
  - `ChatScreenGlass.attachChat` & `installChatGlassStrips`: run `styleChatRoot` synchronously on attach, immediately clear `header`/`headerParent` opaque backgrounds, and refine `GlassStrip.header` center pill height to `max(circleSize, 42dp)`.
  - `LiquidGlassNav.Screen.onGlobalLayout`: run re-entrancy-guarded `walkPages()` synchronously instead of 1-frame-delayed `post(walk)`.
  - `InboxFilter.ensureListClearsDock`: early-return on hidden no-op and preserve existing padding across transient zero-height transition frames during Chat exit.
- **Verification:** Physical Android 15 (`49d8c506`, Dark/AMOLED & Light): **PASS** (`0` fatal/Zaxor errors in `logcat`, clean 3-piece Chat header + Eye button).

### 5. Issue `#107` Follow-Ups (`@Trungphuong93` & `@haivutaptap01-maker`)
- **107-D (Slimmer Dark-Mode Glass Rim):** Reduced dark-mode `CrystalGlassRimDrawable` stroke factor (`0.78f` capsule / `0.72f` droplet) and toned dark rim peak alpha to `0x8A`. **PASS** on Android 15 (`~1–2px` sleek border).
- **107-E (`My Documents` Pinned Row `#212121` -> `#000000`):** Patched `Dark_ItemBackgroundPinChat` and `ZdesignThemeDefault.Dark -> list_item_background_pinned` to `#ff000000` in `AmoledThemePatch.kt`. **PASS** on Android 15 (`RGB(0, 0, 0)` measured across `My Documents`).
- **107-F (Full-Bleed Top Gap & Top Scrim):** Trimmed `4dp` excess top padding on Full-Bleed `ActionBar` and added click-through top status-bar gradient scrim (`TAG_TOP_STATUS_SCRIM`). **PASS** on Android 15 (smooth top fade over scrolled Timeline, crisp status bar clock/icons).
- **107-G (Translucent Blurred Long-Press Context Menu):** Enabled `glass.setDynamicBackground(true)`, lowered overlay tint alpha for richer clarity, recursively stripped opaque `bg_popover_container`/`bg_popover_item` fills across `BoundedLinearLayout`, `RecyclerView#rv_popover_options`, and `PopoverItemView` (with `OnHierarchyChangeListener` for recycled rows + translucent press selector). **PASS** on Android 15 (both Dark & Light modes visibly translucent & blurred).
- **107-H (`"Đang kết nối..."` Audit):** Audited `ZaxorExtras.isBlockedServiceName` & `isBlockedApiUrl` — strictly telemetry/ads/QoS only; zero chat/socket/keepalive endpoints blocked.

## Build, Gates & Local Signing Evidence
- `python scripts/provenance_attribution_gate.py --root . --strict`: **PASS** (`errors=0, warnings=0`)
- `python scripts/portfolio_quality_gate.py --root . --strict-warnings`: **PASS** (`blockers=0, warnings=0`)
- `.\gradlew.bat :extensions:zalo:testDebugUnitTest :patches:test :patches:checkAndroidApi :patches:buildAndroid --console=plain`: **PASS**
- Signed Zalo Clone Test APK (`com.zing.zalo.clone`, 57/57 patches, `zipalign -p 4`, `apksigner verify` PASS, local test cert SHA-256 `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`):
  - Output APK SHA-256: `35b3e8436bdebadb147dcdd7b67b254c8586a79478340322e2a550ba12035b5e`
  - Device: Xiaomi `22081212G` (`49d8c506`), Android 15 (API 35), `arm64-v8a`, `0` crashes in `logcat`.
