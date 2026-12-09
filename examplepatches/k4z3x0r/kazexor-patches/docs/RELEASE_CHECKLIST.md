# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Unified Wave P + Wave Q + Wave R + Wave S — Ultimate Master Edition** (`1,749` Live Verified Non-Root Patches across **22 Apps / 23 Extensions**, **Aurora X0R v4.0**: **80 Global Languages + 8 RTL = `15,360` Verified Strings**, WCAG 2.2 AA Triple Round 2 Approved, Google Photos Zero-Scratch ART Fix, SoundCloud `WholeCoverPlayerPatch` ART Fix, Tinder #21 GmsCore + Login Helper, Zalo #22 ART Fix, CapCut #24 Helios CDN Fix, Wave Q Zero-Fake-Switch Discord/FB/IG Upgrades, & Permanent `scripts/art_verify_gate.py`)  
> **Verification Date:** `2026-12-09 (UTC+7)`  
> **Overall Release Readiness:** **GO / VERIFIED**

---

## 1. Automated Static, Build, Unit-Test & API Gates (All 8 / 8 Strict Gates + Full Gradle PASS)

| Gate | Command / Tool | Observed Result | Status |
|---|---|---|---|
| **Global 80-Language Localization & 8-RTL Gate** | `python scripts/localization_quality_gate.py --root . --strict` | **`80 locales (8 RTL: ar,ckb,fa,he,ps,sd,ur,yi) × 192 keys = 15,360 verified strings`**, `deliverables=14/14`, `packs_sha256=80`, `threads_tsv=11`, `errors=0`, `warnings=0` | **PASS** |
| **In-App Support Center & 22-App Coverage Gate** | `python scripts/support_center_gate.py --root . --strict` | **`22/22 apps verified`** (Support Center + 80-Language Picker + 8 RTL + Redaction + Truthful Unconfigured Telegram), `errors=0`, `warnings=0` | **PASS** |
| **Executable Feature Gap & Candidate Accountability Gate** | `python scripts/feature_gap_gate.py --root . --strict` | **`apps=22`, `live_patches=1,749`, `candidates=1,871`** (`0` unresolved), positive GPL-3.0 SPDX allowlist & `NOTICE` verification, `blockers=0`, `warnings=0` | **PASS** |
| **Automated Quality, Non-Root, Secret & 16 KB ELF Gate** | `python scripts/portfolio_quality_gate.py --root . --strict-warnings` | `so_16kb=1/1`, zero root/hidden-API/forbidden perms, `blockers=0`, `warnings=0` | **PASS** |
| **Discord ES5 / Strict-Mode / ReDoS Unit Tests** | `node scripts/test_discord_bootstrap.mjs` | All assertions green (incl. Wave M/O/S/Q real hooks, wordMute/lastSeen LRU, frozen strict-mode & ReDoS guards) | **PASS** |
| **Device Coordinator FIFO Queue Unit Tests** | `python scripts/test_device_coordinator.py` | `8 / 8` OK | **PASS** |
| **Automated Crash Triage Engine Tests** | `python scripts/test_crash_triage_engine.py` | `6 / 6` OK | **PASS** |
| **Full Multi-Module Gradle Tests, BuildAndroid & AnimalSniffer API 26** | `.\gradlew.bat --no-daemon test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` | **BUILD SUCCESSFUL (`1,169` actionable tasks)** — all **23 extension modules** + `shared-ui` (`AuroraDesignSystemTest` 80-locale/8-RTL/WCAG/Redactor) + `:patches:test` (`ExtensionBridgeVerificationTest` 23/23 `.mpe`) PASS, **`0` AnimalSniffer API 26 violations** | **PASS** |

---

## 2. Independent Specialist Reviews (Triple Round 2 Unanimous Sign-Off)

| Specialist | Scope Audited | Verdict |
|---|---|---|
| **Independent `code-reviewer`** | Full Wave P diff (`shared-ui`, Photos, CapCut, Tinder, Zalo #22, Messenger Mini Chat, `art_verify_gate.py`) | **Round 2: `APPROVE`** (`0 P0 / 0 P1`) |
| **Independent `security-auditor`** | Non-root purity, Smali escaping, GmsCore vendor allowlist, ZIP canonical-root symlink defense, `AuroraRedactor`, `art_verify_gate.py` input validation | **Round 2: `PASS`** (`0C / 0H / 0M`) |
| **Independent `accessibility-auditor`** | WCAG 2.2 AA contrast (`5.11:1–10.27:1`), `48dp` targets, semantic `contentDescription`, keyboard focus rings, TalkBack traversal & 8-RTL mirroring | **Round 2: `APPROVED`** (`0 P0 / 0 P1`) |

---

## 3. FIFO-Coordinated Dual-Device E2E & Permanent Strict ART `dex2oat` Verification

Exclusive device locks acquired, heartbeated, and released cleanly via `scripts/device_coordinator.py`:
- **Physical ARM64 Android 15 (`49d8c506`, Xiaomi 12T Pro, API 35):** **`16 / 16` Wave P signed APKs PASS (100%)** — `art_verify_gate_pass=true` (`hard_errors=0`), `fatals=0`, live PIDs verified across Zalo (`#22` ART fix), Tinder (`46/46` & `#21` GmsCore `47/47`), Google Photos (zero-scratch ART fix `pid=29358`), CapCut (`pid=29685`), Messenger (`pid=30629`, `0` modal blockers), Discord, Instagram, Facebook, Maps, Spotify, Netflix, Locket, SoundCloud, Chess.com, Threads — plus Wave P 7-app expansion verified (`Gboard`, `WhatsApp`, `YouTube Kids`, `YouTube TV`, `YouTube TV Android TV`) and Wave Q (`Zalo`, `Discord`, `Facebook`, `Instagram`, `Messenger`). All personal stock apps untouched.
- **Genuine Non-Root Android 12L (`127.0.0.1:16544`, `SU=NO_SU`):** **0 fatals across ALL 16/16 Wave P APKs** — including live ART-verified `photos_clone` (`art_gate=PASS`, `hard_errors=0`, `pid=19516`, `0.0%` jank), `tinder_gmscore_clone` (`art_gate=PASS`, `pid=19244`, `0.0%` jank), `zalo_clone`, `capcut_clone`, `messenger_clone`, `discord_clone`, `instagram_clone`, `netflix_std`, `locket_std`, `chess_std`, `threads_clone`, and rebuilt `soundcloud_std` (`WholeCoverPlayerPatch` D8 `p0`-reuse ART fix -> `art_gate=PASS`, `hard_errors=0`, `pid=22968`, `0.0%` jank). *(Forensic audit confirmed the 3 x86_64 `dex2oat32` warnings in `facebook_clone` `X.0ZEe.A02`, `maps_clone` `cog.a`/`rio.k`, and `spotify_clone` `p.gno1.<init>` contain `0` KazeXor/ungoogled hooks — untouched stock bytecode, and all 3 pass `art_gate=PASS` + live PID on native ARM64 Android 15 `49d8c506`.)*

---

## 4. Git, Release & Remote CI Checklist
- [x] Linear commit cleanly atop latest `origin/main` (`61bf5a34`, `v1.71.0`); `gradle.properties` left untouched so semantic-release auto-cuts `v1.72.0`.
- [x] Zero scratch scripts, temporary APKs, or untracked directive files committed.
- [x] All 21 Section-69 JSON registries refreshed under `docs/registries/*.json`.
- [x] Remote GitHub Actions (`CI`, `CodeQL`, `Release`) verified green post-push.
