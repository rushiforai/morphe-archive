# Deferred bugs

Minor and trivial findings that we choose not to block a PR on live here. Major,
security, and data-loss findings are fixed before merge instead.

Rules:

- Add a `- [ ]` item when deferring a finding. Include the source (PR, commit,
  review/comment), severity, file/location, and the concrete failure or risk.
- When fixed, change the item to `- [x]` and add the fixing commit or PR.
  Keep the checked item for history; remove checked items only when pruning
  the backlog after a review pass.
- Re-read the open items during later reviews and whenever touching the
  affected file. Never delete an open item without fixing it or recording why
  it is no longer valid.

## Deferred from PR #160 (update checker and stock downloader)

- [ ] Existing-artifact validation uses rank-based version equality instead
      of an exact trimmed `versionName` match: `3.7.0b` and `3.7.0beta`
      compare equal, so a mismatched artifact folder can be accepted.
      (`tools/download_app.py` `_existing_artifacts_valid`; CodeRabbit review
      `14441ba`, Minor)
- [ ] Prefer an exact APKMirror feed version string before qualifier aliases
      when selecting the release to download. (`tools/download_app.py`
      `fetch_apkmirror_stock`; CodeRabbit review `14441ba`, Minor)
- [ ] Preserve the `Release.beta` flag in comparison/grouping keys so a feed
      entry titled `2.0 beta` (stored as `version="2.0", beta=True`) does not
      compare as a final `2.0`. (`tools/check_updates.py`; CodeRabbit review
      `75182ec`, Minor)
- [ ] Treat unsupported ZIP compression (`NotImplementedError`) from archive
      reads during bundle validation as an invalid artifact and preserve
      source fallback. (`tools/download_app.py` `read_manifest_attrs`;
      CodeRabbit review `75182ec`, Minor)
- [ ] Order previous profiles by the verified release version from the
      manifest, not the normalized folder name (Nova's `90700-9.0.7` folder
      parsed as `90700` can be skipped for a `9.0.8` request), while keeping
      rollback strictly earlier than the requested version.
      (`tools/download_app.py` `previous_profiles`; CodeRabbit review
      `75182ec`, Minor)
- [ ] Exclude empty GitHub `browser_download_url` strings before ranking APK
      assets, so an empty `xda-release.apk` row cannot outrank a valid APK.
      (`tools/download_app.py` `fetch_github_stock`; CodeRabbit review
      `75182ec`, Minor)
- [ ] Quote the `<version>` placeholder as one shell argument in the
      latest-version recovery command. (`tools/download_app.py`; CodeRabbit
      review `75182ec`, Minor)
- [ ] Allocate a short, independently generated staging filename so long
      destination basenames do not exceed filesystem name limits.
      (`tools/download_app.py` `download_and_publish`; CodeRabbit review
      `75182ec`, Minor)
- [ ] Make Nova source labels and manifest `versionName` identities consistent
      (`9.0.7` vs `90700 (9.0.7)`) across lookup and intake, or require manual
      acquisition for that alias. (CodeRabbit architecture review `14441ba`,
      Minor)
- [ ] Apply the same HTTPS/port/host allowlist and per-hop redirect validation
      to `tools/check_updates.py` requests as the downloader uses. (CodeRabbit
      architecture review `75182ec`, Minor)
- [ ] Validate feed-provided release URLs against the source host policy before
      printing them in checker output and manual-fallback links. (CodeRabbit
      architecture review `75182ec`, Minor)
- [ ] Loose split APK sets in `.tmp/<app>/<version>/in/` are profiled file by
      file, so one split can stand in for the full variant profile; require the
      base APK or validate the whole set as one artifact. (CodeRabbit
      architecture review `331de4c`, Minor)
- [ ] Complete the deferred finding entries with concrete failure/risk details
      and affected file/location: exact APKMirror selection order, checker
      request validation, release-URL validation, Nova alias handling, and
      loose-split APK profiling. (`docs/BUGS.md`; CodeRabbit review
      `6427453135`, Minor)
- [ ] Include documented declines in the PR review stop condition alongside
      fixes and backlog entries, so a major finding can be declined with a
      recorded reason. (`AGENTS.md` listener/review policy; CodeRabbit review
      `6427453135`, Minor)
