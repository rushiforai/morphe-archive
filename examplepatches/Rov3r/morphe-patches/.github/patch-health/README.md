# Patch health

This maintenance workflow is separate from required PR CI and releases. It only
runs on main/dev in Rov3r/morphe-patches, manually or every six hours from
the default branch. No APK is downloaded in PR CI. It checks the currently
declared VSCO compatibility versions and the newest numbered VSCO fixture.
The workflow never edits compatibility declarations or publishes APKs.
An optional, separately configured repair pipeline can open draft PRs.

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

## Optional automated Codex repair proposals

Repairs are disabled by default. The health issue reporter continues working
without Codex or a publishing credential. To enable draft repair PRs:

1. Configure the branch-restricted `patch-health-diagnosis` environment
   (main/dev only, no tags) with `OPENAI_API_KEY` as above. Do not set the key
   at repository level or share the fixture token with this environment.
   Set an API budget. `PATCH_HEALTH_CODEX` is independently optional; enabling
   both switches may incur two model calls per failing run.
2. Create a **separate private GitHub App**, installed only on morphe-patches,
   with repository Contents read/write and Pull requests read/write (Metadata
   read is automatic). Do not grant Actions, Workflows, Administration, or
   other write permissions. Do not reuse the release App or grant any ruleset
   bypass to the repair App. Leave the general Actions token read-only.
3. Create the environment `patch-health-repair-publish`, restrict deployment
   branches to main/dev only (no tags), then set its variable
   `PATCH_REPAIR_APP_CLIENT_ID` and secret `PATCH_REPAIR_APP_PRIVATE_KEY`.
   The publisher gets a short-lived installation token. Optional required
   reviewers on this environment introduce a manual approval for publication.
4. After reviewing and promoting this workflow to main, set repository Actions
   variable `PATCH_HEALTH_REPAIR=true`. Delete the variable or set it to
   `false` to stop new repairs. Run Patch health manually on dev to test the
   integrated workflow; a successful run deliberately will not create a PR.

The repair pipeline starts only after the deterministic issue-reporting job
succeeds and a supported version has a repeated patch/install/launch failure.
It checks that the tested revision is still the exact head of dev. If main
and dev differ, scheduled main runs keep reporting issues but do not propose
a repair against untested dev; dispatch Patch health on dev instead.

One proposal is attempted per eligible run; any open repair PR blocks further
ones. The same version/stage/revision cannot get another PR after closing.
If there is insufficient public-source evidence, Codex should leave the
checkout unchanged. A new run may attempt diagnosis again if no PR was
created (at most one proposal per six-hour scheduled run). A failed
publisher may leave a uniquely named proposal branch; inspect it manually
and open a draft PR or delete the orphan only if it is safe to do so.

The source-only Codex job cannot access APKs, fixture credentials or a write
token. Its only transferred artifact is an untrusted, short-lived diff.
A clean runner independently limits changes to up to three existing VSCO
runtime Java files and 100 changed lines, then builds the patch bundle
with a read-only token. A separate clean publisher revalidates the same
immutable artifact and uses the dedicated App only to create a new branch
and draft PR to dev. It never executes candidate code, updates existing
branches, approves, merges, promotes, or publishes a release.

This initial policy deliberately excludes new files, Kotlin patch-time
code, fingerprints, compatibility, stubs, resources, dependencies and
CI changes. The model must not guess host references or claim a fix is
verified. A build-only draft is **not a runtime-tested repair**. Before
approving, inspect its diff against AGENTS.md, apply the built patch
locally to the authorized exact fixture, install/launch and test the
affected feature and its disabled/default state. Never give a candidate
branch access to the private fixture or release environments.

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

## Selectable patch coverage

The APK smoke test explicitly selects all 17 VSCO features, including opt-in
features, rather than relying on the default selection, and checks the resulting
APK resource table for all selected markers. Keep the patch names in
`health.py` in sync with the public patch definitions. The standalone synthetic
suite additionally builds a restricted copy-link/hide-favorite variant to check
that stale preferences cannot re-enable absent patches. A real VSCO fixture
launch does not alone verify each individual selection.

## Opt-in live feature tests

For authenticated navigation, owned media downloads and experimental network
metadata observations, see [LIVE.md](LIVE.md). The live workflow is separately
protected and manually dispatched; scheduled Patch Health remains offline.

## Version-specific installed-fixture feature probes

After the existing stock and all-selected patch/application/launch checks pass,
the protected Patch Health job now runs a separate test-only instrumentation APK
inside each installed patched VSCO fixture. It compiles **only the probe**, not
a second copy of the runtime extension: reflection resolves the extension from
the installed target's classloader and uses the target's real resource IDs.

The test uses a disposable key to sign a temporary copy of the already-patched
APK and the matching instrumentation APK. The original authorized fixture is
not modified, the normal smoke check precedes re-signing, and neither test APK
nor key is uploaded. The emulator stays offline and app data is cleared between
two instrumentation attempts. All test packages are uninstalled afterwards.

Per-version outcomes cover the following:

| Check | What it exercises |
| --- | --- |
| Host layout integration | Real compiled layout XML: exactly one settings entry and the required download views for image/video feed and detail |
| Download posts | Real injected button binding, duplicate prevention, preference visibility, filenames and HLS recognition |
| Copy/share | Actual extension menu insertion and optional action-row behavior using real resource context |
| Profile viewer | Listener installation and disabled long-press behavior, without fetching a photo |
| Nine separate UI controls | Hide/restore views using resource IDs from each installed app version |
| Autoplay | Actual native preference backup and restoration on clean app data |
| Unmute | Actual extension player-adapter call against a controlled standalone player |
| Usage analytics and marketing attribution | Removal/restoration of synthetic integration entries through the installed extension, not a live registry |
| Independent selection | Repatch the same original fixture with only Copy media link; check exact markers, no download views/buttons or share action, and ignored stale preferences |

This is installed-fixture integration coverage, not authenticated end-to-end UI
coverage. The live VSCO launch is validated by the existing smoke test; probes
use synthetic view instances, URLs and integrations inside the actual target
process. Real feed navigation, the folder picker, authenticated media
downloads/remuxing, profile fetching, native player wiring and actual analytics
SDK behavior still require additional controlled test data or a test account.
A missing or inaccessible prerequisite is blocked rather than declared passed.
A failed assertion or missing known injected behavior must reproduce twice;
an incomplete instrumentation run, failed test-copy installation, or inconsistent
results are blocked. A failed copy-only patch application must also reproduce.

No secret or permission changes are required. Private fixtures are read only in
the existing protected main/dev health job. The public PR workflow exercises the
same separate-APK harness using the synthetic full and restricted targets, with
synthetic layout XML, without accessing any private APK. Only fixed version,
feature ID, and status records are sent to the isolated reporting job. Repeated
failures for declared supported versions create deduplicated issues keyed by
version and feature; unsupported candidates are advisory in the workflow log.
Blocked checks make the run non-green but never create confirmed-bug issues.
The existing API-based repair jobs are unchanged.

## Offline runtime feature probes

The scheduled Patch health workflow also builds a disposable synthetic Android
instrumentation APK from the public extension Java sources and runs it twice on
the same offline emulator, with test-app data cleared between runs. A second
synthetic APK checks selection isolation twice with only two feature markers. It is never
installed into VSCO and does not use the private fixture, a VSCO account, network
permission, or an API key. It exercises:

- filename templates, timestamp toggling and filename sanitization;
- detail action attachment, duplicate prevention, copy/share slot rules and disabling tools;
- image/video feed attachment, reuse of an injected button and enabling/disabling it;
- reversible profile/feed/promotion visibility settings and restoration of original visibility;
- tracking-query removal and preservation of unrelated link parameters;
- HLS variant/audio selection, byte-range parsing and encrypted-playlist rejection.

The probe uses synthetic IDs and views, not VSCO layouts, and compiles the public
Java sources separately from the actual patch bundle. It does not establish that
these behaviors work in the exact patched host APK, prove download or remux
success, exercise a real Settings screen, or check authenticated feeds/profiles.
The existing per-APK smoke statuses remain unchanged.

A separate read-only **Patch feature probes** PR workflow runs the same suite
when the extension or test automation changes. It has no GitHub write token or
secrets. In scheduled Patch health, two matching assertion failures create a
deduplicated feature-specific issue. Missing tooling, instrumentation crashes,
partial output, and inconsistent results are blocked, not reported as confirmed
feature bugs. The health run is non-green if any probe fails or is blocked.

## Local validation

```sh
python3 -m unittest discover -s .github/patch-health -p 'test_*.py'
```

The helpers are standard-library Python 3.11+. Archive verification also uses the Android SDK's APK Analyzer and apksigner. End-to-end patch/runtime checks
require the configured private fixture and Android tools.
