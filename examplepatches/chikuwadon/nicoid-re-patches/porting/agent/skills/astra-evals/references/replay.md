# Test one AGENTS.md rule with a replay

Roim's prompt, ready to paste (the blog ran it with GPT-6.1 Sol at Medium):

```text
Look through my recent Codex sessions and find one AGENTS.md instruction that appears to have misdirected an agent or caused unnecessary work. Choose the original session prompt where that happened. Replay that same prompt twice from the same repository snapshot and model:
1. With the current AGENTS.md instruction unchanged.
2. With only that one instruction removed or fixed.
Compare task quality, agent behavior, tool calls, token usage, runtime, and cost. Show the instruction and whether updating it helped.
```

To test a rule you want to add, use the same two runs the other way round: without the rule, then with it. This variant is ours.
