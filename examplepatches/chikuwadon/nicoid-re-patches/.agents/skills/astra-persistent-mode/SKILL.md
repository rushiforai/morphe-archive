---
name: astra-persistent-mode
description: Decide whether a task suits GPT-6.3 Astra Persistent mode, start it the right way, and write the brief with a time budget and checks. Use for long hard tasks that can check their own progress. Skip for everyday work.
---

# Persistent mode for Astra 6.3

Use it only with a verifier that can fail: a test, a constraint check or a measurable target Astra can run itself. If nothing can fail, Persistent mode has nothing to aim at.

## Procedure

1. Confirm the task has a self-check. If not, write one first (a test, a script, a number to hit).
2. Fill the template in references/brief.md. Give a time budget in plain words.
3. Start Persistent mode (how: references/start.md), then send the brief.
4. Read the progress updates. Steer only if the direction is wrong.

## Don't

- Don't use Persistent mode when nothing can check progress.
- Don't combine it with a fixed reasoning effort in the same request.
- Don't use it for small tasks.
- Don't skip the scope limits. Astra 6.3 may "continue past warnings or take actions beyond what the user had asked it to do".
- Don't expect a mid-turn steering message to extend the deadline.
- Don't hide the cost. Tell the user it can increase token usage and cost.

## References

- references/fit.md: read it when you decide if a task fits, or before you tell the user the cost.
- references/start.md: read it when you start Persistent mode in Codex CLI, the desktop app or the API.
- references/brief.md: read it when you write the brief.
