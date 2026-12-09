# Automation

> IF-THIS-THEN rules over new media, evaluated on device, with dry run and per-rule limits. Ships in v2.x. Default: OFF.

## Problem

Google Photos has no rules engine. Every recurring chore is manual:

- screenshots and WhatsApp downloads bloat the timeline until the user bulk-archives them,
- 4K video clips silently eat quota,
- every new item from a work folder needs to land in the same album,
- burst leftovers need filtering by size and resolution,
- and none of it can be said once and forgotten.

The embedded toolkit can already search, filter, archive (`w7TP3c`), favourite (`Ftfh0`), add to albums (`E1Cajb`), trash (`XwAOJf`) and tag in one batch — but only when a human opens the dialog and clicks. MGP watches media only for backup and timeline filtering; it never reacts to a *new* item with an organised action.

Automation is also the only feature in this bundle that can silently damage a library at machine speed, which is why it ships last, behind a master switch, a dry-run mode, per-rule rate limits, and a full audit trail.

## User stories

1. As a user who takes 200 screenshots a month, I want "screenshots over 20 MB → archive and notify me", so my timeline stays about photography.
2. As a user with a shared family album, I want "any new photo from the Camera folder → add to 'Family 2026'", so I stop adding items by hand every weekend.
3. As a user on a quota-limited account, I want "new video over 500 MB → notify me with a one-tap compress option", so nothing huge is uploaded before I decide.
4. As a cautious user, I want to test a rule against my existing library in dry run and see exactly what it would have done, before enabling it for new media.
5. As a user whose rule misfired, I want a per-run log with the items touched and an undo that restores archive/favourite/album state, so a bad rule costs minutes, not a library.

## UX inside Morphe Settings

New section header **Automation**, inserted after **Library Power** (rules reuse the library's filter model and action vocabulary).

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Automation** | Master switch. No rule runs while this is off. | OFF |
| 2 | switch | **Dry run only** | Rules log what they would do, and do nothing | ON while master is OFF; stays ON until the user turns it off explicitly |
| 3 | action | **Rules** | `N rules · M enabled` | — |
| 4 | action | **Run history** | What ran, on what, with undo | — |
| 5 | action | **Safety limits** | Max actions per hour, per day, pause on error storm | safe defaults (20/hour, 200/day) |
| 6 | switch | **Notify on run** | One notification per run, grouped | ON |

Rules screen: list of rules with a plain-language summary line (`When a new screenshot is larger than 20 MB → archive it and notify`), an enable toggle per rule, drag order (first match wins), and **New rule**.

Rule editor is a three-step sheet, matching the toolkit's existing Source → Filter → Action mental model:

1. **When** — new media in: any folder / chosen device folders (from `PhotosTimelineFilter.getDeviceFolders`) / Camera / Screenshots / Downloads; media type image/video; optional conditions: size above/below, filename pattern, description pattern, resolution, duration.
2. **Then** — archive, unarchive, favourite, add to album (existing or new name), move to trash *(requires an extra confirmation and is capped separately)*, export a local copy to `Pictures/Google Photos`, notify only, or set Backup Health queue priority.
3. **Limits** — max items per run, cooldown between runs, and `stop rule if more than N items match` (default 50) as a misfire brake.

Rule editor always ends with **Test on existing library** (dry run over the last 30 days, shows match count and a sample) and **Save**. A rule cannot be enabled until it has been tested at least once; the list shows `untested` until then.

Run history: one row per run — rule name, timestamp, matched, acted, skipped, errors, and **Undo this run** (restores archive/favourite/album membership where the action is reversible; trash actions show the 30-day reversal note instead).

## Data sources & implementation approach

Verified surfaces:

- Toolkit userscript actions already implemented: `sendToArchive` (`w7TP3c`), `unArchive`, `setAsFavorite` (`Ftfh0`), `addToExistingAlbum` / `addToNewAlbum` (`E1Cajb`, `OXvT9d`), `moveToTrash` (`XwAOJf`), `restoreFromTrash` (`XwAOJf`), `getBatchMediaInfo`, `setItemDescription`.
- `extensions/.../patches/toolkit/StorageScanner.java` — `FilterCriteria` (`fileNameRegex`, `descriptionRegex`, `minWidth`, size/duration/quality/space filters, `imageHeight` hashing) and `SourceType`. Rule conditions serialise to this exact model; no second filter dialect.
- `extensions/.../patches/PhotosTimelineFilter.java` — `getDeviceFolders(Context)` returns `DeviceFolder` entries (bucket id, display name, relative path); this is the folder picker's data source.
- `extensions/.../patches/TimelineSqlRewriter.java` — shows the bucket-id conventions (`DEFAULT_CAMERA_BUCKET_ID = "-1739773001"`) the folder picker already relies on.
- `extensions/.../patches/toolkit/ThermalGovernor.java` — pacing and concurrency for run execution; every run loops through it.
- `extensions/.../patches/toolkit/ToolkitBindings.java` — `getArchiveServiceClass` / `getArchiveServiceMethod`, `getArchiveBuilderClass`, `getAddMediaToAlbumBuilderClass`, `getKeysCollectionClass`; native fallback path when the WebView toolkit session is not alive.
- `extensions/.../settings/preference/LogBufferManager.java` — audit sink pattern for run history.
- `extensions/.../patches/LocalCreationDownloader.java` — the existing pattern for safe export into `Pictures/Google Photos` (used by the `export a local copy` action).

Approach:

1. **New-media detection.** A `ContentObserver` on the media store (registered by a new class, e.g. `patches/media/AutomationWatcher.java`, started from the existing settings/extension init path) emits candidate ids. The observer only records ids — it never performs actions on the observer thread.
2. **Debounce and batch.** Incoming ids are queued with a short debounce (a screenshot burst is one run), then matched against enabled rules in list order, first match wins by default with an optional "continue to next rule" flag per rule.
3. **Match.** Conditions are converted to `StorageScanner.FilterCriteria` and evaluated against `getBatchMediaInfo` results, not against the raw observer payload, so folder/size/date semantics stay identical to the toolkit's.
4. **Act.** Actions go through the toolkit RPC path when the toolkit session is live, otherwise through `ToolkitBindings` native bindings. Every action is written to the run log *before* it is dispatched and updated with the outcome after, so a crash leaves a truthful record.
5. **Limits.** Per-rule and global counters (actions/hour, actions/day), misfire brake (`stop if more than N items match`), and a global pause when the error rate exceeds a threshold within a run. Counters persist across process death.
6. **Undo.** Reverse mapping per action: archive→unarchive, favourite→unfavourite, add-to-album→remove-from-album with the recorded album key, export→delete the exported file only if its checksum still matches. Trash is not auto-undone; the UI routes the user to Trash.

Fingerprint risk: **High**. This is a background agent that performs writes without a human in the loop; it depends on the media observer, the batch metadata path, the archive/album builders, and the toolkit session lifetime. A drifted binding must disable the rule and log `binding unresolved`, never fall through to a partially executed action.

## Edge cases

- Rule storm: a bulk import of 20,000 items arrives at once — debounce, per-run cap (50 by default), and `stop if more than N match`.
- App killed mid-run; device reboot; Doze; the observer missing events while the app is not running (accepted limitation, stated in the UI: rules run when Photos next runs).
- Item matches two rules — precedence is list order, and the run log names the rule that won.
- Actions that conflict with a concurrent user action (user archives while the rule also archives) — idempotent dispatch, outcome read back, no double logging.
- Album deleted after the rule was created — rule is disabled with `target album missing`, not silently retried.
- Rule conditioned on a folder that no longer exists (SD card removed, app uninstalled) — disabled with a stated reason.
- Trash action on an item the user does not own (partner-shared) — refused per item, counted as skipped.
- Clock changes, timezone travel, and items with future-dated EXIF.
- Automation acting on items Backup Health is currently retrying — queue priority action is deferred, never interleaved.
- Rules referencing Developer Mode-only fields — hidden when Developer Mode is OFF.
- Locked Folder items never reach the observer and never match.

## Risks

- **Mass misfire** (a rule with a bad regex acting on the whole library). Mitigations: dry run default, mandatory test-before-enable, per-run cap of 50, misfire brake, first-match precedence, run history with undo for reversible actions.
- Trash automation is the irreversible one — gated behind an extra confirmation, separately capped (default 10/run), and never enabled by presets.
- Battery and thermal cost of background evaluation — debounce, `ThermalGovernor`, no polling, observer-only wakeups.
- Interference with backup and Storage Rescue jobs — a shared "one bulk job at a time" lock.
- Rule definitions leaking library structure if exported — rule export is opt-in and contains filters/album names only, never media keys or paths.
- Users enabling rules from an imported settings file without reading them — import marks all imported rules `untested` and disabled.
- Server-side rate limiting from automated batching — pacing and caps, plus a 429-aware backoff.

## Acceptance criteria

- With **Automation** OFF, no observer is registered and no rule is evaluated (instrumented assertion: zero evaluations, zero RPC calls).
- A rule cannot be enabled before a test run has been executed; the list shows `untested` and the enable toggle is inert until then.
- Dry run over a fixed 30-day fixture reports exactly the same match count as the equivalent manual toolkit filter, and dispatches zero actions.
- "Screenshots > 20 MB → archive + notify" on a synthetic import of 10 matching and 10 non-matching items archives exactly the 10 matches, produces one grouped notification, and logs one run row with `matched 10, acted 10`.
- Per-run cap of 50: an import of 120 matches acts on exactly 50 and logs `capped at 50`.
- Misfire brake: a rule that would match 500 items stops and logs `brake tripped` with zero actions dispatched.
- First-match precedence holds: an item matching two enabled rules receives only the first rule's action, and the log names that rule.
- Undo of an archive run restores exactly the items that run archived, and no others.
- Killing the process mid-run leaves a run row that lists dispatched actions with outcomes, and a resumed run does not repeat already-applied actions.
- All rules are disabled with a stated reason when `ToolkitBindings` reports unresolved bindings; the app shows stock behaviour and no partial action occurs.
- Trash action requires the extra confirmation, is capped at 10 per run by default, and is refused for partner-shared items.
- Rule definitions and run history contain no media bytes and no file paths outside the device (asserted by a serialisation test).

## Milestone

- **v2.0.0** — rule model on `FilterCriteria`, rule editor, mandatory test run, dry-run mode, archive/favourite/album/notify actions, run history, per-run cap and misfire brake.
- **v2.1.0** — undo for reversible actions; `export a local copy` action; folder/source picker wired to `PhotosTimelineFilter.getDeviceFolders`.
- **v2.2.0** — trash action with separate cap and confirmation; safety-limits screen; error-storm auto-pause.
- **v2.3.0** — "set Backup Health queue priority" action; rule import/export with untested-and-disabled semantics.
- **v3.x** — companion API can create and inspect rules; Pixelify crossover rules for device-specific capture behaviour.
