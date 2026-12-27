# Run the review

Codex docs: "Type `/review` to open the CLI review presets. Codex starts a dedicated reviewer that reads the selected diff and reports prioritized, actionable findings without changing your working tree."
And: "The review appears as a turn in the transcript. Set `review_model` in `config.toml` when you want reviews to use a different model from the current session."

Optional, in `~/.codex/config.toml` (our example: everyday work on another model, reviews on Astra):

```toml
review_model = "gpt-6.3-astra"
```

The blog is clear about its limits: "Codex Code Review is still an additional reviewer; tests, branch protections, and required approvals continue to provide hard enforcement."
