---
patch: Make an address in a post tappable
capture:
  address-in-a-post:
    open: "https://www.reddit.com/r/TinkerBench/comments/smp007/"
    crop: [0, 0.425, 1, 0.555]
pictures:
  - {shot: address-in-a-post.webp, caption: "An address to a site Sync does not know, drawn as a link"}
---

Draws a bare address in a post's body as a link, whatever site it points at.

## What it changes

- **Every address is a link.** Sync made a bare address tappable only where it recognized the
  host, which is Reddit, Imgur, and a couple besides. Any address in a post body is now written
  as a link.
- **Links already written are left alone**, including ones whose words carry escaped brackets,
  so nothing is wrapped twice.
