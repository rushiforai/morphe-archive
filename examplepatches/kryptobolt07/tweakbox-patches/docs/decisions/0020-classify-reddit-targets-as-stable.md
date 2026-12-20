# 0020. Classify Reddit app targets as stable

- **Status:** `accepted`
- **Date:** `2026-12-19`
- **Scope:** `reddit`
- **Summary:** Mark the pinned Reddit targets as stable in `COMPATIBILITY_REDDIT` so stable bundles offer them without the experimental-version warning.
- **Related:** [ADR 0004](0004-reddit-version-policy.md), [ADR 0010](0010-reddit-chat-search-index-and-coverage.md) (classification amended), [Reddit dossier](../apps/reddit/README.md)

## Context

The Reddit dossier and several feature specs still described the `2026.50.0` and `2026.49.0` targets as experimental, and ADR 0010 kept Chat Search experimental until its proof gates closed. The stable `main` channel is intended to ship the available Reddit patches without asking users to enable experimental app versions.

## Options

### A. Keep the targets experimental on `main`

Preserves the stricter warning, but keeps every stable Reddit patch behind the experimental-version opt-in.

### B. Classify the pinned targets as stable

Remove the per-target experimental flag while keeping feature-level verification gaps documented in their specs.

## Decision

**B.** Omit `isExperimental` for both `COMPATIBILITY_REDDIT` targets (`2026.50.0` and `2026.49.0`). The stable channel lists them as normal supported versions. This amends the experimental-classification consequence in ADR 0010 for the pinned targets; the remaining verification and storage decisions there stay in force.

## Consequences

- Stable bundle metadata and the generated patch list show `2026.50.0` and `2026.49.0` without the experimental label.
- Stable classification does not claim that every in-progress feature or device check is complete; the specs keep those open items visible.
- Revisit the classification if a pinned target stops matching or needs another compatibility gate.
