---
patch: Copy the text of any post
capture:
  copy-sheet:
    open: "https://www.reddit.com/r/TinkerBench/comments/smp007/"
    then: ["tap-id: more", "tap: Copy..."]
    crop: [0, 0.62, 1, 0.985]
pictures:
  - {shot: copy-sheet.webp, caption: "Copy selftext on a link post, beside Copy link"}
---

Lets the text written under a picture or link post be copied, as it can on a text post.

## What it changes

- **Copy selftext on every post with text.** Sync's *Copy...* menu offered it only on a text
  post, so the words under a picture or a link could not be copied at all. It now sits beside
  *Copy link* on any post that has text.
- **Nothing changes on a text post**, which keeps its one entry.
