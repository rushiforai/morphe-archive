---
patch: Play a YouTube video where Sync's player cannot
---

Plays YouTube videos inside Sync again. Sync's own YouTube player relies on a service Google
took out of the YouTube app, so it no longer starts; YouTube's embedded player is put in its
place.

## What it changes

- **The video plays where it was meant to.** In the sheet a link opens in, the video was
  silently missing; in the full screen player, Sync offered to get or update the YouTube app,
  which could not help, and then sent the link to a browser. Both now show YouTube's embedded
  player in the same space.
- **Needs no YouTube app, no API key, and no service.**
- **Only used once Sync's own player has given up.** Anyone whose YouTube app still answers
  keeps the player they had.
- **Your choice to open YouTube in the app is kept.** Sync used to turn its YouTube link
  handling off for good after the failure; that part is left out.
