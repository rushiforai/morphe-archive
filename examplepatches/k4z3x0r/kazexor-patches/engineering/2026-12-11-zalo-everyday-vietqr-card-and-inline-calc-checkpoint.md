# Engineering Checkpoint — Zalo Everyday Clean-Room Weapons: Live Scannable VietQR Invoice Cards & Inline Vietnamese Money Calculator

- **Date:** `2026-12-11`
- **Branch:** `dev` -> PR -> `main` (post `v1.105.0` / `75eac335`)
- **Portfolio Shape (`5` Apps · `94` Curated Clean-Room Flagship Suites · `modified_by = 0`):** Zero extra bloat suites; upgrades cleanly composed into existing `Ghost Mode, Anti-Recall & Stealth Privacy Suite`, `Offline VietQR, OCR & Entity Studio`, and `Power Composer, Translator & Auto-Reply`.

## 1. Implemented Clean-Room Features

0. **Auto-Enabled Anti-Recall & Recalled History Vault on Install ([`ZaloRecalledMessageKeeper.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloRecalledMessageKeeper.java), [`ZaloFlagshipSuites.kt`](../patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt)):**
   - Enabled `ZaloRecalledMessageKeeper.DEFAULT_ENABLED = true`, `DEFAULT_BADGE_ENABLED = true`, and `DEFAULT_VAULT_LOG_ENABLED = true` so incoming recalled messages, inline `'Đã thu hồi'` badges, and local searchable vault history are active immediately upon installation (still live-toggleable in `ZaxorSettingsPage` and respectful of Master Pause).
   - Clarified the Morphe suite title to `Ghost Mode, Anti-Recall & Stealth Privacy Suite` so Morphe Manager users immediately recognize Anti-Recall inclusion.

1. **Pure-Java ISO/IEC 18004 QR Code Matrix Encoder ([`ZaloQrMatrixEncoder.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloQrMatrixEncoder.java)):**
   - 100% original clean-room Byte-mode QR encoder at Error Correction Level M (`15%` recovery), Versions `1–10` (up to `213` UTF-8 bytes — covering all EMVCo NAPAS247 VietQR payloads with margin), exact GF(256) Reed-Solomon parity, multi-block Group 1 / Group 2 interleaving, BCH(15,5) format bits, BCH(18,6) version bits (`V7–V10`), and full 8-mask N1–N4 penalty selection.
   - Zero third-party libraries, zero reflection, zero network calls.
2. **POS-Grade VietQR Invoice Card PNG Renderer & Live Scannable Sheet ([`ZaloVietQrCardRenderer.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloVietQrCardRenderer.java), [`ZaloVietQrStudio.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloVietQrStudio.java), [`ZaloBillSplitterStudio.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloBillSplitterStudio.java)):**
   - Displays a pixel-sharp, 4-module quiet-zone scannable QR code live inside an Aurora v5.1 Spatial Glass bottom sheet (peers can scan straight off the screen).
   - 1-tap **Save PNG** to `Pictures/ZaloX0R` via `MediaStore` (zero storage permissions on API 29+) and 1-tap **Share QR Image** (`Intent.ACTION_SEND`, `image/png`) directly into Zalo chats.
   - Device-local saved default Bank & Account (`ZaxorPrefs.VIETQR_DEFAULT_BANK` / `VIETQR_DEFAULT_ACCOUNT`, strictly excluded from `SettingsBackup` / `.kxprof` exports for privacy).
   - Automatically upgrades `ZaloVietQrStudio`, `ZaloBillSplitterStudio` (itemized split summary on the PNG receipt card + auto-fallback to saved default STK), and `ChatEntityExtractor`'s 1-tap `VietQR` pill on detected bank account messages.
3. **Inline Vietnamese Money & Math Calculator in Chat Box ([`ZaloInlineCalculator.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloInlineCalculator.java), [`ZaloInlineCalcBar.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloInlineCalcBar.java), [`RichTextToolbar.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextToolbar.java)):**
   - Zero-allocation fast-path when no `=` character exists; triggers strictly on trailing `=<expr>` preceded by start-of-line or whitespace (rejects emoticons `=))`, `=D`, URLs `?a=100+200`, bare `=5`, division by zero).
   - Supports Vietnamese shorthand (`150k`, `3k5`, `1tr5`, `1cu2`, `2xi5`, `150kx3`), parentheses, and intuitive percentage discounts/markups (`500k-15%` -> `425.000đ`, `200k+8%` -> `216.000đ`).
   - Non-focusable floating Aurora glass pill above `ChatInputBar` with 1-tap **`= 480.000đ` (Insert)**, **`Kèm phép tính` (`150k*3+30k = 480.000đ`)**, and **`VietQR`** handoff opening a live scannable QR card for the exact computed VND amount.
   - Live toggle (`ZaxorPrefs.INLINE_CHAT_CALC`, portable in `SettingsBackup`, strictly gated under `FEATURE_RICH_TEXT` in `ZaxorSettingsPage` for Zero Dead Hub Controls).

## 2. Empirical Verification Matrix (Rule 17 Honest Statuses)

| Check / Gate | Status | Observed Evidence |
| :--- | :---: | :--- |
| `ZaloInlineCalcAndQrTest` (including independent ISO/IEC 18004 V1–V10 round-trip QR decode + GF(256) RS zero-syndrome check) | **PASS** | `BUILD SUCCESSFUL in 14s` — all `V1..V10` + real Vietcombank/MBBank EMVCo VietQR payloads decoded byte-for-byte with 0 RS syndrome errors |
| Full `:extensions:zalo:test`, `:patches:test`, `:patches:buildAndroid`, `:patches:checkAndroidApi` (API 26) & `:patches:generatePatchesList` | **PASS** | `BUILD SUCCESSFUL in 1m 6s` (`492/492` Zalo unit tests, `139/139` patch tests, `0` API 26 violations) |
| All Python CI Gates (`portfolio`, `provenance --strict`, `localization`, `translation`, `support_center`, `feature_gap`, `return_hooks`, `bytecode_safety`, `aurora_performance`) | **PASS** | `0` blockers, `0` warnings, `modified_by = 0`, `90` live patches, `releaseArtifact=13351443/83886080` bytes |
| Morphe CLI `--validate` on stock Zalo `26.12.01` (`zalo.apks`) + `dexdump -c` | **PASS** | `PATCH_EXIT=0` (`15/15` Recommended suites applied in `22.2s`), `DEX_CHECKED=8 DEX_FAIL=0`, `122.29 MB`, temp cleaned |
| Physical Device Live Smoke (`com.zing.zalo.clone`) | **NOT_RUN** | No ADB device currently attached (`adb devices` empty); `MANUAL_TEST_REQUIRED` / `REAL_DEVICE_TEST_REQUIRED` once device is reconnected |
