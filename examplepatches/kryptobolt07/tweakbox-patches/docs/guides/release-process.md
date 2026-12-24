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
- **Test before pushing.** [Release testing](release-testing.md) is the standard procedure, including the check with other patch sources (`npm run check:sources`).
- **Promote `dev` to stable** by merging locally with a plain merge commit (never squash or rebase, which would break semantic-release's history):

  ```bash
  # Wait for dev's own release run to finish first, so its release commits are part of the merge.
  git switch dev && git pull --ff-only
  git switch main && git pull --ff-only
  git merge --no-ff dev
  git push origin main
  ```

- **Keep `dev` in sync.** After a stable release, the release workflow back-merges `main` into `dev` and pushes it, so run `git pull` on `dev` before continuing. If `dev` had release commits that `main` did not contain, the back-merge stops on the generated files and the run is marked failed although the release itself was published (this happened with v1.8.0). Merge it yourself and keep `main`'s copy of `CHANGELOG.md`, `PATCHES.md`, `README.md`, `gradle.properties`, `patches-bundle.json` and `patches-list.json`. After a direct `chore:` commit to `main` (which makes no release), merge it yourself: `git switch dev && git merge main && git push`.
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
3. Publishes the `.mpp` bundle to a GitHub release with build provenance attestation, signed with `MORPHE_SIGNING_KEY`.

## One-time repository settings

- None are required. The template's "allow GitHub Actions to create and approve pull requests" setting only served its auto-PR workflow, which this repo removed (the release back-merge pushes directly).
- Signing is set up: the `MORPHE_SIGNING_KEY` secret signs the `.mpp` itself (no separate signature file, so `signature_download_url` stays empty) and `morphe-signing.pub` is published as `public_key` in `patches-bundle.json`. To replace the key: `./gradlew generateSigningKey`, commit `morphe-signing.pub`, store `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret, keep a backup off-machine, and delete the local key. Never commit the key (`npm run check` fails if it is tracked).
- Optional: `patches-bundle.png` at the repo root for the icon in Morphe Manager.
