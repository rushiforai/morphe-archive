# Mobile Enhancement Patches

[![Latest release](https://img.shields.io/github/v/release/semicoloncolonel/mobile-enhancement-patches?label=release&color=4f46e5)](https://github.com/semicoloncolonel/mobile-enhancement-patches/releases/latest) [![125 supported apps](https://img.shields.io/badge/apps-125-0ea5e9)](docs/apps.md) [![License: GPL-3.0](https://img.shields.io/github/license/semicoloncolonel/mobile-enhancement-patches?color=64748b)](LICENSE)

Morphe patches that remove ads and block tracking in the phone versions of streaming, news, social, shopping, carrier, and government apps.

This project was called Mobile Morphe Patches until December 2026. Links to the old name lead here.

<p align="center">
  <a href="https://morphe.software/add-source?github=semicoloncolonel/mobile-enhancement-patches"><img alt="Add to Morphe Manager" src="https://img.shields.io/badge/%2B_Add_to-Morphe_Manager-4f46e5?style=for-the-badge"></a>
  <br>
  <sub>Open this link on your phone with Morphe Manager installed.</sub>
  <br><br>
  <a href="https://morphe.software/add-source?github=semicoloncolonel/tv-stream-patches"><img alt="Add the Android TV patches to Morphe Manager" src="https://img.shields.io/badge/%2B_Add_the-Android_TV_patches-14b8a6?style=flat-square"></a>
</p>

<!-- signer:start -->
<p align="center">
  <a href="docs/signing-key.md"><img alt="Signed by 4c2b a5d2 28d4 532f" src="docs/assets/signed-by.svg"></a>
  <br>
  <sub>Morphe Manager shows this signer on the source. If it shows a different one, check the <a href="docs/signing-key.md">signing key history</a> before you apply the patches.</sub>
</p>
<!-- signer:end -->

<p align="center">
  <a href="#install">Install</a> ·
  <a href="docs/apps.md">Supported apps</a> ·
  <a href="docs/patches.md">What the patches do</a> ·
  <a href="docs/known-issues.md">Known issues</a> ·
  <a href="docs/faq.md">FAQ</a> ·
  <a href="docs/android-tv.md">Android TV</a> ·
  <a href="CONTRIBUTING.md">Contribute</a> ·
  <a href="https://github.com/semicoloncolonel/mobile-enhancement-patches/issues/new/choose">Report a problem</a>
</p>

> [!NOTE]
> **The Android TV patches are in their own source, [TV Stream Patches](https://github.com/semicoloncolonel/tv-stream-patches).**
>
> This project focuses on phone apps that no other patch source covers. The [Morphe patches site](https://morphe-patches.software/) lists the patches from every source, so search it to see what else exists before you request an app. If another source already patches the app you want, please ask its author for updates or new patches.
>
> The patches are built and tested on phones. They may work on tablets, but I can test a tablet only on an Android emulator, so my ability to reproduce a tablet problem is limited.

## Install

1. Download the app in the version listed in [Supported apps](docs/apps.md), which also says whether to use the `.apkm` bundle, the `.apk`, or the Play Store copy. If Morphe Manager does not accept the file, the [FAQ](docs/faq.md) explains how to get the right one.
2. Add this project in Morphe Manager with the link above, or go to Sources, tap +, choose Remote, and paste `https://raw.githubusercontent.com/semicoloncolonel/mobile-enhancement-patches/main/patches-bundle.json`.
3. Select the file and apply the patches.

> YouTube TV, Moviebase, and DrawNames sign in with Google through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases/latest), so install version 8 or newer first. To keep using MicroG 7 or ReVanced GmsCore, change the MicroG version option of GmsCore support when you patch. The patched YouTube TV installs beside the official app and asks to see MicroG's accounts, which Android lists under Contacts. It cannot read your contacts. The patched Moviebase replaces the official app unless you turn on the Clone app option. DrawNames has GmsCore support off by default, so turn it on when you patch. The patched app installs beside the official one.

> Patched apps are re-signed with Morphe's key rather than the developer's, which is detectable. Most apps do not act on it. A few run server-side integrity or anti-fraud checks, mainly dating, finance, and some streaming and ride-share apps, that can notice the re-signed app and restrict or ban the account you sign in with. Use patched builds at your own risk, and keep them off accounts you cannot afford to lose. [Known issues](docs/known-issues.md) notes the apps where this risk is real.

For an Android TV app, use the [TV patch source](docs/android-tv.md) instead.

## Apps

| Category | Apps |
|----------|------|
| [Streaming](docs/apps.md#streaming) | 34 |
| [News](docs/apps.md#news) | 38 |
| [Social](docs/apps.md#social) | 6 |
| [Government](docs/apps.md#government) | 6 |
| [Shopping](docs/apps.md#shopping) | 25 |
| [Carriers](docs/apps.md#carriers) | 7 |
| [Utilities](docs/apps.md#utilities) | 9 |

## What the patches do

| Kind | Examples |
|------|----------|
| [Ads](docs/patches.md#ads) | Skip ads, Block ads, Mask live ad breaks, Hide sponsored listings |
| [Pop-ups and prompts](docs/patches.md#pop-ups-and-prompts) | Hide prompts and pop-ups, Hide rating prompt, subscription upsells |
| [AI features](docs/patches.md#ai-features) | Disable AI, Disable Ask NBA AI, Hide AI summaries |
| [Privacy](docs/patches.md#privacy) | Block *app* analytics & tracking, Hide device identifiers, Incognito reading |
| [Playback](docs/patches.md#playback) | Auto-skip, Disable up next, Skip launch video, Start at high quality |
| [Sign-in and startup](docs/patches.md#sign-in-and-startup) | GmsCore support, Remove social sign-in, Faster launch |
| [Needed for the app to run](docs/patches.md#needed-for-the-app-to-run) | Disable Pairip license check, Disable signature check |
| [Extra features](docs/patches.md#extra-features) | Show release times, Watchlist filters, Save videos, Show poll results |

The patches do not unlock paid content. For a few apps, a patch hides the paywall screen, and [What the patches do](docs/patches.md) lists them.

## Contributing

If you've patched an app this project covers, please send it here instead of starting a new source. See [CONTRIBUTING](CONTRIBUTING.md).

## Support

These patches are free and will stay free. If they save you time and money, and you would like to support the work, you can [buy me a coffee](https://buymeacoffee.com/steven).

## Credits

This project stands on other people's work. Some patches are phone ports of [ajstrick81's Android TV patches](https://github.com/ajstrick81/morphe-androidtv-patches), and the original hook designs are theirs. [Morphe](https://github.com/MorpheApp/morphe-patches) and [ReVanced](https://github.com/ReVanced) built the patcher and much of what the shared patches use. The Pairip, signature, and Netflix work builds on hoo-dles, kondratjev, sjshb57, hluwa, L-JINBIN, and RLib. The Walmart shopping-list tools build on [R2bEEaton's walmart-morphe](https://github.com/R2bEEaton/walmart-morphe) and [Mlkem's Walmart Canada patches](https://github.com/Mlkem/Morphe).

For Android TV apps that neither this source nor [TV Stream Patches](https://github.com/semicoloncolonel/tv-stream-patches) lists, use ajstrick81's project. [NOTICE](NOTICE) lists every project these patches build on and what each one contributed.

## Disclaimer

This project is not affiliated with, endorsed by, or sponsored by any of the companies whose apps it patches. All app names and trademarks belong to their owners and are used here only to identify the apps.

This project does not distribute any app, APK, or app code. The patches modify a copy of the app that you supply yourself. Use them on your own devices and accounts, and at your own risk.

## License

GPL-3.0. See [LICENSE](LICENSE).
