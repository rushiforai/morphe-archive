# Memory

Running log of session changes and achievements. Keep concise; newest entries on top.

## 2026-12-19 (follow-up)

- Fixed v1.0.1 regression where the exit menu and double-back-to-exit did nothing: `LVQ.b` was early-returned, and the exit handlers return immediately after calling it without finishing the activity.
- Stopped patching `LVQ.b` and `LVQ.f` so the exit-confirmation and save-success dialogs remain functional; ad fields stay null because ad loading (`LVQ.c/d/e` and all other ad loaders) remains disabled.
- Added `LVQ.b`/`LVQ.f` caveats to `known-issues.md` and `notes.md`; rebuilding and releasing v1.0.2.

## 2026-12-19

- Updated compatibility and both patches for QuickEdit 1.12.13 (`versionCode 286`), replacing all obsolete 1.12.11 fingerprints.
- `Remove ads` now early-returns Google Mobile Ads initialization, UMP consent construction, app-open/interstitial/native/banner load/select paths, and strips/disables the 1.12.13 ad manifest entries.
- `Remove telemetry` now early-returns Firebase provider initialization, `FirebaseAnalytics.getInstance`, app analytics event logging, and Audience Network provider initialization, and removes/disables the corresponding manifest entries.
- Verified the build, both patches together (10 changed classes), and each patch independently (6 ad classes, 4 telemetry classes) with manifest and partial bytecode inspection.
- Documented the pre-existing 1.12.13 `SdkDexVerifier` cross-DEX failure caused by dangling Amazon PrivacyPass references and the `PerDexVerifier` test-harness workaround.

## 2026-12-18

- Created `AGENTS.md` with build commands, repo conventions, and pointers to detailed notes.
- Added `known-issues.md` (Morphe patcher, fingerprint, and build/environment caveats), `architecture.md` (current bundle/build/release architecture), and this `Memory.md`.
- Added project rules for caveats, comments, tests, architecture docs, and `[skip ci]` on docs-only commits.
- No patch code, fingerprints, or generated files changed.
