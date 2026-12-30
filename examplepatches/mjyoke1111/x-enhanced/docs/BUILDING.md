# Building X Enhanced

## Requirements

- JDK 21 (recommended) or JDK 17+
- Android SDK (`platforms;android-36`, `build-tools;36.0.0`)
- GitHub account with `packages:read` access to the Morphe/Piko GitHub Packages registries

## Environment

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk
export GITHUB_ACTOR=<github-user>
export GITHUB_TOKEN=<token-with-packages-read>
```

The Gradle build reads GitHub Packages credentials from `GITHUB_ACTOR` / `GITHUB_TOKEN`
(or `gpr.user` / `gpr.key` Gradle properties).

## Build

```bash
./gradlew :extensions:newx:testDebugUnitTest :patches:test :patches:buildAndroid generatePatchesList
```

Artifacts:

- `patches/build/libs/patches-<version>.mpp` — patch bundle
- `patches-list.json` — machine-readable patch list

If `aapt2` fails on non-x86 hosts, point Gradle at a host-native binary:

```bash
./gradlew buildAndroid -Pandroid.aapt2FromMavenOverride=/path/to/aapt2
```

## Verify

```bash
java -jar morphe-cli.jar list-versions \
  --patches patches/build/libs/patches-<version>.mpp \
  -f com.twitter.android
```

## Release

1. Bump `version` in `gradle.properties`.
2. Run `./gradlew buildAndroid generatePatchesList`.
3. Update `patches-bundle.json` (`version`, `download_url`, `description`).
4. Commit under the project identity and push to `main`.
5. Create a release tagged `v<version>` and upload the `.mpp`, patched APK, metadata JSON files,
   and `SHA256SUMS`.
