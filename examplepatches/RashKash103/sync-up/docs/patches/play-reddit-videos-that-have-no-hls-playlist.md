---
patch: Play Reddit videos that have no HLS playlist
---

Plays a Reddit video that Sync's viewer answers with *COULD NOT LOAD VIDEO*, because the one
file Sync asks Reddit for is missing while the video itself is there.

## What it changes

- **The video is asked for by the address Reddit always serves.** Sync asks for every Reddit
  video's HLS playlist, and for a small share of videos Reddit refuses that file while serving
  the DASH manifest beside it. The video is now built from the manifest, which Sync's own player
  already knows how to play.
- **It plays in the viewer, not only once downloaded.** Such a video always downloaded fine and
  played from the device, because the download reads the manifest.
- **Nothing new is asked of the player.** Every video goes through the same player as before.

## Limits

- **A video whose media Reddit has pulled still fails.** Those answer neither address, and
  nothing can play them. *[Say why media is missing](#say-why-media-is-missing)* says so in
  place of Sync's general error.
- **A missing playlist tends to come back on its own** within hours, so the same post may have
  played before or play later without this patch.
