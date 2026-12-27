# AGENTS.md

AI-agent conventions for this repository live in
[`harness/AGENTS.md`](harness/AGENTS.md) (Vogelkop harness: persistent agent
memory + frequent sandbox backups).

For any release or signing task, read [docs/release-signing.md](docs/release-signing.md) first. Preserve the pinned v1.6.1 identity. Never generate a replacement on recovery failure.

Quick pointers for any agent working here:

- Agent memory & handoff: `harness/memory/MEMORY.md`, `harness/state/NEXT_SESSION.md`
- Backup / restore / storage scripts: `harness/bin/`
- Project state (release-level): root `STATE.md`, `CHANGELOG.md`, `PATCHES.md`
