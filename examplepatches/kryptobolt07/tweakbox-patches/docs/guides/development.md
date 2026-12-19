# Developer Setup

Contributor setup for **Tweakbox Patches**. For the patch workflow see `docs/guides/verify-loop.md`. For upstream background see the [Morphe development docs](https://github.com/MorpheApp/morphe-documentation/tree/main/docs/morphe-development) and the [patcher docs](https://github.com/MorpheApp/morphe-patcher/tree/main/docs).

## Prerequisites

- **A full JDK 21 or newer** (CI uses Temurin 21). It must include `javac`: a JRE-only Java fails the extension build with "does not provide the required capabilities: [JAVA_COMPILER]". Check with `javac -version`; point `JAVA_HOME` (and `org.gradle.java.installations.paths` in `$GRADLE_USER_HOME/gradle.properties`) at the JDK.
- **Android SDK** with a platform matching `compileSdk` (extensions are built as Android modules). Set `ANDROID_HOME`, or `sdk.dir` in a git-ignored `local.properties`.
- **GitHub Packages token:** the Morphe Gradle plugin and patcher are published to GitHub Packages, which needs authentication even for public packages. Either:
  - add `gpr.user = <github user>` and `gpr.key = <PAT with read:packages>` to `~/.gradle/gradle.properties` (never the repo's `gradle.properties`), or
  - `gh auth refresh -s read:packages`, then `export GITHUB_ACTOR=<github user> GITHUB_TOKEN=$(gh auth token)`.
- **Node.js** (LTS) for `npm run check` and the release tooling.
- **Morphe Desktop** for L2/L3: `gh release download -R MorpheApp/morphe-desktop --pattern '*-all.jar' -D tools` (`tools/` is git-ignored), or set `MORPHE_DESKTOP_JAR`.
- **adb** (Android platform-tools) and an emulator or test device for L3.
- [jadx](https://github.com/skylot/jadx) and [apktool](https://apktool.org) **3.x** for reverse engineering (`scripts/decompile.sh` runs both). Older distro apktool packages (2.7) fail on current Android resource tables.
- Optional speed-ups: [scrcpy](https://github.com/Genymobile/scrcpy) (mirror and record the device), [Frida](https://frida.re) with a matching `frida-server` (confirm a method is the right one at runtime before writing a fingerprint), and an HTTP proxy such as HTTP Toolkit (find server field and flag names to use as anchors).

### Environment variables

| Variable | Used by | Purpose |
|---|---|---|
| `ANDROID_HOME` | Gradle, emulator | Android SDK location (or `sdk.dir` in `local.properties`) |
| `GRADLE_USER_HOME` | Gradle | Where Gradle caches live and where `gpr.user` / `gpr.key` go (default `~/.gradle`) |
| `MORPHE_DESKTOP_JAR` | `scripts/patch-apk.sh` | Morphe Desktop jar (default: newest `tools/morphe-desktop-*-all.jar`) |
| `TWEAKBOX_ANALYSIS` | `scripts/decompile.sh` | Store decompiled apps on a roomier disk; `analysis/<package>` becomes a symlink |

Decompiles (1–3 GB per app version), Gradle caches, SDK images and the IDE add up quickly. Put them on a disk with room via these variables. `artifacts/` may also be a symlink to another disk (it is git-ignored).

`scripts/patch-apk.sh` automatically prunes `artifacts/patched/<apk>/` to the **3 newest run directories** after each successful run (one patched APK + logs per run). Override with `PATCH_KEEP=<n>` or `PATCH_KEEP=0` to disable. The emulator's `userdata-qemu.img.qcow2` grows independently and must be wiped manually when you want a clean device state.

## Commands

```bash
npm ci                               # release tooling (also needed for local semantic-release dry runs)
npm run brief -- [feature]           # <30-line startup brief (pins, decompile state, TODO, spec, notes)
npm run apk:slice -- <pkg> <ver> <target>  # single method + callers/callees + inline anchor/DEAD_END notes
npm run verify                       # sync docs, run strict repo checks and tooling tests
npm run test:tooling                 # tests for the repo's own scripts
./gradlew buildAndroid               # patches/build/libs/patches-<version>.mpp (+ checkAndroidApi)
./gradlew check                      # compile, Android API check, extension unit tests
scripts/decompile.sh <app.apk>       # jadx + apktool into analysis/<package>/<version>/
scripts/patch-apk.sh <app.apk>       # build + patch with --validate, output in artifacts/patched/
scripts/patch-apk.sh --install <apk> # same, then install on the adb device
```

`scripts/patch-apk.sh --help` lists every option (use `--quiet` for a concise inner-loop summary). Extra Morphe Desktop flags go after `--`, for example `-- -d "Some patch" --striplibs arm64-v8a`.

### Emulator on a two-GPU laptop

On the maintainer's machine (`/opt/dev/bin`, on `PATH` via `/opt/dev/env.sh`), start the `tweakbox-api35` AVD with `tweakbox-emulator`:

```bash
tweakbox-emulator -gpu host -no-snapshot             # NVIDIA dGPU (default)
tweakbox-emulator --gpu amd -gpu host -no-snapshot   # AMD iGPU (or --igpu); --dgpu forces NVIDIA
```

`TWEAKBOX_GPU=amd` changes the default. Other arguments go to `emulator`. The launcher keeps OpenGL and Vulkan on the same GPU. If they end up on different GPUs, the emulator crashes as soon as an app uses Vulkan (Chromium/WebView, which Reddit loads), logging `bad color buffer handle`. Don't run the bare `emulator` with Vulkan on, and `-feature -Vulkan` is no longer needed.

## Repository layout

| Path | What |
|---|---|
| `patches/src/main/kotlin/app/tweakbox/patches/` | Patches and fingerprints, one folder per app and feature (`patches/AGENTS.md`) |
| `patches/src/main/kotlin/app/tweakbox/patches/shared/Constants.kt` | `Compatibility` declarations (app targets, pinned versions) |
| `patches/build.gradle.kts` | Bundle metadata (`about`), Android API check |
| `extensions/<module>/` | Java code merged into the patched app (`.mpe`, `extensions/AGENTS.md`) |
| `docs/` | 5 buckets: `specs/`, `apps/`, `TODO.md`, `decisions/`, `journal/` + `guides/` |
| `scripts/` | Zero-dep Node & shell CLIs (`brief`, `apk:slice`, `anchors`, `check`, `decompile.sh`, `patch-apk.sh`) |
| `tests/tooling/` | `node:test` suites for `scripts/` |
| `analysis/`, `artifacts/`, `tools/` | Local only, git-ignored: decompiles, patch results, downloaded jars |

## Adding a new app

1. Add a `Compatibility` for the app in `shared/Constants.kt`, with the exact version you will test.
2. Create `patches/.../patches/<app>/` and, if the app needs Java code, an extension module `extensions/<app>/`. Copy `extensions/extension/build.gradle.kts`, set `name = "extensions/<app>.mpe"` and `namespace = "app.tweakbox.extension.<app>"`, then register it with `extendWith("extensions/<app>.mpe")`.
3. Create the app dossier `docs/apps/<app>/README.md` (with its feature & patch status table) and a spec in `docs/specs/<app>-<feature>.md`.
4. Follow `docs/guides/verify-loop.md`.

## Extension unit tests

Pure extension logic can be tested with JUnit, as upstream Morphe does. Add `testImplementation` dependencies and `testOptions { unitTests.isReturnDefaultValues = true }` to the module, put tests in `extensions/<module>/src/test/java/`, and run `./gradlew check`.
