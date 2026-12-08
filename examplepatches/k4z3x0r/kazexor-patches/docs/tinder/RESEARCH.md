# Tinder X0R — Reverse Engineering & Ecosystem Research (`RESEARCH.md`)

> **Target Application:** Tinder (`com.tinder`)  
> **Primary Verified Baseline:** `17.45.0` (`versionCode = 17450019`, `arm64-v8a`, `minSdk = 32`, `targetSdk = 36`, 13 DEX files / `75,368` classes)  
> **Official Signing Certificate (`O=Tinder`):** SHA-256 `8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b`  
> **Packed Verified Baseline Bundle:** `com.tinder_17.45.0-17450019.apks` (`144,107,749` bytes, SHA-256 `8AFBA4BF4A7C40D3ED78C56729D9D1E4497B8CBF3D036BE15E88CC02F2CA7364`, 4 splits: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`)

---

## 1. Upstream Ecosystem Discovery

We performed an exhaustive source discovery across Morphe, ReVanced, and GitHub Tinder patch repositories:

| Repository | License | Latest Target | Patch Count | Key Contributions & Architectural Gaps Observed |
| :--- | :---: | :---: | :---: | :--- |
| **`WaggBR/Wagg13Patch_Morphe`** | GPL-3.0 | `17.45.0` | `13` | Rewind, Distance First, Block User Button, Google Ads / AdRec / Nimbus removal, Sponsored chat messages, Offer Pill, Plan Banners, Upsell Dialogs, WebView Preconnect fix, Version Badge, Signature Spoof. **Gap:** Relied on version-fragile hardcoded R8 short class names & lacked in-app live toggles/settings hub. |
| **`Kirby1997/morphe-patches`** | GPL-3.0 | `17.41.0` | `15` | Likes You Gold upsell modal, Rewarded-video sheets (Bouncer/Rewind), Paywall flow (`LaunchPaywallFlow`), Dynamic paywall sheet (`PaywallDialogFragment`), CMP/TCF consent prompt, and overlapping ad/upsell coverage. **Gap:** Tied to `17.41.0` with no `17.45.0` migration and no runtime toggle UI. |
| **`AWTMODS/AWT-Patches`** | GPL-3.0 | Legacy | `4` | Early Tinder ad/upsell fingerprinting concepts and paywall surface discovery. |
| **`MorpheApp/morphe-patches`** | GPL-3.0 | Multi-app | Core | Non-root `Disable Play Store auto-updates` (`Int.MAX_VALUE` + `PackageInfo` restoration), `Change package name`, share link sanitization, and refresh/haptic concepts. |
| **`SysAdminDoc/HushThreads`** | GPL-3.0 | Multi-app | Reference | Non-root in-app settings hub UX, `Master Pause`, CrashGuard Safe Mode, allowlisted JSON backup/restore, and hardened PBKDF2/Biometric App Lock patterns. |

---

## 2. Tinder `17.45.0` Architecture & Zero-R8-Hardcoding Findings

Static analysis across all 13 DEX files (`75,368` classes) and `resources.arsc` (`public.xml`) of stock `com.tinder` `17.45.0` revealed critical version-resilient anchors that eliminate 100% of hardcoded R8 descriptors (`L[a-z][a-z0-9]{1,4};`) and hardcoded hex resource IDs (`0x7f[0-9a-fA-F]{6}`):

1. **Application Bootstrap & Lifecycle (`TinderHookEngine.kt`):**
   - Tinder's custom `Application` subclass resolves directly from `AndroidManifest.xml` `<application android:name="...">`.
   - Injecting `TinderRuntime.onApplicationCreate(p0)` at **index `0`** of `Application.onCreate()` guarantees settings, CrashGuard, signature isolation (`TinderSignature.init(app)`), and `ActivityLifecycleCallbacks` initialize **before** Tinder's own `onCreate()` body (after Android's `attachBaseContext()`), while avoiding D8's `p0`-register reuse at method exit.
2. **Resource-ID Anchoring (`resolveTinderPublicResourceId`):**
   - `R.string.app_info_version` → uniquely locates the Settings App Info version formatter without touching any obfuscated class name.
   - `R.layout.view_discovery_prefs_tinder_plus`, `R.layout.view_my_likes_platinum_upsell_dialog`, `R.layout.view_boost_upsell_dialog`, and `R.layout.settings_legal_item` → uniquely locate Discovery Prefs banners, Upsell DialogFragments, and native Settings Legal rows across R8 re-obfuscations.
3. **Bytecode & ART Verifier Constraints Discovered on `17.45.0`:**
   - **D8 Register-Merge Hazard in `GoogleSignatureVerifier` & `PlayCore Integrity`:** Inserting instructions after `PackageManager.getPackageInfo(...)` when D8 reuses the package-name String register for the `PackageInfo` result inside a `try/catch` triggers ART `VerifyError`. **Solution:** In-place zero-insert `replaceInstruction` to static wrappers `TinderSignature.getPackageInfo(...)` and `SigningInfo` wrappers (`WeakHashMap<SigningInfo>` scoped strictly to own process UID).
   - **Zero-Length Try Block Hazard (`bad exception entry: startAddr=416 endAddr=416` in `fra0.b()`):** Replacing a 1-instruction `try`-wrapped `PackageInfo.versionCode` `IGET` via `addInstructions(idx, ...) + removeInstruction(idx + 2)` shifts `try_start` onto the removed instruction and collapses it into `try_end`. **Solution:** Battle-tested dexlib2 order `addInstruction(idx + 1, "move-result vDst")` + `replaceInstruction(idx, "invoke-static/range ...")`, which keeps `try_start` on `idx` and `try_end` on the shifted original `idx + 1`.
   - **Logged-Out Redirect Trampoline (`LaunchActivity` → `AuthStartActivity`):** Opening `zaxor-tinder://settings` cold when logged out passes through `LaunchActivity` which immediately redirects to `AuthStartActivity`. **Solution:** `TinderRuntime.onLaunchIntent(...)` sets `PENDING_HUB_OPEN` consumed cleanly in `onActivityResumed`, plus the in-window Floating `X0R` pill attaches on both `MainActivity` and `AuthStartActivity`.
4. **Scarlet WebSocket & Android 14/15 Privacy Surfaces:**
   - Typing indicators route through Tinder's Scarlet WebSocket interface (`sendTypingIndicator` / `sendRoomTypingIndicator`), supporting both `V` and `Z` return types.
   - Screenshot & screen-recording detection uses `Activity.registerScreenCaptureCallback` (API 34+) and `WindowManager.addScreenRecordingCallback` (API 35+), intercepted strictly on virtual/interface opcodes (`INVOKE_SUPER` excluded to prevent infinite recursion in subclasses).

---

## 3. Architectural Verification Gates

Every invariant above is statically guarded in CI by `TinderExtensionSyncTest.kt` and `ExtensionBridgeVerificationTest.kt`:
- Exact 1:1 parity between `35` Kotlin `TinderFeatureId` constants and `35` Java `TinderPatchFeature` enum entries (`+ 1` `Settings menu` = `36` patches).
- `0` hardcoded R8 descriptors (`L[a-z][a-z0-9]{1,4};`) across all Kotlin patches.
- `0` hardcoded `0x7f[0-9a-fA-F]{6}` resource IDs across all Kotlin patches.
- `0` root / LSPosed / Xposed / `hiddenapibypass` / `SYSTEM_ALERT_WINDOW` / `WRITE_SETTINGS` / `QUERY_ALL_PACKAGES` / `MANAGE_EXTERNAL_STORAGE` references.
- `100%` of host→extension `invoke-static` bridges verified against the compiled `extensions/tinder.mpe` DEX bytecode.
- `0` AnimalSniffer Android API 26 violations.
