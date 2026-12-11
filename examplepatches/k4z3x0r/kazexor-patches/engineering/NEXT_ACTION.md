# Next Actionable Engineering Tasks (`NEXT_ACTION.md`)

1. **Observe `dev` Pre-Release Validation Window (24–48h):**
   - Monitor GitHub Issues (especially `#66` follow-up from `@dead-rabbi`) and GitHub Actions on `dev` until the `earliest_stable_promotion_utc` timestamp recorded in [`engineering/RELEASE_STATE.json`](RELEASE_STATE.json).
2. **Promote Automatic `dev -> main` PR After Validation Window:**
   - Verify the automatic `dev -> main` PR head SHA matches the verified `dev` pre-release commit, confirm all required CI/CodeQL checks are green, merge using `--match-head-commit` / expected-head-SHA protection, verify the stable tag, `.mpp` SHA-256, and `gh attestation verify` post-release.
3. **Owner Review & Optional Dispatch of Morphe Compliance Email:**
   - Review the draft confirmation email in [`engineering/MORPHE_COMPLIANCE_REPORT.md`](MORPHE_COMPLIANCE_REPORT.md) and send manually only when approved by the repository maintainer.
4. **Optional Non-Root Hardware Matrix Expansion:**
   - Execute non-root stock-device verification for Locket Widget (`1.247.3`) and Netflix (`9.95.0 build 3 74836`) on a dedicated non-root test device without personal accounts so runtime QA covers non-clone installs without displacing user apps.
5. **Follow-Up on Upstream MicroG-RE Phenotype Profile for Issue #66:**
   - Track whether newer MicroG-RE releases populate Heterodyne flag `3015` entries `3016`/`3019` (`portrait_segmenter`) or require an authorized upstream PR to `MorpheApp/MicroG-RE` (only with explicit owner approval).
