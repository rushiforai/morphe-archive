# Stage 100 — direct episode download and safe waiting-queue journal

Baseline: Stage 99 (Cinemana 5.3.3). Quick actions / long-press menus are
intentionally out of scope. No changes to playback, artwork, matching, themes,
Cloudflare/D1 or API quotas.

- DEX verified `d15.n2(VideoModel, DownloadButton)` and
  `f91.K(VideoModel, DownloadButton)` are individual episode dispatchers.
  They can load a different selected episode through the page view model.
  Use the existing authenticated `q15` repository (`u15.h`, `m91.g`) with
  the exact clicked ID instead, only for visible `episode_download` buttons
  whose native `getExternalId()` equals the supplied VideoModel.nb. Verify
  fragment, kind, repository, account, cancellation and native DB. Other
  actions, guest/login flow and unverifiable anchors retain the original path.
  The new request uses the Stage 98 direct chooser, then the same queue/native
  transfer callback. No selected episode/page-model write or navigation.
  Recheck attachment, native bound ID and fragment/account through lookup.
- New local setting Download without quality menu, default off. Reuses
  preferred quality or remembered choice when enabled. Only one exact match
  permits automatic selection; missing/ambiguous quality opens the menu.
  Shelf/episode routes avoid even creating the quality popup in the direct
  case. Verified native movie (and original individual chooser fallback)
  selects using the native wx1.a callback after scope initialization. Original
  native permission handling remains. Multi-episode/season selection unchanged.
- Private account-hashed journal preserves the ordered pending requests
  (ID, kind, display title, episode/season and requested quality, exact
  resolution/name when applicable). No stream URL, auth token, subtitle URL,
  user ID or downloaded bytes persisted by this journal. Native registered
  transfers remain owned by the existing download DB and manager.
  Persist when adding; no per-frame or poll writes. On authenticated home
  resume restore waiting requests as **paused**, requiring explicit resume
  in the existing Download queue, even if Continue watching is disabled.
  Re-check original account and native DB before preparing, and recheck
  immediately before native registration for restored requests. If a native
  record exists, discard the redundant restored intent without editing or
  deleting the record. Keep temporary failures paused for manual retry.
  Commit removal before native handoff to avoid blind duplicate submission;
  a process kill in the small gap after journal removal but before native
  registration can lose that one request. Guest requests are not restored.
  A failed journal commit stops new handoff rather than risking a duplicate.
- Stage 64 queue slot and gap policy, original download records, completion,
  cancellation protections, and native engine unchanged. App data clearing or
  uninstall removes the local journal. This is not a cross-device backup.
- Tests: exact/missing/duplicate quality JVM policy; mock preferences and JSON
  journal ordering, account separation, duplicate, restart, commit failure,
  exact quality and guest validation; Java parse, git diff checks, original
  DEX signatures. No real Android runtime/build or download verification here.
  On device: switch off/on, films, non-current episode arrow, All episodes,
  Continue watching, missing preferred quality, repeated taps, scroll/recycle
  while loading, network failure, permission, same ID, cancel, full season,
  force-stop with waiting tasks and reopen as same/different account; resume
  and ensure native files, completed records, playback and downloads work.
