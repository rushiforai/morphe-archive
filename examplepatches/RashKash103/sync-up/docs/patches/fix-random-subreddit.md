---
patch: Fix random subreddit
settings:
  - key: sync_up_random_source
    where: Settings > General > Random subreddit
notes:
  sync_up_random_source: >-
    *Reddit search only* sends nothing to RedditRand, but leans toward larger subreddits.
---

Makes Sync's *Random* button and action open a random subreddit again. Reddit retired
`r/random` and `r/randnsfw`, so they closed and left you where you were.

## What it changes

- **A subreddit is picked for Sync.** A random subreddit is chosen and handed to Sync in the
  shape it asked for, so it opens as it always did.
- **RedditRand first.** By default the pick comes from RedditRand, a free service that keeps a
  list of subreddits, with Reddit's own subreddit search as the fallback when it does not answer.
- **Random NSFW stays NSFW.** *Random NSFW* still picks only from NSFW subreddits.

<!-- settings -->

## Limits

- **Random NSFW is an action, not a link.** It appears in *More actions* only where Sync's own
  setting for it is on. A link to, or a search for, `r/randnsfw` opens a subreddit of that name,
  as Sync always did.
