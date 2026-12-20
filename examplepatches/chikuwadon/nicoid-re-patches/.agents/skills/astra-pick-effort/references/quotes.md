# OpenAI's words behind each step

OpenAI: "Treat `reasoning.effort` as a tuning knob, not the primary way to recover quality." Fix the brief first (Goal, Context, Constraints, Done when), then tune effort.

## Astra or Sol

OpenAI's Codex prompting guide: "Start with GPT-6.2 Sol for everyday coding. For a bug that spans several services, try GPT-6.3 Astra and ask it to trace the failure, fix it, and verify the result."

- Codex CLI 0.178.0: "New chats default to GPT-6.3 Astra for eligible consumer and business accounts with no model configured." Choose the model on purpose.

## Effort for Astra 6.3

- Start at medium. OpenAI's launch page: "At medium effort, a setting people more commonly use for day-to-day work, GPT-6.3 Astra achieves the highest scores and the lowest cost per task across key benchmarks."
- Use low for small, clear edits. The Codex best-practices line "For GPT-6 Astra, start with **Light** (`low` in configuration)." names GPT-6 Astra, not 6.3. For 6.3, OpenAI's launch page points to medium.
- Move up to high, then xhigh or max, only when your own evals show it helps. OpenAI on xhigh: "Only use when your evals show a clear benefit that justifies the extra latency and cost."
- For a long run that can check its own progress, consider Persistent mode instead. Tell the user they can type `$astra-persistent-mode` to set it up. You can use "a fixed reasoning effort or persistent reasoning, but not both in the same request."
- In the API, leave room for output. OpenAI recommends "reserving at least 25,000 tokens for reasoning and outputs".

## OpenAI's examples per level

From OpenAI's model selection guide:
- Low: "Turning a clear brief into polished work that follows your existing style and conventions."
- Medium: "Revising an app to match a mockup while keeping its existing features working."
- Extra high: "Comparing conflicting studies and testing which assumptions could change your decision."

## Speed

OpenAI help center: "On personal plans, Fast generally costs 2× the Standard credit rate, including for GPT-6.3 Astra. GPT-6.3 Astra doesn't support Ultrafast." Codex pricing page: "On ChatGPT Business, Fast uses the Standard rate through December 31, 2026." Use Fast only when waiting costs you more than the credits.
