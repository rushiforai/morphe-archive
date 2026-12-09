# CapCut X0R (`com.lemon.lvoverseas`) — Verification & Test Results

> **Target Stock APK:** `com.lemon.lvoverseas` `20.5.0` (`versionCode 20501600`, `minSdkVersion 23`, `targetSdkVersion 36`, official cert `6f33fd44...db31`)

## 1. Automated Unit, Bridge & Policy Gates
- `:extensions:capcut:test` — **PASS** (`CapCutExtensionLogicTest`: PBKDF2-100k PIN lock, settings persistence, draft notes vault, link sanitizer, audio controller)
- `:patches:test` — **PASS** (`CapCutExtensionSyncTest` + `ExtensionBridgeVerificationTest` `16/16` `.mpe` bundles)
- `:patches:checkAndroidApi` — **PASS** (AnimalSniffer Android API 26, `0` violations)
- `scripts/support_center_gate.py --strict` — **PASS** (`15/15` apps verified)
- `scripts/portfolio_quality_gate.py --strict-warnings` — **PASS** (`0` blockers, `0` warnings)

## 2. Live Stock APK Patching & Static Integrity (`20.5.0`)
- Verified via Morphe CLI `--validate` with **ALL 44/44** CapCut patches enabled (default + opt-in + side-by-side clone `com.lemon.lvoverseas.x0r`), `apksigner verify --min-sdk-version 24` (`RC=0`), `aapt2 dump permissions` (`0` forbidden permissions), Aurora X0R v3.5 `6/6` marker check, and `dexdump -c` across **50/50** root DEX files (`328.32 MB`, SHA-256 `030D8A3C6E6B0AF85C125E1702A1AE662E5A03216AAFC80A86F2842C0855DB2D`).
- **Dual-Device FIFO E2E PASS (`docs/registries/release-validation.json`):**
  - Physical Xiaomi 12T Pro ARM64 Android 15 (`49d8c506`): `install=0` (`43.0s`), `ART=Success`, live `pid=6282`, live OS Light/Dark theme switch `survived_os_theme_switch=True`, `0` fatals (`0` VerifyError, stock apps untouched).
  - Genuine Non-Root Android 12L (`127.0.0.1:16544`, `SU=NO_SU`): `install=0` (`20.4s`), `ART=Success`, live `pid=21384`, live OS Light/Dark theme switch `survived_os_theme_switch=True`, `0` fatals.
- **Independent Round 3 Audits:** `security-auditor` (**VERDICT: PASS**, `0C/0H/0M/0L`, 100% policy/non-root purity) + `code-reviewer` (**VERDICT: APPROVE**, `0P0/0P1/0P2/0Nits`).
