# Zalo 26.12.01 hidden-feature follow-up

Date: 2026-12-23  
Package: `com.zing.zalo` 26.12.01 (`261201901`)  
APK evidence: previously patched research sample, SHA-256 `00d400e7303f1d7c8863a51babf5069386912883da9d622642ffff442dc491ac`

## Result

The follow-up scan found no additional feature that is both new to the current
Zalo catalog and safe to expose without a verified client hook. Four candidates
were recorded in discovery session `zalo-hidden-20261223`.

| Candidate | Result | Evidence |
|---|---|---|
| VoIP live call ASR captions | Rejected as new work | Already exposed by `ZaloDynamicFlagLab` as `VoIP Live Call ASR Captions Flag`. The APK also contains `CallASR` and caption strings. Availability still depends on provider, model and consent. |
| Camera double-tap / shake-to-find | Rejected for implementation | Strings such as `btn_shaketofindfriend` and `GestureDetector` exist, but no verified handler or safe fingerprint was established. |
| Local sensitive-content and OCR review | Rejected as new work | `SensitiveDataHub` and OCR result paths exist, while OCR/media inspection is already cataloged. A separate review flow was not proven. |
| Call/story caption presentation | Rejected as new work | Caption editor and `share_view@show_caption_toggle` are already present in current code. |

## Boundaries

This is static APK research only. No account login, message access, call,
network payload, entitlement, or server-side feature was changed. The discovery
session remains open because a clean stock 26.12.01 APK is unavailable and the
remaining areas cannot be claimed as exhaustively covered from the patched
sample.
