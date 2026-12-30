---
patch: Hide the online count
capture:
  subreddit-header-count:
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.13, 1, 0.27]
pictures:
  - {shot: subreddit-header-count.webp, caption: "A subreddit's header with the member count alone"}
---

Takes the number of people online off a subreddit's header and *About* page.

## What it changes

- **No more "0 online".** Reddit no longer sends how many people are online, so Sync showed 0 on
  every subreddit. That part is now left out, and the member count stays.

## Limits

- If Reddit ever sends the number again, a nonzero count would show as before.
