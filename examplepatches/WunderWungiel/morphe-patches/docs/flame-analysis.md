# Flame analysis

## Supported build
- `com.aura.streaktracker` 1.16.3 (103), Android 12 / API 32+, ARM64 and ARMv7.
- Originals: one archive with ARM64 (SHA-256 `76e64f0b09e399149163b60e7cadcf895a4f29e3fcbb5d0efa4bc69c2f26fae5`) and one with ARMv7 (`176ab47ceb07f37a5b8192cb7e63e877d042719e9b3cd928f7365f2beb44aa83`). Their base APKs are identical, and the patch changes no native libraries.

## Unlock premium
- **Hermes bundle.** `assets/index.android.bundle` is Hermes bytecode v99. `PremiumEdits` changes the premium selectors, the inverse ones that decide on upsells, and the lifetime offer. Some function bodies are shared by several function headers. The React hooks and the async refresh stay intact. The last 20 bytes of the bundle are a SHA-1 checksum of the rest.
- **License check.** `LicenseClient.checkLicense(Context)` returns at once, because a re-signed app fails it. This has to be a bytecode edit: Morphe rebuilds every DEX file that another patch changes, such as Disable Play Store updates, and a raw edit is then lost without an error.
- The bundle and `classes2.dex` are checked before either is edited.

## Updating
1. Disassemble the bundle with a disassembler for its bytecode version, which `inspect_archive.py` prints. It changed from v96 to v99 between 1.15.2 and 1.16.0.
2. Find each edited function by its behavior and callers. Check the opcodes, the function boundaries, the shared bodies and the result for both stored states.
3. Check that `checkLicense` still has the same callers and that no other code checks the license. If its class moved, update the path and hash of the DEX file in `FlameBuild`.
4. Patch once more together with Disable Play Store updates, and check that the license edit is still there.

## Not tested
1.16.3 on a phone: startup, onboarding, the Pro label, themes, and whether Premium survives a restart. ARMv7 has never run on a device.
