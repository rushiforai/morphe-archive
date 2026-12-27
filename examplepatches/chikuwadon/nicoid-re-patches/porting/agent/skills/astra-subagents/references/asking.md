# Ask for it in plain words

Codex can open this skill on its own. You can also call it by name: `$astra-subagents ...`.

Codex docs: "Ask for subagents or parallel agent work directly." Phrases that work: "spawn two agents", "delegate this work in parallel", "use one agent per point".

OpenAI's own example:

```text
Review this branch with parallel subagents. Spawn one subagent for security risks, one for test gaps, and one for maintainability. Wait for all three, then summarize the findings by category with file references.
```

A build split in the same shape:

```text
Spawn three agents. Agent 1 changes only server/. Agent 2 changes only web/. Agent 3 is read only and writes the test plan. Wait for all three, then merge, run the proof command once and report.
```
