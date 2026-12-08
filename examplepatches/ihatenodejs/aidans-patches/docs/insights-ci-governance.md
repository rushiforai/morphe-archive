# Insights CI and release governance

Status: **proposal, not applied**. This document records the branch-protection,
review-ownership and promotion rules that the Insights work depends on. The
facts under "Current baseline" reflect the checkout; the always-on Insights
verification job and research enforcement described here are part of the
accompanying workflow change. Every repository-setting change below needs a
maintainer with admin access and is listed in the approval matrix. Nothing here
changes a ruleset, required check, merge queue, bypass list, environment or
secret.

Scope: `main`/`dev` integration protection, the aggregate verification check,
research-versus-compatibility status separation, review ownership for
verification policy paths, and research-only publication. Canonical research
rules live in [`../insights/AGENTS.md`](../insights/AGENTS.md); workflow rules
live in [`../.github/AGENTS.md`](../.github/AGENTS.md).

## Current baseline

Observed in the checkout:

- `.github/workflows/apk-lab-tests.yml` runs path-filtered domain jobs
  (`Web Verification`, `Docs & Config Verification`, `Android Verification`,
  `Rust Verification`, `Native Verification`) and aggregates them in the job
  literally named `Test & Build Gate`. That job name is load-bearing: it is the
  required status check below, so renaming it silently disables the merge gate.
- `test-android` (which carries the Insights inventory and Android artifact
  build) only runs when an Android or Insights-inventory path changes. The
  baseline workflow has no always-on Insights job; the accompanying CI change
  adds `verify-insights` and accounts for it in the gate.
- `apk-compatibility.yml` is a separate workflow (`APK Compatibility & Fixture
Automation`) with its own status, independent of the aggregate gate.
- `.github/pull_request_template.md` records research scope and evidence, but
  a template entry is not enforcement or approval.
- `insights/policy/enforcement.json` and the review engine under
  `tools/insights-review/` describe policy and proposals; they do not grant
  publication authority.
- `tools/insights-review/src/promotion-*.ts` and
  `scripts/insights/promotion-*.ts` implement an offline promotion control
  plane: signed reports, a SQLite report/approval ledger, HMAC detection and a
  GitHub dashboard/check/approval adapter. No workflow constructs or runs them,
  and the `Insights Promotion Gate` check, `/insights-approve` command and
  strict up-to-date ruleset are not active. Configuration and disabled
  capabilities are in [`insights-promotion.md`](insights-promotion.md).

Repository settings are **not** verifiable from a checkout. The ruleset names,
required-check list, merge-queue state, bypass actors and environment rules
below must be confirmed in GitHub settings by a maintainer before anyone treats
them as active.

## 1. Required status checks and merge queue

Proposal:

1. Keep `Test & Build Gate` as the single required aggregate check on `main`
   and `dev` (ruleset `Require verification gate`). Do not require individual
   domain jobs, and do not rename the gate job. The gate already fails when a
   selected job is skipped, cancelled, fails, or reports an unexpected status;
   it must also fail when a job runs although no selecting path changed, so an
   always-on Insights job is added to the gate's expected set rather than
   silently tolerated.
2. Make `Test & Build Gate` the required check for merge-queue entries as well,
   so queue-created merge commits are verified exactly like PR tips.
3. Turn on `strict_required_status_checks_policy` for `main` and `dev`: a PR
   must be rebased/merged onto the current base before its green check counts.
   Without this, a PR verified against a stale base can merge over a newer
   contract or schema change.
4. Enable the GitHub merge queue for `main` (and `dev` if maintainers use it
   for integration). Required checks apply to each queue entry; remove
   direct-merge permission for roles that would bypass the queue.

Out-of-repo: items 1–4 are repository ruleset, branch-protection and
merge-queue settings. Approval: repository maintainer/admin. The in-repo half
(exact job name, always-on Insights verification, gate accounting) is owned by
the workflow change and is verified by `bun test scripts/insights` plus the
workflow contract in `.github/AGENTS.md`.

The separate `dev`→`main` promotion gate is not part of `Test & Build Gate` and
is not required today. Its intended protection — strict up-to-date ruleset on
`main` requiring the exact `Insights Promotion Gate` check, with no bypass — is
described in [`insights-promotion.md`](insights-promotion.md) and remains a
proposal until a maintainer applies it and the gate has a runnable production
adapter.

## 2. Separate compatibility and research status

Proposal: compatibility and research stay independently reportable statuses.

- **Patch compatibility** — `apk-compatibility.yml` (its own workflow status).
  Meaning: the built bundle applies to the declared package/version targets and
  fixture checks pass.
- **Research integrity** — the always-on `verify-insights` job inside the
  `Test & Audit Verification Gate` workflow, aggregated by `Test & Build Gate`.
  Meaning: contract tests, schema/inventory checks and changed-target research
  enforcement pass. It makes no artifact claim.

Rules:

- Neither status may be used to claim the other. A green compatibility run is
  not research acceptance, and a green research run is not compatibility or
  artifact verification.
- Both surfaces must be required for their respective paths. Do not fold the
  research job into the compatibility workflow or collapse the compatibility
  status into the aggregate gate; that hides which boundary failed.
- The aggregate gate must not pass a docs-only, metadata-only or unmatched-path
  change by skipping everything. Fail-closed behavior for unmatched paths is
  intentional.

Out-of-repo: whether compatibility is a required check is a ruleset decision.
Approval: repository maintainer/admin. Job names and aggregation logic are
in-repo and reviewed like code.

## 3. Bypass roles

Proposal:

- `release/main` and `release/dev` permit updates only from the release GitHub
  App (`RELEASE_APP_ID`/`RELEASE_APP_PRIVATE_KEY`). That app is the only bypass
  actor on those rulesets and on `Require verification gate`, because the
  release-driven backmerge push must be accepted.
- No human bypass, no admin bypass and no deploy-key collective bypass on
  `main`, `dev` or the release branches. Break-glass access is not a routine
  bypass: if an emergency merge is unavoidable, record it in the incident/PR
  history and follow it with a revert-or-reverify PR.
- Bypass actors do not imply publication authority. The app can promote and
  publish only through `release.yml` and `promote-release.yml`; it must not be
  usable to skip research or compatibility checks selectively.

Out-of-repo: ruleset bypass lists and App installation permissions. Approval:
repository maintainer/admin, with the release-app owner confirming the app
identity and permissions.

## 4. Review ownership (CODEOWNERS-style)

There is no `CODEOWNERS` file today (neither root nor `.github/`). Proposal:
add one and enable **Require review from Code Owners** on `main` and `dev`.
Ownership paths:

- `.github/workflows/**`, `.github/AGENTS.md`: the gate, path filters, required
  job names and release/promotion wiring are enforcement.
- `scripts/insights/**`: inventory enforcement, release gate, validators and
  their tests define what blocks a merge or release.
- `insights/registry/**`: package/provider taxonomy; an edit changes every join
  and every target identity.
- `insights/schema/**`: contract schema and fixtures; backward-compatible edits
  are required.
- `insights/policy/**`: enforcement policy inputs consumed by CI and the review
  engine.
- `tools/insights-review/src/types.ts`, `tools/insights-review/src/taskkey.ts`,
  `tools/insights-review/prompts/**`: frozen wire contracts and prompt bytes are
  review-engine policy inputs.

Ownership is review requirement, not merge authority for the owning team: the
same required checks still apply, and an owner cannot self-approve their own
change. Keep the CODEOWNERS patterns narrow; do not mark the whole repository.

Out-of-repo: enabling Code Owner review is a ruleset setting. Approval:
repository maintainer/admin. The CODEOWNERS file itself is in-repo and goes
through normal review.

## 5. No self-approved exceptions

Proposal:

- The author of a change is never its approving reviewer where enforcement
  policy, schema, registry identity or workflow gates change.
- A "no-impact review" for unrelated changes is not a self-service skip for a
  target/version/variant. It must be an independent, source-bound
  determination, and unresolved items stay unresolved.
- Do not convert a blocking diagnostic to a warning, narrow a check, add a path
  ignore, or add an environment/branch bypass to make a PR pass. Changing
  enforcement is its own reviewed change with the same review ownership.
- A warning-stage inventory output (pre-existing backlog) is not approval and
  must not be cited as authenticated provenance, approved policy, release
  binding or publication eligibility.

Out-of-repo: reviewers and team membership. Approval: repository
maintainer/admin; individual reviewers apply the rule in review.

## 6. Research-only promotion and stable dataset revision

Proposal: research-only changes must reach the public site through a protected
stable path without forcing a patch release, and must never expose unreleased
coverage as stable.

- Separate the dataset revision from the bundle version. A research-only
  promotion publishes a new research revision (commit + digests) while the
  stable bundle version and channel stay unchanged.
- The stable path is protected: promotion runs from a protected branch or an
  environment with required reviewer approval, uses a dedicated least-privilege
  token, and is the only writer of the stable dataset pointer.
- The release gate must validate the manifest `headRevision` against the verified
  commit and rejects a stale or mismatched revision before any publish/deploy
  handoff.
- Deployment of site/Worker stays a separate approval and is not triggered by a
  research commit alone.

**Blocked:** this work package depends on plan 13's site data consumer (a typed,
versioned, sanitized research export) and on a separate deploy-approval step.
It is not implemented in this change. Approval for the eventual stable path
belongs to the maintainers and the deploy owner; the environment/deploy rules
are out-of-repo.

## 7. Approval matrix

- **Required check `Test & Build Gate`, merge queue, strict up-to-date
  checks** — repository rulesets/settings (out-of-repo). Approver:
  maintainer/admin.
- **Compatibility status required for compatibility paths** — repository
  rulesets/settings (out-of-repo). Approver: maintainer/admin.
- **Bypass actor lists; release App as sole release-branch bypass** — rulesets
  and GitHub App settings (out-of-repo). Approver: maintainer/admin plus the
  release-app owner.
- **CODEOWNERS adoption and Code Owner review requirement** — CODEOWNERS file
  (in-repo) plus ruleset (out-of-repo). Approver: maintainer/admin.
- **Review ownership paths and no-self-approval rule** — CODEOWNERS/review
  policy (in-repo). Approver: owning reviewers.
- **Research-only stable promotion and dataset revision** — in-repo workflow
  change plus environment/deploy rules (out-of-repo). Approver:
  maintainer/admin plus the deploy owner, after plan 13.
- **Enforcement-level changes (blocking versus warning)** — in-repo code,
  reviewed. Approver: `scripts/insights/**` owners.

## 8. Acceptance evidence

Before maintainers apply any item, record in the approving PR:

- The exact settings changed (ruleset name, check name, bypass actor, queue
  target) and a screenshot or API response from settings.
- A merge-queue dry run and a PR that changes only `docs/**` still exiting green
  through `Test & Build Gate`, plus a PR that changes a target without research
  failing research verification while compatibility remains independent.
- Confirmation that the job name `Test & Build Gate` did not change.
- For the research-only path, a reproducible dataset revision and a stable
  build with an unchanged bundle version — deferred until plan 13 lands and a
  deploy approval exists.
