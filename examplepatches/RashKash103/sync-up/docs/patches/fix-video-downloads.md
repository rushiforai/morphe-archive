---
patch: Fix video downloads
---

Fixes downloading a Reddit video, which saved only its sound.

## What it changes

- **The picture is saved too.** A bug in how Sync read a video's list of streams left the video
  track out of a download, so the saved file held only the audio.
