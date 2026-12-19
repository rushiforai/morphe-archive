# 0008. Use conditional spec sections, single-owner guardrails, and brief surfacing

- **Status:** `accepted`
- **Date:** `2026-12-09`
- **Scope:** `repo`
- **Summary:** Keep dead ends and multi-step execution plans as conditional, single-owner spec sections validated when present and surfaced by `npm run brief`, rejecting plan tiers and empty headings.
- **Related:** [ADR 0006](0006-code-synced-specs-splittable-docs-and-traceability.md), [ADR 0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md), [docs/README.md](../README.md)

## Context

[ADR 0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md) collapsed 11 overlapping doc buckets into 5 and added `npm run brief` so agents start each session in one call. Three practical gaps remained for multi-session patch work:

1. **Rejected approaches were easy to repeat:** Local `DEAD_END:` notes existed only on one machine, while committed specs had no dedicated place to record ruled-out approaches with `@v<version>` freshness tags.
2. **Multi-step feature progress had no structured step list:** Deleting `docs/plans/` removed duplicate progress tracking, but a 3+ step feature still benefits from ordered, verifiable tasks—without reintroducing separate plan files or duplicating status across `TODO.md` and `Expectations`.
3. **ADR numbering and references could silently drift:** Nothing blocked duplicate 4-digit ADR prefixes, dangling `ADR NNNN` citations, or one-sided `Supersedes` / `Superseded by` headers.

## Options

### A. Reintroduce tiered plan files and mandatory template sections

Bring back `docs/plans/` and require `## Dead ends` and `## Execution plan` on every spec. **Cons:** Reintroduces multi-file sync bloat rejected in [ADR 0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md) and fills small specs with empty boilerplate headings.

### B. Keep everything prose-only with no checker or brief integration

Leave dead ends and task order to convention. **Cons:** Rejected approaches stay buried in long docs and get re-tried across sessions; stale steps linger even after a spec is marked `shipped`.

### C. Conditional sections, single owners, strict checks when present, and `brief` surfacing

Make `## Dead ends` and `## Execution plan` optional in specs (`spec` and `specPart`), validate them strictly when present, forbid `## Execution plan` outside specs, enforce ADR uniqueness and scoped references, and surface both dead ends and the next step directly in `npm run brief`.

## Decision

**C.** Specifically:

- **Conditional capture over mandatory headings:** Omit `## Dead ends` and `## Execution plan` when not needed (small specs under 3 steps stay lean). If `## Dead ends` is present, it must contain real content after stripping HTML comments (`dead-ends-empty`).
- **Single owner per fact:** Feature-specific dead ends live in the spec's `## Dead ends` (app-wide ones in the dossier's `## Pitfalls`); step status for 3+ step features lives only in the spec's `## Execution plan` (`exec-plan-place` rejects it in journals, decisions, and dossiers); `docs/TODO.md` stays one line per feature; `## Expectations` stays behavioural.
- **`@v<version>` tagging on dead ends:** Tag rejected approaches with `@v<version>` so `fact-freshness` and `docs:find --stale` flag dead ends worth re-checking after an app version bump.
- **`brief` as the enforcement lever:** `npm run brief <feature>` scans the spec and any `Parent:` child parts, surfaces up to 2 dead ends (spec prioritized over local `DEAD_END:` notes) and the `Plan:` progress + next `doing`/`todo` step (excluding `dropped` from total), keeping startup output within 30 lines.
- **ADR integrity:** Enforce unique 4-digit ADR prefixes (`adr-number`), bidirectional `Supersedes` ↔ `Superseded by`, and scoped `adr-ref` checks (only metadata fields, `[NNNN](...)` links, and explicit `ADR NNNN` mentions—never bare 4-digit years).

We explicitly reject reintroducing separate plan tiers (`docs/plans/`) or mandatory empty headings.

## Consequences

- Agents immediately see prior dead ends and the exact next verifiable step from `npm run brief <feature>` without loading whole specs.
- `shipped` specs cannot leave open `todo`/`doing` rows in their `## Execution plan` (`exec-plan-shipped-open`), even when split into a child `specPart`.
- Refines [ADR 0006](0006-code-synced-specs-splittable-docs-and-traceability.md) and [ADR 0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md) without superseding either.

## Revisit when

After shipping 2–3 multi-step Reddit patches, if `## Execution plan` tables regularly exceed the 12 KB spec budget even with `Parent:` splits or if dead-end noise crowds out `brief` output.
