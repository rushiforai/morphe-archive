# Archived release notes

Why the release pipeline looks the way it does. The current recovery steps are in
[release-workflow.md](../release-workflow.md#recovering-a-release).

- **Pre-2.3.0 plugin registry:** until 2026-12-12 the build used `app.morphe.patches` 2.1.2 from MorpheApp's
  GitHub Packages registry, which needed a `read:packages` PAT (`gpr.user` / `gpr.key`) and refused or timed
  out intermittently. 2.3.0 moved the plugin to the Gradle Plugin Portal and the patcher to Maven Central, so
  no token is needed; a leftover `gpr.*` pair in `~/.gradle/gradle.properties` is unused.
- **2026-12-06, rejected notes push:** semantic-release pushes its notes ref before publishing. GitHub
  rejected it (`! [remote rejected] refs/notes/semantic-release-v<version>`, no reason given), which left the
  version bump and tag on `dev` with nothing published. A plain re-run found no release-worthy commits,
  because the tag was already reachable. Dropping the tag and re-running fixed it.
- **2026-12-06, push failed after publication:** GitHub answered pushes with `Internal Server Error`, although
  the ref sometimes landed. `v1.16.2-dev.3` was published without an attestation because semantic-release
  aborted first. That is why the metadata push retries, treats a landed ref as success and cannot fail the
  release step, and why the repair lane exists.
- **2026-12-06 and 2026-12-12, failure before publication:** plugin resolution from GitHub Packages failed
  (`Plugin [id: 'app.morphe.patches', version: '2.1.2'] was not found`). Nothing was published, and re-running
  the failed job recomputed the same version.
