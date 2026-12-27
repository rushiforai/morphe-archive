---
name: astra-spec-first
description: Plan a bigger build with GPT-6.3 Astra before writing code. Interview the user, write a short spec or PLANS.md, mock up UI as HTML, then build piece by piece. Use for new features, apps and UI. Skip for small fixes.
---

# Spec first, then build

## Procedure

1. Interview. Ask the user the questions that change the result: who it is for, what done looks like, must-haves, non-goals, constraints (stack, files not to touch, deadlines). Ask in one batch, 5 questions or fewer, each with a suggested default. If nobody can answer (a non-interactive run such as `codex exec`), don't stop: use the defaults, mark them "assumed" under Open questions, write the spec and the mockup, then stop before real code.
2. Spec. Write a short spec (or `PLANS.md` for long work) from the answers: use the template in references/spec.md.
3. Mockup for UI work. Before real code, make one static HTML file that shows the main screens with real-looking data. Let the user react to it. Change the spec if the mockup changes the plan.
4. Build piece by piece, in the spec's order. After each piece, run its check and show the result before starting the next one.
5. Keep the spec current. When a decision changes, update the spec in the same step.

## Don't

- Don't build the whole thing in one pass.
- Don't skip the interview when the request is vague.
- Don't ask questions the code or docs already answer.
- Don't start real UI code before the user has seen the mockup.
- Don't run a swarm of subagents for one build. Use subagents only for bounded, independent pieces.

## References

- references/spec.md: read it when you write the spec.
- references/interview.md: read it when nobody can answer the interview (a non-interactive run).
- references/sources.md: read it when you need the source of this flow or the Plan mode keys.
