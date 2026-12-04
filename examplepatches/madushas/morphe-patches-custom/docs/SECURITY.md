# Security notes

- App containers, account/session material, decompilation notes, local fixtures, and release helpers are not published. CI runs `check_public_hygiene.py` and rejects app-package files.
- Release dependencies are installed from the committed lockfile with lifecycle scripts disabled. CI fails on known critical npm advisories.
- `cross-spawn` is pinned to 7.1.0 through an explicit lockfile override; the previous 7.0.6 critical advisory is resolved.
- The release wrapper reads GitHub credentials through `gh auth token` on the build host and does not write tokens to disk. Publication is a separate guarded local action; CI never publishes.

## Dependency audit residual (2026-12-03)

`npm audit` reports two high-severity package entries (`npm` and its bundled `tar`) plus moderate transitive advisories in semantic-release's development-only dependency tree. There is no critical finding after the `cross-spawn` update. Upstream currently offers no non-breaking fix for the bundled `tar` findings, and an 8.x override cannot replace npm's bundled copy.

These packages run only in the local release toolchain, not in patched apps or the published bundle. The workflow installs integrity-pinned dependencies and does not accept user-supplied npm archives; dependency lifecycle scripts are disabled. Do not use `npm audit fix --force` to suppress these reports. Reassess with upstream semantic-release/npm updates by 2027-01-03, or earlier if the release process starts accepting untrusted packages or archives.
