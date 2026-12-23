# Steam patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/JoFSlash/morphe-patches/total)](https://github.com/JoFSlash/morphe-patches/releases)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Steam](https://play.google.com/store/apps/details?id=com.valvesoftware.android.steam.community)
Android app, applied with [Morphe](https://morphe.software). They improve the store and community pages.

Works with Steam <!-- VERSIONS_START -->3.10.14<!-- VERSIONS_END --> on Android 8 or newer, without root.

- **More about each game:** its lowest price ever, its ProtonDB rating, and links to SteamDB, PCGamingWiki and
  HowLongToBeat.
- **Less noise:** trailers wait for a tap, and recommendations, games you own and joke reviews can be hidden.
- **Black theme** for the store and community pages.

## Before you install

- **Use Clone app, and keep Steam Guard in the official app.** The patched app is signed with a different key, so
  without the Clone app patch you have to uninstall the official app, and with it your authenticator. Clone app
  is off by default: turn it on. The clone then installs next to the official app. Sign in to it with a code from
  the official app, and don't move the authenticator to it.
- **In the clone,** push notifications may not work, and Steam links open in the official app or the browser.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone, or add
   `https://github.com/JoFSlash/morphe-patches` under sources in Morphe Manager.
3. Get a supported version of Steam from
   [APKPure](https://apkpure.com/steam/com.valvesoftware.android.steam.community). Pick the file in Morphe Manager,
   then pick the patches you want, with **Clone app**.
4. Tap Install. Android asks you to allow Morphe Manager to install unknown apps. Google Play Protect may then
   say it hasn't seen the app before: tap **More details** and **Install without scanning**.

## Lowest price

This patch needs your own free IsThereAnyDeal API key:

1. Sign in on [isthereanydeal.com/apps/my](https://isthereanydeal.com/apps/my/) and register an app; any name will do.
2. Copy its **API key** (not the client ID or the client secret).
3. Put it in the options of the Lowest price patch, with your country's two-letter code.

The key is stored in the patched app, so don't share that app.

## Updating

- **New patches:** a new version of these patches comes out every Saturday when something changed (see
  [Updating](../../README.md#updating)). Patch the same Steam file again and install it over the patched app.
- **New Steam version:** the patched app doesn't update from the Play Store. When a release of these patches lists
  a new version as supported, patch that version the same way.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 13 patches. Supported Steam versions: 3.10.14.

<details>
<summary><b>Store</b> (7)</summary>

More about each game, and less of what you didn't ask for.

| Patch | Default | What it does |
| --- | --- | --- |
| Game links | on | Adds links to SteamDB, PCGamingWiki and HowLongToBeat to game pages. |
| Hide owned games | off | Hides the games you own or ignore in the store's result pages and lists, but not in the suggestions shown while you type. |
| Hide recommendations | on | Hides the banner, gift cards and recommendations on the store's front page, and the curators, broadcasts and similar games on game pages. Featured games, discounts and your wishlist stay. |
| Lowest price | off | Shows on a game's page the lowest price it has ever had, from IsThereAnyDeal. Needs your own free IsThereAnyDeal API key, set in the patch's options. IsThereAnyDeal gets the id of each game you open, and nothing about your account. Options: IsThereAnyDeal API key, Country. |
| ProtonDB rating | off | Shows on a game's page how well it runs on Linux and the Steam Deck, from ProtonDB. ProtonDB gets the id of each game you open, and nothing about your account. |
| Skip age check | off | Skips the page that asks for your date of birth before a game's page. Games your account's settings hide stay hidden. |
| Stop autoplay | on | Trailers in the store play only when you tap them. |

</details>

<details>
<summary><b>Reading</b> (5)</summary>

How the store and community pages look and work.

| Patch | Default | What it does |
| --- | --- | --- |
| Back gesture | on | The back gesture goes back a page on store and community pages, like the arrow at the top left, instead of closing the app. On the first page it leaves the app without closing it, so it opens where you were. |
| Black theme | on | Makes the background of the store and community pages black. The app's own screens, such as the library and Steam Guard, keep their colors. |
| Custom CSS and JavaScript | off | Runs your own CSS and JavaScript, set in the patch's options, on the store and community pages. JavaScript there can act as you on Steam: never paste any you don't understand. Options: CSS, JavaScript. |
| Direct links | off | Opens links to other sites directly, without Steam's page that says you are leaving. That page also warns about known scam sites, so this is off by default. |
| Filter reviews | off | Hides reviews shorter than 40 characters, and those that people found funny rather than helpful, on game pages. |

</details>

<details>
<summary><b>App</b> (1)</summary>

Installing next to the official app, which keeps Steam Guard.

| Patch | Default | What it does |
| --- | --- | --- |
| Clone app | off | Changes the package name, so the patched app installs next to the official Steam app instead of replacing it. Keep Steam Guard in the official app. Push notifications and Steam links may not work in the clone. Options: Package name, App name. |

</details>
<!-- PATCHES_END -->

## FAQ

**Do the patches see my password or Steam Guard codes?**
No. They run only on store and community pages, and leave out signing in, the cart, paying, trading,
confirmations and account pages. ProtonDB rating and Lowest price send the id of the game you open to ProtonDB or
IsThereAnyDeal, and nothing about your account.

**A game I own still shows while I type in the search field.**
Those suggestions are part of the app itself. Hide owned games works on the page of results and in the store's
lists.

**Something doesn't work.**
Please [open an issue](https://github.com/JoFSlash/morphe-patches/issues/new?template=bug_report.yml) with the
app's version, and leave out your account name and any personal details.

## Building

See [CONTRIBUTING.md](CONTRIBUTING.md).
