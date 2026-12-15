# Yamako Patches

Patches that work on any app, for [Yamako](https://github.com/xacnio/yamako) and Morphe.

## Patches

| Patch | Default | What it does |
|---|---|---|
| Block ads | Off | Removes banner, interstitial and app open ads of AdMob, Unity Ads and AppLovin MAX. |
| Free rewards | Off | Rewarded ads give their reward without showing an ad. |

Ads the app makes itself (YouTube, Instagram and similar) are not affected.

Free rewards does not work when the app's server checks that the ad was watched, which most
online games do. Online games may ban accounts that use it.

## Adding to Yamako

Yamako comes with this bundle. To add it to Morphe Manager, add `xacnio/yamako-patches` as a patch source.

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/xacnio/yamako-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **0 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Universal**](PATCHES.md#universal) | 2 | — | — |
<!-- PATCHES_END -->

## Building

```
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`.

Commits to `main` that start with `feat:` or `fix:` publish a release.

## License

GPLv3, see [LICENSE](LICENSE).
