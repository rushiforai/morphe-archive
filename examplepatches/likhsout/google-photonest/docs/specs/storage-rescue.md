# Storage Rescue

> Quota reclaim planning and verified space audit (v1 read-only dry-run planner ships in **v1.1.0**; active Storage Saver re-encode and verified delete execution planned for **v1.2+**). Default: OFF.

## Problem

Two different storages get confused, and both hurt:

1. **Cloud quota.** Google's "Storage Saver" compression only applies to *new* uploads. There is no supported way to take an existing Original-quality library and downgrade it to Storage Saver in bulk. A user at 95% of 200 GB has to delete things or buy a plan; re-uploading by hand is impossible at library scale.
2. **Device space.** "Free up space" removes local copies once Google considers them backed up. If the backup actually failed, or the user is on the spoofed pipeline and something regressed, the deletion is irreversible in practice. Nothing in the stock app checks that the cloud copy exists and is complete before deleting.

No existing MGP feature touches either problem. The embedded toolkit can move items to trash (`XwAOJf`) and fetch download URLs (`pLFTfd`), but there is no ladder, no verification, and no safety policy.

## User stories

1. As a user 5 GB from my quota limit, I want to re-encode my largest 2,000 originals to Storage Saver and keep their capture dates, so I stop paying for a bigger plan without losing the timeline.
2. As a cautious user, I want a dry run that tells me exactly how much quota each step would reclaim and what metadata would change, before a single byte is re-uploaded.
3. As a user with 40 GB of photos on a 64 GB phone, I want to free device space only where the cloud copy is checksum-verified, and keep the last 30 days local.
4. As a user whose albums and shared links matter, I want to be warned that re-uploading a photo breaks its album membership and share URL, and to have those relationships re-applied where possible.
5. As a user who tried a similar tool and got duplicate-looking entries, I want verification that the replacement actually replaced the original instead of leaving both.

## UX inside Morphe Settings

New section header **Storage Rescue**, inserted after **Backup Health**. Reuses the same M3 card/row helpers as the rest of `MorpheSettingsScreen`.

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Storage Rescue** | Turns on the reclaim tools. Nothing runs until you start a job. | OFF |
| 2 | switch | **Always dry run first** | Every job shows its plan and waits for approval | ON (locked ON while master is OFF) |
| 3 | action | **Reclaim cloud quota** | Re-encode originals to Storage Saver, EXIF intact | — |
| 4 | action | **Free up device space** | Delete local copies only after the cloud copy is verified | — |
| 5 | action | **Keep recent originals** | How many days stay local (7 / 30 / 90 / forever) | 30 days |
| 6 | action | **Quality ladder** | Target quality + what to skip (RAW, HEIC, Live, video) | Storage Saver |
| 7 | switch | **Re-apply album membership** | Puts re-encoded items back into their albums | OFF |

Job screen (shared by rows 3 and 4) has four states: **Plan** (counts, bytes, estimated quota saved, estimated local bytes), **Running** (progress, current item, thermal state via `ThermalGovernor`), **Report** (per-item outcome), **Undo window** for 7 days using trash restore (`XwAOJf` action `3`).

Copy rule: the estimate is always labelled `estimated` until the post-job quota re-read; only then may the UI print `reclaimed`.

## Data sources & implementation approach

Verified surfaces:

- Toolkit userscript `assets/toolkit/google_photos_toolkit.user.js`: `getDownloadUrl` (`pLFTfd`), `getDownloadToken` (`yCLA7`), `checkDownloadToken`, `getBatchMediaInfo`, `getItemInfo` / `getItemInfoExt` (metadata incl. capture time, filename, size), `moveItemsToTrash` (`XwAOJf`), `restoreFromTrash` (`XwAOJf`), `setItemsTimestamp`, `getStorageQuota` (`EzwWhf`), `getAlbumPage` (`snAcKc`), `addItemsToAlbum` (`E1Cajb`), `getRemoteMatchesByHash` (`swbisb`).
- `extensions/.../patches/toolkit/StorageScanner.java` — `FilterCriteria` (`fileNameRegex`, `descriptionRegex`, `minWidth`, date type/ranges, `imageHeight` hashing), `SourceType`, `SpaceFilter`. This is the targeting layer; no new filter syntax is invented.
- `extensions/.../patches/toolkit/DedupBreaker.java` — tags written bits (JPEG/ISO-BMFF) so a re-encoded upload is not collapsed back into the metered original by server-side dedup.
- `extensions/.../patches/toolkit/similarity/` — on-device perceptual comparison used to confirm "this cloud item is the same picture as the local one".
- `extensions/.../requests/MediaExport.java`, `ExportSafety.java`, `AllFilesPermission.java`, `TrustedGoogleMedia.java` — existing safe local staging and permission handling.
- `extensions/.../patches/toolkit/ThermalGovernor.java` — concurrency and pacing; must gate every bulk loop.
- `extensions/.../patches/backup/PhotosBackupHelper.java` + `DeviceSpoofHelper.java` — the re-upload must go through the same 0-byte pipeline, otherwise the ladder saves nothing.

Approach:

1. **Targeting.** User picks scope (library / album / folder / date range / "largest first"), expressed as `StorageScanner.FilterCriteria`. No new query language.
2. **Plan.** For each candidate: fetch metadata, compute current bytes, estimate Storage Saver bytes from a documented per-format ratio table (in-repo constant, not a model), sum. Show conflicts: items in shared albums, items with share links, RAW/HEIC/Live, videos in unsupported containers.
3. **Ladder.** Per item: download original to app cache (`getDownloadUrl` + token check) → re-encode (JPEG/HEIC quality target, video bitrate cap) → write EXIF/XMP back (capture time, GPS, orientation, description) → tag with `DedupBreaker` → upload through the spoofed pipeline → wait for confirmed cloud key → **only then** trash the metered original.
4. **Verify before delete (device space).** Cloud copy is accepted only when (a) the upload reports a remote key, (b) `getRemoteMatchesByHash` returns that item for the local hash, and (c) the app's own media loader resolves the item as backed up. Any failed condition keeps the local file and records `kept local — verification failed`.
5. **Keep-last-N-days.** A hard floor applied to every deletion path, evaluated on capture time, not file mtime.
6. **Rollback.** All trash operations are recorded with keys so the 7-day undo reuses `restoreFromTrash`. Album membership, when enabled, is re-applied from the pre-job snapshot via `addItemsToAlbum`.

Fingerprint risk: **High**. This feature downloads, re-encodes, re-uploads and deletes at library scale; it depends on the quota/download/trash RPC surface plus the app's upload pipeline and album bindings. Any obfuscation drift can either fail loudly (acceptable) or mis-target an item (not acceptable) — hence the verification gates and the dry run default.

## Edge cases

- HEIC/HEIF with depth or HDR gain maps; Motion Photos (image + embedded video); Live Photos pairs; RAW (DNG) — skip list by default, never silently transcoded.
- Videos: HDR10/HLG, 10-bit, variable frame rate, and items already at or below the target bitrate (no-op, must not be re-encoded).
- Items that are *already* Storage Saver — detected from metadata, excluded, reported as `no-op`.
- Re-upload losing album membership, share links, comments, favourites, archive state — surfaced in the plan; only album membership is restored automatically.
- Server-side dedup collapsing the new upload into the old metered item, so quota never drops — this is exactly what `DedupBreaker` exists for; the report must show `reclaimed: 0` honestly rather than claiming success.
- Network loss mid-download; token expiry between `getDownloadToken` and `checkDownloadToken`; partial cache file (never uploaded, `MediaExport.publish` writes atomically).
- Quota estimate wildly wrong for exotic formats — always labelled `estimated`.
- Device thermally throttled, on battery, or in Doze; job pauses and resumes, never fast-forwards.
- Shared-album items the user does not own: cannot trash, cannot re-upload — excluded.
- Trash retention: an undo attempted after 30+ days fails; the UI must say so before the user taps undo.
- Two jobs started concurrently — single-job lock per account.

## Risks

- **Irreversible loss** if a delete happens before a verified cloud copy exists. Mitigation: three-condition verification, trash (not permanent delete) only, 7-day undo, keep-last-N-days floor, dry-run default.
- Quota not actually reclaimed because Google deduplicates or keeps the original bytes for shared items — communicated up front, measured after.
- Quality regression users did not intend (an "original" family photo now compressed). Mitigation: per-scope preview of one sample item before the batch starts.
- Battery drain and thermal throttling on large ladders. Mitigation: `ThermalGovernor`, foreground notification, resumable batches.
- Album/share breakage is partially unfixable server-side — must be stated in the plan, not discovered afterwards.
- Rate limiting or temporary account restriction from bulk download/upload/deletion.
- Silent metadata corruption (timezone shift, GPS stripped) — covered by an EXIF round-trip check before upload and by refusing to upload when the round-trip fails.

## Acceptance criteria

- With **Storage Rescue** OFF, no download, re-encode, upload or trash call originates from this feature (asserted by an instrumentation test that fails on any such call).
- A dry run over a 100-item fixture produces a plan whose item count equals the number of candidates matching the selected `FilterCriteria`, and prints `estimated`, never `reclaimed`.
- Running the ladder on a fixture set: each successfully processed item results in exactly one new cloud item, one trashed original, unchanged capture time (to the second), preserved GPS and orientation, and preserved filename stem.
- No local file is deleted unless all three verification conditions held; a forced failure of any one condition keeps the file and records `kept local — verification failed`.
- **Keep recent originals: 30 days** prevents deletion of any item captured within 30 days, verified across a timezone boundary.
- `DedupBreaker` tagging is applied to every re-encoded upload; a fixture that would otherwise be deduplicated back reports the real reclaimed bytes (including zero).
- RAW, HEIC, Live, Motion and video items listed in the skip set are never transcoded — asserted per-format.
- Album re-application ON restores every item in the pre-job snapshot to its original album; OFF leaves albums untouched and the plan warned about it.
- Undo within 7 days restores every trashed item via `XwAOJf`; undo after the trash window fails with an explicit message, not a generic error.
- A job interrupted at 60% resumes at 60% (no restart from zero) and never leaves a partial file in the export directory.

## Milestone

- **v1.1.0** — targeting via `StorageScanner.FilterCriteria`, plan/dry-run, quota estimate, skip-list, report screen. No destructive operations.
- **v1.2.0** — quality ladder for JPEG/PNG first, EXIF round-trip, `DedupBreaker` tagging, verified re-upload, trash + undo.
- **v1.3.0** — device-space freeing with three-condition verification and keep-last-N-days.
- **v1.4.0** — video ladder, HEIC/Live handling, album re-application.
- **v2.x** — expose "reclaimed" events to Automation and to the Backup Health ledger history.
