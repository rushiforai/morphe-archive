---
patch: Open new wiki pages in the browser
capture:
  wiki-chip:
    open: https://www.reddit.com/r/SampleTrails/
    then: ["sleep 2", "tap: Wiki"]
    crop: [0, 0.56, 1, 0.97]
    wait: 5
pictures:
  - {shot: wiki-chip.webp, caption: "A subreddit's wiki, with the same page on the new wiki a tap away"}
---

Opens a subreddit's wiki page in the browser when Sync cannot load it, instead of saying
*Error loading wiki*. Links to Reddit's new wiki open there too, and every wiki page Sync shows
offers the same page on the new wiki.

## What it changes

- **Pages on Reddit's new wiki open.** Since May 2025 a subreddit can have pages on Reddit's new
  wiki that its old wiki does not have. Apps can only read the old one, so Sync said *Error
  loading wiki* for those pages, even when the subreddit links to them from its own posts. Now
  the page opens in the browser, and Sync says why.
- **Links to the new wiki open there.** A wiki link on `sh.reddit.com`, Reddit's address for its
  new site, goes straight to the browser. That is how a subreddit's old wiki points to where its
  pages moved, and Sync would only have opened the old page again.
- **A way to the new wiki from the old.** Every wiki page Sync opens has an *Open the new wiki*
  chip above it, which opens the same page on the new wiki in the browser. Nothing in the app can
  tell whether a subreddit still keeps its old wiki up to date, so the choice is yours.
- **Only when Reddit refuses the page.** A page Reddit says it does not have, or will not show, opens in the
  browser. A connection that dropped is left to Sync's own message, since the browser would fail
  the same way.
- **Everything else as before.** A page Sync can load opens in Sync's own wiki sheet.
