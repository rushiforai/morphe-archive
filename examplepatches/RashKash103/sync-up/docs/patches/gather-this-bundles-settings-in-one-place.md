---
patch: Gather this bundle's settings in one place
capture:
  sync-up-page:
    open: "sync-settings://8000-sync_up_style"
    wait: 5
pictures:
  - {shot: sync-up-page.webp, caption: "The Sync Up page, at the top of Sync's settings"}
---

Adds a *Sync Up* screen at the top of Settings, holding a copy of every row these patches add.

## What it changes

- **One place for every patch's settings.** The screen is grouped the way the patches are, so
  you can see what was added and turn something off without hunting for it.
- **Nothing moves.** Each row also stays where you'd look for it, such as the floating button's
  settings beside the button's other settings. Both copies change the same setting, so they
  can't disagree.

## Limits

- **It isn't a list of every patch.** A patch that adds no settings has nothing to show here.
- Backups are unaffected: a row shown twice is still one setting.
