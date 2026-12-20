# Migrations and big refactors

## 4. Migrations

A migration (framework, language version, library, database) is many passes.
1. Split it into parts that can ship one by one.
2. For each part, write a short ExecPlan in the repo (template below).
3. Keep the decision log in the plan. Codex's migration use case: "record every decision". Add the reason for each one.
4. Migrate one part, run its check, commit, update the plan. Then the next part.
5. Remove the old version as soon as nothing uses it.

Our template:

```md
# ExecPlan: <part>
Goal: <what moves to what>
Files: <paths>
Steps:
1. <step>
Check: <command that proves this part works>
Rollback: <how to undo this part>
Decisions:
- <date>: <decision>, because <reason>
```

## 6. Big refactors in parallel

- Only if the user asked for parallel work: one theme per agent, one writer per file. Plan the split with $astra-subagents.
- Parts that edit the same files run in separate worktrees. Codex best practices list this mistake: "Running live tasks on the same files without using Git worktrees".
- A long migration that can check its own progress: tell the user it may suit Persistent mode, and that they can call $astra-persistent-mode by name.
- Finish: run the smallest check, then the project's own checks, on the merged result. Review the diff and remove or flag changes outside the task scope. End with one line on what the checks did not cover.
