# Episode: Vogelkop v1.7.0 candidate (2026-12-27)

## Context

- Roadmap: offline APK checker, reliable Manager reports, device tests and signing continuity.
- PR #16 merged with additional Beta startup guards and analytics fixes during the interruption.

## What happened

- Earlier Codespaces candidate: 69 Python, eight JVM DOM, seven backup regressions, clean DEX build, 8 Beta base cases, 10 Manager selections and stripping rejection passed.
- Stable 103 and 105 inheritance and opt-in download guards, GX sponsored tile removal and both Mini APK patch cases passed.
- ARM translation Android 16: Stable 103 patched native SIGILL twice; stock survived repeat. Stable 105 and GX stock and patched reached welcome. Mini 99.8/99.9 rejected by ABI.
- Merged code: Modal Manager 13/13 with 88 rewrites, verified signed APK and ten matching host DEX digests. Latest Codespaces unit suites: 75 Python, seven backup, eight JVM and DEX comparison passed. Clean merged build and 13 Manager selections passed with no warnings, DEX equality for forced startup options and stripping rejection. All 7,300 non-META-INF payloads of the Stable 103 APK patched with both candidate revisions match the output of v1.6.1.

- Follow-up Codespaces final merged patch/ZIP checks passed on all five browser fixtures. Stable 105 inheritance and GX 24-list comparison passed. Android 11 x86 ARMv7 translation: stock and patched Mini 99.8 and 99.9 passed cold and warm HTTP/JS callbacks with matching per-case marker after restart and empty crash buffers. Stock GX passed both callbacks and PID checks with an empty crash buffer. Patched GX reached WelcomeActivity. The 28 December Codespaces billing block prevented recovery of the remaining logs. Native ARM and 1DM remain unverified.

## Outcome / handoff

- See docs/v1.7.0-testing.md for exact revisions and outstanding release checks. Native ARM launch is unverified.
- Keep Actions off. Do not rotate the v1.6.1 signing key.
