# Building for developers

## Requirements

- JDK 21;
- Python 3.11 or newer;
- `curl`;
- Android SDK with `platforms;android-36`;
- Morphe Desktop 2.1.1 and R8 9.5.29. The `scripts/bootstrap.py` script downloads them itself and verifies SHA-256.

Point `JAVA_HOME` at the JDK and `ANDROID_HOME` at the Android SDK. Commands are run from the repository root.

## Build the `.mpp`

For an unreleased version, keep its metadata in `patches-bundle-<version>.json`. The catalog checks that file against the compiled MPP. Once the release asset is available, move the versioned file to `patches-bundle.json` and rebuild. This keeps the live Morphe feed on a downloadable version during testing.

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
patches/build/libs/swiftkey-clipboard-patches-0.7.28.mpp
```

## Patch the original APK

For local validation you need the original standalone SwiftKey 9.13.21.4 APK. The command below applies the default patches, including GigaAM:

```sh
java -Xmx8g -jar tools/morphe-desktop-2.1.1-all.jar patch \
  --patches patches/build/libs/swiftkey-clipboard-patches-0.7.28.mpp \
  --validate --bytecode-mode FULL \
  --out artifacts/patched-swiftkey-gigaam.apk \
  /path/to/SwiftKey-9.13.21.4.apk
```

The build machine needs enough heap for Morphe: with `-Xmx3g` it ran out of memory while writing dex and left a stale `result.json`. To diagnose all patches add `--ei 0..24` (all indexes), `--continue-on-error` and `--result-file <file>`; read the final result from the result file rather than the console (the log encoding may mangle output).

Create the `artifacts` folder before running. The command is written for Linux/macOS; in PowerShell use one line or a backtick for line breaks.

The `scripts/patch.sh` script is only meant for validating **Keep clipboard history forever** and excludes the other patches. For a GigaAM build use the command above.

Do not apply patches to an already modified APK: every run must start from the original file. To update an installed modification, keep the signing key.

## Native libraries and APK packaging

The GigaAM resource patch sets `android:extractNativeLibs="true"` in `AndroidManifest.xml`. That keeps the APK compact (~120-125 MB for arm64) and ensures APKs built directly by **Morphe Manager** or **Morphe CLI** (which compress newly added `.so` files) install cleanly without `INSTALL_FAILED_INVALID_APK: Failed to extract native libraries, res=-2`.

When post-processing a release APK:

1. Remove the old `META-INF` signatures and drop unneeded files (non-arm64 `lib/`, stock `assets/ggml-small-q4_1.bin`, and extra `res/raw-*/lp.zip` on `beta` except `res/raw/lp.zip`, `ru`, and `en`).
2. Keep `lib/arm64-v8a/*.so` **deflated (compressed)**, and keep `resources.arsc` and stock-stored `res/raw/fx_*` sound files as **`ZIP_STORED` (uncompressed)** so **Sound & vibration** never throws `Resources$NotFoundException`.
3. Align with `zipalign -P 16 -f 4` (or `zipalign -f 4`).
4. Sign with `apksigner` and the saved keystore.

Verify the result has `extractNativeLibs="true"`, compressed `lib/arm64-v8a/*.so`, `ZIP_STORED` `res/raw/fx_*`, no `armeabi-v7a`, and no `assets/ggml-small-q4_1.bin` (~120-125 MB).

## `--striplibs` flag and D8 dependencies

- Morphe's `--striplibs` flag is treated as the list of ABIs to **keep**, not to strip. The opposite reading produces a build with the wrong ABI instead of the target one. After a build, check the zip contents by ABI: the target set of native libraries must remain inside.
- Build separate x86/x86_64 APKs with this flag only as variants without GigaAM: the sherpa/transcribe native libraries exist for arm64 only, so GigaAM will not work on x86/x86_64.
- Always include `kotlin-stdlib` in `swiftkey.mpe` for D8, otherwise the `sherpa-onnx` engine throws `NoClassDefFoundError` on `kotlin.jvm.internal.Intrinsics` at runtime. Check the patch dependency list before compiling with D8.

## What the build checks

- compilation of Kotlin and Java code;
- packaging of the `.mpp`;
- JVM tests of the extension;
- generation of the `patches-list.json` catalog from the built bundle.

The source catalog contains **23 public patches** for SwiftKey 9.13.21.4. Run `python scripts/check_themes.py /path/to/stock.apk` to verify IDs, stock metadata, archive integrity and style asset paths.

To verify the committed catalog matches the build output, run `git diff --exit-code -- patches-list.json`.

Live Android validation is done separately: install the APK, open Google Keep, check both models and both dictation modes, then inspect `logcat`.
