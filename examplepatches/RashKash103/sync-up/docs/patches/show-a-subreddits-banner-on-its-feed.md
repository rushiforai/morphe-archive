---
patch: Show a subreddit's banner on its feed
settings:
  - key: sync_up_subreddit_banner
    where: Settings > Post options
compare:
  sync_up_subreddit_banner:
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.03, 1, 0.45]
---
Draws a subreddit's banner in a strip above its posts. Sync showed it only on the subreddit's
*About* page.

## What it changes

- **A banner above the posts.** It scrolls away with them, and opens as a picture when tapped.
- **Only while the posts are on the screen.** Moving to the inbox or anywhere else hides the
  banner along with the posts.
- **Nothing extra asked for, usually.** The banner comes from Reddit's own answer about the
  subreddit as Sync receives it. Where Sync opens a feed without having received that answer,
  it asks once.
- **Safe to fail.** A banner that cannot be fetched or drawn leaves the feed exactly as it was.

<!-- settings -->

## Limits

- **No banner, no strip.** A subreddit without one, the front page, and a multireddit, which
  have none of their own, are drawn as before.
- **Changing the view type hides the strip** until the subreddit is opened again or the app is
  restarted.
