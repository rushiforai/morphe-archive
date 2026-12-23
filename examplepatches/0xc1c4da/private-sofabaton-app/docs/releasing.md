# Releasing Private SofaBaton

`0xc1c4da/private-sofabaton-app` uses `main` for stable releases and `dev`
for prereleases. The patches are [GPLv3 or later](../LICENSE). Retain the
[attribution and upstream notices](../NOTICE) in both source and binary
distributions. The Android bundle includes both files under `META-INF/`.
Release notes link to the tagged source, build scripts and matching Morphe
Patches Library source. Verify that corresponding source remains publicly
available for each distributed version, including embedded dependencies.
Do not publish until the owner approves the exact candidate and acceptance
evidence. Never distribute the app, decoded files, backups or credentials.

## Publisher setup (once, with separate owner approval)

1. Keep `main` as the default branch. Confirm that `main` and `dev` both
   contain the accepted migration **before the first release**.
   Protect both, require reviewed PRs and `APK-free checks / build`,
   block force-push and deletion, and
   restrict tag creation/changes. Do not change visibility. Enable immutable releases.
   The publisher must be able to create tags and append the two generated metadata
   commits via the GitHub Actions token. Check the repository rules allow that
   narrow workflow; if denied, stop rather than bypass protections with a personal token.
2. Create two protected environments, **`morphe-stage`** and **`morphe-promote`**,
   limited to the `main` and `dev` branches (not tags), requiring review by
   `0xc1c4da`. Disable admin bypass. As the sole maintainer, the owner can
   dispatch and approve their own runs. Staging and promotion each require a
   separate manual approval. Both jobs check the approval history. Keep ordinary
   workflow permissions read-only. Review any change to workflows, tooling, build
   logic, dependency pins or key before approving a run.
3. On an approved offline system with cached dependencies and a fresh checkout,
   run `umask 077` followed by `nix develop -c ./gradlew --offline :patches:generateSigningKey`
   **once**. The pinned Morphe plugin generates `morphe-signing.key` and
   `morphe-signing.pub`. They encode the 32-byte Ed25519 seed and public key
   respectively in standard Base64, not PEM or an APK keystore. Keep a
   protected offline backup, verify recovery and record the public fingerprint
   independently. Store the private value **only** as the `MORPHE_SIGNING_KEY`
   environment secret in `morphe-stage`; never print it, pass it as a command-line
   argument or put it in this tree. Commit only the single public line as
   `morphe-signing.pub`. Never use an upstream or APK signing identity.
4. Use a separate project OpenPGP signing key for Piko-style `.mpp.asc`
   signatures. Commit its **public** ASCII-armored certificate as
   `release-signing.asc`. Set the repository variable `GPG_FINGERPRINT` to
   its 40-character hexadecimal primary fingerprint without spaces. Put the armored secret
   key and passphrase only in the `morphe-stage` environment secrets
   `GPG_PRIVATE_KEY` and `GPG_PASSPHRASE`. The signing step uses an isolated
   keyring, signs the final Morphe-signed bytes and verifies the fingerprint.
   Promotion receives neither private key. Enable GitHub artifact attestations
   for provenance. Set `MORPHE_AUTO_STAGE=true` as a repository variable only
   when pushes to `main` should request protected staging automatically.
5. Verify public raw access to both public keys. Signer continuity is mandatory:
   promotion refuses a different key from an existing manifest. If the key is
   lost or compromised, halt releases, warn users, and agree a separate,
   explicitly re-trusted migration with the owner. Never silently swap keys.

## APK-free checks and generated files

With the approved Android SDK licenses, provision `out/android-sdk` using
`ANDROID_SDK_ACCEPT_LICENSE=yes nix build --impure .#android-sdk -o out/android-sdk`.
Unset any unrelated `ANDROID_HOME` and `ANDROID_SDK_ROOT` first. From a clean checkout:

```sh
nix develop -c npm ci --ignore-scripts --no-audit --no-fund
nix develop -c npm run lint
nix develop -c npm test
nix develop -c make test
nix develop -c ./gradlew lint
nix develop -c make bundle
nix develop -c npm run catalog
```

`make bundle` runs `generatePatchesList` from the real definitions and finishes
with Android assembly. `npm run catalog` validates `patches-list.json` against
the Gradle version and five default-selected patches, descriptions, categories,
package, APK type, signing certificate and ABI/build targets. It replaces only
the README text between `<!-- BEGIN MORPHE PATCHES -->` and
`<!-- END MORPHE PATCHES -->`. The catalog is documentation, **not** the
`patches-bundle.json` update pointer. Never create a placeholder pointer.

PR CI uses no signing secrets or stock APK and retains only an unsigned test
`.mpp` for three days. Treat all PR outputs as untrusted. Both channels share
one release queue. A push can only request staging, never promotion.
All GitHub API operations use authenticated `gh`; public download checks use
separate anonymous HTTPS requests.

## Stage, test, promote

1. Dispatch **Morphe release → stage** on the protected branch or use the
   opt-in push trigger on `main`. Inspect the exact
   source SHA, license and clean-build evidence before approving `morphe-stage`.
   `.github/release.mjs` reads `.releaserc` directly; do not run a general
   auto-publishing release plugin. The first line starts at `1.0.0`; `fix`,
   `perf`, `bump`, `build(Needs bump)` and `revert` bump patch, `feat` minor, and `!` or `BREAKING CHANGE:`
   major. `dev` adds `-dev.N`, incrementing per candidate base. Docs-only or
   release-only changes cannot trigger a new version. Use Conventional Commits
   in non-merge commits. Stage sets the Gradle version before building and
   runs `:patches:buildAndroid` last, with the native key only on that step.
   It then creates the detached signature and attests the signed `.mpp`.
2. Download the successful run's `signed-<source SHA>` artifact within 14 days
   to an isolated checkout of the **same source SHA**. It contains only the
   signed `.mpp`, its `.asc`, its `.sha256` and the catalog. This is a public repo:
   staging artifacts are not confidential. Compare the checksum with the
   stage summary and the independently trusted public key. From the repository
   root, with `BUNDLE` set to the extracted `.mpp` path:

   ```sh
   nix develop -c sha256sum "$BUNDLE"
   nix develop -c bash -c 'java -cp "$MORPHE_CLI" .github/VerifyBundle.java "$1" morphe-signing.pub' _ "$BUNDLE"
   nix develop -c gh attestation verify "$BUNDLE" --repo 0xc1c4da/private-sofabaton-app
   # Export the independently verified GPG_FINGERPRINT first.
   nix develop -c node .github/signature.mjs verify "$BUNDLE"
   ```

   The verifier uses Morphe's `PatchBundleSignature.verify` and checks Android
   DEX. Do not accept a checksum or detached signature alone.
3. **Mandatory manual gate:** on an authorized isolated host use the original
   APK identified in [migration.md](migration.md). Run the full local matrix
   against **that downloaded file**, including all 16 effective selections,
   dependency/negative cases, both clients, CLI, output validation, reproducibility
   and approved device acceptance. If `make matrix` rebuilds the bundle, its
   result alone does not count: explicitly select the staged `.mpp` for each
   CLI/client run. Use `nix develop -c make verify matrix BUNDLE="$BUNDLE"`
   with an absolute path outside the build tree; run `make reproduce` separately
   for unsigned source reproducibility. Check its digest again afterward. Never upload APKs, raw
   logs, hub data or keys. Record redacted evidence outside the release branch:
   stage run ID, branch, commit, version, signed SHA-256, stock SHA-256, tool
   versions, selection results, reviewer and outstanding checks. Failures or
   missing approvals block promotion. Do not install firmware or write to a
   real hub as part of this release procedure.
4. Dispatch **promote** on the unchanged branch with `stage_run` (numeric ID)
   and `tested_sha256` (64 lowercase hex digits from that matrix). The owner
   must compare both displayed inputs and the dispatch commit against the
   evidence before approving `morphe-promote`. GitHub approval attests to
   the local results; CI cannot infer them from the digest. Promotion verifies
   origin, workflow, approvals, successful run, commit, channel, catalog, digest
   and signer. It never rebuilds or re-signs. Changed head, stale version or
   expired artifact means stage and test again.
5. Promotion commits version, catalog, README and changelog with an expected-head
   check, tags that metadata commit `v<version>`, and publishes only
   `patches-<version>.mpp`, its `.asc` signature and `.sha256` checksum. `dev`
   releases are prereleases, not latest. Only after anonymously downloading and
   checking all three assets, DEX, license, digest and both signers does a second expected-head commit
   advance this branch's pointer. A failure can leave metadata, a tag or assets
   behind, but not a speculative pointer. Stop, inspect the failure and issue a
   higher signed version with a corrective commit; never replace an asset or tag.

## Channel checks and backmerge

Verify anonymous access to `https://raw.githubusercontent.com/0xc1c4da/private-sofabaton-app/main/patches-bundle.json`
(`dev` instead of `main` for preview), including version without `v`, UTC
`created_at` to seconds without suffix, description, public key and direct
`download_url` and `signature_download_url`. Download again without cookies or authorization and verify the
signed artifact. If raw or asset access fails, stop announcements.

On a clean Manager installation use the README's
[Add to Morphe button](https://morphe.software/add-source?github=0xc1c4da/private-sofabaton-app).
Confirm the source, app, target and five defaults, select the local original
and verify the patched output. Also test adding the repository URL manually
in **Sources → + → Remote** and in Desktop. Confirm both clients load the
`main` manifest without relying on the GitHub Releases fallback. After a preview
is published, enable prereleases and verify that `dev` is checked, then return
to stable. Record these checks separately from offline checks, plus subsequent
same-key upgrades preserving selections, rejection of corrupt/wrong-signer
fixtures and isolation of `dev`. Do not claim live success before testing.

After stable publication, backmerge `main` into `dev` through a reviewed merge
PR preserving ancestry (no squash). Resolve generated-file conflicts on a sync
branch; keep the destination's exact `patches-bundle.json` or its absence.
Do the same when bringing features from `dev` to `main`. PR CI checks that the
merge result keeps the base pointer, and the release planner requires the latest
stable tag in the branch's history. Never copy a preview pointer onto stable.
