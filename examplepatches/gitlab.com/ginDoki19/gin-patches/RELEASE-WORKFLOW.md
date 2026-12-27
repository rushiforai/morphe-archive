# GitLab Release Workflow

This guide explains how to push changes to `dev`, publish a dev release when you are ready, and promote those changes to a stable release on `main`.

The current pipeline settings and repository history are the source of truth. Check them before releasing, because variables, branch rules, and scripts can change. Never share tokens or secret values.

## The simple idea

1. **Work and test:** push changes to `dev` with releases off. GitLab builds the project but does not publish a release.
2. **Release dev:** when ready, turn on the master and dev release switches, then push an empty trigger commit. The new push pipeline can publish the accumulated changes as a dev prerelease.
3. **Release stable:** when the dev release is satisfactory, create and merge a `dev` to `main` merge request with the master and stable switches on. The merge pipeline can publish a stable release.

A variable change **does not start a pipeline** and does not add a release job to an existing pipeline. Set the switches **before** the push that should trigger the release.

## The three release switches

Find these under **Settings > CI/CD > Variables**. Keep them protected. Enter `true` or `false` in lowercase.

| Variable | What it does |
| --- | --- |
| `GIN_RELEASES_ENABLED` | Master switch for release jobs in the current CI configuration. |
| `ENABLE_DEV_RELEASE` | Allows dev releases from protected `dev` when the master switch is also on. |
| `ENABLE_SEMANTIC_RELEASE` | Allows stable releases from protected `main` when the master switch is also on and the merge is eligible. |

### Recommended settings for each situation

| Situation | `GIN_RELEASES_ENABLED` | `ENABLE_DEV_RELEASE` | `ENABLE_SEMANTIC_RELEASE` |
| --- | --- | --- | --- |
| Push and test without publishing | `false` | `false` | `false` |
| Publish a dev release | `true` | `true` | `false` |
| Publish a stable release | `true` | `false` | `true` |
| Automatically release on qualifying dev pushes and eligible main merges | `true` | `true` | `true` |

The table gives clear, deliberate choices; it does not claim these are the variables' current values. Check the actual project and inherited settings, including higher-precedence overrides. With the master switch off, the release jobs it controls are not added to **new** pipelines, but already-created jobs are not automatically canceled.

## 1. Push changes without publishing

Use this when you want to work on `dev` but are not ready for a release.

1. Set all three variables to `false` using the first row of the table.
2. In your local repository, check for unfinished changes:

   ```powershell
   git status
   ```

3. If appropriate, switch to `dev` and update it. Stop if Git reports a conflict or cannot fast-forward; do not force it.

   ```powershell
   git switch dev
   git pull --ff-only
   ```

4. Make and review your changes, then commit and push them to `dev`:

   ```powershell
   git add <files>
   git commit -m "your commit message"
   git push origin dev
   ```

   Replace `<files>` and the message with your actual changes. Do not commit APKs, built bundles, credentials, or local machine settings.
5. Check the push pipeline. `build_bundle` runs tests, builds the bundle, generates the catalog, and compares it with the committed catalog. With the release gates off and no higher-precedence override, the release job is not added.

The changes are now in the `dev` branch even though there is no new dev release. You can make more build-only pushes before deciding to publish.

## 2. Publish a dev release with an empty trigger commit

Use this when your changes are already on `dev` and you are ready to publish them.

1. Wait for any earlier pipelines to finish. Confirm `dev` is protected and the runner is available.
2. Set the variables to the **Publish a dev release** row:

   ```text
   GIN_RELEASES_ENABLED=true
   ENABLE_DEV_RELEASE=true
   ENABLE_SEMANTIC_RELEASE=false
   ```

3. In your local repository, check your work and update `dev`:

   ```powershell
   git status
   git switch dev
   git pull --ff-only
   ```

   Stop if you have changes you do not understand, the branch cannot be switched, or the pull fails. Do not force the update.
4. Create the empty commit and push it:

   ```powershell
   git commit --allow-empty -m "chore: trigger dev release"
   git push origin dev
   ```

   The empty commit changes no files. Its push creates the new pipeline that can publish a release; the release calculation also considers earlier unreleased commits.
5. In GitLab, open the new **dev push pipeline**. The `build_bundle` job runs first. If it succeeds, `semantic_release` can prepare, tag, and publish the prerelease.
6. Check that both jobs succeeded, then inspect the release page, tag, and bundle link. Test the published bundle on relevant apps and devices when appropriate.
7. After the job finishes, pull `dev` again before doing more work. Release automation can push a version commit. If you want later pushes to be build-only, turn the master and dev switches off again.

The custom analyzer gives any nonempty unreleased commit range a patch release at minimum. An empty trigger commit is therefore still a commit that can cause a release, even if there were no other new changes. Use it only when you intend to publish. GitLab determines the actual next version from its own tags and history.

### Alternative: release as part of a normal push

You do not have to use an empty commit. Set the master and dev switches to `true` **before** pushing a normal change to `dev`, and that push can trigger the dev release. With these switches left on, later qualifying pushes can also publish releases, including documentation-only pushes.

## 3. Publish a stable release from dev

Use this after the dev release is satisfactory and you are ready to promote the changes to `main`.

1. Create a same-project merge request from **`dev` to `main`**. Review the changes and wait for the merge-request pipeline.
2. Preserve the tested history: leave **Squash commits** unchecked unless you deliberately choose another workflow.
3. Before merging, set the variables to the **Publish a stable release** row:

   ```text
   GIN_RELEASES_ENABLED=true
   ENABLE_DEV_RELEASE=false
   ENABLE_SEMANTIC_RELEASE=true
   ```

4. Confirm `main` is protected, then merge the request. The resulting **main push pipeline** builds and tests the merge result.
5. The stable release job verifies that its exact commit is an eligible merged `dev` to `main` request before publishing. Unlike the dev procedure, a later empty commit is **not** a substitute for the merge-triggered push. A manually started pipeline does not satisfy the current push rule either.
6. Check the release job, stable tag, release page, and package link. The job also attempts to backmerge the release changes into `dev`. Check that the job completed and pull the updated `dev` before starting more work.
7. If you do not want automatic future releases, turn the master and stable switches off again after the job finishes.

## Things to watch for

- **Integration branches:** while `GIN_RELEASES_ENABLED=true`, eligible pushes to protected `integration/dev` and `integration/main` can trigger integration releases even if the dev and stable switches are false. Avoid unintended pushes to them.
- **Overlapping pushes:** wait for a release job to finish before pushing again. The job checks that its pipeline commit is still the branch head, so a newer push can prevent an older job from publishing.
- **Build versus release:** a green build and its temporary job artifacts are not the same as a published release. The release bundle is rebuilt during preparation. A successful build also does not prove device behavior.
- **Permissions:** the protected branch rules, triggering user's permissions, job-token repository push setting, tag rules, and package/release permissions all matter. A successful build alone does not verify publication permissions.
- **Security:** a shell runner executes job code on the runner machine. Restrict untrusted pipelines and protect credentials. Never share job tokens, passwords, or other secrets in logs or screenshots.

## If a release fails

Do not immediately retry, delete a tag, or republish. A failed job might already have created part of the release.

1. Find the first error and last completed step in the job log.
2. Check the `dev` and `main` branch heads and the intended tag.
3. Check the release page and generic package registry for the intended version and bundle.
4. Check whether the release commit or backmerge was completed, and whether another pipeline moved the branch.
5. Resolve the actual state deliberately before retrying. Ask for help if anything is unclear.

## How the repository calculates and prepares releases

`tools/semantic-analyzer.cjs` selects a major release for a breaking-change marker, a minor release for a `feat:` commit, and a patch release for any other nonempty commit range. Semantic-release also considers the branch, existing GitLab tags, channels, and version constraints. GitLab versions are independent of GitHub release numbers.

`tools/semantic_prepare.py` updates the version, generates and checks the catalog and bundle, prepares release metadata, and refreshes the README catalog. `tools/run_release.cjs` configures semantic-release, the GitLab package asset, and backmerge. The release process can commit changed generated files such as `gradle.properties`, `patches-list.json`, `patches-bundle.json`, and `README.md` when applicable.

## Where to look when checking the workflow

- `.gitlab-ci.yml`: branch rules, pipeline source, variables, build job, and release job.
- `tools/run_release.cjs`: release branches, plugins, package asset, and backmerge.
- `tools/semantic-analyzer.cjs`: release-type decisions.
- `tools/eligible_merge.py`: stable merge eligibility.
- `tools/semantic_prepare.py`: release version and generated-file preparation.
- `gradle.properties`, `patches-list.json`, `patches-bundle.json`, and `README.md`: version and release metadata.
- GitLab **Build > Pipelines**, **Code > Tags**, **Deploy > Releases**, and **Deploy > Package registry**: job and publication state. Labels can vary between GitLab versions.
