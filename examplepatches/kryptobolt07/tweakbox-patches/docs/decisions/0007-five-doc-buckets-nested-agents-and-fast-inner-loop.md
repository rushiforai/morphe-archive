# 0007. Collapse docs to five buckets, nest AGENTS.md rules, and separate inner loop

- **Status:** `accepted`
- **Supersedes:** [0001](0001-record-decisions-journal-and-tiered-plans.md)
- **Date:** `2026-12-09`
- **Scope:** `repo`
- **Summary:** Collapse 11 overlapping doc buckets into 5 (specs, app dossiers, TODO, ADRs, optional journal), move domain rules to nested AGENTS.md files, add `brief.mjs` and `apk-slice.mjs`, and keep repo hygiene at commit time.
- **Related:** [ADR 0006](0006-code-synced-specs-splittable-docs-and-traceability.md), [docs/README.md](../README.md)

## Context

Even with code-synced specs and CLIs ([ADR 0006](0006-code-synced-specs-splittable-docs-and-traceability.md)), agents still paid high startup token overhead reading a large root `AGENTS.md` and `SKILL.md`, updated 4–5 overlapping tracking files (`FEATURE-MAP.md`, `feature-catalog.md`, `feature-briefs.md`, `plans/master`, `plans/active`, `TODO.md`) for one feature, and lacked a single-command startup brief or surgical method slicer over `analysis/`.

## Options

### A. Keep 11 doc kinds and root-only instructions

**Cons:** Duplicate status tracking across catalogs, feature maps, master plans, and TODOs; wasted startup tokens on rules irrelevant to the task.

### B. Collapse to 5 buckets, nest domain AGENTS.md files, and isolate commit-time hygiene

Keep only `docs/specs/`, `docs/apps/<app>/`, `docs/TODO.md`, `docs/decisions/`, and optional `docs/journal/`. Move Kotlin/extension/script rules into nested `AGENTS.md` files and add `scripts/brief.mjs` + `scripts/apk-slice.mjs`.

## Decision

**B.** Specifically:

- **Five doc buckets only:** `docs/specs/<app>-<feature>.md` absorbs `feature-briefs.md` and feature plans (starting as a short `brief` and growing into a code-synced spec); `docs/apps/<app>/README.md` absorbs `feature-catalog.md` and `FEATURE-MAP.md` (mapping that app's patches, extensions, and specs); `docs/TODO.md` absorbs `docs/plans/`; `docs/decisions/` and optional `docs/journal/` remain.
- **Progressive startup:** Root `AGENTS.md` holds only universal invariants and a 10-line routing table; `patches/AGENTS.md`, `extensions/AGENTS.md`, and `scripts/AGENTS.md` load only when touched; `reddit-feature-spec/SKILL.md` trims to ~1.5 KB with details in `references/`.
- **Single-call brief & surgical RE:** `npm run brief [feature]` replaces 5+ startup reads in <30 lines; `npm run apk:slice` extracts one decompiled method + callers/callees with inline anchor and `DEAD_END` annotations.
- **Fast inner loop vs. commit gate:** Edit-build-patch iterations run strictly in `./gradlew buildAndroid` and `scripts/patch-apk.sh`; `npm run docs:index && npm run check` runs only at commit/PR time and in CI.

## Consequences

- Agents update only **two files** at session end (the feature spec + `docs/TODO.md`, plus `docs/apps/<app>/README.md` only when adding new patch source paths).
- Supersedes [ADR 0001](0001-record-decisions-journal-and-tiered-plans.md); retains [ADR 0006](0006-code-synced-specs-splittable-docs-and-traceability.md) code-sync, splitting, freshness, and traceability rules.

## Revisit when

After shipping 2–3 real Reddit patches, if real multi-feature work demonstrates a need that `TODO.md` + specs cannot express.
