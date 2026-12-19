# 0006. Code-synced specs, splittable docs, freshness markers and CLI discovery

- **Status:** `superseded`
- **Superseded by:** [0011](0011-review-responsibilities-and-document-size.md)
- **Date:** `2026-12-09`
- **Scope:** `repo`
- **Summary:** Derive spec fingerprint/hook tables from Kotlin, support parent-child splits under hard budgets, add `@v` freshness, `[note:]` pointers and journal corrections, and move deep search and anchor checks to CLIs.
- **Related:** [ADR 0001](0001-record-decisions-journal-and-tiered-plans.md), [ADR 0002](0002-sanitized-research-in-git.md), [docs/README.md](../README.md)

## Context

After using the ADR 0001 knowledge base on real Reddit research, an audit surfaced five recurring friction points:

1. **Code/doc drift:** Fingerprints and extension hooks were restated by hand in spec Part B, with nothing checking that they still matched Kotlin sources.
2. **Unsupported size limits:** `doc-budget` was only a warning, and its only suggested fixes (compress detail or move living truth to the journal) hurt quality when an app dossier or feature spec legitimately grew.
3. **Missing traceability & freshness:** Sanitized claims could not point back to local `analysis/` evidence, version-sensitive facts had no freshness marker across pin bumps, and corrected journal entries looked equally authoritative.
4. **Manual anchor re-checks:** Local notes had no consistent per-version layout or schema, and checking anchors across a new APK version was manual.
5. **Sub-document discovery:** Document-level README indexes kept agent context small, but finding a specific fact or anchor still required opening multiple files.

## Options

### A. Keep manual prose tables and soft warnings

**Cons:** Drift, stale claims and bloated single-file docs continue to accumulate.

### B. Heavy metadata everywhere (mandatory `F-NNN` IDs, expanded multi-level README indexes, committed anchor JSON)

**Cons:** High authoring overhead, duplicate generated JSON in git diffs, and larger README files that waste agent context tokens on every session.

### C. Code-first generation, first-class splits, lightweight markers and on-demand CLIs

Derive spec fingerprint/hook tables from Kotlin, support `Parent:` child parts under hard size caps, keep indexes lean, and put search and decompile checks in zero-dependency CLIs.

## Decision

**C.** Specifically:

- **Kotlin is the source of truth for anchors and hooks:** `npm run docs:index` populates `<!-- code-ref:start -->` blocks in specs directly from `Fingerprints.kt` and patch files; `npm run check` (`spec-code-sync`) fails on drift; `npm run anchors -- --json` exports machine-readable anchor data on demand without committing duplicate JSON.
- **First-class parent-child splits under hard budgets:** Dossiers (`docs/apps/<app>/<topic>.md`) and split specs (`docs/specs/<app>-<feature>/README.md` + child `.md` parts) declare `- **Parent:** [README](README.md)`. Hubs stay small (with optional `<!-- parts:start -->` tables), checks aggregate across hub + children, and `doc-budget` is now a hard error.
- **Lightweight traceability & freshness:** Use inline `@v<version>` tags and optional `Verified:` headers (flagged by `fact-freshness` and `docs:find --stale`), sanitized `[note:<topic>]` pointers to local notes, bidirectional journal `Corrects:` / `Corrected by:` headers, and verified `#heading-slug` links in `doc-links`. Mandatory per-bullet `F-NNN` IDs are deliberately declined to avoid authoring and token overhead.
- **Structured local research & CLIs:** Standardize local notes at `analysis/<package>/<version>/notes/<topic>.md` (`npm run analysis:note`), verify anchors across APK versions with `npm run anchors:check`, and search facts/anchors/headings with `npm run docs:find` while keeping committed README indexes lean.

## Consequences

- `npm run check` now enforces budgets, parent-child links, `#heading` anchors, journal corrections, and Kotlin-to-spec sync.
- Legal-boundary hygiene (`vendor-code`) adds stricter deterministic checks (smali member refs, apktool paths, Java class declarations), while human review remains the backstop for paraphrased vendor structure ([ADR 0002](0002-sanitized-research-in-git.md)).

## Revisit when

Kotlin fingerprint DSL changes break the zero-dependency parser, or an app needs automated cross-file duplicate-fact detection beyond linkable single-owner sections.
