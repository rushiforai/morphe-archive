---
patch: Keep your place in a feed
---
Brings a feed back to the post you were reading when the screen is rebuilt, rather than to the
top or to some other post.

## What it changes

- **The posts are remembered, not a row number.** Sync wrote down where a feed was as a row
  number. It also throws away cached posts two days after they were saved, from inside the
  very step that loads the next page, so after a couple of days working down one feed the
  number counted to a different post, or past the end, and the feed started again from the top.
- **The same post, at the same offset.** The handful of posts at the top of the screen are noted,
  and when the feed is rebuilt the same post is found and the feed is moved back to it, to the
  pixel.
- **It survives the screen being rebuilt.** The note travels with the state the app already
  saves, so it holds when the feed is rebuilt behind a post and when the app is started again
  after being dropped from memory.

## Limits

- **Only where the post is still there.** If the post itself has been thrown away, nothing is
  done and the feed behaves as Sync always did.
