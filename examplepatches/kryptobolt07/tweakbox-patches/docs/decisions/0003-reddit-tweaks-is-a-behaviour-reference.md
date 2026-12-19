# 0003. Treat Reddit Tweaks as a behaviour reference and redesign features natively

- **Status:** `accepted`
- **Date:** `2026-12-09`
- **Scope:** `reddit`
- **Summary:** Reddit patches take features, philosophy and protocol facts from the Reddit Tweaks extension, but never its code or web UI; every feature is redesigned to look and behave like part of the Android app.
- **Related:** [Reddit dossier](../apps/reddit/README.md), [Reddit backlog](../apps/reddit/backlog.md), [Reddit feature spec](../../.agents/skills/reddit-feature-spec/SKILL.md)

## Context

Reddit Tweaks (local checkout `../redditchat`) is a mature browser extension for reddit.com with about 15 feature areas, detailed specs and hard-won protocol knowledge, such as the chat homeserver's custom history API. Its implementation is DOM, IndexedDB and `chrome.*` APIs, none of which exist in the Android app. Its UI is designed for a web page: popups, floating panels and hover states.

## Options

### A. Port the extension's logic and UI

**Cons:** impossible in practice (no DOM), and a web look feels bolted on inside a native app.

### B. Ignore the extension and design from scratch

**Cons:** throws away validated behaviour, edge cases and protocol facts.

### C. Extract the product (what, why, rules, edge cases and protocol facts), then design the integration from the app's own surfaces

## Decision

**C.** A feature's spec (Part A) captures the philosophy, behaviour, edge cases and data rules. Its native integration names the app's own entry points and components. Its *Adaptation from the reference* table records what was kept, adapted or dropped, and why. Web-only features are marked `won't do` in the feature catalog with a reason. The `reddit-feature-spec` skill applies this process.

## Consequences

- Specs cite the extension's spec by path for traceability, and never copy its code.
- Each feature's UI decisions need a look at the app's Compose screens. Unconfirmed integration points are marked *to confirm*.
- Features the native app already covers, such as multi-account, are dropped instead of duplicated.

## Revisit when

The extension changes direction on a feature we have shipped, or Reddit adds a native version of a feature.
