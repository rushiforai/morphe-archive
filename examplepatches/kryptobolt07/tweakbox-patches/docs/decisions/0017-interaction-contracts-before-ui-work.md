# 0017. Plan an interaction contract before building any user-facing change

- **Status:** `accepted`
- **Date:** `2026-12-15`
- **Scope:** `repo`
- **Summary:** Specs with user-facing code keep an `## Interaction contract` of actions, expected results, resets, budgets and checks, written before the code. Reported surprises become general rules.
- **Related:** [interaction-contract skill](../../.agents/skills/interaction-contract/SKILL.md), [ADR 0008](0008-conditional-guardrails-and-single-owners.md), [verify loop](../guides/verify-loop.md)

## Context

Phone testing kept turning up the same kinds of surprise, each fixed one at a time. Examples: a scroll position that survived a filter change, transitions that felt slow, an indicator that read as part of another control, a host screen flashing during back navigation, and duplicated host controls. Expectations listed what the code should do. Nothing recorded what each user action should do to the state around it, so these decisions were made by accident in the code.

## Options

### A. Keep fixing reports one by one

**Cons:** the same class of bug comes back in the next screen, and each fix needs another phone round trip.

### B. Project-specific checklists of past bugs

**Cons:** they grow without limit, describe symptoms instead of rules, and do not carry over to other projects.

### C. A portable contract skill with a general invariant catalogue, plus a checked spec section

Write a per-feature contract table (action, expected result, resets, keeps, budget, check) before the code. Sweep a general catalogue of interaction rules while writing it. Turn every reported surprise into a general rule plus a row with a check. The skill contains nothing specific to this repository.

## Decision

Option C. The skill lives in `.agents/skills/interaction-contract` and knows nothing about this project. This repository wires it in three places:

- the spec template and the verify loop;
- `npm run check`, which requires `## Interaction contract` (in the spec or one of its parts) once a spec with extension code is `in-progress` or `shipped`, and validates its table;
- the device checklist, which is taken from the table's rows.

## Consequences

- UI work starts with a short table, a few minutes of writing that replaces a round trip of phone testing.
- Motion durations and reset rules get single owners in code, so changes like "make it faster" touch one constant.
- Older specs gained contract sections that cover their current behaviour.
