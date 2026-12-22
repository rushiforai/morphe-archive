## ✨ Tóm Tắt Thay Đổi / Summary

| Trường / Field | Chi Tiết / Details |
| :--- | :--- |
| **Ứng dụng / Target App(s)** | <!-- Ví dụ / e.g. Zalo, Messenger, Instagram, Locket, Spotify, shared-ui --> |
| **Phiên bản APK gốc / Stock APK Version(s)** | <!-- Ví dụ / e.g. 590.0.0.61.199, 26.12.01 (N/A nếu là docs/CI) --> |
| **Loại thay đổi / Change Type** | <!-- `feat` / `fix` / `perf` / `refactor` / `docs` / `ci` / `chore` --> |
| **Issue liên quan / Related Issue(s)** | <!-- Ví dụ / e.g. Fixes #204, Refs #198 --> |

## 🧠 Nguyên Nhân Gốc & Thiết Kế / Root Cause & Implementation

<!-- Giải thích LÝ DO cần thay đổi, nguyên nhân gốc (nếu sửa lỗi) và hướng triển khai. -->

-

---

## 🛡️ Bất Biến Kỹ Thuật & Bảo Mật / Engineering & Security Invariants

- [ ] **100% Non-Root Production:** Không dùng `su`, Magisk/KernelSU/LSPosed/Xposed, `Runtime.exec`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`
- [ ] **Tuân Thủ Chính Sách / Policy Compliant:** Không crack gói trả phí (VIP/Pro/Nitro/Premium/Super/WARP+), không phá Widevine DRM / Play Billing / Play Integrity, không phá View-Once hay cheat game
- [ ] **Zero Hardcoded Obfuscation:** Không hardcode `LX/...`, `Lp/...` hay hex ID `0x7f......`; chỉ dùng Fingerprint cấu trúc & tra cứu tài nguyên động
- [ ] **An Toàn Bytecode & API 26+:** Đã bảo vệ hook `RETURN_VOID` (`ReturnVoidSafety` / `ReturnHookSafety`), tách API 28–35+ vào lớp `Api28`..`Api33`
- [ ] **Smart Defaults & Zero Dead Controls:** Nút nổi `X0R` mặc định TẮT, mọi nút trong Aurora Hub đều khóa theo `isApplied(...)`/bitmask, công tắc hoàn nguyên sạch khi TẮT
- [ ] **Nhắm Đúng Nhánh `dev` (`dev`-First):** PR phát triển nhắm thẳng vào nhánh **`dev`** (không commit trực tiếp lên `main`)
- [ ] **Bản quyền & Ghi công GPL-3.0 §4/§5(a):** Giữ nguyên copyright/license gốc, ghi `Modified by` trên file phái sinh, và cập nhật `NOTICE` & `docs/provenance-registry.json`
- [ ] **Không Chứa Tệp Nhạy Cảm:** Không commit APK/APKM/XAPK, keystore, khóa riêng tư, `.env` hay token

---

## 🧪 Bằng Chứng Kiểm Chứng 3 Tầng / 3-Tier Verification Evidence

| Tầng Kiểm Chứng / Verification Tier | Kết Quả / Result | Ghi Chú / Evidence |
| :--- | :---: | :--- |
| **Tier 1 — Gradle Build, Tests & AnimalSniffer API 26** | `[ ] PASS` | `./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon` |
| **Tier 2 — Provenance & Automated CI Quality Gates** | `[ ] PASS` | `provenance_attribution_gate.py --strict` & CI gates = `0` blockers |
| **Tier 3 — Real Stock APK (`--validate`) & `apksigner`** | `[ ] PASS / N/A` | *(Bắt buộc khi sửa patches/extensions/UI)* |
| **Tier 3 — Non-Root Device Smoke & Live ON/OFF** | `[ ] PASS / N/A` | *(Thiết bị Android ARM64 Non-Root, `0 VerifyError`)* |

## 🖼️ Ảnh Chụp / Log Đã Che Bí Mật *(Tùy chọn / Optional)*

<!-- Đính kèm ảnh UI hoặc đoạn Logcat đã tẩy sạch PII/token tại đây. -->
