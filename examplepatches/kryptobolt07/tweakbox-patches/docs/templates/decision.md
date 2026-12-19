# NNNN. <Decision title, as a statement>

- **Status:** `proposed` | `accepted` | `superseded` | `deprecated` | `rejected`
- **Date:** `YYYY-MM-DD`
- **Scope:** `repo` | `<app>` | `<app>/<feature>`
- **Summary:** One sentence (at most 220 characters) stating the decision. It is copied into `docs/decisions/README.md`.
- **Superseded by:** [NNNN](NNNN-slug.md) (only when Status is `superseded`)
- **Related:** [spec](../specs/<app>-<feature>.md), [journal](../journal/YYYY-MM-DD-slug.md), `T-NNN`

Write once. If the decision changes, write a new ADR. Then set this one to `superseded`, fill **Superseded by** and change nothing else. Keep each record focused on a single decision.

## Context

The forces at play: what we know (link to journal evidence), the constraints and what makes this a real choice.

## Options

### A. <Option>

How it works in one or two lines. **Pros:** … **Cons:** … **Cost:** …

### B. <Option>

…

## Decision

The chosen option and the deciding reasons. For `proposed`, the recommendation and what is needed to decide.

## Consequences

What becomes easier or harder, what we commit to maintaining, and the follow-ups (plan items or `T-NNN`).

## Revisit when

The concrete signals that should reopen this decision, such as an app update, a measured limit or a user request.
