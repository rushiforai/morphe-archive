# X Swipe Patches

Morphe patches for X (Twitter), built around the things X
doesn't give you: ambient video glow, smarter audio, your login token in your
own hands, and more.

> **Mission accomplished:** X 12.53 added native swipe to dismiss, so our swipe
> patches are retired (disabled in code, kept for possible revival). What remains:
> login token import/export, translate in text selection, duck other audio,
> ambient mode (back by request, issue #7), and withheld bypass.

## How to use

Add this repository as a patch source in Morphe Manager:
https://github.com/richomeless/x-swipe-patch

<a href="https://morphe.software/add-source?github=richomeless/x-swipe-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Experimental changes land in the **pre-release** channel first; enable it on
this source in Morphe Manager if you want them early. Stable releases follow
once a change is confirmed on a real device.

## What's inside

### X (`com.twitter.android`, 12.53.0-prod.01)

- **Ambient mode** — a soft glow around the video player that follows the
  video's colors, with Reach and Blur settings. Back by request (issue #7).
- **Duck other audio** — when an X video plays with sound, other apps' audio
  is lowered and restored when the video pauses or closes. Muted videos and
  Spaces are never affected.
- **Unlock app icons** — use the Premium app icons without a subscription.
  Pick yours in Piko settings > Swipe Patches > App icon.
- **Import/Export login token** — export your account token and import it on
  another profile or device, for example where normal sign-in is blocked.
  Treat the token like a password.
- **Translate in text selection** — translate selected text right from the
  text-selection toolbar.
- **Bypass country withheld restrictions** — see content withheld in your
  country. Bring your own proxy or relay URL in the patch options; nothing is
  routed through anyone else's server by default, for your privacy.
- **Patch settings** — the in-app settings section for these patches. Requires
  the Piko NewX settings in the same build.


## Patches list

<!-- PATCHES_START -->
> **[v1.9.3](https://github.com/richomeless/x-swipe-patch/releases/tag/v1.9.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**11 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Twitter**](PATCHES.md#twitter-comtwitterandroid) | 11 | `12.53.0-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

### Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

These patches are licensed under the [GNU General Public License v3.0](LICENSE).

## Credits

- **Bypass country withheld restrictions** is from the *X Withheld Bypass Patches* bundle by
  **MrTheenD** (GPLv3). Original bundle source field:
  <https://github.com/morpheapp/morphe-patches-template>. The patch and its default options are
  kept as published by the author.
