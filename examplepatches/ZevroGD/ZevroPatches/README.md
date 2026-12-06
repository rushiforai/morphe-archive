# Zevro Patches

Community-made [Morphe](https://github.com/MorpheApp) patches for Android apps.

[**Add Zevro Patches to Morphe**](https://morphe.software/add-source?github=ZevroGD/ZevroPatches)

## At a glance

| App | Package | Supported version | Patches |
|---|---|---|---|
| [Duolingo](#duolingo) | `com.duolingo` | `6.98.4 (2463)` | 9 |
| [Organic Maps](#organic-maps) | `app.organicmaps` | All versions with the supported map toolbar layout | 1 |
| [Acode](#acode) | `com.foxdebug.acode` | `1.13.5` (stable) | 1 |

10 patches in total. Patches that are off by default are marked in the **Default** column.

## Duolingo

**Package:** `com.duolingo` · **Supported version:** `6.98.4 (2463)`

### Lesson progress

| Patch | What it does | Default |
|---|---|---|
| Linear lesson progress | Removes Duolingo's experimental nonlinear progress curve, so the lesson bar fills in proportion to completed steps. | On |
| Constant speed lesson progress | Animates the lesson bar at a constant speed, with a duration proportional to the distance travelled. | On |
| Disable Rive lesson progress bar | Uses the standard Android progress bar instead of Duolingo's experimental Rive animation. | On |

For linear, constant-speed lesson progress, use all three together. Other progress bars, including quest progress, are unaffected.

**Options for Constant speed lesson progress**

| Option | Meaning | Default |
|---|---|---|
| Full bar duration (ms) | How long the bar takes to travel its whole length. Smaller steps take proportionally less time. | `5000` |
| Longest single update (ms) | Optional cap on long updates. | `0` (no cap) |

### Lesson end screens

| Patch | What it does | Default |
|---|---|---|
| Instant lesson end buttons | Shows the Continue button of the lesson end screens (summary, streak, friend streak, daily quests and others) right away instead of waiting for each screen's animation. | On |

**Options for Instant lesson end buttons**

| Option | Meaning | Default |
|---|---|---|
| Show buttons immediately | Shows the Continue button as soon as the screen appears. Turn off to use the two options below. | On |
| Fade-in delay (ms) | Only used when the option above is off. Wait before the buttons start to fade in. `-1` keeps Duolingo's value. | `0` |
| Fade-in duration (ms) | Only used when the first option is off. Length of the fade. `-1` keeps Duolingo's value. | `0` |

### Leagues

| Patch | What it does | Default |
|---|---|---|
| Remove leagues | Disables leaderboards, removing Leagues and the Diamond Tournament. Attempts to open the Leagues tab are redirected to Learn. | On |
| Block leagues notifications | Blocks push notifications related to leagues, leaderboards, tournaments and friend nudges. | On |

### Video calls

| Patch | What it does | Default |
|---|---|---|
| Remove video calls | Removes the video call tab and related promotions in session-end screens, app-open screens, the Practice Hub and selected Plus screens. | On |
| Remove video call path nodes (experimental) | Removes video call levels from the learning path. **Experimental.** | **Off** |
| Hide video call quests | Hides the two daily quests that require completing a video call. | On |

## Organic Maps

**Package:** `app.organicmaps` · **Supported version:** all versions with the supported map toolbar layout

| Patch | What it does | Default |
|---|---|---|
| Hide Organic Maps help button | Hides Help and centers Search, Bookmarks and Menu as a compact group. | On |

## Acode

**Package:** `com.foxdebug.acode` · **Supported version:** `1.13.5` (the stable, Cordova-based release)

Newer Acode nightlies use a different native runtime and are not supported until their provider and terminal APIs are verified.

| Patch | What it does | Default |
|---|---|---|
| Acode storage improvements | Declares the Android all-files access permission, opens Android's access settings when that permission is missing, and enables recursive deletion of non-empty folders in the Alpine file provider. | On |

### Granting all-files access

The storage patch only declares the permission. Android requires you to switch it on yourself:

1. Patch and install Acode, then open it. If the permission is missing, Acode opens Android's all-files access page.
2. Turn on **Allow access to manage all files** for Acode (the wording varies by Android version and device), then return to Acode.
3. If the page did not open, go to **Settings → Apps → Acode → Special app access → All files access** and enable it there.

With the permission granted, the Alpine terminal can see files outside Acode's own storage (for example `/sdcard`).

## Release channels

| Channel | Where it comes from | Use it for |
|---|---|---|
| Stable | `main` | Regular releases. This is what the link above adds. |
| Pre-release | `dev` | Early access to new patches and fixes. |

To follow pre-releases, turn on **Pre-release patches** for the Zevro Patches source in Morphe. 

If a patch disappears from the list, check that **Pre-release patches** is still enabled.

## Updates

Morphe shows an update for an app you patched when the source has a newer version and the changelog has an entry for that app. See [CHANGELOG.md](CHANGELOG.md) for what changed in each release.

## Contributing

Contributors and AI agents should read [AGENTS.md](AGENTS.md) first. It covers the branch workflow, the changelog format, how releases are published, and the checks required before changing patches.

## License

[GPLv3](LICENSE)
