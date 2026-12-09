# Contributing

These conventions keep releases automated cleanly via semantic-release.

## Commit messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):
- `feat: ...` -> minor bump
- `fix: ...` -> patch bump
- `docs: ...`, `chore: ...`, `ci: ...`, `refactor: ...` -> no release

## Generated files

Do not manually edit files managed by CI or Gradle:
- `patches-list.json`
- `CHANGELOG.md`
- `gradle.properties`
- `README.md` between `<!-- PATCHES_START` and `<!-- PATCHES_END -->`
