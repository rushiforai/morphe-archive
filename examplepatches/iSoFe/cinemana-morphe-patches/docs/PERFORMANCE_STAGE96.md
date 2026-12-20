# Stage 96 — performance, lifecycle hygiene and file-only diagnostics

Baseline: source and modified APK v1.54.4 / Cinemana 5.3.3, Stage 95 user-confirmed.
This is a targeted patch, not a redesign. Keep Stage 95's selected-tab chrome
ownership unchanged.

* Details content geometry and backdrop followers skip hidden/detached/background
  roots. They retain cheap visibility checks so they resume on the next visible
  draw, including retained tabs. No artwork tasks are cancelled by a tab switch.
* Coalesce native details binds pending on the same root into one latest-state
  pass; preserve the first-draw setup. Skip speculative metadata warm-up on
  attached hidden pages (normal logo, backdrop and still loading remains).
  Avoid unchanged title/meta text writes and repeated per-child resource lookup;
  reuse the episode visibility rectangle.
* Downloads' live queue UI poll stops when its view, tab, or window is hidden.
  It restarts on the next visible draw and retains the one-second visible cadence.
  Native scheduler, transfer jobs, cancellation, and downloaded files are unchanged.
  Bound the existing thumbnail miss cache on error as well as ordinary misses.
* Player speed scrim releases static view references on detach; a stale panel
  cannot consume the first tap on a different player. Player button wiring
  retries no longer hold Activities strongly; finishing/destroyed Activities
  stop retrying. Cancel the temporary lock-pill animation/timer on detach.
  No seek, playback, quality, episode change, or control-layout logic modified.
* Remove the old black diagnostic overlay completely; its messages continue
  through CrashLog to the local journal and rolling report. The event journal
  schedules a flush only when there are pending events (same one-second batch
  delay), also flushing on activity stop and manual export. The live report
  writes at most every 15 seconds in periodic mode and requests an additional
  snapshot on activity stop; avoid rewriting an already-saved private snapshot
  when public export fails. Same bounds, filtering, crash path, and export
  location. Redaction patterns are reused instead of compiled per event.
  The existing manual report export still works. No network telemetry added.

Local checks: Java syntax parse of all 68 extension classes; JVM mock checks
for 100 visibility and coalesced-bind iterations, 50 queue visibility cycles,
file-only log forwarding, bounded journal/rotation/redaction, event-driven
journal idle/flush/manual export; rerun of Stage 95's 40 navigation cycles.
These are not an Android compilation or real-device measurements. Existing CI
must build the patch, then verify on the tablet: retained details across tabs,
images and match accuracy, queue progress while visible and transfer while
hidden, player exit with speed/lock overlay, manual diagnostics and crash export.
Neither cloud service, TMDb matching/cache policy, image quality, theme, Gradle
workflow, nor native playback/download engine changed.
