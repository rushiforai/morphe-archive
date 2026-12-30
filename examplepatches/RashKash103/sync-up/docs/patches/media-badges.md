---
patch: Media badges
settings:
  - key: sync_up_media_badge
    where: Settings > Media
  - key: sync_up_media_badge_details
    where: Settings > Media
compare:
  sync_up_media_badge:
    # r/SampleClips: a video, which has no stream here and so never plays in the feed, then a
    # gallery.
    settings: {ui_mode_new: 4}
    open: "https://www.reddit.com/r/SampleClips/"
    crop: [0, 0.5, 1, 0.92]
  sync_up_media_badge_details:
    settings: {ui_mode_new: 4, sync_up_media_badge: words}
    open: "https://www.reddit.com/r/SampleClips/"
    crop: [0, 0.5, 1, 0.92]
notes:
  sync_up_media_badge_details: >-
    A gallery's count is taken from the feed as it loads, and a video's length only where Reddit
    says it.
---

Lets the badge Sync draws over a video, a GIF, an album, or an NSFW post move out of the middle
of its picture into the bottom right corner, in words or as an icon.

## What it changes

- **Out of the way.** Sync's round badge sits in the middle of the picture and covers what it
  shows. In a corner it doesn't, and it is raised above the link's address where a post shows
  one.
- **In words** (*Reddit ▶*, *GIF*, *Album*, *NSFW*), **or as icons** where an icon says it
  plainly: a play mark for a video, stacked pictures for an album.
- **How long and how many.** A video's badge can say how long it runs (*Reddit 0:12 ▶*), and a
  gallery's how many pictures it holds (*Album · 5*).
- **NSFW is red**, and NSFW and spoilers are always words.
- **Spoilers are badged.** A preview hidden for being a spoiler (see
  [Hidden previews](#hidden-previews)) is badged as one in every style.

<!-- settings -->
