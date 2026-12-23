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
| Classic home screen | Uses Twitch's older home, browse and player screens (the ones tablets get) instead of the newer React Native ones phones get. The Following tab and Live tab patches below need it and switch it on. |
| Hide following sidebar | Removes the permanent "Live Following Channels" panel beside the home screen on wide screens and in landscape. Twitch then uses its narrow-screen layout, with the navigation at the bottom. |
| Live channels in columns | On the Following tab, live channels are shown several to a row in landscape and on wide screens instead of one per row. Six to start with; the number is a setting. |
| Remove Live tab | Removes the Live tab from the top of Home and opens Home on Following. |
| Sort Following by viewers | The Following tab lists live channels with the most viewers first every time Twitch starts. |
| Large live channel cards | On the Following tab, each live channel is a large card with the picture on top instead of a compact row. |
| Compact landscape home | In landscape, hides the Following / Clips row, the Following tab's section titles and the bottom bar, and adds a small menu button at the top right. |
| Keep top edge swipes for the system | In landscape, swiping down from the top edge to open the notifications no longer also changes volume or brightness when a swipe gesture patch is in use. |
| Home screen in landscape | The home screen is no longer locked to portrait: it follows the system's auto-rotate, so it stays in landscape when you minimise a landscape stream. |

Most patches do not touch Twitch's obfuscated code: they hook the app's `Application` class and
find views by resource name, so they should keep working across Twitch updates. "Hide following
sidebar", "Classic home screen", "Live channels in columns", "Large live channel cards" and "Remove Live tab" change Twitch's own home screen code and were checked
against Twitch 32.5.0; on another version they may fail to patch.

Known trade-off of "Home screen in landscape": with auto-rotate on, the player's exit-fullscreen
button no longer forces portrait while the phone is held sideways. Turn the phone instead.

## Settings

Tap the screen with three fingers anywhere in the patched app, or use the menu button of the
compact landscape home, to open Twitchster's settings. Every applied patch has a switch there,
a diagnostic report can be copied from the same screen, and **Test ad-free proxies** checks, from
your own phone and connection, which ad-free stream proxies (ViolaTV's and PurpleTV's) still
return streams without ads.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.26.11](https://github.com/Troupster/Twitchster/releases/tag/v1.26.11)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**26 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**PurpleTV**](PATCHES.md#purpletv-tvorange) | 9 | `18.2.0` | [`tv.orange`](https://play.google.com/store/apps/details?id=tv.orange) |
| 2 | [**Twitch**](PATCHES.md#twitch-tvtwitchandroidapp) | 17 | `32.5.0` | [`tv.twitch.android.app`](https://play.google.com/store/apps/details?id=tv.twitch.android.app) |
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

## PurpleTV

The player-screen patches can also be applied to PurpleTV 2.4_r2 (package `tv.orange`, a modified Twitch 18.2.0):
Black fullscreen side bars, Hide chat mode popup, Hide content warnings, Use full width in landscape,
Keep top edge swipes for the system and Home screen in landscape. The home screen patches are for current Twitch only.
