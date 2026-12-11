<div align="center">

<img src=".github/assets/project-banner.svg" alt="vts:) patches — Blinkit" width="720">

[Releases](https://github.com/Vtsalparmar/blinkit-morphe-patches/releases) · [Installation](#installation) · [Patches](#patches) · [Telegram](https://t.me/vtspatches)

<a href="https://morphe.software/add-source?github=Vtsalparmar/blinkit-morphe-patches&amp;app=com.grofers.customerapp"><img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44"></a>

</div>

## About

Community patches for Blinkit, focused on everyday usability, appearance and privacy. Keep the original app name and shopping experience, with spending insights, live cart totals and customizable settings.

### Compatibility

| | Supported target |
| :-- | :-- |
| Patch release | `0.0.4` |
| Blinkit | `18.44.0` (build `280180440`) |
| Package | `com.grofers.customerapp` |
| Input | ARM64-v8a APKM |
| Tested tools | Morphe Manager 2.10.2 / Patcher 2.8.2 |

The exact build above is device-tested and marked supported. Other versions and architectures have not been validated.

## Installation

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases).
2. Open **Sources**, add `https://github.com/Vtsalparmar/blinkit-morphe-patches`, or use the **Add to Morphe** button.
3. Select Blinkit and provide your own original **18.44.0 ARM64-v8a APKM**.
4. All 14 patches are selected by default. Deselect any you do not want, then patch and install.
5. Open **Profile → Patches Settings** to manage available in-app controls.

If a differently signed Blinkit installation is present, Android may require uninstalling it first. Back up important local data beforehand. Never install an APK from an untrusted source.

Alternatively, download the `.mpp` from [Releases](https://github.com/Vtsalparmar/blinkit-morphe-patches/releases) and import it as a local patch source. The MPP is not an installable APK.

## Patches

All 14 patches are selected by default. Change your selection in Morphe Manager or manage supported features in Patches Settings.

| Appearance & navigation | |
| :-- | :-- |
| Custom app icon | Choose a launcher icon in Patches Settings. Keeps the original icon by default. |
| Complete themed app icon support | Adds support for themed launcher icons. |
| Default to system appearance | Follows your device theme by default and keeps your manual theme choice. |
| In-app patch settings | Adds Patches Settings to your profile to manage supported features. |
| Fixed Order Again tab | Shows your grocery order history in the Order Again tab. |
| Hide District shortcut | Hides the District shortcut in the bottom navigation. |

| Shopping | |
| :-- | :-- |
| Show live cart value | Shows the cart subtotal and an animated glow on the View cart button across the bottom tabs. Excludes checkout charges. |
| Show spending dashboard | Adds an Insights tab to view spending, order trends and shopping habits. |

| Performance & feedback | |
| :-- | :-- |
| Force highest refresh rate | Requests the highest supported refresh rate, up to 120 Hz. |
| Reduce app haptic feedback | Reduces vibrations from app feedback. |
| Hide app-rating dialog | Hides the app rating prompt. |
| Disable optional update reminders | Hides optional update reminders. Required updates are unaffected. |

| Privacy | |
| :-- | :-- |
| Reduce nonessential analytics | Reduces selected AppsFlyer analytics events. |
| AppsFlyer advertising identifier opt-out | Requests advertising identifier opt-out from AppsFlyer. |

Insights replaces District while enabled. Spending insights use available order history. Privacy patches do not block all tracking. Refresh rate depends on Android and your device. Runtime icon switching requires Android 13 or later.

### Icon gallery

| Midnight Gold | Grocery Classic | Rose Minimal | Festive Glow |
| :---: | :---: | :---: | :---: |
| <img src="patches/src/main/resources/blinkit/icons/midnight.webp" width="86" alt="Midnight Gold"> | <img src="patches/src/main/resources/blinkit/icons/grocery.webp" width="86" alt="Grocery Classic"> | <img src="patches/src/main/resources/blinkit/icons/rose.webp" width="86" alt="Rose Minimal"> | <img src="patches/src/main/resources/blinkit/icons/festive.webp" width="86" alt="Festive Glow"> |

Select these designs in Patches Settings without repatching. Stock icon options are also available.

## Support

[Telegram](https://t.me/vtspatches) — feature requests and discussion.

[GitHub Issues](https://github.com/Vtsalparmar/blinkit-morphe-patches/issues) — reproducible bugs.

[Release notes](docs/releases/0.0.4.md) · [Testing notes](docs/device-tests.md)

Include your Blinkit version, device, Android version, Morphe version and selected patches when reporting a problem. Redact private information from logs and screenshots.

## Build from source

Use JDK 21 and the Gradle wrapper. Follow the [Morphe development setup guide](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/1_setup.md) for package registry access.

```sh
./gradlew :patches:buildAndroid
```

The bundle is generated in `patches/build/libs/`. Release metadata and the detailed patch reference are generated by the release workflow.

## License

[GNU GPL v3](LICENSE). See [NOTICE](NOTICE) for upstream attribution and naming restrictions.

An independent project compatible with Morphe; not affiliated with, endorsed by, or maintained by Blinkit or the Morphe project. No original or prepatched APKs are distributed here.
