# 0015. Fetch chat history on demand and offer optional storage limits

- **Status:** `accepted`
- **Date:** `2026-12-14`
- **Scope:** `reddit/chat-search`
- **Summary:** Fetch older chat messages only to satisfy an active search or open room, newest frontier first, with per-search request caps and optional size and age limits in settings.
- **Related:** [ADR 0014](0014-reddit-chat-history-saved-by-default.md) (amended: traffic trigger and optional limits), [ADR 0010](0010-reddit-chat-search-index-and-coverage.md), [history](../specs/reddit-chat-search/history.md), `T-007`, `T-012`

## Context

[ADR 0014](0014-reddit-chat-history-saved-by-default.md) downloaded every chat's history in the background while Chats home or search was visible, with no request cap and no way to cap disk use. On large accounts with hundreds or thousands of chats, pulling history that the user never asked for wastes battery, bandwidth and storage.

## Options

| Option | Benefit | Cost |
|---|---|---|
| Keep background downloading of every chat | Eventually warms the whole account | High idle traffic and storage on large accounts |
| Fetch only on demand, no persistence | Minimal disk use | Re-downloads pages on every search and restart |
| Fetch on demand (whole chat inside a room or `In chat`), save by default with optional size and age limits | Only fetches what the open search needs; never repeats covered spans; user can cap storage | Global searches may pause after a request budget and resume on scroll or tap |

## Decision

Adopt the third option. Saving by default (`Save on this device`, `This session only`, `Off`) and keeping controls in Tweakbox settings from ADR 0014 stay unchanged.

- **Room list vs. history:** Chats home loads only the room list. Room-state and unnamed-direct member-list lookups run only while search is open.
- **On-demand fetching (`ChatDemand`):**
  - Search inside one room, or global search with an `In chat` selection, reads the selected chat(s) completely with no request cap (prioritising any active date window first).
  - Global search with a query or filter reads candidate chats (skipping rooms `ChatQuery.reaches` proves cannot match, and skipping communities unless selected) newest frontier first until enough results for the current page are certain (`step.page.time <= settled`), or until the request cap is reached (300 requests, 100 on metered connections). Typed queries wait ~400 ms before starting requests; a single ASCII letter starts no fetch.
  - Global browsing without a query or filter fetches nothing until the user scrolls to the end, then fetches up to 12 pages per continuation.
  - The Chats tab sets no history demand.
  - Date filters bisect large unread gaps instead of reading every newer page, falling back to linear paging if timestamps are out of order.
  - When capped, search enters `PAUSED`, shows *Searched back to \<date\>* and **Keep searching**, and continues on a tap or a new user scroll.
- **Storage limits (`ChatPreferences`, `ChatStorage`):** optional storage size (`0`, `50`, `100`, `250`, `500`, `1000` MB) and message age (`0`, `30`, `90`, `180`, `365`, `730` days), both `0` (no limit) by default. Pruning deletes oldest messages first across every account's file, shrinks size to 85% of the limit, and removes saved coverage for deleted ranges so later searches can load them again in memory for the session (`ChatHistory.kept`).

## Consequences

- Opening Chats home or browsing global search generates zero message-history requests.
- A search that already fills the visible page stops immediately once every chat's uncovered frontier is older than the last rendered match.
- Deleting messages for a limit forces a later search for that older period to re-fetch them from Reddit, kept in memory only for that session.

## Revisit when

Users want an explicit "Download all history" option in settings, or per-account storage limits.
