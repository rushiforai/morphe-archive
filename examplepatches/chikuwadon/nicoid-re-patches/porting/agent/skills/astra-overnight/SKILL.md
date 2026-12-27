---
name: astra-overnight
description: Run an overnight loop that pushes one number (speed, size, score). Each try is one commit on its own branch, kept if the number improves, reverted if not, logged in results.tsv, with no stops to ask. Use when a command prints the number. From Andrej Karpathy's autoresearch.
---

# Overnight loop for Astra 6.3

## Is it a fit?

- Yes: one command prints one number, and you know which way is better.
- No: "better" needs a person to judge, like a design or a text. Use Persistent mode with a brief instead. Tell the user they can type `$astra-persistent-mode` to set it up.

## Set up with the user

Read references/setup.md before you start: all setup items, the brief, how to start it in Codex. Agree on each item and put it in the brief.

1. **Metric.** The exact command, the line it prints and the direction.
2. **Files Astra may change.** Everything else is read-only.
3. **Time per try and a hard limit.**
4. **A fresh branch** from a clean working tree: `git checkout -b astra-overnight/<tag>`. The branch must not exist yet.
5. **`results.tsv`** with a header row, left untracked by git.
6. **Budget:** a time budget for the night, and a requested token budget.

Then run the baseline. Log it with status `keep` and description `baseline`.

## The loop

Repeat until the budget ends:

1. Check the branch and the last kept commit.
2. Make one change for one idea.
3. Commit it with a one-line message.
4. Run the metric command with all output going to `run.log`.
5. Read the number from `run.log`. No number means the try crashed: read the last 50 lines of `run.log`.
6. Add one row to `results.tsv`: commit, number, seconds, status (`keep`, `discard` or `crash`) and what you tried.
7. Better: keep the commit and build on it. Equal or worse: check the branch, HEAD and that there are no unrelated changes, then `git reset --keep` to the last kept commit.

- **Crash:** fix a typo or a missing import and run again. If the idea itself is broken, log `crash` and move on.
- **Over the hard limit:** kill the run, log `crash`, reset.
- **Simpler wins.** An equal number with less code: keep.

## Don't stop to ask

Out of ideas? Re-read the files in scope, combine two near misses, try a bolder change.

Stop only when:
- the time or token budget ends;
- the baseline itself fails, so there is nothing to compare against;
- every idea left needs something outside the agreed scope. Log it and skip it; don't work around it.

When it stops, report as in references/morning.md.

## Don't

- Don't edit the judge: the metric script, the tests it scores or their data.
- Don't push, merge or touch any branch except `astra-overnight/<tag>`.
- Don't run `git reset` on any other branch, and don't delete files you didn't create.
- Don't add packages or call new network services.
- Don't run it against production, real money or other people's data.
- Don't commit `results.tsv` or `run.log`.

## References

- references/setup.md: read it when you set up the loop: all setup items, the brief, how to start it in Codex.
- references/morning.md: read it when the budget ends and you report.
- references/karpathy.md: read it when you need the source or Karpathy's words.
