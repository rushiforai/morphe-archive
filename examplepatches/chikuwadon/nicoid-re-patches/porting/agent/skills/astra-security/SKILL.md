---
name: astra-security
description: Find security holes and keep secrets away from Codex with GPT-6.3 Astra. Write SECURITY.md and a threat model, run a review, block .env with an opt-in permission profile, sandbox local MCP servers, use Auto-review instead of full access, and make risky commands ask first.
---

# Security reviews and secrets with Astra 6.3

## 1. Write SECURITY.md and a threat model

Open references/threat-model.md for the layout (SECURITY.md at the root, docs/security/threat-model.md) and the drafting prompt. Write both files.
Mark every guess as a guess.

## 2. Run the review

Open references/review.md for the scan command and the chat prompt, and run the review.
Before you call it done, read the "did not check" list and cover those parts, then run the proof command, check the result in the real target and review your diff.

## 3. Keep secrets away from the agent (opt-in)

Open references/permissions.md for the profile (denies `**/*.env` and `secrets`) and where to put it.
This repo does not turn it on for you. Our warning: a test or dev server that reads .env inside the sandbox stops working once .env is denied. Try it on one project first.

## 4. Sandbox local MCP servers

Example: references/permissions.md.
Do the same for each local MCP server: one profile, only the folders it needs, network off unless it needs the network.

## 5. Auto-review instead of full access

```toml
approvals_reviewer = "auto_review"
approval_policy = "on-request"
```

Before you change an existing policy, copy all of it: omitted rules drop out of the replacement. Details: references/approvals.md.

## 6. Make risky commands ask first

Write one `decision = "prompt"` rule for each command that must get approval first, such as `git push` or a deploy script (ours). A prompt can go to Auto-review instead of you. For a human yes every time, set `approvals_reviewer = "user"` with `approval_policy = "on-request"`. Test it before you trust it:

```shell
codex execpolicy check --pretty \
  --rules ~/.codex/rules/default.rules \
  -- gh pr view 7888 --json title,body,comments
```

## Don't

- Don't turn on the .env deny profile for every project before you check that the app still starts.
- Don't read an empty findings list as "secure" when the review covered only part of the code.
- Don't leave a stdio MCP server outside the sandbox. Wrap it with `codex sandbox`.
- Don't put real secrets in AGENTS.md, SECURITY.md or the threat model.
- Don't drop tests, branch protection or required approvals because Codex reviews the code. It is one more reviewer.

## References

- references/threat-model.md: read it when you write SECURITY.md or the threat model.
- references/review.md: read it when you run a security review, with the scan command or in a chat.
- references/permissions.md: read it when you block .env or secrets, or sandbox a local MCP server.
- references/approvals.md: read it when you set up Auto-review or a rule that makes a command ask first.
- references/sources.md: read it when you need a source link.
