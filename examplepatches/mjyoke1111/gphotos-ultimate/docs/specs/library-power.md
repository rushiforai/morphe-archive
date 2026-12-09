# Library Power

> Smart Library Views, filename/Takeout capture-date drift preview, and Immich/PhotoPrism `manifest_version: 1` JSON exporter (v1 read-only audit & manifest exporter ships in **v1.1.0**; live date apply, visual cloud dedup, and custom saved searches planned for **v1.2+**). Default: OFF.

## Problem

Google Photos is a roach motel by design: organising is manual, duplicates accumulate invisibly across accounts and re-uploads, Takeout flattens capture dates, and there is no first-class way to leave with a usable library.

Concretely:

- **Organising.** Albums are manual and static. There is no saved query ("all screenshots over 20 MB from this year"), so recurring cleanup is repeated by hand every time.
- **Duplicates.** The same picture arrives twice via a re-upload, a WhatsApp round trip, or a second account. The stock app shows both, forever. Server-side detection exists (remote matching by hash) but no bulk user-facing review.
- **Dates.** Takeout JSON sidecars are ignored by the app; imported items appear with upload date instead of capture date, scrambling the timeline.
- **Leaving.** Takeout gives a flat archive with JSON sidecars and no album/people/description structure. Migrating to Immich or PhotoPrism requires a manifest nobody generates.

The embedded toolkit can already page the library, search, read albums, read item metadata, set timestamps and descriptions, and match by hash. What is missing is an index, a review UI, and a migration artifact.

## User stories

1. As a user with 60,000 items, I want to save a search like "screenshots larger than 20 MB" as a smart album that stays current, so I stop rebuilding the same filter every month.
2. As a user who imported the same library twice, I want a review screen that shows likely duplicates side by side with a keep recommendation, and a single bulk delete for the rejects.
3. As a user who restored a Takeout archive, I want my photos to show their real capture dates again, so the timeline stops looking like a single day.
4. As a user migrating to Immich, I want an export plus a manifest that already knows album, capture date, description and favourite state, so the import is one command instead of a weekend.
5. As a user with a shared account in the family, I want to know which "duplicates" are actually two different people's copies before I delete anything.

## UX inside Morphe Settings

New section header **Library Power**, inserted after the existing **Timeline & Photos View** card, because both concern how the library is organised and displayed.

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Library Power** | Turns on the library tools. Nothing is indexed until you ask. | OFF |
| 2 | action | **Smart albums & saved searches** | Saved filters that update themselves | — |
| 3 | action | **Find duplicates** | Visual matches, review before deleting | — |
| 4 | action | **Restore dates** | Fix capture dates from sidecar files or filenames | — |
| 5 | action | **Export library** | Download everything plus an import manifest | — |
| 6 | switch | **Index locally** | Keeps a local index so tools open instantly | OFF (jobs work without it, just slower) |
| 7 | action | **Index size & rebuild** | Shows bytes used, allows rebuild/clear | — |

Smart albums screen: list of saved searches (name, rule summary in plain language, item count, last refreshed), **New smart album** (source picker → filters → preview → save as album, or save as a dynamic view only). Filters are exactly the `StorageScanner.FilterCriteria` fields already implemented: file-name regex, description regex, size, resolution, duration, quality, space, date type and range.

Duplicates screen: groups sorted by reclaimable bytes, each group a row of thumbnails with `Keep` / `Remove` toggles, an explicit `Looks like: same photo / resized copy / burst / different photo` label with the confidence reason, and **Remove N** acting through trash. A banner states: `Removal goes to Trash and is reversible for 30 days`.

Restore-dates screen: count of candidates, source of truth selector (`sidecar JSON`, `filename pattern`, `EXIF already correct — skip`), a preview table, and **Apply**. Requires typing nothing; the confirm dialog states the number of items that will change.

Export screen: destination picker, scope, `Include manifest` (locked ON), format note, and progress with a resumable state.

## Data sources & implementation approach

Verified surfaces:

- Toolkit userscript: `search` / `getItemsByUploadedDate` (`EzkLib`), `getItemsByTakenDate` (`lcxiM`), `getAllSearchItems`, `getAlbums` (`Z5xsfc`), `getAlbumPage` (`snAcKc`), `createAlbum` (`OXvT9d`), `addItemsToAlbum` (`E1Cajb`), `getRemoteMatchesByHash` (`swbisb`), `getBatchMediaInfo` (`getBatchMediaInfoChunked`), `getItemInfo` / `getItemInfoExt`, `setItemsTimestamp`, `setItemDescription`, `moveItemsToTrash` (`XwAOJf`), `getTrashItems` (`zy0IHe`), `exportMetadata`.
- Date heuristics already shipped in the userscript: `parseDateFromFilename`, `tryParseFromSequence`, `tryParseTimeSequence`, `tryParseConcatenatedFormat`, `tryParseWithSeparateComponents`, `isValidDate`, `formatParsedDate`. The restorer must call these, not re-implement them.
- `extensions/.../patches/toolkit/StorageScanner.java` — `FilterCriteria`, `AlbumInfo`, paging; the smart-album rule model is this class, serialised.
- `extensions/.../patches/toolkit/similarity/` — perceptual hashing for visual grouping; `imageHeight` (default 16) already parameterised in `FilterCriteria`.
- `extensions/.../requests/MediaExport.java` + `ExportSafety.java` + `AllFilesPermission.java` — atomic writes and scoped-storage-safe export into `Pictures/Google Photos`, matching the pattern used by `LocalCreationDownloader`.
- `extensions/.../patches/toolkit/ThermalGovernor.java` — batch pacing.

Approach:

1. **Local index (opt-in).** New app-private SQLite store `morphe_library_index.db` (new file): `mediaKey, captureTime, uploadTime, sizeBytes, width, height, mime, durationMs, filename, description, bucket, albumKeys[], pHash`. Populated by paging RPCs; never uploaded, never leaves the device except inside a user-initiated export.
2. **Smart albums.** Rule = serialised `FilterCriteria` + source type + optional "materialise as real album". Dynamic mode re-evaluates on open and offers **Apply to album** which diffs against the real album and adds/removes only the delta.
3. **Duplicates.** Stage 1 candidate generation by server remote-match hash (`swbisb`) and by exact size+duration; stage 2 confirmation by on-device pHash distance from `similarity/`. Confidence label is derived from the distance thresholds, and the reason string names the evidence (`identical hash`, `same size, visually 98% match`, `same burst, different frames`). Bulk removal always goes through trash.
4. **Date restorer.** For each candidate, read the best available source in order: embedded EXIF → sidecar file discovered next to the item or inside an imported Takeout folder (matched by the userscript's filename heuristics) → filename pattern. Write via `setItemsTimestamp`; verify by re-reading metadata; record before/after for undo (undo is another `setItemsTimestamp` call).
5. **Exporter + manifest.** Walk the library (albums, favourites, archive, descriptions), download originals through `getDownloadUrl`, stream to disk with `MediaExport`, and write a manifest: `manifest.jsonl` (one record per item: relative path, mediaKey, capture time with offset, mime, size, width/height, duration, description, favourite, album list, archived flag) plus `albums.json`, `people.json` (only if names are available locally), and a `README-import.md` with copy-paste commands for Immich and PhotoPrism. Manifest schema is versioned (`"manifest_version": 1`).

Fingerprint risk: **Medium**. Reads dominate; writes are limited to album create/add, timestamps, descriptions, and trash. The risky anchors are the same batch-metadata and album builders already bound in `ToolkitBindings.java` (`getAddMediaToAlbumBuilderClass`, `getKeysCollectionClass`, `getCoreMediaLoaderClass`), which `scripts/ToolkitAligner.java` resolves per APK.

## Edge cases

- Duplicate "groups" that are genuinely different photos (similar sky, same event) — confidence must be able to say `different photo` and the bulk action must skip those.
- Same picture in two accounts, or in a shared album owned by someone else — cannot trash another owner's item; show `not yours`.
- Motion Photos (image + video), Live Photos, RAW+JPEG pairs — must not be split into "duplicates" of each other.
- Items with no filename, no EXIF, or a Takeout-truncated name (`IMG_1234-edited.jpg`); sidecars with truncated keys; multiple sidecars for one item (conflicting dates) — pick the earliest plausible date and flag `conflict`.
- Timezone: sidecar `photoTakenTime.timestamp` is UTC; the display timezone at import may differ from capture. Write UTC, display local, never shift silently.
- Very large libraries (100k+): paging, resumable index build, bounded memory, no full in-RAM materialisation.
- Albums over 10k items — paging on `snAcKc`, chunked add via `E1Cajb`.
- Export interrupted mid-item: atomic publish means the target directory never contains a truncated file.
- Locked Folder items are not enumerable and are excluded from every tool; the UI says so once.
- Archival state: archived items are part of the library and must be exported, but must not appear as "missing" in smart albums.

## Risks

- **Deleting a real photo as a "duplicate"** — the highest-severity risk. Mitigations: confidence reasons, trash-not-delete, 30-day reversal, per-group confirmation for low-confidence groups, and no "select all" across confidence bands.
- Index staleness producing wrong album diffs — mitigated by a cheap invalidation on library change plus an explicit `last indexed` timestamp.
- Wrong capture dates written over correct ones — mitigated by requiring explicit source selection, a preview, and reversible writes with a before/after record.
- Manifest schema drift breaking downstream importers — versioned schema, exported `README-import.md` pinned to the versions it was tested with.
- Privacy: a manifest plus exported library is a full copy of someone's life. Export writes only to a user-chosen destination, never to a cloud folder, never auto-shares, and refuses to start without `AllFilesPermission` being explicitly granted.
- Rate limiting during a 100k-item export; resumability and pacing via `ThermalGovernor`.
- Storage exhaustion mid-export — pre-flight free-space check against the computed total.

## Acceptance criteria

- With **Library Power** OFF, no index database is created and no library-wide RPC paging occurs (instrumented call count = 0).
- A saved search described by `FilterCriteria` returns the same item set as the equivalent manual filter in the embedded toolkit, over a fixed fixture library.
- Saving a smart album as a real album creates exactly one album via `OXvT9d` and adds only the delta on subsequent applies (no duplicate members).
- Duplicate finder on a fixture with 10 known pairs and 5 known near-misses reports 10 groups at `high` confidence and never marks the 5 near-misses as `high`; removing a high-confidence group trashes exactly the non-kept item.
- Every bulk removal is reversible from Trash for 30 days; the done screen states the reversal window.
- Date restorer over a Takeout fixture: every item with a valid sidecar receives the sidecar's UTC capture time (±1 s), items with only a filename date receive the parsed date, and items already correct are reported as `skipped, no change`.
- Undo after date restore returns every item to its exact prior timestamp.
- Export of a 1,000-item fixture produces 1,000 media files and 1,000 manifest records, all manifest paths resolve on disk, and the manifest validates against the documented v1 schema.
- Killing the exporter mid-item leaves no partial file in the destination and a resumed run completes without duplicating already-exported files.
- Locked Folder items appear in no list, count, or manifest, and the UI states the exclusion once.

## Milestone

- **v1.2.0** — local index, saved searches and dynamic smart albums, album materialisation with delta apply.
- **v1.3.0** — duplicate finder: server candidate stage, on-device confirmation, confidence labels, trash-based removal with reversal.
- **v1.4.0** — date restorer for sidecars and filenames, with preview, undo, and conflict reporting.
- **v1.5.0** — full-library exporter, versioned manifest, Immich/PhotoPrism import instructions.
- **v2.x** — smart albums become an Automation action target ("new media matching rule → add to smart album").
- **v3.x** — companion API exposes index and manifest generation to a desktop peer.
