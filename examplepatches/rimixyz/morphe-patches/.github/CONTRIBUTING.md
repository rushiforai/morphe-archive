# Contributing

RimiPatches is a personal hobby repository, so I can't promise to review or merge every request — but clean, tested PRs are always welcome.

## Guidelines

- Test your changes on a real device before opening a PR targeting `main`.
- Follow Conventional Commits (`feat:`, `bump:`, `perf:`, `fix:`, `chore:`, `docs:`). See [AGENTS.md](../AGENTS.md) for the exact release-notes format and patch naming/description conventions.
- Verify everything passes before opening a PR:
  - `./gradlew :patches:buildAndroid :patches:test --no-daemon`
  - `node --test .github/scripts/release-notes-generator.test.mjs`
  - `python3 -m unittest discover -s .github/scripts -p "test_*.py" -v`
- Never commit APKs, signing keys, or manually edited generated files (`CHANGELOG.md`, `PATCHES.md`, `patches-list.json`, `patches-bundle.json`, `gradle.properties`).
