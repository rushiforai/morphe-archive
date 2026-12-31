# App patches

| App | Package | Supported version | Guide |
| --- | --- | --- | --- |
| Météo-France | `fr.meteo` | 8.8.0 | [Patch selection and testing](meteofrance/README.md) |

## Add an app

1. Copy [`_template`](_template/README.md) to `apps/<app-slug>/`. Gradle skips the template.
2. Put Kotlin code in `src/main/kotlin/<package>/` and any required resources in `src/main/resources/`. The shared `:patches` module discovers both directories automatically.
3. Declare the package and tested versions in the patch compatibility metadata. Document prerequisites, patch interactions, device tests and limitations in the app README.
4. Update this table and the [main README](../README.md).

## Android extensions

The [humidity extension](../extensions/humidity/src/main/java/app/morphe/extension/meteofrance/Humidity.java) contains the Android views and Open-Meteo client. The [Kotlin patch](meteofrance/src/main/kotlin/app/names/patches/meteofrance/HumidityPatch.kt) connects them to the forecast screen. Keep network access opt-in and document any data sent to third parties.

## Verify a change

Run from the repository root using the [local build setup](../README.md#build-locally).

```sh
./gradlew clean :patches:buildAndroid :patches:generatePatchesList
```

Check the generated [patch list](../patches-list.json) for names, defaults and supported versions. Import the main `patches-<version>.mpp` file. Gradle can also produce documentation and source archives with the same extension.

Check both default and optional selections on the intended input. On a device, test current conditions and switch between hours with different numbers of weather rows. Verify that the percentage and source link fit when gusts, rain risk and UV are all visible.

The release workflow generates the patch list, bundle manifest, version and changelog. Leave those files out of feature commits.
