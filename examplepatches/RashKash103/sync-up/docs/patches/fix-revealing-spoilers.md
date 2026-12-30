---
patch: Fix revealing spoilers
---

Opens a spoiler where it sits when you tap it. Sync answered the tap with "Missing post
information" instead.

## What it changes

- **Tapped spoilers open in place.** A spoiler is hidden by being painted in the color it sits
  on, so the one you tapped is remembered and that painting is skipped.
- **Nothing is fetched or rewritten.** The post's stored text is left alone, which is where
  Sync's own approach went wrong.

## Limits

- **A spoiler closes again** if the text is built afresh, for example when the thread is
  reloaded.
