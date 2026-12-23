# Fire TV YouTube Patches

Experimental, unofficial Morphe patches for Amazon's YouTube app on Fire TV. Patches may be
AI-generated and should be reviewed before use.

- **App:** `com.amazon.firetv.youtube`
- **Tested version:** `25.50.r1.v197.0`
- Add to Morphe Manager: https://github.com/imursatyam/firetv-youtube-patches
- [**Add to Morphe**](https://morphe.software/add-source?github=imursatyam/firetv-youtube-patches)

## Patches

<!-- PATCHES_START -->
> **[v1.0.0-dev.2](https://github.com/imursatyam/firetv-youtube-patches/releases/tag/v1.0.0-dev.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube for Fire TV**](PATCHES.md#youtube-for-fire-tv-comamazonfiretvyoutube) | 1 | `25.50.r1.v197.0` | [`com.amazon.firetv.youtube`](https://play.google.com/store/apps/details?id=com.amazon.firetv.youtube) |
<!-- PATCHES_END -->

## How it works

A small filter inside the app decrypts `www.youtube.com` traffic on the TV, including signed-in
requests, removes ad data, and adds a script to the TV page. A new certificate is created on
your device each time you patch.

## Limitations and safety

- The current patch removes ads; it does not add SponsorBlock functionality.
- Patch again about once a year, when the certificate expires.
- Never share your patched APK. It contains your private key.
- Blocking ads goes against YouTube's terms. Use at your own risk.

## License

Patches are licensed under the [GNU General Public License v3.0](LICENSE).
