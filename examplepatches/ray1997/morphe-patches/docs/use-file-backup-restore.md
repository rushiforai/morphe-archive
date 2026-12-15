# Use file-based Backup / Restore — Ricoh Smart Device Connector

Target: `com.ricoh.smartdeviceconnector` 3.17.0.

The Settings screen has two backup features:

- **Backup / Restore** (`menu_setting_backup_restore`), which the app implements itself: it writes
  a settings file on the phone. This is `BackupRestoreActivity`.
- **Backup Settings / Restore Settings** on the RICOH Smart Integration page, which push settings
  to and pull them from the RSI cloud: `RSIBackUpActivity` and `RSIRestoreActivity`.

The two cloud entries are reached through one table: the `fd4$a` map built in the RSI page's
constructor maps the `RSI_BACKUP` and `RSI_RESTORE` rows of that page to the two cloud
activities. Those `const-class` instructions are the only place in the whole app where the cloud
activities are ever launched.

The patch replaces both `const-class` targets with `BackupRestoreActivity`, so tapping either
Backup Settings or Restore Settings opens the app's own file-based backup screen instead. The
target activity reads no intent extras, and the same launch pattern already exists unpatched
(`id4$a` maps another row straight to `BackupRestoreActivity`), so no data is passed that the
screen would miss.

Pair this with [Hide RICOH Smart Integration](hide-smart-integration.md): the RSI page is hidden,
and these rows exist mainly for the Settings search and any already-pinned entry points.
