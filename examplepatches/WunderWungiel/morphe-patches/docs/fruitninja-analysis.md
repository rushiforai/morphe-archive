# Fruit Ninja Classic analysis

## Supported build
- Package: `com.halfbrick.fruitninja`, version `2.4.6`, Android 4.1 / API 16+, target SDK 29. ARM64 and ARMv7 are separate APKs with version codes `54474303` and `54474301`.
- ARM64 archive: APKMirror download `com.halfbrick.fruitninja_2.4.6-54474303_minAPI16(arm64-v8a)(nodpi)_apkmirror.com.apk` (SHA-256 `404edf62594576a74857926aa3e34213a756b4e1d0806e0da8f9a8465b188b6d`); single APK containing only `lib/arm64-v8a/`.
- `lib/arm64-v8a/libmortargame.so` (21,733,656 bytes): original SHA-256 `67e6d84e4ac77acbfd6822030cbcfed7573433224984eede0784c4dd8b41257f`; patched `696d1bbca29abfba21a0ff832428ac50b42dd8456d5e0fce6d62f6aa8c9c14fc`.
- ARMv7 archive: APKMirror download `com.halfbrick.fruitninja_2.4.6-54474301_minAPI16(armeabi-v7a)(nodpi)_apkmirror.com.apk` (SHA-256 `b73d9d5601a166b4e183098220ee29bdf6f86eb3bec9b754e1ad10058115a18c`); single APK containing only `lib/armeabi-v7a/`.
- `lib/armeabi-v7a/libmortargame.so` (16,587,184 bytes): original SHA-256 `7bfcd85754ad5981c07d99560eea760c7118adf3f0b9668c5f4508349a7cd06f`; patched `2ec8c419b1f5658e05b1794dde3675d74fe6521dfe65bb9c2c31c88e742aa92c`.
- Exact original hashes, instruction bytes and output hash are validated before writing the edited library. Only the two analyzed originals are accepted; libraries for any ABI other than the one matching the version code are removed; the patched output is rejected; ABI, package, version name and build code must match.

## Root cause
`Mortar::GameTaskUpdate(float, bool)` at file offset `0x9dbf08` clamps each frame's time step below a fixed `0.0166` second threshold to a constant `0.015604` seconds (threshold × 0.94). Displays above 60 Hz render frames faster than that, so the game advances by the fixed step every frame and runs faster than real time. The two constants at `0x1334040` (fixed step) and `0x1334044` (threshold) are read only by that function. Lowering both while keeping fallback = threshold × 0.94 lets every refresh rate up to 1000 Hz follow real time and leaves 60 Hz behaviour unchanged; a small floor still protects the first frame where the engine reports `dt = 0`.

The ARMv7 build has the same logic in `GameTaskUpdate(float, bool)` at `0x7c564c` (Thumb). It compares with the threshold at `0x7c57a0` and loads the fixed step from `0x7c579c`, both in the function's own literal pool. Each value occurs once in the library, and a scan of all PC-relative loads in range found only those two reads. The same 8-byte edit applies.

## Patches
- **Fix high refresh rate speed** — keeps game speed correct on high-refresh-rate displays. Selected by default: yes.

## Validation
- Verified: `FRUITNINJA_TEST_ARCHIVE=/absolute/path/to/original.apk ./gradlew build generatePatchesList --no-daemon` validates the exact original library of either ABI, rejected unknown/already modified/truncated inputs, the 8 changed bytes, the output hash and unchanged unrelated bytes. Morphe Desktop patched both APKs with the normal `.mpp`; each rebuilt APK contains the exact patched library.
- Not verified: on-device 120 Hz behaviour is pending for both ABIs (the original project's notes record a signature-verified manually rebuilt APK with the same 8-byte edit, but no device test).

## Testing an update
FRUITNINJA_TEST_ARCHIVE=/absolute/path/to/original.apk ./gradlew test --rerun-tasks
