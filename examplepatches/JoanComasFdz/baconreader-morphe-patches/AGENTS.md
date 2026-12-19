<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->

# Agents

Follow [STYLE.md](STYLE.md). A change is done when the checks below pass for every commit.

## Shared and patcher-specific files

The same BaconReader patches exist for two patchers: [baconreader-reseam-patches](https://github.com/JoanComasFdz/baconreader-reseam-patches) (Reseam) and [baconreader-morphe-patches](https://github.com/JoanComasFdz/baconreader-morphe-patches) (Morphe).

- **Shared, word for word in both repos:** `AGENTS.md`, `CLAUDE.md`, `STYLE.md`, `docs/patches.md` and each patch's page in `docs/patches/`. The "Shared docs" workflow fails when one differs from the other repo's. Change them in both repos, in one PR each.
- **Shared but for the patcher's name:** the VS Code e2e recordings extension (`tools/vscode-extension`), its e2e project (`tests/BaconReader.VsCodeExtension.E2E`), the e2e projects' shared code (`tests/BaconReader.E2E.Shared`) and the dev container (`.devcontainer`). The "Shared VS Code extension" workflow fails when the other repo's copy, with "Morphe" and "Reseam" swapped, differs from this one. Change them in both repos, in one PR each.
- **Patcher-specific:** what really differs between the patchers, one set per repo:
  - [patcher-specific-build.md](patcher-specific-build.md): tools, build, list, patch, sign.
  - [patcher-specific-code.md](patcher-specific-code.md): layout, patch API, recipes for common edits (and the same edit in the other patcher), extensions, settings, formatting.
  - [patcher-specific-release.md](patcher-specific-release.md): branches, PRs, releases.
  - [docs/patcher-specific-patches.md](docs/patcher-specific-patches.md): settings and keys, differences from ReVanced.
- A new patch or a behavior change goes to both repos. A difference between them is either a patcher limit, written down in `docs/patcher-specific-patches.md`, or a bug.

## Patch pages

Each patch has a page, `docs/patches/<patch name, kebab-case>.md`, for its users: what they get and see, its settings and its limits, in their words, short and straight to the point. It's checked against the code, never copied from an older description. Its shape is the other pages':
- `<!-- scenarios: <TestClass>, … -->` under the license lines: the e2e scenario classes that show the patch (`PatchPagesTests` checks that every scenario is on one page). A patch with no scenario yet has `<!-- scenarios: -->`; the user guide shows its page with no recording.
- `# <the patch's name in the bundle>`, then one sentence of what the user gets: the patch's row in `docs/patches.md`, word for word.
- Bullets of what changes in the app, quoting its texts as the screen shows them.
- `**Settings** (BaconReader → Settings → Patches, under "<page>"):` with a bullet per setting (its title, its default, what it does), or `No settings.`
- `**Limits**:`, only for what a user must know.

What a patch does only with one patcher (a patcher limit, or a setting only one has) goes in that repo's `docs/patcher-specific-patches/<the page's file name>.md`, bullets in the same words: its user guide shows them under the patch as "Only in <patcher>".

A new patch, or a change to what one does or to its settings, updates its page and its row in `docs/patches.md` in the same PR. So does a new or renamed scenario, in its `scenarios` line. The user guide on GitHub Pages is built from the pages and the scenarios' newest recordings after each merge and each posted recording (docs/hosting.md, "The user guide"): nothing else to update.

## Cloud sessions with both repos

A cloud session created with both repos starts in `/home/user`, above the clones, and runs neither repo's session-start hook. In such a session, before the first task, always run both repos' hooks and set the JDK as "Two-repo sessions" in [patcher-specific-build.md](patcher-specific-build.md) says (the same steps in both repos), then tell the user what ran and any `session-start:` warning. The hooks skip what is already installed, so this takes seconds when the machine is set up. Don't skip them because some tools are there: a reused machine can be half set up (`/opt/patch-tools` present, but the Android SDK without its platform). A session on one repo alone runs its hook on start and needs none of this.

## Build

- The tools, the build command and its output: [patcher-specific-build.md](patcher-specific-build.md).
- A clean BaconReader Premium 6.1.4 APK to patch. In an AndroidDev cloud session, `tools/e2e/connect.sh` downloads it to `.e2e/com.onelouder.baconreader.premium-6.1.4-clean-base-<first 8 characters of E2E_APK_CHECKSUM>.apk` and exports that folder as `E2E_ARTIFACTS_DIR` ([patcher-specific-build.md](patcher-specific-build.md), "Cloud sessions"). Never commit it.
- One Gradle build at a time per machine when several agents share it. Use `--no-daemon`.
- A stale ignored `build/` folder of a removed module still makes Gradle configure it. Check commits in a clean worktree: `git worktree add --detach <dir> <commit>`.
- If Maven Central answers 429, point Gradle at `https://maven-central.storage-download.googleapis.com/maven2/` with an init script in `~/.gradle/init.d`. Don't commit it.

## Check a change

The commands are in [patcher-specific-build.md](patcher-specific-build.md).

1. **Build:** the bundle builds.
2. **List:** the patcher lists the patch with the right name, description, packages and options.
3. **Patch:** the patcher patches the clean APK, with the patch applied and none failed.
4. **Inspect the result:** disassemble the patched APK with apktool and read the changed methods.
   - When a ReVanced build of the same patch exists, compare the changed classes with it. Strip `.line`, `.local` and `.param` lines and comments, and treat `const-string/jumbo` as `const-string`.
5. **Extension calls:** every method an extension calls on app or library classes exists in the patched app's smali, with the same descriptor.
6. **Access:** every app class, method and field an extension uses is public in the patched app, or protected and inherited. Android checks this when the code runs, not when it's built.
7. **Formatting:** the formatter in [patcher-specific-code.md](patcher-specific-code.md) leaves the changed files unchanged.

Only a phone shows whether a patch works. Say in the PR what was tested on one and what only passed these checks.

## End-to-end tests

In both repos, [tests/BaconReader.E2E](tests/BaconReader.E2E/README.md):

- **When the user asks to test a patch, first write its Gherkins,** each in a ```` ```gherkin ```` code block, by [docs/given-when-then-test-rules.md](docs/given-when-then-test-rules.md) and [docs/given-when-then-patch-scenarios.md](docs/given-when-then-patch-scenarios.md), and agree them with the user before writing any C#. Copy every quoted text from the screen, never from the patch's code.
- The tests are C# (.NET 10, xUnit v3) and Appium, one Gherkin per scenario, written by their [E2E-TEST-CODE-RULES.md](tests/BaconReader.E2E/E2E-TEST-CODE-RULES.md) (binding). A scenario under `Scenarios/Startup/` (how the app starts: the login, the first-start dialogs) patches the clean APK with only the patches it names; one under `Scenarios/LoggedIn/` (everything else) with every patch, one APK for all of them. Each group runs together, so the phone gets each APK once.
- They need a phone, reached through the environment their README lists ("The phone"). In an AndroidDev cloud session, `source tools/e2e/connect.sh` provides it ([patcher-specific-build.md](patcher-specific-build.md), "Cloud sessions"), then run the tests in the same shell.
- A patch's scenarios go in the patch's PR, and play on the NAS, next to the phone, in a fraction of the time a cloud session takes ([tools/e2e/nas/README.md](tools/e2e/nas/README.md)): push the branch, open the PR, then start the "E2E on the phone" workflow on the branch with `--changed-since origin/<base branch>`, `video` and the PR. A run that passes is the recording: it posts the GIFs on the PR. A run that fails says why in its job's log and its "e2e-results" artifact; fix it, push, and start it again. A push after the recording means recording again.
- A pull request from a fork: the NAS plays only branches of this repo, and the e2e workflows post only on a PR whose branch is here. Complement it on a branch here that starts at its head, play that branch with `video` and no `pr`, and give the owner the two `tools/e2e/fork-pr.sh` commands that take the commits and the recording to the PR from a Codespace: a session can't push to a fork nor upload the GIFs ([CONTRIBUTING.md](CONTRIBUTING.md), "A pull request from a fork").
- A session uses the phone itself only to look: `tools/e2e/explore.sh`, to copy a Gherkin's texts from the screen, or `tools/e2e/record.sh --no-video <TestClass>`, when a failure on the NAS can't be understood from its log. It releases the lease right after (`tools/e2e/connect.sh --down`): a NAS run waits for it. Recording from the session (`tools/e2e/record.sh --changed-since origin/<base branch>`, then `tools/e2e/push-gifs.sh`) is for when the NAS is down.
- `dotnet build BaconReader.E2E.slnx` and `dotnet test BaconReader.E2E.slnx` pass with no warnings (without a phone, the scenarios skip).
- The VS Code e2e recordings extension ([tools/vscode-extension](tools/vscode-extension/README.md)) shows each scenario's recordings next to its code. Its own scenarios, [tests/BaconReader.VsCodeExtension.E2E](tests/BaconReader.VsCodeExtension.E2E/README.md), play in VS Code for the web, with no phone, never on the NAS (it is there for the phone): a change to the extension is recorded from the session, `tools/e2e/record.sh Recordings`, then `tools/e2e/push-gifs.sh`. Its unit tests: `node --test tools/vscode-extension/test/*.test.js`.

## Test APKs

- Name each APK built for the user `BaconReaderPremium_<patcher>_<n>.apk` (`reseam` or `morphe`), with `n` one more than the last one.
- Stamp its bundle with `build-<n>`, so the app shows which build is installed and it matches the file: [patcher-specific-build.md](patcher-specific-build.md).
- Sign it with a test key made in the session, the same one for every build of a session, so each build installs over the last.

## Pull requests

- Branch from, and open the PR against, the branch [patcher-specific-release.md](patcher-specific-release.md) names, unless the user asks for a stacked PR.
- Don't merge PRs; the user reviews and merges.

## Releases

[patcher-specific-release.md](patcher-specific-release.md).

## Porting a ReVanced patch

1. Read the ReVanced patch, its fingerprints and its extension at the newest commit that works.
2. Find each fingerprint's method in BaconReader 6.1.4 (jadx or apktool) and write the patcher's target for it ([patcher-specific-code.md](patcher-specific-code.md)).
3. Write the extension in the repo's extension language. Check that BaconReader reaches every branch you keep.
4. Map its settings to the patcher's settings ([patcher-specific-code.md](patcher-specific-code.md)).
5. Run the checks. Then add the patch's page to `docs/patches/` and its row to [docs/patches.md](docs/patches.md), under Fixes, Features or Cleanups ("Patch pages"), and its settings, keys and differences from ReVanced to [docs/patcher-specific-patches.md](docs/patcher-specific-patches.md).
6. Port it to the other repo too, or say in the PR why not.
