# v2.6.5-dev.12 — playback order, registration and compatibility

Private verification build only. Exact accepted [dev.11](../v2.6.5-dev.11/README.md) at `ed7669abd9cd34276ed764b660046757add6306b`. No public release, tags or Morphe feed changes. Numeric results below concern this revision only; Android/device observations are separate.

| Item | Implemented decision and evidence |
| --- | --- |
| R01/R02 | A single occurrence-based session order backs the virtualized queue, actual next/previous/play-from-here, manual additions, and editable continuous/shuffled source order. Playback mode is not an editing restriction. Stock transport, native continuation, parked-tab handoff, Media3 and sender-side Cast lifecycles are bridged without rewriting the saved source list. Reservations are separate from accepted playback and stale callbacks. On source growth, only an unchanged original ID prefix may append; replacement/reordering never reconstructs a removed row. The queue remains an existing overflow action, not a new tab or player button. For a row before the cursor, UI describes position, not unobserved playback history |
| R03 | Confirmed owner ID/pause state updates only matching on-screen list rows. Queue selection uses occurrence, so queued duplicates are distinguished; unrelated screens use video ID even when there are multiple matching rows. Existing row count, thumbnails, paid/time badges and click/long-click remain. See [effective adapter and control inventory](indicator-audit.md) |
| R04 | Shared mylist/playlist destination dialog: flat folders and cross-folder search, normalized kana/width matching, existing single/bulk registration and metadata writes, fixed controls and virtual list. Account-scoped catalogue/results/mutations carry the initiating session generation; stale activity or account cannot accept an earlier operation. No real account writes in automated QA |
| R05/R06 | Reuse shared Expressive feedback on actual NicoRepo, creator Shorts and multiselect toolbar controls; themed registration/queue use existing dialog styling. Hidden drawer stops before Glass sampling; secure/window ownership and stale/detach guards retained. No new heavyweight UI dependency, global animation, waveform/seekbar shape change |
| R07 | Fixed geometry for heart/campaign icon is constructed per instance rather than per draw. All 48 recorded rendering traces match; two owned allocations per draw become zero in each. No inference about actual device frames, GC or battery |
| R08 | [584 row dependency inventory](qa/dependency-snapshot.csv), [owner-by-owner disposition and registry/lock reconciliation](qa/dependency-compatibility.md). Retaining a verified graph is distinct from “everything is the newest number”; no test/host libraries added to the app |
| R09/R10 | Both mandatory registries gain only the reviewed application types. In the late Cast donor only two application entrypoints change; the SDK partitions stay byte-identical and the JVM and Android loaders match the new entrypoint length and digest. No new Patcher internals, runtime version whitelist, compiler hash policy or public binary cache. New current/full decision examines actual pinned artifacts and canonical non-app code; full includes both dynamic current targets and required legacy hosts. A local exact-parent warm route never substitutes unverified bytes for required CI |
| R11 | Verify exact staged and independently reproduced candidate, stable/helper/native inventories, applied stock APKs, real dispatcher edges/registers/ABI, previous native menu contracts and A/B output. Future Patcher compatibility is monitored, not guaranteed. [Device checklist](device-checks.md) separates cases that require hardware, real login or a live Cast receiver |

## Reproduce and verify

Use the project’s `porting/patcher-compat/ci/build-candidate.sh` or supply the verified immediately preceding private MPP and the existing pinned tool cache to `reproduce.py --base BASE --cache CACHE --output NEW_FILE`. No stock APK, MPP, signing material, or build-tool JAR is committed. New production classes are compiled against the post-hook ABI; compiler stubs, host fixtures and test classes are never part of the donor. `verify_aggregate.py` checks the exact manifest/DEX/registry/archive changes independently. `qa/applied_qa.py` examines actual emitted APKs and `qa/benchmark_apply.py` compares two candidates under the same host. See `candidate.json` for exact class/member lists.

## Evidence

Results are recorded only for checks actually run. Real-device tests for dev.11 do not certify this change. Receiver implementations that omit a video ID from status messages cannot establish per-video attribution from that message alone; the sender checks the active service/listener and applicable descriptor and clears its projection on teardown. Rotation, actual TalkBack output, interacting while switching accounts, Fold layouts, Android 8 ART, playback Surface/audio/comment continuity and physical FPS/power remain device checks.

The preview APK initially revealed that the earlier method-delta Cast definitions are overwritten during the final SDK migration. The final recipe leaves that earlier donor untouched, modifies the two application definitions in `nicoid/cast-sdk.zip!entrypoints.dex`, and checks the actual APK dispatch paths, including the successful native send and receiver confirmation. [Queue/overflow evidence](qa/queue-audit.md)

| Same stock 6.49 / official Patcher 2.9.1 | dev.11 | dev.12 |
| --- | ---: | ---: |
| Canonical MPP | 11,444,868 B | 11,467,076 B (+22,208 B / +0.194%) |
| Unsigned patched APK | 16,003,236 B | 15,992,705 B (−10,531 B / −0.066%) |
| Applied DEX files / application types | 12 / 21,251 | 11 / 21,299 (+48, none removed) |

Private MPP SHA-256: `9d55ec74536bfb014b6c504560fa2485a902c018dc1878281fb61d6315575e8b`. Actual same-host patched APK SHA-256: `c4ecff59724b63e995f22e563c16ede2bddf9c75dd85fdfea9515dde9748f131`. The final APK contains the nine expected native Cast bridge calls, including the checked send-success path. DEX partitioning is host-specific; fewer partitions is not evidence of improved frame rate or battery life.
