# Reddit — Search history, storage and performance

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-18`
- **Verified:** `2026.50.0`
- **Summary:** Private per-account SQLite history, backward paging, restart coverage and performance checks.

[ADR 0010](../../decisions/0010-reddit-chat-search-index-and-coverage.md) covers the index and gap tracking, [ADR 0014](../../decisions/0014-reddit-chat-history-saved-by-default.md) saving by default, and [ADR 0015](../../decisions/0015-reddit-chat-history-on-demand-and-limits.md) on-demand fetching and optional storage limits.

## Session paging contract

At `@v2026.49.0` use Reddit Android’s v3 rooms with state and timeline, account data for pinned room IDs, and room events with before, after, seq, include and optional parent. Keep one writer per session. Deduplicate room IDs and page cursors. Reserve one history job at a time. Do not repeat completed reads on query edits, navigation or a change of search scope. Prefer SDK events, then consume received timeline chunks before requesting older pages. Use distinct cursor ranges for threads. Never infer that the gap between two isolated events is covered.

Restart restores saved positions and recomputes SDK-only coverage from current local rows. `ChatNativeCoverage` reads the position of every cached event, not just messages: an edit, reaction or join fills its position too. A cache that reaches the latest activity also gives the end of a chat, and its creation event the beginning. Missing positions less than a page apart share one request. A thread is only requested for dates between its first message and its last reply. A failed response, overlapping server page or Reddit’s own requests can still produce overlap. Make no claim of complete history from the directory, a short response, a stalled cursor or an exhausted memory budget. Keep search usable on partial data. Separate pins on conversations from pinned events in each room.

## What the user sees

| Action | Immediate result | Requests by search |
|---|---|---|
| Open Chats home | Prepare search and discover rooms | [Directory requests](directory.md#requests) only when no complete room list is saved; zero message history |
| Open global search (browsing) | Recents and available messages | Room-state and unnamed-direct lookups only; zero message history until scrolling to the end (12-request cap) |
| Chat rows come to rest on screen | Last message from the cache or saved history | One page for each visible chat whose newest message is missing or older than its activity, one at a time after 250 ms, at most 3 per chat and session |
| Type or filter globally | Local results at once without prefixing `Chats`; skeletons while fetching an uncovered/empty scope. Status shows only `N+ matches` while unread history remains. | None while local hits already exist (fetches on user scroll or **Search older messages** tap). If 0 local hits exist and unread history remains in the date/room window, fetches newest frontier first (~400 ms typing delay; none for a single ASCII letter; none on Chats tab), stopping at 20 settled matches (stepping by 25 on scroll) or 300 requests (100 metered). |
| Search inside a room or with `In chat` | Local results at once | Complete selected chat(s), wanted date window first, with no request cap (advances between room-list pages too) |
| Hit request cap (`PAUSED`) | *Searched back to \<date\>* and **Keep searching** | None until the user taps **Keep searching** or scrolls again at the end |
| Filter by people, or type `from:` | Same as above, in fewer chats | Only chats those people are in. A direct chat is decided by its partner. A group whose members are unknown gets one member-list request before its history, and is skipped when none of them was ever there. |
| Leave search, or the app | — | None |
| Nothing left in scope | Ring, `+` and status text disappear | None, also after a restart |

With results on screen, the ring alone shows loading. The status adds text only for *Waiting for Reddit, continues by itself* (offline, throttled or a server error) and *Recent messages only* (memory is full and nothing can be saved). Screen readers still hear *Loading…* and *Searching older messages…*, and an empty page shows them. The footer and empty state show *Searched back to \<date\>* while older messages remain in scope, but never a date that is newer than a result already in the list or outside the dates searched for, plus **Keep searching** only when paused. While loading or paused with no matches, an empty search reads **Nothing found yet**.

Wait 200 ms between requests while search is open. A 429 waits for `Retry-After`. Other failures back off from 5 seconds to 30 minutes. A refused or malformed room is skipped for the session and never stops the others. Keep raw pages, tokens and queries out of the index.

## One reader for both entry points

1. Resolve requested IDs against the [complete directory](directory.md). Require current history access per room. Hidden status alone does not revoke access.
2. Reconcile SDK events, live presentation and optional saved history with shared visibility, edit and ordering rules. Coalesce changes by room. Reuse decoded messages across query edits.
3. Reconcile changed chunks, edits, redactions and membership before considering network. Timestamps alone miss out-of-order events. A new head opens only a new gap. Preserve older verified ranges. SDK eviction proves neither deletion nor visibility. Suppress uncertain rows until verified.
4. Identify events by account, room and event ID. Track thread membership separately. Confirmed messages replace pending echoes. Validate edit sender and version. Deletions beat stale pages and edits. Erase content and search keys together and keep a suppression marker while a parent could reappear.
5. Use one revision for rows and counts. Order by descending original time with stable room and event ID ties. Use the full tuple for continuation. Invalidate changed pages, preserve the visible event anchor and discard stale callbacks.

## Persistent storage

**Tweakbox settings → Chat search** holds the [choice between saved, session-only and off](../../decisions/0014-reddit-chat-history-saved-by-default.md), optional [storage and age limits](../../decisions/0015-reddit-chat-history-on-demand-and-limits.md), an overview of what is saved (showing `X of Y` when a size limit is set) and **Clear saved messages**. After a restart, restore rows only for rooms the [directory](directory.md#merge-rules) allows reading. Publish them before waiting on the network. The saved directory stays valid for 7 days because native sync reports later changes. Directory responses may include overlapping timeline heads.

The account file lives in Android’s private no-backup directory. Its name hashes the fixed homeserver and Matrix ID. Android sandboxing applies. There is no separate database encryption. Session replacement revokes the old writer and callbacks. Saved rows remain for that account across logout until explicitly cleared. The directory keeps permitted room metadata separately. Confirmed loss of access removes message rows and coverage.

| SQLite table | Purpose |
|---|---|
| room | Integer key per room. `disabled` is a leftover of the per-chat opt-out and is ignored. |
| message | One row per room and event including the current body, minimal media references, sender, time, stream `seq`, edit and thread metadata or a deletion marker |
| stream | Highest observed position and compact disjoint intervals (`start:end:first:last`, reading older `start:end`) per room and parent thread, with `started` and `replied` times of a thread. Only positions whose messages are saved survive. |
| directory, progress | [Room list](directory.md#storage) and its traversal position (directory version 2) |
| person | [Best known username](directory.md#names) per account ID, when it was seen, and `gone` flag |

One writer saves changed rows and coverage together per page. A failed transaction preserves the previous checkpoint. Rebuild the in-memory search index on a worker and reuse it for typing and tabs. No avatar bytes or downloaded media.

By default `ChatCacheCopy` also saves [what Reddit has cached](../../decisions/0016-reddit-chat-save-cached-messages.md), in batches of about 1,000 messages while search is idle. It compares positions and edit times, so an unchanged chat costs no write. A message that Reddit has cached is not loaded from the store a second time. When Reddit drops one during a session, search keeps it. If a batch fails, its messages stay queued together with their positions.

 Both **Storage limit** (`0`, `50`, `100`, `250`, `500`, `1000` MB) and **Keep messages for** (`0`, `30`, `90`, `180`, `365`, `730` days) default to `0` (no limit). Pruning deletes oldest messages first across every account's file, shrinks size to 85% of the limit and compacts, and cuts the matching saved coverage so later searches can load those ranges again (keeping rows before `ChatHistory.kept` in memory for the session only). Saving always reserves 200 MiB of free device space. A storage error closes the file, continues in memory and is shown in settings. Older files lacking `message.seq` or `person.gone` migrate in place via `ALTER TABLE`.

**Memory is bounded, search is not.** Keep the newest rows that fit in a sixth of the heap. Drop older saved rows from memory and remember the time boundary. A query with words or filters also reads rows before that boundary from SQLite on the search worker, in pages that continue after the last row. SQL conditions only skip rows early. `ChatQuery` decides every hit. An edit or reply whose original left memory reloads that row before writing it. Browsing without a query shows the rows in memory.

Clearing closes the file, deletes the files of every account on the device and starts again with the current room list. Session-only and off delete them too. Reddit's own cache is never touched.

## Query cost

- Compile each expression once. Narrow by room, sender, type and local calendar bounds before testing bodies. Reuse prior hits only for proven subset queries at the same revision. For OR, a candidate restriction must cover every branch. Exact checks decide all hits, including short words, substrings, phrases, punctuation, emoji and negative-only searches.
- Start with a streaming scan over bounded batches of eligible rows, a warm cache of folded text and cancellation between batches. Use a stable case fold and original text offsets for highlighting. Benchmark an optional per-block trigram prefilter against that baseline for large accounts. Skip it for short or unsupported patterns. Require identical hits against a full scan, including after edits. Do not rely on word-token matching for arbitrary substrings.
- Render the first 50 hits, then page on demand. Compute full counts separately at lower priority. Distinguish pending counts from zero. Defer snippets, spans and avatar binding until rows are visible. Query changes cancel readers and obsolete UI deliveries. They do not restart a history download.
- Bound each batch and resident cache independently of searchable history. A rare match in an older quiet room must survive. No UI-thread disk work, JSON decoding or full-list sorting.

## Gap scheduler

These are validation targets, including live checks still pending. The current implementation is described above.

See [native pagination and retention](native-paging.md) for the two SDK paths and the startup eviction replay. Do not translate a token into a sequence number or assume contiguous dates. Verify direction, inclusivity, stream membership, maximum page size and terminal signals on the Android path. Reddit Tweaks' backward cursor rules are a test hypothesis. Treat main timelines and each thread independently.

1. Import validated SDK coverage and known individual event positions first. Distinguish a stored event from proof of continuity around it. Record complete page boundaries even when no message matches. A filtered result, minimum timestamp, empty local query or oldest cached event never proves the beginning of a room.
2. For the requested streams subtract committed spans, known exact positions and active reservations from the required domain. Split around holes. Reserve one bounded interval atomically. A global search and an open chat share this coordinator. Overlapping jobs subscribe to the existing result and queue only the remainder.
3. Immediately before dispatch, reconcile fresh SDK writes, native paging already in progress, account generation, visibility, cancellation and the reservation. Shrink or drop newly covered work. If a known event lacks a comparable position, the API cannot avoid a known span or the native request boundary is unknown, defer the affected window. No speculative refresh, directory poll or per-hit request.
4. Prefer the active room, then fairly rotate other eligible streams by most recent uncovered boundary. Keep one in-flight request per account. Respect native throttling, retry-after and offline status. Stop on cancellation, scope loss, no progress, repeated cursor, storage pressure or budget. Never loop on a failed page.
5. Validate the response against the reserved stream. Commit visible events, tombstones, actual proven coverage and the next cursor together, then release the reservation. Merge only adjacent verified intervals of the same cursor family and generation. Never mark an entire requested range covered solely because the call succeeded. Unexpected duplicate events are idempotent. Reject stale owners.
6. On restart, reconcile expired work against SDK and durable progress before retry. Never replay committed windows. If a response could have been lost before commit, mark uncertain and require explicit resume after reconciliation. Completion requires a verified head, continuous coverage to a supported end marker and a known complete room and thread inventory. Never infer a stopping boundary from timestamps alone.

**Gap fixture** — With 0–60, 70 and 81–100 present, request 71–80 and 61–69. Receiving 76–80 before dispatch shrinks the first window to 71–75.

## Proof gates

| ID | Offline evidence required before rollout |
|---|---|
| H1 | Differential fixtures compare global limited to one room with room search, including quiet rooms beyond both old caps, edits, deleted content, duplicate thread replies, equal timestamps and date boundaries. |
| H2 | Fake pager records exact requested intervals. Assert zero for covered, offline, cancelled, unsupported, denied and concurrent duplicate work. Cover split gaps, native updates before send, token mismatch, overlap, no progress and budget exhaustion. |
| H3 | Kill before and after commit, expire leases, swap accounts mid-read, delete during a write and simulate disk full. Verify coverage never outruns durable rows and no old session can repaint or recreate data. |
| H4 | Compare cold and warm runs at 20k and 100k rows. Record p50 and p95 first-page and count latency separately, peak heap, disk bytes per message, rows decoded and requests. Initial warm p95 target is 150 ms after debounce on the reference emulator. Measure before tuning. |
| H5 | Check the storage setting, ownership, deletion, restart behavior and live paging boundaries. Validate against the pinned SDK and a controlled fixture. Keep unproven paths disabled. |
