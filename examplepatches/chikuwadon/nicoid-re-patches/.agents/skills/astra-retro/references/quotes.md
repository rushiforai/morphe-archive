# OpenAI's words behind this skill

Codex best practices: "When Codex makes the same mistake twice, ask it for a retrospective and update `AGENTS.md`." Also: "A short, accurate `AGENTS.md` is more useful than a long file full of vague rules."

## Procedure

7. If the mistake belongs to one folder only, put the line in that folder's AGENTS.md. OpenAI: "Files closer to your current directory override earlier guidance because they appear later in the combined prompt."

## Don't

- Don't put formatting and lint rules here. OpenAI suggests you "reserve formatting and lint checks for CI."
