# How to start

- Codex CLI 0.178.0 or newer: "run /goal on its own, then send your task. Use /persistent to toggle Persistent mode and Tab to steer the current turn, even while it sleeps." On the Codex GitHub repo (issue 68489), fcoury-oai adds: "Enter /goal by itself, then send just the task." and "When Persistent mode is available, `/goal <task>` is sent as ordinary text." Check your version with `codex --version`.
- Desktop app: "In the ChatGPT desktop app, go to Settings > General and turn on Persistent mode. This adds the infinity button (∞) to the model picker." Also: "When the app shows Resting, Codex is waiting between checks and uses no model tokens."
- API (Responses API, beta): "set `reasoning.experimental.persistent.deadline` to `"24h"`, the only supported value. Include the hosted `clock` tool and leave reasoning effort unset."
  - "You can use a fixed reasoning effort or persistent reasoning, but not both in the same request."
  - "time spent in the queue counts towards the deadline you set"
  - "you should repeat the original `reasoning` settings and `tools`, including `clock`, on each continuation."
  - "Steering messages that are sent mid-turn don't extend the deadline."
