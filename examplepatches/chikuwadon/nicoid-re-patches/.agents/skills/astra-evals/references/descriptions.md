# Keep skill names clear and descriptions short

Codex CLI 0.178 leaves descriptions out of the skill list by default (the omit_skill_descriptions feature), so the model picks a skill by its name first. Descriptions still show in the skill picker and when that feature is off, and there Eric Provencher's warning applies: "But many descriptions are far too long, and when you add too many skills, Codex starts shortening their descriptions to fit. The model ends up seeing less of each description, making it harder to know which skill to pick."
- Say what the skill does and when to use it, in one or two sentences.
- This repo's validator caps a description at 300 characters. That number is ours, not OpenAI's.
- Codex 0.176.0 and later show only skill names and locations by default, so the name itself has to say what the skill does.

Codex shows the model only skill names, so call this skill by name: `$astra-evals ...`.
