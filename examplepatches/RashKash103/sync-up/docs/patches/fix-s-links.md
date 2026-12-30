---
patch: Fix /s/ links
---

Opens Reddit's shortened `/s/` share links as the thread they point to, inside the app, rather
than failing.

## What it changes

- **A share link becomes the real thread.** Reddit's app shares links such as
  `reddit.com/r/<sub>/s/<code>`, which Sync could not open. Sync asks Reddit, signed in as you,
  where the link leads, and opens that thread as though you had tapped the thread itself.
- **Works from anywhere.** A share link tapped in a comment, or opened in Sync from another app,
  is handled the same way.
- **Only Reddit is trusted.** Where a short link leads anywhere but Reddit, it is not followed.

## Limits

- **The app has to be signed in first.** A share link opened while the app is not running
  starts the app, and the link opens once it has signed in.
- **A link that cannot be resolved opens in the in-app browser** instead, so it is never simply
  lost.
