# StepsApp analysis

## Supported build
- Package: `com.stepsappgmbh.stepsapp`, version `6.20.0` (version code `446`), ARM64, Android 10 / API 29+
- Original archive SHA-256: `24229796bd1d35663115add39a24b07f7133caea9eb8cfb613adc96e2368f170` (base APK: `6997e872bde00249143aa79b7a782056b03c43973ae11886b421c730fd3a0b74`)
- APKPure XAPK: base APK plus 17 split configuration APKs (ARM64, English and density splits); target SDK 37.
- Profile pins four DEX files, startup asset `assets/Y88lUZ2PaoG2yADM` (379,409 bytes, SHA-256 `bce677631af128a982fcc0f1b0cd59c8fc9463af4a318ced1a3a49c537b868bc`), `libpairipcore.so` and the wrapped RenderScript toolkit. Package, version and build code must match before editing.
- Embedded lifecycle DEX: offset 264,823, 17,000 bytes, SHA-256 `6fb1cb76e74fcb373d5ab9066723888dda25b9352074bbf8c59ba587113a117c`; reconnects 11 lifecycle wrappers.
- Restoration uses Cloudy 0.7.1 ARM64 (`c0422aaaceeda2c60585256e3fdfaf3130e90753bb32b02986e753a531bf21a0`), removes the 26 VM programs and `libpairipcore.so`, and retains only the analyzed ARM64 native libraries.

## Patches
- **Unlock premium** — unlocks Ultra features with lifetime access. Selected by default: yes.

## Validation
- Verified: `STEPSAPP_TEST_ARCHIVE="$PWD/.work/stepsapp-6.20.0/original.xapk" ./gradlew build generatePatchesList --no-daemon` passed 33 tests and four unrelated external-archive integration tests skipped; the catalog lists only 6.20.0 (446), minSdk 29. A complete pinned Morphe Desktop run with only `Unlock premium` selected succeeded, applying the hidden restoration dependency and rebuilding the merged APK (`65` classes changed), with no failed patches. The output signed and verified with personal certificate `bc82fb0bbb0e931e5d38891f7d4f147b331b4c9dc577cc5b906a9a74648e289`, contains no `libpairipcore.so` and no VM program assets, retains nine uncompressed 16 KiB-aligned ARM64 libraries, and contains the exact pinned Cloudy 0.7.1 toolkit hash.
- Not verified: no ADB device was attached; startup, on-device Premium persistence, physical step counting, widgets, completed exports and background callback behavior remain unverified on 6.20.0.
- Local artifacts (ignored): `.work/stepsapp-6.20.0/premium-unsigned.apk` `e17af49b14e93343acd64fe16aeb456ea7e55aec23dd53df5913eb8e69b358b6`; `.work/stepsapp-6.20.0/premium-signed.apk` `05435b82d53ef3563189bf7a6b8526efc80e6f986ae56fe66110a35f459f6b41`.

## Testing an update
STEPSAPP_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew test --rerun-tasks
