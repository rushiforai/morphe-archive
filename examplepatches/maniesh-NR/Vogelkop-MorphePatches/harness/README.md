# Vogelkop harness — sandbox backups + agent memory

Infrastructure that stops sandbox recycles from losing work. It lives in the
`harness/` section of the [Vogelkop-MorphePatches](../README.md) repository
and provides:

1. **Frequent sandbox backups** — a filtered mirror of `/home/z/my-project`
   plus any uncommitted project work, pushed to GitHub as the LAST step of
   every execution plan: every prompt response ends with a backup (no
   fixed-interval timer — see `memory/decisions/0004`).
2. **Harness-like memory** — structured, versioned agent memory (core /
   knowledge / episodes / decisions / procedures + a working-memory handoff
   file), so a fresh sandbox can resume exactly where the last one stopped.
3. **Big-binary storage** — only redistributable public test builds may go to the
   `sandbox-storage` GitHub prerelease via `bin/storage_upload.py`; git and
   this repo stay lean (the repo is public — see `memory/decisions/0002`).

## Layout

```
harness/
├── README.md            you are here
├── AGENTS.md            the protocol every agent session must follow
├── memory/
│   ├── MEMORY.md        core memory — read this first
│   ├── identity.md      owner, environment, canonical paths
│   ├── knowledge/       durable facts (sandbox environment, project context)
│   ├── episodes/        session log — one file per session
│   ├── decisions/       architecture decision records (ADRs)
│   └── procedures/      how-tos & lessons learned
├── backup/sandbox/      filtered mirror of the live sandbox (filtered)
├── state/
│   ├── NEXT_SESSION.md  working memory — the handoff to the next session
│   ├── LATEST.md        manifest of the last successful backup
│   └── MANIFEST.txt     paths and sizes in the filtered snapshot
└── bin/
    ├── backup.sh        sandbox → GitHub (the frequent backup)
    ├── restore.sh       GitHub → sandbox (post-recycle recovery)
    ├── install.sh       first-time setup on a fresh sandbox
    ├── session-log.sh   create an episode file for the current session
    └── storage_upload.py  big binaries → the sandbox-storage prerelease
```


## Fresh sandbox

Use a dedicated folder for public project work. Never select a home directory, shared downloads, an entire Codespace or a parent of unrelated workspaces. The harness uses Bash, Git, Python 3.9+ and `flock`. Standard backups and overlay restores need no `rsync`.

Set `VOGELKOP_SANDBOX` to the dedicated folder. The default is `/home/z/my-project`. The installed backup script can also infer the root from its own `.harness/vogelkop/harness/bin` location.

```bash
export VOGELKOP_SANDBOX="$HOME/vogelkop-work"
# Run from an existing checkout of the harness.
bash harness/bin/install.sh
cd "$VOGELKOP_SANDBOX/.harness/vogelkop"
# Only on a fresh sandbox. Overlay can replace same-named files.
bash harness/bin/restore.sh
```

Installation sets up a clone without pushing. Restore before the first backup to prevent a partial source directory from replacing existing files. The empty-source guard refuses to erase an existing mirror. The explicit legacy delete restore still needs rsync.

## Existing Git authentication

Use the current Git credentials, SSH agent or a signed-in GitHub CLI with repository write access. The HTTPS helpers are scoped to this project's GitHub path. They can use `GH_TOKEN` or `GITHUB_TOKEN` when already provided by the host. Legacy fallback reads the file named by `VOGELKOP_TOKEN`, the old uploaded key file, or `.vault/github.token` without copying credentials into the vault. Keep any legacy file private. Never paste a token, print it or add it to a URL. GitHub connector access is separate from shell authentication.

```bash
VOGELKOP_DRY_RUN=1 bash harness/bin/backup.sh
git status --short
bash harness/bin/backup.sh
```

The preview refreshes the generated mirror and manifests using a temporary Git index. It does not commit or push. Review the **whole checkout** because the backup includes pending project changes. The Git path pushes only the current branch, retries a pending commit without creating an empty commit, and checks the remote tip. If a concurrent update requires a rebase, it tries once without forcing. Resolve conflicts before retrying. A clean checkout with no pending commits is a no-op.

## Connector-only sessions

A shell cannot read the connected app's credentials. The authenticated agent performs publication and returns the independent GitHub readback to the script. Do not export a token from the app.

1. Start from the branch tip in a dedicated Git checkout. When a shell clone is unavailable, reconstruct the checkout from a verified archive and any newer GitHub blobs. Compare both HEAD and its tree ID with the remote branch commit. Restore the prior mirror into an empty sandbox with `VOGELKOP_TRANSPORT=connector bash harness/bin/restore.sh`. Never use a scratch root containing private data.
2. In the checkout run `VOGELKOP_TRANSPORT=connector bash harness/bin/backup.sh`. Exit **4** means prepared, **not published**. Inspect `../connector-plan.json` and `git diff --cached --stat`. Stop if the checkout, branch, parent or tree is unexpected. For a clean no-op, confirm the remote tip is still the local HEAD.
3. With the GitHub connector, fetch the current branch commit and require its SHA and tree to equal the plan's `parent` and `base_tree`. Create a tree from that base using only the reviewed changes. Use staged bytes from `git cat-file blob <sha>` and preserve each mode. A null SHA denotes deletion. Verify the resulting tree ID equals the plan's `tree` **before** creating the commit. Commit with that single parent and update the branch without force. If it moved, re-sync and prepare again.
4. Fetch the branch again with the connector using GitHub's `commits/<branch>` endpoint. Compare the returned SHA with the new commit. Feed this readback JSON (including `sha`, `commit.tree.sha` and `parents`) on stdin to `VOGELKOP_TRANSPORT=connector bash harness/bin/backup.sh --verify-connector`. The verifier checks the staged tree and parent. Do not use the commit creation response as proof of publication.
5. Fast-forward the checkout to that verified commit before future work. If shell Git cannot fetch, use a fresh checkout at the verified tip. If interrupted after publication, compare the stored plan against the remote tip before retrying. Never overwrite a concurrent change.

## Public mirror and tests

`bin/snapshot.py` skips credentials, private and upload directories, symlinks, caches, APKs, ZIPs and files over 95 MiB. The public manifest records only included files. Previous inventories remain in Git history. The guard checks the staged tree and pending commits for known token values, credential patterns, excluded paths and oversized blobs. It cannot identify every private file. Keep recovery and signing materials outside both the clone and the sandbox.

Exit 2 signals a credential guard failure. Exit 3 flags an oversized Git blob. Other errors such as denied access are failures, never evidence of a backup. Run `python3 -B harness/tests/test_backup.py -v` for offline tests against disposable local remotes. Backups remain event-driven. No schedule or Actions job is needed.
