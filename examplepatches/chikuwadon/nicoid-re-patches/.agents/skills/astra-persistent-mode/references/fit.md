# Is it a fit?

OpenAI: "Persistent mode gives Astra more time to work on a single task than it would typically spend, even at `max` reasoning effort." In the API the deadline is 24 hours.

OpenAI: it is "especially useful for tasks where the model can evaluate its own progress, such as refining a design, resolving scheduling conflicts, or testing a solution".
- Skip it for quick scoped tasks and everyday work. OpenAI's launch page: "At medium effort, a setting people more commonly use for day-to-day work, GPT-6.3 Astra achieves the highest scores and the lowest cost per task across key benchmarks."
- Cost: Codex docs say "Persistent mode can use substantially more tokens on some tasks." The API docs say "Persistent reasoning can increase token usage and cost." Tell the user before you start.
