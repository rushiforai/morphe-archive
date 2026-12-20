# Optional setup

## Custom agents (optional)

Codex docs: "~/.codex/agents/ for personal agents or .codex/agents/ for project-scoped agents". Required: name, description, developer_instructions. Optional: model, model_reasoning_effort. If you leave them out, Codex takes them from the spawn call or the agent defaults first, then from the parent. A newly selected model may use its own default effort.

`.codex/agents/reviewer.toml`:

```toml
name = "reviewer"
description = "Read-only reviewer for a finished diff. Finds bugs, security risks and missing tests."
developer_instructions = """
Review only. Do not edit files.
Findings first, ordered by severity, each with file:line and how to show it fails.
If you find nothing, say so and name what you could not check.
Return at most 15 lines.
"""
```

Cap how many agents run at once in `~/.codex/config.toml`. 4 is our pick; OpenAI's examples use 6 and 8.

```toml
[agents]
max_concurrent_threads_per_session = 4
```

## Let Astra delegate on its own (optional)

With this repo's AGENTS.md, Codex starts subagents only when the user asks for parallel work. In a project where parallel work pays off, add OpenAI's line from the Astra prompting guide to that project's AGENTS.md:

```text
If at any point you can parallelize work by delegating tasks to another agent (no matter if you are the root or subagent), you should do so using collaboration tools if it could save time or improve quality.
```
