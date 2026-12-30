# 9GAG Patches

Patches for use with [Morphe](https://github.com/MorpheApp/morphe-manager). They are not affiliated with 9GAG or Morphe.

9GAG without ads, without tracking and without the screen that asks to accept personalized ads or to pay.
The features of the PRO subscription stay locked.

## Use

Click the button below, or add this address to Morphe Manager: https://gitlab.com/resurface-group/9gag-morphe-patches

<a href="https://morphe.software/add-source?gitlab=resurface-group/9gag-morphe-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

The patched app has a different signature, so uninstall the original app first.

## Patches

| App | Package | Version | Patches |
|---|---|---|---|
| 9GAG | `com.ninegag.android.app` | 8.30.07 | Disable ads, Disable tracking, GIF controls, Show downvote count, Skip consent screen |

- **Disable ads** removes the ads and the promoted posts. The ad SDKs do not start.
- **Disable tracking** turns off Firebase Analytics, Mixpanel, Piwik, the remote log and crash reports, and removes
  the access to the advertising ID.
- **GIF controls** shows the time bar of videos on GIFs too, to pause and seek them.
- **Show downvote count** shows the number of downvotes in the feed, not only after opening a post.
- **Skip consent screen** rejects all tracking purposes. The consent service (Didomi) still gets that answer.

The app still contacts the 9GAG servers, Firebase (notifications and remote settings) and Helpshift (support chat).

## Development

Based on [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).

- Build with `./gradlew buildAndroid`. The patches file is `patches/build/libs/patches-*.mpp`.
- Check the patches against app versions with `./gradlew verifyPatches -Papks="a.apk;b.apk"`. It applies every patch
  to each APK and fails if one fails. Add a version to the compatible versions only after it passes and works on a device.

## License

9GAG Patches are licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE).
