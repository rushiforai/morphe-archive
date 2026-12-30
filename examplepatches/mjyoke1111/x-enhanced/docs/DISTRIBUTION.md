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
| **Morphe Manager** | Signed `.mpp` patch source | `patches-bundle.json` on `main` (`download_url`, `public_key`, `version`) + one-click deep link `https://morphe.software/add-source?github=mjyoke1111/x-enhanced&name=X%20Enhanced` | Live |
| **GitHub Releases** | `.mpp` bundle + `SHA256SUMS` + build provenance | Release workflow | Live |
| **Awesome Morphe** (`nvbangg/awesome-morphe`) | Community index + site | Fan-out verifies the repo is indexed; opens an `[Add Bundle]` issue on a miss (needs `STORE_SYNC_TOKEN`) | Indexed |
| **morphe-patches.software** | Community patch index | Fan-out checks presence; submission is captcha-gated, the site also crawls repositories | Auto/crawler |
| **Obtainium** | APK updates from GitHub Releases | One-click deep link + `obtainium.json` emitted when a release carries an APK asset | Ready (needs APK asset) |
| **Komi Store** | GitHub-release app store | Topics kept current + Prism refresh (`api.github-store.org/v1/repo/mjyoke1111/x-enhanced/refresh`) | Indexed once an installable APK asset exists |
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

- The X app label inside `patches-list.json` is **X Enhanced** (not upstream `NewX`), so Morphe Manager
  lists the app under this source's name instead of the upstream Piko source.
- Morphe Manager records which patch bundles produced an install (`selectionPayload.bundles`). Its
  "Patch update available" banner and the re-patch it runs only ever use those recorded bundles.
  If the Piko source was enabled or selected when X was patched, Piko stays the update supplier even
  after X Enhanced is installed: remove or disable the Piko source under Sources, then re-patch X
  from the X Enhanced source once. Manager then records X Enhanced and offers X Enhanced updates.
- The X Enhanced in-app updater (`X Enhanced → Advanced → App updates`) checks
  `https://api.github.com/repos/mjyoke1111/x-enhanced/releases/latest` and stores its state in its
  own `xenhanced_updates` preferences. It never reads the legacy `piko_newx_updates` file, so a feed
  URL saved by a Piko-patched X build cannot make it offer Piko's release.
- Obtainium identifies an app by its installed package (`com.twitter.android`) and updates from the
  URL saved on that app entry. An entry created for a Piko-APK repository keeps offering Piko builds.
  Remove that entry and add the X Enhanced Obtainium link; updates then come from
  `mjyoke1111/x-enhanced` once its releases carry an installable `.apk` asset. Only `.mpp` bundles
  are published there today, so Obtainium offers no X Enhanced APK update until the prebuilt APK
  pipeline publishes one. The same applies to Komi Store.
