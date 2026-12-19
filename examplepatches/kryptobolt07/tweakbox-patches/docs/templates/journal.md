# <What this session was about>

- **Date:** `YYYY-MM-DD` (must match the file name)
- **Scope:** `<app>` | `<app>/<feature>` | `repo`
- **Summary:** One sentence (at most 220 characters) on the main outcome. It is copied into `docs/journal/README.md`.
- **App version:** `<version>` (`<version code>`) | n/a
- **Related:** [spec](../specs/<app>-<feature>.md), [ADR](../decisions/NNNN-slug.md), `T-NNN`, branch `<name>`
- **Corrects:** [older entry](YYYY-MM-DD-older-slug.md) *(optional; also add `- **Corrected by:**` to that older entry's header)*

Optional, append-only scratchpad for messy multi-session RE. Once a finding is understood, distil it into the spec or app dossier and link via `#heading` instead of duplicating it here. Never include decompiled code, smali, or obfuscated names (keep those in `analysis/<pkg>/<ver>/notes/<topic>.md` and point to `[note:<topic>]`). Keep each entry focused on a single investigation.

## Goal

What the session set out to learn or build.

## Findings

Session deltas and evidence (static read, `--validate`, logcat, device test), linking to the dossier or spec sections updated.

## Dead ends

What was tried and did not work, and why. This is what stops the next person from repeating it.

## Decisions

Choices made or proposed, each linked to its ADR.

## Next

Open questions and the next concrete step, each linked to a plan item or `T-NNN`.
