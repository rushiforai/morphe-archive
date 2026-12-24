<img src=".github/assets/bliola-icon.png" alt="The Bliola dog" width="96">

# Bliola

Bliola adds features to Phoenix, Discord's new native Android client. You can hide promotions, keep deleted messages,
translate chats, upload original images and videos, and block analytics. It also turns Phoenix on if your account doesn't
have it yet.

You apply Bliola with [Morphe](https://morphe.software).

## Before you start

- Check that your phone is arm64-v8a, as most recent Android phones are. Only `Clone`, `Disable Play Store updates` and
  `Use Bliola icons` don't need it.
- Download the Discord version in the table below as an APKM file.
- Know the risk: [Discord doesn't allow modified clients](https://discord.com/safety/platform-manipulation-policy-explainer),
  so it may act against your account.

## How to use these patches

Click the button below, or add this URL to Morphe Manager: https://github.com/rlauuzo/bliola-patches

<a href="https://morphe.software/add-source?github=rlauuzo/bliola-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Some patches are off by default, such as `Keep message history`, which keeps deleted messages, and `Translate messages`.
Select the ones you want in Morphe before you patch.

Most features have a switch. To find them, open your profile in Discord and tap the **Bliola** icon next to the settings
button.

## Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/rlauuzo/bliola-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**22 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Discord**](PATCHES.md#discord-comdiscord) | 22 | `359.24 - Stable` | [`com.discord`](https://play.google.com/store/apps/details?id=com.discord) |
<!-- PATCHES_END -->

## Building locally

Run `./gradlew buildAndroid`. The patches file is `patches/build/libs/patches-*.mpp`, which
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) applies like any other.

## License

[AGPL-3.0-or-later](LICENSE). See [NOTICE](NOTICE) for the work this project builds on.
