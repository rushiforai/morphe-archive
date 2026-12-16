# Release versioning

The GitHub Release tag is the sole source of truth for the public Morphe bundle version. Tags use MAJOR.MINOR.PATCH prefixed with v.

- Automatic releases increment PATCH from the latest published GitHub Release.
- Manual versions must match MAJOR.MINOR.PATCH and cannot reuse an existing tag.
- gradle.properties tracks the Morphe patch framework version, not the public bundle version.
- The GitHub Actions release workflow owns version selection, building, release notes, and publishing.
- Generated README and bundle metadata are proposed through a separate PR so release automation does not push directly to protected main.
