# Stage 103 — tablet landscape download queue dashboard

- Split layout selected by the user: active/preparing panel, separate waiting,
  paused and checking groups. Narrow landscape windows stack in one list.
  Existing navigation and bottom clearance remain. Completed items stay in
  the original downloaded-items page; they are not fabricated as queue rows.
- Both lists recycle rows. Same-order snapshots update visible rows in place;
  structural changes alone notify the adapters. Refresh remains gated by the
  existing visible-page lifecycle, with the existing native snapshot cadence.
- Read-only speed from changes in native transferred bytes across monotonic
  sample timestamps, using a bounded rolling window. No repeated identical
  timestamp is counted twice. Unknown, stale, paused, retrying or replaced
  tasks reset the estimate; no ETA before measurement or when total is
  unknown, stationary or complete. ETA is approximate and uses actual
  remaining bytes. Displayed speed uses 1024-based KB/MB as in existing size UI.
- Native task identity and exact item ID must match a patch-owned row before
  native metrics are displayed. Native queue failure preserves last known
  rows, shows a freshness notice and suppresses metrics/actions until refresh.
  Pause/resume/cancel call the original Queue65 methods only; cancellation
  rechecks identity and uses the existing themed dialog. No queue scheduling,
  transfer, persistence, subtitle, playback, image or theme-engine changes.
- Test on landscape tablet: start 4 transfers; confirm 3 active and 1 waiting
  when native state confirms it, speed appears only after byte samples, ETA
  varies with speed. Pause/resume one and all; cancel then decline/confirm.
  Leave/reopen page, test network interruption, unknown total, AMOLED,
  light/dark and different identity colors. Verify completed files in Items.
  Phone/portrait retains previous native layout. No service or paid dependency.
