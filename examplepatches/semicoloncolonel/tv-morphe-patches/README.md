<h1 align="center">TV Morphe Patches</h1>

<p align="center">Ad-blocking and anti-tracking patches for Android TV streaming apps.</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=semicoloncolonel/tv-morphe-patches"><img alt="Add to Morphe Manager" src="https://img.shields.io/badge/%2B_Add_to-Morphe_Manager-4f46e5?style=for-the-badge"></a>
  <br>
  <sub>Open this link on the device with Morphe Manager installed.</sub>
  <br><br>
  <a href="https://morphe.software/add-source?github=semicoloncolonel/mobile-morphe-patches"><img alt="Add the phone patches to Morphe Manager" src="https://img.shields.io/badge/%2B_Add_the-phone_patches-4f46e5?style=flat-square"></a>
</p>

<!-- signer:start -->
<p align="center">
  <a href="docs/signing-key.md"><img alt="Signed by 4c2b a5d2 28d4 532f" src="docs/assets/signed-by.svg"></a>
  <br>
  <sub>Morphe Manager shows this signer on the source. If it shows a different one, check the <a href="docs/signing-key.md">signing key history</a> before you apply the patches.</sub>
</p>
<!-- signer:end -->

This repository holds the source of the Android TV patches, their releases, the `patches-bundle.json` that Morphe Manager reads, and the issues for the Android TV apps.

> **New source.** Starting version 1.2.0, the Android TV patches are built and released from this repository. The phone source, mobile-morphe-patches, includes the Android TV apps up to its 1.1.0 release. Hulu is in testing and is marked experimental.

## Install

1. Download the Android TV build of the app, in a version listed in [Supported apps](https://github.com/semicoloncolonel/tv-morphe-patches/blob/main/docs/apps.md), which also explains how to get the Android TV build.
2. Add this source in Morphe Manager with the link above, or go to Sources, tap +, choose Remote, and paste `https://raw.githubusercontent.com/semicoloncolonel/tv-morphe-patches/main/patches-bundle.json`.
3. Select the file and apply the patches.

The phone patches are a separate source, [mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches). To patch phone and Android TV apps in one copy of Morphe Manager, add both sources.

## Apps

<!-- apps:start -->

TV Morphe Patches supports 31 Android TV apps: ABC News, Apple TV, CBS News, CNBC, CNN, Disney+, ESPN, Fandango at Home, Fox Local, Fox News, Fox One, HBO Max, Hulu, JustWatch, MGM+, MLB, Movies Anywhere, MS NOW, NBA, NBC News, NewsNation, NFL, PBS, Peacock, Plex, Pluto TV, Prime Video, Starz, The Roku Channel, Tubi, and YouTube TV. [Supported apps](https://github.com/semicoloncolonel/tv-morphe-patches/blob/main/docs/apps.md) lists the patches and the tested versions for each.

<!-- apps:end -->

## FAQ

### Can you bypass a subscription paywall?

No. This project does not take requests to bypass subscription paywalls. Virtually every streaming service checks your subscription on its own servers before it sends the video, and a patch only changes the app on your device, so no patch can fake that check.

## Report a problem

Open an issue with one of the [forms in this repository](https://github.com/semicoloncolonel/tv-morphe-patches/issues/new/choose). For a security problem, follow the [security policy](SECURITY.md) instead.

## Contributing

If you've patched an Android TV app this project covers, please send it here instead of starting a new source. See [CONTRIBUTING](CONTRIBUTING.md).

## Support

These patches are free and will stay free. If they save you time and you would like to support the work, you can [buy me a coffee](https://buymeacoffee.com/steven). It is optional, and it unlocks nothing.

## Credits

This project stands on other people's work. Many patches are ports of [ajstrick81's Android TV patches](https://github.com/ajstrick81/morphe-androidtv-patches), and the original hook designs are theirs, as are the Hulu and Prime Video native ad strips. The YouTube TV script injection comes from [FaroTV](https://github.com/jair1c/farotv-patches), which builds on [ysamjo](https://github.com/ysamjo/morphe-patches) and [utv-runtime](https://github.com/DylanDuff/utv-runtime). [Morphe](https://github.com/MorpheApp/morphe-patches) and [ReVanced](https://github.com/ReVanced) built the patcher and the GmsCore support these patches use, and RookieEnough, hoo-dles, ShadowHook, and TinyXML-2 cover the rest.

[NOTICE](NOTICE) lists every project these patches build on and what each one contributed.

## License

[GPLv3](LICENSE), the same license as mobile-morphe-patches.
