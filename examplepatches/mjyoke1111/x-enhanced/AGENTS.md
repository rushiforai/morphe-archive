# AGENTS.md — X Enhanced

## Project Identity
- Repository: `https://github.com/mjyoke1111/x-enhanced`
- Site: `https://mjyoke1111.github.io/x-enhanced/`
- Source type: Morphe patch bundle (`.mpp`), signed with the dedicated Silo Morphe key
  (`morphe-signing.pub`, public key also in `patches-bundle.json.public_key`).
- Supported app: X (Twitter) 12.48–12.51 — 79 modular patches

## Standing Release Rule — Multi-Store Fan-Out (MANDATORY)
A release is not complete when the GitHub Release exists. Every release MUST automatically fan out to
every channel a Morphe patch source can reach: signed **Morphe Manager** source + **GitHub Releases**
(`.mpp` + `SHA256SUMS` + provenance) + **Awesome Morphe** + **morphe-patches.software**; and when a
release carries an APK asset, **Obtainium** + **Komi Store** (release-asset tracking, topics, Komi Prism
refresh). Enforced by `.github/workflows/publish-stores.yml` after the `Release` workflow. Never ship a
release that is GitHub-only.

## Key Files
- `patches-bundle.json` / `patches-list.json` — Morphe Manager reads these from `main`.
- `morphe-signing.pub` — Silo signing public key (private key is the `MORPHE_SIGNING_KEY` secret only).
- `.releaserc` — semantic-release + Morphe changelog (`publicKeyPath`).
- `.github/workflows/release.yml` — signed release build.
- `.github/workflows/publish-stores.yml` + `scripts/publish-stores.mjs` — store fan-out.
- `docs/DISTRIBUTION.md` — channel matrix, signing, secrets, identity notes.
