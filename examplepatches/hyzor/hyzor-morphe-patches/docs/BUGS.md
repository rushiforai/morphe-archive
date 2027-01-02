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

- [x] Existing-artifact validation uses rank-based version equality instead
      of an exact trimmed `versionName` match: `3.7.0b` and `3.7.0beta`
      compare equal, so a mismatched artifact folder can be accepted.
      (`tools/download_app.py` `_existing_artifacts_valid`; CodeRabbit review
      `14441ba`, Minor) — Fixed in `c65919a`: both intake checks use
      `version_identities_match` (exact trimmed match, plus Nova's
      parenthesised marketing form).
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
- [x] Make Nova source labels and manifest `versionName` identities consistent
      (`9.0.7` vs `90700 (9.0.7)`) across lookup and intake, or require manual
      acquisition for that alias. (CodeRabbit architecture review `14441ba`,
      Minor) — Fixed in `c65919a`.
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

## Deferred from PR #169 (release workflow preflight)

- [x] Obsolete: the last-release-commit checkpoint was removed in favor of a
      simpler per-push scope check. (`.github/workflows/release.yml`;
      CodeRabbit architecture review `6431203054`, Minor)

## Deferred from PR #170 (release workflow simplification)

- [ ] A failed qualifying release run whose patch commit stays unpublished is only retried
      by the next patch-relevant push on `main`/`dev` or a manual rerun (`gh run rerun`).
      A following docs/tools push is skipped by the release scope check, and the repair
      lane cannot recreate a missing asset. This is the accepted tradeoff for the simpler
      per-push scope check; restore pending-release awareness only if this becomes frequent.
      (`.github/workflows/release.yml` `scope` job; CodeRabbit architecture review
      `6431431541`, Minor)

## Deferred from PR #172 (Nova 9.0.8)

- [ ] APKMirror's R2 download handoff is trusted on archive, package and
      version checks plus a certificate-identifier comparison, not on APK
      signature verification over the delivered bytes. A tampered object
      delivered from APKMirror's pinned R2 account could be accepted as
      stock; base refused the R2 hop. Bind the handoff to APKMirror's
      delivery account (done in `932ba5c`) and verify the APK signature
      over the delivered content before publication, or pin an expected
      digest. (`tools/download_app.py` `fetch_apkmirror_stock` /
      `verify_downloaded`; CodeRabbit architecture review `6431903383`,
      Minor)

## Deferred from PR #195 (atvTools 2.0.0 + Disable tracking)

- [ ] Selecting only `Disable tracking` applies and reports success, but the re-signed APK
      still trips atvTools's native `liba.so` integrity check (SIGABRT) because
      `DisableSignatureCheckPatch` lives under `Unlock Premium`. The limitation is documented;
      reject the unsupported combination or surface that the output is static-only.
      (`patches/src/main/kotlin/dev/hyzor/patches/atvtools/tracking/DisableTrackingPatch.kt`;
      CodeRabbit architecture review `6489346744`, Minor)
- [ ] With `Unlock Premium` active, the restore UI reads the synthetic entitlement and reports
      restore success without a billing-backed restore; `docs/device-checks.md` treats that
      message as a pass. Distinguish local entitlement from a Play Billing restore.
      (`patches/src/main/kotlin/dev/hyzor/patches/atvtools/premium/UnlockPremiumPatch.kt`,
      `docs/device-checks.md`; CodeRabbit architecture review `6489346744`, Minor)
- [ ] `UmpConsentRequestFingerprint` still pins the consent SDK's `Y0.c` names after the
      app-owned listener parameters were unpinned; a future SDK rename needs re-resolution.
      Replace with a structural anchor from the method body if the body stays uniquely
      matchable. (`patches/src/main/kotlin/dev/hyzor/patches/atvtools/tracking/Fingerprints.kt`;
      CodeRabbit review `6489346744`, Minor)

## Deferred from PR #265 (Yahoo Finance)

- [ ] Resolve Yahoo Finance's feature-flag reader structurally instead of pinning
      R8 names `finance/config/c`, its `a`/`c` getters and field `a`
      (`patches/.../yahoofinance/shared/Gates.kt`, `FlagValueFingerprint`,
      `FlagServerValueFingerprint`). Another 26.25.1 build with a different R8 mapping
      would break every `offFlags` patch. (Claude and Cubic review on PR #265, Minor/P2)
- [ ] Resolve the onboarding arbiter and step types by shape instead of pinning
      `onboarding/arbiter/c`, `onboarding/arbiter/b` and field `a`
      (`patches/.../yahoofinance/misc/RegisterStepFingerprint.kt`,
      `HidePopupsPatch.kt`). Same-version build mapping changes would break the pop-up
      hook. (Claude and Cubic review on PR #265, Minor/P2)
- [ ] The Yahoo Finance device flow's visual checks (no ad rows on Home/Markets, no
      Premium card on Account) also pass on the stock build in the logged-out emulator
      session, where those surfaces were not rendered. The automatic Analytics manifest
      flag and log checks do fail on stock. Add a stronger stock-failing UI check if a
      reachable surface is found. (Claude review on PR #265, Minor)
