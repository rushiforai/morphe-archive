# AGENTS.md — TheFit

Ad-removal Morphe bytecode patch bundle (`.mpp`) + standalone smali repacker for Da Fit (`com.crrepa.band.dafit`).

- **Repo**: `Sayan201/TheFit` (`main`) · **Group**: `app.thefit` · **Version**: `1.2.0` (`gradle.properties`) · **License**: GPLv3
- **Target app**: Da Fit `com.crrepa.band.dafit` — versions `2.8.4`, `2.9.25`, `2.9.26` (+ experimental `version = null` target) in `patches/src/main/kotlin/app/thefit/patches/shared/Constants.kt`
- **Stack**: Gradle + `app.morphe.patches:2.1.0` · `morphe-patcher:2.3.0` · `smali:4220ae75f7` · `gson:2.15.0` · JDK 21 (Morphe bundle) / JDK 17 (repack & legacy FireBoltSync workflow) · Python 3 (`scripts/patch_dafit.py`)

## Layout

| Path | Purpose |
| --- | --- |
| `patches/src/main/kotlin/app/thefit/patches/dafit/ad/RemoveAdsPatch.kt` | Main Morphe patch entry point (`removeAdsPatch`, default `true`) |
| `patches/src/main/kotlin/app/thefit/patches/dafit/ad/Fingerprints.kt` | Bytecode fingerprints across v2.8.4–v2.9.26 |
| `patches/src/main/kotlin/app/thefit/patches/shared/Constants.kt` | `COMPATIBILITY_DAFIT` target version list |
| `patches/src/main/kotlin/util/PatchListGenerator.kt` | Regenerates `patches-list.json` |
| `scripts/patch_dafit.py` | Standalone apktool/smali patcher (auto-detects v2.8.4 vs v2.9.25/2.9.26 layouts) |
| `input/` | Reference APK(s) for `repack-dafit.yml` (e.g., `dafit-v2.8.4.apk`) |
| `patches-list.json`, `patches-bundle.json` | Release metadata (`patches-list.json` is generated; `patches-bundle.json` tracks release download URL/version) |
| `FireBoltSync-Android-Project.zip` | Legacy separate Android project built by `build-apk.yml` (unrelated to Da Fit patching) |

## Patch Architecture & Gotchas

- **Intentional exception — rewarded video ads**: Do NOT remove rewarded ads in the premium watch-face flow (`h72.saveFreeApplyQualification`); they are user-initiated unlock currency. Any removal must be a separate opt-in patch that grants the reward.
- **Unfiltered fingerprint trap**: Da Fit's view interfaces declare `renderAdView(boolean)`, `renderAdView(RequestCreator, String)`, and `renderGoogleAdView(boolean)` with identical signatures to the fragments. Always pin R8-obfuscated fragments with instruction filters in `Fingerprints.kt`, or patcher validation fails with 2 matches.
- **Cross-version compatibility**: Version-specific fingerprints use `fingerprint.methodOrNull` so missing targets skip cleanly instead of failing. Only `BandExtendListFingerprint` is required (`method`).
- **Two patch surfaces**: When adding/changing ad-removal targets, check whether `scripts/patch_dafit.py` should mirror the edit too.
- **Release bundle version**: Bump `version` in `gradle.properties` (and update `patches-bundle.json` URL/version) before pushing changes under `patches/**`, or CI overwrites the existing `v<version>` release assets with `--clobber`.
- **GitHub Packages auth**: Local Gradle builds require `GITHUB_ACTOR` + `GITHUB_TOKEN` (or `gpr.user` / `gpr.key`) with `read:packages` for `https://maven.pkg.github.com/MorpheApp/registry`.

## Conventions

- `kotlin.code.style=official`.
- Root `settings.gradle.kts` retains template name `morphe-patches-template`.
- Keep changes minimal and scoped; docs-only commits to `main` can use `[skip ci]` (note `build-apk.yml` otherwise runs on every push to `main`).

## Build & CI

```sh
export GITHUB_ACTOR=<user> GITHUB_TOKEN=<token-with-read:packages>
./gradlew :patches:buildAndroid :patches:generatePatchesList
# Output: patches/build/libs/patches-<version>.mpp + patches-list.json

# Standalone smali repack (no Morphe):
apktool d -f input/dafit-v2.9.26.apk -o build/dafit
python3 scripts/patch_dafit.py build/dafit
apktool b build/dafit -o build/dafit-unsigned.apk
```

- **`.github/workflows/build-morphe-patch.yml`**: Triggers on push to `main` touching `patches/**`, `gradle/**`, Gradle files, or workflow itself (+ `workflow_dispatch`). Builds `.mpp`, uploads artifact, creates/updates `v<version>` GitHub Release.
- **`.github/workflows/repack-dafit.yml`**: Triggers on `input/**`, `scripts/**`, or workflow itself (+ `workflow_dispatch` with `apk` input). Decompiles (falls back to `-r` raw resources if aapt2 hits vendor conflicts), runs `patch_dafit.py`, zipaligns, signs with throwaway key, uploads artifact.
- **`.github/workflows/build-apk.yml`**: Legacy workflow that unzips and builds `FireBoltSync-Android-Project.zip` on every push to `main`.

## Maintenance Rule (Required)

- **Always keep `AGENTS.md` up to date**: Any modification to this repo — including dev/prerelease bumps, version or supported Da Fit target changes, patch/fingerprint edits, `patch_dafit.py` updates, or CI/workflow changes — MUST update this file in the same commit with the latest verified info. Keep it compact and token-efficient.
