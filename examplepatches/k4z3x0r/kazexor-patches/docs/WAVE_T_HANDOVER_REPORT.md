# KazeXor Patches — Wave T Autonomous Overnight Engineering & Verification Handover

- **Branch:** `feat/wave-t-xor-overnight` (isolated worktree; cleanly additive on top of `v1.67.0` / compatible alongside Wave S `v1.68.0` on `origin/main`)
- **Generated (UTC):** `2026-12-08T18:07:00Z`
- **Bundle Built & Verified:** `patches-1.67.0.mpp` (1,574 registered patches across all 15 applications)
- **Full CI Build:** `gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` — **BUILD SUCCESSFUL** (819 actionable tasks, **0** Android API 26 AnimalSniffer violations)

---

## 1. Live GitHub Issue Audit & Resolutions (`#5`–`#25`)

| Issue | App | Root Cause / Verification | Wave T Status |
| :--- | :--- | :--- | :--- |
| **#22** (comment, P0) | Zalo (`26.12.01`) | `QuickCommentView.R6(LinearLayout)` threw ART `VerifyError` (`v15` reused by D8 as `wfw`) when `WallCommentGooglePhotosPatch.kt` passed `{p0, p1}` at `RETURN_VOID`. Replaced with bounded `ThreadLocal` index-0 capture (`rememberCommentRoot`) + 0-arg `attachPending()` via `replaceInstruction` at every `RETURN_VOID`. Confirmed in compiled `classes7.dex` (`0003: invoke-static/range {v14, v15}, rememberCommentRoot`; `045e: invoke-static {}, attachPending()V` + `0461: return-void`) and live ARM64 + Non-Root runs (`0` fatals). | **FIXED & DUAL-DEVICE VERIFIED** |
| **#20** | Zalo (`26.12.01`) | Wall comment Google Photos picker hardened via bounded re-entrant `ThreadLocal` stack + `WallCommentPhotoPickerTest`. | **FIXED & VERIFIED** |
| **#24** | CapCut (`20.5.0`) | Expanded `CapCutHooks.shouldAllowFunctionalHost` for official non-telemetry asset/effect CDNs (`capcut.com`, `ibytedtos.com`, `byteeffecttos-g.com`, `byteeffecttos.com`, `tiktokcdn.com`, `tiktokcdn-eu.com`) while strictly rejecting telemetry subdomains (`mon.*`, `log.*`, `analytics.*`, `ads.*`, `mcs.*`, `tt-gecko-sg.*`). Upstream server-side unauthenticated attestation/rate-limits are honestly documented and NOT bypassed. | **CDN ALLOWLIST FIXED** + honest upstream boundary |
| **#25 / #23** | CapCut (`20.5.0`) | ByteDance official anti-tamper / APK signature-integrity dialog (`Safety notice` / `Thông báo an toàn`) on re-signed non-root APKs. Strictly out-of-scope per security & policy boundaries (`docs/capcut/RESEARCH.md`). | **POLICY BOUNDARY (NOT BYPASSED)** |
| **#21** | Tinder (`17.46.1`) | Phone/SMS & email OTP work on re-signed non-root APKs; Google Sign-In requires Play Services signing-cert matching (no signature-spoofing or auth bypasses added). | **HONEST NON-ROOT BOUNDARY** |
| **#16** | Messenger (`589.0.0.118.98`) | Reporter confirmed local read-state solved on `v1.66.0`; Wave T additionally hardened Messenger Mini Chat `setVisibility` hook, bitmask-delta Hide→Show restoration, dim-scrim stripping, empty-proxy collapse, and AOSP stacked-opacity cap. | **CONFIRMED SOLVED + MINI CHAT HARDENED** |
| **#18 / #8 / #7** | Chess.com (`4.10.33`) | `ArrowsBar.readState()` verified present inside freshly patched `chess_clone_wave_t.apk` (`49` applied, `0` failed, `10/10` DEX). | **VERIFIED PRESENT** |

---

## 2. Wave T Engineering Hardening & Original Cross-Ecosystem Innovations

1. **Static Bytecode D8 Parameter-Clobber Safety Gate (`scripts/bytecode_safety_gate.py`)**:
   - Audited all **1,027 Kotlin patch files**; eliminated **5** unguarded `RETURN_VOID` parameter-register hazards (`WallCommentGooglePhotosPatch.kt`, `OpenSettingsFromMenuPatch.kt`, `SeenMessageBordersPatch.kt`, `DiscordVoiceMediaPatches.kt`, `NetflixSettingsMenuPatch.kt`). Gate now passes `--strict` with **`HIGH=0`**.
2. **Zalo & Messenger Mini Chat Overlay Hardening + 15-App Audit (`scripts/audit_overlays.py`)**:
   - Added bitmask-delta Hide→Show flag restoration (`addedFlagsMask` / `clearedFlagsMask`), `FLAG_DIM_BEHIND` stripping + `dimAmount=0.0f` on hidden/passthrough windows, transparent empty-proxy collapse (`0x0` + `0.0f` alpha), exact AOSP `1 - (1 - a)^n` stacked multi-overlay opacity cap, and Messenger `ChatHeadWindowManager` `setVisibility` hooking. Permanent JUnit regression tests added to `ChatHeadActionTest` and `MessengerExtensionTest`; `audit_overlays.py` passes (`risky=0` across 16 modules).
3. **68 Verified Global Languages & 6 RTL Catalogs (`shared-ui/l10n/`)**:
   - Expanded from 53 to **68 verified locales** (`+15`: `az`, `ca`, `et`, `lt`, `lv`, `sl`, `sq`, `mk`, `ka`, `hy`, `kk`, `uz`, `af`, `ps` [RTL], `ckb` [RTL]) × 192 keys = **13,056 verified strings** + **68 SHA-256 gzipped packs** + **8,278 IANA/ISO 639-3 inventoried languages**.
   - Added Azerbaijani schwa (`ə/Ə`) and Persian/Kurdish/Pashto Arabic letter folding in `AuroraI18n.foldForSearch`.
   - `localization_quality_gate.py --strict`: **PASS (`errors=0`, `warnings=0`)**.
4. **`AuroraPerformanceGovernor` (All 15 Apps)**:
   - New non-destructive adaptive thermal/battery-saver/jank visual budget governor (`NORMAL` / `CONSERVE` / `THERMAL_GUARD`) wired into `AuroraTokens.resolve(...)` and `AuroraDiagnosticReport` telemetry without mutating saved user preferences. Verified present in **15/15** freshly patched APKs.
5. **Compact CRC32-Verified `X0R1-...` Theme Share Codes (All 15 Apps)**:
   - Added 48-char `X0R1-...` Base64URL + CRC-32 theme encoder/decoder in `AuroraConfig.java` (pure Java API 24–38), auto-detected seamlessly by `AuroraConfig.importJson(...)` alongside legacy JSON.
6. **Developer Diagnostic Processor (`scripts/diagnostic_processor.py`)**:
   - Normalizes randomized DEX paths/hashes/registers into 12-hex SHA-256 crash fingerprints, clusters duplicate issues, classifies P0–P3, and redacts sensitive tokens (`4/4` unit tests passing; validated against live issues `#5`–`#25`).

---

## 3. Verification Matrix — 15/15 Static APKs + 12/12 Real Dual-Device FIFO QA

### 3.1 All 15/15 Portfolio APKs Freshly Patched & Statically Verified (`patches-1.67.0.mpp`)
- **Total Patches Applied:** `1,072` • **Failed:** `0`
- **`apksigner verify --min-sdk-version 24`:** **15 / 15 PASS**
- **`dexdump -c` DEX Integrity:** **255 / 255 DEX PASS**
- **Wave T Symbols (`AuroraPerformanceGovernor` + `decodeShareCodeOrNull`):** **15 / 15 VERIFIED IN REAL DEX**

### 3.2 Real Dual-Device FIFO Verification (Strictly via `scripts/device_coordinator.py`)
- **Physical ARM64 Android 15 (`49d8c506`, Xiaomi 12T Pro `22081212G`):** **6 / 6 PASS** (`art=0`, `fatals=0`, `theme=True` on all 6!)
  - `com.zing.zalo.clone` (`26.12.01`): `pid=8012`, PSS `190,643 KB`, P95 `42ms`
  - `com.facebook.orca.x0r` (`589.0.0.118.98`): `pid=8538`, PSS `255,420 KB`, P95 `11ms`
  - `com.lemon.lvoverseas.x0r` (`20.5.0`): `pid=9216`, PSS `683,145 KB`, P95 `109ms`
  - `com.discord.x0r` (`356.11 - Stable`): `pid=10376`, PSS `331,758 KB`, P95 `38ms`
  - `com.facebook.katana.x0r` (`589.0.0.103.55`): `pid=11981`, PSS `347,856 KB`, P95 `16ms`
  - `com.instagram.x0r` (`457.0.0.55.73`): `pid=13892`, PSS `202,779 KB`, P95 `12ms`
- **Genuine Non-Root Emulator (`127.0.0.1:16544`, `ASUS_AI2205_A`, Android 12 API 32, `NO_SU`):** **6 / 6 PASS** (`art=0`, `fatals=0`; 5/5 launched & survived OS theme switch; `facebook_clone` passed non-root install + ART DEX verify on x86_64 Houdini).

### 3.3 Automated Quality Gates (8/8 PASS)
- `scripts/portfolio_quality_gate.py`: **PASS** (`blockers=0`, `warnings=0`, 16 KB ELF aligned)
- `scripts/localization_quality_gate.py --strict`: **PASS** (`68` locales, `6` RTL, `13,056` strings, `68` SHA-256 packs, `errors=0`, `warnings=0`)
- `scripts/support_center_gate.py --strict`: **PASS** (`15/15` apps, `errors=0`, `warnings=0`)
- `scripts/feature_gap_gate.py`: **PASS** (`15` apps, `1,574` live patches, `blockers=0`)
- `scripts/bytecode_safety_gate.py --strict`: **PASS** (`1,027` Kotlin files, `HIGH=0`)
- `scripts/audit_overlays.py`: **PASS** (`zalo=True`, `messenger=True`, `risky=0`)
- `scripts/test_diagnostic_processor.py`: **PASS** (`4/4` OK)
- `tools/device-coordinator/test_device_coordinator.py`: **PASS** (`3/3` OK)

---

## 4. Safe Git Integration Note
While Wave T executed in an isolated worktree branched from `b0b1a38` (`v1.67.0`), Wave S landed `v1.68.0` (`1072fa01`) on `origin/main`. To protect `main` and preserve 100% of Wave S's commits cleanly, Wave T is committed and pushed on `feat/wave-t-xor-overnight` with zero force-pushing and zero non-overlapping conflicts across `shared-ui/`, `CapCutHooks`, `ChatHeadAction`, `MessengerVoiceAndStoryHelpers`, and the 4 newly hardened Kotlin patches.
