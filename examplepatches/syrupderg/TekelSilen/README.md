# Tekel Silen

**English** | [Türkçe](README.tr.md)

Patches for [Reseam](https://reseam.app) that remove ads and popups from apps and make them nicer to use.

[![Add to Reseam](.github/assets/add-to-reseam.svg)](https://reseam.app/add/?url=https%3A%2F%2Fgithub.com%2Fsyrupderg%2FTekelSilen)

> [!IMPORTANT]
> This is an unofficial project. It is not affiliated with or endorsed by Reseam or the makers of the apps. Modified apps may be against an app's terms of use, so use the patches at your own risk.

## Supported apps

| App | Package | Version | Patches |
| --- | --- | --- | --- |
| [Vodafone Yanımda](#vodafone-yanımda) | `com.vodafone.selfservis` | 21.3.1 | 25 |

More apps are planned. The patches only work with the listed version of an app.

## Installation

1. Install [Reseam Manager](https://reseam.app).
2. On your phone, tap the **Add to Reseam** button above. Or download the latest `.reseam` file from the [releases](../../releases) and add it to Reseam Manager as a patch source. Check that it shows this public key:

   ```text
   0fe8a14cca4572d8be0fc08e2bcab196ed6ac1a0098b077e42cf7ec49cfe016b
   ```

3. Get the supported version of the app you want to patch. Apps are not provided here.
4. Select the app in Reseam Manager, patch it and install the result.

All patches are on by default, and you can leave out any of them when patching. Check the section of the app below for anything else you need to know.

## Vodafone Yanımda

Removes ads, popups, trackers and the TOBi assistant, and adds a dark mode, your remaining usage on the home screen, home screen widgets and more.

- **Requirements:** Android 8.0 or newer, Android 10 or newer for dark mode, and Android 12 or newer for widgets in the colors of your phone's theme. Only tested on Android 16.
- **File:** you need the APK bundle, such as an APKM with every language file. If the app is partly in English although you chose Turkish, the bundle is missing its Turkish language file (`split_config.tr.apk`).
- **Installing:** with "Change package name", the patched app is installed next to the original one. Without it, you have to uninstall the original app first. Either way, you need to log in again. If you have the Morphe version of these patches, uninstall it first.

### Patches

<details>
<summary>Show all 25 patches</summary>

#### Ads and popups

| Patch | What it does |
| --- | --- |
| Disable popups | Blocks campaign popups, popups triggered by push messages, and the rating prompt. |
| Hide home promotions | Hides the offer banner, stories, shop products, campaign badge and other promotions on the home screen. |
| Hide category tiles | Hides the tiles for Vodafone Pay, Happy, Premium and others on the home screen. |
| Hide account menu promotions | Hides the Yanımda Premium and Puanlar Yanımda tiles. |
| Hide tariff page banners | Hides the promotions on "Tarifem ve Paketlerim" and "Taahhüt Detaylarım". |
| Hide remaining usage banner | Hides the tariff promotion on the remaining usage page. |
| Only tariff notifications | Only keeps notifications in the "Tarife ve paketler" category. **Other notifications, including reminders, are hidden too.** |

#### Privacy

| Patch | What it does |
| --- | --- |
| Block trackers | Blocks Tealium, Adobe, Smartlook, Adjust, Firebase Analytics, Crashlytics and Firebase Performance, in the app and on the Vodafone Happy pages. Netmera and Firebase Messaging are kept, as notifications need them. |

#### Menus and TOBi

| Patch | What it does |
| --- | --- |
| Hide Avantajlar tab | Hides the campaigns tab in the bottom bar. |
| Hide Dijital servisler | Hides this entry in the Tarife tab. |
| Remove promotional shortcuts | Removes "Eğlence" and "Bana ne var?" from the menu of the app icon. |
| Remove TOBi button | Removes the TOBi assistant from the bottom bar. |
| Hide floating TOBi icon | Hides the floating icon on the bill, tariff, usage, settings and shop pages. |
| Hide TOBi speech bubble | Hides the speech bubble on the home screen, and stops TOBi from opening by itself. |

#### Additions

| Patch | What it does |
| --- | --- |
| Dark mode | Follows the theme of the phone. On Android 12 or newer, the app can also always be dark. |
| Remaining usage on home screen | Shows the tariff card and add-on packages on the home screen. Postpaid lines only. |
| Hediye Çarkı on home screen | Adds a card for the gift wheel next to the bill. Postpaid lines only. |
| Show used amounts | Shows how much data, minutes and SMS you have used, not just what is left. |
| Usage colors | Colors the usage bars of the app, the home screen and the widget from green to red as they are used up. |
| Usage widget | Adds home screen widgets in four sizes (1×1, 2×2, 4×2 and 4×4) with what is left of your tariff and add-on packages, as the app last loaded them. The settings choose what they show, and whether widgets one row high show rings or fill up. |
| Bill widget | Adds a home screen widget with the amount, status and due date of your last bill, as the app last loaded it. Larger sizes also show what it is made up of, once you have opened that bill in the app. Postpaid lines only. |
| Skip Vodafone Happy animation | Skips the animation and sound when opening Vodafone Happy or Hediye Çarkı. |

#### Fixes and updates

| Patch | What it does |
| --- | --- |
| Fix account menu | Fixes the settings, privacy and security sections of the account menu, which never load if the app was installed without its Turkish language file. |
| Disable update prompts | Stops the app from asking for or forcing an update. |
| Change package name | Renames the app to `com.vodafone.selfservis.tekelsilen`, so that the Play Store does not offer updates for it. |

</details>

### Settings

The patches add a "Tekel Silen" page to the account menu by themselves. Open **Hesabım → Yamalar → Tekel Silen** in the app to choose the theme and what the widgets show and look like, and to switch patches on or off. Switches apply after restarting the app.

"Change package name", "Disable update prompts" and "Fix account menu" have no switch. To undo them, patch the app again without them.

## Building

You need JDK 17 or 21, the Android SDK with `ANDROID_HOME` set, and the [Reseam CLI](https://reseam.app/docs/cli/install/) 1.6.1 on `PATH` or in `RESEAM_BIN`. The bundle is signed with your own key, which you only create once:

```bash
reseam bundle keygen --out ~/.reseam/bundle-signing.key
./gradlew bundle
```

The patches are then in `build/reseam`.

## Reporting problems

Open an [issue](../../issues) with the app, your Android version, the patches you used and what went wrong. Hide personal details, such as your name and phone number, in screenshots.

## License

[GNU General Public License v3.0](LICENSE). All app names and trademarks belong to their owners.
