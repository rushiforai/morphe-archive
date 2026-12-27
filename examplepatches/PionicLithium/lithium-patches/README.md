# Lithium Morphe Patches

Lithium is an unofficial [Morphe](https://morphe.software/) patch source for Android. It currently supports **Météo-France 8.8.0** (`fr.meteo`).

The eight patches restore startup and navigation, use the app's built-in no-op ad services and skip the splash ad. Read the [Météo-France guide](apps/meteofrance/README.md) before patching. It covers the external prerequisite, patch selection and device tests.

## Use a release

[Add Lithium to Morphe Manager](https://morphe.software/add-source?github=PionicLithium/lithium-patches) or enter the repository URL manually.

```text
https://github.com/PionicLithium/lithium-patches
```

Manager downloads the [published release](https://github.com/PionicLithium/lithium-patches/releases). To test changes from this checkout before release, build and import a local bundle.

## Build locally

Use JDK 21. The Unix wrapper uses `curl` and `unzip` to bootstrap Gradle. For the Morphe GitHub Packages registry, put your GitHub username and a classic token with `read:packages` in your **user** Gradle properties file at `~/.gradle/gradle.properties`.

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_TOKEN
```

Alternatively, set `MORPHE_GPR_USER` and `MORPHE_GPR_KEY` in the environment. Keep credentials outside the repository.

```sh
./gradlew clean :patches:buildAndroid
```

This runs the Android API check and builds `patches/build/libs/patches-<version>.mpp`. Import that file into Morphe Manager or Desktop. Local builds are unsigned unless a signing key is configured.

## Contribute

See [app folders and verification](apps/README.md). The shared [patches module](patches/build.gradle.kts) packages all apps into one bundle. Release history is in the [changelog](CHANGELOG.md).

## License

[GPL-3.0-only](LICENSE). See [NOTICE](NOTICE) for attribution and affiliation information.
