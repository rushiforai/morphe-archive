---
patch: Recover post thumbnails from the archive
---
Fills in the blank tile an older post shows where Reddit has purged its preview, using the
linked image from the Wayback Machine.

## What it changes

- **Thumbnails come back on older posts.** Reddit throws away the preview it made for older
  posts, leaving a blank tile even where opening the post still works. The linked picture is
  fetched from the Wayback Machine instead.
- **Only after a preview has failed.** Nothing is asked of the archive for a preview that loads.

## Limits

- **Only what the archive holds.** A picture the Wayback Machine never captured leaves the tile
  blank, as before.
