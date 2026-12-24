# Four-app Morphe catalog restoration, 23 December 2026

The owner requested the pre-review catalog back. Compared with the [200-entry baseline](https://github.com/k4z3x0r/kazexor-patches/tree/31a2ef14), the export has 65 Zalo, 50 Netflix, 47 Locket and 35 Photos entries. The [earlier 85-entry audit](2026-12-22-catalog-review.md) is historical. Existing source headers and the [review ledger](catalog-review.json) remain intact. The [registry](../docs/provenance-registry.json) records the actual implementation sources. The two launcher edits credit Nezumi under GPL-3.0. See [Locket attribution](../docs/LOCKET_PROVENANCE.md).

Five Locket switches are gated by applied markers and default off. The screenshot masking and torch/microphone entries had no handlers. The TLS/integrity entry stays excluded. The Zalo catalog targets only [26.12.01](../research/apps/zalo/versions/26.12.01/baseline.json). Previous [Netflix clone launch failures](2026-12-22-baseline-verification.md) remain unresolved. Listing a patch does not establish device compatibility.

New stock APK and device validation NOT_RUN. No historical validation is credited to this build. For rollback, revert the restoration on dev, regenerate the catalog, rerun CI and promote through a reviewed PR. The prior stable artifacts are tracked in [release state](RELEASE_STATE.json).

Local PASS for Gradle test, buildAndroid, checkAndroidApi, generatePatchesList, all 197 provenance records, catalog sync, localization, portfolio, feature gap, return hooks, bytecode, performance and packaged credit checks. Expedited promotion requested by the owner to reverse the catalog reduction on main.
