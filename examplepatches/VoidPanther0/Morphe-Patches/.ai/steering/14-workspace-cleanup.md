# Workspace Cleanup

`analysis/<app>/` holds large, disposable artifacts from decompiling, hunting
and patching an app. Once the app's work is verified, delete the heavy output
and keep only the small notes needed to reproduce a finding. Cleanup is
automatic, but it is gated: it never runs on a failed build or patch.

All cleanup happens on `main`. It is part of the deploy stage, after
`patch-deployer` has written `analysis/<app>/notes/deploy.md`.

## Cleanup gate

Run cleanup only when every check below has passed for the app:

- `./gradlew test`
- `./gradlew buildAndroid`
- `./gradlew generatePatchesList`
- `morphe-cli.jar` or `morphe-desktop` patch verification reports 0 patch
  failures (see `.ai/agents/patch-deployer.md`)

If any command fails, exits non-zero, or reports a patch failure, refuse to
delete. Print the failed command and its error, leave the workspace untouched,
and route back to the owning agent (`patch-writer` for build or patch failures).
A skipped smoke test because the APK fixture is absent is not a pass either.

## Safety checks before deletion

Every deletion is shown and checked first:

1. **Path check.** The resolved path is under `analysis/<app>/`. Reject anything
   outside it.
2. **No user path.** The path is not a repo source directory (`patches/`,
   `extensions/`, `tools/`, `docs/`, `bin/`, `scripts/`), not the home
   directory, and not a path the user supplied explicitly.
3. **Dry run.** List what would be deleted with sizes, e.g.
   `du -sh analysis/<app>/decompiled`, and print it for the log in `deploy.md`.
4. **Delete.** Only after 1-3 pass, remove the listed paths.

## Delete: temporary artifacts

- `analysis/<app>/decompiled/` — jadx output.
- `analysis/<app>/smali/` — baksmali output.
- `analysis/<app>/apktool/` — apktool output.
- Extracted DEX and smali dumps outside the directories above.
- Temporary patched and dry-run APKs under `analysis/<app>/builds/`
  (for example `<app>-dryrun.apk`, `<app>-desktop-check.apk`).
- blutter staging output.
- Pulled split APKs (`*.apk` split by ABI, density or language).

## Keep: lightweight metadata

- `analysis/<app>/notes/recon.md` — package, version, SDKs, Play ID.
- `analysis/<app>/notes/targets.md` — smali descriptors, evidence, candidate
  fingerprints.
- `analysis/<app>/notes/deploy.md` — build, patch and verification results.
- The final MPP: `patches/build/libs/patches-*.mpp`.
- Small evidence snippets (a few smali lines, a stack trace, a logcat excerpt)
  needed to reproduce a finding.

Rule of thumb: if it takes seconds to read and minutes to regenerate, keep it;
if it takes minutes to read and seconds to regenerate, delete it.

## Never delete

- `patches/`
- `extensions/`
- `tools/`
- `docs/`
- `bin/morphe-cli.jar`
- The signing key (`morphe-signing.key`) or its public pair
  (`morphe-signing.pub`)

## `.gitignore` rules

These keep `git status` free of binaries and bulky output:

```gitignore
# Build output
build/
**/build/

# APKs and split bundles
*.apk
*.apks
*.xapk
*.aab
*.apkm

# Signing and keystores
*.keystore
*.jks
*.p12
morphe-signing.key

# Per-app workspaces and scratch
analysis/
workspace/
_reference/
bin/*.jar

# Python caches (tools/, scripts/)
__pycache__/
*.py[cod]
.pytest_cache/
.venv/
```

`morphe-signing.pub` stays tracked; only the private key is ignored. Confirm
with:

```bash
git status --short
git status --short --ignored | rg 'analysis/|workspace/|bin/|\.env|\.apk$'
```

Lines starting with `!!` are correctly ignored. Any `*.apk`, `analysis/`,
`workspace/`, `bin/` or `.env` content shown as `M`, `A` or `??` is a failure:
stop and fix the ignore or remove the file before committing.

## Report

Record the outcome in `analysis/<app>/notes/deploy.md`:

```markdown
## Cleanup
- Gate: test/buildAndroid/generatePatchesList/CLI patch all passed
- Deleted: <paths and total size reclaimed>
- Kept: recon.md, targets.md, deploy.md, patches-<version>.mpp, <evidence files>
- Refused: <none, or the failed gate and exact error>
```
