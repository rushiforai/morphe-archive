# FilmCraft contributor guide

## Scope

- Target: NeoFilm 1.6.5 (build 52), package `com.zerodev.neofilm`.
- FilmCraft version: 1.3.0.
- Integration branch: `dev`.
- Work on a separate branch and open a pull request into `dev`. Do not force-push protected branches or publish without maintainer approval.
- Keep support for newer NeoFilm versions separate from the stable release.
- Read the [user guide](docs/USER_GUIDE.md), [technical notes](docs/HOOK_MAP.md) and [testing report](docs/TESTING.md).

## Verification

Use JDK 21 and the configured Android SDK. Run these checks before submitting changes:

```sh
scripts/test-color-lab.sh
scripts/test-analog.sh
./gradlew buildAndroid checkAndroidApi --no-daemon
```

Compilation and host tests are not proof of application startup, device compatibility or billing behavior. Report device tests separately, and distinguish observed results from assumptions.

## Engineering

- Preserve existing settings and data. Patch-time options provide initial defaults; saved user preferences take precedence.
- Preserve the original app's legitimate purchase entitlements and subscription handling.
- Use stable structural matching and validate bytecode changes; do not assume obfuscated identifiers remain stable between versions.
- Retain license and attribution notices for third-party code.
- Never commit credentials, signing keys, APK/XAPK files, compiled bundles or private development artifacts.
- Update the feature documentation and changelog when user-visible behavior changes.
