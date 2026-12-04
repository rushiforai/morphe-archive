# Instructions for AI coding agents

## Repository workflow

- Read this file and `CHANGELOG.md` before changing patch code, patch metadata, or release workflows.
- Work on the requested branch only. Do not create pull requests unless explicitly requested.
- Do not claim a patch is compatible, built, tested, or working unless the relevant check was actually completed.
- Keep changes scoped to this repository and the user's request.

## Changelog ownership

`CHANGELOG.md` is the source of truth for user-visible changes that have not yet been published.

Whenever you add, modify, or remove a patch:

1. Update the `## Unreleased` section in `CHANGELOG.md` in the same change set.
2. Group entries under a `### App Name` heading.
3. Explain the user-visible behaviour change and its practical effect.
4. Use concise bullets in this format: `- **App Name - Patch name:** What changed and what users will notice.` The bold scope must start with the app's exact Morphe compatibility name (for example `Acode`, `Duolingo`, `Organic Maps`). Morphe matches that scope against the installed app to decide whether to show the "new patches" badge; a scope that names only the patch never matches, so no update badge appears.
5. Record removals and compatibility changes when they affect users.
6. Do not add entries for internal refactoring that has no user-visible effect.
7. Do not invent behaviour, compatibility, or test results.
8. Preserve all existing unreleased entries. Combine duplicates only when they describe the same change.

Do not create release-version headings, move entries out of `Unreleased`, or clear the section. The automated pre-release workflow performs those operations only after a beta release has been successfully created. Stable releases on `main` are managed separately.

## Release channels

- `dev` is the pre-release channel. Its scheduled workflow reads `CHANGELOG.md`, builds and tests the bundle, and publishes a beta when `Unreleased` contains entries.
- `main` is the stable channel. Stable releases are published separately.
- A successful beta publication archives the exact `Unreleased` notes under its generated version and clears the section for the next cycle.

## Morphe pre-release visibility

- Morphe's **Pre-release patches** setting controls whether pre-release bundles are included in the patch list for that source.
- When the setting is enabled, Morphe can show patches from the latest pre-release bundle alongside stable patches. When it is disabled, those pre-release-only patches disappear from the list; this is expected filtering, not a failed upload or deletion.
- In the current catalog, the stable list contains 9 patches and the dev pre-release adds 4 Acode patches, so the visible count changes from 13 to 9 when pre-releases are disabled. Treat these counts as current catalog details, not permanent constants.
- When investigating missing patches, check the source's **Pre-release patches** setting before changing release workflows, bundle metadata, or the website index. Refreshing the list cannot make pre-release patches appear while the setting is disabled.
