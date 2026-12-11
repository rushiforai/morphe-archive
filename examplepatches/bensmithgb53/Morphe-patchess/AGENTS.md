# Morphe Patches Repository (`bensmithgb53/Morphe-patchess`)

## Build & Verification
- **Prerequisites:** `C:\Users\casel\.gradle\gradle.properties` must define `gpr.user` and `gpr.key` (GitHub PAT with `read:packages`) for `maven.pkg.github.com/MorpheApp/registry`.
- **Clean Build:**
  ```powershell
  .\gradlew.bat clean buildAndroid --console=plain
  ```
- **Outputs:**
  - Patch bundle: `patches/build/libs/patches-<version>.mpp` (version comes from `gradle.properties`).
  - Compiled extension DEX inside the `.mpp`: `extensions/extension.mpe`.
- **Verify `.mpp` & `extension.mpe`:**
  1. Open `patches/build/libs/patches-<version>.mpp` as a zip and confirm all `*PatchKt.class`, fingerprint classes, and `extensions/extension.mpe` are present.
  2. Extract `extensions/extension.mpe` and run `dexdump.exe` (from `$env:ANDROID_HOME\build-tools\36.0.0\dexdump.exe`) to verify all extension classes and hooked method names.
  3. Never manually edit generated release files (`patches-bundle.json`, `patches-list.json`, `PATCHES.md`, `CHANGELOG.md`) — `semantic-release` manages them.

## Release Workflow (`main` & `dev`)
- Pushing `feat:` or `fix:` commits to `main` triggers `.github/workflows/release.yml` (`semantic-release`):
  - Bumps `gradle.properties` (`feat:` -> minor, `fix:` -> patch), runs `./gradlew generatePatchesList`, updates `CHANGELOG.md`, `PATCHES.md`, `README.md`, `patches-list.json`, and `patches-bundle.json`.
  - Publishes a GitHub Release with `patches-<version>.mpp` attached and back-merges `main` -> `dev`.
- Always run `git pull --rebase origin main` after a release finishes before making new commits.
- `README.md`'s **Add to Morphe** button (`https://morphe.software/add-source?github=bensmithgb53/Morphe-patchess`) reads `patches-bundle.json` on `main`.

## Project Layout
- `patches/src/main/kotlin/app/template/patches/shared/Constants.kt` — `Compatibility` / `AppTarget` definitions.
- `patches/src/main/kotlin/app/template/patches/<app>/` — Patch definitions and `Fingerprint` objects.
- `extensions/extension/src/main/java/app/template/extension/` — Java runtime extension code compiled into `extensions/extension.mpe` (must pass API 26 AnimalSniffer + R8).
- `extensions/proguard-rules.pro` — Keeps non-Kotlin extension classes unobfuscated.

## Automatic Documentation Rule
Whenever you create, update, or reverse-engineer patches for any target app in this repository, you MUST create or update `.agents/rules/<appname>.md` (with `trigger: model_decision` YAML frontmatter) with the current patch list, exact Kotlin/Java file paths, and all discovered class/method/DEX mappings before committing.
