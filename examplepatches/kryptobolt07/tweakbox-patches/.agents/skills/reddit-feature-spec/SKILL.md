---
name: reddit-feature-spec
description: Turn a Reddit Tweaks browser-extension feature (../redditchat) into a native product spec for the Reddit Android app (com.reddit.frontpage). Use when speccing, scoping, or porting a Reddit feature.
---

# Reddit Feature Spec

Grows a brief in `docs/specs/reddit-<feature>.md` into **Part A (Product)** for Android. Reddit Tweaks (`../redditchat`) is a **behaviour/protocol reference only** ([ADR 0003](../../../docs/decisions/0003-reddit-tweaks-is-a-behaviour-reference.md)). Load [references/spec-guide.md](references/spec-guide.md) on demand for Keep/Drop rules, native integration criteria, and quality checks.

## Workflow

1. **Brief:** Run `npm run brief <feature>` for pinned Reddit version, decompile state, TODO item, existing brief, and local notes.
2. **Read narrowly:** Open `docs/specs/reddit-<feature>.md`, the matching section of `docs/apps/reddit/README.md`, and grep only the matching feature row/section in `../redditchat`. Check `analysis/com.reddit.frontpage/<ver>/` via `npm run apk:slice` for native UI/entry points; mark unknowns **to confirm**.
3. **Distil product:** Keep user rules, defaults, privacy, and protocol facts; drop web DOM/CSS/storage mechanics (`references/spec-guide.md`).
4. **Write Part A** in `docs/specs/reddit-<feature>.md`: set `Status: proposed`, link shared dossier facts via `#heading`, tag claims with `@v<ver>` / `[note:<topic>]`, split independently useful topics via `Parent:`, and extract architectural choices into a `proposed` ADR. Leave Part B "Not started."
5. **Commit gate:** Update `docs/TODO.md` (and `docs/apps/reddit/README.md` if state changed), run `npm run verify`, and report spec path, native integration summary, dropped web behaviours, and open ADRs.
