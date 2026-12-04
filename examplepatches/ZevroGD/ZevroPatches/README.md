# Zevro Patches

A collection of community-made patches for Android apps, built for [Morphe](https://github.com/MorpheApp).

## Supported apps

### Duolingo

**Package:** `com.duolingo`  
**Currently supported version:** `6.98.4 (2463)`

#### Lesson progress

| Patch | Description |
|---|---|
| Linear lesson progress | Removes Duolingo's experimental nonlinear progress curve, making the lesson bar fill in proportion to completed steps. |
| Constant speed lesson progress | Animates the lesson bar at a constant speed, with duration proportional to the distance travelled. Options: full-bar duration (default 5000 ms) and an optional cap on long updates (off by default). |
| Disable Rive lesson progress bar | Uses the standard Android progress bar instead of Duolingo's experimental Rive animation. |

Enable all three for linear, constant-speed lesson progress. Other progress bars, including quest progress, are unaffected.

#### Leagues

| Patch | Description |
|---|---|
| Remove leagues | Disables leaderboards, removing Leagues and the Diamond Tournament. Attempts to open the Leagues tab are redirected to Learn. |
| Block leagues notifications | Blocks push notifications related to leagues, leaderboards, tournaments, and friend nudges. |

#### Video calls

| Patch | Description |
|---|---|
| Remove video calls | Removes the video call tab and related promotions in session-end screens, app-open screens, the Practice Hub, and selected Plus screens. |
| Remove video call path nodes | Removes video call levels from the learning path. **Experimental; disabled by default.** |
| Hide video call quests | Hides the two daily quests that require completing a video call. |

### Organic Maps

**Package:** `app.organicmaps`  
**Version support:** All versions with the supported map toolbar layout

| Patch | Description |
|---|---|
| Hide Organic Maps help button | Hides Help and centers Search, Bookmarks, and Menu as a compact group. |

### Acode

**Package:** `com.foxdebug.acode`  
**Currently supported version:** `1.13.5` (stable)

| Patch | Description |
|---|---|
| Acode storage improvements | Adds all-files access permission, opens Android's access settings when permission is missing, and enables recursive deletion of non-empty folders. |

Newer Acode nightlies use a different native runtime and are not included until their provider and terminal APIs are verified.
