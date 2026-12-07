# Repository rules

- Perform GitHub mutations as `liongalahad`. Before committing or pushing, verify the local Git identity is `liongalahad <145302945+liongalahad@users.noreply.github.com>` and the authenticated GitHub CLI account is `liongalahad`.
- Develop on `dev`. Promote tested releases to `main` only after the user's approval. Use conventional commits and preserve merge ancestry when importing history.
- Follow `nuviotv/AGENTS.md` and `stremio/AGENTS.md` for the app-specific compatibility and validation rules. Put patch logic, fixtures and tests in the owning app directory.
- Keep APKs, decoded app trees, signing keys, device captures and build outputs out of Git, GitHub releases and CI artifacts. Publish the combined `.mpp` and release metadata from this repository.
- Verify a non-empty Android `classes*.dex` exists in the `.mpp` and validate the exact public asset in Morphe Manager on Android before declaring a release verified.
- Keep the original NuvioTV and Stremio metadata feeds pointed at the published combined bundle so previously saved links continue updating.
