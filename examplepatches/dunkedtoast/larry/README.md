# Larry

A calmer X app for Android, with the old Twitter look.

[![Larry release video](docs/media/larry.webp)](https://github.com/dunkedtoast/larry/blob/main/docs/media/larry.mp4)

<sub>Click to watch with sound. Music: Deep Urban by Eugenio Mininni, from Mixkit.</sub>

**[Download the latest build](https://github.com/dunkedtoast/larry/releases/latest)**

## What Larry adds

Everything here is new compared with [piko](https://github.com/crimera/piko) 3.13.0, which Larry is based on.

**Look**

- Glass bottom bar that never shrinks, with the new post button beside it. It moves to the middle when there is no button, and hides while you reply
- Glass retweet, share and post menu sheets
- Smaller header and tabs
- Twitter bird in the header, with a light that runs around it while the timeline refreshes
- A bird that draws itself when the app opens

**Less clutter**

- No Grok icons on posts, including translated ones
- Download button only on opened posts with media
- No Grok or Live button when you write a post
- No "Add" tab or blue dot on Home
- Likes and Bookmarks instead of History

**Calmer**

- A video that ends plays again instead of moving on to the next one
- Nag shield: X cannot turn on paywalls, Premium offers, boost buttons or repeated notification prompts
- Hides engagement bait
- Quieter notifications: replies, mentions, likes, follows and messages stay, and recommended posts, topics, news and ads go
- Optional daily time limit reminder
- Keyword filters also accept regular expressions

**Privacy**

- No Google Analytics, Sentry crash reports or Braze marketing
- No access to your advertising ID, calendar or phone state

**Extras**

- The screen stays on while you read
- Undo and redo while you write
- Profile tabs that stay visible
- A line in the settings when a new version of Larry is out

**Smaller app**

- About 25 MB smaller than X, without the identity check files and Grok's text scanner
- The optional "Remove languages" patch saves about 26 MB more

## What Larry sets differently

piko has these too, with other defaults. You can change most of them in **Settings and privacy > Larry Settings**.

- Twitter name and icon, and installing beside the official app, are on
- Swiping up on a video does not open the next one
- The dislike button and the Grok button on profiles are hidden
- Premium, Calls, Creator Studio, Help Center and Grok bots are hidden from the sidebar, and Grok from the bottom bar
- Settings and bookmark folders are not in the sidebar
- X's original colors instead of high contrast

## What comes from piko

Larry would not exist without piko. All of this is piko's work:

- Ad removal
- Media downloads
- Bookmark folders
- Translation
- Hiding AI-generated posts, and filtering by topic or keyword
- Fonts, themes and reply sorting
- Editors for the sidebar, bottom bar and profile tabs

These were open pull requests to piko when Larry added them:

- Default video speed, by yuuouu
- Keep your place on Home, by MtndaleRedneck (off by default in Larry)
- Notifications and links that open the post itself, by oviron
- Several filter phrases at once, and fixes for crash logs and verified account filtering, by Majkey25

## What Larry leaves out

- All patches for Instagram and the old Twitter app
- 11 options: customizing the media menu and the post menu, disabling blur, native text selection, showing poll results, and hiding the Spaces bar, compose button, post author buttons, post dividers, reply bar and tabs bar
- Two debugging patches

## Install

You need Android 10 or newer on a 64-bit phone.

1. In [Morphe Manager](https://morphe.software), add `https://github.com/dunkedtoast/larry` as a source.
2. Download X **12.54.3-prod.01** (APKM) from APKMirror.
3. Patch it with the default options and install it.

It installs beside the official app.

## Good to know

- Google login does not work. Use a username and password.
- X does not allow modified apps, so use it at your own risk.

## Checking a new version of X

`scripts/check_version.py X.apkm` tries every patch on a new version of X and lists what broke. See the top of the file for what it needs.

## Credits

Based on [piko](https://github.com/crimera/piko) by crimera and contributors, and built with [Morphe](https://morphe.software).

Not affiliated with X Corp., piko or Morphe. Licensed under the [GPLv3](LICENSE); see [NOTICE](NOTICE).
