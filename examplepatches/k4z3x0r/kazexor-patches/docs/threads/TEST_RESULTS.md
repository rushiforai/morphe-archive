# Threads X0R (`com.instagram.barcelona`) — Verification & Test Results

> **Verified Official Stock Baselines (`457.0.0.57.74`, `minSdk 28`, `targetSdk 37`):**
> - **ARM64 (`arm64-v8a`, `versionCode 512708498`):** SHA-256 `2fc689721fa6754ee7eaf50a1314e8f3493ae398aa6c367c971531fbf8df9464`
> - **x86_64 (`x86_64`, `versionCode 512708510`):** SHA-256 `d801002d09fa812a413bb0e602d332e63a04945fb2ecfff0189400b3db368334`
>
> **Final Wave 4 Signed & Verified Patched APKs (All 3 Passed Morphe `--validate`, `dexdump -c` on all 22–23 DEX files, `d8 --min-api 28` on new/extension DEXes, `apksigner verify`, and 30/30 `dexdump -d` Wave 4 Bytecode & Manifest Proofs):**
> 1. **`x86_64` Stock-Package Default (`60/60` default patches):** `com.instagram.barcelona` (`vc=512708510`, `182,213,400` bytes, `22` DEX, `46` perms) — SHA-256: `650cabf7eec6bdc757323d075d263ee2222147c221db3b783836243598ec268e`
> 2. **`arm64-v8a` Side-by-Side Clone (`63/63` patches):** `com.instagram.barcelona.zaxor` (`"Threads X0R"`, `vc=512708498`, `169,630,675` bytes, `23` DEX, `46` perms) — SHA-256: `927f9412ae17cc92fb5d88450f48af7bccd9bc7851d15a8b6af3a16ab87b39d1`
> 3. **`x86_64` ALL-67 Maximum Combination (`67/67` patches = 60 default + all 7 opt-in):** `com.instagram.barcelona.zaxor` (`"Threads X0R"`, `vc=2147483647`, `182,414,163` bytes, `23` DEX, `38` perms — `8` invasive permissions stripped) — SHA-256: `cbfcb5aac4055bf8c536b5e5cff022bf8a2ec63de5cb9d978470667edbe72282`

---

## 1. Automated Build, API Compliance & Unit Tests

| Suite | Command | Result | Details |
| :--- | :--- | :---: | :--- |
| **L10n Codegen & Format Audit** | `python scripts/gen-threads-l10n.py` | **PASS** | Generated `4,541` translations across 11 non-English locales (`ar, de, es, in, it, ko, pt-rBR, ru, tr, vi, zh-rTW`); `vi.tsv` has **649** entries (`0` missing keys, `0` format-specifier mismatches) |
| **Threads Java Extension Unit Tests** | `.\gradlew.bat :extensions:threads:test` | **PASS (`16/16`)** | `ThreadsX0rUnitTest`: all 13 Wave 1–3 tests PLUS 3 Wave 4 tests covering `VideoPlayback`, `VideoAudio` (`start_unmuted` per-player behavior), `DefaultFeedTab`, synthetic JPEG ITU-T T.81 EXIF/GPS/ICC/Motion-Photo scrubber, geometric `ExifInterface` allowlist, `HiddenTabs` Home/Profile protection, `EngagementCounts`, `ConfirmPostActions` `WeakHashMap` identity caching, `ConsciousUsageGate` limit/snooze, `QuickProfiles` apply + atomic Undo excluding `APP_LOCK`, `PatchFamily` (`>=66` unique ownership), and VI catalog (`>=620`) |
| **Android Build + AnimalSniffer API 26** | `.\gradlew.bat :patches:buildAndroid` | **PASS** | R8-minified `extensions/threads.mpe`, compiled all **67** Kotlin patches, `:patches:checkAndroidApi` (`0` violations) |
| **Repository Kotlin Unit Suite** | `.\gradlew.bat :patches:test :patches:check` | **PASS** | Full repository patch test & check suite green |

---

## 2. Bytecode, DEX, Manifest & Non-Root Purity Verification (Wave 4)

| Build Configuration | Applied Patches | Morphe `--validate` | `dexdump -c` (All DEXes) | `d8 --min-api 28` (New/Ext DEXes) | `apksigner verify` | Permissions |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `x86_64` Default (`com.instagram.barcelona`) | **60 / 60** | **PASS** | **PASS (`22/22`, `0` errors)** | **PASS (`0` errors)** | **Verifies** | `46` |
| `arm64-v8a` Clone (`com.instagram.barcelona.zaxor`) | **63 / 63** | **PASS** | **PASS (`23/23`, `0` errors)** | **PASS (`0` errors)** | **Verifies** | `46` |
| `x86_64` ALL-67 Combo (`com.instagram.barcelona.zaxor`) | **67 / 67** | **PASS** | **PASS (`23/23`, `0` errors)** | **PASS (`0` errors)** | **Verifies** | `38` (`-8` stripped) |

### Post-Patch `dexdump -d` & Manifest Structural Proofs (`all67.apk`, **30/30 PASS**)
**Wave 4 Structural Proofs (`10/10 PASS`):**
- `w4_video_playback_speed_hooked`: **`true`** (`VideoPlayback.resolveSpeed` ×2 in `LX/6Qf;.A1P` & `LX/5zp;.A0U`, `VideoPlayback.onPlayInternal` in `LX/6Qf;.A1S`, `VideoPlayback.applyPlaybackSpeedInternal` wired to `LX/6Qf;.A1P`)
- `w4_default_video_audio_hooked`: **`true`** (`VideoAudio.resolveVolume` ×2 in `LX/6Qf;.A1O` & `LX/6Qf;.A2d` + `6` `MediaPlayer.setVolume` reroutes)
- `w4_default_home_feed_hooked`: **`true`** (`YourFeedsRepository.<init>` calls `DefaultFeedTab.overrideTabName` & `overrideTabId`)
- `w4_high_quality_uploads_hooked`: **`true`** (`LX/Bnt;.A00` calls `ThreadsMediaCreation.forceHighQualityUpload` + **`104`** `Bitmap.compress` sites rerouted)
- `w4_strip_exif_gps_hooked`: **`true`** (`104` `Bitmap.compress` sites + **`8`** `ExifInterface` method reroutes)
- `w4_hide_navigation_tabs_coexists_with_floating_bar`: **`true`** (`LX/1yB;.invoke` calls both `HiddenTabs.filterTabs` and `FloatingTabBar.tab` with zero conflict; `HiddenTabs.tabName` wired with `invoke-interface`)
- `w4_hide_engagement_counts_hooked`: **`true`** (`LX/6tM;.A00` calls `EngagementCounts.filterCount` & `filterCountText`)
- `w4_confirm_like_and_repost_hooked`: **`true`** (`LX/6sL;.A01` → `wrapLike`, `LX/6sL;.A04` → `wrapRepost`, `ConfirmingAction` implements `Lkotlin/jvm/functions/Function0;`, `invokeDelegate` wired)
- `w4_conscious_usage_gate_enabled`: **`true`** (`SettingsStatus.consciousUsageGate()` returns `1`)
- `non_root_extension_pure`: **`true`** (`0` occurrences of `su`, `Runtime.exec`, `ProcessBuilder`, Xposed, Frida, Magisk, `SYSTEM_ALERT_WINDOW`, or `MANAGE_EXTERNAL_STORAGE` across all extension classes)

**Waves 2–3 Structural Proofs Retained (`20/20 PASS`):**
- `manifest_barcelona_unspecified_orientation`, `manifest_barcelona_resizeable`, `manifest_landscape_relaxed_activities_ge_14` (**`16/16`** relaxed activities)
- `dm_read_receipt_guard_and_callback` (`LX/8qv;` + `LX/QmL;.E9G`), `dm_active_beacon_guard_and_callback` (`LX/8xj;` + `LX/QmL;.E9G`), `dm_chat_repo_mark_read_hooked` (`ChatRepository.A0a`), `dm_typing_indicator_hooked`
- `hdr_all_5_apis_hooked` (`11` sites: `4 + 2 + 1 + 1 + 3`), `haptic_view_and_vibrator_hooked` (`33` View + `11` Vibrator = `44` sites)
- `media_spoiler_pando_hooked` (`LX/1j7;`), `media_spoiler_graphql_hooked` (`2` sites), `media_spoiler_drafts_untouched` (`true`), `media_player_looping_hooked` (`1` Hero + `6` MediaPlayer)
- `double_back_api33_guard_present`, `verified_badge_compose_inline_hooked`, `verified_badge_6kb_a02_NOT_hooked`, `verified_badge_5te_hooked`, `feed_filter_genai_wired_to_A1f_and_BOG`, `window_security_surface_hook_defined`, `window_security_setFlags_callers_found` (`9` callers)
- `Disable analytics`: `matched PIGEON, DEFAULT, MQTT; missing none.`

---

## 3. Real-Device FIFO-Coordinated Deep E2E Verification (Waves 2–4)

All device tests executed strictly through `scripts/device_coordinator.py` under exclusive FIFO leases (`C:\Users\KazeLAB\.gemini\shared-device-coordinator`), with every lease released cleanly (`PASSED`).

### 3A. Genuine Non-Root Android 12 (`127.0.0.1:16544`, `ASUS_AI2205_A`, API 32, `x86_64`, `uid=2000`, `su: inaccessible or not found`)

| Gate | Wave 4 ALL-67 Clone (`com.instagram.barcelona.zaxor`, job `threads-x0r-wave4-0673ff159e`) |
| :--- | :--- |
| Streamed Non-Root Install (`adb install -r`) | **PASS** (`Success`, `non_root_confirmed=true`) |
| On-Device ART `dex2oat` (`cmd package compile -m verify -f`) | **PASS** (`Success`, all 23 DEXes verified) |
| Cold Launch & `zaxor-threads://settings` Deep Link (100% Vietnamese) | **PASS** (PID `25515`, `Threads X0R` overview rendered cleanly) |
| **Feed Wave 4** (`Bảng tin`): Default home feed + Video playback speed + Default video audio mode | **PASS** (`default_home_feed=True`, `video_speed=True`, `video_audio=True`) |
| **Privacy Wave 4** (`Quyền riêng tư`): Strip photo EXIF & GPS on upload | **PASS** (`strip_exif_visible=True`, toggled ON/OFF cleanly) |
| **Posts Wave 4** (`Bài viết`): High-quality uploads + Zen engagement counts + Confirm Like & Repost | **PASS** (`hq=True`, `zen=True`, `confirm_like=True`, `confirm_repost=True`) |
| **Appearance Wave 4** (`Giao diện`): Hide navigation tabs (Search/Create/Activity/Messages) | **PASS** (`hide_search=True`, `hide_messages=True`) |
| **Display Wave 4** (`Màn hình & Hiển thị`): `Keep screen awake` + Conscious usage gate & daily timer | **PASS** (`keep_awake` `active_when_on=True` → `cleared_when_off=True` via `dumpsys window windows`; `conscious_usage_visible=True`, `usage_today_visible=True`, `usage_reset_tapped=True`) |
| **Security** (`Bảo mật`): `Recents Privacy Shield` (`FLAG_SECURE`) | **PASS** (`secure_on=2/2` windows → `secure_off=0/2`; Wave 2 App Lock PBKDF2/deep-link bypass immunity & Wave 3 HTTP/SOCKS5 Proxy rows previously verified) |
| **Pause/Backup Wave 4**: **Quick Profiles (`Zen focus` → `Undo last profile`)** + Vietnamese Persistence | **PASS** (`quick_profile_zen_applied=True`, `quick_profile_undo_shown=True`, `quick_profile_undo_applied=True`, `vi_selected=True`, force-stop relaunch PID `27135`, `vietnamese_active=True`) |
| Full-Session Logcat Audit (Threads X0R Wave 4) | **PASS** (`fatal=0`, `verify_err=0`, `anr=0`, `25` extension/lifecycle log lines) |

### 3B. Physical ARM64 Android 15 Device (`49d8c506`, Xiaomi 12T Pro `22081212G`, API 35, `arm64-v8a`)

| Gate | Wave 4 ARM64 Clone (`com.instagram.barcelona.zaxor`, `63/63` patches, `927F9412...39D1`, job `threads-wave4-arm64-23429dbccf`) |
| :--- | :--- |
| Streamed Install (`adb install -r`) | **PASS** (`16.31s`, `Success`, stock `com.instagram.barcelona` untouched) |
| On-Device ART `dex2oat` (`cmd package compile -m verify -f`) | **PASS** (`Success`, all 23 DEXes verified) |
| Cold Launch & `zaxor-threads://settings` Deep Link (100% Vietnamese) | **PASS** (PID `8751`, `Threads X0R` Vietnamese Hub rendered cleanly) |
| Memory & Full-Session Logcat Audit | **PASS** (`PSS = 334.1 MB`, `fatal=0`, `verify_err=0`, `anr=0`) |
