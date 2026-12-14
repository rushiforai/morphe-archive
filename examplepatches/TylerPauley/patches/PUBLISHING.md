# Publishing this patch set

This repo is a Morphe patch source: a GitHub repository whose release carries a signed
`patches-<version>.mpp`. Morphe Manager and Morphe Desktop resolve a source from the repo URL
alone, so publishing is "cut a release" — no APK is ever uploaded, only instructions.

## Fast path: `publish.ps1`

GitHub CLI (`gh`) creates the repository and does the rest of this document in one run.

```powershell
winget install --id GitHub.cli     # once
gh auth login                       # once, interactive; accept the repo and workflow scopes
.\publish.ps1 -Owner <your-github-login>
```

The script, in order:

1. reads your GitHub login and sets the repo's git identity if it is still the placeholder
2. replaces `FILL_OWNER` in `README.md` and `patches/build.gradle.kts`
3. runs `./gradlew generateSigningKey` and commits `morphe-signing.pub`
4. folds those changes into the prepared `feat:` commit, so the first push cuts `1.0.0`
5. creates the repository (public unless `-Private`), points `origin` at it
6. sets Actions to read/write with PR creation allowed — what semantic-release needs
7. stores `MORPHE_SIGNING_KEY` as a repository secret
8. pushes `main` and `dev`, which starts the Release workflow

Useful flags: `-Repo <name>` (default `patches`), `-Private`, `-SkipSigningKey`,
`-Description "…"`.

The sections below are the same steps by hand; use them if you would rather not run a script.

## 1. Create the repository

Create an empty repository on GitHub (no README, no license, no `.gitignore`). Then, in this
directory:

```bash
git config user.name "<your name>"
git config user.email "<you>@users.noreply.github.com"
git commit --amend --reset-author --no-edit   # drops the placeholder identity from the prepared commit

git remote set-url origin https://github.com/<owner>/patches.git
git branch -M main
git push -u origin main
git push origin main:dev
```

The repository already contains one prepared commit (`feat: add Paprika 4 patches`) — that
message is what makes semantic-release cut `1.0.0` on the first push. The local git identity
is a placeholder (`FILL_OWNER`), so amend it before pushing if the commit's author matters.

`dev` matters: `.releaserc` publishes pre-releases from it, and `release.yml` back-merges
`main` into it after every release.

Replace the placeholder owner everywhere before the first push:

```powershell
# PowerShell
(Get-ChildItem README.md, patches/build.gradle.kts -File) | ForEach-Object {
  (Get-Content $_.FullName -Raw) -replace 'FILL_OWNER', '<owner>' | Set-Content $_.FullName -NoNewline
}
```

```bash
# bash
sed -i 's/FILL_OWNER/<owner>/g' README.md patches/build.gradle.kts
```

`patches/build.gradle.kts` is what Morphe shows as the source's author and link; `README.md`
is what users read.

## 2. Allow the workflows to write

**Settings → Actions → General → Workflow permissions**:

- select **Read and write permissions**
- tick **Allow GitHub Actions to create and approve pull requests**

Without this, semantic-release cannot push the release commit, the tag, or the back-merge.

## 3. Create the signing key

Morphe verifies the Ed25519 signature in the `.mpp` comment field. The plugin signs only when
`signing.key` is present, and a hash-mismatched or missing key means clients distrust the
bundle.

```bash
./gradlew generateSigningKey
```

That writes two files in the repo root:

- `morphe-signing.key` — **private**, already in `.gitignore`. Never commit it.
- `morphe-signing.pub` — public, commit it. Morphe displays it next to the source.

Then add the private key as a repository secret:

**Settings → Secrets and variables → Actions → New repository secret**

| Name | Value |
| --- | --- |
| `MORPHE_SIGNING_KEY` | the single base64 line inside `morphe-signing.key` |

`release.yml` passes it to the build as an environment variable, and the plugin refuses to
sign with a key that does not match the committed `morphe-signing.pub`.

## 4. Cut the first release

`release.yml` runs on every push, but semantic-release only publishes from `main` and `dev`,
and only for `feat:`, `fix:`, `perf:`, `bump:` or breaking commits (see `.releaserc`).

The first release is the commit that adds the patches:

```bash
git add -A
git commit -m "feat: add Paprika 4 patches"
git push
```

What the workflow does:

1. `./gradlew generatePatchesList` → `patches-list.json` (the machine-readable patch index)
2. builds and signs `patches/build/libs/patches-<version>.mpp`
3. writes `patches-bundle.json` with `version`, `download_url` and the release tag
4. regenerates `README.md` and `PATCHES.md` between the `<!-- PATCHES_START -->` markers
5. tags `v<version>`, publishes the release with the `.mpp` attached, commits the version
   bumps back to `main`, and back-merges `main` into `dev`

Push `main` first and let its run finish before pushing `dev`. Both branches release from the
same commit, and whichever run starts first tags it: if `dev` wins, semantic-release publishes
`v1.0.0-dev.1` and the `main` run then sees no unreleased commits and skips the stable
release. After the first release the back-merge keeps the branches in step, so this only
matters once.

Check the result:

- the release page lists `patches-1.0.0.mpp`
- `patches-bundle.json` on `main` has a non-empty `download_url`
- `PATCHES.md` exists and lists Paprika 4 with 4.0.19 as the target

## 5. What users do

They add the source and patch their own copy of the app:

1. Morphe Manager → **Sources** → add `https://github.com/<owner>/patches`
   (Desktop: `--patches https://github.com/<owner>/patches`)
2. Download **Paprika 4.0.19 APKM** from APKMirror themselves — `apkFileType = ApkFileType.APKM`
   in `shared/Constants.kt` is what makes Manager link them there
3. Patch, then install

The "suggested version" is the `AppTarget(version = "4.0.19")` entry in
`patches/src/main/kotlin/app/paprika/patches/shared/Constants.kt`. Adding
`AppTarget(version = null, isExperimental = true)` would also offer untested newer versions;
don't do that until the anchors have been re-checked on a newer build.

## 6. Updating for a new Paprika version

1. Pull the new APKM, extract `lib/arm64-v8a/libassembly-store.so` from the ABI split.
2. `python work/tools/xamunpack.py <store.so> <outdir>` (the script in the analysis workspace),
   then decompile `Paprika.Android.dll` with `ilspycmd -p -o src Paprika.Android.dll`.
3. Confirm the anchors still exist: `BasePurchaseManager.get_Mode`,
   `Analytics.SubmitStatisticsAsync`, `Experiments.Flush` / `CountsOffers`,
   `SettingsFragment.OnCreatePreferences` (last `ldc.i4.0; callvirt …; ret`),
   `SalePrompt.ShowIfDue`, `PurchaseManager.ShouldShowReviewPrompt`.
4. Add the new `AppTarget(version = "…")` (keep the tested one first) and push with a
   `bump:` or `feat:` commit; the release workflow cuts the next version.

Nothing in the patch code is offset-based, so a version bump only needs the new entry.

## 7. Releasing without GitHub Actions

The workflow is the normal path. If you want to release by hand:

```bash
./gradlew generatePatchesList buildAndroid
```

`buildAndroid` signs automatically when `morphe-signing.key` sits in the repo root. Then:

1. Create a GitHub release with tag `v<version>` (the version in `gradle.properties`) and
   upload `patches/build/libs/patches-<version>.mpp`.
2. Point `patches-bundle.json` at it:

   ```json
   {
     "created_at": "<ISO-8601 now>",
     "description": "Paprika 4 patches",
     "download_url": "https://github.com/<owner>/patches/releases/download/v<version>/patches-<version>.mpp",
     "signature_download_url": "",
     "version": "<version>"
   }
   ```
3. Commit `gradle.properties`, `patches-list.json` and `patches-bundle.json`.

A bundle built without a signing key still loads, but clients see an unsigned source and will
warn; commit `morphe-signing.pub` and sign.

## Branding

`NOTICE` under GPLv3 §7 forbids using the Morphe name, logo or a name implying Morphe
authorship. Keep a name of your own ("Paprika 4 Patches", "<name> patches"); the repo and the
`about { name = … }` block must match.
