# Toolchain, building and signing

The everyday build-and-apply commands are in [AGENTS.md](../AGENTS.md#morphe-cli-and-signing). This page has the
setup and the details behind them.

## What you need

| Software | Needed for | Notes |
|---|---|---|
| JDK 27 | everything | CI uses Azul Zulu 27. On this machine: `JAVA_HOME=/usr/lib/jvm/java-27-openjdk`. Gradle comes from the wrapper. |
| Android SDK | the `extensions/*` modules | Point Gradle at it with `ANDROID_HOME` or `local.properties` (`sdk.dir=…`, gitignored). It needs the platform the Android Gradle plugin asks for, plus build-tools. |
| `apksigner` | verifying a patched APK's signer | In the SDK's `build-tools/<version>/`, not always on `PATH`. |
| `adb` and a virtual device | device testing | `tools/check-device.sh` reports the attached emulator. |
| Morphe CLI | applying and testing the bundle | Installed with Homebrew as `morphe`. |
| Python 3 | `tools/*.py`, the README generator | Standard library only, except `tools/device_test.py`. |
| [uv](https://docs.astral.sh/uv/) | `tools/device_test.py` | Installs that script's one library, uiautomator2, outside the repository. |
| jadx / apktool | re-resolving fingerprints | Optional, but needed to read a new APK version. |
| Node.js + npm | release tooling | Runs in CI; local builds don't need it. |
| An ARM Android phone | checks an emulator cannot do | Optional: running an ARM Stockfish engine, for example. |

No build credentials are needed: the plugin resolves from the Gradle Plugin Portal and the patcher from Maven
Central. Never put credentials in the committed `gradle.properties`.

## Library pins

Versions are pinned in `gradle/libs.versions.toml`, and the `software.morphe.patches` plugin in
`settings.gradle.kts`. **The plugin, `morphe-patcher` and `smali` pins move together**: the catalog, not the
plugin version, chooses the patcher. Copy the set from the current
[morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) and keep it aligned with the
Morphe Desktop used for testing (its jar has `app/morphe/patcher/version.properties`).

The resolved patcher version is stamped as `Patcher-Version:` in the bundle's manifest, but Morphe Desktop
doesn't check it when loading. Compiling against an older patcher than the user's is safe; a newer one fails at
patch time with `NoSuchMethodError`/`NoClassDefFoundError` for users who have not updated.

## Building

`./gradlew :patches:buildAndroid` writes:

- `patches/build/libs/patches-<version>.mpp`: the bundle for Morphe.
- `extensions/<app>/build/morphe/extensions/<app>.mpe`: each compiled extension, folded into the bundle at the
  path in the app's `Constants.EXTENSION_FILE`.

It also runs `checkAndroidApi`, which desugars the patches with D8 and checks every class against the Android API
26 signatures. Violations are reported to `patches/build/reports/animalsniffer/`. `./gradlew clean` also removes
the bundles you were testing.

The release CI bumps the version and runs `:patches:generatePatchesList`; don't commit the result of a local run.

## The Morphe CLI

`brew upgrade` moves the CLI often, so every CLI version in this repository is an observation, not a pin. If an
apply dies on an unknown flag or a changed default, check `morphe patch --help` before touching a fingerprint.
In `list-patches`, `--patches` is the long form and `-p` means `--with-packages`.

The Homebrew launcher sets `MORPHE_DATA_DIR` to a path that is not writable and falls back to `~/morphe`, so
export it as `$PWD/.tmp/_shared/morphe-data`.

`--unsigned` is for static checks only: the output cannot be installed over an existing build. In the Morphe
Desktop GUI, import the project keystore as the signer; don't let it create a new key.

Old bundles pile up in `patches/build/libs/`, and `sort -V` puts `patches-1.16.0-dev.1.mpp` after
`patches-1.16.0.mpp`. Pick the newest by modification time.

`tools/apply_check.sh <stock-file>` runs the fingerprint check, applies the newest bundle with `--validate` and
checks the log ([quality.md](quality.md#local-checks)).

## The signing key

| | |
|---|---|
| File | `~/Projects/hyzor/.signing/hyzor-morphe-patches.keystore` (PKCS12) |
| Alias | `morphe` (lowercase; **not** Morphe's `Morphe` default) |
| Passwords | exported by `~/Projects/hyzor/.signing/env` (mode 600, never committed) |
| Certificate SHA-256 | `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a` |

`.gitignore` blocks `*.keystore`, `*.jks`, `*.p12`, `*.pfx` and `*.bks`. The older `hyzor-morphe.keystore` in the
same folder (BKS, alias `Morphe`) is a different key; don't use it. Installs signed with it, or with one of the
older per-app keys, must be uninstalled once.

Verify the output signer:

```bash
APKSIGNER="${ANDROID_HOME:-$HOME/Android/Sdk}/build-tools/36.0.0/apksigner"
"$APKSIGNER" verify --min-sdk-version 24 --print-certs \
  .tmp/<app>/<version>/out/<app>-<version>-patched.apk
# Signer #1 certificate SHA-256 digest: 07c15a63…
```

Morphe writes a v2 signature without a v1 JAR signature; without `--min-sdk-version 24`, `apksigner` reports
`Missing META-INF/MANIFEST.MF`.

**If the key is lost**, every app patched with it must be uninstalled before a differently signed build installs.
Keep a private backup of `~/Projects/hyzor/.signing/`.
