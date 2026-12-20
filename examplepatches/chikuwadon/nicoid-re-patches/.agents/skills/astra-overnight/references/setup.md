# Before the loop

## Is it a fit?

- Yes: one command prints one number, and you know which way is better. Test time, bundle size, a benchmark score, the pass rate of an eval set, page load time, memory use.
- Yes: one try takes minutes, not hours.
- No: "better" needs a person to judge, like a design or a text. Use Persistent mode with a brief instead. Tell the user they can type `$astra-persistent-mode` to set it up.
- No: a try would touch anything outside the repo, like a real database, production, money or other people.

## Set up with the user (before the loop)

Agree on each item and put it in the brief below.

1. **Metric.** The exact command, the line it prints and the direction. Example: `npm run bench > run.log 2>&1`, then `grep "^score:" run.log`, higher is better.
2. **Files Astra may change.** Everything else is read-only.
3. **The judge is read-only:** the metric script, the tests it scores and their data. Karpathy's agent may not "Modify `prepare.py`. It is read-only." If Astra could edit the judge, the number would get better while the code doesn't.
4. **Time per try and a hard limit.** Karpathy: 5 minutes per run, and "If a run exceeds 10 minutes, kill it and treat it as a failure".
5. **A fresh branch** from a clean working tree: `git checkout -b astra-overnight/<tag>`. The branch must not exist yet.
6. **`results.tsv`** with a header row, left untracked by git. Tab-separated: Karpathy notes that "commas break in descriptions".
   ```
   commit	metric	seconds	status	description
   ```
7. **Budget:** a time budget for the night, and a requested token budget.
8. **No new packages,** and no network calls the project doesn't already make.

Then run the baseline. Karpathy: "Your very first run should always be to establish the baseline". Log it with status `keep` and description `baseline`.

## Start it in Codex

- Codex CLI 0.178.0 or newer: run `/goal` on its own, then send the brief below. Check your version with `codex --version`.
- A budget written only in the prompt is advisory. To stop at a token budget, ask for one when you set the goal. Codex sets a goal token budget only when you ask for one, and the goal stops with the status `budget_limited` when it runs out.
- Tell the user before you start: a night of tries uses a lot of tokens.

## Brief template

```md
Goal: make <metric> <lower/higher> with the overnight loop from $astra-overnight.

Metric: `<command> > run.log 2>&1`, then `grep "^<name>:" run.log`. <Lower/Higher> is better.
May change: <files or folders>
Read-only: <metric script, tests, data> and everything not listed above.
Per try: about <N> min. Kill at <2N> min and log crash.
Branch: astra-overnight/<tag>, from a clean tree. Never push. Never touch <main branch>.
Log: results.tsv, untracked: commit, metric, seconds, status, description.
Time budget: until <time> (about <N> h).
Token budget: <N> tokens.
First run: the baseline, unchanged.
Keep a change only if the number gets better, or stays equal with less code. Otherwise check the branch and HEAD, then git reset --keep to the last kept commit.
Don't stop to ask if you should continue.
```
