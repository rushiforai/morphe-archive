# App maintenance automation

Finds newer versions of the supported apps, verifies what can be verified in the cloud, and keeps one
**Maintenance dashboard** issue up to date. It never commits, merges or releases anything.

Two halves share one contract (the dashboard state and the status words below):

| | Cloud (`.github/workflows/app_maintenance.yml`) | Local (maintainer's machine) |
|---|---|---|
| Runs | daily cron, or manually (`only`, `force_all`, `mode`) | on demand |
| Discovery | public sources only | adds the maintainer's authenticated store checks |
| Verification | developer-published APKs only (GitHub releases): signer pin, CLI apply without `-f` with `--validate` | every app: smoke test, fingerprint probe, CLI apply without `-f`, stock-vs-patched comparison |
| Output | dashboard, issue links, step summary, JSON report artifact | one rolling **draft** pull request to `dev` |

## Discovery

`python -m maintenance.run discover` (from `.github/scripts`) checks only the apps that are **due**:

- **Cadence:** each app's interval is a third of the median gap between its recent releases, clamped to
  1-7 days (2 days until there is history). After a source failure the app is retried the next day.
  `force_all` or `only` check apps immediately.
- **Sources, in order:** the developer's GitHub releases (stable channel; nightly, beta and dev builds and
  wrong assets are filtered by `config.json`), the public Google Play listing, then F-Droid and the APKPure
  version list as mirrors. An entry with `version_only` names versions but has no APK. Aptoide is never used. Requests are retried with backoff on 429/5xx, GitHub
  answers are cached by ETag, and a source that is rate-limited, or fails three times in a row, is skipped
  for the rest of the run. A time budget ends long runs early; the rest of the apps stay due for the next run.
- **Classification:** a developer source decides. Mirrors alone only report (`NEWER_REPORTED`), unless
  two agree. A mirror's version is the highest it lists (its list order is ignored); a source whose
  newest build is older than the verified one is `SOURCE_BEHIND`, not "current": it could not show an update.
  A newer version stays known until the channel that named it takes it back or the target reaches it: while GitHub does not
  answer, the Play page of the old version changes nothing. A release counts as a pre-release by GitHub's flag, its tag or
  a title that is itself such a version, not because its title mentions a beta.
  A pre-release of the verified version is older than it, and a build suffix that only one of the two names has cannot be
  compared (`AMBIGUOUS`). A newer version that was seen stays reported until the target reaches it or the developer's
  own channel takes it back; a failed check or a lagging mirror does not hide it.
  Stored answers are judged again against today's targets on every run, without a request. Wear builds, a different
  version scheme and disagreeing sources are `AMBIGUOUS`. Excluded or frozen
  apps (`config.json` `excluded`) and any-version targets are `EXCLUDED`.
- **Early hints:** a listing with a later update date under the same version name makes the app due at once and is shown
  as "maybe a rebuild". A store page that could not be read is counted apart from one that names no version.

| Discovery status | Meaning |
|---|---|
| `CURRENT` | the verified version is the newest seen (marked "mirror only" when no developer source says so) |
| `SOURCE_BEHIND` | the source shows an older build than the verified one, so an update would not be seen here |
| `NEWER_CONFIRMED` | a developer source (or two agreeing mirrors) shows a newer version |
| `NEWER_REPORTED` | one mirror shows a newer version |
| `AMBIGUOUS` / `UNKNOWN` | unclear, or no public answer |
| `PROVIDER_FAILED` | every source that was asked failed |
| `EXCLUDED` | not tracked (frozen, any-version) |

**Several targets for one package.** Experimental twins (the same app and target under two patch sets) share
one check and one verify run, and a verified update bumps every twin. Builds that differ by form factor
(for example an Android TV build) or pin per-ABI version codes share the package's discovery result, marked
as such with lowered confidence, because public listings show one version per package. They are not
cloud-verified; the local half handles them.

## Verification

The verify job runs for every `NEWER_CONFIRMED` app whose developer publishes the APK on GitHub, once per
package and version (variants share the run):

1. download the release asset and check GitHub's published SHA-256 digest;
2. `apksigner`: the signing certificate must be one of the Compatibility's `signatures` (else `SIGNER_MISMATCH`);
3. `aapt2`: package, version and an arm64-v8a build (else `INCOMPLETE` / `WRONG_ABI_OR_SPLITS`);
4. point the Compatibility's single `AppTarget` at the new version in the runner's checkout (never committed);
5. build the bundle and apply every patch for the package with the pinned Morphe CLI, **without `-f`**,
   with `--exclusive --validate --result-file`. Only the structured result file counts.

| Verification status | Meaning |
|---|---|
| `APPLIES_CLEAN` | every patch applied and every fingerprint match was unique (`--validate`) |
| `FINGERPRINT_DRIFT` | a fingerprint no longer matches (engineering needed) |
| `REGRESSION` | a patch failed for another reason |
| `INCOMPLETE` | a step did not run or gave no structured result |
| `COMPATIBLE_EQUIVALENT` / `COMPATIBLE_REVIEW` | local only: every check passed and the change signature equals / differs from the verified version's |

`APPLIES_CLEAN` is the "applied" evidence level: it does not show that the app still works. Smoke tests,
the full fingerprint probe, bytecode comparison, semantic review and runtime checks are separate levels and
are never inferred from it. The APK is deleted after the job and is never uploaded as an artifact.

The local half's **change signature** normalises a stock-vs-patched comparison (obfuscated names,
registers and offsets removed; opcodes, literals, strings, framework calls and the extension classes kept).
Bytecode alone is not enough: the local half also records the **non-bytecode effects** of the patched APK
against its stock APK: manifest changes, added or removed resources (resource IDs normalised), added or
removed files and native libraries, and the digest of every extension module the patches reference.
`COMPATIBLE_EQUIVALENT` needs both the bytecode signature and the effects digest to equal the verified
version's, with the same patch set and comparison helper; any difference, or effects that could not be
recorded, needs a review (`COMPATIBLE_REVIEW`).

Equivalence is mechanical, not semantic. A semantic result is only *inherited* when the verified version's
baseline was itself reviewed; otherwise semantic stays `NOT_RUN` and the update waits for a review before it
goes into a pull request.

## Reporting

- **Dashboard:** one issue titled "Maintenance dashboard", edited in place. A hidden, compressed block at the
  end holds the state between runs. A run refuses to write when the dashboard changed since it started.
- **The dashboard is untrusted input.** Only an open issue opened by the workflow's bot account counts as the
  dashboard. Its state block carries a checksum and size limits; several blocks, a checksum mismatch, an
  oversized or unknown-schema block are rejected, and every app entry is validated field by field (unknown
  constants, statuses, malformed versions or links are dropped and counted). Unusable state falls back to
  the workflow's cache copy, otherwise the run starts fresh; it never fails on a damaged dashboard.
- **Metrics:** the state keeps one line per run (last 60): duration, apps due, checked and answered, updates seen, cloud verifications and how many applied cleanly, notifications, and the lead time from first seeing an update to supporting it. The dashboard shows the last ten.
- **Digest:** at most one comment per run on the dashboard, only for updates or verification results that
  are new since the last notification.
- **User requests:** open issues that ask for an update of the same app get the `app-update` label and one
  short note per app and version. Nothing is closed, and mirror-only reports never notify anyone.
- Automated reports are not sent to the AI issue triage (the triage step skips bots and maintenance markers).

## Modes and switches

- Repository variable `MAINTENANCE_MODE`: `dry-run` (default) writes only the step summary and the report
  artifact, including the GitHub actions it would take; `live` edits the dashboard and issues.
- Repository variable `MAINTENANCE_REF` (default `dev`): the branch every job checks out. The workflow file runs from the default branch; the supported versions, the scripts it calls and the patches it verifies come from the checked-out development branch, so script changes take effect when they reach that branch.
- The local pull-request step is a dry run unless explicitly enabled on the maintainer's machine.

## Pull requests

The local half keeps **one rolling draft pull request** to `dev` on the bot branch `auto/maintenance`:

- Each app is verified alone on a clean tree and its edit is saved separately. The branch is rebuilt from
  the current `dev` on every run, with **one commit per app** ("update X to version N"), so it never goes
  stale or conflicts, an app that stops passing simply drops out, and a reviewer can drop one commit.
- Only apps whose checks all passed and whose semantic result is reviewed or inherited are included.
- It refuses to touch the branch when it carries a commit without the automation's trailer (human work),
  and it never runs on a tree with uncommitted human edits.
- Why one batch instead of a pull request per app: every merge to `dev` publishes a prerelease, the per-app
  commits already give failure isolation, and per-app pull requests mostly end up closed or superseded when
  the next version arrives before review.
- To turn the workflow off: Actions tab > App maintenance > "..." menu > Disable workflow.

## Files

- `.github/scripts/maintenance/`: `run.py` (CLI), `targets.py` (reads `Constants.kt`), `versions.py`,
  `sources.py`, `net.py`, `classify.py`, `state.py`, `dashboard.py`, `issues.py`, `github_api.py`,
  `verify_public.py`, `signature.py`, `config.json` (GitHub release sources, exclusions).
- The local half (smoke tests, fingerprint probe, comparison, effects, pull requests) uses the maintainer's
  private tooling and is not part of this repository.
- Tests: `.github/scripts/tests/test_maintenance.py` (no network; run by the release workflow's unit tests).
