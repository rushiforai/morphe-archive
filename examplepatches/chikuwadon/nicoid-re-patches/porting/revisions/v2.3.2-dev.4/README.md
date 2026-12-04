# v2.3.2-dev.4 — private SDK method audit and Morphe compatibility

Base: exact reconstructed device-reviewed dev.3 MPP SHA-256 9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5. User confirmed dev.3 normal operation; APK 12,845,479 bytes, 18,203 classes, 8.807 s total. Prior MPP-only artifact layout retained.

Morphe Manager 2.10.1 (released 2026-12-02 UTC) updates Patcher 2.8.0 to 2.8.1. Patcher 2.8.0 adds temporary registers and external label support, deprecates addInstructionsWithLabels; 2.8.1 fixes terminal labels. Desktop 2.6.2 uses Patcher 2.8.1. Official release asset SHA-256 14bb2853a3130b6201611bd00ab62ee0e31e85f526bee4e7aab5c9b75e6db61c. Compile the current host sources against this verified Desktop JAR, record DEX digests. Do not switch the distributed host bytecode, minimum supported patcher manifest or root toolchain version until compatibility is established. Actual Manager 2.10.1 patching remains a device test.

Audit private static synthetic lambda methods in the relocated Cast SDK. Only remove a method whose exact name is absent from all other code, external helpers, method deltas, literal names and resource files. Preserve all class identities, external entrypoints and resource bytes, and compare retained disassembled code. If no eligible removal or no compressed saving, preserve the SDK archive byte-for-byte; do not claim further size reduction. Compare normalized smali of relocated counterpart classes against the full helper where available; identical text does not establish safe class identity sharing and no class merging is attempted. Full stock APK is not available. Actual receiver testing is outstanding. No formal release. Root version remains the pinned dev.2 reconstruction driver; dev.4 is a separately gated candidate, not published until approval.

References:
- https://github.com/MorpheApp/morphe-manager/releases/tag/v2.10.1
- https://github.com/MorpheApp/morphe-patcher/releases/tag/v2.8.0
- https://github.com/MorpheApp/morphe-patcher/releases/tag/v2.8.1
- https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.6.2
