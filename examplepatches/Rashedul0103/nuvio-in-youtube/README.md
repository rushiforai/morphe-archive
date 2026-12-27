# TubeStream: Stremio addons inside YouTube

A patch source for use with Morphe. It adds a Stremio/Nuvio-style addon browser and video player to the YouTube Android app. **It can be used alongside the official Morphe YouTube patches.**

> [!WARNING]
> **This patch has been vibe coded. Use it with caution.** It is not intended for unauthorized access to or use of content, and it does not support piracy.

**Status: beta.** It has had little testing across different phones.

## Features

- Home, Search, Library and Settings screens inside YouTube
- Addon catalogues and collections, with Home rows you can reorder or hide
- Built-in player with subtitles, audio tracks, automatic source fallback and picture-in-picture
- Continue Watching, Next Up, and skip intro/outro buttons when timing data exists
- Backup and restore of addons, library and watch progress

Only Cinemeta, a movie and series catalogue, is preinstalled. No stream sources are included. You add your own addons and are responsible for what you access through them.

## Screenshots

<table>
<tr>
<td align="center" width="25%"><img src="docs/screenshots/home.jpg" alt="Home"><br>Home</td>
<td align="center" width="25%"><img src="docs/screenshots/details.jpg" alt="Details and sources"><br>Details and sources</td>
<td align="center" width="25%"><img src="docs/screenshots/search.jpg" alt="Search"><br>Search</td>
<td align="center" width="25%"><img src="docs/screenshots/settings.jpg" alt="Settings"><br>Settings</td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/player.jpg" alt="Player" width="80%"><br>Player</p>

## Requirements

- Android 10 or newer
- YouTube 21.35.448, as a full APK (not a split APKM/XAPK bundle)
- Morphe Manager, with the official Morphe patches enabled alongside this source

## Install

1. In Morphe Manager, add a patch source: `Rashedul0103/nuvio-in-youtube`
   ([add in one tap](https://morphe.software/add-source?github=Rashedul0103/nuvio-in-youtube)).
2. Choose YouTube 21.35.448, keep the official patches selected and enable **Stremio inside YouTube**.
3. Patch and install.
4. Open YouTube and tap the logo at the top left.

Keep using the same signing keystore when you patch again, so your data survives updates.

## Privacy and security

- Saved addon addresses are encrypted on the device.
- **Backup files are not encrypted.** They contain your addon addresses, including any private token in them. Don't share them.
- Use `https://` addon addresses. `http://` addresses are accepted, but traffic to them is not encrypted.

## Support

This project is purely to present an idea, and you should not expect reported problems to be solved. I also don't have the expertise to tackle niche bugs or errors, as the codebase has been completely vibe coded.

You can still record problems in [Issues](https://github.com/Rashedul0103/nuvio-in-youtube/issues). Include your phone model, Android version and patch version.

## Licence

[GPLv3](LICENSE), with the additional condition in [NOTICE](NOTICE). Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). Video playback uses AndroidX Media3 (Apache 2.0).

This project is not affiliated with or endorsed by Google, YouTube, Morphe, Stremio or Nuvio. Their names are used only to describe compatibility.
