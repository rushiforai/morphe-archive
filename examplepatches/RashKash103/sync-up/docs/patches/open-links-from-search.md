---
patch: Open links from search
settings:
  - key: sync_up_search_links
    where: Settings > History
notes:
  sync_up_search_links: >-
    Turned off, the panel behaves exactly as Sync's own: only an address beginning `https://` is
    offered as a row, and the button and the search key search for what was typed.
compare:
  sync_up_search_links:
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input tap 977 125", "sleep 2", "input text example.com/hot-plate-guide", "sleep 2"]
    crop: [0, 0.02, 1, 0.33]
---
Paste a link into the search panel and it opens, as if it had been tapped in a comment.

## What it changes

- **The button says *Open URL*** while what is typed is a link, and the keyboard's search key
  opens it too.
- **Part of an address is enough.** The end of a Reddit address works, such as `r/pics`,
  `u/someone`, or `r/pics/comments/abc123`, and so does an address without its `https://`,
  such as `old.reddit.com/r/pics`.
- **The row under *Actions* names the address** it will open, so a partial one can be checked
  before it is tapped.
- **It goes where a tapped link goes.** A Reddit address opens in Sync, an Imgur picture in
  Sync's viewer, an Instagram or X address through your mirror where one is set up, and
  anything else in the browser.
- **Searches still search.** Words with a space are always searched for, and a site name counts
  as a link only with a common ending like `.com`, so `node.js` still searches.

<!-- settings -->
