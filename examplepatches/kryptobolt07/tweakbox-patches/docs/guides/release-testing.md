# Release Testing

The standard procedure from finished work to a stable release. Follow it whenever the owner asks to test, release or push patch work. They should not have to spell out these steps.

## Standing permissions

The owner has agreed to these once, for this procedure:

- Download the latest stable patch bundles of the sources in `scripts/check-sources.mjs` for the compatibility check. They are deleted when it ends.
- Give the device pass to one subagent on a cheaper model. Only one, because there is one emulator.
- Push to `dev` once steps 1–4 pass. It publishes a pre-release.

Pushing to `main` always waits for the owner's phone confirmation. Account changes stay forbidden everywhere: no votes, saves, messages, joins, blocks or credentials.

## Steps

1. **Gate.** Run `npm run verify` and `npm run verify:behavior`, then `scripts/patch-apk.sh --quiet --no-build <apk>` for every pinned version. With an emulator running, run `scripts/verify-classes.sh <patched.apk>...` on all of them: `--validate` does not notice a hook that crashes its screen when opened. For a change meant to keep behaviour, also compare the patched code with a build of the previous commit.
2. **Other sources.** Run `npm run check:sources -- <apk>...` with every pinned APK. Exit 1 is a conflict to fix. Exit 2 means our own patches failed or something was not tested. `SKIPPED` means that source does not support the version, or that `MORPHE_DESKTOP_JAR` is out of date. Report skips. Stop the emulator first, since both need about 4 GB.
3. **Device pass.** Test the changed screens and what is still open in `docs/TODO.md`, on every pinned version. A hook can work on one and crash on another. Fix what fails, then repeat steps 1–3 for the parts you changed.
4. **Record.** Update the specs and `docs/TODO.md` with build ids, results and what was not verified.
5. **Push to `dev`** with a `fix:` or `feat:` commit if the owner needs a pre-release to install. Check that the Release run passes, then give the owner a short phone list: the changed screens, arm64 and anything read-only testing could not cover.
6. **Promote.** After the owner confirms, close the backlog items, repeat step 2 if other sources have released since, and follow [Release process](release-process.md#branches-and-channels).

## Device pass

- **Text before pictures.** Use `node scripts/device-ui.mjs dump` and `tap "<label>"`. Shrink any screenshot before reading it.
- **Keep the main emulator on the newest version.** Start it with `tweakbox-emulator`. Test an older version on a copy of its AVD (`rsync` without `snapshots` and `*.lock`, with the paths in its `.ini` files changed), install with `adb install -r -d`, then delete the copy. Never downgrade or uninstall on the original.
- **Read-only.** Open only chats that are already read. Restore every Extra features switch you change. When a check needs a particular account, chat or community, search for a public one, else ask the owner.
- **After each screen**, search `adb logcat` for `FATAL EXCEPTION`, `NoSuchMethodError`, `VerifyError`, `IllegalAccessError`, `ClassCastException` and `Tweakbox` warnings.

## Briefing a subagent

Give it the build and device, the screens with expected results, the rules above and the facts you already have, so it does not read the docs again. It reports and does not fix. Ask for at most 35 lines: PASS, FAIL or NOT TESTED per item with evidence, exact steps for failures, and what needs the owner. Agents that edit code each own separate files and share a build lock.

## Clean up

Stop the emulators, delete AVD copies, temporary worktrees and downloads, and check that `git worktree list` and `git status` show nothing left over.
