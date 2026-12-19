# 0016. Save what Reddit has cached, not only what search downloads

- **Status:** `accepted`
- **Date:** `2026-12-14`
- **Scope:** `reddit/chat-search`
- **Summary:** Copy messages from Reddit's chat cache into the search store by default, so they stay searchable after Reddit trims its cache. A setting limits saving to downloaded messages.
- **Related:** [ADR 0014](0014-reddit-chat-history-saved-by-default.md) and [ADR 0015](0015-reddit-chat-history-on-demand-and-limits.md) (amended: what is saved), [history](../specs/reddit-chat-search/history.md), `T-007`, `T-012`

## Context

The store held only pages that search had downloaded. Reddit trims its own cache at startup: above 35,000 rows in total, a chat with more than 500 can drop to about its newest 300. Messages that only Reddit had were then missing, and search had to download them again.

## Options

| Option | Benefit | Cost |
|---|---|---|
| Save downloads only | Smallest file | Messages disappear with Reddit's cache and are downloaded again |
| Also save Reddit's cache | Nothing seen once is requested again | Those messages are on the device twice, about 240 bytes each |
| Let the user choose, saving everything by default | Both | One more setting |

## Decision

Adopt the third option, as the user asked.

- **Setting:** **Messages to save** in Tweakbox settings → Chat search: **All** (default) or **Downloads only**. The size and age limits apply to all saved messages. Changing to **Downloads only** stops copying. Copies that exist stay until they are cleared or reach a limit.
- **When:** only while the Chats screen or search is visible and search needs nothing. About 1,000 messages per transaction. It sends no request.
- **What is written:** messages that are new, or were edited or got a first reply since they were saved. Chats without changes cost no write. Messages and the positions they prove are saved in one transaction.
- **Memory:** a message that Reddit still has cached is not loaded from the store as well.

## Consequences

- The file grows with what the user reads in Reddit, not only with what they search. 100,000 messages need about 24 MB.
- After **Clear saved messages**, copying starts again while the setting stays on **All**.

## Revisit when

The file size or the first copy on a large account is a problem on a phone.
