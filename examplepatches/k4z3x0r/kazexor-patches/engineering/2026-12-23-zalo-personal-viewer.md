# Zalo 26.12.01 build 261201901, Personal rows and viewer speed

## Issue #397

The reporter on dev.12 and non-root Magic OS shows three unwanted Personal rows. No redacted log or comments at review. On the previously patched sample (SHA-256 prefix 00d400e7), the list loop exits from 0781 directly to 07cf. The filter at 07cc follows a throw and the branch skips it. The hook hit at entry therefore cannot prove filtering. Replace the labeled return with the call and add the same return immediately after it. Retain the original row predicates, service rights and all attribution. Two dexlib regression tests cover normal and high registers and rejection of ambiguous exits. In-memory replay on the sample confirmed the old and corrected branch destinations. No APK was written.

On device rebuild the Personal tab with zCloud, QR Wallet, zStyle and business controls off, individually on, together on and paused. Preserve My Documents, storage, account security and privacy. The server-supplied zStyle card still depends on the existing model predicate. Keep the issue open until confirmed on a device.

## Movable viewer

Opt-in inside the existing hidden features Lab. Resolve the viewer listener, view field and player field from the host at patch time. Require the native backend and both public speed methods, hide controls when missing. Skip the feed subclass, live, editor, story and platform player. Use 0.5× through 2× with 1.25× initially selected. Recheck object identity on preference changes, remember the initial rate per weakly held player, and do not undo a subsequent independent host change. Record a diagnostic only after reading the requested rate back. This is not a measurement of frame timing. Numeric settings backups accept the seven defined values.

Modified sample resolver and negative backend check PASS. Focused Kotlin compile, 2 Kotlin branch tests and 82 Java tests PASS. Physical checks still needed for start, pause, resume, changing speed during playback, closing, reuse, fallback, audio sync and master pause. No new account activity. T1 memory constrained, T3 blocked without stock input, T4 and T5 NOT_RUN. Rollback to the verified dev.14 artifact in the previous checkpoint.
