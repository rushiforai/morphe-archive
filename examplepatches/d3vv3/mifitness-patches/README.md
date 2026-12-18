# Mi Fitness Patches

Patches for [Xiaomi Mi Fitness](https://play.google.com/store/apps/details?id=com.xiaomi.wearable) (`com.xiaomi.wearable`), for use with [Morphe](https://morphe.software/).

## About

Mi Fitness hides some features depending on the brand of your phone or on what Xiaomi's servers say about your watch. These patches turn them back on.

- **Enable calendar sync**: Syncs your phone calendar to the watch on any phone. Normally this only works on Xiaomi, Redmi and POCO phones, and on some vivo, OPPO and Honor phones.
- **Enable camera settings**: Shows the camera settings page, so you can use the watch as a remote camera shutter on watches that hide it.
- **Force English locale**: Forces the watch to use English, whatever the phone language is. Off by default.
- **Fix login**: Lets you log in to your Xiaomi account in the patched app. Included automatically by the other patches.

Tested with Mi Fitness 3.60.0i on a Pixel 8a and a Redmi Watch 6.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/d3vv3/mifitness-patches

<a href="https://morphe.software/add-source?github=d3vv3/mifitness-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/d3vv3/mifitness-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Mi Fitness**](PATCHES.md#mi-fitness-comxiaomiwearable) | 4 | `3.60.0i` | [`com.xiaomi.wearable`](https://play.google.com/store/apps/details?id=com.xiaomi.wearable) |
<!-- PATCHES_END -->

## Development

- Make all changes on the `dev` branch. Merge `dev` into `main` (no squash) for a stable release.
- Build the patches with `./gradlew buildAndroid`. The bundle is written to `patches/build/libs/patches-*.mpp`.
- Apply them locally with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):

  ```sh
  java -jar morphe-desktop-*-all.jar patch -p patches/build/libs/patches-*.mpp --validate -o patched.apk mifitness.apk
  ```

- Use [semantic commit](https://www.conventionalcommits.org/) messages. `feat:` and `fix:` create a new release, `chore:` does not.
- Do not edit the generated files (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) by hand.

## Credits

`Fix login` and `Force English locale` are based on the patches from [ReVanced Patches](https://gitlab.com/ReVanced/revanced-patches).

## License

These patches are licensed under the [GNU General Public License v3.0](LICENSE), with the additional conditions in [NOTICE](NOTICE). This project is not affiliated with Morphe, ReVanced or Xiaomi.
