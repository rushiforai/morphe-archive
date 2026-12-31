# Lithium Morphe Patches

Lithium is an unofficial [Morphe](https://morphe.software/) patch source for Android. It currently supports **Météo-France 8.8.0** (`fr.meteo`).

The eight default patches restore startup and navigation, disable ads and skip the wait for the startup ad to load or close. **Show relative humidity** is optional. It adds current and hourly estimates from Open-Meteo and shares rounded forecast coordinates with that service. No account or API key is needed for personal, non-commercial use.

See the [Météo-France setup guide](apps/meteofrance/README.md) for the required external patches, [humidity screenshots and privacy details](apps/meteofrance/README.md#relative-humidity), and device tests.

## Use a release

[Add Lithium to Morphe Manager](https://morphe.software/add-source?github=PionicLithium/lithium-patches) or enter the repository URL manually.

```text
https://github.com/PionicLithium/lithium-patches
```

Manager downloads the [published release](https://github.com/PionicLithium/lithium-patches/releases). After updating the source, rebuild from your saved input APK. Check saved selections for **Skip startup app-open ad** and enable **Show relative humidity** if you want it.

## Build locally

Use JDK 21 and point `ANDROID_HOME` at your Android SDK to build the optional Android extension. The Unix wrapper uses `curl` and `unzip` to bootstrap Gradle. For the Morphe GitHub Packages registry, put your GitHub username and a classic token with `read:packages` in your **user** Gradle properties file at `~/.gradle/gradle.properties`.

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
