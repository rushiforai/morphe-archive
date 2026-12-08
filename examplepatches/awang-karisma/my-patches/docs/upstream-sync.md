# Upstream Template Sync

This repository was created from [`morpheapp/morphe-patches-template`](https://github.com/morpheapp/morphe-patches-template) as a detached GitHub template copy (`main` and `upstream/main` have no common Git ancestor).

Only track **`upstream/main`** (stable template state). Do **not** merge `upstream/dev`.

## Current Upstream Base

- **Remote:** `upstream` → `https://github.com/morpheapp/morphe-patches-template`
- **Branch:** `upstream/main`
- **Commit:** `2ec9a267f653095ecc41b9058766f904ad86c51e` (`2026-12-01` — `chore: Merge branch 'dev' to 'main' (#104)`)
- **Matches local root:** `8301695` (`Initial commit` on `main`)

*(Update the commit SHA above whenever you finish an upstream sync.)*

## One-Time Remote Check

Ensure `upstream` exists (optional: restrict fetch to `main` only):

```bash
git remote -v
# If missing:
# git remote add upstream https://github.com/morpheapp/morphe-patches-template
# Optional: only fetch upstream/main
git config remote.upstream.fetch "+refs/heads/main:refs/remotes/upstream/main"
```

## Integrating Upstream Changes into `dev`

Always apply template updates on **`dev`**, never directly on `main`.

### 1. Inspect changes since the current base

```bash
git checkout dev
git fetch upstream
git log --oneline <BASE_SHA>..upstream/main
git diff --stat <BASE_SHA>..upstream/main
```

### 2. Apply the changes

Choose the smallest approach that fits:

- **Single file / workflow / script:**
  ```bash
  git checkout upstream/main -- .github/scripts/generate_patches_readme.py
  ```
- **Specific upstream commit(s):**
  ```bash
  git cherry-pick -n <commit-sha>
  ```
- **Full delta since `<BASE_SHA>` (3-way patch):**
  ```bash
  git diff <BASE_SHA> upstream/main | git apply -3
  ```

### 3. Expect conflicts or skips on customized files

Review carefully if upstream touches:
- `settings.gradle.kts`, `build.gradle.kts`, `patches/build.gradle.kts`, `extensions/extension/build.gradle.kts` (customized to `id.karisma.morphepatches`)
- `README.md`, `.github/ISSUE_TEMPLATE/*` (repo identity & links)
- Removed template example files (`app/template/patches/example/*`, `ExamplePatch.java`) — keep deleted
- Dependency files (`gradle/libs.versions.toml`, `gradle/wrapper/*`, `package*.json`) — Dependabot (`.github/dependabot.yml`) may have already updated these on `dev`

### 4. Verify and commit

1. Build to verify compilation:
   ```bash
   ./gradlew :patches:buildAndroid
   ```
2. Update `Commit:` under **Current Upstream Base** in this file to `$(git rev-parse upstream/main)`.
3. Commit using **`chore:`** (never `feat:` or `fix:` unless you intentionally want `release.yml` to publish a new `.mpp` pre-release):
   ```bash
   git commit -m "chore: sync upstream/main (<new-short-sha>)"
   ```
