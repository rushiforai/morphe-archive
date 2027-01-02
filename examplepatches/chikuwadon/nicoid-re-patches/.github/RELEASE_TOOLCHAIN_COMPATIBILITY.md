# Toolchain audit (2026-12-24)

## Scoped same-major toolchain updates (v2.6.3-dev.7)

Use normal Gradle dependency constraints for the settings/plugin classpath and explicitly owned host Smali/Baksmali and compile-only annotation configurations. The Morphe Patcher-provided runtime and test-runtime graphs are intentionally unchanged. The candidate was screened against actual official JAR linkage descriptors (including inherited API), and the real 180-configuration graph resolved without failures: 22 configuration-module version selections changed across 18 module names. An increased number of selected GAVs can mean independent configurations still retain their parent-selected older versions; it is not an increase in distinct library names.

Align the ASM family; keep protobuf on the compatible 3.25 patch line and SLF4J on 1.7. Do not add force/strict overrides for plugin internals or alter Kotlin/CodeQL analysis compatibility. The standard buildAndroid, dependency inventory, CodeQL and private candidate reproduction are required acceptance gates.

## npm CLI 12.2.3

Node 26.15.1 supports npm 12.2.3. All three release-tool workflows use an isolated installation from the official registry tarball, checked against its fixed SHA-512 digest by `.github/scripts/setup-release-npm.sh` before extraction. This does not add a bundled npm package to the project lock or enable the disabled publishing plugin.

```bash
# Use Node 26.15.1; the script also accepts a locally cached official archive.
bash .github/scripts/setup-release-npm.sh
# Apply the printed PATH change when running outside GitHub Actions.
npm ci --ignore-scripts --strict-peer-deps --allow-git=root --allow-file=root --allow-remote=none
```

The root-only Git and file exceptions are needed for the immutable Morphe changelog and the local fail-closed publication stub. Remote tarball URLs remain denied, and lifecycle scripts and loose peer resolution stay disabled. See [npm 12 breaking changes](https://blog.github.com/changelog/2026-06-09-upcoming-breaking-changes-for-npm-v12/) and [npm ci](https://docs.npmjs.com/cli/v12/commands/npm-ci/). The installed 258 package locations, package-lock SHA-256, and unpublished release-note calculation match the earlier npm 11 baseline before lock normalization. The subsequent npm 12 lock-only update changed only the immutable Morphe changelog transport from SSH to HTTPS (same commit, integrity and package versions); strict installation and dry-run passed again. Do not use `--allow-git=all`, `--allow-file=all`, `--legacy-peer-deps`, or re-enable registry publishing.

The static lockfile and the updated toolchain were rechecked separately from the Android payload. The sandboxed release test uses a temporary local bare Git repository, no publishing plugins or GitHub credentials, and asserts that the original refs are unchanged after semantic-release computes a version and notes. The production release gate is untouched.

- Install the reviewed lock with Node 26.15.1 / pinned npm 12.2.3 and strict peers using the command above. Then run `node .github/scripts/verify-release-npm.cjs`, `node .github/scripts/test-release-toolchain.cjs` and `node .github/scripts/dry-run-release.mjs`.
- The audit found 90 distinct npm names/141 edges where registry latest differs. The 139 edges with current equal to wanted are already at the highest version accepted by that requesting edge/policy. One absent optional peer is not a missing runtime package (`kerberos`); `marked-terminal` accepts marked 18 but its co-consumer semantic-release 26.0.3 requires `^15.0.0`. Keep the compatible lock; do not force majors, install optional peers merely to clear the report, or remove security controls. Repeat `npm outdated --all --long --json` (exit 1 means differences; inspect the JSON for errors); pass the result to `python3 .github/scripts/toolchain-ledger.py npm package-lock.json outdated.json audit-output`.
- The prior npm 11 lock-only experiment found zero package changes. The npm 12 experiment used the same root-only source permissions as `npm ci` and changed only the immutable Git transport; no version, integrity or peer metadata changed. All selected paths, versions, integrity data and peer metadata match. Running in the lock's original top-level directory name (`npm26`) also reproduces the complete lock bytes; otherwise npm changes only that directory-derived root name. Across 258 lock locations, 139 match npm latest, 117 have a newer registry dist-tag, one is the pinned Morphe Git revision and one is the fail-closed local stub. These location counts are not edge counts.
- GitHub's official lock verifier 0.5.1 retains compatibility with the existing generated lock. Local verification covers all 14 workflows; exact tagged Action commits were independently checked against GitHub. `actions/attest` 4.2.1 is kept because the current parent `actions/attest-build-provenance` 4.2.2 pins exactly this SHA. The registry's independent 4.2.2 child must not be substituted in the generated lock. Retain both official verifier modes in CI, including online verification with its normal read-only token.
- Kotlin 2.5.0 is stable but not covered by the current [CodeQL compiler support matrix](https://codeql.github.com/docs/codeql-overview/supported-languages-and-frameworks/) ([upstream issue](https://github.com/github/codeql/issues/23167)). Keep 2.4.21 until the pinned extractor supports 2.5.x and a real traced build passes. Neither fallback extraction nor disabling the Kotlin check is equivalent.
- On a runner with packages:read and the project SDK, `./gradlew --no-daemon --no-configuration-cache -I .github/scripts/toolchain-graph.init.gradle v263DependencyAudit` enumerates project, project-buildscript and settings/plugin classpaths. `NICOID_GRAPH_OUTPUT` selects a report path. Nonresolvable configurations are explicitly distinguished; an unresolved request fails the audit after recording a diagnostic. `python3 .github/scripts/toolchain-ledger.py maven <graph.json> audit-output` compares the selected graph against primary metadata without editing the graph, recording owning edges, stable candidates and source gaps. Do not treat the historical 183-row inventory as this graph.
- The Gradle audit and local release-dry-run jobs run only on the private **validation path** of the existing audit branch. Workflow references remain pinned; no new Action dependency is introduced. Runtime packages, signing, publish permissions, distribution JSON, and historical tool pins are unchanged.

# Private dev.2 compatibility update — 2026-12-24

Node 26.15.1 passed strict installation and release-tool checks with semantic-release 26.0.3. The unused Gradle release plugin was removed because of peer incompatibility. The local npm publication stub remains disabled. Earlier notes below describe previous configurations.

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

## Follow-up — 2026-12-24 (v2.6.3-dev.8 private audit)

- In the separate AGP-owned `androidLintTool` JRE configuration, use ordinary non-forcing constraints for 14 ABI/CLI-tested host-tool groups. Apply the tested Jimfs 1.3.2 update to the settings classpath as well. Do not add or force application/Patcher runtime libraries; keep AGP as the lint owner.
- The candidate lint host classpath was assembled from 65 checksum-verified official JARs; positive and negative lint fixtures passed. Audit CI now tests the actual Gradle-selected lint classpath (preserving artifact order) and requires the normal build, dependency graph, exact MPP reconstruction and CodeQL. This distinguishes the real resolved graph from the local compatibility fixture.
- Kotlin compiler stays within CodeQL-supported versions. Keep the npm strict/root-only supply-chain policy and the verified lock; official dedupe did not change resolved package entries. No release or dev publication is enabled by these changes.

## Follow-up — 2027-01-01 (v2.7.2 development dependency audit)

The settings/plugin classpath now uses a non-forcing, jointly verified
Protobuf 4.37.1 core/util pair and SLF4J API 2.0.20. This supersedes the
previous same-major hold only in this classpath. Leave AGP-owned lint/UTP
(and their own Protobuf selections) and historical pins unchanged; the
Gradle 9.9.4 distribution still supplies the 2.0.17 provider environment.
The real client JARs passed old/new resolution for 297 member references,
non-empty generated-message wire/JSON compatibility, and provider binding.
Keep Kotlin 2.4.21 until official CodeQL supports 2.5 and a traced build
passes. The settings scope does not alter the packaged Android runtime.

The scoped Maven audit covered 189 distinct resolved coordinates and
1,152 configuration rows. Re-evaluate owning SDK/compiler/plugin boundaries
rather than forcing independent configurations to a single version.
All seven directly pinned Actions match their latest official stable
Action release tags; retain the upstream-pinned nested attestation Action.
CodeQL Action versions must not be confused with CodeQL bundle versions.
The npm security fix and strict toolchain checks are documented in
[DEPENDENCY_SECURITY.md](DEPENDENCY_SECURITY.md). Release approval and
immutable-artifact gates remain unchanged.
