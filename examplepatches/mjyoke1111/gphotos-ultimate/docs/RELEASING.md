# Releasing

Two channels, one pipeline. Everything is derived from conventional commits —
nobody edits a version number by hand.

| Branch | Channel | Version shape | Audience |
|---|---|---|---|
| `dev` | `dev` (prerelease) | `v1.1.0-dev.1`, `v1.1.0-dev.2`, … | testers, Morphe Manager prerelease users |
| `main` | `latest` (stable) | `v1.0.0`, `v1.1.0`, `v1.1.1`, … | everyone |

`semantic-release` owns `CHANGELOG.md`, `gradle.properties:version`,
`patches-bundle.json`, `patches-list.json`, `README.md` and `PATCHES.md`. The
only human inputs are commits and the decision to merge `dev` → `main`.

---

## Version policy

Semantic versioning, with the public contract defined as *what the patched app
does and what users have configured*:

| Bump | Trigger | Examples |
|---|---|---|
| **major** | `feat!` / `BREAKING CHANGE:` — patch ids renamed, settings keys renamed or removed, the stock-first contract changes | collapsing two settings sections, changing a preference key path |
| **minor** | `feat`, `bump`, `compat*` scope — new capability, new settings section, new supported Photos version anchor | Backup Health, Storage Rescue, a new Pixel profile |
| **patch** | `fix`, `perf`, `refactor`, `revert`, `release` | binding fixes, timeline query fixes, memory reductions |
| none | `docs`, `chore`, `ci`, `test`, `build` | README, workflows, dependency bumps |

Roadmap anchors:

- **v1.0.0 (shipped)** — first stable: 100% of MGP features + Full-Speed Background Network Engine with scheduler + Backup Health & Pipeline Ledger + Comfort & Cleanup (7 filters) + Flag Snapshots & Diff.
- **v1.1.0 (shipped)** — Full-Speed v2 (`1h`/`3h` Timed Boost + broadcast Stop Boost action + Android 15–16 `onTimeout` hardening), Storage Rescue v1 (read-only dry-run planner), Library Power v1 (smart views, directory-cached Takeout/filename date-drift audit, atomic `manifest_version: 1` JSON export), Flag Snapshots validated clipboard import/export, and Android 6–16 nav-bar insets.
- **v1.2+** — Storage Rescue v2 (active re-encode + verified delete execution), Library Power v2 (live date restore + visual cloud dedup), Backup Health v2, Comfort & Cleanup v2.
- **v2.x** — Automation, Developer mode.
- **v3.x** — Pixelify crossover hook set + companion API.

### Version baseline (completed at v0.9.0)

This repository forked from MGP `v1.19.x`; the upstream tags were pruned before the `v0.9.0` baseline so `semantic-release` now tracks `v0.9.0` → `v0.10.0` → `v0.11.x` → `v1.0.0` → `v1.1.0` cleanly. Never run `git push --tags` from a clone that fetched `upstream` tags.

---

## How a release happens

```
push to dev|main
      │
      ├──────────────► CI (ci.yml) ── regression suites → build .mpp → artifact
      │                        │
      │                        │  check run "Build patch bundle" == success
      ▼                        ▼
Release (release.yml)
      │  0. poll the check runs for this exact SHA; refuse to release if CI is
      │     red (the trigger is the push event, because semantic-release derives
      │     the branch from GITHUB_REF and workflow_run would report the default
      │     branch — i.e. a dev push would be published as a stable release)
      │  1. checkout, fetch tags
      │  2. npm ci, regression suites, ./gradlew :patches:buildAndroid generatePatchesList
      │  3. rm patches/build/libs/*.mpp   (plugin rebuilds with the computed version)
      │  4. npx semantic-release  ← .releaserc
      │       commit-analyzer      → next version
      │       release-notes        → sections users read in Manager
      │       @MorpheApp/changelog → patches-bundle.json version + download URL
      │       gradle plugin        → gradle.properties version, builds .mpp
      │       exec prepareCmd      → normalize_changelog.py, generatePatchesList,
      │                              patches-list.json version, README.md + PATCHES.md
      │       git                  → "chore(release): vX [skip ci]"
      │       github               → attaches patches-<version>.mpp
      │  5. verify the .mpp asset exists, publish SHA256SUMS, attest provenance
      │  6. purge jsDelivr for the branch
      ▼
Morphe Manager picks up the new version from patches-bundle.json
```

The `[skip ci]` marker on the release commit stops the loop: GitHub skips both
workflows for it, so no second CI run and no second release are produced.

### Manual runs

- Full ad-hoc bundle build without releasing: **Actions → Build Patches (manual)** (`build.yml`).
- Preview the next version: **Actions → Release → Run workflow**, `bump=auto`, `dry_run=true`.
- Force a bump: same form with `bump=patch|minor|major`. This creates an empty
  forcing commit; it does **not** rewrite tags or git notes.

---

## Release checklist

### Before merging `dev` → `main`

- [ ] CI green on `dev` at the commit you intend to promote.
- [ ] `v1.x.y-dev.N` prerelease installed from Morphe Manager on a real device or emulator.
- [ ] Patched APK smoke test: sign-in, original-quality upload, timeline opens, Morphe Settings opens.
- [ ] Stock-first audit: fresh install with default profile only spoofs identity — every
      Ultimate section reads OFF in Morphe Settings.
- [ ] Toggles survive an in-place update from the previous prerelease (no reset of preferences).
- [ ] `docs/specs/` matches shipped behaviour; roadmap table in `README.md` still accurate.
- [ ] Any new upstream code credited in `ATTRIBUTION.md` with licence.

### After the release workflow finishes

- [ ] Release page shows `patches-<version>.mpp`, `SHA256SUMS`, and attestation.
- [ ] `patches-bundle.json` on the branch reports the new version and a resolvable
      `download_url` (`https://github.com/<owner>/<repo>/releases/download/v<version>/patches-<version>.mpp`).
- [ ] `patches-list.json` version matches; `README.md` and `PATCHES.md` regenerated in the
      same `chore(release)` commit.
- [ ] jsDelivr serves the new `patches-bundle.json` (cache purge step, or `?v=<version>` check).
- [ ] **Manager discovery check:** Morphe Manager → Google Photos shows the new version and,
      after patching, the patch list matches `PATCHES.md`. If the "Update" badge is missing,
      the release-note bullets are unscoped — re-run `normalize_changelog.py`.

---

## Rollback

Prefer moving forward; roll back only for a broken release (bad `.mpp`, app crash on
patch, wrong version in Manager).

1. **Mark it dead.** Edit the GitHub release: untick "latest", set it to a prerelease,
   and note why. This stops new users from pulling it.
2. **Delete the tag and release** when the artifact itself is unusable:

   ```bash
   gh release delete vX.Y.Z --yes --cleanup-tag
   ```

3. **Revert the release commit** on the branch so the tree matches the previous version:

   ```bash
   git revert --no-edit <chore(release) sha>
   git push origin <branch>
   ```

4. **Re-release.** The revert commit is a `revert:` type → patch bump, so the workflow
   publishes `vX.Y.Z+1` (or `vX.Y.Z-dev.N+1`) with a corrected artifact. Never reuse a
   deleted tag: Manager caches by tag and will serve the broken bundle.
5. **Purge the CDN** so the reverted manifest is visible immediately:

   ```bash
   curl -fsS "https://purge.jsdelivr.net/gh/<owner>/<repo>@<branch>/patches-bundle.json"
   ```

6. **Tell users** in the release notes of the replacement build: what broke, what to
   re-toggle, and whether a clean re-patch is required.

---

## Failure playbook

| Symptom | Cause | Fix |
|---|---|---|
| `semantic-release` publishes nothing on a push that had commits | commit types are all non-releasing (`docs`, `ci`, `chore`) | expected; use `bump=` dispatch or a real `fix`/`feat` commit |
| Release job fails at `Wait for CI on this commit` | CI concluded red/cancelled for that SHA, or the check name changed | fix CI and push a new commit; if the job was renamed, update the selector in `release.yml` |
| `Could not resolve app.morphe:morphe-patcher` | missing/expired `GITHUB_TOKEN` with `read:packages` | check repository secret and `permissions.packages` |
| `no .mpp asset on vX.Y.Z` | build succeeded but the plugin's post-version build failed | rerun the job; check the `Clean intermediate build files` step ran before release |
| `npm ci` fails on the lockfile | `package-lock.json` out of sync | `npm install` locally, commit the lockfile, then re-push |
| Manager shows no update | `patches-bundle.json` stale on the CDN, or bullets unscoped | purge jsDelivr; run `normalize_changelog.py` |
| Two releases for one merge | `[skip ci]` removed from the release commit message in `.releaserc` | restore it |
