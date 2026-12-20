# 0010. Share one local chat index and fetch only verified gaps

- **Status:** `accepted`
- **Date:** `2026-12-14`
- **Scope:** `reddit/chat-search`
- **Summary:** Use one account-scoped SQLite index for chat and global queries. Reuse SDK data first, track verified ranges separately and allow opt-in paging only for provably missing windows.
- **Related:** [ADR 0014](0014-reddit-chat-history-saved-by-default.md) (amends consent, traffic trigger and limits), [ADR 0020](0020-classify-reddit-targets-as-stable.md) (amends experimental classification), [ADR 0005](0005-reddit-chat-search-history-source.md), [search design](../specs/reddit-chat-search/history.md), [Reddit dossier](../apps/reddit/README.md#chat), `T-007`, `T-012`, `T-013`

## Context

The prototype reads loaded messages for one room and a bounded SDK snapshot across rooms. An older locally cached message can appear only in global results. A fixed newest-first cap can also exclude a quiet room entirely. Reddit Tweaks demonstrates local queries and range tracking. The pinned app already has its own per-session Room database and paging machinery. Repeated searches must reuse that work.

## Options

| Option | Benefit | Cost |
|---|---|---|
| Read only the SDK on each search | Minimal extra retention | Repeated joins and parsing, no independent record of gaps, coverage changes as the SDK evicts data |
| Copy whole event payloads and mirror every room | Straightforward local reads | Duplicates sensitive data and network traffic, including content outside the requested scope |
| Incrementally project searchable messages and verified coverage | Bounded working set, shared results, resumable reads | Requires lifecycle hooks, disk controls, visibility reconciliation and proof of paging boundaries |

## Decision

Adopt the third option for stage C following the request for persistent backfill on 2026-12-14. [ADR 0005](0005-reddit-chat-search-history-source.md) covers the earlier offline stages. First converge the two entry points on one local query engine and one definition of a visible event. Share the active session's SDK cache and overlay newer presentation changes. The same room restriction must give identical message results through either entry, at the same revision.

Offer an explicit **Save searchable history on this device** option before writing any additional persistent message data. Explain retention, scope and deletion. **Search older messages** is a separate user action. Opening a field, switching tabs, typing and changing filters do not authorize history traffic. Users can keep local search only. Persist an account's normalized projection in a private, backup-excluded SQLite database owned by the extension. Scope this first implementation to chat search. S2 can reuse the lifecycle rules later. Keep Reddit's database read-only. Store neither session credentials nor raw event payloads in the index.

One coordinator per active account reconciles local changes, shares in-flight requests and persists message updates and progress atomically. Search parameters never define a download job. A verified page benefits all future terms, dates and scopes. Page only within a provably absent interval. A page spanning known data, a lost cursor or unclear scope blocks that interval until local evidence resolves it. Reuse Reddit's session-bound paging service only after its boundaries are verified. No network fallback to unbounded pagination.

## Consequences

- The extension can prevent known redundant reads it schedules. Reddit's independent traffic, a server returning overlapping events or an uncertain response after a crash cannot be guaranteed away. Reconcile before retry, suppress duplicate rows and keep uncertainty visible.
- Store one current visible version, minimal provenance and suppression markers. A local index can outlive the SDK cache. Recheck visibility on resume, redact promptly and expose storage usage, per-chat deletion and delete-all. Deliberate deletion invalidates coverage and stops automatic reimport.
- Incomplete history and stale offline snapshots require clear labels. The design prioritizes local results and conservative coverage over an optimistic completeness claim.
- Keep the patch experimental until the [proof gates](../specs/reddit-chat-search/history.md#proof-gates) establish live paging, lifecycle, cost and result parity. Saving is optional. A session switch closes the old account store. Explicit deletion clears the on-device file.

## Revisit when

The app changes its session lifetime, history scope, cursor rules or cache schema, or measured latency and index size warrant a different storage layout. If no bounded read is possible, retain local search and leave gaps visible.
