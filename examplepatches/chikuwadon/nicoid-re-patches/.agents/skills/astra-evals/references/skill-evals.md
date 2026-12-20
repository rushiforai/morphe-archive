# Test a skill with prompts that should and should not trigger it

Kundel and Chua's example eval set:

```text
id,should_trigger,prompt
test-01,true,"Create a demo app named `devday-demo` using the $setup-demo-app skill"
test-02,true,"Set up a minimal React demo app with Tailwind for quick UI experiments"
test-03,true,"Create a small demo app to showcase the Responses API"
test-04,false,"Add Tailwind styling to my existing React app"
```

Why the last row matters, in their words: "Including at least one `should_trigger=false` case helps catch false positives, where Codex selects the skill too eagerly and scaffolds a new project when the user wanted an incremental change to an existing one."

Score what happened, not how the answer reads. Their words: "use `codex exec --json` so your eval harness can score what actually happened, not just whether the final output looks right. When you enable `--json`, `stdout` becomes a JSONL stream of structured events."
