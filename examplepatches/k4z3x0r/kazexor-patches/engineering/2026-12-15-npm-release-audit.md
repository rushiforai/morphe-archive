# Release dependency audit · 2026-12-15

The previous npm report included 2 high and 24 moderate findings. The affected dependency chain included a bundled npm CLI and the packages `tar`, `glob` and `minimatch`. This project publishes Android bundles on GitHub. It does not publish npm packages.

The release workflow now installs an explicit plugin set around `@semantic-release/core` from the checked-in lockfile. Gradle publication, catalog generation, GitHub assets, optional Morphe public key, release manifest and backmerge remain in the pipeline. CI, the upstream watcher and both release jobs use the same Node version.

## Verification

- On Node 26.15.0, a clean installation including development dependencies audited 195 packages with zero findings. The full npm dependency tree resolved without peer errors.
- The local release tests exercised the configured plugins, notes, release rules, a dry-run prerelease and a backmerge with an extra dev commit in an isolated Git repository.
- The Gradle build, patch catalog generation, API 26 checks and 1,369 JVM tests passed on the development baseline. Regeneration corrected a stale Maps description in the Markdown catalog.
- The [release checklist](../docs/RELEASE_CHECKLIST.md) includes the commands and the policy for audit service failures. CI retains the JSON audit result even on a failing audit.
