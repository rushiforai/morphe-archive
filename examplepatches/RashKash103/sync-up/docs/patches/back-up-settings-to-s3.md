---
patch: Back up settings to S3
settings:
  - key: sync_up_s3_help
    where: Settings > Backup
  - key: sync_up_s3_endpoint
    where: Settings > Backup
  - key: sync_up_s3_region
    where: Settings > Backup
  - key: sync_up_s3_bucket
    where: Settings > Backup
  - key: sync_up_s3_folder
    where: Settings > Backup
  - key: sync_up_s3_path_style
    where: Settings > Backup
  - key: sync_up_s3_access_key
    where: Settings > Backup
  - key: sync_up_s3_secret_key
    where: Settings > Backup
  - key: sync_up_s3_passphrase
    where: Settings > Backup
  - key: sync_up_s3_test
    where: Settings > Backup
  - key: sync_up_s3_auto
    where: Settings > Backup
  - key: sync_up_s3_backup_now
    where: Settings > Backup
  - key: sync_up_s3_restore
    where: Settings > Backup
notes:
  sync_up_s3_help: Opens [the S3 guide](docs/help/s3-backups.md) inside Sync.
  sync_up_s3_region: >-
    Garage refuses any region but its own `s3_region`, which is `garage` in Garage's own example.
  sync_up_s3_access_key: Says only *Set* once saved, and never travels in a backup.
  sync_up_s3_secret_key: Says only *Set* once saved, and never travels in a backup.
  sync_up_s3_passphrase: >-
    Each backup is encrypted on the phone with AES-256-GCM before it is sent. A backup cannot be
    restored without its passphrase. Says only *Set* once saved.
  sync_up_s3_auto: >-
    Needs [Back up settings automatically](#back-up-settings-automatically) turned on. A backup
    can go to the bucket as well as, or instead of, the folder.
  sync_up_s3_restore: >-
    Merges the way Sync's own restore does and ends on Sync's *Settings restored*.
capture:
  s3-storage:
    open: "sync-settings://17-sync_up_s3_help"
    wait: 5
screens:
  sync_up_s3_help:
    - {shot: s3-storage.webp, caption: "S3 storage, on Sync's Backup screen"}
---

Sends your settings backup to a bucket in S3-compatible storage, such as Amazon S3, Cloudflare
R2, Backblaze B2, or a [Garage](https://garagehq.deuxfleurs.fr) server you run, and restores from
there, on this phone or another. Does nothing until it is set up.

## What it changes

- **Sync's own backup, in a bucket.** What is sent is exactly the file Sync's *Backup now*
  writes, so one taken out of the bucket by hand also restores through Sync's own *Restore from
  backup*, unless it was encrypted.
- **Step by step setup.** [The S3 guide](docs/help/s3-backups.md) covers each provider, and the
  same guide opens inside Sync.
- **Encryption on the phone.** With a passphrase set, the storage only ever holds backups that
  nobody can read without it.
- **Keys kept out of backups.** Anything typed in the app is kept in a file of the bundle's own,
  which Sync's Backup never writes out.
- **Old ones cleared away.** *How many to keep* from
  [Back up settings automatically](#back-up-settings-automatically) applies to the bucket too,
  and only ever takes away your own account's oldest.
- **Each account in its own folder** in the bucket.

### Setting it up while patching

For whoever patches the app for a group, every connection setting is also a patch option.

- **Given values are used** until somebody types something else in the app. The sensitive ones
  are only ever described as *Set while patching*, and can be replaced but never read back.
- **Lock the S3 settings** stops any of them being changed in the app. It takes effect only
  where an endpoint, a bucket, and both keys were given.
- **Restore only your own account's backups** offers each account only the backups it made.
  Everyone shares one key, so this keeps accounts apart in the app, not in the bucket.

<!-- settings -->

## Limits

- **Only Garage has been tested.** The guide says so beside every other provider.
- **Anything given while patching is written into the APK**, where anyone with the file can
  read it, and into the options file used to patch it. Use a key that can reach only this one
  bucket, and do not share the APK.
- **A lost passphrase is a lost backup.** An encrypted backup cannot be restored without it.
