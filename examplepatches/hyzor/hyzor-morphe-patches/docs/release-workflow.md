# Release workflow: local changes from upstream

Our release CI comes from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
`.github/workflows/release.yml` and `.releaserc` diverge on purpose; this page is the merge map for syncing
upstream without losing the local fixes, and holds the [recovery steps](#recovering-a-release). For changes
outside the release workflow, see [upstream-changes.md](upstream-changes.md).

## Local deltas and why

| Area | Upstream template | Local | Why |
|---|---|---|---|
| Repair lane | None | `workflow_dispatch` inputs `attest_tag`/`branch`, `release` job skipped when `attest_tag` is set, and a `repair` job that downloads the existing release asset, attests it if needed, and publishes `patches-bundle.json` | The 2026-12-06 post-publication push failures left releases with missing attestations or bundle metadata; see [release incidents](archive/release-incidents.md). Repair cannot recreate a missing release/asset — that is the failed-before-publishing case, which is fixed by rerunning the failed job. |
| Bundle metadata | `.releaserc` success command commits and pushes `patches-bundle.json` directly | `publish_bundle_json.sh` + `git_push_retry.sh`, plus the workflow's `Verify patches-bundle.json` step | Retries the push, treats a landed ref as success, and keeps a metadata push failure from aborting semantic-release before attestation. The workflow step makes a genuinely missing bundle file red afterwards. |
| Bundle signing | Passes `MORPHE_SIGNING_KEY` to semantic-release; `.releaserc` has `publicKeyPath: morphe-signing.pub` | No signing key env; no `publicKeyPath`; empty `signatureUrlTemplate` | This repo has no Morphe signing secret configured; the bundle is unsigned. Do not copy upstream's signing lines unless a key is set up. |
| Attestation name | `Morphe Patches …` | `Hyzor Patches …` | Repository-specific artifact name. |
| Scope check + Gradle cache | Every push runs semantic-release and (unless it publishes) `Verify project compiles`; no Gradle cache | Triggers only on `dev`/`main` pushes and manual dispatch. A `scope` job runs the write-enabled `release` job only when patch-relevant paths (`patches/**`, `extensions/**`, `gradle/**`, `buildSrc/**`, root `build.gradle.kts`/`settings.gradle.kts`/`gradle.properties`) changed since the last release tag reachable from the pushed commit. `release` fails when it published nothing because the branch moved; the next push retries it. The bundle built by the quality gates is removed first, so only the new version is published and attested. The read-only `verify` job remains for manual dispatches on other refs. Push runs serialize per ref; manual dispatches use their own group. `setup-gradle` caches Gradle, and Gradle retries a 429 for about 30 seconds. | Upstream resolved Maven dependencies (and hit Maven Central 429s) on pushes that release nothing. `setup-java`'s `cache: gradle` keys on `gradle.properties`, which every release commit changes. |
| Backmerge | Fast-forward or merge `main` into `dev` on every main push | Same job, with `!inputs.attest_tag` in the guard and a dependency on `scope`/`release` so it still runs when `release` is skipped | Repair dispatches must not backmerge; skipped `release` runs on main pushes still sync dev. The backmerge job itself came from upstream commit `9518741`. |
| JDK vendor | Temurin | Zulu, in every workflow | Adoptium's API was offline for hours on 2026-12-24, which failed every job at `Setup Java`. |

`open_pull_request.yml` differs only in its pinned checkout without kept credentials, and in how the
PR title is quoted.

## What the release job does

It runs `gradle-semantic-release-plugin`, regenerates `patches-list.json`, the README bundle index and
`PATCHES.md`, commits them with `[skip ci]`, publishes and attests the bundle, commits
`patches-bundle.json` once the asset exists, and backmerges `main` into `dev`. A failed metadata push cannot
abort the job before the attestation; the `Verify patches-bundle.json` step fails the run afterwards
instead.

- `downloadUrlTemplate` uses `${host}` (substituted by `@MorpheApp/changelog`), so the domain follows the
  repository; on GitLab the path becomes
  `https://${host}/${owner}/${repo}/-/releases/v${version}/downloads/patches-${version}.mpp`.
- The `dev` → `main` PR job needs the repository setting *Allow GitHub Actions to create and approve pull
  requests* (Settings → Actions → General → Workflow permissions).
- Creating a non-semver release, such as Chess.com's `chess-engines`, takes GitHub's *Latest* flag from the
  newest bundle release. Move it back with
  `gh api -X PATCH repos/<owner>/<repo>/releases/<id> -f make_latest=true`.

## Recovering a release

`<branch>` is `dev` for a pre-release and `main` for a stable release. Past incidents are in
[archive/release-incidents.md](archive/release-incidents.md).

- **Published without an attestation or `patches-bundle.json`:** run the repair lane, which skips
  semantic-release and only finishes that tag:

  ```bash
  gh workflow run release.yml --ref <branch> -f branch=<branch> -f attest_tag=v<version>
  ```

  It attests the tag's asset only if that digest has no attestation, and writes `patches-bundle.json` only if
  the branch lacks that version or carries an older one. Verify with the asset digest:

  ```bash
  digest="$(gh api repos/<owner>/<repo>/releases/tags/v<version> \
    --jq '.assets[] | select(.name | endswith(".mpp")) | .digest')"
  gh api "repos/<owner>/<repo>/attestations/${digest}" --jq '.attestations | length'
  ```

- **Tag pushed, nothing published (rejected notes push):** drop the unpublished tag and re-run; the next run
  recomputes the same version from the same commits:

  ```bash
  gh release view v<version>                 # 404
  git push origin :refs/tags/v<version> && git tag -d v<version>
  gh workflow run release.yml --ref <branch>
  ```

  Then confirm the release, `.mpp` asset, attestation and `Publish v<version> in patches-bundle.json` commit
  exist. Two `chore: Release v<version>` commits are normal after a re-run; don't force-push to tidy history.

- **Failed before publishing (Gradle/plugin resolution):** nothing was published, so re-run the failed job
  rather than dropping tags or using the repair lane:

  ```bash
  gh run rerun <run-id> --failed
  ```

  If it says "plugin not found", read the searched-repositories list in the log: an outage is transient,
  while a failure that survives a rerun points at a wrong pin.

## Syncing upstream

1. Fetch the upstream `release.yml` and diff it against ours; do the same for `.releaserc`
   and `.github/workflows/open_pull_request.yml`.
2. Take upstream-managed changes (action versions, Java/Node versions, semantic-release
   action, shared job steps) while preserving the local deltas in the table above:
   - the `scope` job and the `release`/`verify` job split, including their `Setup Gradle` steps (not upstream's `cache: 'gradle'`)
   - the simple push `concurrency` group
   - `Verify patches-bundle.json` and the `repair` job + its workflow inputs/guard
   - `!inputs.attest_tag` and the skipped-release result check in the backmerge guard
   - the `Hyzor Patches` attestation name
   - `publish_bundle_json.sh` / `git_push_retry.sh` in `.releaserc`
3. Do not copy upstream's `MORPHE_SIGNING_KEY` / `publicKeyPath` lines unless this repo's
   signing secret and published key are actually configured.
4. Validate before committing:

   ```bash
   go run github.com/rhysd/actionlint/cmd/actionlint@latest .github/workflows/release.yml
   bash -n .github/scripts/git_push_retry.sh
   bash -n .github/scripts/publish_bundle_json.sh
   ```

5. Update this page if a delta is added, dropped, or adopted from upstream.

The release workflow is hand-maintained; the other shared files (`AGENTS.md` fragments,
`.editorconfig` and `.gitattributes`) are rendered from DevNotes with
`python3 "$DEVNOTES_HOME/_shared/sync.py"` and checked with `--check`. This repo's `cubic.yaml` is local, not synced.
