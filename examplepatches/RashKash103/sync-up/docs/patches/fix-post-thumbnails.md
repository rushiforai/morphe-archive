---
patch: Fix post thumbnails
---

Fixes post thumbnails that would not load, by correcting the addresses Sync builds for them.

## What it changes

- **Escaped addresses unescaped.** Reddit sends picture addresses with `&amp;` in place of `&`,
  and Sync asked for them as they were, which failed. They are corrected before the picture is
  loaded.
