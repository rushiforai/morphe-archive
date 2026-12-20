# Archived release notes

Historical record of release-pipeline failures and the pre-2.3.0 Gradle plugin setup. None of
this describes the current build path; current recovery steps live in
[AGENTS.md](../../AGENTS.md#git-and-releases). Kept because the same failure shapes can recur
and the reasoning is easier to re-read than to rediscover.

## Pre-2.3.0 GitHub Packages plugin

Before the 2026-12-12 plugin upgrade, `settings.gradle.kts` used `app.morphe.patches` 2.1.2 from
MorpheApp's GitHub Packages registry. Even public packages there needed authentication: a
`read:packages` PAT (`gpr.user` / `gpr.key`), not just a `gh auth token`. The registry also
refused or timed out intermittently, producing fast "plugin not found" release failures.

The 2.3.0 upgrade renamed the plugin to `software.morphe.patches` on the Gradle Plugin Portal
and moved `morphe-patcher` to Maven Central (matching upstream's "remove the need for a GitHub
token" change). No build token is needed now; a leftover `gpr.*` pair in
`~/.gradle/gradle.properties` is simply unused. Never put credentials in the committed
`gradle.properties`.

## 2026-12-06: rejected notes push

The release job pushes its semantic-release notes ref before publishing. A rejected notes push
(`! [remote rejected] refs/notes/semantic-release-v<version> … (failed)`, no server-side
reason) left the version bump and tag on `dev` but published no GitHub release, `.mpp` asset,
attestation or `patches-bundle.json` commit. A plain re-run then found no release-worthy
commits because the tag was already reachable from the branch. Recovery was to drop the
unpublished tag and re-run, which recomputes the same version from the same commits; the tag
deletion never rewrites branch history, and the re-run can leave two `chore: Release v<version>`
commits on `dev` (do not force-push to tidy them).

## 2026-12-06: push failed after publication

GitHub's git service occasionally answered a push with `remote: Internal Server Error` and
`! [remote rejected] HEAD -> dev (Internal Server Error)`, while the ref sometimes landed
anyway. A release could already be public (tag, release, `.mpp`) when semantic-release aborted
before the `Attest` step; `v1.16.2-dev.3` was published that day with no attestation.

The pipeline was hardened against it: `publish_bundle_json.sh` and `git_push_retry.sh` retry
the metadata push, a push whose ref landed counts as success, the metadata commit cannot fail
the release step, and a `Verify patches-bundle.json` step fails the run if the file is really
missing. An already-published release with a missing attestation or bundle JSON is completed
with the `Release` workflow's repair lane
(`gh workflow run release.yml --ref <branch> -f branch=<branch> -f attest_tag=v<version>`,
where `<branch>` is `dev` for a pre-release and `main` for a stable release); it preserves
`patches-bundle.json` when the branch already carries a newer release.

## 2026-12-06 and 2026-12-12: failure before publication

A third shape died at the first Gradle invocation (`verifyConditions` of
`gradle-semantic-release-plugin`, or the standalone `Verify project compiles` step) because
plugin resolution failed. The log showed:

```text
Plugin [id: 'app.morphe.patches', version: '2.1.2'] was not found in any of the following sources:
  … GitHubPackages(https://maven.pkg.github.com/MorpheApp/registry)
```

Nothing was published — no tag, release, asset or metadata commit. Re-running the failed job
recomputed the same version and went green. It reproduced with `v1.18.0-dev.1` on 2026-12-06
and twice in ten minutes on 2026-12-12 (failing in 15–16 s against ~46 s when resolution
worked), pointing at intermittent registry availability rather than code. After 2.3.0 the
resolution path is the Gradle Plugin Portal and Maven Central; a "plugin not found" failure
should be read against the searched-repositories list, and only one that survives a re-run
points at credentials or a wrong pin.
