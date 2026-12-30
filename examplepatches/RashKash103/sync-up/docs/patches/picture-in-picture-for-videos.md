---
patch: Picture-in-picture for videos
settings:
  - key: sync_up_picture_in_picture
    where: Settings > Media
capture:
  picture-in-picture:
    open: "https://www.reddit.com/r/SampleClips/"
    settings: {ui_mode_new: 3, sync_up_picture_in_picture: true}
    # Home, which enters the small window by the same path as a swipe home. A swipe sent on a
    # slow emulator was read as the start of Recents.
    then: ["input tap 1123 828", "sleep 4", "input keyevent HOME", "sleep 4"]
    anywhere: true
    after: ["input keyevent HOME"]
pictures:
  - {shot: picture-in-picture.webp, caption: "A video carrying on in a small window after going home"}
---

Keeps a video playing in a small window over everything else when you leave the viewer, once you
turn it on.

## What it changes

- **Leave, and it keeps playing.** Going home or switching apps while a video plays shrinks it
  into a window shaped to the video.
- **Android's own controls.** The window has a play and pause button, a button to bring the
  viewer back full screen, and one to close it, which closes the viewer too.
- **Turning and folding are handled in place.** The viewer now handles turning the screen and
  opening a foldable itself, which the window needs, and a zoomed picture is fitted to the
  screen again afterwards, as before.

<!-- settings -->

## Limits

- **Android 8 and later.**
- **Off until you turn it on.**
