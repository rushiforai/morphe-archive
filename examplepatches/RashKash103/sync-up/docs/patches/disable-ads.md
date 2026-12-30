---
patch: Disable ads
---

Takes the ads out from between the posts in your feed.

## What it changes

- **No ads in the feed.** The ad rows Sync puts between posts are no longer shown, and nothing
  is loaded for them.
- **No house ads either.** When its ad service had nothing to show, Sync loaded a page of its
  own in their place. That page is no longer shown or requested.

## Limits

- **The Sync for Lemmy prompt is a separate patch.** The sheet offering Sync for Lemmy at
  startup is removed by [Disable Sync for Lemmy bottom sheet](#disable-sync-for-lemmy-bottom-sheet).
