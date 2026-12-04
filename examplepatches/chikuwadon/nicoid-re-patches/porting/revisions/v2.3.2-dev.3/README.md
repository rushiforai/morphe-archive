# v2.3.2-dev.3 — gated R8 Cast integration candidate

Reviewed base: v2.3.2-dev.2 / MPP SHA-256 fe0d984761342c5ef54b15daa2553f77b7eefaf0eb2dd94265db1092b71964cb. Device report: SC-52D Android 16, 18,631 final classes, 12,997,031-byte APK, 9.277 s total patch time, 440 MB peak heap. Exact installed MPP hash not independently read.

The dev.2 standalone R8 9.5.29 audit measured 7,740 → 3,209 classes and 8,969,756 → 2,419,608 raw DEX bytes. 59 resolved artifacts, no duplicate classfiles within donor; 172 relocated app counterparts are candidates, not proven equivalent. These figures are not whole-app savings.

## Integration
- Reconstruct and verify exact dev.2 MPP before using it as the base
- Generate extra R8 keep rules from external helper/native/entrypoint type references, exact reflection strings and existing merged resource class names; retain R classes and declared GMS/bridge ABI
- Rebuild D8 and R8 donors with same dependencies; check official six AAR hashes and resolved runtime identity
- Verify donor resource IDs against existing merged resources and protect R field constants / initializer code; preserve existing binary manifest, resource table and all resource files unchanged
- Relocate the R8 donor to existing private namespace, exclude only the previously shared ListenableFuture interface, preserve repaired app entrypoint DEX bytes
- Require old D8 inventory equivalence apart from the one already-pruned lambda; check protected class/member ABI, type closure and absence of new unresolved internal member sites
- Verify rebuilt MPP differs from dev.2 only in Cast SDK DEX and version strings; require actual DEX and MPP size reduction
- Deliver MPP, source diff, SHA256 and audit only after gates pass

The source is committed on dev, but the root Gradle version remains 2.3.2-dev.2 deliberately until the new SDK input is validated and can become a reproducible canonical input. The independent candidate builder stages 2.3.2-dev.3 only with explicit audited R8 payload and report; it cannot fall back to the old SDK under the new version. This avoids accidentally delivering a non-optimized dev.3 through the normal Gradle job. No formal release, no minSdk change, no modification of the ambient/comment improvements. Standalone comparison job is manual-only while the integrated CI repeats the comparison with stronger rules, saving duplicate builds.

Stock APK is not available in the current connector session. The boundary audit covers the exact existing MPP, not all stock app code or runtime reflection / Binder interactions; Morphe application, Android runtime and a real receiver still need testing. No speculative deduplication or version updates in this phase. A failed gate is a blocker, not permission to weaken ABI or resource checks. Keep dev.2 as the safe fallback.

## CI 46929932773
Exact dev.2 reconstruction, D8 and R8 donor build, six locked SDK AAR digests, 59 dependency coordinates, 2,050 resource IDs and CodeQL all passed. Additional 1,774 keep rules yielded 7,740 → 5,473 donor classes and 8,969,756 → 5,969,400 DEX bytes. The integration gate stopped at CoroutineDebuggingKt.<clinit>()V. Treat only non-R class VM initializers as implementation, not callable ABI, in the R8 comparison; the D8 reference and R/styleable initializers remain strict. Compare all protected classes and emit the complete ABI difference report before rejecting. No candidate has passed the full integration gate yet.

## Manual CI recovery
If a push has no associated check runs, use Actions → Private patch build → Run workflow → dev. Rerunning a failed historical run uses its original commit, not the current dev HEAD. The integration candidate remains gated and does not publish a release. Do not modify the workflow or bypass verification solely to retrigger CI.

## CI 46933137955 — revised integration strategy
The full optimized donor passed resource ID checks and R8 compilation but failed strict ABI comparison with 3,828 differences. Access widening, desugared lambdas, inheritance changes and R.styleable initializer rewrites make transplanting the optimized donor unsuitable as the first production integration. Do not waive these differences. Keep the full-transplant validator available only as an explicit research/audit command (strict-r8-audit). For dev.3, use R8's missing-class inventory solely to nominate private relocated classes; calculate closure on the exact reviewed original DEX, keep all unrelocated/GMS/bridge types and all external, dynamic, reflection and resource roots, and keep every class still referenced by retained original code. Preserve all retained class declarations and executable instructions (only const-string/jumbo encoding normalization is accepted), original entrypoints and binary resources. Verify all emitted DEX type and string tables for removed class references, require actual compressed SDK/MPP savings, and stop if no safe removal exists. Report overlap counts before/after. This is R8-guided class-level pruning, not direct R8 method optimization or ABI consolidation. Those remain future work, with dev.2 as the safe fallback. No evidence from the stock APK or physical receiver is available to this CI.

## CI 46933831223 / 46934691986 — successful pruning, packaging failure
Both runs passed R8-guided original-code closure and all MPP verification. SDK 7,741 → 7,313 classes (428 removed), DEX 10,981,728 → 10,537,372 bytes, SDK ZIP 3,911,856 → 3,763,679 bytes. Candidate MPP 9,931,156 bytes, SHA-256 9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5, compared to dev.2 10,078,676 bytes. Both runs failed only when generating the source diff because shallow checkout omitted base commit 0368a4b653147e0f5051aa4caac47da2a9f6649f (git exit 128). Set full history on the hotfix checkout, verify base ancestry and generate the source diff before expensive donor builds. Copy the already generated diff into verified delivery; no SDK or application code changes. Actual APK and receiver testing remain outstanding.

## Device validation and artifact layout
CI 46996719326 and CodeQL succeeded. User confirmed dev.3 normal operation on SC-52D (Android 16, Manager 2.9.0/Patcher 2.7.0); final DEX class count 18,203 vs dev.2 18,631, output APK 12,845,479 vs 12,997,031 bytes (151,552 bytes smaller), patch 5.314s, compile 3.212s, elapsed 8.807s, average heap 289 MB, peak 496 MB. Accept dev.3 in tested scope; real receiver coverage and exact device MPP SHA are not independently confirmed. At user request, restore MPP-only user-facing artifact ZIPs. Keep all integrity checks, source diff, JSON reports, and SHA256SUMS in separate audit/verification artifacts. No executable changes, no new version or formal release. Previously uploaded immutable artifacts are unchanged.
