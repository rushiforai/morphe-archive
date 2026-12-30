---
patch: Hidden previews
settings:
  - key: sync_up_preview_cover
    where: Settings > Filters
  - key: sync_up_cover_spoilers
    where: Settings > Filters
  - key: sync_up_tap_to_show_preview
    where: Settings > Filters
  - key: sync_up_hide_in_thread
    where: Settings > Filters
compare:
  sync_up_preview_cover:
    settings: {new_filters_content_nsfw: true, nsfw_previews_preference: true, sync_up_hide_in_thread: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp013/"
    crop: [0, 0.04, 1, 0.56]
    wait: 10
notes:
  sync_up_preview_cover: >-
    Applies where Sync's *Hide all NSFW previews* or *Selectively hide NSFW previews* is on. Below
    Android 12 a solid color is drawn either way.
  sync_up_tap_to_show_preview: The picture stays shown until the app is closed.
---

Lets a hidden NSFW preview be drawn as a blur of the picture rather than a solid color, and
hides spoiler previews too.

## What it changes

- **A blur instead of a block of color.** Where Sync hides an NSFW preview, it can be drawn as a
  blur of the picture, so the post still reads as a picture.
- **Spoilers can be hidden too**, the same way, which Sync never did.
- **A tap to uncover.** The first tap can show the picture where it is, and the next open it.
- **Hidden in the post as well.** Sync shows a hidden post's picture whole once the post is
  opened; it can be kept covered there too.

<!-- settings -->

## Limits

- **The blur needs Android 12 or later.**
- **Nothing is hidden unless Sync's own NSFW hiding is on**, or the spoiler switch is.
