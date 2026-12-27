# Tests and bugs

## 3. Tests sized to the change

OpenAI's testing prompt in the Astra prompting guide:
- "Do not write tests for reversible, low-impact changes that mirror the implementation. If you do choose to verify your work with tests, make sure that the tests are meaningful and necessary to verify implementation."
- "Run tests appropriate to the change and complete required checks. Once those pass, broaden or repeat testing only when new changes, failures, or unresolved concerns justify it; otherwise, continue toward completing the task."

What that means here:
- A pure rename or move: the build and the existing tests are enough.
- Changed logic: a test that pins the old behavior, written and passing before the change.
- Never edit a test to match new behavior unless that change was asked for.

## 5. Bugs you find on the way

A refactor is not a bug fix. If you find a bug, note it and fix it in its own pass:
1. Write the repro steps. Codex docs: repro steps "matter more than a high-level description".
2. Fix it, "re-run the repro", and "add a regression test if feasible".
