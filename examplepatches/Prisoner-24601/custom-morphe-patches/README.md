# 🧩 Custom Morphe Patches

Add-on YouTube and Reddit patches for use with [Morphe](https://morphe.software):

- **Keyboard speed shortcuts**: the `-` and `=` keys of a hardware keyboard decrease and increase
  the playback speed, like `<` and `>` on the YouTube website.
- **Keyboard comments shortcut**: the `Y` key shows and hides the comments of the video.
- **Keyboard fullscreen shortcut**: the `F` key enters and exits fullscreen.
- **Keyboard minimize shortcut**: the `Esc` key minimizes the video to the miniplayer.
- **Keyboard frame step shortcuts**: the `[` and `]` keys step the video one frame back and forward.
- **Keyboard top comments shortcut**: the `T` key shows the Top comments, such as to leave the Timed comments.
- **Keyboard SponsorBlock skip shortcut**: the `Enter` key presses the SponsorBlock skip button.
- **DeArrow original titles**: videos with a DeArrow title show both the DeArrow title and the
  original title, such as `Clear, descriptive title | YOU WON'T BELIEVE WHAT HAPPENED`.
- **Comments menu item**: the menu of a video in a feed or list, such as the Home feed, the watch
  history and playlists, has a Comments item that opens the comments without playing the video.
- **Go to channel menu item**: the menu of a video in a feed or list, such as the Home feed, has a Go to channel
  item that opens the channel of the video.
- **Monitor caption size**: one caption size on the phone and another on a monitor, such as with
  Samsung DeX or a USB-C dock, without changing any setting when docking.
- **Morphe UI size on monitors**: the buttons and dialogs that Morphe adds, such as the search button of the
  comments, have the right size on a monitor instead of being much too big.
- **Fix downloads**: fixes downloads of Morphe Patches 2.6 that get stuck at 0%.
- **Mouse and arrow key swipes** (Reddit): dragging with a mouse swipes like a finger, such as between
  the images of a post, and the left and right arrow keys move one image at a time.

This bundle is an add-on. Its patches work through the official Morphe patches, so
apply it **together with** the official "Morphe Patches" source, never on its own.

### How to use these patches

1. Add this source to Morphe Manager: https://morphe.software/add-source?github=Prisoner-24601/custom-morphe-patches
2. Patch YouTube in **Expert mode**, which gives each source its own tab. Keep your usual
   selection in the Morphe Patches tab and enable the patches you want in this one.
3. Confirm the "Multiple patch sources selected" warning.

### Keyboard speed shortcuts

- `-` / numpad `-` lowers the speed, `=` / `+` / numpad `+` raises it, holding a key repeats.
- Each press moves to the next multiple of the step (default 0.25x, so 1.1x goes to 1.25x
  or 1.0x), between 0.25x and 8x. A toast shows the new speed.
- Only while a video is open. Text fields (search, comments) and Ctrl/Alt/Meta combinations
  are left alone.
- The step is the **Speed step** patch option: 0.05x, 0.10x, 0.25x or 0.50x.

### Keyboard comments, fullscreen and minimize shortcuts

- `Y` shows the comments panel of the open video. If a panel is open, such as the comments
  or the description, `Y` closes it with the close button of the panel.
  `F` enters fullscreen, and exits it in fullscreen.
  `Esc` minimizes the video to the miniplayer, also from fullscreen or with the comments open.
- The key of each is its **Key** patch option: a single letter or digit, `Esc`, `Backspace` or `Tab`.
- Like the speed keys, they only work while a video is open, and not while typing or with Ctrl/Alt/Meta.
- Morphe Patches 2.7 and newer have their own **Keyboard shortcuts** patch, with the keys of the YouTube website
  (turned on in Settings → Morphe → Keyboard shortcuts). It uses `K` (play and pause) and `M` (mute), so the
  comments shortcuts of this bundle use `Y` and `T`. Both use `F` for fullscreen, which does the same either way.
  Without an open video, `Esc` keeps its usual action of going back.
- The comments shortcut uses the command router of Morphe Patches 2.2 or newer.
  The fullscreen shortcut uses Morphe's fullscreen controller when **Exit fullscreen mode**,
  **Open videos fullscreen** or **Open Shorts in regular player** is applied, and otherwise
  taps the fullscreen button of the player.

### Keyboard frame step shortcuts

- `[` steps one frame back and `]` one frame forward.
  The video is paused first.
- Holding `]` plays the video at 0.25x until the key is released, then pauses again.
  Holding `[` keeps stepping back, 4 frames a second.
- The length of a frame comes from the video quality, such as 60 fps for 1080p60, and 30 fps
  if the quality has no frame rate. The **Frame rate** patch option sets a fixed frame rate instead.
- `{` and `}` (with Shift) keep their default action. The YouTube website uses `,` and `.`, which the
  Keyboard shortcuts patch of the Morphe YouTube patches (2.7 and newer) uses for frame steps too, so this
  bundle uses other keys.

### Keyboard top comments shortcut

- `T` shows the **Top** comments of the open video, with the sort buttons (Top, Timed, Newest).
- Made for the **Timed** comments, which have no sort buttons: they are replaced by a message at the top of
  the list, and the list follows the video, so the message is hard to scroll back to.
- If a Top button is shown, `T` presses it. Otherwise it closes the comments and opens them again as new,
  which shows the Top comments, as when the comments are first opened. If the comments are closed, `T` opens
  them on Top.
- The key is its **Key** patch option. Like the other shortcuts, it only works while a video is open.

### Keyboard SponsorBlock skip shortcut

- `Enter` (or the `Enter` key of the numpad) presses the skip button of SponsorBlock while it is shown,
  such as **Skip sponsor**. If the **Skip to highlight** button is shown instead, it presses that one.
- It also works while the skip button is hidden with the player controls (the **Auto hide skip button**
  setting of Morphe), as long as the video is still in the segment, so the controls don't need to be shown first.
- Without a skip button, `Enter` keeps its usual action.
- The key is its **Key** patch option, like the other shortcuts. No Morphe patch uses `Enter`.
- Needs the **SponsorBlock** patch of the Morphe Patches source, with the skip button shown
  (segments set to **Show a skip button** in Settings → Morphe → SponsorBlock).

### DeArrow original titles

- Needs the **DeArrow** patch of the Morphe Patches source, and DeArrow titles turned on in
  Settings → Morphe → DeArrow of the patched app, for the places you want them.
- Only videos with a DeArrow title change. Other videos show their title as before.
- The original title is the title as set by the uploader, also when YouTube shows an auto-translated title.
- If both titles are the same apart from capitalization or spacing, the title is shown once.
- If the original title cannot be fetched, only the DeArrow title is shown until it is fetched again.
- The DeArrow icon (if enabled in the Morphe settings) is shown before the combined title.
- Casual mode of DeArrow still works: when it keeps the original title, only the original title is shown.
- Which title is shown first is the **Title order** patch option: DeArrow title first (default)
  or original title first.
- The text between the titles is the **Separator** patch option: ` | `, ` — `, ` • ` or a new line.
- How it works: after all patches are executed, it changes the DeArrow code of the Morphe YouTube
  patches, so the original title is always fetched for videos with a DeArrow title
  (`DeArrowTitle.needsOriginalTitle`) and is combined with the DeArrow title (`DeArrowTitle.titleFor`).

### Comments menu item

- The ⋮ menu (or tap and hold menu) of a video in a feed or list has a **Comments** item, as the first
  of the Morphe items. It opens the comments panel of the video over the page, without playing the
  video. Replies open in the panel as usual.
- Works in the lists that show the Morphe items in the menus of videos, such as the Home feed,
  subscriptions, search results, channel pages, playlists and the watch history.
- If the video has no comments, such as when they are turned off, a message says so.
- Needs the official Morphe Patches source with one of its patches that add items to the menus of
  videos, such as **Save to Watch later button** or **Ask flyout menu**. The comments panel is
  requested the same way as by the comment button of Morphe's **Cards with action buttons** layout.

### Go to channel menu item

- The ⋮ menu (or tap and hold menu) of a video in a feed or list has a **Go to channel** item, with the Morphe
  items. It opens the channel of the video, the same as tapping the channel name or picture of the video.
- Works in the lists that show the Morphe items in the menus of videos, such as the Home feed, subscriptions,
  search results, playlists and the watch history.
- The channel is looked up when the menu opens, so it usually opens right away. If it can't be found, a message
  says so.
- Needs the official Morphe Patches source with one of its patches that add items to the menus of videos, such
  as **Save to Watch later button**.

### Monitor caption size

- The captions of YouTube grow with the size of the player, so on a monitor they are much larger than
  on the phone. This patch uses one caption size on the phone and another on a monitor.
- The sizes are the **Caption size on the phone** (100% by default) and **Caption size on a monitor**
  (75% by default) patch options. They are percentages like the caption size setting of Morphe, which
  the patch replaces: the Morphe setting no longer changes the size, whatever it is set to.
- The caption size of Android still applies to both, so leave it on one size, such as Normal.
- The screen is checked each time a caption is shown, so the size follows YouTube between the phone
  and the monitor without a restart.
- A monitor is a screen of at least 600 dp in both directions or the desktop of Samsung DeX, so a
  tablet also counts as a monitor.

### Morphe UI size on monitors

- For YouTube and Reddit. The Morphe patches size their own buttons and dialogs, such as the search button
  and the search dialog of the comments, for the screen the app first showed them on. After moving the app
  from the phone to a monitor, such as with Samsung DeX, they stayed sized for the phone, so they were two
  to three times too big on the monitor.
- With this patch, these sizes follow the screen the app is on, the same as the rest of the app.

### Fix downloads

- For the **Download in-app** and **Export to documents** download modes of the Morphe YouTube patches. The
  **External downloader** mode doesn't use it.
- To download a video, Morphe asks YouTube for it as another device. Morphe Patches 2.6 asks as Apple visionOS
  first, but YouTube can refuse all but about the first minute of the video to it, and the download then stays
  at 0%. This patch skips visionOS and asks as a TV first, the same as Morphe Patches 2.7.
- The TV gets no video title, so the title of exported videos is looked up separately.
- Not needed with Morphe Patches 2.7 and newer.

### Mouse and arrow key swipes

- For Reddit. Reddit ignores dragging with a mouse in its swipeable parts, such as the images of a post with several
  images, because they are made for fingers. With this patch, dragging with the left mouse button works like
  a finger, and clicking still works as a tap. A right-click is left alone.
- The left and right arrow keys swipe once under the mouse pointer: put the pointer on the images of a post
  and press an arrow key to see the previous or next image, one image per press.
- Without a mouse pointer on the screen, and while typing (such as a comment), the arrow keys keep their
  usual action. Holding an arrow key swipes once.
- Made for Samsung DeX or another mouse and keyboard; on the phone screen it changes nothing.

### Tip: one giant video at a time on a monitor

- On a monitor, such as with Samsung DeX or a USB-C dock, YouTube normally shows the home feed as
  a grid of videos, but sometimes shows one giant video at a time instead. The cause is not known yet.
- Unplugging and plugging the dock in again can fix it.
- A VPN seemed to make it happen more often: YouTube gets its layout from its server, and through a
  VPN the server can send another layout, or send it too late. Excluding YouTube from the VPN with
  the split tunneling (app exclusion) setting of the VPN app helped, but did not fix it for good.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.18.0](https://github.com/Prisoner-24601/custom-morphe-patches/releases/tag/v1.18.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;15 patches total
<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;13 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Comments menu item](#comments-menu-item) | Adds a Comments item to the menu of videos in feeds and lists, such as the Home feed, the watch history and playlists, which opens the comments of the video without playing it. Apply together with the Morphe YouTube patches. |  |
| [DeArrow original titles](#dearrow-original-titles) | Shows both the DeArrow title and the original title, instead of only the DeArrow title. Apply together with the Morphe YouTube patches, and turn on DeArrow titles in the Morphe settings. | • Separator<br>• Title order |
| [Fix downloads](#fix-downloads) | Fixes the 'Download in-app' and 'Export to documents' downloads of Morphe Patches 2.6, which can get stuck at 0% for videos longer than about a minute. Not needed with Morphe Patches 2.7 and newer, which have the same fix. Apply together with the Morphe YouTube patches. |  |
| [Go to channel menu item](#go-to-channel-menu-item) | Adds a 'Go to channel' item to the menu of videos in feeds and lists, such as the Home feed, the watch history and playlists, which opens the channel of the video. Apply together with the Morphe YouTube patches. |  |
| [Keyboard SponsorBlock skip shortcut](#keyboard-sponsorblock-skip-shortcut) | Makes a key of a hardware keyboard (Enter by default) press the skip button of SponsorBlock while it is shown or hidden with the player controls. Apply together with the SponsorBlock patch of the Morphe YouTube patches. | • Key |
| [Keyboard comments shortcut](#keyboard-comments-shortcut) | Makes a key of a hardware keyboard (Y by default) show and hide the comments of the video. Apply together with the Morphe YouTube patches 2.2 or newer, which this patch uses to show the comments. | • Key |
| [Keyboard frame step shortcuts](#keyboard-frame-step-shortcuts) | Makes the [ and ] keys of a hardware keyboard pause the video and step one frame back and forward. Holding a key repeats the step. | • Frame rate |
| [Keyboard fullscreen shortcut](#keyboard-fullscreen-shortcut) | Makes a key of a hardware keyboard (F by default) enter and exit fullscreen while a video is open. | • Key |
| [Keyboard minimize shortcut](#keyboard-minimize-shortcut) | Makes a key of a hardware keyboard (Esc by default) minimize the open video to the miniplayer, also from fullscreen or with the comments open. | • Key |
| [Keyboard speed shortcuts](#keyboard-speed-shortcuts) | Makes the - and = keys of a hardware keyboard decrease and increase the playback speed. Apply together with the Morphe YouTube patches, which this patch uses to change the speed. | • Speed step |
| [Keyboard top comments shortcut](#keyboard-top-comments-shortcut) | Makes a key of a hardware keyboard (T by default) show the Top comments of the video, such as to leave the Timed comments, whose sort buttons are hard to get back to. Apply together with the Morphe YouTube patches 2.2 or newer. | • Key |
| [Monitor caption size](#monitor-caption-size) | Sets the caption size by the screen the app is on: one size on the screen of the phone, another on a monitor, such as with Samsung DeX or a USB-C dock. Replaces the caption size setting of Morphe. | • Caption size on the phone<br>• Caption size on a monitor |
| [Morphe UI size on monitors](#morphe-ui-size-on-monitors) | Fixes the size of the buttons and dialogs that the Morphe patches add, such as the search button of the comments, on a monitor such as with Samsung DeX, where they are otherwise much too big. |  |

</details>

<details open>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Morphe UI size on monitors](#morphe-ui-size-on-monitors) | Fixes the size of the buttons and dialogs that the Morphe patches add, such as the search button of the comments, on a monitor such as with Samsung DeX, where they are otherwise much too big. |  |
| [Mouse and arrow key swipes](#mouse-and-arrow-key-swipes) | Makes dragging with a mouse swipe like a finger, such as between the images of a post, and makes the left and right arrow keys of a keyboard swipe once under the mouse pointer. |  |

</details>

<!-- PATCHES_END -->

## 🧑‍💻 Development

- Commit to `main`: each push with a release-worthy commit publishes a stable release.
- Use semantic commit messages: `feat:` and `fix:` create releases, `chore:` does not.
- Do not edit the generated `patches-list.json`, `patches-bundle.json` or `CHANGELOG.md` by hand.

### 🛠️ Building locally

- Building needs a GitHub token with the `read:packages` scope, see
  [the patcher setup docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment).
- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`

## 📜 License

These patches are licensed under the [GNU General Public License v3.0](LICENSE).
They are not made or endorsed by the Morphe project.
