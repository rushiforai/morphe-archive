# Current build and validation

The dev workflow reads `porting/current-build.json`. The same commands handle stable, dev and RC builds. A missing adapter, wrong SHA, stale Gradle version, duplicate field or unreviewed input fails closed. It **never** silently packages the generic Gradle skeleton.

1. Set the exact version, source owner and expected output SHA. Use the immediately applicable reviewed **older published** stable as the base; specify its version, length and SHA-256. Historical sources and test ownership remain in their immutable revision directories.
2. Supply `porting/canonical/<version>/build.py` and `verify.py`. Both receive positional `PUBLIC_PARENT CACHE CANDIDATE`. The former actually builds the full delta from source; the latter checks the resulting actual bytecode and app-specific contracts. The owner provides `trace_current.py` and `test_current.sh`. The adapter loads its owner from its sibling `source-owner.txt`; a mismatch with the contract is rejected before building or tracing. Never fetch the candidate as proof of reproduction.
3. Use `./gradlew :patches:assembleCurrentMpp` (use JDK 21 for recipe tools), or `python3 -B porting/patcher-compat/ci/current_build.py --build <empty-or-verified-input-cache>`. This also checks Android and archive structure, exact output/donor hashes, current-owner tests and negative host-selection tests. Use a new output directory/worktree; no partial outputs are promoted. Only official hash-pinned build inputs are reusable. No private MPP, APK, source projection, DEX or directory containing those may be uploaded.
4. Leave `published_output_bytes` null for an unpublished target, **including a stable under preparation**. Compatibility runs against the job-local candidate. Only for an already-public non-prerelease, set its actual length: a separate runner can independently fetch the authenticated publisher's public asset metadata, verify its length and SHA, test the exact bytes on the full Patcher matrix, and rehash. The final gate joins it with the independent source reproduction. Network failure, wrong source, stale digest, missing output, skipped or failed prerequisite blocks acceptance. Public retrieval is not a substitute for a source build.
5. Ordinary Gradle Java/Kotlin production compilation, release-tool dry runs, action provenance, regression and security checks remain separate controls. A formal release continues to require the explicit authorization/immutable gates of its release workflow. Checks do not authorize a release or update the Morphe feed.

Historic one-off publish/repair jobs are intentionally absent from dev. Their exact definitions and pinned inputs remain in the relevant Git history; do not restore them into normal CI to retest a historical release.

On main, current_stable.py routes the version in the same contract to the
reviewed stable promotion adapter. The adapter and its promotion-specific
tests must be present; a missing adapter, different SHA, development version
or missing source is a validation failure, never a generic Gradle fallback.
A main CI verification runs in VERIFY mode; it cannot publish. Historical
release workflows are preserved in their immutable tags, not duplicated as
branches in the current workflow. The separate historical v2.1.4 provenance
proof remains active.

The active cumulative source recipe composes final reviewed owners directly from the public parent. It does not generate earlier private MPPs. Each owner has a public-input and independently accepted final definition digest; prior version sources remain for historical reproduction. Current actual regressions do not depend on previous private binary checkpoints. The private validation runner may prepare verified **public** Patcher inputs during the source build, but it waits for an atomic exact-output readiness marker following all actual candidate checks before any candidate loader/fixture tests. A failed source, runtime or full compatibility gate fails the required aggregate. No private output is transferred.

Historical adapters omitted from the active checkout are indexed in [History archive](../history/README.md). They are retained at the fixed pre-cleanup commit; use an isolated historical checkout or the exact version tag for historical commands. The current adapter, all current source owners and regression inputs remain checked in; current CI does not materialize obsolete inputs.
