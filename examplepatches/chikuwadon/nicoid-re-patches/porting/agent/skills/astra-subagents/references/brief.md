# Give every agent a brief

Fill this in for each agent:

```md
Role: explorer, worker or reviewer
Goal: <one result>
Read: <files or folders>
Edit: <files it may change, or "read only">
You are not alone in this repo. Other agents work here at the same time. Do not edit, revert or reformat anything outside your Edit list.
Spawning: you may not spawn agents yourself.
Machine: run at most <N> builds or tests at once. Before you finish, stop the background jobs you started and delete your temp files.
Return: at most 15 lines. Findings with file:line, files changed, the command you ran and its result. No raw logs.
Done when: <observable condition>
```

Where the lines come from:
- Codex's own multi-agent prompt: "When spawning multiple agents, you must tell them that they are not alone in the environment so they should not impact/revert the work of others." and "you must tell them if they are allowed to spawn sub-agents themselves or not."
- OpenAI's GPT-6.2 Astra guide: "When several agents share the machine, ask each to consider how many builds or tests it needs to run at once" and "have each agent stop the background jobs it started and remove the temporary files it created".
- Codex docs: "Return summaries from subagents instead of raw intermediate output." The 15-line cap is ours.

"Read only" in a brief is a request, not a lock. Codex docs: "Subagents inherit the parent turn's current sandbox and approval settings", and custom instructions "don't create a separate read-only sandbox."
