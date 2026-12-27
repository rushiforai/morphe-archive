# Distribution — every release, every store

**Standing rule:** a release is not done when the GitHub Release exists. Every release must run the
store fan-out so it is discoverable on **every** channel a Morphe patch source can reach.

```
tag push → Release workflow (semantic-release, signed .mpp) → Publish to stores workflow → report
```

The fan-out lives in `.github/workflows/publish-stores.yml` + `scripts/publish-stores.mjs` and runs
after every successful `Release` workflow, on `release: published`, and on manual dispatch. It never
blocks the release: each channel is recorded as `ok` / `pending` / `skipped` / `fail` in
`dist-stores/report.json` and the workflow step summary.

## Channel matrix

| Channel | What it distributes | Automation | Status |
| --- | --- | --- | --- |
| **Morphe Manager** | Signed `.mpp` patch source | `patches-bundle.json` on `main` (`download_url`, `public_key`, `version`) + one-click deep link `https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate` | Live |
| **GitHub Releases** | `.mpp` bundle + `SHA256SUMS` + build provenance | Release workflow | Live |
| **Awesome Morphe** (`nvbangg/awesome-morphe`) | Community index + site | Fan-out verifies the repo is indexed; opens an `[Add Bundle]` issue on a miss (needs `STORE_SYNC_TOKEN`) | Indexed |
| **morphe-patches.software** | Community patch index | Fan-out checks presence; submission is captcha-gated, the site also crawls repositories | Auto/crawler |
| **Obtainium** | APK updates from GitHub Releases | One-click deep link + `obtainium.json` emitted when a release carries an APK asset | Ready (needs APK asset) |
| **Komi Store** | GitHub-release app store | Topics kept current + Prism refresh (`api.github-store.org/v1/repo/mjyoke1111/gphotos-ultimate/refresh`) | Indexed once an installable APK asset exists |
| **morphe-archive** | Auto-generated index of `.mpp` repos | Crawler discovers the repo from its release `.mpp` | Auto |

Obtainium and Komi Store are **APK** installers: they cannot install a `.mpp` patch bundle. They list
this repository automatically as soon as a release carries an installable `.apk` asset. The fan-out
emits the Obtainium config/deep link and calls the Komi refresh on that same release — no extra step.

## Signing

This repository signs its bundles with a dedicated **Silo Morphe signing key** (Ed25519, raw key).

- Public key: [`morphe-signing.pub`](../morphe-signing.pub), also published in `patches-bundle.json.public_key`.
- Secret: `MORPHE_SIGNING_KEY` (Base64 raw Ed25519 private key) in repository Actions secrets.
- Morphe Manager pins the key it first sees for this source; it refuses a swapped or tampered release.
- The key is per Silo (not upstream Piko). A new source with a new key is a new signing identity —
  users may be asked once to confirm the key change.

## Required secrets

| Secret | Used for | Required |
| --- | --- | --- |
| `MORPHE_SIGNING_KEY` | Bundle signing (Morphe Manager verifies) | Yes |
| `STORE_SYNC_TOKEN` | Cross-repo issue creation (Awesome Morphe) + topics | Recommended |
| `GITHUB_TOKEN` | Built-in release/topics access | Automatic |

## Identity notes

- App label inside `patches-list.json` is **Google Photos** with this repository as the source.
- Select this repository as the same-named Google Photos source (`Morphe Manager → Sources → Add remote`)
  when patching. The **Update** badge on a patched app follows the source that patched it: remove or
  disable any other Google Photos source, then re-patch from GPhotos Ultimate once.
- Obtainium and Komi Store identify apps by package and update from the URL saved on the app entry.
  Remove any old entry that points at another Google Photos patch source, then add this repository's
  Obtainium link. APK updates arrive once a release carries an installable `.apk` asset; releases
  currently ship `.mpp` bundles only.
