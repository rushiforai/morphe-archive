# Remaining dependency boundary audit — v2.3.2-dev.6

2026-12-03: downloaded the actual MPP-only ZIP from CI 47012319444, artifact 15675087946. Verified the exact MPP SHA-256 e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188 and SDK SHA-256 8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5. Ran the read-only DEX declaration/reference-table parser twice; reports are byte-identical, SHA-256 37411679ad11debcc48a2cc0541866dcf9ebdd3772a814d53b1d21568ff79cf0. Includes all three SDK DEXs, three repaired entrypoints, 8,908 helpers, 247 method-delta classes and resource name mentions.

| Group | Counterparts | Equal normalized declarations |
| --- | ---: | ---: |
| AndroidX Core | 73 | 54 |
| Kotlin | 59 | 18 |
| AndroidX Concurrent | 19 | 18 |
| AndroidX AppCompat | 10 | 2 |
| AndroidX Annotation | 7 | 4 |
| Other AndroidX | 4 | 0 |
| Total | 172 | 96 |

SDK: 7,313 classes including entrypoints, 4,692 relocated classes; zero identical-descriptor collisions between SDK class definitions and helper/delta definitions. 76 counterpart declarations differ. Of the 96 equal normalized declarations, 30 have different aggregate code-unit lengths; only 66 share that length, which is not executable equivalence. 88 of 96 relocated counterparts appear in type ID tables of other DEX parts. Across all 172, 163 have annotation or encoded static-value directories, 11 have method-delta overlays, four have class-name resource mentions (including NestedScrollView and RecyclerView). The 96 equal declaration candidates represent only 16,508 bytes of Cast-side instruction arrays, not recoverable APK size. No merge authorized. ID tables include declarations and references, not caller-level liveness. Exact original APK, full final DEX and real receiver tests remain unavailable; the audit does not prove absence of runtime reflection or class-identity dependencies.

Prior dev.7 local-debug audit: no eligible saving and identical SDK ZIP, CI success, no MPP. This audit also changes no executable files. Adopt dev.6 as retained baseline within tested scope, stop speculative cross-namespace merging, and move to whole-application regression and quality audit before RC. Do not promote an unchanged MPP to dev.8. Retain original dev.6 artifact; no formal release. To reproduce: python3 audit_dependencies.py DEV6_MPP_OR_ARTIFACT_ZIP REPORT.json. For audit-only revisions CI can reuse the exact pinned historical artifact (read-only Actions token); if expired, reconstruct dev.6 via the existing full verification pipeline. Do not reuse on executable or build-input changes. No stock APK or keys are uploaded.
