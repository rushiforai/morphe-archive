# Pre-release checklist

- Select the Node.js version in [`.nvmrc`](../.nvmrc), run `npm ci --ignore-scripts --include=dev`, then `npm test` and `python3 scripts/npm_security_gate.py --out build/npm-audit-report.json`. Resolve all findings, including indirect development dependencies. An unavailable audit service also blocks publication.
- Run the [catalog and documentation checks](PATCHES.md#maintainers) and the [CI suite](../.github/workflows/ci.yml) on the exact candidate revision.
- Check the selected package versions, test affected behavior on supported hardware, and record skipped tests and unresolved reports separately.
- Confirm the release job still targets the tested branch tip. Queue releases together because the main workflow also updates dev.
- Compare the generated app list, release notes, bundle manifest and tag. Remove notes for features dropped before publication.
- Verify the published asset digest and GitHub attestation. Keep the prior verified release for [rollback](CANARY_AND_ROLLBACK.md).
- Promote through a reviewed dev-to-main pull request. Recheck the promotion head before merging.

## Release tooling

The [release workflow](../.github/workflows/release.yml) runs the locked [semantic-release core runner](../scripts/release.mjs). The [plugin list](../.releaserc) targets GitHub Releases and Gradle. The [bundle plugin](../scripts/release-bundle.mjs) prepares the catalog, checks the versioned artifact, runs Gradle publication and updates the download manifest after the GitHub upload. A stable release also syncs main to dev without force-pushing. If a branch has advanced, resolve any conflicts before retrying.

### Development bundles

Every validated update to the current tip of `dev` triggers a versioned MPP prerelease, including documentation, tooling, layout changes and unprefixed commits. A push with several commits produces one bundle. If a newer push supersedes a queued build, the newer build includes those changes. Existing major and minor release rules still apply. The stable branch keeps its existing release rules.

Use the [live dev manifest](https://raw.githubusercontent.com/k4z3x0r/kazexor-patches/dev/patches-bundle.json) in Morphe. The workflow updates it after GitHub publishes the MPP and verifies its digest. The manifest inside a source tag can still point to the previous release. Retrying a run with only generated release metadata does not create another version. Explicit CI or release skip markers remain effective.

## Historical verification record

The following results describe the December 11 cycle only. Use the [live catalog](../PATCHES.md) for current support.

> **Verification Cycle:** **4-App Release (`v1.99.x / dev`, historical snapshot)** (`71` Curated Flagship Suites across **4 Apps / 4 Package Channels / 4 Extension Modules + `shared-ui` + `native/kxguard/`**, consolidated from `363` micro-patches with `0` feature loss)  
> **Verification Date:** `2026-12-11 (UTC+7)`  
> **Retained Applications:** **Zalo** (`com.zing.zalo`, `20p` flagship / `141 -> 20` + 8 exclusive VN studios), **Google Photos** (`com.google.android.apps.photos`, `19p` flagship / `38` live controls), **Locket Widget** (`com.locket.Locket`, `18p` flagship / `132 -> 18`, `130` live controls), **Netflix** (`com.netflix.mediaclient`, `14p` flagship / `71 -> 14`, `70` live controls)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) · [`docs/compatibility/version-sources.json`](compatibility/version-sources.json) · [`engineering/VERIFICATION_LEDGER.json`](../engineering/VERIFICATION_LEDGER.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** Local `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon --console=plain` **PASS** (`BUILD SUCCESSFUL`, `210/210` tasks, **`0` AnimalSniffer API 26 violations**, `AuroraProWeaponsTest`, `ExtensionBridgeVerificationTest`, `PatchNameOriginalityTest` (`0/71` exact patch-name collisions across 332 tracked external repos, `0` raw reflection), `ZaloExtensionSyncTest` (`20` flagship suites), `ZaloExclusiveStudiosTest` (`8/8` engines), `ExtensionSyncTest` (`18` Locket suites / `132` modules), `NetflixExtensionSyncTest` (`14` Netflix suites / `71` modules), `PhotosExtensionSyncTest`, and `PatchTest` PASS).
- **Automated CI Gates (19/19 PASS):** `portfolio_quality_gate --strict-warnings` (`prod_files=847`, `secret_files=1390`, `so_16kb=1/1`, `blockers=0`, `warnings=0`), `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`4/4` channels, `71` flagship suites), `patch_health_report`, `support_center_gate --strict` (`4/4`), `feature_gap_gate --strict` (`4` apps, `71` live suites, `244` external candidates, `0` blockers), `verify_return_hooks_audit --strict` (`402` Kotlin files, `0` unguarded HIGH-risk), `provenance_attribution_gate --strict` (`sources=843`, `modified_by=0`, `patches=71`, `errors=0`, `warnings=0`), `aurora_performance_gate` (`patches-1.99.1.mpp` `10,712,430` B / `83,886,080` B), `audit_overlays` (`4/4` modules, `0` risky), `upstream_version_watch.mjs`, and all 7 Python unit-test suites (`36/36`) **PASS**.
- **Real-APK Morphe CLI `--validate` (4/4 APPS PASS) & Physical Android 15 Verification:**
  - **Zalo (`26.12.01`):** Morphe CLI `--validate -e "Side-by-side app clone"` **PASS** (`16/16` applied, `4` opt-in skipped, `0` failed, `20.5s`); `zipalign -p 4` + `apksigner verify` v3 **PASS** (SHA-256 `847C964D35C9B2EDE21F002E7503835241DBA11AD4C17F024237362FF4CC25F8`); Xiaomi `49d8c506` ART `compile -m verify` **PASS**, cold start `648ms` (`PID=10480`, `PID_ERRS=0`). Authenticated Hub walkthrough `MANUAL_TEST_REQUIRED`.
  - **Locket Widget (`1.247.3`):** Morphe CLI `--validate` **PASS** (`16/16` applied, `2` opt-in skipped, `0` failed, `3.7s`).
  - **Netflix (`9.95.0`):** Morphe CLI `--validate` **PASS** (`12/12` applied, `2` opt-in skipped, `0` failed, `14.0s`).
  - **Google Photos (`8.3.0.1035852144`):** Morphe CLI `--validate -e "Install beside stock Photos (Clone)"` **PASS** (`16/16` applied, `3` opt-in skipped, `0` failed, `12.8s`); live hardware walkthrough recorded in [`docs/photos/TEST_RESULTS.md`](photos/TEST_RESULTS.md).
  - Full verification ledger: [`engineering/2026-12-11-all4-71-flagship-aurora-v5-pro-weapons-checkpoint.md`](../engineering/2026-12-11-all4-71-flagship-aurora-v5-pro-weapons-checkpoint.md).
- **Portfolio & Compiled `.mpp` Integrity:** Permanently removed 45 legacy/overlapping community apps (`v1.93.0`–`v1.96.0`), zero prebuilt third-party binaries (`libkxguard.so` built from `native/kxguard/`), `0` hardcoded R8 class pins across all 4 apps, and `0` removed-app entries present in the compiled `.mpp` artifact.
