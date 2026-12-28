# v2.6.5-dev.2 — private verification candidate

No releases, feed changes, tags, private binaries in artifacts/caches, or stock APK redistribution. Parent is the exact dev.1 MPP; the public/legacy Patcher routing and both executable patch forms are unchanged.

## Scope

- Use the common foreground video-fragment owner for long-press speed selection and validity checks, including tab-inline playback; keep the original timer, movement cancellation, speed restoration and popup path.
- Avoid binding settings rows during a pending layout. Validate the adapter identity and current item bounds before the lookup; return for absent views or the exact bounds exception from the adapter lookup. The existing pre-draw listener retries on a subsequent valid layout.
- Update the displayed version. The independent disassembly census is 6,918 helper definitions, exactly three changed classes, no additions. Exactly two uncompressed MPP members differ: manifest and helpers. The root DEX 038/JVM classes and remaining payloads are identical to dev.1.

## Reproduction and checks

Run dev.1's pinned recipe first, then this recipe with the same verified cache and JDK 21:

```sh
python3 -B porting/revisions/v2.6.5-dev.2/reproduce.py --base /private/patches-2.6.5-dev.1.mpp --cache /private/build-cache --output /private/patches-2.6.5-dev.2.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.2.mpp 2.6.5-dev.2
python3 -B porting/tests/test_mpp_archive_checks.py /private/patches-2.6.5-dev.2.mpp 2.6.5-dev.2
```

The full uncompressed assembly was reproduced locally against the fixed parent. Local compression used system libzopfli 1.0.3, which reproduced the exact old helper stream. Canonical CI uses the original pinned compressor and must independently reproduce the locked final digest before the candidate is eligible for promotion.

Local real-stock apply on hash-pinned Desktop/Patcher 2.8.2, 2.9.0 and 2.9.1: pass (21,251 unique classes per APK; CRC and four modified method references checked). These are unsigned host outputs, not actual Android installs. No physical Android, Cast, Fold, Fire OS or accessibility runtime test has been performed; 2.5.0 and 2.9.2-dev.3 real-stock apply remains outstanding. Full host matrix and CI required; no published release.

MPP: 11,402,724 B (+2,269 B vs dev.1); this is not an installed-APK size improvement. The Patcher extension orphan-code/packing optimization remains a separate high-risk task, with historical fallback preserved. Material 3 Expressive, glass UI, whole-app performance and direct/transitive dependency audit remain separate follow-up work.
