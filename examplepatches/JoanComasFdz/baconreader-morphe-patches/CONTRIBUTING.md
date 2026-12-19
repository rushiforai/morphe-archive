<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->

# Contributing

The same BaconReader patches exist for two patchers, Reseam and Morphe, one repository each. How a change is made,
checked and tested: [AGENTS.md](AGENTS.md), and [STYLE.md](STYLE.md) for how it is written. A pull request goes to the
branch [patcher-specific-release.md](patcher-specific-release.md) names, and its patch's e2e scenario shows that it works
([tests/BaconReader.E2E](tests/BaconReader.E2E/README.md)).

## A pull request from a fork

The phone plays only branches of this repository: the "E2E on the phone" workflow runs on the NAS's runner, which never
runs a fork's code ([tools/e2e/nas/README.md](tools/e2e/nas/README.md), "Security"). And the e2e workflows post their
GIFs only on a pull request whose branch is in this repository. So when a fork's pull request needs its scenario, or
another commit, the owner adds it on a branch here, plays it there, and then takes both to the pull request with
`tools/e2e/fork-pr.sh`.

The pull request must allow edits by maintainers ("Allow edits by maintainers", ticked by default).

1. **Check it** as any change (AGENTS.md, "Check a change"), from a branch here that starts at the pull request's head:

   ```bash
   git fetch origin pull/<n>/head && git switch -c <branch> FETCH_HEAD
   ```

2. **Complement it** on that branch: its scenario (AGENTS.md, "End-to-end tests"), a fix. Push the branch.
3. **Play it on the phone:** "E2E on the phone" on the branch, with the scenario's class as `scenarios`, `video` on and
   `pr` empty: the run records but posts nothing. To show that the scenario catches what the pull request fixes, play it
   once first on a commit without the fix: it should fail.
4. **Take it to the pull request,** from a Codespace on this repository or any clone, with `gh` signed in as the owner
   (the dev container's terminal says how until it is: [.devcontainer/README.md](.devcontainer/README.md)):

   ```bash
   tools/e2e/fork-pr.sh push <n> <branch>     # fast-forwards the pull request's branch, in the fork, to <branch>
   tools/e2e/fork-pr.sh post <n> <run id>     # posts the run's recording on the pull request, as the workflow does
   ```

   `post --dry-run` prints the comment without posting it. `post --message "<text>"` sets its "What changed", which is
   otherwise the message of the commit the run played.
5. **Port it** to the other repository, in a pull request of its own there (AGENTS.md, "Porting a ReVanced patch", step
   6), crediting the author.

A cloud session can do steps 1 to 3 and 5, but not step 4: it can't push to a fork, nor upload the GIFs to the release
the comment shows them from.
