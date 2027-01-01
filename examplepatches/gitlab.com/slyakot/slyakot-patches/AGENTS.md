# Slyakot Patches: agent guide

Every thread in this project develops [Morphe](https://morphe.software/) patches for
this repo, usually to patch a new app or add to or update an existing one. Read this
file first. [UPDATE.md](UPDATE.md) is the detailed maintainer guide (per-app
fingerprints, build order, adding apps, releases); this file covers the environment
and the workflow, and does not repeat it.

## 1. Start of every thread

```bash
scripts/setup-dev-env.sh
```

It is idempotent and takes under a second once everything is installed. It
installs anything missing, writes the gitignored `local.properties`, logs `glab` in,
and prints a status table. Use `--check` to check without installing. T3 Code also runs
it when it creates a worktree. Do not install tools by hand or in `/tmp`: `/tmp` is
wiped when the container restarts, which is why earlier threads kept losing them.

## 2. Tools (all on PATH)

Installed under `~/.local/share/android-tools` (persistent), with wrappers in
`~/.local/bin`:

| Command | What |
|---|---|
| `java`, `javac`, `keytool` | Temurin JDK 21 (Gradle uses it; no `JAVA_HOME` needed) |
| `adb`, `aapt2`, `apksigner`, `zipalign`, `d8`, `dexdump`, `sdkmanager` | Android SDK (`platforms;android-35`, `build-tools;35.0.0`) |
| `apktool` | apktool 3.x (`apktool d app.apk -o out/`) |
| `apkeditor` | REAndroid APKEditor (`apkeditor m -i bundle.apkm -o merged.apk` to merge split APKs/bundles) |
| `jadx` | jadx CLI (`jadx -d out/ app.apk`). jadx renames obfuscated classes (`p172ft` = `Lft/`), so confirm every name in smali before writing a fingerprint |
| `morphe-desktop` | Morphe Desktop CLI for applying the bundle to a real APK |
| `glab` | GitLab CLI, already logged in |
| `rg`, `fd` | ripgrep and fd for fast searches across large decompiled `jadx`/`apktool` trees |
| `apkeep` | CLI APK downloader (APKPure, F-Droid, etc.) for pulling updates into `dist/<app>/` |
| `ffmpeg` | Static `ffmpeg` (with `libx264`), needed by T3 Code's Device panel for Android emulator video |
| `androguard`, `apkInspector` | Python APK analysis (in `~/.local/bin`) |

`morphe-desktop` signs with the keystore in
`~/.local/share/android-tools/morphe/morphe-data/morphe.keystore`. Never delete or
replace it: patched test APKs must keep the same key to install over each other.

To add a tool, add it to `scripts/setup-dev-env.sh` so the next thread has it too.

## 3. GitLab access: never ask the user for a token

- `origin` is `https://gitlab.com/slyakot/slyakot-patches` (the default branch is
  `main`, and `dev` is for prereleases). The `github` remote and the GitHub account
  are suspended: do not use them or `gh`.
- A personal access token named **T3** (scopes `api`, `write_repository`, expires
  **2027-12-17**) is stored in `~/.config/git/slyakot-gitlab-credentials` (mode
  600). Git uses it through a global credential helper, and `glab` is logged in with it. The
  project's CI/CD variable `GITLAB_TOKEN` holds the same token.
- So `git push`, `glab ci status`, `glab ci view`, `glab ci trace <job>`,
  `glab ci retry`, `glab issue list`, `glab variable list` and `glab api ...` all
  work without asking the user.
- Only if `scripts/setup-dev-env.sh --check` reports GitLab access **FAILING**
  (expired or revoked token): ask for a new token with T3's `request_secret` using
  `delivery: "file"`, never in chat. Write it to the credential file as
  `https://oauth2:<token>@gitlab.com`, `chmod 600` it, and rerun the setup script. Then update the CI
  variable with `glab variable update GITLAB_TOKEN --masked < token-file`, and
  update the expiry date in this file. Never print, log or commit the token.

## 4. Working files

- Original APKs/bundles go in `dist/<app>/` (for example `dist/tunein/TuneIn_40.0.apkm`).
  `dist/` and `backup/` are gitignored and persistent.
- Keep decompiled output in `dist/<app>/decompiled/<version>/{jadx,apktool}/` so later
  threads can reuse it rather than decompiling again. Only throwaway output belongs in
  the session scratchpad. Copy useful captures, traces and scripts out of `/tmp` into
  `dist/<app>/<version>-capture/` as soon as they exist (never leave them only in `/tmp`).
- Hand-off APKs: keep one canonical `dist/<app>/<App>_<version>_patched_<bundle-version>.apk`
  plus a `.sha256` file; remove or rename stale `*_patched*.apk` artifacts so the user
  cannot install an old build by mistake. Always report the exact path and hash.
- Never commit APKs, `.mpp` files, keystores, `local.properties` or `backup/` data.

## 5. Workflow for a patch

0. **Triage first.** Run `scripts/triage-apk.py <original-bundle>` before writing
   patch code. If it reports PairIP, read [docs/pairip-patching.md](docs/pairip-patching.md)
   and follow the capture-first recipe (original signed APK on StrawDroid, normal
   launch, post-launch Frida attach, then build the restorer). Do not build a custom
   emulator/VM or spend hours on device infrastructure without explicit user approval.
1. **Find the code.** Decompile (section 4), locate the method in smali, and prefer
   fingerprints built from strings, parameter types and opcodes over obfuscated
   class names. Follow the existing app layout:
   `patches/src/main/kotlin/io/github/slyakotdev/patches/<app>/{shared,pro,theme,misc}/`.
   Runtime Java helpers go in `extensions/extension/src/main/java/io/github/slyakotdev/extension/<app>/`.
2. **New app:** follow UPDATE.md §3, including adding it to `APPS` in
   `scripts/check_app_update.py` with a `scripts/latest-<app>-version.txt`.
3. **Patch metadata:** a clear `name` and `description`, and `compatibleWith(...)` pinned
   to the tested versions. Use `default = true` unless the patch is niche or opt-in.
4. **Build:** `./gradlew buildAndroid`, then confirm `classes.dex` and
   `extensions/extension.mpe` are in `patches/build/libs/patches-<version>.mpp`.
5. **Prove it:** apply the patch with
   `morphe-desktop patch -p patches/build/libs/patches-<version>.mpp -e "<Patch name>" -o=<out>.apk <original>`,
   (add `--exclusive` to apply only the `-e` patches), then `apktool d` or `dexdump` the output and confirm the injected code is there. For runtime/UI checks, start StrawDroid if needed, install and test the patched APK via `adb`, capture screenshots/logcats as needed, and stop StrawDroid once verification for the task is complete (see section 7). Say clearly what you verified statically, what you verified on StrawDroid, and what still needs testing on the user's real phone (for example, Play Integrity, personal accounts, or ARM-only behavior).
6. **Docs:** update the app's section in `README.md` ("Supported patches" and
   "Supported versions") and its reference list in UPDATE.md §4.2. Then regenerate the
   generated tables (UPDATE.md §5): `./gradlew generatePatchesList`, then
   `python3 scripts/generate_patches_readme.py slyakot/slyakot-patches main patches-list.json README.md`,
   then run `./gradlew buildAndroid` **last** (because `generatePatchesList` leaves a
   JVM-only `.mpp` that Morphe Manager rejects).

## 6. Commits and releases

- Use Conventional Commits with an app scope. semantic-release turns these into
  versions (`.releaserc`):
  - `feat(tunein): ...` is a minor release (a new patch or app).
  - `fix(...)` and `perf(...)` are patch releases.
  - `bump(childgrowthtracker): support A.2026.12.01` is a patch release listed under
    "Updated App Support". Use it when adding support for a new app version.
  - `docs`, `chore`, `ci` and `refactor` publish nothing.
- **The scope decides which app's changelog shows the change** in Morphe Manager. It
  compares the scope with each app's `Compatibility` name (letters and digits only) and
  package name segments, so for every `feat`, `fix`, `perf` and `bump`:
  - Always give a scope, naming only the app(s) whose behaviour changed. Unscoped changes
    can appear under other apps as "General changes".
  - Never use a source folder or family name for its members. `logicgames` means only the
    LogicGames app; its siblings are `logicgames2` to `logicgames5`, `parksseasons` and
    `townandcountry`.
  - Commit changes to different apps separately. If one change really affects several
    apps, list them all: `fix(logicgames,parksseasons): ...`.
- **Pushing publishes a release** to Morphe Manager users, so push only when the
  user asks. The usual path is:
  1. Push to `dev`, which publishes a prerelease `vX.Y.Z-dev.N`. The user tests it
     with **Use prereleases** turned on in Morphe Manager.
  2. When the user approves, fast-forward `main` to `dev` and push. This publishes the
     stable release, and CI fast-forwards `dev` back to `main`.
- `dev` normally ends in a `[skip ci]` commit, so fast-forwarding `main` to it starts no
  pipeline, and one cannot be started through the API (the jobs only run for `push` and
  `web`). Put a small `docs`/`chore` commit on top first, for example
  `git commit --allow-empty -m "chore: release the dev changes as stable"`.
- CI pushes its own `chore: Release ...` / `Publish ...` commits (`[skip ci]`), so run
  `git pull --rebase origin <branch>` before committing or pushing. Never hand-edit
  `gradle.properties` `version`, `CHANGELOG.md` or `patches-bundle.json`: CI writes
  them. (Exception: correcting a wrong scope in an already published `CHANGELOG.md` entry.)
- After pushing, watch the pipeline with `glab ci status --branch <branch>` (or
  `glab ci view`) and report the result with the pipeline URL. If `release` fails
  with `EINVALIDGLTOKEN`, see section 3.

## 7. Android test target (StrawDroid)

- Lifecycle (via restricted SSH alias `strawdroid-ctl`):
  - Start and wait until healthy: `ssh strawdroid-ctl start`
  - Check status: `ssh strawdroid-ctl status`
  - Stop when Android verification for the task is complete (not between quick edits)
    to free ~6 GB RAM: `ssh strawdroid-ctl stop`
- ADB binary: `adb` (`~/.local/bin/adb`, on `PATH` after `scripts/setup-dev-env.sh`).
- Target: stored in `~/.config/strawdroid-adb` (kept outside git so host/Tailscale
  addresses are not committed). Specs: Android 16 (API 36), `x86_64` (with `arm64-v8a`
  translation), `ROOT=false`.
- Live viewer (for the user): stored in `~/.config/strawdroid-url`.
- Connect and verify (safe even if already connected; expect the target in `device`
  state):

  ```bash
  adb connect "$(cat ~/.config/strawdroid-adb)" && adb devices -l
  ```

- Do not install a local Android emulator inside this container; use StrawDroid via
  `ssh strawdroid-ctl` and `adb`.
- Quick smoke-test helper: `scripts/test-on-strawdroid.sh <patched.apk>` (ensures
  StrawDroid is healthy, connects ADB, installs, launches, and saves `screenshot.png`,
  `ui.xml`, and `logcat.txt`; pass `--stop` to stop StrawDroid afterward, or `--help`
  for all flags).
- **Hand longer UI checks to a low-cost tester.** For anything beyond a quick smoke test,
  use `delegate_task` with the brief in [docs/emulator-testing.md](docs/emulator-testing.md)
  and the "Android emulator testing" row of the `subagent-team` skill. This keeps
  screenshots and logs out of the lead's context. Rules:
  1. One agent drives StrawDroid at a time. The lead first releases it with its bound
     `agent-device close`, then `device_close`. Otherwise the tester gets `DEVICE_IN_USE`.
  2. Give every check an expected result, including things that must *not* appear.
  3. The tester navigates with text snapshots and takes screenshots only when needed.
  4. The lead opens the key screenshots before accepting a pass, and keeps crash
     diagnosis, reverse engineering and the final visual judgement.
- Once connected, you can also run `adb install -r` (or `adb install-multiple` for
  split APKs), `adb logcat`, `adb shell uiautomator dump`, and
  `adb exec-out screencap -p > screen.png` directly to inspect behavior and capture
  screenshots.

## 8. Timeboxes and the anti-loop checkpoint

A long TuneIn thread once spent ~30 hours in an emulator/VM loop with a clean repo,
then captured all hidden strings in minutes on StrawDroid once it used the known-good
recipe. Enforce these rules on every hard task:

- **Known-good path first.** Check existing shipped patches and `UPDATE.md`/docs before
  inventing infrastructure. For PairIP (or any anti-tamper app): run triage, use the
  original signed app on StrawDroid, launch normally, attach Frida after startup, and
  follow [docs/pairip-patching.md](docs/pairip-patching.md). Never use Frida spawn or
  `LD_PRELOAD` on a PairIP app.
- **Timeboxes (active work):** 30 minutes on new infrastructure (emulator image, VM
  emulator, root/Frida setup) without a new artifact → stop and reassess. 60–90 minutes
  without a new repo diff or verified test result → stop and re-plan. 2 failed attempts
  at the same hypothesis → change approach; do not retry a third variant. Never run
  unattended for hours without a checkpoint, and do not run local Android emulators in
  this container (section 7).
- **Checkpoint before continuing:** state the repo diff/local commit, artifact paths
  (with SHA-256 for hand-off APKs), the hypothesis tested, the evidence, and the next
  smallest test. "35% done" with no diff/artifact is not progress. Write the checkpoint
  in the thread every hour or at the trigger.
- **Validate your own tooling before blaming the target.** A capture returning 0
  classes/fields is usually a descriptor/list/wait bug. Assert non-zero counts and
  print per-class errors; keep one driver on StrawDroid at a time and show the user the
  device when asked.
- **Delegate independent work, not the critical path:** use subagents for static
  fingerprint mapping, porting from a previous version, capture-tool/docs review, or a
  fresh-eyes checkpoint. Do not hand parallel agents the same coupled device loop.
- **Persist as you go:** copy captures, traces and scripts from `/tmp` to
  `dist/<app>/` immediately, and keep only one canonical patched APK per test as
  described in section 4.
