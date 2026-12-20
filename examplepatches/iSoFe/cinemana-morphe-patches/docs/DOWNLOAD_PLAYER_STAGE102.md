# Stage 102 — customizable download wait and single-tap subtitle switch

Baseline: Stage 101 / Cinemana 5.3.3.

## Subtitle visibility
- Native DEX: nd3.invoke builds the Show subtitles row from q10.o(),
  which reads AppSettingsEntity.showSubtitles. Its md3.invoke(Boolean)
  callback invokes CinemanaPlayerControllerView.i(Z). That method sets
  getSubtitleLayout().setVisibility(0/8) synchronously, then starts the
  v10 coroutine to persist the setting. Rebuilding the menu immediately
  could replace the switch with the old database flag.
- For the verified modern subtitle row (resource show_subtitles and
  callback md3), read exactly that subtitle View's own visibility, not
  parent visibility and not stale DB. Dispatch the original callback exactly
  once per tap. Update switch/accessibility state using the actual view.
  Refresh the native menu labels after the async write, at bounded intervals,
  guarded by current page, current menu and latest action. No repeated
  mutation, no new playback or subtitle engine, no language/size changes.
  Cancel pending menu callbacks when detached/closed. Other settings rows
  retain their original callbacks and refresh paths.

## Download wait
- Settings > Downloads > Download queue: switch defaults ON, selected 5 s,
  with 3, 5, 10, 15, 30 s available. The duration row is hidden when disabled.
  Select one of the saved times, or edit (add/remove unique 1–60 seconds,
  restore defaults, save/cancel). At least one time remains; if selected
  value is removed select the smallest remaining time. Restore defaults
  selects 5 s. Disabling does not erase the selection or its list.
- Local patch preferences only. Choice masks and selected time saved together
  by the existing preferences editor; included in section reset and settings
  export/import validation. No changes to existing saved downloads or files.
- Patch queue still waits for the previous native transfer's observed first
  bytes, as in Stage 50, then applies the selected interval. OFF removes
  the added time delay (0 ms) but not native registration, readiness, slot,
  identity, queue freshness or permission guards. The Stage 101 cap of three
  reserved video tasks, native reconciliation, resume and five-second default
  remain. When changed during an existing countdown, recompute its deadline
  from the original observed bytes timestamp. Normal scheduler polling and
  readiness still apply. First request of a fresh patch queue starts without
  a residual countdown. This controls patch-managed requests, not independent
  native service jobs or the subtitle registration loop.
- No network, paid service, Gradle workflow, theme, file, or native downloader
  modifications. Existing native playback callback remains responsible for the
  subtitle view and preference.

## Verification
- JVM tests against actual preference classes with Android stubs: all 60
  values encode/decode; default, custom, remove active, no empty list,
  disable/re-enable, restart, export/import and reset, invalid import guard;
  elapsed/deadline calculations; mocked native subtitle visibility changes
  immediately while database flag stays stale, with exactly one callback
  per tap in both directions and absent-view fallback.
- Original APK DEX inspection for the native subtitle row/callback/getter.
  Java syntax checks and Stage 98/99/100/101 regression policy tests passed.
  Local script application and repeated-run checks. Full APK build and
  Android UI/network runtime verification still required.
- Device test: open the subtitle panel, toggle off/on once each, rapidly
  toggle twice, close/reopen, switch language and font size, online and offline.
  Try default 5 s, custom 3 s, 10 s, and OFF for four episodes; measure between
  first observed bytes and next request, not network delivery timestamps.
  Change delay during countdown, confirm no more than 3 reserved patch/native
  video tasks, pause/resume/cancel and restart. Re-enable waiting, verify saved
  list and selected duration. Verify download language/notification settings
  from Stage 101 and reset behavior.
