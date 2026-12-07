# Twitchster

Small quality-of-life patches for the Twitch Android app, for use with [Morphe](https://morphe.software).
Not affiliated with or endorsed by Twitch or the Morphe project.

They are made to be used next to a larger Twitch bundle such as
[sabopura's patches](https://github.com/sabopura/sabopura-morphe-patches): add both sources in
Morphe Manager and pick patches from each.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Troupster/Twitchster

<a href="https://morphe.software/add-source?github=Troupster/Twitchster">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## What the patches do

| Patch | What it does |
|---|---|
| Black fullscreen side bars | In landscape, the strip between the screen edge and the player (beside the camera cutout) is painted black instead of gray. |
| Use full width in landscape | The landscape player and chat use that strip instead of leaving it empty. The camera then sits over the edge of the picture. With this on, the black side bars patch has nothing left to paint. |
| Hide chat mode popup | Hides the "Changed to Column Chat / Next Mode" popup that appears when you switch the landscape chat mode. |
| Hide content warnings | Hides the "intended for certain audiences" label over the player and taps through the warning screen before such a stream. Age verification prompts are left alone. |
| Home screen in landscape | The home screen is no longer locked to portrait: it follows the system's auto-rotate, so it stays in landscape when you minimise a landscape stream. |

None of the patches touch Twitch's obfuscated code. They hook the app's `Application` class and
find views by resource name, so they should keep working across Twitch updates.

Known trade-off of "Home screen in landscape": with auto-rotate on, the player's exit-fullscreen
button no longer forces portrait while the phone is held sideways. Turn the phone instead.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/Troupster/Twitchster/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Twitch**](PATCHES.md#twitch-tvtwitchandroidapp) | 5 | `32.0.0`, `31.9.0`, `30.7.2` | [`tv.twitch.android.app`](https://play.google.com/store/apps/details?id=tv.twitch.android.app) |
<!-- PATCHES_END -->

## Building

JDK 21 and a GitHub token with `read:packages` in `GITHUB_ACTOR` / `GITHUB_TOKEN`:

```sh
./gradlew :patches:buildAndroid
```

The patch file is written to `patches/build/libs/patches-<version>.mpp`. Pushing a `feat:` or
`fix:` commit to `main` builds and publishes a release.

## License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE).
