# 0005. Where Reddit chat search reads history from

- **Status:** `accepted`
- **Date:** `2026-12-09`
- **Scope:** `reddit/chat-search`
- **Summary:** Search the loaded timeline and the active session’s local cache. Defer network backfill and new persistent storage.
- **Related:** [Reddit dossier](../apps/reddit/README.md#chat), [journal 2026-12-09](../journal/2026-12-09-reddit-preparation-and-chat-stack.md), branch `poc/reddit-chat-search`

## Context

The goal is to search all of a user's Reddit chat history. Facts (see the dossier and the journal):

- The chat homeserver has **no server-side message search**. Reddit Tweaks pages history through Reddit's custom room-events API, caches it per account and searches locally.
- The app's chat runs on Element's Matrix Android SDK, and events persist in a Room (SQLite) database with `event`, `timeline_event` and `chunks` tables. This cache is **broader than the open timeline**, but it covers only history the app has already fetched.
- The open conversation's presentation snapshot already applies edits, redactions and Reddit's visibility rules, and it carries stable event IDs.

## Options

### A. Loaded timeline only (the proof of concept)

Search the open conversation's presentation snapshot. **Pros:** small, offline, no new storage or network, and correct edit and redaction handling for free. **Cons:** one room only, and only messages already scrolled into view.

### B. Query the SDK's local database

Read the app's own event cache across rooms. **Pros:** cross-room and offline, with no new network traffic. **Cons:** coverage is whatever the app happened to fetch. We must reimplement visibility, edit and redaction rules over raw events. The schema is internal and may change between versions.

### C. Own index with server backfill (the extension's model)

Page each room backwards through the app's own session-scoped room service and index events per account. Record which spans are covered, and resume backfill across searches. **Pros:** truly the whole history, matching Reddit Tweaks. **Cons:** the largest surface: background network use, rate limits, storage and its deletion, account separation, and keeping the index in step with edits and redactions.

## Decision

**Accepted 2026-12-13** for stages A and B. This chat searches the presentation snapshot. All chats reads the current session's SDK cache on demand with a visible coverage label. Both indexes live in memory for the duration of search. Stage C remains undecided.

## Consequences

- The UI must always show coverage ("loaded messages" or "cached history"), never imply completeness.
- Stage C needs its own ADR for index storage and account separation.

## Revisit when

The schema or room-events API changes in an app update, or a test on the device shows the SDK cache already holds most history.
