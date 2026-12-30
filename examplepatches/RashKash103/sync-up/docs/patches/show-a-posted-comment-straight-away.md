---
patch: Show a posted comment straight away
---

Shows a comment or an edit as soon as you send it. Some of Reddit's answers made the app take a
posted comment for a failure, so it did not appear until the thread was refreshed.

## What it changes

- **The comment appears where it belongs.** Reddit answers some new comments and edits in a
  newer, compact shape, which Sync read as a failure. That answer is put back in the shape Sync
  reads, so the comment is drawn at once, with its own upvote.
- **No false error.** Sync's only word about it had been an *Error submitting comment*
  notification, which many phones never show.
- **Everything else is left alone.** An answer that already reads correctly, or that names a
  real error, passes through exactly as it was.

## Limits

- **It happens about half the time, unpredictably.** Reddit chooses which shape to answer in,
  so without this patch the problem comes and goes from one comment to the next.
