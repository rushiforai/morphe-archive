# 0018. Tweakbox settings are an "Extra features" row in Reddit's own settings list

- **Status:** `accepted`
- **Date:** `2026-12-15`
- **Scope:** `reddit`
- **Summary:** Every Tweakbox feature can be switched off from an "Extra features" row in Reddit's General settings, drawn by Reddit's own row. It opens one row per installed feature area, each with its own page.
- **Related:** [ADR 0009](0009-reddit-screens-as-themed-views.md), [ADR 0017](0017-interaction-contracts-before-ui-work.md), [Chat Search](../specs/reddit-chat-search/README.md), [Expanded Chat Details](../specs/reddit-chat-details.md), [Signed-Out View](../specs/reddit-signed-out-view.md)

## Context

Settings lived behind a floating button on Reddit's settings screen that opened a sheet. It did not look like part of Reddit, and the chat features could not be turned off at all. The user asked for settings inside Reddit's own settings, under a plain name rather than the project's, with a switch for each feature.

## Options

### A. Floating button and sheet (before)

Easy to add, but visibly foreign, and a second way into settings that no other Reddit screen uses.

### B. A row in Reddit's settings list

Reddit builds the list from rows registered with its dependency injection, each with a key, section, order and draw method. Adding one more row to that set before the list reads it puts ours among Reddit's own, drawn by Reddit's plain row component.

### C. A row in Morphe's settings page

Only present when Morphe's settings patch is applied, and mixes two projects' options.

## Decision

Option B. The row is titled **Extra features** in the General section, shown to signed-in accounts, with a leading icon and one line like Reddit's other rows. It opens a full-screen page with Reddit's back arrow and one row per installed feature area (icon, one line, chevron). Each row opens a page of that area's switches, drawn with Reddit's toggle rows; Back returns one page at a time. Every feature starts on once its patch is applied, and off leaves Reddit untouched: hooks return at once and no UI or background work starts.

## Consequences

- Each new patch adds a feature-area row (or joins an existing area) and its switches there, and states in its interaction contract what turning it off does.
- The row's class implements Reddit's row interface at patch time, so Reddit's own default methods apply to it.
- Signed-out accounts do not see the row. The only option that matters signed out, *Open mature posts signed out*, needs an account anyway.
