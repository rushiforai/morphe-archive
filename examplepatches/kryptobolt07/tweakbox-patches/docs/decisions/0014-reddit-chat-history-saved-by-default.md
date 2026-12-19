# 0014. Save chat search history by default and load it without a button

- **Status:** `accepted`
- **Date:** `2026-12-14`
- **Scope:** `reddit/chat-search`
- **Summary:** Search downloads older messages by itself while it is on screen and saves them on the device unless the user picks session-only or off in Tweakbox settings. Saved history has no size cap.
- **Related:** [ADR 0010](0010-reddit-chat-search-index-and-coverage.md) (amended: consent, traffic trigger and limits), [ADR 0015](0015-reddit-chat-history-on-demand-and-limits.md) (amends traffic trigger and adds optional limits), [history](../specs/reddit-chat-search/history.md), `T-007`, `T-009`, `T-012`

## Context

[ADR 0010](0010-reddit-chat-search-index-and-coverage.md) asked before saving anything and started a download only after **Search older messages**. On the phone, the user found both controls out of place in a search screen, could not tell whether a search was still incomplete, and did not want the file capped at 64 MiB. They asked for persistent storage by default, with session-only and off as choices in settings.

## Options

| Option | Benefit | Cost |
|---|---|---|
| Keep consent and the button inside search | No traffic or storage without a tap | Confusing, results look complete when they are not |
| Load by itself, keep in memory only | Nothing on disk | Downloads everything again after each restart |
| Load by itself and save by default, with choices in settings | Complete results over time, no repeated downloads | Message text is stored twice on the device, needs clear deletion |

## Decision

Adopt the third option. The index, shared reader, gap tracking and session isolation of ADR 0010 stay.

- **Setting:** **Save on this device** (default), **This session only**, **Off**. It applies to every account on the device. Off sends no request of its own and stores nothing. Leaving the default deletes the saved files after a confirmation.
- **Traffic:** one request at a time, only while the Chats screen or search is visible. On metered connections, only while search is open. Chats named by the current search come first. Community rooms load only when selected.
- **Size:** no cap on the file. Saving stops when less than 200 MiB is free. Memory stays bounded. Older rows are searched in SQLite.
- **Overview and deletion:** Tweakbox settings show message count, chats, oldest message and space used, and delete every account's files.

## Consequences

- Opening search now authorizes history traffic, including while typing. Search words still never leave the device.
- The file is private to Reddit's app storage and excluded from backups, but it is not encrypted separately. Someone with access to the unlocked app data can read it, as with Reddit's own chat database.
- Per-chat deletion is gone. Clearing is all or nothing.

## Revisit when

Reddit throttles these requests for normal accounts, a saved file becomes large enough to slow a search noticeably, or a user needs different choices per account.
