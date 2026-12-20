# SECURITY.md and the threat model

OpenAI's Codex Security write-up: "`AGENTS.md` keeps shared engineering instructions that establish consistent expectations. `SECURITY.md` tells Codex how your organization wants that reality evaluated and reported. A threat model describes the security reality of the system."

## 1. Write SECURITY.md and a threat model

Codex Security write-up: "a threat model would include details about assets, entry points, attacker-controlled inputs, trust boundaries, authentication assumptions, privileged operations, and risky components. Commit it as a separate file, `docs/security/threat-model.md`, so Codex Security can reference it during pull request reviews and security scans."
And: "If a threat model is not specified, Codex will regenerate the threat model for every security review." Their layout: SECURITY.md at the root, then docs/security/threat-model.md and docs/security/architecture.md.

Prompt to draft both (ours):

```text
Read the code and write docs/security/threat-model.md: assets, entry points, attacker-controlled inputs, trust boundaries, authentication assumptions, privileged operations and risky components. Mark every guess as a guess. Then write SECURITY.md: what counts as a finding here, how to rate severity, and what to ignore.
```
