# Flame analysis

## Supported build
- Package: `com.aura.streaktracker`, version `1.16.0` (version code `99`), ARM64, Android 12 / API 32+
- Original archive: APKPure XAPK, base APK plus ARM64, English and xxhdpi configuration splits; target SDK 36.
- `assets/index.android.bundle` (Hermes bytecode v99, 6,650,372 bytes): original SHA-256 `a12779232c4c52a6250b4e80004689227e524de757ab0de489612e4b047290e8`; patched `0c4bbc43a28af97a9cdca02c9e0d953b54576632d4b784332e43665a38cc0ba8`.
- `classes2.dex`: original SHA-256 `abb22221a34ace4598db5615beea61c7d461149b7c013672fdcbe6e72d8d1533`; patched `367dc80889828f894b3ac3a05e4dab0245b12171af77a5a0c793753d8d756fbc`.
- Exact original hashes, instruction bytes, output hashes, Hermes footer/checksums and unrelated bytes are validated before writing either edited file.

## Patches
- **Unlock premium** — unlocks premium features and removes paywall restrictions. Selected by default: yes.

## Validation
- Verified: `FLAME_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew build generatePatchesList --no-daemon` validates the exact external asset and DEX, rejected unknown/already modified files, output hashes, non-overlap, unchanged unrelated bytes, checksums, selector execution with both stored boolean states, and a parsed DEX `return-void` licensing entry point. Original and modified Hermes bundles disassemble successfully, including shared selector aliases. Morphe Desktop patched the complete XAPK with the normal `.mpp`; the locally signed APK verified, both edited entries matched independently calculated hashes, and all 35 ARM64 native libraries were stored uncompressed and aligned to 16 KiB.
- Not verified: device validation for 1.16.0 is pending (earlier 1.15.0 device coverage: startup, onboarding, Pro Plan Enabled label and Custom themes picker).

## Testing an update
FLAME_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew test --rerun-tasks
