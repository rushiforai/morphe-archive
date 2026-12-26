# Automatic upstream updates

Dual VoT Patches tracks both Morphe release channels:

| Dual VoT branch | Morphe branch | Manager channel | Release type |
| --- | --- | --- | --- |
| `main` | `main` | Stable | GitHub stable release |
| `dev` | `dev` | Pre-release patches enabled | GitHub pre-release |

The scheduled workflow has two staggered, independent deliveries: each checks
both channels every two hours, at minute `23` and minute `53` (UTC). This keeps
the normal update cadence within two hours and limits a single missed GitHub
schedule event to the next staggered delivery. It synchronizes exact Morphe
release tags, not arbitrary unreleased branch commits.

Each scheduled delivery uses its own concurrency group. A queued runner job in
one schedule slot therefore cannot block the other slot; manual runs remain
serialized with each other.

Publication has a separate lock per channel, shared by both schedules and
manual runs. Dev can prepare its own prerelease when Stable fails. If the two
upstream branches point to an unpublished Stable version, Dev waits for its
shared Stable bundle.

After Stable publishes an update, the workflow immediately runs the Dev
channel as well. When upstream Dev is still on the new stable base, this is a
branch-only update that pulls `dev` up to the stable version without a new
release. This also happens for a manual `stable` run, so Morphe Manager with
**Pre-release patches** enabled does not keep showing an older `dev` bundle
after a stable release.

## Safety model

Preparation and publication run as separate jobs:

1. A read-only job fetches the upstream tag, performs the merge, builds the
   Android patch bundle, regenerates metadata, and validates Dual VoT.
2. The job exports an incremental Git bundle, release plan, and `.mpp`.
3. A write-enabled job checks out the same controller commit used by Prepare
   and downloads that attempt's exact artifact. It verifies the plan, commit
   and SHA-256 before publishing the release and advancing the channel branch.
   The job runs only the controller code.

An update is rejected when:

- an unknown source file has a merge conflict;
- a candidate's controller, settings, resource or JVM compatibility tests fail;
- Gradle compilation fails;
- a required Dual VoT source file is missing;
- either translation patch is absent from generated metadata;
- the `.mpp` manifest, version, size, ZIP integrity, license files or checksum
  are inconsistent;
- the Yandex player-event compatibility tests fail, including execution without
  Kotlin classes;
- a Java-only YouTube extension's compiled DEX links `kotlin.Unit` or
  `kotlin.jvm.functions.Function1`, which are absent from that runtime;
- the remote branch changes while the candidate is building.

On failure, the previous published bundle remains available and the workflow
creates or updates a deduplicated `automation` issue with a link to its logs.

## Versioning

Automated versions keep the exact Morphe base and add the current Dual VoT
revision. An upstream-only Morphe update does not reset that revision:

```text
Morphe stable 1.37.0 -> 1.37.0-dualvot.7
Morphe dev 1.37.1-dev.1 -> 1.37.1-dev.1-dualvot.7
```

The number after `dualvot.` changes only when the Dual VoT integration itself
changes. This keeps stable and pre-release builds on the same understandable
Dual VoT generation while their Morphe base versions may differ.

Users receive `main` by default. Morphe Manager checks `dev` as well when
**Pre-release patches** is enabled for this source.

## Manual operation

Open **Actions → Sync Morphe upstream → Run workflow** and select:

- `all` to check stable and pre-release sequentially;
- `stable` to check only Morphe `main`, and pull `dev` up when Stable
  publishes an update;
- `dev` to check only Morphe `dev`.

Prepare and Report use the repository-scoped `GITHUB_TOKEN`. Publish uses the
existing `UPSTREAM_SYNC_TOKEN` to update refs that may contain workflow changes.
If the branch push response is lost, Publish checks whether the candidate is
already reachable from the remote branch. It preserves the release if the
server state cannot be verified.

## Test candidates

The PR workflow for changes from this repository targeting `main` builds an
exact Dev preview from the published branches, the proposed controller and the
selected Morphe tag. It uploads the test MPP and its SHA-256 with read-only
repository and package permissions. The preview has no publication job.
