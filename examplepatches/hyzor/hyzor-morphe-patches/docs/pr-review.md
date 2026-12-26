# PR review with CodeRabbit, Claude and Cubic

Changes into `dev` with non-trivial logic get a local CodeRabbit CLI review before their PR opens; small ones don't,
because the allowance is small. Big or risky PRs also get a Claude review, on request. Cubic reviews PRs by itself
while its allowance lasts. How to run and read reviews is in [AGENTS.md](../AGENTS.md#git-and-releases); this page
covers the setup.

## CodeRabbit CLI

- Sign in with `coderabbit auth login`, then check with `coderabbit auth status`. `coderabbit usage`
  shows what is left of the free allowance.
- `-c cubic.yaml` passes this repository's review rules, so they live in one file. Add another file with `-c` to focus a
  single review, such as "look for lost information" on a documentation cut.
- `Invalid organization` (403) or a sign-in that stops at "Loading your account" was fixed on 2026-12-26 by signing in
  again after a few minutes.
- The CodeRabbit GitHub app is installed with automatic reviews turned off, so it only posts a "Review skipped" comment.

## Cubic

- Settings and review rules: `cubic.yaml`. Cubic reads it from `main` only, so a change merged into `dev` takes effect
  with the next `dev` → `main` merge. An invalid file falls back to the settings in Cubic's dashboard.
- Its allowance is small: it ran out in December 2026, and the check then ends as neutral with "AI review line limit
  reached". Usage: *Settings → Usage* in Cubic.
- It only reviews: approving PRs, pushing fixes and writing PR descriptions are turned off.
- Validate a change before committing:

  ```bash
  uvx check-jsonschema --schemafile https://cubic.dev/schema/cubic-repository-config.schema.json cubic.yaml
  ```

## Claude

- `.github/workflows/claude-review.yml` runs when an owner, member or collaborator comments `@claude review` on a PR.
  GitHub runs comment workflows from `main`, so changes to it also wait for the next `dev` → `main` merge.
- It checks out the PR's head, so it refuses fork PRs, and its token can't push.
- Claude has no shell there and can only read the checkout, so text in a PR can't make it leak the job's tokens.
- It runs Opus at high effort, because a CI token otherwise defaults to Sonnet, which found next to nothing. That costs
  more of the plan, so each PR gets one review; `@claude review again` allows another.
- Text after `@claude review` is passed on, so use it to say what to focus on.
- It needs the repository secret `CLAUDE_CODE_OAUTH_TOKEN`, from `claude setup-token`. The token lasts a year and uses
  the plan limits of the account that made it.

## What it replaced

CodeRabbit's automatic reviews on GitHub, because their free allowance was too small; the CLI has its own. PR-Agent with DeepSeek V4.1 Flash 1214 through OpenRouter was slow and
unreliable: some runs used up their output limit without an answer, and one in Taw had none after 9 minutes.
