# Contributing

## Describe user-facing changes with a change fragment

Releases are built from change fragments: small YAML files in `.changes/unreleased`
that you commit alongside your change. Each fragment becomes one line of the release
notes, under the section its kind names.

Install [Changie](https://changie.dev/guide/installation/), then run this from the
repository root and answer the prompts:

```sh
changie new
```

Or pass everything at once:

```sh
changie new --kind fix --body '**NewX:** Load accounts when the composer account switcher opens'
```

| Kind | Release notes section |
| --- | --- |
| `breaking` | ⚠ BREAKING CHANGES |
| `feature` | ✨ New Features |
| `improvement` | 🔧 Improvements |
| `fix` | 🐛 Bug Fixes |
| `app-support` | 🚀 Updated App Support |

Start the body with the app the change affects, such as `**NewX:**`, or with the app and
the patch when the change is to one patch, such as `**Crack - Hyperthymesia:**`. Morphe
Manager reads this scope to show each app its own changes and to label them, and it
highlights names in backticks. Write the body for people using the patches. A change
users won't notice, such as a refactor or a CI fix, needs no fragment. Edit or delete a
fragment file directly if you need to.

## How releases happen

Open pull requests against `main`. Merging one doesn't release anything: its fragments
stay pending in `.changes/unreleased` (CI checks that they are valid) and pile up with
others. A maintainer releases by running the Release workflow on `main` from the
Actions tab. That run adds every pending fragment to `CHANGELOG.md` as one version,
deletes them, and publishes the release. With no fragments pending, it releases nothing.

Versions follow [CalVer](https://calver.org/) as `YYYY.MM.MICRO` in UTC: the year, the
month without a leading zero, and a counter that starts at 0 each month, such as
`v2026.12.0`, `v2026.12.1`, then `v2027.1.0`. The pending release notes appear in the
log of every Release workflow run. To preview them locally, run
`changie batch v2026.12.0 --dry-run` with any version.
