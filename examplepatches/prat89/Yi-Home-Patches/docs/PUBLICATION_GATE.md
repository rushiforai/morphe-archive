# Stable release and publication gate

The public v0.2.0 release was published on 2026-12-14. The maintainer confirmed public Morphe source import. The public v0.2.1 release followed on 2026-12-24. The v0.2.2 candidate uses the exact Kotlin source of maintainer-tested dev.10 (16 patches); the maintainer approved stable promotion on 2026-12-25. This is not proof of a successful signed v0.2.2 build or an actual remote update.

## Historical launch scope and continued review

For v0.2.0 the owner selected option A: retain all 14 existing patches, including Video quality selection and Default video quality. This records the desired feature scope, not a legal determination or authorization to make the repository public.

Pre-publication review on 2026-12-14: inspected the available textual diffs of 35 listed historical commits and retrieved the historical package-lock.json where a diff was unavailable. No matches for the tested common private-key/token patterns or selected sensitive file extensions. Eight listed branches were checked for divergence. This is a limited pattern scan, not a comprehensive review of all Git objects, binary assets, release attachments, metadata or rights.

## Review for public distribution

- Confirm the rights to distribute all source code and graphics, and preserve upstream license notices. Review the applicable YI Home terms.
- Specifically review Video quality selection and Default video quality. The former changes the result of a stock isBindToIpcPlan check for direct live connections; the latter depends on it. A direct connection and an opt-in default do not establish entitlement. Confirm the behavior is authorized before distributing it. If unresolved, pause distribution of the affected functionality and agree on a compliant release scope.
- Review all branches, tags, releases, assets and history, not just main: changing repository visibility can expose earlier development code and releases too. Do not treat removal from a later release as removal from history.
- Complete the device tests in RELEASE_TEST_CHECKLIST.md, including an actual remote update, and record results. Do not claim untested compatibility.
- Confirm the encrypted signing-key backup can be restored. Never include the private key, tokens, device identifiers or camera footage in public material.

## Stable release procedure

1. Prepare and review a branch/PR against current main. Preserve existing release history, assets, workflow, signing public key and generated metadata. A conventional fix or bump commit should yield v0.2.2 from 0.2.1; verify the dry-run outcome.
2. On main, run the Release workflow with publish_stable unchecked. Verify the proposed version and notes.
3. Only after approval, rerun the workflow on main with publish_stable checked. Verify the signed MPP, checksum, generated catalog and metadata. The existing workflow attempts a non-forced fast-forward of dev to main; resolve divergence manually if required.
4. Finalize the GitHub Release description using [the detailed v0.2.2 notes](RELEASE_NOTES_0.2.2.md). Verify remote import/update with pre-release patches disabled and the expected signing key.
5. Keep historical screenshots clearly labeled until refreshed with sanitized images. Publish announcements only after the stable installation link and bundle are verified.

Development releases continue to be generated automatically from eligible conventional commits on dev.

