# Google Photos X0R (`com.google.android.apps.photos`) — Patch Catalog

**Target Official Stable APK:** `8.3.0.1035852144` (`versionCode: 52801740`, `minSdk: 26`, Universal 4-ABI `arm64-v8a`/`armeabi-v7a`/`x86`/`x86_64`)  
**Extension Module:** `:extensions:photos` (`extensions/photos.mpe`, Aurora X0R v2 UI)  
**Total Patches:** `30` (`1` base Settings Hub + `29` configurable features; `20` default-ON, `10` opt-in)  
**Policy & Non-Root Guarantee:** 100% non-root, zero Pixel/model spoofing, zero Google One paid-storage quota bypasses (enforced by `PhotosExtensionSyncTest`).

## 1. Settings (1 Patch — Base Dependency)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Settings menu** | ON | — | Installs the Aurora X0R v2 `Photos X0R` Settings Hub (`PhotosSettingsActivity`, `exported="false"`), deep link (`zaxor-photos://settings`), launcher Dynamic Shortcut, bilingual VI/EN UI, 14 themes, 5 adaptive perf modes, Bento Ring Gauge, Smart Filters, Favorites/Recents, Quick Profiles + Undo, JSON Backup, and Diagnostics. |

## 2. Clean, AI & Promos (5 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Hide AI & Gemini tools** | ON | `hide_ai_tools` | Dynamically gates Ask Photos, Remix, Outfit Try-On, Photo-to-Video, Create Hub AI tools, and Magic Editor (`debug.photos.disable_udon`) via live `PhotosSettings` toggles. |
| **Hide Google One & storage promos** | ON | `hide_storage_promos` | Suppresses Google One upsell banners, storage-full cards, and promo graphs without breaking library views. |
| **Hide Memories & Creations nags** | ON | `hide_memories_nags` | Suppresses promotional Memories/Creations/Photo-Frame feature promos while preserving user albums. |
| **Hide print & photo-book offers** | ON | `hide_print_shop_offers` | Suppresses Print Store, Photo Book, and Canvas purchase prompts inside the library and viewer. |
| **Remove telemetry & analytics** | ON | `remove_telemetry` | Removes Firebase/Phenotype telemetry assets (`.binarypb`), advertising ID/lifeboat/install receivers, and dynamically gates Firebase Analytics, HaTS Surveys (`scone-pa.invalid`), and GrowthKit. |

## 3. Camera & Local Media (5 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Only DCIM/Camera counts as Camera** | ON | `only_real_camera_dcim` | Restricts Google Photos' Camera bucket classification strictly to `DCIM/Camera` (excludes `DCIM/Screenshots`, `DCIM/ScreenRecorder`, etc.). |
| **Enable DCIM folders backup control** | OFF | `enable_dcim_backup_control` | Unlocks individual backup toggles for Camera and every subfolder inside `DCIM/` (opt-in; unified deterministic hook). |
| **Fix DCIM folder classification** | OFF | `fix_dcim_classification` | Clears forced `LocalMedia` `inCameraFolder` tagging for full manual DCIM backup control (opt-in). |
| **Independent local media scanner** | ON | `independent_media_scanner` | Enables independent MediaStore scanning so local folders update reliably without relying solely on Google Play background jobs. |
| **Lift 200 MiB local file cap** | OFF | `lift_200mb_media_cap` | Lifts the 200 MiB local scan cap for large 4K/RAW media indexing (opt-in). |

## 4. Viewer & Display (6 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **AMOLED pure black dark theme** | ON | `amoled_dark_theme` | Maps Google Photos dark-mode color tokens (`values*/colors.xml`) and live window backdrops to true `#000000` while preserving Light Mode untouched. |
| **Viewer brightness boost** | ON | `viewer_max_brightness` | Boosts screen brightness (configurable 40–100%) in `HostPhotoPagerActivity` and restores the prior brightness cleanly on exit. |
| **Keep screen on in viewer** | ON | `keep_screen_on_viewer` | Holds an extension-owned `FLAG_KEEP_SCREEN_ON` inside the full-screen photo/video viewer without colliding with host flags. |
| **120Hz high refresh rate** | ON | `high_refresh_rate` | Requests the highest available display refresh mode for smooth gallery scrolling. |
| **OLED night comfort dimmer** | ON | `oled_night_dimmer` | Adds an optional in-window warm/dim comfort scrim with configurable intensity and automatic dusk-to-dawn scheduling (zero overlay permission). |
| **Disable haptic feedback** | OFF | `disable_haptics` | Suppresses UI haptic clicks across gallery gestures (opt-in). |

## 5. Privacy & Security (6 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Biometric & PIN app lock** | OFF | `biometric_app_lock` | PBKDF2-HMAC-SHA256 (100,000 iterations, per-install salt, constant-time compare, monotonic `elapsedRealtime` lockout across reboot) + `BIOMETRIC_STRONG` lock screen + `ACTIVE_DIALOGS` sweep + API 33+ Predictive Back proxy. |
| **Privacy recents shield** | OFF | `privacy_recents_shield` | Extension-owned `FLAG_SECURE` recents/screenshot shield with optional link to App Lock. |
| **EXIF & GPS privacy scrubber** | ON | `exif_privacy_scrubber` | Built-in lossless ITU-T T.81 JPEG APPn allowlist scrubber (strips EXIF/GPS/XMP/IPTC/Comment/post-EOI bytes while preserving ICC/JFIF/pixel frames untouched via SAF). |
| **Sanitize shared links** | ON | `sanitize_shared_links` | Strips tracking query parameters (`utm_*`, `fbclid`, `igsh`, `si`, `gclid`, etc.) from outgoing shared links. |
| **Double-back exit guard** | ON | `double_back_exit` | Requires pressing Back twice on `HomeActivity` to prevent accidental exits (API 33+ `OnBackInvokedCallback` safe). |
| **Storage & cache cleaner** | ON | `cache_diagnostics_cleaner` | Symlink-safe NIO (`NOFOLLOW_LINKS`) app cache cleaner inside Photos X0R that never touches original user photos. |

## 6. MicroG & System (7 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Floating X0R quick-access pill** | ON | `floating_settings_pill` | Draggable in-window frosted `X0R` quick-access pill with persisted position (zero `SYSTEM_ALERT_WINDOW`). |
| **Fix selected account persistence** | ON | `fix_selected_account` | Prevents `AccountValidityMonitor` and `FrictionlessEligibility` from clearing the active account on cold start under MicroG-RE. |
| **GmsCore / MicroG-RE support** | OFF | `gmscore_support` | Routes Play Services bindings, permissions, push actions, and certificate verification to `app.revanced.android.gms` for non-root Google sign-in. |
| **Install beside stock Photos (Clone)** | OFF | `change_package_name` | Renames package (default `com.google.android.apps.photos.x0r`), all declared permissions, all 16+ declared provider authorities (including Locked Folder `mars`), task affinities, and DEX string literals for side-by-side install alongside stock Google Photos. |
| **Custom app name** | OFF | `custom_app_name` | Customizes the launcher label (default `Photos X0R`). |
| **Disable Play Store auto-updates** | OFF | `disable_play_auto_updates` | Sets `versionCode` to `2147483647` so Google Play never silently overwrites a stock-package patched build. |
| **CrashGuard & redacted logs** | ON | `crash_handler_logs` | Installs an uncaught-exception CrashGuard with Safe Mode recovery and secret/PII-redacted in-app diagnostics logs (`EXTRA_IS_SENSITIVE` clipboard). |
