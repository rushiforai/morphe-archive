# Building for developers

## Requirements

- JDK 21;
- Python 3.11 or newer;
- `curl`;
- Android SDK with `platforms;android-36`;
- Morphe Desktop 2.1.1 and R8 9.5.29. The `scripts/bootstrap.py` script downloads them itself and verifies SHA-256.

Point `JAVA_HOME` at the JDK and `ANDROID_HOME` at the Android SDK. Commands are run from the repository root.

## Build the `.mpp`

Linux/macOS:

```sh
./scripts/build.sh
```

Windows PowerShell:

```powershell
python scripts/bootstrap.py
.\gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain
```

The result appears here:

```text
patches/build/libs/swiftkey-clipboard-patches-0.7.24.mpp
```

## Patch the original APK

For local validation you need the original standalone SwiftKey 9.13.21.4 APK. The command below applies the default patches, including GigaAM:

```sh
java -Xmx8g -jar tools/morphe-desktop-2.1.1-all.jar patch \
  --patches patches/build/libs/swiftkey-clipboard-patches-0.7.24.mpp \
  --validate --bytecode-mode FULL \
  --out artifacts/patched-swiftkey-gigaam.apk \
  /path/to/SwiftKey-9.13.21.4.apk
```

The build machine needs enough heap for Morphe: with `-Xmx3g` it ran out of memory while writing dex and left a stale `result.json`. To diagnose all patches add `--ei 0..24` (all indexes), `--continue-on-error` and `--result-file <file>`; read the final result from the result file rather than the console (the log encoding may mangle output).

Create the `artifacts` folder before running. The command is written for Linux/macOS; in PowerShell use one line or a backtick for line breaks.

The `scripts/patch.sh` script is only meant for validating **Keep clipboard history forever** and excludes the other patches. For a GigaAM build use the command above.

Do not apply patches to an already modified APK: every run must start from the original file. To update an installed modification, keep the signing key.

## Native libraries and APK packaging

SwiftKey's stock manifest sets `extractNativeLibs="false"`, and the patch keeps it that way (the GigaAM resource patch no longer flips it to `true`). With that flag Android does not unpack native libraries into `/data`; it maps them straight from the APK, which requires every `.so` to be **stored uncompressed and aligned** in the zip.

Morphe CLI (2.1.1) writes the new GigaAM `.so` files **compressed**, so the APK it produces directly is not installable as is (`INSTALL_FAILED_INVALID_APK: Failed to extract native libraries, res=-2`) and also would unpack ~110 MB. The post-processing step is therefore mandatory:

1. Remove the old `META-INF` signatures and drop unneeded files (non-arm64 `lib/`, stock `assets/ggml-small-q4_1.bin`).
2. Repack with `.so`, `resources.arsc` and the stock-stored `res/raw/fx_*` entries as `ZIP_STORED`, everything else deflated.
3. Align with `zipalign -P 16 -f 4` (16 KB page size — all bundled GigaAM `.so` have ELF `p_align` 0x4000).
4. Sign with `apksigner` and the saved keystore.

Verify the result with `zipalign -c -P 16 -v 4 <apk>` and check that the manifest still has `extractNativeLibs="false"` and every `lib/arm64-v8a/*.so` has `compress_type == 0`.

The mobile Morphe Manager compresses the new `.so` files as well, and Morphe 2.1.1 has no public resource-patch API to mark them uncompressed. If an APK built in the mobile app fails with `res=-2`, either take a ready-made APK or run the same repack/align/sign steps on it. A prebuilt helper for this is not part of the repository yet.

Compressed libraries in an earlier build (0.7.16 and before) were also what caused "Not enough space" on phones with ~200 MB free: with `extractNativeLibs=true` the system needed room for the compressed APK plus ~110 MB of unpacked libraries in `/data`.

## `--striplibs` flag and D8 dependencies

- Morphe's `--striplibs` flag is treated as the list of ABIs to **keep**, not to strip. The opposite reading produces a build with the wrong ABI instead of the target one. After a build, check the zip contents by ABI: the target set of native libraries must remain inside.
- Build separate x86/x86_64 APKs with this flag only as variants without GigaAM: the sherpa/transcribe native libraries exist for arm64 only, so GigaAM will not work on x86/x86_64.
- Always include `kotlin-stdlib` in `swiftkey.mpe` for D8, otherwise the `sherpa-onnx` engine throws `NoClassDefFoundError` on `kotlin.jvm.internal.Intrinsics` at runtime. Check the patch dependency list before compiling with D8.

## What the build checks

- compilation of Kotlin and Java code;
- packaging of the `.mpp`;
- JVM tests of the extension;
- generation of the `patches-list.json` catalog from the built bundle.

The current catalog contains **19 public patches** for SwiftKey 9.13.21.4.

To verify the committed catalog matches the build output, run `git diff --exit-code -- patches-list.json`.

Live Android validation is done separately: install the APK, open Google Keep, check both models and both dictation modes, then inspect `logcat`.
