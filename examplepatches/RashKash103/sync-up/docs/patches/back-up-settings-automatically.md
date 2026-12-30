---
patch: Back up settings automatically
settings:
  - key: sync_up_backup_auto
    where: Settings > Backup
  - key: sync_up_backup_every
    where: Settings > Backup
  - key: sync_up_backup_keep
    where: Settings > Backup
notes:
  sync_up_backup_every: >-
    A backup is written when Sync is next opened after that long, and each account is counted
    separately.
  sync_up_backup_keep: >-
    Only files named exactly as Sync names a backup are counted, and the oldest go first.
capture:
  backup-automatically:
    open: "sync-settings://17-sync_up_backup_auto"
    wait: 5
    settings: {sync_up_backup_auto: true}
screens:
  sync_up_backup_auto:
    - {shot: backup-automatically.webp, caption: "Back up automatically, on Sync's Backup screen"}
---

Presses Sync's own *Backup now* for you on a schedule, writing the same file into the folder
you chose. Off until you turn it on.

## What it changes

- **Sync's own backup, on a schedule.** The same folder, the same `sync_backup_<date>.txt` name,
  and the same JSON. Each one is listed beside the ones you made by hand and restores the same
  way.
- **The same things are kept out** as from Sync's own backup: your account name, your purchase
  token, cached subreddit icons, and the device's last known position.
- **Off the phone if you like.** Pick a folder your cloud app keeps in step (Drive, OneDrive,
  Dropbox, Nextcloud, or anything with a document provider) and the backups leave the device
  with it, with nothing to sign into here.
- **No catching up.** A phone left alone for a fortnight writes one backup the next time it is
  used, not a fortnight's worth.
- **Nothing is deleted unless you ask.** *How many to keep* keeps them all until you name a
  number.

<!-- settings -->

## Limits

- **It needs somewhere to write**: the folder chosen on Sync's own Backup screen, or a bucket
  set up with [Back up settings to S3](#back-up-settings-to-s3). With neither, nothing is
  written.
- **It runs when Sync is opened**, not in the background.
