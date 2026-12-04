# v2.3.3-dev.1 — UI/UX modernization, phase 1

Base: published v2.3.2, SHA-256 ac08a83565978efd51194d4f70ded3515d2c7ae7de776dbb8f5f0152096fd48a. This is a development candidate only. No changes to main, release metadata, or published assets.

- Make the native ripple on filled dialog action buttons visible against the existing accent, using the existing on-accent contrast color with 20% alpha.
- Bound transparent secondary dialog action feedback to a 22dp rounded mask, using the existing action-text accent.
- Preserve the actual button backgrounds, layout, typography, colors at rest, state handling, callbacks, checkboxes, and playback paths. Unknown drawable types retain the previous ripple behavior.
- Use Android's native RippleDrawable, without per-frame application callbacks or added dependencies.
- Keep all 8,908 existing helper classes. The only intended runtime delta is UiDialogs.actionButton plus its private ripple factory; ModernShorts and PatchVersion237 change version strings only. The other 85 MPP members must be identical.
- The published resource bundle remains authoritative, rather than reconstructing a historical cumulative payload for the new version. Both development CI and Gradle/CodeQL resource staging use the same verified overlay.

## Development constraints

Preserve checkbox-based settings; do not substitute toggle switches. Do not introduce additional pink, purple or magenta accents. Retain existing compact layout, color/theme behavior, control sizes and accessibility. Follow-up phases may address dialog transitions, tab selection feedback and list interactions, only after device review. No release without explicit authorization.

## Device validation requested

Check primary/secondary actions on light and dark dialogs, including playback controls, tag editor, settings and confirmation dialogs; ensure feedback stays inside the button, callbacks run once, disabled buttons do not activate, checkboxes are unchanged, and playback/comments remain smooth. CI static/bytecode checks do not prove visual behavior or Android runtime correctness.

## Accepted baseline
User confirmed operation on 2026-12-03. Private build 47028886174 and CodeQL 47028886186 succeeded, MPP SHA-256 d28123674b55125bd8f6a0467d5bc02db5376d00f6d0fa224862001794dc1742; 9,935,990 bytes. Continue with a larger cumulative UI increment in dev.2.
