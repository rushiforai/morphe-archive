# Tidal Artist Fix

[![Build](https://github.com/Kelsios/tidal-artist-fix/actions/workflows/build.yml/badge.svg)](https://github.com/Kelsios/tidal-artist-fix/actions/workflows/build.yml)
[![Latest release](https://img.shields.io/github/v/release/Kelsios/tidal-artist-fix?label=release)](https://github.com/Kelsios/tidal-artist-fix/releases/latest)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

TIDAL often puts several artists of the same name on one page, and files an artist's albums under two or three different profiles. This is a patch for the Android app that sorts it out: every artist page shows the music of that artist, all of it, and nobody else's.

It works with the plain TIDAL app, and together with other patches such as [MaterialTidal](https://github.com/ninocss/MaterialTidal).

- **Hides** albums, singles and songs by other artists of the same name.
- **Adds** releases, credits and guest songs that TIDAL filed under another profile. Every quality version is kept.
- **One profile per artist.** Search lists an artist once, and every link leads to the same page.
- **Asks when it is not clear.** If two artists really share a page, you choose, with covers and titles. You can also show or hide single releases and songs.
- **Automatic and light.** Pages open at normal speed. Artists you follow are checked in advance, everybody else when you open them.
- **Notices new releases**, also when TIDAL files them under the wrong profile.
- **Export and import.** Save your choices as a file and take them to another phone.

A small dot next to the artist's name shows the state of the page.

## Install

You need [Morphe Manager](https://morphe.software) and TIDAL **2.222.0** (recommended) or **2.220.1**.

1. [Add this source to Morphe Manager](https://morphe.software/add-source?github=Kelsios/tidal-artist-fix), or add it by hand under *Patch Sources → + → Remote*:
   ```text
   https://github.com/Kelsios/tidal-artist-fix
   ```
2. Optional: add other sources for TIDAL, such as MaterialTidal.
3. Select TIDAL, keep **Artist Fix** turned on, and patch.

The settings are in the TIDAL app under **Settings → Artist Fix**, right below *Offline mode*, or below *MaterialTidal* if you have that.

> [!NOTE]
> If you used the fork of MaterialTidal that this began in: remove that source from Morphe Manager and add the original MaterialTidal instead. Install the newly patched app over the old one. What was found out about your artists, and what you chose, is taken over when it first starts.

## Settings

| Setting | What it does |
| :--- | :--- |
| Corrected artists | All artists with a correction or an open question. Search them and change your choices. |
| Export choices, Import choices | See [below](#export-and-import) |
| Correct artist pages | Turns everything on or off |
| One profile per artist | Search lists an artist once, and every link opens the same profile |
| Hints on the page | Asks you when a page is mixed, and says what was changed |
| Dot on the artist page | Shows the state of the correction next to the name |
| Check artists in advance | Those you follow and those you search for. Looks for new releases once a day. |
| Also on mobile data | Checks in advance only what was never checked, has gaps or is new, usually less than 1 MB per artist |
| Check all artists again | If something looks wrong. Your choices stay. |
| Storage | Shows how much space the results take up, and deletes them |
| Detailed log | Writes down what is decided and why. Off unless you need it. |
| Save log | Saves it as a text file, to send along when you report a problem |

## Export and import

**Export choices** writes a small JSON file with what you decided: which artist is the right one on a mixed page, and which releases and songs you showed or hid. The switches are included as well. It does not contain what was looked up, your library, or anything about your account.

**Import choices** reads such a file, on the same phone or another one. Choices for artists that are in the file are replaced, all others stay. The artists are then checked one after the other, those you open first.

## Privacy

To find out who is who, the app compares TIDAL's pages with Apple's public music catalogue. Album barcodes, Apple's artist and album numbers and your country are sent to `itunes.apple.com`, without anything about you, your account or your library. There is no other server, and no tracking.

## Report a problem

1. Turn on **Settings → Artist Fix → Detailed log**.
2. Do again what went wrong, for example open the artist.
3. Tap **Save log** and attach the file to an [issue](https://github.com/Kelsios/tidal-artist-fix/issues). It names the artists that were checked, but contains nothing about your account.

## How it works

See [docs/HOW_IT_WORKS.md](docs/HOW_IT_WORKS.md) for the rules, the limits, and how to read the log.

## Build and release

GitHub does both, so nothing has to be installed on your computer.

- **Build** runs with every push to `main` and with every pull request. It compiles the patch and runs the tests.
- **Release** is started by hand under *Actions → Release → Run workflow*. Enter a version such as `1.1.0`. It publishes the `.mpp` file and updates `patches-bundle.json`, which is how Morphe Manager learns about the new version. The text of the release comes from the matching section in [CHANGELOG.md](CHANGELOG.md). Versions such as `1.1.0-beta.1` become pre-releases and do not touch `patches-bundle.json`.

To build locally, you need JDK 21, the Android SDK, and a GitHub token that may read packages:

```sh
export GITHUB_ACTOR=<your name> GITHUB_TOKEN=<token>
./gradlew :patches:buildAndroid :patches:verifyArtistFix copyMppToDist
```

## Credits and license

This began as a fork of [MaterialTidal](https://github.com/ninocss/MaterialTidal) by ninocss. How an entry gets into TIDAL's settings was worked out there, and the build setup, the JSON reader and the look of the settings come from there as well. The patches are made for use with [Morphe](https://github.com/MorpheApp/morphe-patcher).

Licensed under the [GNU General Public License v3.0](LICENSE).

This is an independent, unofficial project. It is not affiliated with or endorsed by TIDAL, Apple, Morphe or MaterialTidal. You need your own TIDAL subscription.
