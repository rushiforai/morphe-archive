---
name: astra-pick-effort
description: Pick the model, reasoning effort and speed for a task so GPT-6.3 Astra spends limits where they pay off. Use when starting work, changing effort, or when quality or cost looks wrong. Not for Persistent mode setup.
---

# Pick model, effort and speed

Fix the brief first (Goal, Context, Constraints, Done when), then tune effort.

## Astra or Sol

- Routine edits: GPT-6.2 Sol.
- Bugs that cross services, hard debugging, and work that is hard to check by eye: GPT-6.3 Astra.
- Choose the model on purpose.

## Effort for Astra 6.3

1. Start at medium.
2. Use low for small, clear edits.
3. Move up to high, then xhigh or max, only when your own evals show it helps.
4. Compare on the same tasks with the same settings. Note pass rate, time and cost.
5. For a long run that can check its own progress, consider Persistent mode instead. Tell the user they can type `$astra-persistent-mode` to set it up.
6. In the API, leave room for output. OpenAI recommends "reserving at least 25,000 tokens for reasoning and outputs".
7. In Codex the setting is `model_reasoning_effort`. This repo's profile (`codex -p astra`) sets `gpt-6.3-astra` at `medium`.

## Speed

Use Fast only when waiting costs you more than the credits.

## Don't

- Don't raise effort to cover a vague prompt.
- Don't default to xhigh or max without evals.
- Don't combine a fixed effort with Persistent mode in one request.
- Don't change settings in the middle of a comparison.
- Don't spend Astra 6.3 on routine edits that Sol handles.

## References

- references/quotes.md: read it when you need OpenAI's words, numbers or examples behind a step, or Fast pricing.
