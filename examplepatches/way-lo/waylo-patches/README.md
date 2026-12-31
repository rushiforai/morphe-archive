# way-lo Patches

Personal patches for Android apps, for use with [Morphe](https://morphe.software).
These are independent patches by way-lo, not part of or endorsed by the Morphe project.

## How to use these patches

Add this repo as a patch source in Morphe Manager: `https://github.com/way-lo/waylo-patches`
(or use the one-click link <https://morphe.software/add-source?github=way-lo/waylo-patches>).

Or patch locally with a built `.mpp` file, see [Building locally](#-building-locally).

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.5.0](https://github.com/way-lo/waylo-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;7 patches total
<details open>
<summary>📦 Google News&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.google.android.apps.magazines`

**🎯 Supported versions:**

| 5.163.0.947799485 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Enable CustomTabs](#enable-customtabs) | Enables CustomTabs to open articles in your default browser. |  |
| [GmsCore support](#gmscore-support) | Allows Google News to sign in via MicroG (GmsCore) instead of Google Play Services when installed under a renamed package. | • MicroG build |

</details>

<details open>
<summary>📦 Podcast Addict&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**Package name:** `com.bambuna.podcastaddict`

**🎯 Supported versions:**

| 2026.18.1 | 2026.17.1 | 2026.16 | 2026.15 | 2026.14.1 | 2026.14 | 2026.7 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [New episodes notification opens recent episodes](#new-episodes-notification-opens-recent-episodes) | Tapping the notification for newly found episodes opens the Recent episodes list instead of the New episodes list, where reviewing an episode removes it. |  |
| [Swipe to add/remove on new episodes](#swipe-to-add-remove-on-new-episodes) | On the New episodes screen, swipe an episode left or right to add it to the playlist, or to remove it if it is already there. Podcast Addict 2026.17+ has its own swipe actions. Using both is untested, so leave the app's swipe actions off. |  |
| [Swipe to add/remove on recent episodes](#swipe-to-add-remove-on-recent-episodes) | On the Recent episodes screen, swipe an episode left or right to add it to the playlist, or to remove it if it is already there. Podcast Addict 2026.17+ has its own swipe actions. Using both is untested, so leave the app's swipe actions off. |  |
| [Swipe to remove from playlist](#swipe-to-remove-from-playlist) | Swipe an episode left or right in the Playlist to remove it from the playlist. Swiping between the Playlist tabs no longer works, tapping the tab titles does. Podcast Addict 2026.17+ has its own swipe actions. Using both is untested, so leave the app's swipe actions off. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Change package name](#change-package-name) | Appends ".morphe" to the package name by default. Changing the package name of the app can lead to unexpected issues. | • Package name<br>• Update permissions<br>• Update providers |

</details>

<!-- PATCHES_END -->

<a id="swipe-to-remove-from-playlist"></a>
<a id="swipe-to-add-remove-on-recent-episodes"></a>
<a id="swipe-to-add-remove-on-new-episodes"></a>

## Podcast Addict: swipe patches

Podcast Addict has four patches: the three swipe patches below, and the
[notification patch](#new-episodes-notification-opens-recent-episodes). Each can be turned on or off
on its own.

| Patch | Screen | Swipe a row left or right to… |
|-------|--------|-------------------------------|
| Swipe to remove from playlist | Playlist | remove the episode from the playlist |
| Swipe to add/remove on recent episodes | Recent episodes | add the episode to the playlist, or remove it if it is already there |
| Swipe to add/remove on new episodes | New episodes | the same as Recent episodes |

- The row follows your finger and fades. Release past about a third of the screen width to run the
  action, or release earlier and it snaps back. On Recent and New episodes the row slides back into
  place, since the episode stays in that list.
- The swipe uses the app's own long press menu actions ("Remove from Playlist" / "Add to Playlist"), so
  the app decides what applies to the episode. Where the menu has no such action, the swipe does nothing.
- Only clearly horizontal drags count, so vertical scrolling, pull to refresh and drag-to-reorder with
  the handle still work.
- **On the Playlist screen, swiping between the tabs no longer works on top of the rows.** Tapping the
  tab titles still works.
- Other filtered episode lists (Downloaded, Favorites, …) are not affected.
- Podcast Addict added its own swipe actions in `2026.17` (Settings → Display → Gestures, off by default).
  These patches have not been tested with those actions turned on. Leave them off while using the swipe
  patches.

### Versions

Tested on Podcast Addict `2026.7`, `2026.14`, `2026.14.1`, `2026.15`, `2026.16`, `2026.17.1` and `2026.18.1`. Other versions are marked
experimental. A premium-unlocked modded APK works as long as its code structure is the stock one.

Podcast Addict changed how its lists are built in `2026.14.1`, so the patches have two code paths and
pick the right one when patching:

| Versions | Lists | How the swipe is wired in |
|----------|-------|---------------------------|
| up to `2026.14` | ListView (`DragSortListView` for the Playlist) | [PlaylistSwipeToRemove](extensions/extension/src/main/java/app/waylo/extension/podcastaddict/PlaylistSwipeToRemove.java) hooks the drag-sort list's touch handling. The episode lists use [EpisodeListSwipe](extensions/extension/src/main/java/app/waylo/extension/podcastaddict/EpisodeListSwipe.java). |
| `2026.14.1` and later | RecyclerView (`SortableRecyclerView`, `EpisodeRecyclerView`) | [RecyclerSwipe](extensions/extension/src/main/java/app/waylo/extension/podcastaddict/RecyclerSwipe.java) gets `onInterceptTouchEvent` / `onTouchEvent` overrides added to the list classes. |

[ContextMenuAction](extensions/extension/src/main/java/app/waylo/extension/podcastaddict/ContextMenuAction.java)
runs the long press menu action, for the episode lists in all versions and for the Playlist from
`2026.14.1`: the fragment builds its context menu into an invisible menu, and the matching item is
selected through the activity, the way a tap on the menu does. On older versions the Playlist swipe
calls the same remove method the menu uses directly.

The patches find the code through names that are not obfuscated: the list class names, framework
method names, and log strings such as `"PlayListFragment"` and `"Episode Grid Size default value was NOT
set!! - "`. If a later version stops patching, the error names the lookup that failed.

<a id="new-episodes-notification-opens-recent-episodes"></a>

## Podcast Addict: New episodes notification opens recent episodes

When an update finds new episodes, Podcast Addict shows a notification that opens the New episodes
list. Reviewing an episode removes it from that list, so it is a poor place to land. With this patch,
tapping the notification opens the **Recent episodes** list instead, where episodes stay.

- Only that notification changes. The New episodes screen itself, and opening it from the app's menu
  or a widget, work as before.
- The patch retargets the notification's tap intent to the filtered episode list with the Recent
  filter ([RecentNotification](extensions/extension/src/main/java/app/waylo/extension/podcastaddict/RecentNotification.java)).
  The filter is found by its name, `LATEST_EPISODES`, at runtime, so it does not depend on obfuscated
  names.
- Checked with the Morphe CLI on `2026.7`, `2026.14`, `2026.14.1`, `2026.16` and `2026.17.1`, and on
  device on `2026.16`, `2026.17.1` and `2026.18.1`.

## Google News

Ported from [docbt/patched-up](https://github.com/docbt/patched-up) so Google News can be patched in one pass
from this source. Developed against Google News `5.163.0.947799485`.

| Patch | What it does |
|-------|--------------|
| **GmsCore support** | Signs in through [MicroG RE](https://github.com/MorpheApp/MicroG-RE) instead of Google Play Services. Rewrites the app's `com.google.*` GMS actions, permissions and authorities to `app.revanced.*` (or `app.morphe.*`, see *MicroG build* below), adds the MicroG spoofing metadata, and bypasses the Play Services availability checks. |
| **Enable CustomTabs** | Opens articles in your default browser through CustomTabs instead of the in-app WebView. |
| **Change package name** | Pulled in by both patches above so the app installs next to the stock one (adds `.morphe` by default). Also renames the permissions and content providers the app declares under its package name. Off by default for every other app. |

### MicroG build

MicroG RE 8.0 was renamed **Morphe MicroG** and its package changed from `app.revanced.android.gms` to
`app.morphe.android.gms`. GmsCore support has a **MicroG build** option for this:

- **MicroG RE 7 and older** (`app.revanced.android.gms`) is the default, so existing setups keep working.
- **Morphe MicroG 8 and newer** (`app.morphe.android.gms`): pick this before patching if you installed MicroG 8.

Android treats the two as different apps, so an app patched for one cannot use the other. After switching MicroG
you have to patch Google News again. The Morphe MicroG option has been confirmed by one user to work with an account already on the device.
Adding a new account and notifications have not been confirmed with it.

### Changes from patched-up

- **Sign-in fix.** GmsCore support also adds `<package android:name="app.revanced.android.gms"/>` to the
  manifest `<queries>`. On Android 11 and later, package visibility otherwise hides MicroG from the app: it
  cannot resolve MicroG's `auth.accounts` provider, sees no accounts, and sign-in ends in
  **"This account already exists on your device"**
  ([patched-up issue #34](https://github.com/docbt/patched-up/issues/34)).
- **Google News notifications (partial fix, unconfirmed):** corrects the app's manifest so it uses MicroG's
  push-messaging names (`com.google.android.c2dm.*` permissions and actions become the MicroG build's
  `android.c2dm.*`). This has not yet been confirmed to restore notifications
  ([#5](https://github.com/way-lo/waylo-patches/issues/5)).
- **Installs next to the official app.** "Change package name" also renames the permissions and content
  provider authorities the app declares under its own package name, plus the `content_authority` string the
  app reads. Without that, the renamed app could not be installed while the official Google News is
  installed (`INSTALL_FAILED_DUPLICATE_PERMISSION`, [#4](https://github.com/way-lo/waylo-patches/issues/4)).
- "Change package name" is opt-in for apps that do not depend on it.

### Version notes

- **Enable CustomTabs is the fragile one.** It finds its targets by obfuscated class names (`Laeah`, `Ladzz`,
  ...) that change with almost every Google News release, so expect it to fail on a new version until its
  fingerprints are updated. If it does, untick it and patch with GmsCore support alone.
- GmsCore support finds its targets by strings, so it usually survives new versions.
- Do not combine these with the patched-up source on the same APK. The patches are the same and would apply twice.

## 🛠️ Building locally

Needs Java 21 and a GitHub token that can read packages (Morphe's libraries are hosted on GitHub Packages,
which requires a token even for public packages).

1. Create a token with the `read:packages` scope: <https://github.com/settings/tokens/new?scopes=read:packages&description=Morphe>
2. Put it in `~/.gradle/gradle.properties`:
   ```properties
   gpr.user = your_github_username
   gpr.key = ghp_xxxxxxxxxxxxxxxxxxxx
   ```
3. Run `./gradlew buildAndroid`
4. The bundle is `patches/build/libs/patches-*.mpp`. Use it in Morphe like any other local patch bundle.

### Building on GitHub (no local setup)

The **Build .mpp** workflow builds the bundle and attaches it to the run as an artifact. It runs on every push
to a `test/...` branch, and from any branch with "Run workflow" on the Actions tab.

The **Release** workflow is Morphe's template release pipeline: pushes to `dev` and `main` with `feat:` /
`fix:` commits create pre-releases and releases. Morphe Manager uses the releases from `main`.

## 🧑‍💻 Development notes

- Work on a `test/...` branch (the Build .mpp workflow checks that it compiles), then open a pull request into
  `main`. Merging releases automatically, with the version taken from the commit messages: `fix:` bumps the
  last number, `feat:` the middle one, and `docs:` / `chore:` / `build:` release nothing.
- To test a bundle before it reaches `main`, push the branch to `dev`: that publishes a pre-release
  (`x.y.z-dev.n`) whose `.mpp` can be downloaded from the Releases page.
- Do not hand-edit `patches-list.json`, `patches-bundle.json` or `CHANGELOG.md`, the release workflow updates
  them. The patches list at the top of this README is generated too, on each release.
- To add a patch for another app, add a package under `patches/src/main/kotlin/app/waylo/patches/<app>/`
  with a `Fingerprints.kt` and a patch file, plus any extension code under
  `extensions/extension/src/main/java/app/waylo/extension/<app>/`.
- See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md).

## 📜 License

way-lo Patches are licensed under the [GNU General Public License v3.0](LICENSE), with the additional
terms in the [NOTICE](NOTICE). This project is based on the Morphe patches template.
