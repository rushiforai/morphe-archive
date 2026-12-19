# 0012. Share agent workflows and review responsibilities across the repository

- **Status:** `accepted`
- **Date:** `2026-12-13`
- **Scope:** `repo`
- **Summary:** Keep workflow definitions in .agents/skills, route Claude to them and apply responsibility review across first-party code and tests.
- **Related:** [ADR 0007](0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md), [ADR 0011](0011-review-responsibilities-and-document-size.md), [review guidance](../README.md#review-prompts), `T-016`

## Context

The repository already had shared instructions. Its two workflow definitions lived inside one tool's configuration, and only production Java received automated responsibility prompts. Other agents and contributors need the same source of truth. A command, patch or test can also accumulate unrelated jobs.

## Decision

[AGENTS.md](../../AGENTS.md) owns the common rules. Domain files refine them. [.agents/skills](../../.agents/skills) owns workflow definitions and supporting material. [CLAUDE.md](../../CLAUDE.md) directs readers there. A relative directory link keeps the old discovery path usable without maintaining copies or per-skill forwarding files. The health check rejects a forked directory and validates Markdown links in skills and instructions. The two ignore files remain byte-checked for clients that read a tool-specific ignore file.

Extend the review policy in ADR 0011 to the entire repository. Keep individual checks specific to the language. Examples include patch wiring coupled with storage, UI controls creating workers, a script combining network and subprocess work, and a shell helper combining downloads with device commands. Integration tests commonly write fixtures and run a CLI, so that pair alone needs no prompt in tests.

## Consequences

Common policy applies even where no detector exists. Checks skip dependency, build, fixture, artifact and analysis trees and avoid following symlinks. Human review decides whether responsibilities change independently. Keep strict failure for verifiable breakage, including invalid skill routing. No source line cap is introduced.

## Revisit when

A new harness needs a different discovery mechanism, a new source language becomes common or a review prompt regularly reports cohesive code. Add a small adapter or a focused fixture with any change.
