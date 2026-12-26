# blurp76 Morphe Patches

Source-only compatibility patches for the original Discogs Android application.

## Repository boundary

This repository intentionally does **not** contain:

- APK files or decompiled application trees
- Discogs classes, resources, icons, or signing material
- Generated patch bundles
- Credentials or private signing keys

Users must supply an original APK they are legally allowed to use. The patch
targets Discogs `2.39.8`; it is not a redistribution of that application.

## Current patches

`Auth0 compatibility` updates the Auth0 client, callback URI, manifest scheme,
and authentication and network feature-flag decisions for Discogs 2.39.8.

`Skip legacy update screen` bypasses the app's local update-required screen.
It does not change the app's reported version elsewhere or bypass server-side
checks. Both patches are experimental; successful login is not guaranteed.
The network change has not yet been verified on a phone; login and wantlist
synchronization should be tested again after patching.

`64-bit collection instance IDs` widens collection instance IDs in the models,
Realm storage, and collection actions. It is experimental and requires phone
testing with large IDs. Back up unsynced data before testing synchronization.

`Restore collection value sorting` is optional and enables the existing
minimum, median, and maximum value display and sort options. It uses the signed-in
account's authenticated client to fetch converted sales statistics and matches
them by collection instance ID. It depends on `64-bit collection instance IDs`.
If value retrieval fails, collection sync continues without those values; a
later successful sync can restore them. The Morphe-built test app was checked
on a phone with all six value sort options; the patch remains experimental.

`Install alongside Discogs` uses package `com.discogs_mod.app` and updates its
provider authorities and receiver permission. It can be disabled when patching.
The cloned app has separate local data. Login callback routing with both apps
installed has not been verified and may require selecting the patched app.

## Build

Increment the patch version in `gradle.properties` for each new test build.

An Android SDK with platform 29 and build tools 36.1.0 is required.

```powershell
.\gradlew.bat buildAndroid
```

The generated bundle is written to `patches\build\libs`. The exact verified
source APK identity is recorded in [TARGET.md](TARGET.md).
To run the value-mapping tests, use
`.\gradlew.bat :extensions:collection-values:testDebugUnitTest`.

## Releases

The included GitHub Actions workflow uses semantic-release to build and publish
bundles and update Morphe source metadata. Conventional `fix:` and `feat:`
commits trigger releases: `dev` produces pre-releases and `main` produces stable
releases. The release version is determined from Git tags and commit history,
not the manually chosen local build version. Repository Actions permissions must
allow the workflow to write contents and create pull requests.

## Legal note

Keeping the application out of this repository reduces redistribution of
third-party code and assets, but does not by itself establish that patching or
distribution is permitted. Review the applicable terms and obtain permission
where required.
