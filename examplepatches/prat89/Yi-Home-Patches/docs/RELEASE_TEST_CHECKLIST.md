# Release gate

- [ ] Verify all source provenance, license obligations and applicable app/service terms; review the two quality patches' plan-gate behavior and any resulting rights/policy concerns. Do not distribute questionable functionality until resolved.
- [ ] Replace owner and author placeholders; verify source, website, contact and package identifiers.
- [ ] Compile with original pinned versions and verify template compatibility, generated patch list, bundle metadata, checksum and signature. Do not silently weaken dependency verification.
- [ ] Verify 15 patches, 11 default-enabled and 4 opt-in; General first with zero-width ordering; no visible indentation; Default video quality dependency.
- [ ] Test the default set, each opt-in separately and all patches together against the exact supported builds (7.0.4 and 7.0.5). Record real versions and results.
- [ ] Test clean side-by-side install, login, app restart, notification delivery, recording playback and stock app isolation. Test light/dark mode, QR navigation, portrait/landscape, PiP, zoom, live quality and stream stats; test unavailable states and direct vs other camera paths.
- [ ] Validate unsupported builds fail safely and patch selection remains intact when upgrading.
- [ ] Test remote repository source, icon, metadata, install from release and a subsequent update. Do not mix local and remote sources for the same test without checking for duplicates.
- [ ] Publish only sanitized screenshots; use neutral test data, avoid camera feeds and personal information.
- [ ] Ensure no APKs, generated binaries (except checked-in Gradle wrapper), secrets, private logs or signing keys are tracked. Enable private security reporting.
- [ ] Review signed release and release notes before enabling public visibility.

## v0.2.1 device test record — 2026-12-24

- [x] Maintainer confirmed dev.6: physical HD fallback from a 4K preference, both SD playback paths, PiP lock/unlock with video only and restored controls on exit.
- [x] Maintainer reported dev.9 works after the final App Settings toggle, divider and app-support changes. This is general acceptance, not a separately recorded full matrix.
- [x] v0.2.1 release source Kotlin is unchanged from the tested dev.9.
- [ ] Verify signed v0.2.1 CI result, asset/checksum, remote source update and all 15 patch metadata entries; record exact Manager/device results.
- [ ] Verify default-off autoplay, on/off persistence, native cloud behavior and SD unavailable states on the signed release, along with remaining regression tests.

## Historical device test record — 2026-12-14

- [x] Public remote source import: successful on the owner's device (owner reported successful import). Stable channel metadata points to v0.2.0.
- [x] Screenshots confirm the source icon, remote-source indicator, version 0.2.0, signing fingerprint displayed by Manager, 14 patches, one supported app, and four ordered categories (1 / 2 / 5 / 6). All 14 are selected in the example; this is not a verification of default selection. Pre-release patches was enabled in the captured source screen; stable-only channel behavior remains to be tested.
- [ ] Verify patching/installation from the remote source and a subsequent version update. Successful import alone does not establish these results.
