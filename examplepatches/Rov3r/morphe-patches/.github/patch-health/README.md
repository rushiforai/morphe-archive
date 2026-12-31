# Patch health

This maintenance workflow is separate from required PR CI and releases. It only
runs on main/dev in Rov3r/morphe-patches, manually or every six hours from
the default branch. No APK is downloaded in PR CI. It checks the currently
declared VSCO compatibility versions and the newest numbered VSCO fixture.
The workflow never edits compatibility declarations, opens PRs or publishes APKs.

## Maintainer setup

1. Keep the authorized unmodified APK or complete original split APK archive in the private
   `Rov3r/apk-test-fixtures` repository, published release tag `vsco`.
   Attach uniquely named `vsco-508.apks`, `vsco-509.apks`, etc., or genuine
   standalone `.apk` files. Use the base APK's actual version name; do not
   overwrite old assets. If both formats exist for a version, the original
   `.apks` archive takes precedence, without falling back to a merged APK.
   The archive must contain one base APK and all splits needed for the target
   device; multi-variant archives with duplicate base/split names, XAPK/APKM,
   and already merged/re-signed APKs are not accepted. Morphe Desktop receives
   the original archive only after every split is verified. The offline stock
   baseline uses `adb install-multiple` for split sets.
2. In morphe-patches Settings → Environments, create `patch-health` and restrict
   deployment branches to **main and dev only** (no tags). Move the existing
   `APK_FIXTURES_TOKEN` into this environment; delete any repository-level copy.
   The fine-grained token needs Contents read only on the private fixture repo.
   Do not grant the general Actions token access to the fixture repository.
3. Set environment variable `VSCO_SIGNER_SHA256` to the signing certificate
   SHA-256 independently established from an authorized stock VSCO installation.
   On a trusted workstation, use Android SDK `apksigner verify --print-certs
   /path/to/trusted-stock.apk`; copy the certificate SHA-256, not the APK hash.
   For split fixtures, use the original base APK extracted from a known genuine
   Google Play installation (not an AntiSplit M output). Each split's signing
   certificate is checked on the emulator's Android API 35.
   Do not infer trust from the uploaded file alone. For a legitimate signing
   key rotation, review the new certificate and update the pin explicitly.
4. Set environment variable `MORPHE_CLI_SHA256` to the independently reviewed
   SHA-256 of the official [Morphe Desktop v2.9.0](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.9.0)
   asset `morphe-desktop-2.9.0-all.jar`. GitHub details the SHA-256 in the asset
   metadata; via authenticated GitHub CLI:
   ```sh
   gh api repos/MorpheApp/morphe-desktop/releases/tags/v2.9.0 \
     --jq '.assets[] | select(.name == "morphe-desktop-2.9.0-all.jar") | .digest'
   ```
   Review the release/vendor provenance before pinning. Copy the hex portion
   after `sha256:`. The workflow also verifies the pinned tag commit.
5. Once the reviewed workflow is on the default branch, choose Actions →
   Patch health → Run workflow (main or dev). Scheduled runs use main.
   Enable the schedule only when allowed under the fixture license. Protected
   environment approval rules may hold scheduled runs pending owner approval.

Optional source-only diagnosis: create a separate `patch-health-diagnosis`
environment, restrict to main/dev, add `OPENAI_API_KEY` there, and set repository
Actions variable `PATCH_HEALTH_CODEX=true`. The read-only Codex job has no APK,
fixture token, raw diagnostics, or issue-writing permission. Its advisory
output is visible in public workflow logs, so never supply sensitive data.
Use your API project's budget controls. Issues are emitted independently by
the deterministic reporter; model output is not published as an issue.

## What results mean

- `smoke-passed`: signed stock identity matched, the patch CLI completed with
  extension inclusion, and stock and patched APKs installed/launched on an
  offline x86_64 emulator. This does **not** prove every feature works.
- `patch-only`: patch applied; runtime was not verified (e.g. unsupported
  architecture, missing splits, offline host behavior or unavailable emulator).
- `patch-failed`: the CLI reported an explicit named patch failure twice.
  For split archives, also requires a successful stock baseline to avoid
  misclassifying incomplete/device-specific splits as a broken patch.
- `install-failed` / `launch-failed`: stock launch succeeded before and after
  two repeated patched failures on the same emulator.
- `blocked`: prerequisites missing, integrity check failed, or failure could
  not confidently be attributed to the named patch.

Only repeated failures open issues, deduplicated by application/version/stage.
An unlisted app version is a compatibility candidate: the CLI's force flag is
used for testing only, never to change official compatibility metadata.
A smoke pass never makes a compatibility claim on its own. Review and run
feature-level tests on authorized fixtures/devices for download, account,
settings, UI and privacy behaviors. This implementation does not automate
authenticated feature flows. ARM-only fixtures may need an ARM device/runner.
No raw APKs, logs, decompiled source, caches or screenshots are uploaded to
the public repository. The public run exposes only coarse status and public
patch revision; the ephemeral runner is cleaned up. A failed setup does not
create a patch issue.

To add another patched app, deliberately extend the trusted package, release
tag, filename, signing pin, patch selection, version parser, and launch test
configuration and review its authorized fixture source; do not simply trust
arbitrary asset filenames.

## Local validation

```sh
python3 -m unittest discover -s .github/patch-health -p 'test_*.py'
```

The helpers are standard-library Python 3.11+. Archive verification also uses the Android SDK's APK Analyzer and apksigner. End-to-end patch/runtime checks
require the configured private fixture and Android tools.
