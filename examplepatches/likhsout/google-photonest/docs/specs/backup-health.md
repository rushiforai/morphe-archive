# Backup Health

> Morphe Settings section for backup observability and repair. Default: OFF.
>
> Shipping split: **v1.0.0** ships the observability half (**Backup Health** toggle, classified error console from the existing `MORPHE_BACKUP` log path, plus the read-only **Pipeline & Storage Ledger** self-check). Item-level retry, upload schedule gate, and queue priority require hooks into the per-item upload pipeline and land in **v1.x** (note: Full-Speed Background Network ships its own independent time-window transfer scheduler in `v1.0.0`).

## Problem

Backup in Google Photos fails silently and ambiguously. An item either uploads, or sits in "Waiting to back up" forever, or throws one generic message ("Can't back up right now") with no item-level reason. The user cannot tell whether the cause is:

- the spoofed backup identity not being applied (`DeviceSpoofHelper` profile mismatch, `ensureStoragePolicy` not yet run),
- the GmsCore account binding dropping (`PhotosBackupHelper.resolveBackupAccount` returning -1),
- a quota debit occurring despite the Pixel pipeline,
- storage/permission/doze conditions on the device,
- or a server-side rejection.

Morphe Google Photos already logs upload state under the `MORPHE_BACKUP` tag (`PhotosBackupHelper.logBackup` / `logBackupError`), but that log is only visible in the Diagnostics viewer. There is no user-facing list of what failed, no retry affordance, no proof that quota used is actually zero, and no control over when or in what order uploads run.

## User stories

1. As a user with 3,000 items stuck at "Waiting to back up", I want a list of exactly which items failed and a one-tap retry, so I stop guessing and stop re-installing the app.
2. As a user on a metered connection, I want backup to run only on Wi-Fi and while charging inside a chosen time window, so uploads never eat mobile data or battery overnight.
3. As a suspicious user, I want to see a verified ledger that reads "0 bytes used" and where that number came from, so I can confirm the Pixel pipeline is working and I am not being quietly debited.
4. As a user with a mixed library, I want to prioritise the queue (newest first, or everything except screenshots first), so what I care about is backed up before a 200 GB video dump finishes.
5. As a user whose profile got reset after an app update, I want the ledger to tell me "backup identity not applied — reapply profile" instead of silently degrading to metered uploads.

## UX inside Morphe Settings

New section header **Backup Health**, inserted after the existing **Backup & Storage** card in `MorpheSettingsScreen.createRootView`. Same building blocks already in use: `createSectionHeader`, `createCardContainer`, `createPreferenceItem`, `createSwitchPreferenceItem`, `createMiniChip` for the status strip.

Status strip (read-only, always visible, no toggle): `Backup: <profile chip>` · `Quota: 0 B — verified` · `Failed: N` · `Last run: <time>`.

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Backup Health** | Turns on the tools in this section. Stock Photos is unchanged while this is off. | OFF |
| 2 | action | **Failed backups** | `N items failed · tap to review and retry` | — |
| 3 | — | *(removed)* | Automatic retry ships with item-level pipeline hooks in v1.x; a toggle with no consumer was cut on purpose. | — |
| 4 | switch | **Quota ledger** | Shows verified bytes used by this device | OFF |
| 5 | action | **Backup schedule** | Wi-Fi only, charging only, time window | OFF |
| 6 | action | **Queue priority** | Newest first / oldest first / skip screenshots | OFF (equal priority) |

Failed-backups screen: one scrollable list grouped by failure class (`Identity`, `Account`, `Quota`, `Storage permission`, `Network`, `Server`), each row showing thumbnail, filename, size, folder, capture date, failure class and last attempt time. Top action: **Retry all**. Per-row action: **Retry**, **Skip**, **Open in Photos**.

Quota ledger screen: three numbers — `Verified bytes used` (from the toolkit quota RPC), `Items backed up by this device`, `Metered uploads detected: 0`. Below: a one-line provenance footnote ("Source: Google Photos quota endpoint, read-only") and a **Re-check** button. No toggle may turn off the provenance line.

Schedule and priority are `showXDialog(...)`-style M3 dialogs, matching `showBackupProfileDialog`, not new settings screens.

## Data sources & implementation approach

Existing surfaces to reuse (verified in-tree):

- `extensions/.../patches/DeviceSpoofHelper.java` — `PREF_KEY_PROFILE` (`morphe_backup_profile`), profiles `auto` / `pixel-xl` / `pixel-5` / `original`, `getEffectiveProfile()`, `ensureStoragePolicy()`, `isStorageSaver()`.
- `extensions/.../patches/backup/PhotosBackupHelper.java` — `BACKUP_TAG = "MORPHE_BACKUP"`, `logBackup`, `logBackupError`, `sanitizeLudh`, `sanitizeGmsBackupSettings`, `resolveBackupAccount`, `onAutoBackupSettingsActivityAttachBinder`.
- `extensions/.../settings/preference/LogBufferManager.java` — ring buffer already feeding the Diagnostics viewer; reuse as the failure-event sink.
- `extensions/.../patches/toolkit/ToolkitBindings.java` — `getTaskRunnerClass` / `getTaskRunnerSyncMethod`, `getActionFlusherClass`, `getCoreMediaLoaderClass` / `getFeaturesRequestClass` for read-only media queries.
- Embedded toolkit `assets/toolkit/google_photos_toolkit.user.js` — `getStorageQuota()` (RPC `EzwWhf`), `getItemsByTakenDate()` (`lcxiM`, source code `1` library / `2` archive), `getBatchMediaInfo()`.
- `patches/.../googlephotos/misc/backup/DCIMAndBackupControlPatch.kt` for the folder/bucket graph the retry path must respect.

Approach:

1. **Failure capture (read path, no writes).** Hook the same backup-status emit points already used by `PhotosBackupHelper`, record a structured event `{mediaKey, folder, sizeBytes, captureTime, failureClass, attemptCount}` into a new app-private store `morphe_backup_health.db` (new file, SQLite, additive schema only). Nothing leaves the device.
2. **Retry (write path).** Re-enqueue through the bound `TaskRunner`/`ActionFlusher` pair rather than calling any network endpoint directly, so the app's own scheduler, backoff and Doze handling stay in charge. Hard cap 2 automatic attempts, then require a manual tap.
3. **Quota ledger.** Read-only call to the toolkit quota RPC over the existing authenticated WebView session (`NativeToolkitDialog` host), refresh at most once per 6 hours or on manual **Re-check**. Cross-check against recorded upload bytes; a non-zero delta raises `Metered uploads detected` and a plain-language suggestion to reapply the profile.
4. **Schedule.** Wrap the enqueue decision: `shouldRunNow()` consults connectivity, charging state, and the chosen window. Implemented as a policy gate, not a new upload engine.
5. **Queue priority.** Order the retry/pending set before flushing; do not reorder the app's own persistent queue, only the batch this feature submits.

Fingerprint risk: **Medium**. Read paths ride on already-anchored classes; the retry path depends on `TaskRunner` / `ActionWrapper` / flusher bindings resolved by `ToolkitBindingsPatch` at patch time, and those are the symbols most likely to drift between Google Photos releases. `scripts/ToolkitAligner.java` + `scripts/verify-bindings.sh` must be re-run per APK target.

## Edge cases

- Profile switched while a retry batch is in flight — batch is aborted and re-queued under the new profile; ledger marks the run "invalidated by profile change".
- `original` profile selected: quota legitimately non-zero, so the ledger must say `metered by profile choice`, not `fault`.
- Multiple signed-in accounts: failure records are keyed by account id from `resolveBackupAccount`; retry never crosses accounts.
- Items only on removable storage, or already deleted locally — retry is refused with `source missing` instead of looping.
- Locked Folder items are not enumerable; the failed list silently excludes them and the count line says `+ locked folder (not inspectable)`.
- Partner-shared and cloud-only items have no local file — excluded from retry, still listed as `cloud-side`.
- Video Boost / Night Sight video pending server processing — classified `Server`, retry suppressed until the boost completes.
- App process killed mid-flush; Doze; battery saver; data-saver mode.
- Clock skew on `captureTime`; timezone changes after travel.

## Risks

- Retry storms triggering server-side rate limiting or a temporary backup block — mitigated by the 2-attempt cap, jittered backoff, and `ThermalGovernor` pacing.
- Ledger misreport creating false confidence ("0 bytes" while Google One reports usage) — mitigated by always showing provenance and the delta check.
- Re-enqueuing an item that is actually uploading already, producing duplicate uploads — mitigated by treating the app's own in-flight set as authoritative and never submitting a key that is present there.
- Battery and thermal cost of large retry batches — capped batch size, foreground notice.
- Fingerprint drift after a Google Photos update silently disabling retry — mitigated by a `Disabled: bindings unresolved` state instead of a silent OFF, plus a Diagnostics entry.
- No personal data (account email, media content) may be written into logs or the health DB; account id only.

## Acceptance criteria

- With **Backup Health** OFF, a stock install and a patched install produce identical backup behaviour; no new DB file is created and no hook executes a write.
- Turning the master switch ON and tapping **Failed backups** lists every item currently failing, grouped by the six failure classes, with counts matching the status strip.
- **Retry all** on a 50-item failed set results in exactly 50 enqueued tasks and at most 2 automatic attempts per item; a third failure marks the row `needs manual review`.
- Retry is refused (and visibly refused) for items whose local source file is missing, with no repeated attempts.
- The quota ledger's `Verified bytes used` matches the value returned by RPC `EzwWhf` at the moment of **Re-check**, and a forced metered upload flips `Metered uploads detected` to a non-zero count within one refresh.
- Schedule ON + Wi-Fi-only + charging-only: with mobile data only, no upload is submitted for the duration of the test window.
- Queue priority `skip screenshots` places every screenshot item after all non-screenshot items in the submitted batch.
- Profile change during a batch aborts and re-queues with an `invalidated by profile change` record visible in the failed list.
- Health DB contains no media bytes and no account identifiers beyond a numeric account id (asserted by a unit test over the schema plus a row-level string scan).
- With bindings unresolved, the section renders a `Disabled — bindings unresolved` state and a Diagnostics entry, and never throws.

## Milestone

- **v1.0.0 (shipped)** — Backup Health master toggle (OFF by default), classified error console over the `MORPHE_BACKUP` log path, category summary + copy-all, and the on-device **Pipeline & Storage Ledger** (spoof/GmsCore/Toolkit bindings/Doze self-check + read-only Photos SQLite item counts).
- **Google Photonest (shipped; list run on one real phone, retry uploads not confirmed on a device)** — **Not backed up** list: read-only scan of the active account database for local items with no cloud copy, reason derived from the database (camera item waiting, in the Photos queue, device folder, video skipped by Upload photos only, source file missing), bulk retry of camera/queued items and single-item retry through the Toolkit `ManualBackupScheduler`, 2 bulk attempts per item per app session, copyable report. Differences from the plan above: no `morphe_backup_health.db` (attempt counts are in memory only), no server failure class per item, no thumbnails.
- **v1.x (planned)** — persistent failure history, queue priority, backup schedule, per-row **Open in Photos** deep link, and 30-day ledger history.
- **v2.x (planned)** — retry failures become a trigger source for Automation rules.
