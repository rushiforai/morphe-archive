# PR review with Cubic and Claude

[Cubic](https://www.cubic.dev), a GitHub app, reviews every PR into `dev`. Big or risky PRs also get a Claude review, on
request. How to request and read reviews is in [AGENTS.md](../AGENTS.md#git-and-releases); this page covers the setup.

## Cubic

- Settings and review rules: `cubic.yaml`. Cubic reads it from `main` only, so a change merged into `dev` takes effect
  with the next `dev` → `main` merge. An invalid file falls back to the settings in Cubic's dashboard.
- It is free for public repositories, within an allowance Cubic doesn't publish. Usage: *Settings → Usage* in Cubic.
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
- It needs the repository secret `CLAUDE_CODE_OAUTH_TOKEN`, from `claude setup-token`. The token lasts a year and uses
  the plan limits of the account that made it.

## What it replaced

CodeRabbit's free allowance was too small. PR-Agent with DeepSeek V4.1 Flash 1214 through OpenRouter was slow and
unreliable: some runs used up their output limit without an answer, and one in Taw had none after 9 minutes.
