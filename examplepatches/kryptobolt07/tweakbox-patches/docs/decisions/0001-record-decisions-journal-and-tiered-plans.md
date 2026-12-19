# 0001. Keep decisions, journal and tiered plans as separate, indexed document kinds

- **Status:** `superseded`
- **Superseded by:** [0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md)
- **Date:** `2026-12-09`
- **Scope:** `repo`
- **Summary:** Decisions go to ADRs, session history to a dated journal, app truth to dossiers, and work to master or feature plans; README indexes are generated and `npm run check` verifies them.
- **Related:** [docs/README.md](../README.md), [ADR 0002](0002-sanitized-research-in-git.md)

## Context

The repo had living specs, a TODO list, flat feature plans and local-only `analysis/` notes. A review found four gaps:

1. **No home for decisions.** A choice such as "search cached events or backfill the full history" ended up in a spec's prose, and specs are per feature and get rewritten, so the reasoning was lost.
2. **No committed history.** `analysis/<app>/NOTES.md` is local by design because it holds decompiled code and obfuscated names. When the machine dies or a second person joins, the findings and dead ends are gone and the research has to be repeated.
3. **Specs were unchecked.** `npm run check` verified feature-map paths and plan counts, but a spec could be missing, stale after an app update or never written.
4. **One flat plan tier.** Programmes spanning several features, such as porting Reddit Tweaks, had nowhere to record order and dependencies.

Agents also pay for every token they read. The structure must let them find one fact without loading everything.

## Options

### A. Put everything in specs and plans

No new kinds. **Cons:** keeps all four gaps, and specs grow without bound.

### B. A single wiki-style `docs/notes/` folder

Free-form dated notes. **Pros:** simple. **Cons:** no distinction between current truth, history and decisions; nothing to check; agents must read everything to find anything.

### C. Typed documents with header metadata, generated indexes and checks

Dossier (current truth per app), ADR (decisions), journal (dated evidence), spec (per feature), and master, feature and TODO plan tiers. Each starts with `- **Key:**` bullets including a one-line `Summary`. A script generates README index tables, and `npm run check` validates metadata, indexes, links, vendor-code hygiene, spec coverage, pinned versions and plan tiers.

## Decision

**C.** Each kind answers one question, so a reader goes from index to document in two steps. Generated indexes cannot drift, and the checks make the conventions hold without relying on memory.

## Consequences

- New documents need header bullets and `npm run docs:index`. `npm run check` reports anything missed.
- Specs gained a product half (Part A) so that features can be specced before any code, for example by the `reddit-feature-spec` skill.
- Size budgets (warnings) push history out of specs and into the journal.
- Existing work on other branches must adopt the new templates before merging (`T-007`).

## Revisit when

The indexes grow past roughly 50 rows per kind (split by app), or a second contributor finds the structure confusing.
