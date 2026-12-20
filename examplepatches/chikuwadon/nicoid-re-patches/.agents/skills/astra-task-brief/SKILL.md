---
name: astra-task-brief
description: Turn a rough request into a brief for GPT-6.3 Astra with Goal, Context, Constraints, Done when, a proof command and blocker rules. Use before a non-trivial coding task. Skip for one-line fixes.
---

# Write the task brief for Astra 6.3

## Procedure

1. Read the rough request. Look in the repo for the files, errors and commands it refers to. Do not make up details.
2. Write the four parts:
   - Goal: the result the user wants, in one or two sentences. Describe the result, not the steps.
   - Context: relevant files, folders, error messages, links, examples.
   - Constraints: what must not change, scope limits, conventions, forbidden actions, and the decisions the model may make on its own.
   - Done when: observable conditions that mean the work is finished. Use numbers where you can (size, time, count).
3. Add a proof command: how Astra can check the result itself (a test, a command, a measurable number).
4. Add the blocker rules from references/template.md (If blocked).
5. If the work is a judgment call, ask for the judgment first.
6. Print the brief before you start, even a short one. Ask only about gaps that change the result and that the repo can't answer. If nobody can answer (a non-interactive run such as `codex exec`), write your assumptions into the brief and continue. Then run it.

## Don't

- Don't prescribe every intermediate step.
- Don't write "run the tests" as boilerplate. Name the specific check that proves Done when.
- Don't add a rule to stop and ask after the first step.
- Don't leave scope open.
- Don't invent files, errors or numbers that are not in the request or the repo.
- Don't silently pick one reading of an ambiguous input (for example "1,234" as 1234 or as 1.234). Name the choice in the brief and in the final report.
- Don't raise reasoning effort instead of fixing the brief.

## References

- references/template.md: read it when you write the brief. It has the blocker rules.
- references/procedure.md: read it when you need a step or rule in full, with its quote or example.
- references/notes.md: read it when the brief is for writing, long unattended work or big vague work.
