# PR comments and whole-codebase scans

## 5. Turn repeated PR comments into rules

From OpenAI's "Maintaining software with the GPT-6 family": "I commented on its pull requests, then asked Astra to look at my comments, incorporate my feedback, and develop a new prompt to scan our entire codebase."

A prompt for it (ours; it needs the GitHub CLI, gh, signed in):

```text
Read the review comments on my last 20 merged pull requests. Find the points I made more than once. For each, draft a Code Review Rule for AGENTS.md with the invariant and a safe path. Show me the drafts and don't edit AGENTS.md yet.
```

Then test each new rule as in step 3.

## 6. Scanning a whole codebase

Same post: "In this comparison, GPT-6.1 Sol Ultra produced 92% as many findings as GPT-6 Astra Ultra at 14% of the API cost."
That test used older models (GPT-6.1 Sol Ultra against GPT-6 Astra Ultra), not GPT-6.3 Astra. Our advice: for a wide scan, run the cheaper model on a sample first, compare its findings with Astra's, then pick the model for the full run.
