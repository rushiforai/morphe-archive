# Release toolchain compatibility notes — 2026-11-16

Scope: **build and GitHub Release tooling only**, no Android application logic or settings changes.

## Updated and verified

- Update `conventional-changelog-conventionalcommits` from 9.3.1 to **10.4.1**.
- The v10 preset expects the current `conventional-changelog-writer` **9.3.0**. The stable `@semantic-release/release-notes-generator` 14.1.1 still uses writer 8 and cannot correctly render v10 release notes; beta v15 is not suitable for a stable-only toolchain. Therefore the project's existing optional fallback notes generator uses the v10 preset and stable v9 writer directly.
- Convert the preset's obsolete `hidden` flags to `effect`. Preserve the manually reviewed release-note files in `.github/release-notes/` as the normal release path and the existing Morphe-compatible heading format.
- Pin `@MorpheApp/changelog` to the current stable `bundle` commit `f3d88b22e0276c44e76907bed292f3cdd96873f9`. The upstream plugin is now ESM-only; release pipeline integration through semantic-release's plugin loader remains supported.
- Preserve the existing `releaseJson` options, download URL and empty signature template.
- Regenerate `package-lock.json` with Node 26 / npm 11, install using `npm ci --ignore-scripts`, and retain the stub that disables npm registry publishing.
- Add a reusable **no-publish** regression smoke test: ESM import, formatted Features/Bug Fixes/Improvements notes, hidden maintenance commits, Morphe release JSON and download URL in a temporary directory. Run it in development, main and release preflight workflows.

## Remaining restriction: semantic-release 26

The stable npm distribution now has `semantic-release@26.0.1` (requires Node >=26.13), while this project uses `gradle-semantic-release-plugin@1.10.3`, whose latest published stable package declares peer `semantic-release: ^24 || ^25`. npm rejects the combination with `ERESOLVE`, even though CI Node 26.13.1 meets the runtime requirement.

**Do not** suppress npm peer checks with `--force`, `--legacy-peer-deps`, or a global npm configuration. Retain **semantic-release@25.0.9** until upstream publishes a compatible stable Gradle plugin or a separately verified, minimally scoped replacement is ready. A dry-run import is not equivalent to testing the full publishing process.

## Follow-up — 2026-12-02 (Dependabot #190)

The proposed 26.0.1 lockfile still retains the 13.1.5 root stub but also resolves a nested `@semantic-release/npm@14.0.0-beta.2`, `npm@12.2.3`, and bundled `minimatch@10.2.5` (GHSA-g3hv-75wg-m249). The proposed lockfile also includes prerelease commit analyzer and release-note generator packages. The Gradle plugin peer dependency remains limited to major versions 24 and 25.

Keep the verified 25.0.9 lockfile; decline this particular incompatible version update rather than disable peer checks, override incompatible upstream APIs, or reintroduce npm publishing dependencies. Reevaluate newer compatible stable releases individually. The npm guard now also checks nested package paths and the local stub's resolved path/version, preventing a nested plugin from bypassing the root stub check. No Android payload or release asset changes.

## Safety

- No automatic release, tag, Issue updates, branch history rewrite or published Release changes.
- Keep existing `.releaserc` approval gates, branch configuration, and release asset policies.
- Only merge these changes into `dev` after the no-publish tests and CI pass.

## Follow-up — 2026-12-04

- Current Gradle D8/R8 dependency moves to 9.5.33; historical checksum-pinned reconstruction scripts remain unchanged.
- v2.4.0-rc.1 already tests Morphe Desktop 2.6.3 (SHA-256 21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628). Older Desktop binaries remain only for historical reproduction and compatibility checks.
- semantic-release 26.0.1 is stable, but its declared dependencies include prerelease analyzer/core/notes packages. The isolated migration script removes the unused Gradle npm plugin from a temporary copy, aligns the fail-closed npm stub metadata to the upstream dependency range, resolves a strict-peer lockfile, and runs the existing guards and no-publish regression tests. It produces candidate manifests only after all checks pass. Do not replace the active release lockfile until the result has been reviewed; no npm publication or release is invoked.

- Follow-up CI correction: remove the stale lock only in the isolated migration workspace before strict resolution. Published v2.4.0 development-branch checks compile source and exercise current D8 separately, then verify the immutable published MPP with its pinned SHA-256; no duplicate delivery artifact or expired RC dependency.

## Follow-up — 2026-12-12

- Stage Patcher 2.9.0, Gradle Actions 6.5.0 and CodeQL Action 4.39.6 for CI verification. Revalidate isolated semantic-release 26.0.2 before changing the active lock. Desktop 2.7.0 and runtime dependency migration require separate candidate verification; historical pins remain intact.

- Update active Gradle distribution to 9.9.4 with the official gradle-distributions release asset SHA-256; retain historical reconstruction pins. CI and wrapper regeneration verification pending.

- JUnit Platform 6.1.3 candidate resolved all three required modules and compiled successfully in run 49087669169. Apply the validated buildscript and project constraints; verify the actual submitted graph on subsequent CI. No runtime JUnit dependency added.
