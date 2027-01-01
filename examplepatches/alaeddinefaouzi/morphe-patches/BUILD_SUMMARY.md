# Morphe Patches Build Summary

## Changes Made

### 1. Updated Version Constants (`patches/src/main/kotlin/app/morphe/patches/shared/Constants.kt`)

| Game | Old Version | New Version |
|------|-------------|-------------|
| Murderhill | 1.0.5 | **1.1.0** |
| On Raft | 1.0.2 | **1.0.3** |

Also updated the AppTarget description strings to match.

### 2. Updated Build Configuration (`patches/build.gradle.kts`)

- Changed group to `app.morphe.patches`
- Updated metadata to include three games: BroBuddy, Murderhill, On Raft

### 3. Created Build Script (`build_full_mpp.py`)

A Python script that automates the full build process once authentication is configured.

## Patches Included

### BroBuddy (v1.0.3)
- No Ads
- Instant Ad Rewards
- Free Store & Unlimited Currency
- Native IAP Verification Bypass

### Murderhill (v1.1.0) - **UPDATED**
- No Ads
- Instant Ad Rewards
- Free Store
- Native IAP Verification Bypass
- PairIP Anti-Tamper Bypass

### On Raft (v1.0.3) - **UPDATED**
- No Ads
- Instant Ad Rewards
- Free Store
- Native IAP Verification Bypass
- PairIP Anti-Tamper Bypass

## Building the MPP File

### Prerequisites

1. **GitHub Personal Access Token** with `read:packages` permission for `MorpheApp/registry`
   - Create at: https://github.com/settings/tokens
   - Required to download the Morphe Gradle plugin (`app.morphe.patches:2.1.0`)

2. **Java 21+** (for Gradle)

3. **Gradle Wrapper** (included in repo)

### Build Steps

```bash
# Set GitHub token (required)
export GITHUB_TOKEN="ghp_xxxxxxxxxxxxxxxxxxxx"
export GITHUB_ACTOR="your-github-username"

# Run the build script
python build_full_mpp.py
```

Or manually with Gradle:

```bash
# Build patches
./gradlew :patches:buildAndroid --no-daemon

# Generate patches list
./gradlew generatePatchesList --no-daemon
```

### Output

The build produces:
- `patches/build/libs/morphe-patches-<version>.mpp` - The main MPP file
- `release/patches-list.json` - Patch metadata for release
- `release/patches-bundle.json` - Bundle manifest for release

## Verification

After building, verify the MPP contains patches for all three games:

```bash
# Extract and check
unzip -l morphe-patches-*.mpp | grep -E "murderhill|onraft|brobuddy"
```

## Notes

- The Morphe Gradle plugin is hosted on GitHub Packages (private registry)
- Without `GITHUB_TOKEN`, the build will fail with "Plugin not found" error
- The `patches-list.json` in the repo root is auto-generated during release
- Version in `gradle.properties` should be bumped for each release

## Next Release

When ready to release:
1. Bump version in `gradle.properties` (e.g., `version = 1.0.12`)
2. Run build script
3. Create git tag: `git tag v1.0.12 && git push origin v1.0.12`
4. GitHub Actions will build and publish automatically