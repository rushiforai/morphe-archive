# Procedure details

OpenAI's GPT-6.3 Astra guide: "Try removing broad instructions about formatting, coding style, and frontend design one at a time."
It also says: "Keep the conventions, design requirements, and output formats your application relies on."
Codex best practices: "A short, accurate `AGENTS.md` is more useful than a long file full of vague rules."

## Procedure

All steps in full. SKILL.md shortens some of them.

1. Find the instruction files: the global `~/.codex/AGENTS.md` (an `AGENTS.override.md` next to it wins if it exists), the repo root `AGENTS.md`, and nested ones. OpenAI: "Files closer to your current directory override earlier guidance because they appear later in the combined prompt." The default size limit is 32 KiB (`project_doc_max_bytes`).
2. Back up every file first (for example `AGENTS.md.bak`). Never edit without a backup.
3. Sort each rule into one of two piles.
   - Cut candidates: broad formatting rules, generic coding style, frontend-design advice (OpenAI's 6.3 guide).
   - Also cut nags written for older models (Eric Provencher, OpenAI blog, Sep 2026, written for GPT-6 Astra): generic reminders to run tests, a rule to stop for review after the first implementation, and a rule to read a stack of docs or a full repo map before every edit.
   - Keep: repo layout, how to run, build, test and lint commands, conventions the project relies on, output formats the app parses, do-not rules, security rules, what done means and how to verify it.
4. Remove cut candidates one group at a time (formatting, coding style, frontend design, old nags). After each group, re-run the same 3 to 5 real tasks with the same reasoning settings and compare. If quality drops, put that group back and retry it rule by rule. Don't run a retest loop for every single rule. If you can't run the tasks now, write the retest plan into your report instead.
5. Rebuild the remaining text around four parts: Goal, Context, Constraints, Done when. Describe the result, not every step. Use only facts already in the files or visible in the repo. Don't invent a layout or context section.
6. Add what is missing:
   - Verification: what done means and the command that checks it.
   - Blocker rule: "change your approach within the task scope and continue" unless a real blocker requires stopping.
   - Scope limits. OpenAI notes that Astra 6.3 was "more likely to continue past warnings or take actions beyond what the user had asked it to do" in some evaluations, so keep explicit limits on files, actions and sandbox.
7. Keep the root file short. Move long material into task-specific markdown files (planning, code review, architecture) and link to them.
8. Write each new version next to its original with `.proposed` added (for example `AGENTS.md.proposed`) and show a unified diff against the original. Send the diff before any optional extra checks. Replace a real file only after the user accepts. If nobody can answer (a non-interactive run such as `codex exec`), leave the originals unchanged, keep the `.proposed` files and say so.

## Structure to aim for

```md
# AGENTS.md
## Layout and commands
<repo map, run, build, test, lint>
## Conventions
<only what the project really relies on>
## Do not
<scope limits, security, files never to touch>
## Done means
<how to verify, what to report>
## If blocked
<change approach within scope and continue; ask only before substituting a different result>
```

## Don't

The rules that SKILL.md leaves out or shortens.

- Don't cut everything at once. One group at a time, with a re-test.
- Don't cut conventions or output formats the project relies on.
- Don't add generic "always run the tests" reminders. Name the specific check in Done when instead.
- Don't add "stop and ask after the first step" rules.
- Don't change files outside the instruction files.
- Don't raise reasoning effort to fix a bad prompt. OpenAI: treat effort as "a tuning knob, not the primary way to recover quality".
