# Write and test the rules

## 1. Pick the rules

- "Keep formatting and other mechanical checks in CI. Save repository rules for the questions a reviewer would otherwise have to ask again."

## 2. Write each rule with its safe path

OpenAI's example, under a `## Code Review Rules` section of AGENTS.md:

```md
## Code Review Rules
### Breaking changes
Search for breaking changes in external integration surfaces:
- raw response item events (`rawResponseItem/*`), even while experimental
```

Then give the author a way out. The blog: "State the invariant and the safe path. The `rawResponseItem/*` rule identifies the compatibility risk. “Keep the existing name or add a backward-compatible event” gives authors a clear alternative."

Our fill-in template in the same shape (ours, not OpenAI's):

```md
## Code Review Rules
### <short name of the risk>
<What must stay true, in one sentence.>
- Flag: <the change that breaks it, described as an outcome>
- Safe path: <what the author should do instead>
```

Our example:

```md
### Public API responses
Fields in public API responses never disappear or change type.
- Flag: a removed, renamed or retyped field in a public response
- Safe path: keep the old field and add the new one next to it, or ship a new API version
```

Where rules go. The blog: "Scope rules to the code they govern. Put repository-wide guidance at the root and service-specific guidance in a nested `AGENTS.md`."
Keep them alive: "Keep rules durable and current. Describe outcomes, not function names that may change. Review updates to the rules and narrow or remove guidance that repeatedly produces noise."

## 3. Test the rules before you trust them

A prompt for it (ours):

```text
Make three throwaway branches for the "Public API responses" rule in AGENTS.md: one change that breaks it, one that follows its safe path, and one unrelated change. Review each branch and tell me which ones the rule flagged. Delete the branches after.
```
