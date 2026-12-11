# KazeXor Sovereign — Active Blockers & External Dependencies (`BLOCKERS.md`)

> Every item below represents a verified external or governance boundary — zero local compilation, static gate, or real-APK `--validate` blockers remain.

## B01 — Upstream Google Heterodyne / MicroG-RE `7.5.0` Server-Side Gating for `Portrait blur` Models (Issue #66)
- **Type:** `EXTERNAL_UPSTREAM_DEPENDENCY` (non-blocking for `dev` release; keeps Issue `#66` open pending reporter test)
- **Observed Fact (Android 15 `49d8c506`):** After fixing MicroG-RE `phenotype.service.START` / `mdd.service.START` routing, stripping stock `PHENOTYPE_UPDATE_BROADCAST` receiver permission, and adding automatic cold-start bootstrap in `PhotosRuntime.java`, MicroG-RE `7.5.0` cleanly syncs `2,445` Heterodyne flags into `com.google.android.apps.photos.phenotype.xml` (`218,169` B). However, decoding public Heterodyne flag `3015` (`PersephoneFileGroupPopulator` MDD group list) shows:
  - Stock Google Photos + Play Services receives **27** flag IDs including `3016` (`portrait_segmenter`) and `3019` (`portrait_preprocessed_image`).
  - MicroG-RE `7.5.0` receives **17** flag IDs, omitting `3016` and `3019` because MicroG-RE's `PhenotypeSyncClient` sends `org.microg.gms.profile.Build` without Play Services device-tier/DroidGuard attestation (and on Clone installs, `com.google.android.gms.icing.mdd#com.google.android.apps.photos.x0r` returns `29503 Package not registered`).
- **Action:** Keep Issue `#66` open; request confirmation from `@dead-rabbi` on standard (non-clone) MicroG-RE after installing the new `dev` pre-release.

## B02 — 24–48 Hour Development Validation Window Before Next Stable Promotion
- **Type:** `GOVERNANCE_HOLD` (`AGENTS.md` Rule 29 / Morphe Administrator Requirement H)
- **Detail:** After publishing the `dev` pre-release containing `PhotosRuntime.scheduleMicroGPhenotypeBootstrap`, updated `PhotosMicroGNotice.java`, `NOTICE`, `README.md`, `docs/RELEASE_CHECKLIST.md`, and the Sovereign `engineering/` compliance ledgers, allow 24–48 hours on `dev` before merging the automatic `dev -> main` PR (unless explicitly promoted earlier by the maintainer).

## B03 — Rooted Device Test Environment Limitation (`49d8c506`)
- **Type:** `TEST_ENVIRONMENT_LIMITATION`
- **Detail:** Physical QA was executed on Xiaomi `22081212G` (Android 15 / SDK 35 / `arm64-v8a` / KernelSU) using isolated clone packages (`com.google.android.apps.photos.x0r` and temporary `com.zing.zalo.clone`) while leaving all 4 production stock apps untouched. Per `AGENTS.md` Rule 16, rooted-device testing does not independently prove non-root behavior on unrooted OEM devices or Android 17 (`SM-S916B`); non-clone Locket/Netflix runtime installs were skipped on `49d8c506` to avoid overwriting stock apps (verified instead via Morphe CLI `--validate`, `zipalign`, `apksigner verify`, and `dexdump -c` on all DEX files).

## B04 — Release Tooling `npm audit` High-Severity Advisories (`2` High, `0` Critical)
- **Type:** `UPSTREAM_TOOLCHAIN_ADVISORY` (non-blocking CI warning)
- **Detail:** `scripts/npm_security_gate.py` reports `critical=0, high=2, moderate=24, low=0` inside dev/release `semantic-release` transitive npm dependencies (zero runtime Android APK exposure). Tracked via Dependabot.

## B05 — Morphe Catalog Restoration / External Email Requires Owner Action
- **Type:** `REQUIRES_EXPLICIT_OWNER_APPROVAL`
- **Detail:** Per Master Spec Section 43 & 49, a concise English Morphe compliance confirmation email has been drafted in `engineering/MORPHE_COMPLIANCE_REPORT.md` and has **not** been sent externally. Morphe catalog indexing is not claimed until confirmed by Morphe administrators.
