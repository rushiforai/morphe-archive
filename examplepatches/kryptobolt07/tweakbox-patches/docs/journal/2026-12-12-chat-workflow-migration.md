# Moving chat research and verification to the shared workflow

- **Date:** `2026-12-12`
- **Scope:** `repo`
- **Summary:** Compared both workflows against the chat prototype, preserved its plan and research, and corrected missing Kotlin references and false positives in patch verification.
- **App version:** `2026.49.0` (`2649050`)
- **Related:** [Execution plan](../specs/reddit-chat-search/implementation.md#execution-plan), [ADR 0007](../decisions/0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md), [ADR 0008](../decisions/0008-conditional-guardrails-and-single-owners.md)

## Findings

The previous branch (`d4fd0d7`) passed 20 tooling tests. Its separate plan made progress explicit, but changes to search also touched a feature map, catalog, brief and parent plan. The newer workflow (`72bf153`, 39 tests) generates the lookup tables, keeps step status in the spec and separates local evidence from durable findings. The split spec retains all nine stage A steps and their dependencies. The proposed themed Views decision moved to [ADR 0009](../decisions/0009-reddit-screens-as-themed-views.md) because the two branches had assigned 0006 to different decisions.

Running the newer extractor on the actual patch exposed two missing hook calls, signed literals truncated to zero and string lists omitted from the generated reference. The corrected extraction covers both injection sites. Raw anchor counts are a diagnostic. The enabled patch run tests the combined fingerprints.

A successful default run can apply zero patches. The helper now checks named selections and individual step results and preserves each run separately. The signed-in comparison also exposed a clear-and-retype regression. See the [verification record](../specs/reddit-chat-search/verification.md#verification-record) for commands and outcomes.
