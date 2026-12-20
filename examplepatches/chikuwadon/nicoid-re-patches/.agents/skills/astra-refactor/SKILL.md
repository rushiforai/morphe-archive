---
name: astra-refactor
description: Refactor or migrate code with GPT-6.3 Astra without breaking it. State the current behavior, the improvement and the smallest check, change one theme per pass, record every migration decision, delete the old path and run the check after each pass. Use for cleanups, renames, upgrades and moves.
---

# Refactor and migrate with Astra 6.3

Codex can open this skill on its own. You can also call it by name: `$astra-refactor ...`.

## 1. Before you touch code

1. Write the current behavior in 2 to 5 lines: inputs, outputs, side effects, and the public names other code uses.
2. Write the improvement in one sentence: what gets simpler, faster or safer.
3. Name the smallest check: one command that shows the behavior did not change. If there is none, write it first and run it on the old code, so you know it passes before you start.
4. List what must not change: public APIs, file formats, CLI flags, database schema.
5. Pick one theme for this pass: rename, extract, move, delete dead code, or upgrade one dependency.

## 2. One pass

1. Change only this pass's theme. Note other problems for a later pass.
2. Delete the old code path by default. Ask before you add an alias, shim or fallback (rule of this skill).
3. Run the smallest check, then the project's own checks.
4. Review the diff: only this theme's changes, no reformatting of untouched code.
5. Commit the pass on its own. Codex's orchestrator prompt: "Do not amend a commit unless explicitly requested to do so."

## 3. Tests sized to the change

- A pure rename or move: the build and the existing tests are enough.
- Changed logic: a test that pins the old behavior, written and passing before the change.
- Never edit a test to match new behavior unless that change was asked for.

## Don't

- Don't mix a refactor with new features or behavior changes in one pass.
- Don't keep the old path "just in case". Ask first.
- Don't weaken or delete tests to make a refactor pass.
- Don't reformat files you did not need to change.
- Don't run `git reset --hard` or `git checkout --` unless the user approved it. Codex's orchestrator prompt says the same.
- Don't start a migration without a check that already passes on the old code.

## References

- references/tests.md: read it when you choose tests or find a bug.
- references/migrations.md: read it when you plan a migration or a big refactor in parallel.
- references/sources.md: read it when you need a source or a link.
