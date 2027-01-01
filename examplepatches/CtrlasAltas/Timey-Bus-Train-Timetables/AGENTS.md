# Aevryn Timey Patches — maintenance instructions

Start with README.md, PATCHES.md, CHANGELOG.md, verification.json and release/approved.json, then inspect current patch bundle metadata and build scripts. Verify the supported Timey package/version and approved MPP artifact before a change. The project is independent; do not distribute original or modified APKs, signing keys, proprietary application assets without permission, or third-party patch code. Retain the documented third-party compatibility caveat and original authorization boundaries.

- Patch and extension changes: inspect patches/, extensions/, runtime/ and map-assets/ as applicable. Maintain original transit behavior and fallback states.
- Build: use the Java/Python requirements and scripts/build.py in README. Existing build workflow validates candidates; release workflow checks approved artifact/source/catalog identity before release. Do not overwrite an existing version or publish a different candidate under an approved release.
- Test: build/rebuild on the exact supported input, run existing map/marker and catalog checks; distinguish automated results from physical-device observations.
- Metadata/docs: preserve the generated patch catalog and update using documented generator. Update README, PATCHES and CHANGELOG only through the correct source/generator when required.
- Report known limitations, preserve licensing and notices, and request approval before a release.
