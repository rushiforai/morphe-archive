# Protect main

The owner must create this ruleset in Settings > Rules > Rulesets. The connected GitHub integration does not have repository-administration permission.

## Recommended ruleset

- Name: Protect main
- Enforcement status: Active
- Bypass list: Empty
- Target branch: Include pattern `main`

Enable:
- **Restrict deletions**
- **Block force pushes**
- **Require linear history**

Leave disabled:
- **Require a pull request before merging** — changes are committed directly to main.
- **Require status checks to pass** — CI runs after direct pushes; requiring pre-update checks conflicts with the direct-to-main workflow.
- **Restrict updates** — this would prevent normal direct updates unless the actor had bypass permission.
- **Restrict creations**
- **Require deployments**
- **Require signed commits** — only enable if all direct commits will be signed and verified.
- **Require code scanning results**, **code quality results**, and **minimum code coverage** — these are not configured as reliable pre-update gates.

This protects main from accidental deletion and force pushes while preserving direct commits. CI and CodeQL still run after pushes and report failures, but do not block a direct push under this setup.
