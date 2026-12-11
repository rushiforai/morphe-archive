# Engineering Checkpoint — Zalo 141→20 Flagship Renovation, 4 Exclusive Studios & Aurora X0R v5.0 Spatial Glass Hub

- **Date:** `2026-12-11 (UTC+7)`
- **Branch:** `dev`
- **Catalog Version:** `v1.99.1` (`242` live patches across `4` apps: Locket `132`, Netflix `71`, **Zalo `20`**, Google Photos `19`)
- **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.99.1.mpp` (`11,735,852` bytes, SHA-256 `98696C04F3E073C7F46E914BFD8936F315905BF4556C1A46B49E33F08AC20C35`)
- **Signed Test Clone APK:** `C:\Users\KazeLAB\.kazexor\patched-test\v1.99.1-zalo-20-flagship\zalo-clone-signed.apk` (`129,067,673` bytes, v3 APK Signature Scheme verified, SHA-256 `3C31D62C3EA7DED9877C599BAD454BF40498279DF19357752FEB5E774EF297C6`)

---

## 1. Pillar 1 — Zalo Consolidation (`141 → 20` Flagship Suites, `0` Feature Loss, `0` External Name Collisions)

- Permanently removed experimental external S3 attachment vault (`MediaVaultPatch.kt` / `Chat File Keeper` Nezumi overlap), replacing it with KazeXor's 100% local offline AES-256-GCM `.kxv` Vault Studio with Decoy PIN.
- Converted `133` grouped Zalo micro-patches into unnamed `internal val` dependency modules (`patch { ... }`), composed into **`15` Recommended (`default = true`) Flagship Suites** + **`5` Opt-In (`default = false`) Packaging/Static/Hardware/Redirect Suites** (`patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt` + 7 standalone option/opt-in files):

| # | Flagship Suite Name | Default | Role / Highlights |
|---:|---|---|---|
| 1 | **Zalo X0R Core & Aurora Hub** | `true` | ARM64 ELF64 native sig fix, Aurora X0R v5.0 Hub, Crash/BugLog, Media Cache Breakdown, Dev Tools |
| 2 | **Ghost Mode & Stealth Privacy Suite** | `true` | Master 1-tap Ghost Mode, Read/Delivery/Typing/Story/Online stealth, Read-Only Lock, Disappearing TTL, E2EE |
| 3 | **Vietnam Anti-Scam & Security Shield** | `true` | Anti-Phishing Punycode/IDN/VNeID guard, Lossless EXIF strip, **Privacy Mosaic & CCCD Watermark**, **Local AES-256 (.kxv) Vault + Decoy PIN**, Biometric Lock, Recents/Lockscreen Privacy |
| 4 | **Offline VietQR, OCR & Entity Studio** | `true` | On-device Image OCR, **Offline VietQR Quick-Card & 45+ VN Bank EMVCo CRC-16 Verifier**, Chat Entity Extractor, Media Info |
| 5 | **Fast Push & Smart Notification Engine** | `true` | FCM WakeLock Push Accelerator, **Work-Hours Quiet Schedule & VIP Bypass**, VN-diacritic Notification Rules, History Log (500), Cooldown, Custom/Per-Contact Ringtones |
| 6 | **PrismGlass AGSL & Visual Theme Studio** | `true` | Clean-room Cauchy-dispersion PrismGlass AGSL, Dynamic Accent, 5-target Chat Text Color, Wallpaper Studio, Custom Fonts/Scale, Avatar Comet, OLED Night Dimmer, 120Hz |
| 7 | **Pro Media, Voice & Sticker Studio** | `true` | Lossless Photo/1080p60 Video, 1-tap Media/HLS Saver, 44.1kHz Voice Notes & Speed, Sticker/GIF Saver, 4-surface Wall/Comment Photos Picker |
| 8 | **Pure-Java Call Studio & Quality HUD** | `true` | Pure-Java 1:1 & Group Call Recorder (zero native JNI hooks), Call Network HUD, Call Volume Boost, Video Call Rotation/Beauty, Mini Chat Heads |
| 9 | **Power Composer, Translator & Auto-Reply** | `true` | Markdown/Rich Text (Aa), 8-Language Inline Translator, Smart Auto-Reply, Uncapped Quick Replies, Substring Copy, Exact HH:mm:ss, 200-Msg Multi-Select, Thanos Delete |
| 10 | **Personal CRM, Notes & Chat Exporter** | `true` | Per-Contact Notes, Message Bookmarks, Local Reminders, Liquid Glass Chat Tags, Comm4Work Labels, My Cloud PIN/10-Pin, Offline HTML/TXT Exporter, Auto-Drafts |
| 11 | **Inbox, Timeline & Navigation Declutter** | `true` | Nav Tabs Reorder/Hide, Minimal Top Bar, Per-Chat Declutter, Hide Media/Business/OA/zCloud/ZVideo/Red Dots, 5×2 Recent Grid, Focus Reader, Profile Music |
| 12 | **Ad-Free & Zero-Telemetry Shield** | `true` | Strips Inbox/Timeline/Story/ZVideo/Search ads, rating/update nags, Ad ID/Crashlytics/QoS trackers, bypasses built-in DoH for Private DNS |
| 13 | **Accidental-Tap Safety Guards** | `true` | Confirm Before Call, Per-Chat Confirm Send (60s grace), Double-Tap Sticker Guard, Two-Tap Unfriend/Leave Guard |
| 14 | **MicroG Drive, Backup & Maps Suite** | `true` | Restores Drive Backup UI, MicroG-RE OAuth/token bridge, Contacts bypass, 1/3/6/12h intervals, removes media age cutoff, leak-safe MicroG Maps |
| 15 | **Adaptive Launcher Icon Studio** | `true` | 9 adaptive launcher icon presets + custom user icon support |
| 16 | **True-Black OLED Static Theme** | `false` | Static resource-level true-black OLED palette override |
| 17 | **Side-by-side app clone** | `false` | ARM64 isolated package clone (`com.zing.zalo.clone`) |
| 18 | **Custom App Name** | `false` | Static launcher display label override |
| 19 | **Google Photos Picker Redirect** | `false` | External intent redirect to patched Google Photos package |
| 20 | **Video Call Speaker Volume Fix** | `false` | Hardware-specific speaker route workaround |

---

## 2. Pillar 2 — 4 Brand-New Exclusive Offline Zalo Studios

1. **`ZaloVietQrStudio.java`** (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloVietQrStudio.java`): 47 VN NAPAS bank BINs, EMVCo Tag 38/54/62/63 CRC-16/CCITT-FALSE payload builder & tamper verifier, wired as a 1-tap `VietQR` chip inside `ChatEntityExtractor`.
2. **`ZaloWorkQuietSchedule.java`** (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/ZaloWorkQuietSchedule.java`): Overnight quiet windows (`19:00–07:30`, `22:00–07:00`), all-day weekend mode, groups-only vs all-chats toggle, Vietnamese diacritic-insensitive VIP allowlist, active voice/video call immunity — wired live into `NotificationRules.shouldBlockNotification`.
3. **`ZaloPrivacyMosaicStudio.java`** (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/ZaloPrivacyMosaicStudio.java`): Interactive touch-canvas Glass Bottom-Sheet with irreversible pixel mosaic, solid blackout, diagonal Vietnamese CCCD anti-fraud watermark stamp, and EXIF/GPS-free JPEG export to `Pictures/ZaloX0R`.
4. **`ZaloLocalKxvVault.java`** (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/ZaloLocalKxvVault.java`): 100% offline `KXV2` container (PBKDF2-HMAC-SHA256 100,000 iterations + AES-256-GCM + AAD binding + constant-time hash compare) with isolated Decoy PIN coercion compartment.

---

## 3. Pillar 3 — Aurora X0R v5.0 Spatial Glass Zalo Hub Parity

- **`ZaloI18n.java`**: Native 12-language hub & studio labels + context-aware `Khi BẬT` / `Khi TẮT` fallback copy.
- **`ZaloCommandStudiosDeck.java`**: 5-tab Spatial Glass Command Studios Deck (`All / Privacy & VN / Work & Push / Visual / Media & Calls`) with `32dp` glowing vector medallions, 22ms stagger cascade, strictly gated by `ZaxorSettingsPage` bitmasks (`Zero Dead Hub Controls`).
- **`ZaloUi.java` & `ZaloToggle.java`**: `Aurora X0R v5.0` badge, smooth M3 Expressive toggle geometry, automatic inline expandable Dual `Khi BẬT / Khi TẮT` behavior cards + state micro-pills on every `switchRow`, API 31+ Gaussian window blur, and `showGlassSingleChoice` / `showGlassInput`.
- **`ZaxorSettingsPage.java`**: Mounted `ZaloCommandStudiosDeck`, retired S3 `ZVaultSettings.addRows`, and replaced all 13 stock `android.app.AlertDialog.Builder` pickers + Auto-Reply text prompt with Aurora v5.0 Spatial Glass Bottom-Sheets.

---

## 4. Verification Matrix (Rule 17 Honest Statuses)

| Check | Status | Evidence |
|---|---|---|
| Full Gradle build, tests, AnimalSniffer API 26, `generatePatchesList` | **PASS** | `BUILD SUCCESSFUL` (`210/210` tasks), `459/459` Zalo unit tests (`ZaloExclusiveStudiosTest`, `PatchTest`), `0` AnimalSniffer API 26 violations |
| Fresh `:patches:test --rerun-tasks` | **PASS** | `BUILD SUCCESSFUL` (`112/112` executed), `PatchNameOriginalityTest` (`0/242` external collisions across 332 repos), `ZaloExtensionSyncTest` (`20` flagship suites: `15` ON / `5` OFF), `ExtensionBridgeVerificationTest` |
| All 19 CI Fast-Gates + `audit_overlays.py` | **PASS** | `portfolio_quality_gate` (`prod_files=839`, `so_16kb=1/1`, `blockers=0`, `warnings=0`), `localization_quality_gate` (`248` locales / `50,592` strings), `support_center_gate` (`4/4`), `feature_gap_gate` (`242` patches, `244` candidates, `0` blockers), `verify_return_hooks_audit` (`400` kt files, `0` HIGH), `provenance_attribution_gate` (`sources=835`, `patches=242`, `errors=0`), `aurora_performance_gate` (`11,735,852` B), `audit_overlays` (`zalo=True`, `risky=0`), `36/36` Python unit tests |
| Morphe CLI `--validate` real-APK patch (`zalo.apks` v26.12.01) | **PASS** | `16/16` applied (`15` Recommended + `Side-by-side app clone`), `4` opt-in skipped, `0` failed, `19.8s` |
| `zipalign -p 4` + `apksigner sign` + `apksigner verify --verbose` | **PASS** | `Verifies`, APK Signature Scheme v3 (`true`), 1 signer, SHA-256 `3C31D62C3EA7DED9877C599BAD454BF40498279DF19357752FEB5E774EF297C6` |
| Physical Device Install, ART `dex2oat`, Cold Start & Logcat (`Xiaomi 22081212G` / `49d8c506`, Android 15) | **PASS** | `install -r -d` `Success`, `cmd package compile -m verify -f com.zing.zalo.clone` `Success`, `LaunchState: COLD` `660ms` (`PID=32582`), `FATAL_COUNT=0` (`ZERO_FATALS_CONFIRMED`), stock `com.zing.zalo` untouched |
| Authenticated Zalo X0R v5.0 Hub Visual Walkthrough on Physical Hardware | **MANUAL_TEST_REQUIRED** | `com.zing.zalo.clone` renders the unauthenticated Vietnamese welcome/login screen cleanly; user sign-in is required to open `Cài đặt -> Zalo X0R` on-device (never request or spoof user credentials per Rule 34) |
