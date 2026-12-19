# 0002. Commit sanitized research conclusions; keep vendor code local

- **Status:** `accepted`
- **Date:** `2026-12-09`
- **Scope:** `repo`
- **Summary:** Journal, dossiers, specs, ADRs and plans may hold behaviour, method roles, anchors, resource names and kept class names, but never decompiled code, smali, obfuscated identifiers or jadx paths.
- **Related:** [docs/README.md](../README.md), `docs/guides/reverse-engineering.md`

## Context

Decompiled code belongs to the app's vendor and must not be committed. The `analysis/` folder is git-ignored for this reason. But research that lives only in `analysis/` is lost with the machine and invisible to collaborators, so it gets repeated. We need a clear line between what can be committed and what cannot.

## Options

### A. Commit nothing from research

**Cons:** forces the same research to be repeated and loses the dead ends.

### B. Commit notes as they are

**Cons:** leaks vendor code and obfuscated names, which also go stale with every app update.

### C. Commit distilled conclusions under a defined, machine-checked rule

## Decision

**C.** Allowed in committed docs:

- behaviour and architecture described in prose
- method *roles*
- anchor strings and literals
- resource names and ids
- library, protocol and endpoint facts
- database table names
- class names the app keeps unobfuscated (for example Kotlin source names kept in metadata, or library classes)
- version numbers, hashes and evidence summaries

Forbidden:

- decompiled Java or Kotlin code and smali
- obfuscated identifiers (short generated class, method or field names, and type descriptors built from them)
- paths into `jadx/` output

`npm run check` (`vendor-code`) rejects the patterns it can detect in `docs/journal`, `docs/apps`, `docs/decisions`, `docs/specs` and `docs/plans`. Reviewers catch the rest.

## Consequences

- Each research session ends with a journal entry and dossier updates, written as conclusions with evidence.
- Obfuscated names stay in local notes. Committed text refers to a method by its role and anchors, which also survive app updates better.

## Revisit when

A legal or upstream policy change alters what may be published, or the check produces false positives often enough to need an opt-out marker.
