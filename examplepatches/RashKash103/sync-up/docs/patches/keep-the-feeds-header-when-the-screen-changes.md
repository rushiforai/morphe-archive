---
patch: Keep the feed's header when the screen changes
---
Keeps a feed's header collapsed when the screen is rebuilt, as on a fold or a rotation, instead
of it coming back open.

## What it changes

- **A collapsed header stays collapsed.** Sync saves whether the header was collapsed and tries
  to put it back when the screen is rebuilt, but too early, before the rebuilt header is ready
  to take it. The restore failed every time and the header came back open. It is now restored
  once the header has been laid out.
- **Sync's own bug.** It happens on a build carrying nothing but [Spoof client](#spoof-client).
