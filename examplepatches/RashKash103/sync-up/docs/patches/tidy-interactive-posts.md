---
patch: Tidy interactive posts
capture:
  interactive-post:
    open: "https://www.reddit.com/r/PixelGardens/comments/smp022/"
    crop: [0, 0.1, 1, 0.36]
pictures:
  - {shot: interactive-post.webp, caption: "An interactive post: the author's words, then one line with a way to open it"}
---

Replaces the notice Reddit leaves on a game or another interactive post with one line saying
what it is and a link to open it.

## What it changes

- **The author's words are kept.** What arrives of such a post is the text its developer wrote
  for places it cannot run, and that is left as it is.
- **Reddit's two lines go.** The note underneath about old Reddit not supporting the post is
  replaced by one line saying what the post is, with a link that opens it in a browser.

## Limits

- **The post itself cannot run in Sync.** It is a program that runs inside Reddit's own app, and
  none of it reaches the API, so a browser is the only way to see it.
