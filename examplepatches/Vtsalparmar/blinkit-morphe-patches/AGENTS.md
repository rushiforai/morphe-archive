# Morphe release instructions

Follow the official [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template) and its README for every release.

- Develop on dev using semantic commits. Merge dev into main with a merge commit, never squash or rebase release history.
- Use the template's release.yml and .releaserc; never upload releases manually or replace them with version-specific release scripts.
- Never manually edit or commit generated CHANGELOG.md, patches-list.json, patches-bundle.json or PATCHES.md. Let Semantic Release generate these files.
- Preserve all existing published tags, releases, source URLs and version history; fix release issues by publishing a new version.
- Preserve both Blinkit variants and required offline MapLibre asset preparation and Android MPP validation.
- Verify CI and the generated bundle and metadata before stable release; verify Community Patches indexing separately after publication.
- Do not upgrade the patcher/build toolchain without separately validating patch compatibility.
