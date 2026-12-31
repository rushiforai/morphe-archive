# Agent notes

- This is a bundle of its own, independent of Piko's releases, not a fork of Piko. Put new patches here, with one folder per app (see Layout in the README).
- The X patches are for the new X app ("NewX"), not the old 12.19 line, and people use them together with Piko. Always test with Piko's bundle applied too.
- Settings belong inside the app, in `RvzoSettingsActivity`. Do not turn them into options that are chosen while patching.
- The way into the settings is the row in the sidebar. Its hooks must pass Piko's strict checks of the drawer: in X's drawer method, add no extra row calls and do not read the icon, title or click registers.
- The build needs a GitHub token with `read:packages`, because Morphe's packages are on GitHub Packages.
- Releases are made by hand with `gh release create`. There is no release workflow in the repository.
