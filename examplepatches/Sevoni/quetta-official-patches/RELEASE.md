# Release checklist

This repository is prepared as a standalone Morphe patch bundle. GitHub Actions
create and publish releases; the Morphe Community Patches website only indexes the
repository after a release exists.

## 1. Before pushing to GitHub

- [ ] Push the repository to GitHub (for example `franticg33k/quetta-patches`).
  If the final repository slug differs from the placeholders in `README.md`
  (`xyz-user/xyz-patches`) or from the URLs in `patches/build.gradle.kts`, update them
  or let the first release workflow rewrite the README placeholders automatically.
- [ ] Keep `morphe-signing.key` private: it is ignored by git and must never be committed.
- [ ] Commit `morphe-signing.pub` (public release verification key).
- [ ] Make sure the repository has a `dev` branch if you want the pre-release flow:
  `git branch dev && git push -u origin main dev`.

## 2. GitHub repository settings

1. **Settings → Actions → General → Workflow permissions**
   - Enable **Read and write permissions**.
   - Enable **Allow GitHub Actions to create and approve pull requests** (needed by
     `open_pull_request.yml` and the semantic-release flow).
2. **Settings → Secrets and variables → Actions → New repository secret**
   - Name: `MORPHE_SIGNING_KEY`
   - Value: the entire contents of the local ignored file `morphe-signing.key`
     (copy it, add the secret, then keep a safe backup and delete the local file if
     you do not want it left on disk).
   - Optional: `OPENROUTER_API_KEY` for AI issue triage (`issue_triage.yml`).
     Without it the triage workflow only logs a warning and does not change issues.
3. Optional: enable **Issues** in **Settings → General → Features** so the issue
   templates and triage workflow work.

## 3. First release on GitHub

The workflows use semantic-release (see `.releaserc`):

- Push to `dev` → creates a **pre-release** (`vX.Y.Z-dev.N`) and opens/updates a PR to `main`.
- Push/merge to `main` → creates a **stable release** (`vX.Y.Z`), uploads
  `patches-X.Y.Z.mpp` (and its `.asc` signature when `MORPHE_SIGNING_KEY` is set),
  updates `README.md`, `PATCHES.md`, `patches-list.json`, `patches-bundle.json` and
  `CHANGELOG.md`, and back-merges `main` into `dev`.

First push:

```bash
git remote add origin https://github.com/<owner>/<repo>.git
git push -u origin main
# optional pre-release branch:
git branch dev && git push -u origin dev
```

Watch the **Actions** tab. The `Release` workflow must finish green and create a
GitHub Release with the `.mpp` asset. The `Build pull request` workflow checks that
PR builds compile. Commit messages must use Conventional Commits (`feat:`, `fix:`,
`perf:`, `bump:`, `chore:`), because `chore:` does not create a release.

## 4. Morphe website

After a GitHub Release exists and `patches-bundle.json` has been updated by the
release workflow, submit the repository to the Morphe Community Patches index:

1. Open <https://morphe-patches.software/>.
2. Click **Submit a bundle** and submit the public repository URL
   (`https://github.com/<owner>/<repo>`).
3. Wait until the site indexes the release, then verify the Quetta Browser card and
   the **Add** button work.
4. Users can also add the source directly in Morphe Manager, or via:
   `https://morphe.software/add-source?github=<owner>/<repo>`

Do not submit before the first GitHub Release exists: the index reads
`patches-list.json` / `patches-bundle.json` and the release `.mpp` asset.
