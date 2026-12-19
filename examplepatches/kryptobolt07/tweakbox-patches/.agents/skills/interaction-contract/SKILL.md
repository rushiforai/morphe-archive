---
name: interaction-contract
description: Plan how a UI change must behave before building it, then check the build against that plan. Use when adding or changing a screen, navigation, gesture, animation, list, filter, tab, loading state, settings entry or any surface the user touches, and whenever the user reports that something felt wrong, slow or unexpected.
---

# Interaction Contract

Behaviour bugs come from decisions nobody made: what happens to the scroll position when a filter changes, how long a screen takes to appear, who wins when two gestures compete. This skill makes those decisions explicit **before** the code exists, so each action has an expected result that can be checked.

The skill is project-neutral. A project wires it in by naming where the contract lives (for example a section in its feature spec) and how it checks it.

## When to run it

- **Before** writing code for any user-facing change.
- **After** the user reports a surprise. Treat the report as a missing or broken contract row, not as a one-off fix.
- **Before** declaring a UI change done. Walk the contract on the real device or app.

## Workflow

1. **Map states and actions.** List the states the user can be in (screens, modes, tabs, open sheets, loading/empty/error) and every action that moves between them: taps, gestures, back, typing, filters, data arriving, the app going to the background, a cancelled gesture.
2. **Write the contract table** before code, one row per action that changes what the user sees:

   | ID | Action (from state) | Expected result | Resets | Keeps | Budget | Check |
   |---|---|---|---|---|---|---|

   - **Expected result:** what the user sees and when, stated so a tester can say pass or fail.
   - **Resets / Keeps:** the state that must go back to its starting value (scroll, selection, pending work) and the state that must survive (query, draft, tab, position). Write `—` when nothing applies.
   - **Budget:** the time limit for visible feedback or the motion's length, for example `first frame ≤ 1 frame, motion 180 ms`, or `—`.
   - **Check:** how it is verified: a unit test name, a device checklist step, or a measurement.
3. **Sweep the invariant catalogue.** Go through every category in [references/invariants.md](references/invariants.md). Add a row for each rule that applies or note why it does not. Most surprises come from categories that were skipped.
4. **Design to the contract.**
   - Give each piece of state one owner. Apply resets where that state changes (for example inside "set filter"), never in scattered view code.
   - Name each animation duration and curve once, as a shared constant, so speed changes happen in one place.
   - Keep pure decisions (what resets, which item is selected, what counts as a match) in plain functions that can be unit-tested without the UI.
5. **Verify against the table.** Unit-test the pure rows. Turn the rest into a short device checklist in the same order as the table. Measure the rows that have a budget, do not just look at them. Anything unchecked is reported as **not verified (reason)**.
6. **Close the loop on surprises.** For each reported problem:
   1. Name the general rule it broke. Say "changing the question must reset the answer's scroll position", not "filter X kept the scroll".
   2. If the catalogue lacks that rule, add it in general terms.
   3. Add or fix the contract row, and give it a check that would have caught the problem.
   4. Search the rest of the product for the same pattern and fix it there too.

## Output

A contract table stored with the feature's spec, a device checklist taken from it, and catalogue updates for any new general rule. When reporting, list rows as pass, fail or not verified.
