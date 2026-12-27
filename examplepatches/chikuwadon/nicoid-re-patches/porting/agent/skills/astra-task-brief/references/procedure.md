# Procedure details

Codex best practices: "A good default is to include four things in your prompt:" Goal, Context, Constraints, Done when.
OpenAI's prompting guide: "For GPT-6.3 Astra, describe the result you need, how to verify it, and which decisions the model can make on its own."
OpenAI on reasoning models: they "usually work best when you give them a clear goal, strong constraints, and an explicit output contract without prescribing every intermediate step."

Codex docs: "Starting in 0.176.0, the default list includes only names and locations." The model sees skill names, not their descriptions, so call this skill by name: `$astra-task-brief ...`.

## Procedure

All steps in full. SKILL.md shortens some of them.

1. Read the rough request. Look in the repo for the files, errors and commands it refers to. Do not make up details.
2. Write the four parts:
   - Goal: the result the user wants, in one or two sentences. Describe the result, not the steps.
   - Context: relevant files, folders, error messages, links, examples.
   - Constraints: what must not change, scope limits, conventions, forbidden actions, and the decisions the model may make on its own.
   - Done when: observable conditions that mean the work is finished. Use numbers where you can (size, time, count).
3. Add a proof command: how Astra can check the result itself (a test, a command, a measurable number). OpenAI: "define how to verify the result and give the model room to try different approaches."
4. Add the blocker rules (below).
   - They are under If blocked in references/template.md.
5. If the work is a judgment call, ask for the judgment first. Example: "what is the best structure, and why? Then build it."
6. Print the brief before you start, even a short one. Ask only about gaps that change the result and that the repo can't answer. If nobody can answer (a non-interactive run such as `codex exec`), write your assumptions into the brief and continue. Then run it.

## Don't

The rules that SKILL.md shortens, in full.

- Don't add a rule to stop and ask after the first step. OpenAI's blog: "A requirement to stop for review after the first implementation will pull the model toward an earlier stopping point".
- Don't leave scope open. Astra 6.3 may "continue past warnings or take actions beyond what the user had asked it to do", so list what it must not touch.
