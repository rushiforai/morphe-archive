---
patch: Keep transparency in a picture
settings:
  - key: sync_up_lightbox_alpha
    where: Settings > Media
compare:
  sync_up_lightbox_alpha:
    open: "https://www.reddit.com/r/TinkerBench/comments/smp026/"
    then: ["input tap 624 560", "sleep 3"]
---

Draws the see-through parts of a picture opened in the viewer as the background behind it,
rather than as white.

## What it changes

- **Transparency survives.** Sync's zooming viewer decoded pictures in a way that dropped
  transparency, so see-through parts arrived opaque, showing whatever the file was saved over,
  white for most.
- **The viewer's own background shows through.** The see-through parts are filled with the
  color behind the viewer rather than opaque white.

<!-- settings -->

## Limits

- **A dark drawing on a clear background can vanish on black.** [Back a see-through picture with
  gray](#back-a-see-through-picture-with-gray) gives such a picture a gray sheet.
