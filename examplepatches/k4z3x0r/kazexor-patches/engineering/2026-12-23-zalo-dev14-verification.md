# Zalo 26.12.01 (261201901) dev.14 verification

Source f597fe94, tag 08dc92f4, feed 45476967. CI 51320970283, CodeQL 51320970273 and Release 51320970292 PASS. Downloaded patches-1.163.0-dev.14.mpp SHA-256 `d806066db24ce0336bf1ac895ac093363e99a1f6d07c86258402977460128be4` matches GitHub digest and attestation. Verified archive, both ChatPhotoPolicy references, comparison strings, 79 distinct Zalo names in DEX, 72 recommended, 7 optional and 14 Lab selections within that total. Offline checklist passed simulated search, filter, persistence and CSV checks. See [dev.13](2026-12-23-zalo-dev13-verification.md) for rollback, test evidence and limitations.

Physical comparison, camera sends and clipboard sends NOT_RUN. T1 BLOCKED by memory, T2 NOT_RUN and T3 BLOCKED without clean stock input. Device remains unchanged. No clone or Zen migration. Existing screenshots, simulated branches and downloaded DEX markers cannot verify actual playback, delivery or upload quality.

## Video research only

The modified sample has a shared video surface used by stories, trim UI, live streams and the movable viewer. Its start method reports state 3 after dispatch. The movable viewer registers an integer state listener. Its video surface speed setter delegates to ZMediaPlayer only. The platform fallback ignores the setter. Avoid global playback hooks. Check the exact listener, current owner, backend and reset behavior before exposing a control. No speed feature for videos is included in dev.14.

T0 PASS after fast-forward to the published dev.14 catalog and feed.
