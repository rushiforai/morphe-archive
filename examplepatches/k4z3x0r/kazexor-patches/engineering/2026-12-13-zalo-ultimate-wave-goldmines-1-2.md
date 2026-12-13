# Engineering Checkpoint — Zalo Ultimate Wave (Goldmine 1 & Goldmine 2)

- **Date:** 2026-12-13
- **Target Release:** `v1.124.0` (`dev` -> PR -> `main`)
- **Application:** Zalo (`com.zing.zalo` `26.12.01`, non-root, API 26+)
- **Portfolio Count:** 281 patches across 5 apps (61 Zalo modular patches — zero patch bloat)

## Summary of Delivered Changes

### Goldmine 1 — 10 Additional Bytecode-Verified Remote Config & Legacy Flags (73 Total: 45 Hidden Lab + 28 Ads/Promos/Trackers)
- Audited 29 candidate flags across all 6 DEX files of stock `zalo.apks` (`26.12.01`) via `dexdump` disassembly.
- Wired 10 bytecode-confirmed non-inverted flags into `ZaloRemoteConfig.java` (zero new bytecode hooks):
  - **Hidden Lab (+5 -> 45 flags):**
    - `ENABLE_CAMERA_DOCUMENT_SCANNER` (`Lavj;.q` -> `true`)
    - `CONFIG_ENABLE_AUTO_OPEN_FILE_AFTER_DOWNLOAD` (`Lavj;.r` -> `1`)
    - `qr_login_pcweb@ocr@enable` (`Lvpl;.f` -> `1`)
    - `features@voip@stranger_call_setting_v2` (`Lvpl;.f` -> `1`)
    - `ai_vision@enable_features` (`Lvpl;.f` -> `1`)
  - **Ads / Promos / Trackers (+5 -> 28 flags):**
    - `ENABLE_SUGGEST_PROMOTION` (`Lavj;.q` -> `false`)
    - `ENABLE_SUBMIT_TRACKING_LOG_STICKER_PANEL` (`Lavj;.q` -> `false`)
    - `ENABLE_SUBMIT_TRACKING_LOG_SUGGEST_STICKER` (`Lavj;.q` -> `false`)
    - `auto_translate@rm_setting@zinstant_data_banner_promote` (`Lvpl;.i` -> `{}`)
    - `auto_translate@rm_setting@zinstant_data_msg_promote` (`Lvpl;.i` -> `{}`)
- Hardened `CameraXConfigReaderFingerprint`, `LegacyHeicPrefReaderFingerprint`, and `LegacyAutoHdPrefReaderFingerprint` in `ZaloRemoteConfigPatch.kt` with `custom = { _, classDef -> !classDef.type.startsWith("Lapp/zaxor/") }` so extension classes never pollute Morphe DEX fingerprint matching.

### Goldmine 2 — 4 Original Vietnamese Power-User Features (100% Clean-Room, Non-Root, API 26+)
1. **Bulk Chat Media Downloader (`ChatExporter.java`):**
   - 1-tap option in Conversation long-press menu & Chat Info dialog to save all locally cached Photos, Videos, Voice notes & Files directly into `Downloads/ZaloX0R/<ContactName>/` via `MediaStore.Downloads` (API 29+) / `Downloads` (API 26–28) with traversal guard, MIME mapping, canonical path deduplication, and 500-file / 100MB-per-file safety caps.
2. **Muted-Group Keyword Radar (`NotificationRules.java`, `NotificationRulesPage.java`):**
   - Vietnamese diacritic-insensitive urgent keyword radar (`RuleSet.radarKeywords`, JSON key `"rk"`) that breaks through quiet/muted notifications and fires a dedicated high-priority local alert channel (`zaxor_keyword_radar`, `IMPORTANCE_HIGH`, `PendingIntent.FLAG_IMMUTABLE`, 3s dedup cooldown).
3. **Quick Reply Slash Snippets (`ZaloSlashSnippets.java`, `ZaloSlashSnippetBar.java`, `RichTextToolbar.java`, `ZaxorSettingsPage.java`):**
   - Zero-hook floating non-focusable suggestion pill bar attached right beside `ZaloInlineCalcBar` in `RichTextToolbar.onInputBarCreated`.
   - Starter VN templates (`/stk`, `/dc`, `/baogia`, `/hen`) + dynamic variables (`{ngay}`, `{gio}`, `{thu}`, `{nam}`), O(tokenLen) fast-path detector (ignores URLs), full in-app Snippet Manager UI, and `SettingsBackup` portability (`SLASH_SNIPPETS_ENABLED`, `SLASH_SNIPPETS_JSON`).
4. **Call Recording Notes & Log CSV Exporter (`CallRecordingIndex.java`, `RecordingLibrary.java`):**
   - 1-tap **"Xuất nhật ký & ghi chú (.csv)"** button in Call Recording Library (both per-contact and full library) exporting UTF-8 BOM RFC-4180 CSV (Date, Time, Contact, Direction, Duration, Tag, Note, Filename) with Excel formula-injection neutralization to `Downloads/ZaloExports/`.

## Verification Ledger
- **Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`):** `PASS` (264 tasks, including `ZaloRemoteConfigTest` & `ZaloUltimateWaveTest`, AnimalSniffer API 26 clean).
- **Strict Python CI Gates (7/7):** `PASS` (`portfolio_quality_gate --strict-warnings` 0 blockers / 0 warnings, `verify_return_hooks_audit --strict`, `provenance_attribution_gate --strict`, `feature_gap_gate --strict`, `localization_quality_gate --strict`, `support_center_gate --strict`, `aurora_performance_gate`).
- **Morphe CLI `--validate` (`zalo.apks` v26.12.01 + Side-by-side clone):** `PASS` (57/57 patches applied cleanly in 30.5s).
- **Signing (`zipalign -p 4` + `apksigner sign/verify` with `CN=KazeXor Local Test Signing`):** `PASS` (Signed APK SHA-256: `38E29C2FDA2566318AC5553629C0C2AAD74818FAAF34DC6135E8F1655F25013F`).
- **Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15 / API 35, `com.zing.zalo.clone`):** `PASS` (`adb install -r -d` Success, `cmd package compile -m verify -f` Success, cold start `LIVE_PID=24273`, 0 `FATAL EXCEPTION` / `VerifyError` / `NoSuchMethodError` / `LinkageError`).
