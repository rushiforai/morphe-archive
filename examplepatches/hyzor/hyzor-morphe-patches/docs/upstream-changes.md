# Changes on top of the Morphe template

This repository was generated from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). This page lists
what we changed or added around the patches themselves, and why. The patches are covered by the
[app handbooks](apps/), and the details of each area by the page linked from it.

Compared with upstream `main` at `14c57f5` (2026-12-14).

## At a glance

| Area | Template | Here |
|---|---|---|
| Checks before merging | None on PRs; every push compiles the project | A CI workflow on every PR into `dev` |
| Release trigger | Every push, on any branch | `dev` and `main` only, and only for patch-relevant changes |
| Failed releases | Rerun by hand | Retried pushes, a repair lane, and a red run when nothing was published |
| Network failures in CI | Defaults | A Gradle cache that survives releases, and longer retries |
| Actions | Version tags (`@v7`) | Pinned to commit hashes |
| Stock APK work | Not covered | Scripts to find, download, check and patch new versions |
| Documentation | README | Agent guide, per-app handbooks, architecture, quality and release pages |

## CI and code quality

Details: [quality.md](quality.md).

- **PR checks (`ci.yml`)**: build, unit tests, ktlint, Android Lint for the extensions, Python tests,
  a generated-docs check, a semantic-release dry run and a dependency review.
- **Workflow and secret checks**: actionlint, zizmor, ShellCheck and gitleaks run in the same workflow.
  CodeQL runs weekly and on pushes to `main`.
- **Stricter Kotlin build**: warnings are errors. ktlint has a baseline for older formatting debt.
- **`verifyBundle`**: opens the built `.mpp` and checks its version, patcher version, DEX and
  extensions. The template already has `checkAndroidApi`, which we keep.
- **`PatchConventionsTest`**: every public patch needs a unique name, a proper description and a
  declared target app.
- **`generate_patches_readme.py --check`**: fails when the generated README index or `PATCHES.md` was
  edited by hand.
- **PR reviews**: the CodeRabbit CLI before PRs with non-trivial changes, Claude on request for big or risky ones, and
  Cubic when it has allowance left ([pr-review.md](pr-review.md)).

## Releases

Details and the upstream merge map: [release-workflow.md](release-workflow.md).

- **Scope check**: the release job is skipped unless patches, extensions or the build changed since the
  last release tag. A docs-only push can therefore still release earlier changes that were left over.
- **Quality gates first**: the release job runs the Gradle checks before it publishes.
- **Repair lane**: finishes a release that was published without its attestation or
  `patches-bundle.json`.
- **Safer metadata push**: `git_push_retry.sh` and `publish_bundle_json.sh` retry, and treat a push
  that landed despite an error as a success.
- **No silent misses**: the job fails when `dev` or `main` moved during the run and nothing was
  published.
- **Apps named for shared changes**: `shared_change_notes.py` adds the apps that a `fix(shared)` commit
  affects to the release notes, because Morphe Manager only offers updates to apps the changelog names.
- **No bundle signing**: the template can sign the bundle with `MORPHE_SIGNING_KEY`. We have no such
  key, so those lines are removed. Bundles are still attested.

## Reliability against other services

- **Gradle cache**: `setup-gradle` replaced `setup-java`'s cache, which we had added earlier. That
  cache's key includes `gradle.properties`, where every release bumps the version, so each release
  started cold and Maven Central answered with `429 Too Many Requests`.
- **Maven Central mirror**: `settings.gradle.kts` downloads from Google's mirror of Central first, also
  ahead of the Gradle plugin portal, which redirects many files to Central. Central itself stays as the
  last fallback, for releases the mirror doesn't have yet.
- **Longer retries**: Gradle tries 6 times over about 30 seconds instead of 3 times over about 3.
  These settings in `gradle.properties` are Gradle internals, so recheck them on a Gradle upgrade.
  The wrapper download also gets 3 retries.
- **Zulu instead of Temurin**: Adoptium's API was offline for hours on 2026-12-24, which failed every
  job that sets up Java. We also build with JDK 27, where the template uses 21.

## Security

- **Pinned actions**: every action is pinned to a commit, and checkouts don't keep their credentials.
- **Least privilege**: the release workflow is read-only by default, and only the jobs that publish
  get write access.
- **Dependency overrides**: `settings.gradle.kts` and `build.gradle.kts` force patched versions of
  libraries that the Android and Morphe plugins pull in. Drop each one when upstream catches up.
- **Signing keys**: `.gitignore` blocks keystores. The key that signs patched APKs lives outside the
  repository.

## Tools for working on patches

| Tool | What it does |
|---|---|
| `tools/check_updates.py` | Lists apps with a newer version on APKMirror, APKPure or Uptodown |
| `tools/download_app.py` | Downloads the stock file that matches the variant used last time |
| `tools/verify_fingerprints.py` | Checks fingerprints against a stock APK without patching it |
| `tools/apply_check.sh` | Applies the bundle with `--validate` and fails if it makes too many classes mutable |
| `tools/check.sh` | Runs the CI checks locally |
| `tools/new-workdir.sh`, `tools/check-device.sh` | Set up a version's work folder; check for a test device |

## Shared patch code

- **Extensions**: the template's single example is replaced by one extension per app that needs it.
- **Helpers**: `dev/hyzor/patches/util/` holds the bytecode helpers that patches share.
- **`spoofCertificateHeaderPatch`**: sends the stock certificate's SHA-1 to Google, so that re-signing
  alone shouldn't stop Firebase push registration
  ([architecture.md](architecture.md#signing-and-what-it-breaks)).

## Template features we don't use

- **AI issue triage** (`issue_triage.yml`): not adopted.
- **Bundle signing**: see [Releases](#releases).
- **Example patch and extension**: removed.

## Possible contributions upstream

These aren't specific to our apps and could help other template users. None has been proposed yet.

- The longer Gradle retries
- `verifyBundle`
- The `--check` mode of `generate_patches_readme.py`
- The retrying metadata push
- Actions pinned to commits

## Keeping this page current

Update it when a change to the build, CI, release flow or tooling moves us further from the template,
or closer to it. When syncing with upstream, follow
[release-workflow.md](release-workflow.md#syncing-upstream) and update the commit named at the top.
