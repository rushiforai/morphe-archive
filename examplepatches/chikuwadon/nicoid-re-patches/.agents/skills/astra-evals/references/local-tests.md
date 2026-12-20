# Optional: let local tests run without asking

Provencher: "You can use `AGENTS.md` to give it permission for a specific workflow you know is safe, such as a local test suite:"

```text
The local tests use disposable fixtures and have no production access. Run them, fix failures caused by the requested change, and rerun affected tests without asking for approval at each step.
```

Add this line only if every word of it is true for your project.
