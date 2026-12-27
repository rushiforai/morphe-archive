# Auto-review and rules

## 5. Auto-review instead of full access

Auto-review docs: "To use Auto-review, set `approvals_reviewer = "auto_review"` with an eligible interactive approval policy, such as `approval_policy = "on-request"`."

- "With `approval_policy = "never"`, Codex doesn't send interactive approval requests to the reviewer."
- "ChatGPT plans exclude eligible Auto-review checks from Codex usage limits."
- "In the CLI, run `/approve` to open **Auto-review Denials**. Select one of the last 10 denials for the task to approve one retry of that exact action in the same context."
- To change the policy, copy all of it first. Docs: "Omitted rules drop out of the replacement."

## 6. Make risky commands ask first

Rules docs example, shortened (the full one also lists `match` and `not_match` test commands):

```python
prefix_rule(
    pattern = ["gh", "pr", "view"],
    decision = "prompt",
    justification = "Viewing PRs is allowed with approval",
)
```

"Codex scans `rules/` under every active config layer at startup, including ... the user layer at `~/.codex/rules/`. Project-local rules under `<repo>/.codex/rules/` load only when the project `.codex/` layer is trusted."

Write one `decision = "prompt"` rule for each command that must get approval first, such as `git push` or a deploy script (ours). A prompt can go to Auto-review instead of you. For a human yes every time, set `approvals_reviewer = "user"` with `approval_policy = "on-request"`. Test it before you trust it:

```shell
codex execpolicy check --pretty \
  --rules ~/.codex/rules/default.rules \
  -- gh pr view 7888 --json title,body,comments
```
