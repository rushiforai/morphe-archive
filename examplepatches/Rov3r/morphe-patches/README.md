# Rov3r Patches

Android app patches maintained by Rov3r and distributed as a single Morphe patch
bundle.

## Add this source

[Add Rov3r Patches to Morphe](https://morphe.software/add-source?github=Rov3r/morphe-patches)

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v0.1.0](https://github.com/Rov3r/morphe-patches/releases/tag/v0.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;18 patches total
<details open>
<summary>📦 VSCO&nbsp;&nbsp;•&nbsp;&nbsp;18 patches</summary>
<br>

**🎯 Supported versions:**

| 508 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Always unmute videos](#always-unmute-videos) | Keeps video playback unmuted. |  |
| [Block marketing attribution](#block-marketing-attribution) | Disables selected marketing attribution integrations. |  |
| [Block usage analytics](#block-usage-analytics) | Disables selected usage analytics integrations. |  |
| [Copy media link](#copy-media-link) | Adds a tracking-clean direct-media link to the post menu and optionally the action row. |  |
| [Disable video autoplay](#disable-video-autoplay) | Disables automatic video playback. |  |
| [Download posts](#download-posts) | Saves cached post photos when available, with direct photo and video download fallback and configurable filenames. |  |
| [Force full-resolution photos](#force-full-resolution-photos) | Requests the original photo URL in the home feed and opened posts, without changing profile thumbnails. |  |
| [Hide Favorite action](#hide-favorite-action) | Hides the native Favorite action on post detail screens. |  |
| [Hide Message action](#hide-message-action) | Hides the native Message action on post detail screens. |  |
| [Hide Repost action](#hide-repost-action) | Hides the native Repost action on post detail screens. |  |
| [Hide membership badge](#hide-membership-badge) | Hides membership badges on profiles. |  |
| [Hide membership promotions](#hide-membership-promotions) | Hides membership prompts and upgrade cards. |  |
| [Hide profile Follow button](#hide-profile-follow-button) | Hides the Follow/Following button on profiles. |  |
| [Hide profile Message button](#hide-profile-message-button) | Hides the Message button and its divider on profiles. |  |
| [Hide promotional cards](#hide-promotional-cards) | Hides editor, preset, recipe and studio promotional cards. |  |
| [Hide suggested users](#hide-suggested-users) | Hides suggested-user carousels and follow suggestions. |  |
| [Profile photo viewer](#profile-photo-viewer) | Long-press a profile photo to view it at full quality and optionally save it. |  |
| [Share media link](#share-media-link) | Adds original-media sharing to the post menu and optionally the action row. |  |

</details>

<!-- PATCHES_END -->

## VSCO — supported app version

The development bundle currently supports **VSCO 508** (Android package
`com.vsco.cam`). All 18 selectable VSCO patches target this version. Use an APK
matching version 508; other versions are not currently declared compatible.
The development bundle version and supported VSCO app version are separate.

## VSCO feature controls

Select each patch independently in Morphe when applying the bundle. Four patches
are selected by default; the other fourteen are opt-in. The selections below are
installer defaults, not a list of settings currently enabled on your device.

Selecting any feature adds a shared **Patch Settings** entry above VSCO's Settings
menu. Only installed features appear there. Selected optional UI, media and
privacy features start enabled unless an existing saved preference disables them.
Deselecting a feature at patch time prevents it from taking effect, even if its
old preference is still saved. Select it again to reuse that preference.

### Download posts

**Default selection: On.** Save post photos, videos and DSCO media. Photos use the
encoded source from VSCO's native image cache first: the original request if
full-resolution mode is enabled, otherwise the native display request. If the
source is unavailable or its format does not match the destination, the existing
direct download path is used. Video and DSCO saving use the direct download path.

### Copy media link

**Default selection: On.** Copy a tracking-clean direct-media link from the image
post's three-dot menu, independently of post downloads. An optional action-row
shortcut uses a slot freed by hiding a native action.

### Share media link

**Default selection: On.** Share an original-media link from the image post's
three-dot menu, independently of post downloads. An optional action-row shortcut
uses a slot freed by hiding a native action.

### Profile photo viewer

**Default selection: On.** Long-press a profile picture to open the original
photo using VSCO's native image loader. The small profile avatar stays unchanged.
The viewer offers Download and Close; Download becomes available after the
original source is cached and saves its original encoded format without another
network request. The preview decode is limited to 4096 pixels on its longest
edge for memory safety; the saved source is not resized. If the cache entry is
evicted, reopen the viewer before downloading.

### Force full-resolution photos

**Default selection: Off.** Request the original photo URL for newly bound
home-feed photos and opened posts, not profile grid thumbnails or detail
previews. It may increase browsing data use. Reopen or refresh an already
displayed post after changing the setting. Pairs with Download posts to save
the original cached photo when available.

### Hide Favorite action

**Default selection: Off.** Hide the native Favorite action on post detail screens.

### Hide Repost action

**Default selection: Off.** Hide the native Repost action on post detail screens.

### Hide Message action

**Default selection: Off.** Hide the native Message action on post detail screens.

### Hide profile Follow button

**Default selection: Off.** Hide the Follow/Following button on profiles.

### Hide profile Message button

**Default selection: Off.** Hide the Message button and its divider on profiles.

### Hide membership badge

**Default selection: Off.** Hide membership badges on profiles.

### Hide suggested users

**Default selection: Off.** Hide suggested-user carousels and follow suggestions.

### Hide membership promotions

**Default selection: Off.** Hide membership prompts and upgrade cards.

### Hide promotional cards

**Default selection: Off.** Hide editor, preset, recipe and studio promotional cards.

### Disable video autoplay

**Default selection: Off.** Disable automatic video playback.

### Always unmute videos

**Default selection: Off.** Keep video playback unmuted.

### Block usage analytics

**Default selection: Off.** Disable selected usage analytics integrations.

### Block marketing attribution

**Default selection: Off.** Disable selected marketing attribution integrations.

### Shared download settings and diagnostics

Download organization (remembered folder, optional username subfolders,
filename template and timestamp) is shared by post downloads and profile photo
saving, rather than listed as standalone patches. Filename templates support
`{id}`, `{username}`, `{type}`, and `{timestamp}`. Location is never used in
filenames or folder organization.

Diagnostics include the local source-cache outcome (HIT, MISS or NOT_ATTEMPTED).
If a download fails after starting, open **Patch Settings → Copy download
diagnostics** and paste the report into your bug report. The last 20 completed
transfers are stored locally with their stage, error category, HTTP status (if
available), byte count, URL normalization and query-preservation categories, and
best-effort fixed authorization error categories, but no URLs, filenames,
usernames, destination paths, account credentials or response bodies. Use **Clear
download diagnostics** to remove the history. Nothing is uploaded automatically.

### Upgrading from the old combined patch

Explicitly select any previously used optional UI, media or privacy feature to
retain it. If removing all patches, turn off "Disable video autoplay" first if
previously enabled, so that its saved native autoplay setting can be restored
before the extension is removed.

## Build

1. Install Java 21 and Android SDK Platform 36.
2. Add a GitHub token with `read:packages` to your user-level Gradle properties:

   ```properties
   gpr.user=YOUR_GITHUB_USERNAME
   gpr.key=YOUR_GITHUB_TOKEN
   ```

3. Run:

   ```powershell
   .\gradlew.bat buildAndroid
   ```

The patch bundle is written to `patches/build/libs/`.

## Releases

The included workflows publish prereleases from `dev` and stable releases from
`main`. Use semantic `feat:` and `fix:` commits so the release workflow updates
the bundle metadata, changelog, and patch list automatically.

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
