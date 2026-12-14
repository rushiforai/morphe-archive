# Engineering Checkpoint — Portfolio Hardening & 5-Phase Execution (2026-12-14)

- **Branch:** `dev` (synced from `1bac3dcc` prior to hardening commit)
- **Trigger Report:** `engineering/2026-12-14-portfolio-review-00594b88.md`
- **Portfolio Totals (Compiled & Verified):** **9 applications / 815 unique modular patches** (`modified_by=0`, `0` external name collisions, `0` hardcoded R8 pins)

## Phase 1 — Security, Feedback Gateway, CI/CD & Metadata Sync (`PASS`)
1. **Cloudflare Feedback Worker (`feedback-worker/worker.js`, `feedback-worker/worker.test.mjs`):**
   - Added `redactPublicText(...)` and `buildPublicIssuePayload(...)` to strip PII/secrets (emails, phones, Bearer/Basic/JWT/PAT tokens, auth/cookie/password key-values) and **remove reporter `contact` completely** from public GitHub Issues (retained only in private maintainer Telegram alerts).
   - Added `preview: true` dry-run mode returning the exact redacted public Issue payload with zero outbound calls and zero dedup side effects.
   - Fixed false-positive HTTP 200 / dedup poisoning: `selfDupKey` is written **only after** at least one configured target confirms delivery; when all configured targets return 503/fail, Worker returns HTTP `503` (`ok: false, error: "delivery_failed", retryable: true`) so retries succeed once upstream recovers.
   - Verification: `node feedback-worker/worker.test.mjs` — **11/11 PASS**.
2. **NPM Security Gate (`scripts/npm_security_gate.py`):**
   - Rejects `npm audit --json` error payloads (`ENOTFOUND`, network failure) and missing/empty `metadata.vulnerabilities` counts with exit code `2` instead of falsely reporting `0` vulnerabilities.
   - Verification: `python scripts/npm_security_gate.py --out build/npm-audit-report.json` — **PASS** (`critical=0, high=2, moderate=24, low=0`).
3. **Release Workflow Gate (`.github/workflows/release.yml`):**
   - Restricted `push` trigger to `[main, dev]`, added read-only `pre-release-gates` job (Python static/security/provenance gates + Worker tests + `:patches:test`) as a mandatory prerequisite (`needs: [pre-release-gates]`) before exposing `MORPHE_SIGNING_KEY` and `contents: write` to `release`.
   - Verification: `python scripts/test_workflow_dispatch_security.py` — **PASS**.
4. **9-App Gate Coverage & Compiled Metadata Sync:**
   - Expanded `scripts/support_center_gate.py` to require all **9/9 apps** (`fblite`, `instagram`, `locket`, `maps`, `messenger`, `netflix`, `photos`, `spotify`, `zalo`), catching and fixing missing `AuroraI18n.applyLayoutDirection(...)` RTL wiring in `FbLiteSettingsDialog.java` and `InstagramSettingsDialog.java`.
   - Upgraded `ExtensionBridgeVerificationTest.kt` to verify all **9 named `.mpe` modules** explicitly instead of `size >= 4`.
   - Regenerated `patches-list.json` via `.\gradlew.bat :patches:generatePatchesList --no-daemon` (**815 patches / 9 apps**), synced `docs/FEATURE_GAP_MATRIX.json` (Netflix consolidated names & count `50`), `README.md` (badges, highlights & counts), `engineering/APPLICATION_REGISTRY.json`, `PatchNameOriginalityTest.kt` (`815`), and `PhotosExtensionSyncTest.kt` (`stock`).

## Phase 2 — Real-Device Audit Status (`PARTIAL / NON_ROOT_REAL_DEVICE_TEST_REQUIRED`)
- **Attached Device Observed:** `49d8c506` (`Xiaomi 22081212G`, Android `15` / API `35`, `arm64-v8a`), `/system/bin/su` present (rooted).
- **Important Governance Note (Rule 15 & Rule 16):** Because `49d8c506` is rooted and currently holds earlier-bundle clone installs, live end-to-end feature verification of the new `dev` `.mpp` bundle across all 9 apps on a **stock non-root** device remains **`REAL_DEVICE_TEST_REQUIRED`** (priority: Zalo, Spotify, Maps, Locket).

## Phase 3 — Performance, Stability & Correctness Fixes (`PASS` in Unit Tests)
1. **Google Photos (`extensions/photos/.../PhotosBackupHealthMonitor.java`):**
   - Selects the single most recently modified readable `gphotos*.db` instead of summing across multiple account DBs; clears `sLastCloudBackupCount` when no DB is readable.
   - `queryRemoteMediaCounts(...)` preserves valid empty `[0, 0]` results from the primary `WHERE state = 0` + `DISTINCT dedup_key` query and only falls back on `SQLiteException` schema mismatch.
2. **Netflix (`NetflixPlayerToolbox.java`, `NetflixTraktScrobbler.java`, `NetflixAiSubTranslator.java`, `NetflixWaveZTest.java`):**
   - Replaced hardcoded 60-minute `posMs / 36000.0` math with real playback duration (`computeScrobbleProgressPercent(posMs, durationMs)`) and active title resolution (`nf_last_title`, `nf_last_duration_ms`).
   - Added Trakt credential verification (`verifyCredentialsAsync` via `/users/settings`, `nf_trakt_verified` flag) and bounded single-thread daemon executor.
   - Replaced unbounded per-cue thread creation in `NetflixAiSubTranslator` with a bounded 2-worker `ThreadPoolExecutor` (`DiscardOldestPolicy`), in-flight deduplication, bounded exponential retry backoff (no permanent `""` cache poisoning), stale-cue check, and explicit external-API privacy disclosure.
3. **Instagram (`patches/.../InstagramWave4SystemAndApkPatches.kt`):**
   - Added Android-API-26-safe magic-byte format detection (PNG/WebP) + PNG `IHDR` dimension validation (`48..4096`) and extension-safe replacement so PNG bytes are never written into `.webp` targets (or vice versa).
4. **Locket 2.2.3 (`extensions/locket/.../LocketNative223ConfigBridge.java`):**
   - Added `android_location_caption_recaptcha_enabled` -> `"false"` under `FIX_WEATHER_LOCATION_OVERLAYS`.

## Phase 4 — Aurora UI & Localization Audit (`PASS` Static/Gates; Human Locale Review Open)
- `support_center_gate.py --strict`: **PASS (9/9 apps, RTL + 248 locales + redaction + Support Center)**.
- `localization_quality_gate.py --strict`: **PASS (248 offline locales, 17 RTL, 50,592 strings, 0 errors/warnings)**.
- `translation_review_gate.py`: **PASS** (`invalid_records=0`; `human_unreviewed=245` locales remain tracked for ongoing native-speaker review).

## Phase 5 — Verification Matrix & 24–48h Dev Soak Policy
| Check | Status |
| :--- | :--- |
| `.\gradlew.bat :patches:checkAndroidApi` (AnimalSniffer API 26) | `PASS` |
| `.\gradlew.bat :patches:test` (166/166, 9 `.mpe`, 815 names) | `PASS` |
| `.\gradlew.bat :extensions:{zalo,locket,maps,spotify,messenger,instagram,fblite,netflix,photos}:test` | `PASS` |
| `portfolio_quality_gate.py --strict-warnings` | `PASS` (`blockers=0, warnings=0`) |
| `provenance_attribution_gate.py --strict` | `PASS` (`modified_by=0, patches=815`) |
| `support_center_gate.py --strict` (9/9 apps) | `PASS` |
| `feature_gap_gate.py --strict` | `PASS` (`blockers=0, warnings=0`) |
| `verify_return_hooks_audit.py --strict` | `PASS` |
| `localization_quality_gate.py --strict` | `PASS` |
| `npm_security_gate.py` | `PASS` (`critical=0`) |
| `node feedback-worker/worker.test.mjs` (11/11) | `PASS` |
| `test_workflow_dispatch_security.py` | `PASS` |
| Non-root Physical Device End-to-End Smoke (9 apps) | `REAL_DEVICE_TEST_REQUIRED` |

**Release Policy:** Publish `dev` pre-release from this verified commit, monitor for **24–48 hours** (collecting physical-device feedback on Zalo, Spotify, Maps, Locket, Photos, Netflix, Instagram, Messenger, FbLite), and only promote `dev -> main` after soak validation passes.
