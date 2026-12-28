# v2.6.5-dev.13 — registration and playback UI / WebView diagnostics

Private verification candidate built on the exact dev.12 MPP, not a public release. Preserve the existing shared Glass, player state/queue and safety controls. Application-owned classes change only in the actual helpers and material-slider members. Cast donor, early method delta, other protected runtime dependencies and application resources remain unchanged. The canonical build checks the accepted predecessor, compile-only ABI projection, exact declared class replacements/additions, and the final byte hashes. The historical dev.12 recipe remains intact.

## Application-owned changes

- Reuse common queue ownership and order. The dialog has fixed header/current-position/close controls; existing thumbnails, row minimum height and drag semantics remain. The metadata total scans in bounded batches and distinguishes missing durations. See [queue audit](qa/queue-ui13-audit.md).
- Playback badges use the artwork's left-top corner, not center. No row size or visible row count is changed. Only active matching visible rows animate. See [indicator audit](indicator-audit.md).
- Registration uses the correct folder/list semantics and the existing common dialog input/accent state/theme rules. Only registration-owned lists prevent opaque restyling when Glass is active; normal mode and persisted/remote mutation behavior remain. No global Glass settings or sampling changes.
- WebView tracks navigation ownership, distinguishes correlated document/additional/unknown/stale events and retains the original first-operation certificate cancellation. Extend bounded user-triggered redacted diagnostics. The Android 10 cause and server origin chain are not established; see [R12 audit](qa/R12-audit.md).
- Both JVM/Android MaterialPilotExtension length and SHA checks remain mandatory. In an initial preflight, the real loader rejected the updated Material app payload while the old pin remained; the current recipe requires the exact newly reviewed payload, keeps stable payload checks unchanged and verifies that only the active loader's two literals move.
