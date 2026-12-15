# First stable release and public launch

Current private stable release: v0.2.0 (2026-12-14). [Release CI](https://github.com/prat89/Yi-Home-Patches/actions/runs/49244865816) verified the MPP signature and ZIP integrity, uploaded the bundle and SHA-256 checksum, and synchronized main to dev. Generated catalog: 14 patches. Public launch has not been approved. Import, patching and remote updates must still be verified on a device; CI success does not substitute for these tests.

## Selected launch scope

Owner selected option A: retain all 14 existing patches, including Video quality selection and Default video quality. This records the desired feature scope, not a legal determination or authorization to make the repository public.

Pre-publication review on 2026-12-14: inspected the available textual diffs of 35 listed historical commits and retrieved the historical package-lock.json where a diff was unavailable. No matches for the tested common private-key/token patterns or selected sensitive file extensions. Eight listed branches were checked for divergence. This is a limited pattern scan, not a comprehensive review of all Git objects, binary assets, release attachments, metadata or rights.

## Review before changing visibility

- Confirm the rights to distribute all source code and graphics, and preserve upstream license notices. Review the applicable YI Home terms.
- Specifically review Video quality selection and Default video quality. The former changes the result of a stock isBindToIpcPlan check for direct live connections; the latter depends on it. A direct connection and an opt-in default do not establish entitlement. Confirm the behavior is authorized before distributing it. If unresolved, keep the repository private and agree on a compliant release scope.
- Review all branches, tags, releases, assets and history, not just main: changing repository visibility can expose earlier development code and releases too. Do not treat removal from a later release as removal from history.
- Complete the device tests in RELEASE_TEST_CHECKLIST.md, including an actual remote update, and record results. Do not claim untested compatibility.
- Confirm the encrypted signing-key backup can be restored. Never include the private key, tokens, device identifiers or camera footage in public material.

## Stable release procedure (initial private build completed; public launch pending)

1. Review the dev-to-main changes and merge without squashing, preserving semantic-release tag ancestry.
2. On main, run the Release workflow manually with publish_stable unchecked. Verify the proposed version and notes.
3. Only after approval, rerun the workflow on main with publish_stable checked. Verify the signed asset, patch catalog, metadata and checksum. A successful workflow attempts a non-forced fast-forward of dev to main; resolve divergence manually if required.
4. Keep the repository private until the release and publication review are complete. Then the owner can change visibility, configure Social Preview and check the public Add to Morphe link without credentials.
5. Publish the announcement only after the installation link works.

## Screenshots for launch

Use sanitized screenshots from the tested build: Morphe patch selection and categories; YI Home light and dark settings; single-camera playback controls / PiP / zoom using non-private test content. Include only verified features. Avoid account identifiers, QR codes, serial numbers, locations, camera images of people and home interiors.

Development releases continue to be generated automatically from eligible conventional commits on dev. Documentation and CI maintenance alone should not cause a new patch release.
