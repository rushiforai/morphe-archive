# Patch catalogue auto-update

`docs/assets/site.js` fetches the root `patches-list.json` from the `main` branch on every page load, bypassing browser caching. It checks again every five minutes and when a hidden tab becomes visible. There is no local copy and no bundled fallback: the page always reads the root manifest.

For any patch addition, deletion or metadata change, regenerate the **root** `patches-list.json` from the built `.mpp` using the command described in the repository Build workflow, then commit the patch source and manifest together. The Build workflow verifies that the manifest matches the bundle. The website derives its catalogue cards, counts, enabled/disabled states and compatibility counts from that manifest. New items are categorized from their descriptions; uncertain items are placed in **Other / new patches**.

Do not hand-edit website counts; the root manifest is authoritative.

## Releases

The Release workflow runs semantic-release on every push to `main`. Commits must use the conventional format, such as `fix: ...` or `feat: ...`, or no release is created. semantic-release then updates the version files, commits the release, and publishes the new tag and assets. A pushed tag is not needed and does not start a release.
