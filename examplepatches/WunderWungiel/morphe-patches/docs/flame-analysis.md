# Flame analysis

## Supported build
- Package: `com.aura.streaktracker`, version `1.16.2` (version code `100`), ARM64, Android 12 / API 32+
- Original archive: APKPure XAPK (SHA-256 `8785f9a2625d19aef209fc4442841ba053f95c8fd4910f44d0490f3ad2cbad79`), base APK plus ARM64, English and xxhdpi configuration splits; target SDK 36.
- `assets/index.android.bundle` (Hermes bytecode v99, 6,650,380 bytes): original SHA-256 `a477459c889e0f62cf4e671b4d64d576b17004679275dfdfd880e927a9d55cfa`; patched `bc8537d36447e30a0523d32a771cfbb0afb50a19c377db3293d73253e9541651`.
- `classes2.dex`: original SHA-256 `b9128660bc06cd1dc081705174dd6a5ae64dfdca4476991807e4c715c75d544a`; patched `d64b68a6102fa0039ee0222cff4a0bbda41133a1154bd150688a0cd142aba317`.
- Exact original hashes, instruction bytes, output hashes, Hermes footer/checksums and unrelated bytes are validated before writing either edited file.

## Patches
- **Unlock premium** — unlocks premium features and removes paywall restrictions. Selected by default: yes.

## Validation
- Verified: `FLAME_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew build generatePatchesList --no-daemon` validates the exact external asset and DEX, rejected unknown/already modified files, output hashes, non-overlap, unchanged unrelated bytes, checksums, selector execution with both stored boolean states, and a parsed DEX `return-void` licensing entry point. Original and modified Hermes bundles disassemble successfully, including shared selector aliases. Morphe Desktop patched the complete XAPK with the normal `.mpp`; the locally signed APK verified, both edited entries matched independently calculated hashes, and all 35 ARM64 native libraries were stored uncompressed and aligned to 16 KiB.
- Not verified: device validation for 1.16.2 is pending (earlier 1.15.0 device coverage: startup, onboarding, Pro Plan Enabled label and Custom themes picker).

## Testing an update
FLAME_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew test --rerun-tasks
