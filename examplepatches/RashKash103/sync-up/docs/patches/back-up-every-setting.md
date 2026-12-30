---
patch: Back up every setting
---

Writes every setting into a backup, including the ones left at their default, so restoring it
puts back exactly what was backed up.

## What it changes

- **Nothing left behind on a restore.** Sync's backup held only the settings you had changed,
  and a restore adds what the file holds to what is already there. Restoring into a copy set up
  differently left part of that setup in place, with nothing to say which part.
- **Untouched settings are written at their defaults**, read out of Sync's own code when the app
  is patched, so restoring sets them back as well.
- **Every backup takes it**: *Backup now* and
  [Back up settings automatically](#back-up-settings-automatically) alike.
- **Older backups restore as they always have.** Restoring is unchanged, so a backup written
  before this, or by Sync on its own, still adds what it holds and leaves the rest.

## Limits

- **A few settings are left out on purpose.** The base font size and tablet mode default
  differently on a phone and a tablet, so they travel only once you have set them.
- **Hints are not written**, such as whether something has been shown yet.
- **What Sync keeps out stays out**: your account name, the token you are signed in with, and
  the rest.
