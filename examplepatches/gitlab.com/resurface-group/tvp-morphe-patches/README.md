# TVP Patches

Patches for use with [Morphe](https://github.com/MorpheApp/morphe-manager). They are not affiliated with TVP or Morphe.

TVP VOD and TVP Sport, on phones and on Android TV, play videos and live streams without the ad breaks.
TVP Sport on phones also loses its full screen ad at start and its ad images. Ads that are part of the
broadcast picture stay. The patched apps install next to the original ones.

## Use

Click the button below, or add this address to Morphe Manager: https://gitlab.com/resurface-group/tvp-morphe-patches

<a href="https://morphe.software/add-source?gitlab=resurface-group/tvp-morphe-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

On Android TV, Morphe Manager patches the installed app: turn on the expert mode, select the app and choose
"Use installed app". The option shows only if the patches support the installed version.

## Patches

| App | Package | Version | Patches |
|---|---|---|---|
| TVP VOD | `com.tvp.vodtv.mobile` | 3.6.4 | Disable video ads, Install next to the original |
| TVP VOD (Android TV) | `com.tvp.vodtv.tv` | 3.3.11 | Disable video ads, Install next to the original |
| TVP Sport | `pl.tvp.tvp_sport` | 4.3.2 | Disable video ads, Disable image ads, Install next to the original |
| TVP Sport (Android TV) | `pl.tvp.sport.tv` | 1.0.19 | Disable video ads, Install next to the original |

## Development

Based on [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).

- Build with `./gradlew buildAndroid`. The patches file is `patches/build/libs/patches-*.mpp`.
- Check the patches against app versions with `./gradlew verifyPatches -Papks="a.apk;b.apk"`. It applies every patch
  to each APK and fails if one fails. Split bundles (`.apkm`, `.apks`) have to be merged into one APK first. Add a version to the compatible versions only after it passes and works on a device.

## License

TVP Patches are licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE).
