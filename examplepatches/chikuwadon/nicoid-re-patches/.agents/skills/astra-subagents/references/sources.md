# OpenAI's words behind each step, and sources

OpenAI's GPT-6 Astra prompting guide: "The model may delegate less often than desired for your workflow. Specify when and how much it should use subagents for parallel work."

## 1. Does the work split?

Delegate when:
- The work is read-heavy. Codex docs: "use parallel agents for read-heavy tasks such as exploration, tests, triage, and summarization."

Keep it in one agent when:
- Several agents would edit the same files. Codex docs: "Be more careful with parallel write-heavy workflows, because agents editing code at once can create conflicts and increase coordination overhead."

## 2. Plan the split before you spawn

- Start with 2 to 4 agents. This is our default, not an OpenAI number. More agents means more tokens and more merging.
- Say whether to wait. Codex docs: "A good subagent prompt should explain how to divide the work, whether Codex should wait for all agents before continuing, and what summary or output to return."

## 5. While they run

- Astra prompting guide: "Messages that you send to other agents and your final answer may be read by a human, so ensure they are legible."

## 6. Merge on evidence

- Run the project's checks once, on the merged result. OpenAI's testing prompt: "Once those pass, broaden or repeat testing only when new changes, failures, or unresolved concerns justify it".
- Close agents you no longer need. Codex's prompt: "When you're done with a sub-agent, don't forget to close it".

## Sources

- Codex docs, Subagents: developers.openai.com/codex/subagents
- OpenAI GPT-6 Astra prompting guide, bundled in openai/codex at codex-rs/skills/src/assets/samples/openai-docs/references/prompting-guide.md
- Codex prompts in openai/codex: codex-rs/core/templates/agents/orchestrator.md and codex-rs/core/templates/collab/experimental_prompt.md
- Codex best practices: learn.chatgpt.com/guides/best-practices
- Long-running work and worktrees: learn.chatgpt.com/docs/long-running-work and learn.chatgpt.com/docs/environments/git-worktrees
- Codex cloud: learn.chatgpt.com/docs/cloud
- OpenAI's GPT-6.2 Astra guide: learn.chatgpt.com/guides/prompting-gpt-6-2-astra
