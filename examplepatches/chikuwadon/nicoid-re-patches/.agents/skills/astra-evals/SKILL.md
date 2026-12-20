---
name: astra-evals
description: Check that an AGENTS.md rule or a skill really helps before you keep it. Replay a past Codex session with and without one rule, and test a skill with prompts that should and should not trigger it, scored from codex exec --json events. Use after adding or changing a rule or skill.
---

# Check that a rule or skill really helps

Every rule in AGENTS.md and every skill costs attention on every task. Keep the ones that change what Codex does for the better, and remove the rest.

## 1. Test one AGENTS.md rule with a replay

Roim's prompt, ready to paste, is in references/replay.md.
- One rule per replay. The snapshot, the model and the prompt stay the same; only the rule changes.
- A replay runs the task twice, so it costs two runs. Test the rules you doubt, not every line.

## 2. Test a skill with prompts that should and should not trigger it

Kundel and Chua's example eval set is in references/skill-evals.md.

Steps:
1. Write 4 to 10 prompts for your skill in the same CSV shape: some that name the skill, some that only describe the task, and at least one that should not trigger it. The 4 to 10 range is ours.
2. Run each prompt on its own copy of the repo, so runs don't mix: `codex exec --worktree --sandbox workspace-write --json "PROMPT" > evals/test-01.jsonl` (codex exec is read-only by default, and a skill that builds something needs to write), or a temporary clone.
3. Score what happened, not how the answer reads.
4. Open one JSONL file first and see which event types your Codex version writes. Then score each row from those events: which commands ran, which files changed, and whether the skill's work happened. For should_trigger=true the skill's work must be there; for false it must not.
5. Fix the skill (often its name or description), then rerun the same CSV. Keep the CSV next to the skill so you can rerun it after every change.

## 3. Keep, fix or remove

- The replay shows the rule helps (better result, fewer tool calls, lower cost): keep it.
- No difference: remove it with $astra-tune-instructions. Same result with less text.
- It hurts: remove or fix it. If the old mistake comes back, add one line with $astra-retro.
- A skill that fails its should_trigger=false row: narrow its name and description, then rerun.

## Don't

- Don't judge a rule or skill by one run or by how the final answer reads.
- Don't change two rules in one replay.
- Don't replay on a different snapshot or model than the original run.
- Don't skip the should_trigger=false case.
- Don't run evals in your working checkout. Use a worktree or a temporary clone.
- Don't invent JSONL event names. Read a real file first.
- Don't keep a rule because it sounds right. Keep it because the replay shows it helps.

## References

- references/replay.md: read it when you test an AGENTS.md rule.
- references/skill-evals.md: read it when you test a skill.
- references/descriptions.md: read it when you fix a skill's name or description.
- references/local-tests.md: read it when you want local tests to run without asking.
- references/sources.md: read it when you need the sources behind this skill.
