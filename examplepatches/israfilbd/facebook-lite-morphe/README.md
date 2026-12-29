# facebook-lite-morphe

Morphe patches for Facebook Lite (`com.facebook.lite`, `544.0.0.11.106`).

- [Add to Morphe](https://morphe.software/add-source?github=israfilbd/facebook-lite-morphe)
- [Releases](https://github.com/israfilbd/facebook-lite-morphe/releases)
- [Changelog](CHANGELOG.md)
- [License (GPLv3)](LICENSE)

## Patches

<!-- PATCHES_START -->
[v1.7.1](https://github.com/israfilbd/facebook-lite-morphe/releases/tag/v1.7.1) (`main`, 13 patches)

- [Clone install](patches/src/main/kotlin/app/fblite/patches/coexist/ClonePatch.kt)
- [Disable in-app browser](patches/src/main/kotlin/app/fblite/patches/browser/DisableInAppBrowserPatch.kt)
- [Double tap to seek](patches/src/main/kotlin/app/fblite/patches/video/VideoFeaturePatches.kt)
- [Hide sponsored posts](patches/src/main/kotlin/app/fblite/patches/ads/HideSponsoredPostsPatch.kt)
- [Install beside Meta's apps](patches/src/main/kotlin/app/fblite/patches/coexist/InstallBesideMetaAppsPatch.kt)
- [Morphe settings](patches/src/main/kotlin/app/fblite/patches/settings/MorpheSettingsPatch.kt)
- [Open profile when no reels](patches/src/main/kotlin/app/fblite/patches/video/VideoFeaturePatches.kt)
- [Picture in picture](patches/src/main/kotlin/app/fblite/patches/video/PictureInPicturePatch.kt)
- [Seek bar for short videos](patches/src/main/kotlin/app/fblite/patches/video/VideoFeaturePatches.kt)
- [Skip creator's Reels page](patches/src/main/kotlin/app/fblite/patches/video/VideoFeaturePatches.kt)
- [Use system font](patches/src/main/kotlin/app/fblite/patches/font/UseSystemFontPatch.kt)
- [Use system font in feed](patches/src/main/kotlin/app/fblite/patches/font/UseSystemFontInFeedPatch.kt)
- [Video download and auto next reel](patches/src/main/kotlin/app/fblite/patches/video/VideoToolsPatch.kt)
<!-- PATCHES_END -->

## Build

```sh
./gradlew buildAndroid
```

## Credits

- [ToThangGTVT/morphe-fb-lite](https://github.com/ToThangGTVT/morphe-fb-lite)
- [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template)
