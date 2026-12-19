# Reddit — Complete chat directory

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-18`
- **Verified:** `2026.50.0`
- **Summary:** Account-wide room inventory with independent type, status and access, saved between restarts and reconciled by counts.

## Product behaviour

C04 replaces C01's joined-and-visible scope. Every room any source has shown this account gets one row, keyed by room ID, **before** filtering. Type, membership, visibility, pin, access and origin are separate fields. Unknown values stay unknown. Reddit's inbox and native stores are never changed.

| Room | Chats list | Messages and history |
|---|---|---|
| Joined direct, titled direct, group | Name, or **Group** | Searchable |
| Joined modmail or community | Type and subreddit when known | Searchable. Community history needs an explicit chat selection because those rooms can be very large. |
| Hidden | **Hidden** label. Never unhidden. | Found by a search or filter, absent from the untouched opening screen |
| Request | **Request** label. Opens natively and never accepts. | None read or requested |
| Left or banned | Status label. A tap explains why it cannot open. | None. Saved rows are purged. |
| Status unknown | **Status unknown** label with the best known name | None until membership is proven |
| Unfamiliar type, or no name | **Other type**, or a descriptive fallback name | Follows membership |

Default **Chats** lists all of them, pins first, then recent activity. A temporary native preview is counted but not listed. **Chat type or status** is a multi-select filter: choices of one sort widen, types and statuses together narrow. It also limits messages and history. **In chat** uses the same rows.

## Where rooms come from

The v3 rooms endpoint, account data and directory reads were rechecked at `@v2026.50.0`. Earlier static findings `@v2026.49.0` [note:chat-room-directory]. Server behaviour is unverified.

- **The native cache cannot be a complete list.** Sync sends rooms the server calls inactive, and the SDK then deletes their rows. Absence is not evidence of departure. Sync still delivers every later new, changed or departed room.
- **Android never pages the room list.** Its one caller asks for a direct room with a given user. The paged request comes from the browser extension's behaviour. Whether it omits some types is unknown.
- **Past departures are not synced**, because the filter never asks for left rooms.
- **`m.direct` is stored for every account** and can name rooms that neither the list nor the cache contains. It proves a relationship, not membership.
- **Hidden state is room account data.** The room list does not include it, so a room missing from the cache has unknown visibility.

The sources are therefore a union: saved directory, native rows of every membership, `m.direct`, account pins and the paged list.

## Merge rules

1. Apply the saved directory first, then the native cache, then the server.
2. A missing field never erases a known one. A raw account or room ID, `[deleted]`, `[removed]` and a default portrait are placeholders that anything better replaces.
3. Native membership applies only when the native value **changed** since it was last seen. An unchanged row can be older than the server list.
4. If a list entry and its own member event disagree, keep the one that grants less.
5. Messages need joined status, no refusal and no native row saying otherwise. A stale row can hide messages, never expose them.
6. Only confirmed loss of access purges messages and coverage. The room keeps its row and status.

## Names

Reddit replaces a deleted account's profile name with `[deleted]`, but the person's own membership record still carries the profile it was written with: `unsigned` → `m.relations` → `com.reddit.profile` → `username`. Reddit's app parses the same relation in its `AggregatedRelations` model `@v2026.49.0`. It belongs to the event's **sender**, so it names the member only when both are the same person.

`ChatNames` keeps one name and a separate `gone` flag per account ID for the whole account. A live profile wins and is the only source that clears `gone`; otherwise the newest retained name stays while `gone` remains true whenever Reddit shows literal `[deleted]` in profiles, member records or direct chat titles. The native profile table has no deleted column, and suspended accounts cannot be distinguished. Typing `deleted`, searching `from:deleted`, picking from the From list or filtering by **Deleted account** (`status.DELETED`) all find these chats and messages even when their username was recovered. Sources in order of cost:

1. Reddit's own databases: user profiles, room members of every membership, and stored `m.room.member` events with their previous content.
2. Membership events inside the room list, which is requested anyway.
3. Sender names on messages.
4. The room's member list, on the route Reddit's own member loader uses (`_matrix/client/r0/rooms/{roomId}/members`). Asked once, and only for a direct chat that nothing above could name.

Names apply when results are published, so a late name also fixes earlier rows and titles. A person no source can name is shown as **Username unavailable**. The conversation header uses the same names. Reddit's own Chats list does not.

## Requests

| Trigger | Traffic |
|---|---|
| First discovery | One paged traversal, about one request per 200 rooms, plus account pins |
| Restart with saved history | None while the saved list is under 7 days old. An interrupted list continues at its saved page. |
| Restart in session-only mode | One traversal per app process |
| New, changed or left rooms | None. Native sync already reports them. |
| Search open | One state read, without messages, per room of unknown status. One member list per direct chat that still has no name. Each room is asked once, ever. Chats home does not trigger these lookups. |
| Filter by people | One member list per group that the search would read next and whose members are unknown. The answer names everyone who is or was there and is saved as account IDs with the directory. |
| Chat search off | None |

A missing type or portrait never triggers a request. An expired saved cursor restarts once. A repeated cursor, or three pages without a new room, stops the traversal, marks the list partial and waits a day. Short and empty pages are not treated as the end.

## Storage

The directory shares the account file and the setting in [ADR 0014](../../decisions/0014-reddit-chat-history-saved-by-default.md) and [ADR 0015](../../decisions/0015-reddit-chat-history-on-demand-and-limits.md). Directory version 2 triggers one refresh on upgrade so existing files pick up the `gone` flag. Each page's rooms commit with the position after it. Only changed rooms are rewritten. Raw responses and tokens are not stored. Of a member list only the account IDs are. Session-only mode keeps everything in memory. Clearing deletes it with the messages.

## Counts and diagnosis

User-reported fixture. Account changes can move it.

| Membership | Direct | Modmail | Total |
|---|---:|---:|---:|
| Joined | 1,856 | 18 | 1,874 |
| Pending | 3 | 0 | 3 |
| Left | 14 | 4 | 18 |
| Total | 1,873 | 22 | 1,895 |

Reported search total: 1,786, so 109 rooms are missing. The old reader dropped rooms in seven places: hidden, not joined, other types, missing type or membership, no display name, a conflicting native row, and server-only rooms when the list was skipped as fresh. Modmail, requests and departures explain at most 39. **The cause of the other 70 or more is unconfirmed.** The extension also counts an untyped room with one other person as direct, so type totals can differ slightly.

Logcat tag `TweakboxChatSearch` prints one `directory` line with the full type and status table after each change. It holds counts only. `unexplained` must be 0: every room belongs to a source and to one cell.

## Phone check

1. Read the `directory` log line on the same account and at the same time as the extension. Compare total, type and status. Every difference must map to a count.
2. Force-stop and reopen. The total must stay, with `pages=0` in the log.
3. Open one Hidden, one Request, one Modmail and one Status unknown chat. Nothing may be unhidden, accepted, joined or marked read beyond what Reddit does itself when opening a chat.
4. Open a joined chat that Reddit has dropped from its cache. It must show the person's name as title and a search icon.
5. Compare a chat with a deleted account against the browser extension. Both must show the same old username.
