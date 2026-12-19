# 0011. Review document scope and extension responsibilities separately from correctness checks

- **Status:** `accepted`
- **Supersedes:** [0006](0006-code-synced-specs-splittable-docs-and-traceability.md)
- **Date:** `2026-12-13`
- **Scope:** `repo`
- **Summary:** Keep generated references, split docs, freshness and traceability. Make size an advisory signal and flag mixed Java responsibilities without a line cap.
- **Related:** [Docs](../README.md), [extension guidance](../guides/patch-conventions.md#extension-responsibilities), [ADR 0008](0008-conditional-guardrails-and-single-owners.md)

## Context

A generated fingerprint table can push a short explanation over a byte limit. Removing verification evidence to fit makes the next change harder to check. The same issue arises in Java. A cohesive calendar control can be longer than a screen that also manages its own database and network access.

## Options

Hard limits are easy to measure and encourage arbitrary file splits. Dropping all feedback makes independent responsibilities easier to miss. A separate review signal gives contributors concrete evidence while leaving judgement about cohesion to the people making the change.

## Decision

Carry forward ADR 0006's code sync, parent and child structure, version and evidence markers, discovery commands and source hygiene. Replace mandatory size limits with [review targets](../README.md#review-prompts) for authored text and the active backlog. Generated tables remain subject to synchronization checks. A split still requires a valid parent, index and links.

Keep patch hooks thin. Review Java extensions for responsibilities that change independently. A file with UI and worker creation deserves a look even if it is short. A longer class can stay intact when its state and behaviour have one owner. The checker gives examples of mixed work and grouped views. It cannot infer intent or detect every unrelated algorithm.

## Consequences

`review` remains visible during verification and never affects exit status. There is no waiver list. Errors and strict warnings retain their existing behaviour. Use a dedicated error for independently verifiable violations such as missing source mappings, duplicate task IDs or stale generated content.

## Revisit when

If a prompt repeatedly points at cohesive code, narrow its evidence or remove it. Add a hard check only when a specific failure can be identified reliably and tested against both valid and invalid fixtures.
