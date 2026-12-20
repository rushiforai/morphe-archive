---
name: astra-code-review
description: Make Codex review pull requests with your project's own rules. Write two or three Code Review Rules in AGENTS.md, each with the invariant and a safe path, test them on three changes, then run /review. Use when reviewers keep repeating the same comment. Skip formatting checks.
---

# Review code with your own rules

Codex can open this skill on its own. You can also call it by name: `$astra-code-review ...`.

## 1. Pick the rules

- "Start with a consequential, non-obvious invariant. Encode a check reviewers repeatedly explain, such as a compatibility requirement or data boundary. If removing a rule would not change the review, leave it out."
- Start small: "add two or three rules to the applicable `AGENTS.md` file and open a representative pull request."

## 2. Write each rule with its safe path

Template and examples: references/rules.md.

## 3. Test the rules before you trust them

The blog: "Try one change that should trigger the rule, one safe counterexample, and one unrelated change."
- The change that should trigger: the review flags it.
- The safe counterexample: no finding. If it is flagged, narrow the rule or make the safe path clearer.
- The unrelated change: the rule does not come up.

## 4. Run the review

Codex docs: "Type `/review` to open the CLI review presets. Codex starts a dedicated reviewer that reads the selected diff and reports prioritized, actionable findings without changing your working tree."

Without the chat: `codex review --uncommitted` reviews your local changes, and `codex review --base origin/main` reviews a branch. A bare `codex review` with no scope fails on Codex 0.178.0.

A useful report puts findings first, the most severe first, each with file and line. If there are no findings, it says so and names what it could not check.

## 5. Turn repeated PR comments into rules

A prompt for it: references/scan.md.
Then test each new rule as in step 3.

## Don't

- Don't write rules for formatting or lint. CI does that.
- Don't add a rule that would not change the review.
- Don't name functions that may change. Describe the outcome.
- Don't write a rule without a safe path.
- Don't skip the three-change test.
- Don't keep a rule that keeps producing noise. Narrow it or remove it.
- Don't treat the review as the gate. Tests, branch protections and required approvals still enforce.

## References

- references/rules.md: read it when you write or test a rule (template, examples, where rules go).
- references/review.md: read it when you set `review_model` or need the limits of the review.
- references/scan.md: read it when you turn PR comments into rules or scan a whole codebase.
- references/sources.md: read it when you need the evidence or a source link.
