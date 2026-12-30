---
patch: Fix the video position bar falling behind
---

Keeps the position bar under a video moving with the video, where it used to stop while the
clock counted on.

## What it changes

- **No more stalls.** The bar sat still while the video played, then jumped to catch up, and a
  touch anywhere brought it back sooner. On a two and a half minute video it stopped for up to
  two seconds at a time before, and not once after.
- **Moved straight to the position.** The viewer moved the bar with a short animation about
  thirty times a second, and each one cut off the last before it could draw. The position is now
  written straight to the bar, as Sync already did on Android 6 and below.
