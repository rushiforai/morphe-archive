---
name: astra-subagents
description: Run Codex subagents with GPT-6.3 Astra the way OpenAI documents it. Check that the work splits, give each agent one brief and its own files or worktree, wait for all, then merge on evidence. Use for parallel review, research or multi-part builds. Skip for one small change.
---

# Run subagents with Astra 6.3

Codex docs: "subagent workflows consume more tokens than comparable single-agent runs." Delegate only when the split pays for that.

## 1. Does the work split?

Delegate when:
- The task has "several parts that can move ahead independently" (OpenAI's GPT-6.2 Astra guide).
- The work is read-heavy.
- You want a fresh reviewer who did not write the code.

Keep it in one agent when:
- It is one small change, or every step needs the result of the step before.
- Several agents would edit the same files.

## 2. Plan the split before you spawn

1. Write one line per agent: its job, the files it may edit (or "read only"), and what it returns.
2. One writer per file. Readers can share files. Two writers on the same files run one after the other, or each in its own worktree (section 7).
3. Start with 2 to 4 agents.
4. Say whether to wait.
5. Model. Codex docs: "When the parent agent uses GPT-6.3 Astra or GPT-6.2 Sol, start with the same model and reasoning effort for its subagents."

## 3. Ask for it in plain words

OpenAI's example and a build split in the same shape: references/asking.md.

## 4. Give every agent a brief

Copy the brief template in references/brief.md and fill it in for each agent.

## 5. While they run

Codex's orchestrator prompt: "When you ask sub-agent to do the work for you, your only role becomes to coordinate them. Do not perform the actual work while they are working." and "If sub-agents are running, wait for them before yielding".
- Don't edit files an agent owns while it works.
- `/subagents` switches between this session's subagents.

## 6. Merge on evidence

1. Read each summary. Check its evidence (file:line, command output) before you accept a claim. A claim with no evidence goes back to that agent, or you check it yourself.
2. If two agents touched the same file, re-read the final file and fix the overlap yourself.
3. Run the project's checks once, on the merged result.
4. Review the merged diff with `/review`. Then finish: compare the result to the Done when, item by item, and end with one line on what the checks did not cover.
5. Close agents you no longer need.
6. Git, from the orchestrator prompt: "Do not amend a commit unless explicitly requested to do so." No `git reset --hard` or `git checkout --` unless the user approved it.

## 7. Parallel coding: worktrees

How to make a worktree, and Codex cloud: references/worktrees.md.

## Don't

- Don't spawn agents for one small change.
- Don't let two agents edit the same file in one checkout.
- Don't do an agent's work yourself while it runs.
- Don't paste raw logs back into the main chat.
- Don't let a subagent spawn more agents unless its brief says so.
- Don't treat "read only" in a brief as a sandbox.
- Don't accept a claim without its evidence.
- Don't run the full checks once per agent. Run them once after the merge.

## References

- references/brief.md: read it when you write each agent's brief.
- references/asking.md: read it when you word a request for subagents or want an example split.
- references/worktrees.md: read it when parallel agents or chats change code, or work must go on while the computer sleeps.
- references/setup.md: read it when you set up custom agents, cap how many run at once, or let Astra delegate on its own.
- references/sources.md: read it when you need OpenAI's exact words behind a step, or a source link.
