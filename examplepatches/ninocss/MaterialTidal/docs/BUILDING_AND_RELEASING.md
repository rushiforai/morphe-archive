# Building & Releasing MaterialTidal

[← Back to README](../README.md)

---

## Building Locally

### Prerequisites

- **JDK 21** (or newer JDK with `javac`, e.g. Temurin 21 or Android Studio JBR)
- **Android SDK** (`ANDROID_HOME` or `local.properties` `sdk.dir=...`)
- **GitHub Packages authentication** for `https://maven.pkg.github.com/MorpheApp/registry` (read access to packages): set `GITHUB_ACTOR` + `GITHUB_TOKEN` environment variables or `gpr.user` + `gpr.key` in `~/.gradle/gradle.properties`.

### Build & Verify

**Linux / macOS:**

```bash
export GITHUB_ACTOR="<your-github-username>"
export GITHUB_TOKEN="<your-github-pat-with-read-packages>"
./gradlew clean packageZip :patches:verifyLinnProtocol
```

**Windows (PowerShell):**

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:GITHUB_ACTOR = "<your-github-username>"
$env:GITHUB_TOKEN = "<your-github-pat-with-read-packages>"
.\gradlew.bat clean packageZip :patches:verifyLinnProtocol
```

If you have a local `tidal.xapk` (`v2.222.0`) and/or `tidal.apkm` (`v2.220.1`) in the repository root, you can also run full end-to-end bytecode & DEX verification across all patches:

```powershell
.\gradlew.bat :patches:verifyPatchTidal
```

**Build outputs:**
- `.mpp` bundle: `dist/MaterialTidal-patches-<version>.mpp` (and `patches/build/libs/patches-<version>.mpp`)
- Distribution ZIP: `MaterialTidal-patches.zip`

---

## Releasing

Automated builds and GitHub Releases are driven by [`.github/workflows/release.yml`](../.github/workflows/release.yml):

1. **Tag push (`v*`):**
   ```bash
   git tag -a v0.4.0 -m "Release v0.4.0"
   git push origin v0.4.0
   ```
2. **Manual run (`workflow_dispatch`):** Run **Release** from the **Actions** tab with an optional `version`, `prerelease` flag, and custom `release_notes`.

For every release, the workflow:
1. Compiles and verifies `:patches:buildAndroid` and `:patches:verifyLinnProtocol` on `ubuntu-latest`.
2. Packages `dist/MaterialTidal-patches-<version>.mpp` and generates `dist/SHA256SUMS.txt`.
3. Builds release notes from `inputs.release_notes`, the matching `## [<version>]` section in [`CHANGELOG.md`](../CHANGELOG.md), or GitHub's auto-generated release notes API.
4. Publishes the GitHub Release with the `.mpp` bundle and `SHA256SUMS.txt` attached.
5. Updates [`patches-bundle.json`](../patches-bundle.json) and [`patches-list.json`](../patches-list.json) (plus `gradle.properties` if needed) on `main` for stable releases so Morphe Manager detects the update automatically.
