---
patch: Unlock 90 or 120 Hz where Sync is held at 60
---
On phones that keep an app at 60 Hz unless it asks for more, Sync now asks for the screen's
highest refresh rate, so scrolling is as smooth as elsewhere on the phone.

## What it changes

- **Each window asks for the highest refresh rate** the screen offers at its current resolution.
  Sync never asked.

## Limits

- **Most recent phones need no help.** They already speed Sync up while it scrolls, and on those
  nothing changes: a Galaxy Fold on Android 17 showed 120 Hz with and without it.
- **The system still decides**, and lowers the rate for battery saver or heat as it would for
  any app.
