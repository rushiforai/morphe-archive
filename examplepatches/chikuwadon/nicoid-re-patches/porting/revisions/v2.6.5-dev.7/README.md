# v2.6.5-dev.7

Private verification candidate, based on user-approved dev.6
`2359d0e09d9cc0980f3e7fe2754d0fe6c9eeaa34d1b30dfb93dd3f4836aac661`.
No release or distribution configuration change.

## Scope

- Split the existing 659-definition Material extension into a 522-definition
  stable payload and a 137-definition mutable payload. The mask is pinned
  against dev.6's actual Patcher 2.9.1 stock apply and the entire original
  extension; an independent complete before/after Smali census verifies
  disjointness, exact definitions and absence of duplicates. The mask is an
  optimization hint, not a host eligibility rule. Older or newer hosts may
  rebuild either partition through their ordinary public extension API.
- Use one exact-sized array per Material payload rather than growing and
  copying a byte-array output stream. Both parts are independently checked
  for size, end-of-stream and SHA-256, including stream closure and zero
  progress recovery. No resource reopening, permanent cache, version-based
  runtime gate or private Patcher API. The existing stable helper registration
  is preserved; public registration order is mutable Material, stable Material,
  stable helper. Root JVM and DEX implementations come from the same donor.
- Reject cached swipe sources from another view root before sampling the
  selection surface. Preserve attached/visible checks and the ordinary
  fallback path. This is a Glass correctness improvement, not a new effect.
- Keep the approved dev.3 hold-speed behavior, dev.5/6 geometry and other UI
  changes, pruning and runtime dependency versions. No new dependencies.
  The dev.5 direct/transitive audit remains the latest reviewed snapshot;
  ABI-held or optional components have not been forced to registry latest.
  The existing Material 3 Expressive rollout is incremental; this revision
  does not claim a complete migration to official components.

## Local proof

- Raw Material extension 902,384 bytes -> 603,600 + 321,004 bytes; separate
  DEX tables add 22,220 bytes in the input. APK output must be measured
  separately; do not infer its compressed size from raw payload sizes.
- JVM allocation median across equivalent gate calls (parent vs both new
  streams): 2,591,536 -> 926,352 bytes, -64.26%. This is a local JVM thread
  allocation observation, not whole-process heap or Android patch speed.
- Exact positive and negative live loader tests: short and zero-progress
  reads, alteration, truncation, oversize, missing, read error, swap, closure.
  Complete root definition census (43; exactly one change), 3,814 mutable
  helper definitions (only SelectionSurface263 and PatchVersion237 changed),
  3,104 stable helper definitions byte-identical. dev.5 and dev.6 emitted
  branch regression checks pass. Android MPP, archive and canary unit tests pass.
- Canonical MPP: 11,443,539 bytes, SHA-256
  `8b1a3426da88e2f22c3f080d8849c3c49c6c92c2ca2ebc5c7f805652adcf4c30`.
  Full reference compression 54.198s; pinned reproduction including verified
  cached compression (8.810s) returned identical bytes. +5,670 bytes vs dev.6.
  No unreviewed binary is uploaded to GitHub.

```sh
python3 -B porting/revisions/v2.6.5-dev.7/reproduce.py \
  --base /private/patches-2.6.5-dev.6.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.7.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.7.mpp 2.6.5-dev.7
```

The stock input and generated APKs must remain private. Actual device behavior,
especially Glass sources across tabs/windows, must still be confirmed on devices;
desktop Patcher success and DEX parity are not Android execution evidence.

### Stock apply evidence (Desktop Patcher 2.9.1)

Same exact original stock SHA-256
`17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce`.
dev.6 -> dev.7 APK size 16,159,144 -> 16,001,272 bytes (-157,872).
Raw DEX aggregate 28,399,736 -> 28,100,976 bytes (-298,760).
All 21,251 class definitions and 2,866 non-DEX members retained; canonical
per-definition diff contains exactly SelectionSurface263 and PatchVersion237,
with no resource changes, unsupported DEX035 opcodes or duplicate definitions.
See compare_applied.py for the independent comparison. This is unsigned Desktop
output; do not compare its absolute size to a Manager-signed APK.
