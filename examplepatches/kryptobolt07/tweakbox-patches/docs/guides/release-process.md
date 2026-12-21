# Release Process

Releases are produced only by `.github/workflows/release.yml` with semantic-release (`.releaserc`). Nobody creates releases, tags or generated files by hand.

## Branches and channels

| Branch | Channel | Who sees it |
|---|---|---|
| `dev` | Pre-release (`vX.Y.Z-dev.N`) | Morphe Manager users who enable pre-releases for this source |
| `main` | Stable (`vX.Y.Z`) | Everyone who added this source |

This is a solo repository, so changes do not go through pull requests:

- **Patch work** goes to `dev` first, so it ships as a pre-release you can test from Morphe Manager.
- **Exploratory work** (proofs of concept, spikes) goes on a local `poc/<slug>` branch, never `dev`, because every `feat:`/`fix:` on `dev` ships a pre-release. Merge `main` into it to stay current. When its spec and plan are agreed, merge it into `dev` (`git switch dev && git merge --no-ff poc/<slug>`). Push a `poc/` branch only when you want a remote backup; it never triggers a release.
- **Small, safe changes** (docs, tooling, `chore:` fixes, or a fix already verified on `dev`) may be committed straight to `main`. A `feat:` or `fix:` commit on `main` publishes a stable release immediately, so only do that when it is ready for every user.
- **Optional compatibility check.** Before promoting to `main`, offer to test other sources. When requested, use an isolated temporary directory, run Desktop `patch --validate` with the requested bundles and our patches in both orders on supported APKs, check the result and logs, report versions and gaps, then delete the temporary directory. This checks compilation only.
- **Promote `dev` to stable** by merging locally with a plain merge commit (never squash or rebase, which would break semantic-release's history):

  ```bash
  git switch main && git pull --ff-only
  git merge --no-ff dev
  git push origin main
  ```

- **Keep `dev` in sync.** After a stable release, the release workflow back-merges `main` into `dev` and pushes it, so run `git pull` on `dev` before continuing. After a direct `chore:` commit to `main` (which makes no release), merge it yourself: `git switch dev && git merge main && git push`.
- Never force push either branch and never rewrite a release commit; fix a bad release with a new one.

## What triggers a release

| Commit type | Release |
|---|---|
| `feat:` | minor |
| `fix:` (also `perf:`) | patch |
| `chore:` | none |
| `BREAKING CHANGE:` footer | major (avoid; patch sources rarely need it) |

`feat:` and `fix:` subjects appear in `CHANGELOG.md` and the GitHub release notes, so write them for users ("Hide the Shorts button", not "add fingerprint").

## What the workflow does

1. Runs the behavior checks and clears the previous version’s patch build output so the release glob picks up only the new bundle. Then runs semantic-release, which builds the bundle when a release is due. When no release is due (`chore:` commits, other branches), the "Verify project compiles" step runs `./gradlew :patches:buildAndroid` instead, so every push is still compile-checked.
2. Computes the version, updates `gradle.properties`, `CHANGELOG.md`, `patches-list.json`, `patches-bundle.json`, `PATCHES.md` and the README patch table, then commits them as a release commit.
3. Publishes the `.mpp` bundle to a GitHub release with build provenance attestation, and signs it if `MORPHE_SIGNING_KEY` is set.

## One-time repository settings

- None are required. The template's "allow GitHub Actions to create and approve pull requests" setting only served its auto-PR workflow, which this repo removed (the release back-merge pushes directly).
- Optional signing: `./gradlew generateSigningKey`, commit `morphe-signing.pub`, store `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret, keep a backup off-machine, and delete the local key. Never commit the key (`npm run check` fails if it is tracked).
- Optional: `patches-bundle.png` at the repo root for the icon in Morphe Manager.
