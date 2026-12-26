# Add service actions selectively instead of renaming every filter

[Phase 1 deferred action changes](0005-action-deferral.md) because a client rewrite list does not identify which services the client calls. For Phase 2, keep the original action and add a companion action only where the existing service handles both under the same access checks. This preserves original callers without assuming that a manifest change alone implements a service.

YouTube and YouTube Music were later confirmed to connect through these actions on a phone.
