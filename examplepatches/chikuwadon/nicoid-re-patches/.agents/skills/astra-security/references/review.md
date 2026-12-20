# Security review

## 2. Run the review

Codex Security scan. The write-up passes its own context file to --knowledge-base; point it at the threat model you just wrote:

```shell
npx @openai/codex-security scan . \
  --knowledge-base docs/security/threat-model.md
```

For Codex Cloud reviews, commit the threat model and link it in the repository's Cloud settings.

In a Codex chat (ours):

```text
Review this diff for security issues. Use SECURITY.md and docs/security/threat-model.md. Findings first, by severity, each with file:line and how to show it fails. Then list what you did not check.
```

An empty findings list does not prove the code is safe when the review did not cover everything. Before you call it done, read the "did not check" list and cover those parts, then run the proof command, check the result in the real target and review your diff.
