# CLAUDE.md

Read and follow [AGENTS.md](AGENTS.md) first. It is the source of truth for this
repository.

Before writing patch or extension code, read the relevant file in `docs/`.
Never code from memory:

- `docs/1_patcher_intro.md`, `docs/2_patches_intro.md` - core architecture.
- `docs/2_1_setup.md`, `docs/3_structure_and_conventions.md` - Gradle setup,
  naming and folder layout.
- `docs/2_2_patch_anatomy.md`, `docs/2_2_1_fingerprinting.md` - patch structure,
  `compatiblePackages` and fingerprint DSL.
- `docs/4_apis.md` - `bytecodePatch`, `resourcePatch`, `rawResourcePatch`,
  `hexPatch` (verify it exists) and ARSCLib manifest/resource edits.
- `docs/5_patcher_changes.md` - version-specific API changes. Never use
  deprecated ReVanced or old Morphe APIs.

The full `docs/` index is in [AGENTS.md](AGENTS.md).

All work happens on `main`. Never create or switch to a `dev` branch. Skipped
`dev` back-merge jobs and `Open a PR to main` messages in GitHub Actions are
normal on a solo `main`-only repo.

## Shared AI workspace

- [.ai/agents/](.ai/agents/) - canonical, tool-agnostic agent definitions.
- [.ai/steering/](.ai/steering/) - engineering guides.
- [.opencode/skills/](.opencode/skills/) - reusable project skills.

Before shipping a patch, follow
[05-app-indexing-and-compatibility.md](.ai/steering/05-app-indexing-and-compatibility.md):
verify the APK package and Play listing ID, keep `compatiblePackages`
non-empty, and validate `patches-list.json` metadata.

## Agent routing

| Task | Agent definition |
|---|---|
| Decide the next pipeline stage | [MorphePatcher](.ai/agents/MorphePatcher.md) |
| Identify an APK | [apk-recon](.ai/agents/apk-recon.md) |
| Decompile Java and smali | [apk-decompiler](.ai/agents/apk-decompiler.md) |
| Find and verify target methods | [target-hunter](.ai/agents/target-hunter.md) |
| Write fingerprints and patches | [patch-writer](.ai/agents/patch-writer.md) |
| Build, patch, install and verify | [patch-deployer](.ai/agents/patch-deployer.md) |

Load the matching skill before the task:

- `apk-reverse-engineer` for APK analysis and target hunting.
- `morphe-patch-builder` for Morphe Kotlin patch work.

Read the referenced agent file before acting. It contains the workflow,
outputs and handoff contract.
