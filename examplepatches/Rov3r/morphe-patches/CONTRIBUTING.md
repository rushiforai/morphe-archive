# Contributing and repository security

## Contribution workflow

1. Use a fork for outside contributions; do not give unknown contributors write access.
2. AI agents and contributors should work on feature branches and open pull requests to `dev`.
3. Review the diff, including workflow, dependency, Gradle and AGENTS.md changes. Require the **Build Android patches** check from GitHub Actions and the code owner's review.
4. Promote tested changes from `dev` to `main` through a pull request. Do not approve your own changes with a bot.

See [AGENTS.md](AGENTS.md) for development and testing instructions.

## Repository settings (maintainer)

Before enforcing PRs on both release branches, configure a separate release identity and test it. Semantic-release writes versioned metadata commits and backmerges main to dev; an ordinary GITHUB_TOKEN may be blocked by mandatory PRs or required checks.

- Create an active branch ruleset targeting only `main` and `dev` with **Restrict deletions** and **Block force pushes**, no bypass actors.
- In a separate branch ruleset for those same branches, require a PR, one approval, code owner review, stale approval dismissal, resolved conversations, and the **Build Android patches** check from GitHub Actions. Give only the owner pull-request-only bypass (for owner-authored PRs); do not allow direct pushes by AI or collaborators.
- Leave CodeQL/code scanning requirements disabled until a corresponding workflow is implemented and produces successful results. Do not require linear history or signed commits until release/backmerge compatibility is tested.
- Protect release tags matching `v*` against updates and deletions, without blocking tag creation.
- Set default Actions permissions to read-only, require approval for all outside collaborators' fork workflows, and do not run untrusted code with `pull_request_target`. Do not allow AI or bots to approve reviews.
- Review repository collaborators and remove or avoid write/admin access for untrusted users.

## Release app migration

The Release workflow only runs for main and dev, including manual dispatches. Its
`release` environment must be restricted to only those two branches **before**
adding credentials. Optionally require owner approval for releases if supported.

To preserve automatic semantic-release while protecting branches:

1. Create a private GitHub App installed only on this repository with Contents
   read/write and Metadata read; no organization-wide permissions. Keep its
   private key out of source control.
2. In the branch-restricted `release` environment, configure the variable
   `RELEASE_APP_CLIENT_ID` and secret `RELEASE_APP_PRIVATE_KEY` using the App
   client ID and private key. The workflow uses a short-lived installation token.
3. Grant the App **Always allow** bypass only on the PR/check ruleset, never on
   the independent branch deletion, force-push, or tag integrity rulesets. No
   general GitHub Actions bypass is needed.
4. Validate a normal release and its generated metadata/backmerge using the
   dedicated App; check that the build and release attestations succeed, and
   that an ordinary feature branch cannot publish.
5. Enable mandatory PR and required checks after validation. Until the App is
   configured the release workflow retains its previous GitHub Actions token
   behavior; do not activate conflicting rules.

CI uses an ordinary read-only token, never the release App credential. Fork PR
builds may need repository access to Morphe's GitHub Packages registry; if
dependency resolution fails, investigate package permissions rather than
introducing a privileged secret into fork workflows.

Open the dev-to-main promotion PR manually. Do not grant the general Actions
token permission to create or approve pull requests.
