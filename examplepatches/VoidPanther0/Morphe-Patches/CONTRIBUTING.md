# Contributing

Thanks for improving `Morphe-Patches-SKILL`. This repository holds AI agent
instructions, skill guides and local helper scripts for Morphe patch
development.

## Branch

All work happens on `main`. Do not create a `dev` branch or any other
long-lived branch.

```bash
git switch main
git pull --rebase
```

## What to contribute

- New or improved skills in `.opencode/skills/` (with `references/`)
- Agent definitions in `.opencode/agents/`
- Helper scripts in `tools/`
- Documentation fixes in `docs/` only when they come from the official
  `MorpheApp/morphe-documentation` source

Keep one logical change per pull request/commit.

## Before you write

Read `AGENTS.md` and the relevant `docs/` files:

- `docs/2_2_patch_anatomy.md`
- `docs/2_2_1_fingerprinting.md`
- `docs/3_structure_and_conventions.md`
- `docs/4_apis.md`
- `docs/5_patcher_changes.md`

Never invent a Morphe API or copy a deprecated ReVanced API. If a doc is
missing or contradictory, say so in the issue/PR instead of guessing.

## Tests

Run these before committing:

```bash
npm test
node cli.js --doctor
python tools/test_dexdesc.py
python tools/test_miniyaml.py
python tools/test_platform.py
git diff --check
```

Use a temporary directory for install/update tests and delete it afterward.

## Commit messages

Use semantic commits:

- `feat: ...` - new capability
- `fix: ...` - corrected behavior
- `docs: ...` - documentation only
- `chore: ...` - agents, skills, scripts, maintenance
- `test: ...` - tests only

Keep the subject short and say what changed and why.

## Never commit

- APKs, APKMs, APKS, XAPKs or MPPs
- keystores, `morphe-signing.key` or other secrets
- tokens, `.env` files or credentials
- decompiled app source or build output
- `analysis/` or `workspace/` content

`CREDITS.md` and `CONTRIBUTING.md` belong to `Morphe-Patches-SKILL` itself. They
are not installed into target patch repositories.

## Attribution

If you port an idea, workflow or script from another project, add it to
`CREDITS.md` and keep its license/notice when the license requires it.
