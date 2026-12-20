---
name: astra-tune-instructions
description: Audit and trim AGENTS.md, custom instructions and prompts for GPT-6.3 Astra, one group of rules at a time, with backups and a diff. Use when instructions were written for older models. Skip for writing a new task brief.
---

# Tune instructions for Astra 6.3

Scope: edit only the instruction files the user names (AGENTS.md, custom instructions, prompt files). Touch no code.

## Procedure

1. Find the instruction files: the global `~/.codex/AGENTS.md` (an `AGENTS.override.md` next to it wins if it exists), the repo root `AGENTS.md`, and nested ones.
2. Back up every file first (for example `AGENTS.md.bak`). Never edit without a backup.
3. Sort each rule into one of two piles.
   - Cut candidates: broad formatting rules, generic coding style, frontend-design advice.
   - Also cut nags written for older models: generic reminders to run tests, a rule to stop for review after the first implementation, and a rule to read a stack of docs or a full repo map before every edit.
   - Keep: repo layout, how to run, build, test and lint commands, conventions the project relies on, output formats the app parses, do-not rules, security rules, what done means and how to verify it.
4. Remove cut candidates one group at a time (formatting, coding style, frontend design, old nags). After each group, re-run the same 3 to 5 real tasks with the same reasoning settings and compare. If quality drops, put that group back and retry it rule by rule. If you can't run the tasks now, write the retest plan into your report instead.
5. Rebuild the remaining text around four parts: Goal, Context, Constraints, Done when.
6. Add what is missing:
   - Verification: what done means and the command that checks it.
   - Blocker rule: "change your approach within the task scope and continue" unless a real blocker requires stopping.
   - Scope limits.
7. Keep the root file short.
8. Write each new version next to its original with `.proposed` added (for example `AGENTS.md.proposed`) and show a unified diff against the original. If nobody can answer (a non-interactive run such as `codex exec`), leave the originals unchanged, keep the `.proposed` files and say so.

## Don't

- Don't invent a layout or context section.
- Don't replace a file without a backup, a diff and the user's OK.
- Don't raise reasoning effort to fix a bad prompt.

## References

- references/procedure.md: read it when you need a step in full or the target structure.
- references/evals.md: read it when you run evals or move API code to Astra 6.3.
