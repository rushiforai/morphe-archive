# Reverse-engineering docs

Per-app notes for maintaining Morphe patches across upstream app updates. These files record the anchors, dead ends, and verification status so a version bump does not repeat the decompilation.

- `callreel/README.md`: CallReel Pro entitlement gate.
- `pocketpal/README.md`: PocketPal Plus/Hermes gate.
- Add one directory per app, named from the app entry in `patches/src/main/kotlin/**/shared/Constants.kt`.

Conventions live in `AGENTS.md` and `.agents/skills/patch-docs/SKILL.md`. Decompiled source and APKs belong in `tmp/` and must not be committed.
