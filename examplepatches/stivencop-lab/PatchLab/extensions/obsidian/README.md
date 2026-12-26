# PatchLab Obsidian Advanced — Native Android DEX & TypeScript Runtime

This directory holds the full source code for the two runtime layers injected by `ObsidianCorePatch.kt`:

1. **`android/src/main/java/app/patchlab/obsidian/`** — 9 Java classes compiled with `javac` (JDK 21, `--release 11`) + Android `d8` (`--min-api 24`) into:
   - `patches/src/main/resources/app/morphe/patches/obsidian/patchlab-obsidian-ext.dex`
   - `patches/src/main/resources/app/morphe/patches/obsidian/patchlab-obsidian-ext.dex.b64`
2. **`typescript/src/`** — 7 TypeScript modules compiled with `tsc` (`tsconfig.json`) and concatenated deterministically into:
   - `patches/src/main/resources/app/morphe/patches/obsidian/web/patchlab-runtime.js`

## Rebuilding Generated Runtime Artifacts

Before running `./gradlew :patches:generatePatchesList :patches:build`, regenerate the compiled DEX and JS runtime artifacts from source:

```bash
export ANDROID_SDK_ROOT=/path/to/android-sdk
bash extensions/obsidian/build_extensions.sh
```

### Verified Reference Checksums (Obsidian 1.15.1 Build)
- `patchlab-obsidian-ext.dex`: `58,472` bytes — SHA-256 `308c88ef9545efc1c15e584fae3d3908e9393188733bd1e2d56d5a2b43ce81c`
- `patchlab-runtime.js`: `128,538` bytes (`node --check` PASS)
- `patches-0.16.0-obsidian.mpp`: `1,278,990` bytes — SHA-256 `c93fe6c9cccf2cc397dd4507cba39f63cd406dc144b525ab9b125de852f21287`
