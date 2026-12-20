---
name: astra-retro
description: Run a short retrospective when Codex makes the same mistake twice, then add or fix one short line in AGENTS.md. Use after a repeated mistake. Not for one-off errors or for rewriting the whole file.
---

# Retrospective after a repeated mistake

## Procedure

1. Confirm it is a repeat. Name both occurrences in one line each. If only one happened, stop and do nothing.
2. Find the cause in two or three sentences: missing context, a wrong command, an unstated convention, or an unclear Done when.
3. Check whether AGENTS.md already has a rule on it. If yes, fix or sharpen that line instead of adding a second one.
4. Write ONE short, concrete line that would have prevented both mistakes. Prefer a command or a path over general advice.
5. Show the diff of AGENTS.md. Back up the original first if the user has not committed it.
6. Check the file size. Codex reads 32 KiB by default (`project_doc_max_bytes`).
7. If the mistake belongs to one folder only, put the line in that folder's AGENTS.md.

## Don't

- Don't add a rule after a single mistake.
- Don't add more than one line per retro.
- Don't add vague rules such as "be careful" or "write good code".
- Don't touch files other than AGENTS.md.
- Don't put formatting and lint rules here.

## References

- references/edge-cases.md: read it when AGENTS.md is near 32 KiB, or one line is not enough.
- references/quotes.md: read it when you need OpenAI's exact words behind these rules.
