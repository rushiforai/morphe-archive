<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="brand/lockup.svg">
    <img src="brand/lockup-dark.svg" alt="Oxbow" width="360">
  </picture>
</p>

<h1 align="center">Oxbow: Instagram without Reels or ads for Android, feed optional</h1>
<h3 align="center">Instagram, cut off from the current.</h3>

<p align="center">
  <a href="https://github.com/aic0d3r/oxbow/releases/latest"><img src="https://img.shields.io/github/v/release/aic0d3r/oxbow?color=2ea44f" alt="Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License: GPL-3.0"></a>
  <a href="https://github.com/aic0d3r/oxbow/releases"><img src="https://img.shields.io/badge/works%20with-Instagram%20456.1.0.56.78-8a2be2" alt="Instagram 456.1.0.56.78"></a>
</p>

Open Instagram to answer a friend's DM or check their story without getting pulled into Reels. Oxbow is a free, open-source patched Android Instagram that turns off the home feed, Reels, Explore, and ads from the first launch. You keep messages, stories, search, and profiles, plus native media downloads, HD profile pictures, ghost mode, and tracker-free links.

Every block has a switch in Oxbow's settings, so you can bring back a following-only feed and cut just Reels, or lock your stricter choices behind a 1 to 72 hour cooldown or a permanent lock until reinstall. An oxbow is a calm lake cut off when a river shifts course.

<p align="center">
  <strong><a href="https://github.com/aic0d3r/oxbow/releases/latest">Download latest APK</a></strong> ·
  <a href="https://morphe.software/add-source?github=aic0d3r/oxbow&name=Oxbow&app=com.instagram.android">Patch in Morphe Manager</a> ·
  <a href="#install">Install guide</a> ·
  <a href="#what-oxbow-blocks">What it blocks</a> ·
  <a href="#how-it-compares">Compare</a> ·
  <a href="#faq">FAQ</a>
</p>

<p align="center">
  <img src="docs/screenshots/home.png" width="260" alt="Oxbow's Home tab: stories at the top, no feed below, and a tab bar of Home, Messages, Search and Profile with no Reels tab">
  <img src="docs/screenshots/download-row.png" width="260" alt="A Reel's ⋯ menu with a native Download row above Report">
</p>
<p align="center"><em>The Home tab shows stories without a feed below, and Instagram's own ⋯ menu gains Download and Copy caption rows.</em></p>

> [!TIP]
> ⭐ **Want a calmer Instagram to be easier to find?** Give this repo a star at the top right on GitHub.

No root needed, and you sign in with your regular Instagram account:

| Install path | Best for | Action |
|---|---|---|
| Classic (`oxbow.apk`) | Replacing official Instagram (uninstall official app first) | [Download APK](https://github.com/aic0d3r/oxbow/releases/latest) |
| Clone (`oxbow-clone.apk`) | Running alongside official Instagram | [Download Clone APK](https://github.com/aic0d3r/oxbow/releases/latest) |
| Morphe Manager | Patching an `.apkm` on your phone with Manager updates | [Add Oxbow source](https://morphe.software/add-source?github=aic0d3r/oxbow&name=Oxbow&app=com.instagram.android) |

Checksums, Obtainium filter, and install fixes: [Install](#install) · [Build it yourself](#build-it-yourself).

## Why I made this

I open Instagram to answer a friend or see their story, and half an hour later I'm deep in Reels I never chose. Screen-time limits only nagged me, and the website lacks too much. So I wanted the real app with the current switched off, keeping what I came for without the parts built to hold me there. Oxbow is that app, plus the utilities I kept wishing it had.

It pairs [FeurStagram](https://github.com/jean-voila/FeurStagram)'s lockable blocks with [piko](https://github.com/crimera/piko)'s download and privacy hooks, alongside patches built for Oxbow.

## What Oxbow blocks

| Surface or behavior | What Oxbow changes | Status |
|---|---|---|
| Home feed, Reels, Explore, suggested posts | Removes the feed, Reels tab, Explore grid, and suggested posts | `Default: on` |
| Ads, Notes, Instants, Friends lane | Strips sponsored posts, inbox Notes, Instants, and the Friends lane | `Default: on` |
| Meta AI and Muse | Hides Muse share targets, Meet Muse promos, AI reel summaries, Ask Meta AI menus, Vibes, Meta AI chats, and Imagine feed units | `Partial` · `Default: on` |
| Endless scrolling | Keeps a reel opened from a DM, profile, or search as a single reel with no feed below it | `Default: on` |
| Accidental story replies | Stops story swipe-up from opening the reply box, reactions, or keyboard while keeping Send message | `Default: on` |
| Popups and Force dark | Hides popups like "Couldn't refresh feed" and pins SDR display so HDR posts stop spiking brightness | `Default: on` |
| Comments | Hides comment buttons, counts, composer, and comment sheets | `Default: off` |
| Stories and notifications button | Hides the story tray or the notifications icon | `Default: off` |
| Following-only feed | Limits an enabled home feed to accounts you follow | `Default: off` |
| Hide Home tab | Removes Home from the tab bar; long-press Messages to open settings | `Default: off` |
| Telemetry | Blocks Instagram analytics and purge logs | `Always on` |

Long-press the **Home** tab to open Oxbow settings (or long-press **Messages** when Home is hidden). Under **Settings > Lock**, you can enable **Cooldown** (`Default: off`) to require a 1 to 72 hour wait plus confirmation before loosening a block, or **Permanent lock** (`Default: off`) to freeze active blocks, hidden nav icons, and Following-only feed until you reinstall.

> [!NOTE]
> Meta AI entries inside the Search bar and inbox are not covered yet. Every fresh-install default is listed in [OXBOW.md](OXBOW.md#defaults-fresh-install).

<p align="center">
  <img src="docs/screenshots/lone-reel.png" width="260" alt="A single reel opened from a profile, with no feed of further reels">
  <img src="docs/screenshots/no-explore.png" width="260" alt="The Search tab with only a search bar and no Explore grid">
  <img src="docs/screenshots/permanent-lock.png" width="260" alt="Confirmation card: Enable permanent lock? with Cancel and Enable lock buttons">
</p>
<p align="center"><em>A reel opened from chat or search stops after one video, Search opens without an Explore grid, and permanent lock asks you to confirm before freezing your blocks.</em></p>

## What you can keep

| Feature | How you use it | Status |
|---|---|---|
| Media downloads | Tap Download in any post, carousel, video, Reel, story, or highlight `⋯` menu (`Pictures/Oxbow` and `Movies/Oxbow`, no storage permission) | `Default: on` |
| Whole-carousel downloads | Save every slide of a carousel at once via settings or by holding the Download row | `Default: off` |
| Copy caption | Tap Copy caption beside Download in post and Reel `⋯` menus | `Default: on` |
| HD profile pictures | Long-press a profile avatar to save full resolution; a short tap opens Instagram's preview | `Default: on` |
| Tracker-free links | Strips `igsh`, `utm_*`, `obrf`, and tracking parameters when copying or sharing links | `Default: on` |
| Ghost mode | Disables story seen status, DM read receipts, typing indicators, and disappearing-media screenshot alerts (long-press **New message** to toggle all four) | `Default: off` |

Downloads use media the app has already loaded, so Oxbow sends no extra requests to Instagram. Re-downloading an item writes `name-1.jpg` through Android's DownloadManager.

> [!NOTE]
> Turning off DM read receipts leaves messages unread for the sender while clearing chats on your phone after a refresh or restart, though Instagram-side counts (the account switcher or another device) still show them unread. Stories watched while story-seen blocking is on report as seen if you turn the switch off while they remain in your tray. [OXBOW.md](OXBOW.md#not-done--known-limits) lists all known limits.

<p align="center">
  <img src="docs/screenshots/settings-overview.png" width="260" alt="Oxbow settings overview: Blocked surfaces, Navigation bar, Feed, Landing page, Keep and privacy, Display and popups, Updates">
  <img src="docs/screenshots/settings.png" width="260" alt="Navigation bar settings: Home and Reels switched off, Search, Messages and Profile on">
</p>
<p align="center"><em>All toggles live on one settings page, where you can also hide Home and Reels from the tab bar.</em></p>

## Install

### Option 1: Prebuilt APK

Download an APK from [Releases](https://github.com/aic0d3r/oxbow/releases/latest):

- `oxbow.apk` replaces official Instagram (uninstall the official app first)
- `oxbow-clone.apk` installs next to official Instagram with its own login

Each release lists SHA256 checksums you can verify with `sha256sum oxbow.apk`, and the app checks for updates on launch. For [Obtainium](https://github.com/ImranR98/Obtainium), add `https://github.com/aic0d3r/oxbow` and filter APKs by `oxbow\.apk$` or `oxbow-clone\.apk$`.

### Option 2: Patch yourself with Morphe Manager

Patch an Instagram `.apkm` bundle from APKMirror on your phone with [Morphe Manager](https://morphe.software), and Morphe Manager delivers updates. Open [`morphe.software/add-source?github=aic0d3r/oxbow`](https://morphe.software/add-source?github=aic0d3r/oxbow&name=Oxbow&app=com.instagram.android) or add `github.com/aic0d3r/oxbow` by hand, then turn on *Clone* if you want to keep official Instagram installed.

<p align="center">
  <img src="docs/screenshots/morphe-source.png" width="260" alt="Morphe Manager listing the Oxbow patch source">
</p>

### Option 3: Build from source

Follow [Build it yourself](#build-it-yourself) or [docs/BUILD_FROM_SOURCE.md](docs/BUILD_FROM_SOURCE.md).

First launch highlights where settings live: long-press the **Home** tab.

### Troubleshooting

| Issue | Fix |
|---|---|
| Android or Play Protect warns during install | Allow installs from your browser or file manager; only use APKs from this repo's Releases. |
| "App not installed" error | Uninstall official Instagram before installing `oxbow.apk` (signatures differ), or use `oxbow-clone.apk`. |
| A feature stopped working | Oxbow targets one Instagram version at a time (shown in the top badge). Check [open issues](https://github.com/aic0d3r/oxbow/issues) and the latest release before [reporting it](#support-and-contributing). |

More details in [docs/INSTALL.md](docs/INSTALL.md).

## What Oxbow doesn't do

Oxbow never:

- collects, stores, or proxies your password or session
- routes your traffic through any server
- adds analytics or tracking of its own
- makes extra requests to Instagram for downloads
- claims any affiliation with Instagram or Meta

Every patch is open source. Read the full breakdown in [docs/PRIVACY.md](docs/PRIVACY.md).

## FAQ

**Can I turn off Reels in the official Instagram app?**
Instagram has no setting for it. Oxbow removes the Reels tab, Reels in the feed, and the endless Reels viewer.

**Is there an iPhone version?**
No, Oxbow supports Android only.

**Can I keep the official Instagram app?**
Yes. Install `oxbow-clone.apk`, or enable *Clone* in Morphe Manager.

**Is it safe, and can my account get banned?**
Oxbow leaves your credentials untouched, and you can read every patch. Modifying the Instagram client can violate Instagram's terms, and ghost mode or downloads give Instagram extra signs of a modified client, so use it at your own risk.

**Why isn't it on F-Droid?**
F-Droid only ships apps built from source, and Oxbow patches Meta's closed Instagram APK. Obtainium works instead.

**Does ghost mode have side effects?**
Turning off read receipts leaves the message unread for the sender while clearing the chat on your phone after a refresh or restart. Counts Instagram keeps on its own side, like the account switcher or another device, still show the chat unread. [OXBOW.md](OXBOW.md#not-done--known-limits) lists known limits.

More answers in [docs/FAQ.md](docs/FAQ.md).

## How it compares

Piko and HushGram work as toolkits where you pick patches and switch on what you want. Oxbow flips that order and starts calm on first launch.

| | FeurStagram | piko | HushGram | **Oxbow** |
|---|---|---|---|---|
| Calm out of the box | Yes | No | No (switches start off) | **Yes** |
| Blocks feed, Reels, Explore, ads | Yes | Partial (feed in pre-release) | Yes (as switches) | **Yes** |
| Permanent lock | Yes | Timed Focus Lock (24 h cooldown) | Settings lock (1 to 72 h) | **Yes** (until reinstall, or 1 to 72 h cooldown) |
| Downloads | No | Yes | Yes | **Yes** (native menu + HD avatars) |
| Download a whole carousel | No | Pre-release (slides or all) | Partial (carousels with music) | **Yes** (optional) |
| Ghost mode | No | Yes | Yes | **Yes** |
| Tracker-free links | No | Yes | Yes | **Yes** |
| Comments off | No | Yes | Yes | **Yes** |
| Patch in Morphe Manager | No (APKs only) | Yes (`patches-3.11.1.mpp`) | Yes (patch source) | **Yes** (source + `.mpp` per release) |
| Latest Instagram supported | 456.0 | 456.0 pre-release (452.1 stable) | 456.0 | **456.1** |

*Compared from each project's README, patch list, and releases in November 2026. Spot an error? [Open an issue](https://github.com/aic0d3r/oxbow/issues/new/choose).*

If Oxbow looks like the setup you wanted, a star on GitHub helps other people find it.

## Build it yourself

Requires JDK 21, the Android SDK, a GitHub token with `read:packages` (for the Morphe patcher), and an Instagram `.apkm` from APKMirror. Full steps and Docker instructions live in [docs/BUILD_FROM_SOURCE.md](docs/BUILD_FROM_SOURCE.md).

```sh
./build.sh instagram.apkm            # -> oxbow.apk
./build.sh instagram.apkm --clone    # -> oxbow-clone.apk
./release.sh instagram.apkm          # both, signed, published as a GitHub release
```

Read [OXBOW.md](OXBOW.md) for how patches find Instagram's obfuscated code and survive updates.

## Support and contributing

- Report bugs by [opening an issue](https://github.com/aic0d3r/oxbow/issues/new/choose) with your Android version, device, Oxbow version, and which APK you installed.
- Contribute device testing, documentation, or patch updates for new Instagram builds via [CONTRIBUTING.md](CONTRIBUTING.md) and [ROADMAP.md](ROADMAP.md).
- Thank the project by starring the repo on GitHub or [sponsoring on GitHub](https://github.com/sponsors/aic0d3r).

## Credits and license

Oxbow started as a fork of [FeurStagram](https://github.com/jean-voila/FeurStagram) by Jean Herail. Upstream merges bring shared patches, while Oxbow ports Instagram versions on its own schedule and adds downloads, Copy caption, HD avatars, and screenshot hiding.

Other GPLv3 projects inspired specific hooks: network blocking, clone, downloads, and ghost mode build on [piko](https://github.com/crimera/piko), and Hide Meta AI and screenshot hiding adapt approaches from [HushGram](https://github.com/SysAdminDoc/HushGram). Built with [Morphe](https://morphe.software) under GPL-3.0 ([LICENSE](LICENSE), [NOTICE](NOTICE)).
