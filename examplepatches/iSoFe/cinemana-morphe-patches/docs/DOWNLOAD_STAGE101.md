# Stage 101 — native queue synchronization and downloaded subtitle preferences

Baseline: Stage 100 / Cinemana 5.3.3.

- Queue view and batch scheduler share an asynchronously queried native DAO snapshot.
  Native video IDs only (no subtitle jobs mixed into the video list). Actual
  FileDownloader status is consulted alongside the database; positive pending
  status never becomes "downloading" just because a task is registered.
  Active items first, preparing then waiting, verifying or paused last.
  Waiting rows show the waiting label instead of 0 MB / 0 MB.
- New patch-owned requests count native reserved video IDs as well as patch
  reservations, without double-counting. The original maximum of three and
  five-second start gap remain. A stale/unavailable native snapshot prevents a
  new patch-owned start; already-running transfers are not paused or cancelled.
  Existing native queue service remains authoritative; native-originated tasks
  may still be enqueued in its own queue. No new download manager.
- If an authenticated restored waiting intent matches an already-registered
  native ID, retire only the journal intent; never remove or restart the native
  record. Other locally saved unregistered intents remain paused until explicit
  resume, as in Stage 100. Completed records and partial files are not modified.
- Settings > Downloads > Downloaded subtitles: all (default), Arabic only,
  English only. Hook original DownloadActionsHandlerScope.m() after reading the
  VideoModel.subtitles list, return a filtered copy only for the native
  registration loop. Native VTT/nonblank check remains in place. Missing
  language does not download a different language. No mutation of the model,
  no effect on online playback, burned-in subtitles, existing files or resume
  of already-registered subtitle transfers.
- Subtitle completion notifications (default on) independently suppress only
  h13.t notification construction for a verified subtitle identity (registered
  ID/title/URL or native subtitle template and subtitle extension after restart).
  No suppression of video completion, aggregate progress or native completion
  database logic. Unverified identities fail open. Already-posted notifications
  are unaffected. No API, new service, external storage or paid dependency.
- DEX anchors checked on original 5.3.3: DownloadActionsHandlerScope.m registers
  22, list loaded into v1 at code unit 4, native VTT filter from 30, video
  coroutine from 125; h13.t registers 24, notification-only construction from
  unit 52, Unit result at unit 109. Patch validates register/field/opcode anchors
  and refuses incompatible code.

## Verification
Local JVM tests with stubbed native records: phase priority, pending/zero-byte
labels, status mapping, reservation policy, language selection, source list
unchanged, empty/missing language handling, notification guards and restart
fallback. Stage 98/99/100 policy and queue-journal regression tests passed.
Java source syntax checked. No Android runtime, full Morphe build or device
test here; verify on the next release.

Device: enqueue four episodes; compare active/queued states with aggregate
notification, leave and reopen app, confirm active transfers and order without
duplicate jobs. Pause/resume/cancel and let the waiting task start. Test all /
Arabic / English on an item known to contain both external subtitles, and an
item with burned-in subtitles. Disable subtitle notifications, download a new
episode, check video completion and aggregate progress still appear; enable
again and check new subtitle completion. Play new and existing downloaded
episodes offline, check online subtitle switching, and test direct download
and the preferred-quality fallback. Check settings reset returns to all/on.
