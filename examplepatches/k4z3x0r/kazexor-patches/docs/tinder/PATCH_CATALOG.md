# Tinder X0R — Complete Patch Catalog (`PATCH_CATALOG.md`)

> **Application:** Tinder (`com.tinder`) · **Brand:** `Tinder X0R`  
> **Primary Verified Target:** **`17.46.1`** (`versionCode = 17460123`, `arm64-v8a`, `minSdk = 32`, `targetSdk = 36`) · **Compat:** `17.45.0` (`versionCode = 17450019`) + Experimental wildcard target (`minSdk = 32`)  
> **Total Scale:** **`40` Non-Root Morphe Patches** (`27` Default-ON · `13` Opt-In OFF) — `Settings menu` + `39` canonical Feature IDs (`TinderPatchFeature` ↔ `TinderFeatureId` 1:1 synced by `TinderExtensionSyncTest`)  
> **Non-Root Guarantee:** 100% pure DEX/manifest/resource non-root runtime — zero `su`, Magisk, KernelSU, LSPosed, Xposed, `hiddenapibypass`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE`.

---

## Honest Client-Side Technical Boundary

Tinder enforces paid subscriptions (`Tinder Plus` / `Gold` / `Platinum` / `Select`), Super Like quotas, Boost allocations, Passport coordinates, and blurred `"Likes You"` photo previews **strictly server-side** (the server delivers pre-blurred thumbnails and validates entitlement JWTs on every API call). **Tinder X0R never fakes or claims server-side subscription unlocks.** Instead, every single one of the 36 patches delivers real, verified client-side improvements (Unlimited Rewind without paywall/ad gates, Distance First card ordering, quick Block User button, comprehensive ads/sponsored/banners/upsells/rewarded-video removal, Android 14/15 screenshot/recording detection blocking, Scarlet Ghost Typing, tracker & link sanitization, PBKDF2/Biometric App Lock, AMOLED/120Hz/OLED dimmer, WebView preconnect crash fix, own-package FCM signature spoof, and side-by-side Clone).

---

## 1. Settings Hub (`1` Patch — Always Required)

| # | Patch Name | Default | Patch Options | Live Toggle | Summary |
| :---: | :--- | :---: | :--- | :---: | :--- |
| 1 | **Settings menu** | ON | `defaultLanguage` (`Auto` / `Tiếng Việt` / `Türkçe` / `English`) | Hub | Embeds Obsidian-Flame `Tinder X0R` trilingual EN/VI/TR Aurora X0R v2.1 Control Hub (non-exported `TinderSettingsActivity`, `zaxor-tinder://settings` internal deep link, dynamic launcher shortcut, native Settings Legal row, 8 interactive Studios, diacritic-free search, `Master Pause`, Quick Profiles + atomic Undo, allowlisted JSON backup/restore via Clipboard & SAF). |

---

## 2. Swipe & Discovery (`6` Patches — `5` Default-ON / `1` Opt-In)

| # | Patch Name | Feature ID | Default | Live Toggle | Technical Mechanism (Zero R8 Hardcoding) |
| :---: | :--- | :--- | :---: | :---: | :--- |
| 2 | **Unlimited Rewind** | `unlimited_rewind` | ON | Yes | Anchors `ActionNotAllowed.Rewind` enum and rewrites free-account rewind gate checks without paywall or rewarded-ad redirects. |
| 3 | **Distance first on swipe cards** | `distance_first` | ON | Yes | Anchors `TappyContentSource` (`MainCardStack` / `CuratedCardStack`) card slide builder and rotates the slide containing the distance pill to index `0` non-destructively via cached reflection. |
| 4 | **Block user button on swipe deck** | `block_user_button` | ON | Yes | Repurposes the First Impression gamepad button to extract the top card user (`USER`/`TOP_PICK`, allowlisted `StateFlow`/`Lazy`/`LiveData` traversal capped at 192 nodes) and launch Tinder's native block flow. |
| 5 | **Swipe session stats & counter** | `swipe_stats` | ON | Yes | Hooks Gamepad click & swipe handlers with a 350ms monotonic dedup window to maintain 100% local offline Likes / Passes / Super Likes / Rewinds / Blocked Ads counters. |
| 6 | **Confirm before Super Like** | `confirm_super_like` | OFF | Yes | Intercepts the Super Like gamepad button and prompts an instant bilingual confirmation dialog before forwarding the tap. |
| 7 | **Version badge watermark** | `version_watermark` | ON | Yes | Resolves `R.string.app_info_version` dynamically from `public.xml` and appends `· Tinder X0R` to the App Info version line in Settings. |

---

## 3. Ads & Upsells (`10` Patches — `7` Default-ON / `3` Opt-In)

| # | Patch Name | Feature ID | Default | Live Toggle | Technical Mechanism (Zero R8 Hardcoding) |
| :---: | :--- | :--- | :---: | :---: | :--- |
| 8 | **Remove swipe-stack ads** | `remove_swipe_ads` | ON | Yes | Neutralizes Google Ads loaders, `AdRec` Main & Curated deck card injectors (excluding Kotlin synthetic `DefaultConstructorMarker` constructors), and Nimbus recs ad loaders. |
| 9 | **Remove sponsored chat messages** | `remove_sponsored_messages` | ON | Yes | Hooks `/7214/mat.tinder` sponsored chat message loaders cleanly without disturbing regular conversation observers. |
| 10 | **Remove offer notification pill** | `remove_offer_pill` | ON | Yes | Suppresses floating Gold/Platinum promo discount pills on the swipe deck and match list. |
| 11 | **Remove plan banners & upgrade cards** | `remove_plan_banners` | ON | Yes | Hides Gold/Platinum/Plus promo cards across Profile, Settings, Discovery Prefs (`R.layout.view_discovery_prefs_tinder_plus`), and Likes You tab CTA. |
| 12 | **Remove upsell dialogs** | `remove_upsell_dialogs` | ON | Yes | Dismisses Boost, Primetime Boost, Headless Purchase (`finishUpsellActivityIfBlocked`), Secret Admirer, and legacy `17.45.0` MyLikes Platinum (`my_likes_upsell_dialog`, removed in `17.46.1+`) upsell dialogs/activities cleanly on the Main Looper. |
| 13 | **Disable Likes You Gold upsell modal** | `disable_likes_you_upsell` | ON | Yes | Intercepts the `likes_you_gold_upsell_bottom_sheet` trigger while keeping Likes tab navigation stable. |
| 14 | **Disable Watch-an-Ad rewarded video sheets** | `disable_rewarded_video_sheets` | ON | Yes | Automatically dismisses Bouncer and Rewind rewarded-video bottom sheets. |
| 15 | **Disable paywall flow** | `disable_paywall_flow` | OFF | Yes | Short-circuits `LaunchPaywallFlow` (`getVALUE_PAYWALL_DETAILS`); opt-in OFF by default so users can still open official upgrade screens unless explicitly enabled. |
| 16 | **Disable dynamic paywall sheet** | `disable_dynamic_paywall` | OFF | Yes | Dismisses `PaywallDialogFragment` modals on `onViewCreated` / Main Looper when enabled. |
| 17 | **Disable consent (CMP) prompt** | `disable_consent_prompt` | OFF | Yes | Blocks automatic OneTrust/TCF CMP popups while preserving manual opening (`isFromSettings = true`) from Privacy Settings. |

---

## 4. Privacy & Stealth (`7` Patches — `5` Default-ON / `2` Opt-In)

| # | Patch Name | Feature ID | Default | Live Toggle | Technical Mechanism (Zero R8 Hardcoding) |
| :---: | :--- | :--- | :---: | :---: | :--- |
| 18 | **Block screenshot & screen-recording detection** | `block_screenshot_detection` | ON | Yes | Strips `DETECT_SCREEN_CAPTURE` & `DETECT_SCREEN_RECORDING` manifest permissions and redirects `Activity.registerScreenCaptureCallback` (API 34+) and `WindowManager.addScreenRecordingCallback` (API 35+) virtual calls safely (zero `INVOKE_SUPER` recursion). |
| 19 | **Ghost typing indicator** | `ghost_typing_indicator` | ON | Yes | Intercepts Scarlet WebSocket `sendTypingIndicator` and `sendRoomTypingIndicator` calls (supporting both `V` and `Z` signatures). |
| 20 | **Block ad & attribution trackers** | `block_trackers` | ON | Yes | Removes `AD_ID`, `ACCESS_ADSERVICES_*`, and `BIND_GET_INSTALL_REFERRER_SERVICE` permissions and blocks AppsFlyer SDK & Meta Audience Network initialization. |
| 21 | **Sanitize sharing & copied links** | `sanitize_sharing_links` | ON | Yes | Strips `utm_*`, `fbclid`, `gclid`, `af_*`, `si`, `tinder_ref`, etc. from `tinder.com`, `*.tinder.com`, `gotinder.com`, and `tinder.onelink.me` (preserving OneLink routing params `deep_link_value`, `c`, `source`) on clipboard and Share Intent writes. |
| 22 | **Biometric / PIN app lock** | `biometric_app_lock` | OFF | Yes (Auth-gated) | Non-root `BiometricPrompt` (`BIOMETRIC_STRONG` + `DEVICE_CREDENTIAL`) & salted PBKDF2-HMAC-SHA256 (`100,000` iterations) PIN with monotonic 5-attempt exponential lockout (`elapsedRealtime` + `BOOT_COUNT`), opaque cover veil, API 33+ `PRIORITY_OVERLAY` Back trap, automatic child modal dismissal, and **immunity to Master Pause & Safe Mode**. |
| 23 | **Hide app in Recents (`FLAG_SECURE`)** | `privacy_recents_shield` | OFF | Yes (Auth-gated) | Per-window `OWNED_RECENTS_GUARD`-tracked `FLAG_SECURE` on Tinder Activities and X0R dialogs; disabling requires auth when App Lock is active; immune to Master Pause & Safe Mode. |
| 24 | **Double-back to exit** | `double_back_exit` | ON | Yes | Fragment-safe root back-stack guard on `MainActivity.onBackPressed()` verifying both `SupportFragmentManager.getBackStackEntryCount() == 0` and `OnBackPressedDispatcher.hasEnabledCallbacks() == false` before requiring a 2-second second press. |

---

## 5. Interface & System (`12` Patches — `7` Default-ON / `5` Opt-In)

| # | Patch Name | Feature ID | Default | Live Toggle | Technical Mechanism (Zero R8 Hardcoding) |
| :---: | :--- | :--- | :---: | :---: | :--- |
| 25 | **Fix Google Ads WebView preconnect crash** | `fix_webview_preconnect` | ON | Yes | Guards the `gads:webview_preconnect_domain_list` coroutine against startup `IllegalStateException` inside `Profile.preconnect`. |
| 26 | **Spoof signature (Fix push notifications)** | `spoof_signature` | ON | Yes | In-place zero-insert `PackageManager.getPackageInfo(...)` & `SigningInfo` (`API 28+`) wrappers answering Tinder's verified official certificate (`8ab14fd7...4da1b`) strictly for own process UID (`ai.uid == Process.myUid()`), restoring FCM push without affecting GMS/Play Services verification. |
| 27 | **Floating X0R quick-access pill** | `floating_settings_pill` | ON | Yes | Draggable in-window `X0R` quick-access pill inside `MainActivity` & `AuthStartActivity` with clamped coordinates and zero `SYSTEM_ALERT_WINDOW` permission. |
| 28 | **AMOLED pure black theme** | `amoled_theme` | ON | Yes | Applies reversible (`OWNED_AMOLED`) `#000000` OLED window, status bar, and navigation bar backgrounds when night mode is active. |
| 29 | **Screen comfort & OLED night dimmer** | `screen_comfort_dimmer` | ON | Yes | Touch-passthrough `0%–65%` warm/neutral night tint overlay synchronized across Tinder Activities and the X0R Hub. |
| 30 | **120Hz high refresh rate** | `high_refresh_rate` | ON | Yes | Requests the display's highest refresh rate mode with tracked revert (`OWNED_HIGH_REFRESH`) when toggled off. |
| 31 | **Disable haptic feedback** | `disable_haptics` | OFF | Yes | Redirects `View.performHapticFeedback` (`Z`) and `Vibrator.vibrate` (`V`) virtual calls (including custom `ViewGroup`/`Widget` subclasses via superclass chain resolution, excluding `INVOKE_SUPER`). |
| 32 | **Keep screen on** | `keep_screen_on` | OFF | Yes | Per-window tracked `FLAG_KEEP_SCREEN_ON` while browsing profiles and chats. |
| 33 | **Global crash handler & redacted logs** | `crash_handler_logs` | ON | Yes | Installs CrashGuard `UncaughtExceptionHandler` with 250-line ring buffer redacting JWTs, Bearer/Basic/JSON `Authorization` headers, `Cookie`/`Set-Cookie`, secret KV pairs, emails, and E.164/formatted phone numbers (preserving version strings & timestamps), plus 3-crash automatic Safe Mode. |
| 34 | **Custom launcher app name** | `custom_app_name` | OFF | Build-time | Option `appName` (default `Tinder X0R`): rewrites `android:label` on `<application>` and matching launcher `<activity>`/`<activity-alias>` entries. |
| 35 | **Change package name (Side-by-side)** | `change_package_name` | OFF | Build-time | Option `packageName` (default `com.tinder.x0r`): rejects reserved prefixes (`android.`, `com.android.`, `com.google.android.`), rewrites package ID, `<provider>` authorities (trimmed `;`-split), `<permission>`, `<permission-group>`, `<permission-tree>`, `android:permissionGroup`, `android:taskAffinity`, and own `<uses-permission>` for clean side-by-side coexistence alongside stock `com.tinder`. |
| 36 | **Disable Play Store auto-updates** | `disable_play_auto_updates` | OFF | Build-time | Sets manifest `android:versionCode = Int.MAX_VALUE` (`2147483647`) while restoring the real stock `versionCode` (`17450019`) on in-app `PackageInfo.versionCode` (`IGET` using dexlib2 label-safe `addInstruction(idx+1)` + `replaceInstruction(idx)`) and `getLongVersionCode()` reads. |
