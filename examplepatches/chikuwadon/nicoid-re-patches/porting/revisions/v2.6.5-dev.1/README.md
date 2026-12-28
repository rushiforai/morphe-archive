# Morphe Patcher compatibility verification candidate

**Private verification only. No automated release, tags, feed updates, APK redistribution, or candidate binary cache.**

The fixed input is the official nicoid Re v2.6.4 MPP (11,362,677 B, SHA-256 `d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9`). Both executable forms in the same MPP matter: Desktop executes JVM class files; Manager loads root `classes.dex` (DEX 038 / API 26). The original app library payload must not change apart from the displayed patch version. The stock test APK is not a build dependency and is never uploaded.

## Run

Run from the repository root, with JDK 21, Python 3.11+ and a writable local working directory. Obtain `patches-2.6.4.mpp` from the [official release](https://github.com/chikuwadon/nicoid-re-patches/releases/tag/v2.6.4). Source/SDK tools and compiler inputs are checksum-verified; this does not hash or whitelist the user's installed Patcher compiler.

```sh
python3 -B porting/revisions/v2.6.5-dev.1/reproduce.py \
  --base /path/to/patches-2.6.4.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.1.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.1.mpp 2.6.5-dev.1
python3 -B porting/revisions/v2.6.5-dev.1/audit_linkage.py /private/patches-2.6.5-dev.1.mpp
```

`candidate.json` locks the reviewed outer-member changes, pre-compression assembly, and final MPP. Set `NICOID_REFERENCE_COMPRESSION=1` to perform the independent noncached reference compression rather than reusing verified streams from the public parent. The output must be identical. `audit_linkage.py --full` records actual Desktop constant-pool member references and Manager DEX method IDs/string evidence. Retained fallback code contributes to these static counts even if not executed by a newer host.

## Implementation boundaries

- Remove a verified, explicit set, never a package wildcard. Patcher public APIs manage original classes/ordinals, original DEX repacking, and extension DEX placement. Do not write private compiler maps or optimistic bookkeeping on the new path.
- The runtime choice is structural, not a Patcher version table. Apply the audited legacy route only when selected **before mutation**. An unexpected public commit error is fatal; a partially modified context must not produce an APK or be retried via legacy mutation. Input APK, extension payload, counts, remaining callers and structural ABI checks serve distinct purposes.
- Cast extension merging happens *before* a patch's execute callback. A hidden dependency performs existing transforms and the audited removals. The public patch then imports checked extension payloads and verifies the resulting inventory. One patch remains visible. An extension with a preexisting unreviewed class is an error, not an implicit replacement.
- Repeat functional tests on the **exact same MPP** after a Patcher update. DEX packing can legitimately change without an app behavior change; compare full canonical class definitions and non-DEX resources, not just the APK digest. Preserve safety gates even if they cost more time. Any speed figures must state runtime, original input, measurement boundaries and host/device status.

Device checks: apply against stock nicoid 6.49, install only on a suitable test profile, and check startup, playback/audio/seek/comments, signed-in and signed-out WebView navigation, and real Cast receiver discovery → connection → playback → disconnect. The host compatibility matrix and synthetic malformed-input tests do not prove Android ART behavior or physical Cast interoperability.

## Public API migration coverage (scope and denominator)

For the audited class-mutation path there are three independently verifiable operations: (1) legacy dependency pruning and survivor edits, (2) Cast SDK/entrypoint removal and insertion, and (3) Commons elimination and survivor delegation. All three use public operations on capable hosts. This is **3 of 3 operations**, not a claim that every reference in the MPP is public. On legacy hosts all three intentionally use the previously supported backend. The before/after binaries must retain its deferred code for the same MPP to remain usable on 2.5.0 and 2.8.2. Consequently raw counts of symbol strings in the entire archive are not a useful public API migration percentage.

| Operation | Public path | Legacy path / residual risk |
|---|---|---|
| Enumerate, modify, remove verified classes | `classDefForEach`, `classDefByOrNull`, detached audit, `mutableClassDefBy`, `removeClasses(Collection)` | Audited prior map/mode/profile/rebuild adapter retained |
| Cast SDK | Prerequisite transforms/removal; four standard `extendWith(Supplier)` sections, then a fresh class census | Existing map removal/replacement, ordinal checks and late installation retained |
| Commons | Plan on detached definitions, single vendor delegation and exact callers, then public mutation | The same audited definitions/ABI with the previous compiler adapter |
| Identify the actual APK | Original bytes and approved signing-only-repack validation still required | No public input file accessor: one isolated read of the config and original-file getter persists on the new route; failure aborts |
| Compiler implementation | Standard host DEX placement, original-class removal tracking and profile treatment; no direct write to private compiler state | Approved structural checks remain, not a whole-compiler hash |

The feature probe checks **runtime ABI**, not release labels. The compatibility test matrix pins official distribution hashes solely to identify and reproduce its five *test inputs*. Failure to find/test a newly released host is reported separately from a real application regression. Build tools and Cast payloads are pinned; the installed Patcher compiler is not.
