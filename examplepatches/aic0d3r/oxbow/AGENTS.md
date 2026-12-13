# Oxbow project notes

## Release checklist

Before running `./release.sh` for a new release:

1. Refresh the `## How it compares` table in `Readme.md` against the latest README, patch list, and releases of:
   - FeurStagram (`jean-voila/FeurStagram`)
   - piko (`crimera/piko`)
   - HushGram (`SysAdminDoc/HushGram`)
   Update each project's latest supported Instagram version, Morphe `.mpp` version, any changed feature rows, and the comparison month/year line.
2. Update `CHANGELOG.md`, `OXBOW.md`, `Readme.md` badge, `docs/INSTALL.md`, and the four `docs/*/index.html` version/date lines, then commit and push before running `./release.sh`.
