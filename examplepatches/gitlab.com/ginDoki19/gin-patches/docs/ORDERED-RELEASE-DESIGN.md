# Ordered releases: prototype design

This is a design and an offline queue simulator, not an operational queue or publisher. A fixture's `evidence_complete` and `eligible` flags are assertions, not proof. No publication or protection settings are changed.

## Required behavior

Every successful eligible dev-to-main merge must have its own ordered release. Build and publish the oldest unresolved merge first. A prepared or partially published release must be reconciled before the next starts. A conflict or uncertain remote state stops the queue for investigation; it is not silently skipped or rebuilt. Distinguish a verified empty queue from a failed or incomplete enumeration. Numeric `sequence` in the simulator is an input convention only; GitLab MR IID, pipeline ID and timestamp must not be assumed to prove target-branch merge order.

## Architecture still to implement and test

1. Determine actual ordering from authoritative, complete target-branch history and merged MR identity, account for merge strategies, and durably record an immutable cursor. Detect missing events, rewritten history, ambiguity, failed pipelines, and the initial baseline. The current MR inspector alone doesn't provide this ordering. Define how a failed merge pipeline is retried without losing later eligible merges.
2. Serialize all release state transitions with one GitLab resource group plus a durable, conflict-safe ledger. GitLab resource groups protect only jobs using the same group in this project; they don't prevent users or other API clients from changing state. Default ordering is unordered. Avoid treating a lock or sequential pipeline IDs as a completeness proof.
3. Preserve the exact prepared commit, bundle and hashes in durable storage before remote writes, with an explicit retention policy. Preview CI artifacts can expire. Design version planning per merge, including previous release and Conventional Commit range, without counting bot-only commits as user changes.
4. If main advances while an earlier merge is publishing, never reset or overwrite it. A release commit prepared from that older merge cannot simply be fast-forwarded onto advanced main. Decide and implement a safe scheme for release tags, patch list, Morphe metadata and later dev synchronization that preserves both every merge and main's current content. This is not solved by the simulator.
5. Record write progress, verify exact package bytes and tag target and release asset, then advertise metadata last using a conditional update tied to the currently observed main. If state changed, reconcile or stop; check-then-upload is not atomic. Prior releases must remain unchanged.
6. Resume using the preserved exact candidate, never a rebuild. Test lost responses after each remote write, duplicate jobs, newer merges during failures, cancellation, permission failures, conflicting assets, stale metadata, expired evidence and manual intervention. Only enable a real publisher after the implementation and end-to-end tests pass.

Reference: https://docs.gitlab.com/ci/resource_groups/
