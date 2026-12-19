# Reddit — Native pagination and retention

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-18`
- **Verified:** `2026.50.0`
- **Summary:** Native page writes, startup eviction and safe reuse of local history.

## 2026.50.0 recheck

At `@v2026.50.0` both pagination routes and the sequence persistor remain present. The cleaner now uses lists of event IDs for deletion. The in-memory replay passed below and at 35,000 rows with cleanup enabled and at the threshold with cleanup disabled. Ten search reads prepared against the new schema. This checks local SQL, not server behaviour.

## Recommendation

Keep [ADR 0010](../../decisions/0010-reddit-chat-search-index-and-coverage.md). Read Reddit’s cache first. With saving enabled, retain a compact searchable copy of downloaded history and, by default, of [Reddit’s cached messages](../../decisions/0016-reddit-chat-save-cached-messages.md), and commit its verified positions in the same transaction. An index of native row IDs alone would lose both snippets and exact matching after cleanup. A saved cursor without those bodies would conceal the gap.

## Native path

Static trace of Android build 2649050 at `@v2026.49.0` [note:chat-native-paging]. Runtime flags and server responses remain unverified.

- **Sequence mode.** `DefaultSeqIdTimeline` reads cached rows, checks gaps, tracks boundaries and guards repeated attempts. Ordinary backward continuation uses the lower bound minus one. `DefaultGetEventsTask` calls the v3 room events route with a sequence, before equal to the requested limit, after zero, and timeline, state and relations. A thread uses the numeric root position as parent. Context around an event is a separate operation. These request shapes alone do not prove server inclusivity.
- **Writes.** `SeqIdEventPersistor` parses the response’s last sequence, processes membership state, checks complete sequence IDs and writes events and timeline rows in a Room transaction. It can notify timeline listeners. Added main-timeline rows also trigger a separate room preview refresh. The returned result summarizes direction, counts and bounds. It cannot prove every position inside those bounds was received.
- **Legacy mode.** `DefaultPaginationTask` uses r0 messages or v1 thread relations. `TokenChunkEventPersistor` manages chunk data and can request another fetch after an empty batch. Token and sequence progress must remain separate.
- **Read state.** The direct receipt and read-marker calls traced to `DefaultSetReadMarkersTask`. No direct send was found in the page writer. Timeline listeners and downstream effects on previews, unread state and scroll position still need observation. Do not start a live timeline for background search.

## What survives a restart

The session database is persistent. Its lifetime and retention policy belong to Reddit. The startup cleaner counts **all timeline rows**. Below 35,000 it returns. The legacy branch trims oversized chunks. The sequence branch requires sequence mode and the sequence database cleanup flag.

For that branch, rooms with more than 500 non-chunk rows with sequence IDs qualify. Rooms with an active timeline listener are skipped. The cleaner orders positions descending, selects offset 300 and removes rows strictly below that value. It deletes corresponding non-state events. Ties can retain more than 301 rows. This is a room-wide cutoff, independent of search coverage. Expired sync recovery and reverting from sequence mode to legacy can also wipe room data.

**Offline reproduction.** Ran the APK’s selection and deletion predicates on synthetic in-memory SQLite tables. Mode, flag and active-room guards were simulated. Each test room had distinct sequence numbers. Other rows contributed to the session total.

| Session rows | Sequence cleanup | 500-row room | 501-row room | 1,000-row room | Active 1,000-row room |
|---|---|---:|---:|---:|---:|
| 34,999 | Enabled | 500 | 501 | 1,000 | 1,000 |
| 35,000 | Disabled | 500 | 501 | 1,000 | 1,000 |
| 35,000 | Enabled | 500 | 301 | 301 | 1,000 |

This exercises the selection boundary and deletion logic only. It does not establish whether Reddit enables cleanup for a given account.

## Next integration checks

1. **Reuse local pages.** Done in `ChatNativeCoverage` at snapshot time, for main and thread streams and for every event type. Before dispatch, reconcile newly committed SDK rows for the pending window, including parent and scope. Verify that scoped and dotted IDs cannot collide when reduced to a numeric suffix. A cache miss alone cannot distinguish eviction from deletion.
2. **Reuse transport separately.** Evaluate the session-bound room events API before the persistor. Verify account ownership, cancellation, throttling and exact response boundaries. Replace the existing request for that window if successful. Never call both paths. A second option is observing successful native pages to shrink outstanding gaps without initiating traffic.
3. **Prove behavior.** With synthetic fixtures test cache eviction, partial pages, thread parents and simultaneous native progress against [H2–H3](history.md#proof-gates). On a consenting test device compare aggregate request counts, room order, previews, unread state and timeline position during normal paging, search and restart. Use counts only. Do not force token expiry, change flags or clear Reddit data. Keep native writes out of search.
