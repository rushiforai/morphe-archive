---
name: astra-wiki
description: Keep a project wiki in docs/wiki that Codex reads before a task and updates after it, so the next chat knows what this one learned. Use to set it up, file decisions and gotchas, answer from it, or check it for stale pages. Based on Andrej Karpathy's LLM Wiki idea.
---

# Project wiki for Astra 6.3

A new Codex chat does not see earlier chats. Local memories, when turned on, carry only part of what they learned, so keep shared project knowledge in the repository. AGENTS.md holds the short hard rules. The wiki holds the rest: why things are the way they are, what broke before and how to run what.

## Layout

```
docs/wiki/
  index.md     one line per page: a link and a one-line summary
  log.md       append-only, newest entry at the bottom
  <topic>.md   one topic per page
```

Log entries start with a fixed prefix, as the gist suggests, so they are easy to grep:

```
## [2026-12-18] decision | Cache moves to SQLite
```

Entry types: `setup`, `decision`, `gotcha`, `howto`, `query`, `lint`.

## After a task (file it)

Ask one question: what did this task teach that the next chat would need?
- A decision and its reason: add it to the decisions page, with the date.
- Something broke and you found the fix: add it to gotchas.
- A new command or step: update the how-to page.

Update the page, update its line in `index.md`, and add one entry to `log.md`. If the task taught nothing new, skip it. Most small tasks add nothing.

## Rules

- The code and the tests win. If the wiki disagrees with them, fix the wiki.
- Never put secrets, keys, tokens, passwords or personal data in the wiki.
- One topic per page, kept short. Link to files by path instead of pasting code.
- Commit wiki changes together with the task they belong to.

## References

- references/setup.md: read it when you set up the wiki, change its layout, or need the idea behind it.
- references/query.md: read it when you answer a question from the wiki.
- references/lint.md: read it when you check the wiki for stale pages.
