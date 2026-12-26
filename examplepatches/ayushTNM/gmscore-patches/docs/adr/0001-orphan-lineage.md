# Start a new orphan history for the patches-only project

The repository restarts from a parentless commit built from an allowlisted Morphe patches template snapshot
(license and notice, the Gradle wrapper, build and settings scripts, `gradle.properties`, the version catalog,
`.editorconfig` and `.gitignore`; no source code), instead of continuing the earlier `main` and `dev`
histories. Those histories mixed prototype code and APK-era work that this project must not reuse; a clean root
makes the allowlist reviewable and keeps old code out of the build. Both old histories are kept as local
`legacy/main` and `legacy/dev` branches with their tags and licenses, and the local version restarts at `1.0.0`.
Tags are plain, such as `v1.0.0-beta.1`. The old project only used `v1.0.0-dev.1` to `dev.3`, so nothing collides.

## Consequences

- No pull request can cross the two histories.
- `main` starts with the first beta as a single commit. The old `main` moves to `legacy/main`; the old `dev` stays.
