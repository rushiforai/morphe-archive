## Summary / Tóm Tắt Thay Đổi

| Field | Details |
| :--- | :--- |
| **Target App(s) / Ứng dụng** | <!-- e.g. Instagram, Zalo, Messenger, Discord, CapCut, shared-ui --> |
| **Target Stock APK Version(s)** | <!-- e.g. 457.0.0.55.73, 26.12.01 (N/A for docs/CI) --> |
| **Change Type / Loại thay đổi** | <!-- `feat` / `fix` / `perf` / `docs` / `ci` / `chore` --> |
| **Related Issue(s) / Issue** | <!-- e.g. Fixes #29, Refs #20 --> |

## Root Cause & Implementation Details / Nguyên Nhân Gốc & Thiết Kế

<!-- Explain WHY this change is needed, the root cause (for fixes), and the architectural approach. -->

-

---

## Non-Negotiable Engineering & Security Invariants

- [ ] **100% Non-Root Production:** Zero `su`, Magisk/KernelSU/LSPosed/Xposed, `Runtime.exec`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE`
- [ ] **Policy & Fair-Play Compliant:** Preserves paid tiers (VIP/Pro/Nitro/Premium/Super/WARP+), Widevine DRM, Play Billing/Integrity, licensed watermarks, View-Once privacy, and fail-closed Chess.com live-match fair play
- [ ] **Zero Hardcoded Obfuscation:** Zero `LX/...`, `Lp/...`, or `0x7f......` hex resource IDs; structural fingerprints & dynamic resource lookup only
- [ ] **Bytecode, API 26+ & HBC98 Safety:** `RETURN_VOID` parameter hooks guarded (`ReturnVoidSafety` / `ReturnHookSafety` / entry capture), `invoke-static/range` where applicable, API 28–35+ calls outlined into `Api28`..`Api33`, Discord JS strictly 7-bit ASCII ES5
- [ ] **Reversible & Non-Blocking:** Every optional switch is wired end-to-end and cleanly restores stock behavior when toggled OFF; no synchronous disk I/O on Main Thread
- [ ] **Branch Target (`dev`-First):** This development PR targets **`dev`** (never direct development commits to `main`), and upstream PR contribution was considered where applicable
- [ ] **GPL-3.0 §7(b)/(c)/(e) Provenance:** All compatible upstream references credited with exact URL/commit in `NOTICE`, `docs/UPSTREAM.md`, and `THIRD_PARTY_NOTICES.md` (zero `NOASSERTION`/`NONE` code copied; no disguised rewrites)
- [ ] **Zero Sensitive Artifacts:** No APK/APKM/XAPK binaries, signing keystores, private keys, `.env` files, or secrets committed

---

## 3-Tier Verification Evidence / Bằng Chứng Kiểm Chứng

| Verification Tier | Result | Notes / Evidence |
| :--- | :---: | :--- |
| **Tier 1 — Gradle Build, Tests & AnimalSniffer API 26** | `[ ] PASS` | `./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon` |
| **Tier 2 — All 18 Automated CI Quality Gates** | `[ ] PASS` | `0` blockers, `0` strict warnings across all 18 scripts |
| **Tier 3 — Real Stock APK (`--validate`, `0 --force`) & `apksigner`** | `[ ] PASS / N/A` | *(Required when touching patches/extensions/UI)* |
| **Tier 3 — Dual-Device ART (`0 VerifyError`) & Live ON/OFF** | `[ ] PASS / N/A` | *(Physical ARM64 & genuine Non-Root `su = NO_SU`)* |

## Screenshots / Redacted Runtime Logs *(Optional)*

<!-- Attach UI screenshots or sanitized Logcat snippets here (verify zero PII/tokens). -->
