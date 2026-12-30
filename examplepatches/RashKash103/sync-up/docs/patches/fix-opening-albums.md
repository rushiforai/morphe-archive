---
patch: Fix opening albums
---

Makes Reddit galleries open again. Reddit stopped answering the request Sync uses to look up a post,
so tapping an album raised an error instead of opening it.

## What it changes

- **The post is read from its own thread.** The thread carries the same gallery, so it is asked
  for instead, and the answer is handed to Sync in the shape it used to get.
- **Ordinary feeds are untouched.** Only the single-post lookup is answered this way; listings
  were never affected.
