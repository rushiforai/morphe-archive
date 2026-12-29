# Development

This project started in [Gemini microG patches #18](https://github.com/ryuya0124/gemini-microg-patches/issues/18).

## Local build

Use a disposable Android test environment. Install JDK 21, Bash, jq, curl, unzip, shasum and Android SDK platform 36 with build-tools 36.0.0. Set ANDROID_HOME to the SDK path. Run from the project root.

- Run `scripts/build.sh` to build `build/antigravity.mpp`. Check `build/list.txt` for the default **Antigravity microG support** patch and the supported Antigravity version.
- The build uses the Kotlin compiler and D8 pinned in `tools.lock.json`. Antigravity obfuscates its Kotlin runtime, so `scripts/CheckRuntimeDex.kt` uses dexlib2 to reject Kotlin runtime references in `extensions/accounts.bin`. Only the `kotlin.Metadata` annotation is allowed.
- Run `scripts/test-native-binding.sh --build-only` after the first build to compile `tests/native-binding/BindingTest.kt` and run the same DEX check. It uses platform 34 when installed and falls back to platform 36. This mode needs no device and removes its temporary files on exit.
- Morphe Manager allows only versions explicitly listed in `AppTarget` in `src/Antigravity.kt`. The only target is `2026.12.18.1048586977` on Android 13 or later (`minSdk = 33`). Leave `versionCodes` unset to accept all ABIs and `versionCode` variants of that version.
- Put one unmodified standalone APK or a complete split set from a single installation in `local/apk/`. Run `scripts/patch.sh` to check the signer and package name of every APK, merge splits if present, build the bundle and produce `build/unsigned.apk`. The patch stops if the required DEX structures are missing or ambiguous.
- With Info-ZIP `zip` installed, `scripts/patch.sh` stores the DEX files uncompressed and runs `zipalign -p 4` on the local unsigned APK. This step leaves the MPP unchanged. If `zip` is unavailable, align the APK manually before signing. Sign locally with your own test key. The clone uses `com.google.android.apps.antigravity.morphe`. Do not upload the APKs, account information or keys.

After `scripts/patch.sh` verifies the package name and minimum SDK, run the compatibility test with `ANDROID_HOME` set. It compares the original and patched `aapt2 dump resources` output for all 74 system colors and checks DEX color constants, argument registers, range instructions and the guarded `TextView` super call. It also verifies the five API 34 field getters, their destination registers and the Camera2 branches for unavailable keys. The patcher and runtime both compile the mapping in `extension/SystemColors.kt`.

```sh
tools/kotlinc/bin/kotlinc scripts/TestApi33Compat.kt -cp tools/morphe-desktop-api.jar -d build/api33-test.jar
java -cp build/api33-test.jar:tools/morphe-desktop-api.jar:tools/kotlinc/lib/kotlin-stdlib.jar TestApi33CompatKt
```

Verify the MPP manifest, `Compatibility` metadata (accent color, official APK SHA-256 signature, file type, form factor), `PatchBundleSignature` round-trip signing, and `CHANGELOG.md` format with `scripts/TestBundleMetadata.kt`:

```sh
tools/kotlinc/bin/kotlinc scripts/TestBundleMetadata.kt -cp tools/morphe-desktop.jar -d build/metadata-test.jar
java -cp build/metadata-test.jar:tools/morphe-desktop.jar:tools/kotlinc/lib/kotlin-stdlib.jar TestBundleMetadataKt
```

## Packaging a stable release

After validating `build/antigravity.mpp`, run `scripts/package.sh` without rebuilding. The script reads `Version` from the MPP manifest, copies the tested bundle unchanged, optionally signs the release copy with `PatchBundleSignature` (Ed25519) when `MORPHE_SIGNING_KEY_FILE` (or `MORPHE_SIGNING_KEY`) is set and writes `"public_key"` into `patches-bundle.json`, and writes and verifies `SHA256SUMS`. Never commit signing keys to the repository.

For v0.3.0 the output directory is `build/release/0.3.0/`. Attach only these three files to the stable [v0.3.0 release](https://github.com/ryuya0124/antigravity-microg-patches/releases/tag/v0.3.0).

- `antigravity-microg-patches-0.3.0.mpp`
- `patches-bundle.json`
- `SHA256SUMS`

Use [docs/releases/v0.3.0.md](docs/releases/v0.3.0.md) for the release notes. At release time, also copy `build/release/0.3.0/patches-bundle.json` to `patches-bundle.json` at the repository root so the README button points Morphe Manager to the same stable bundle. Check that the two JSON files are identical.

## Host-side hook discovery (DexKit 2.3.1)

The patch and the optional host-side DexKit 2.3.1 scanner share the exact strings in `config/hook-discovery.tsv`. Keep leading and trailing spaces intact. The build includes the rules in the MPP. DexKit itself stays on the host.

- `scripts/setup-dexkit.sh` prepares pinned DexKit 2.3.1 under `tools/dexkit-src-2.3.1` (JDK 17, CMake, Ninja).
- `scripts/discover-hooks.sh <path-to-apk>` scans the rules in `config/hook-discovery.tsv` and caches JSON reports in `build/discovery/`.
- See [analysis/dexkit/README.md](analysis/dexkit/README.md) for details.

See [test results and startup benchmarks](TESTING.md). This independent project is not affiliated with Google. The MIT license covers the patch sources. The manifest utilities and patch index builder come from [Gemini microG patches](https://github.com/ryuya0124/gemini-microg-patches). Third-party tools and Android apps retain their own licenses.
