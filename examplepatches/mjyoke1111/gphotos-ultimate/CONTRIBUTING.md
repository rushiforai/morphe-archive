# Contributing to gphotos-ultimate

gphotos-ultimate is a Morphe-compatible patch bundle for Google Photos. It is a
GPL-3.0 derivative of Morphe Google Photos (MGP) and, further upstream,
De-Vanced — see [ATTRIBUTION.md](ATTRIBUTION.md).

Two rules shape everything here:

1. **Stock-first.** After patching, Google Photos must behave exactly like stock.
   The only default-on behaviour is the invisible plumbing that makes unlimited
   backup work (spoof engine + GmsCore layer). Every other capability ships
   **default OFF** and is toggled live in Morphe Settings.
2. **No surprises in a release.** `main` always builds, always releases, and is
   always safe for Morphe Manager to point at.

---

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 21 (17 floor) | AGP 8.2.2 + Gradle 9.8.1. CI pins 21. |
| Gradle | — | Use `./gradlew`. Never install or invoke a system Gradle. |
| Node.js | LTS | Only needed for `semantic-release` tooling (`npm ci`). |
| Python | 3.10+ | Changelog/README/PATCHES generation scripts in `.github/scripts/`. |
| `jq` | any | Used by the release `prepareCmd`. |
| Morphe CLI + stock APK | optional | Only for `scripts/verify-bindings.sh`. |

Gradle pulls `app.morphe:morphe-patcher` from GitHub Packages. Provide
credentials via environment (preferred) or Gradle properties:

```bash
export GITHUB_ACTOR=<your-user>
export GITHUB_TOKEN=<token with read:packages>
./gradlew :patches:buildAndroid
```

---

## Repository map

```
patches/src/main/kotlin/app/morphe/patches/googlephotos/   patch definitions, by area
patches/src/main/kotlin/app/morphe/patches/shared/         shared settings/fingerprint helpers
patches/src/main/resources/app/morphe/patches/             patch-time resources
extensions/shared/library/src/main/java/app/morphe/extension/  on-device runtime code
tests/security/                                            security regression suite (193 checks, javac only)
tests/fixes/                                               timeline/SQL fix regression suite (154 + 5 checks)
tests/ultimate/                                            Ultimate engine, schedule, snapshot & contract suite (86 checks)
scripts/verify-bindings.sh                                 binding check against stock APKs
.github/scripts/                                           release-time generators
docs/specs/                                                feature specs (Backup Health, Storage Rescue, ...)
```

---

## Build and verify locally

| What | Command |
|---|---|
| Full bundle (`.mpp`) | `./gradlew :patches:buildAndroid generatePatchesList` |
| Bundle only, no metadata | `./gradlew :patches:buildAndroid` |
| Regenerate `patches-list.json` | `./gradlew generatePatchesList` |
| Security regressions | `sh tests/security/run.sh` |
| Fix regressions (timeline SQL) | `sh tests/fixes/run.sh` |
| Ultimate feature checks | `sh tests/ultimate/run.sh` |
| Binding check (needs CLI + APK) | `MORPHE_CLI=/path/to/morphe-cli ./scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk` |
| Node deps for release work | `npm ci` |
| Regenerate README/PATCHES tables | `python3 .github/scripts/generate_patches_readme.py <owner/repo> <branch>` |

Artifacts land in `patches/build/libs/patches-<version>.mpp`. Apply it to a
stock Google Photos APK with Morphe Manager before opening a PR — see the
[PR checklist](#pr-checklist).

---

## Branch model

| Branch | Purpose | Publishes |
|---|---|---|
| `main` | Stable channel. Protected, PR-only. | `latest` → `v1.0.0`, `v1.1.0`, … |
| `dev` | Integration branch for the next release. | prerelease `dev` → `v1.1.0-dev.N` |
| `feat/<slug>` | New capability or feature section. | nothing |
| `fix/<slug>` | Bug fix. | nothing |
| `chore/<slug>`, `docs/<slug>` | Tooling, CI, docs. | nothing |

Workflow: branch off `dev` → open PR against `dev` → CI green → squash/merge →
`dev` publishes a prerelease → release PR `dev` → `main` when the milestone
checklist in [docs/RELEASING.md](docs/RELEASING.md) is satisfied.

Hotfixes only: branch off `main`, PR to `main`, then merge `main` back into
`dev` so the fix is not lost in the next prerelease.

---

## Conventional commits

Commit messages drive versioning, `CHANGELOG.md`, and the release notes users
see inside Morphe Manager. The mapping below is enforced by `.releaserc`.

| Type | Use for | Bump |
|---|---|---|
| `feat` | New capability or new settings section | minor |
| `fix` | Bug fix | patch |
| `perf` | Performance or memory improvement | patch |
| `refactor` | Behaviour-preserving cleanup | patch |
| `revert` | Reverting a previous commit | patch |
| `build` | Build system, Gradle, dependencies | none (patch only with scope `needs-bump`) |
| `ci` / `test` / `docs` / `chore` | Tooling, tests, documentation, housekeeping | none |
| `bump` | Moving the supported Google Photos version anchor | minor |
| `!` or `BREAKING CHANGE:` footer | Anything that changes patch ids, settings keys, or the stock-first contract | major |

Scopes are free-form and should name the area: `feat(backup-health): add failed-upload finder`,
`fix(timeline): keep hidden folders out of the cloud query`,
`feat(storage-rescue)!: replace quality ladder with explicit re-encode settings`.

Rules:

- One logical change per commit; keep the subject ≤ 72 characters, imperative mood.
- Reference the issue/PR in the body, not the subject.
- A `feat` must ship with its settings toggle **default OFF** and documented in `docs/specs/`.
- Breaking changes to patch ids or settings keys need a migration note in the commit body —
  users' saved toggles must keep working across releases.

---

## Stock-first design rule

Before writing code, answer this: *if the user never opens Morphe Settings, what
changes?* The correct answer is "only the spoof engine and the GmsCore layer."

- New settings sections are registered **OFF** by default; no code path may depend on
  a feature being pre-enabled.
- Never reorder, rename, or rewrite an existing preference key without a migration.
- No telemetry, no phone-home, no background workers that run without an explicit opt-in.
- Feature behaviour must degrade to stock when the toggle is off — not to "half-patched".

---

## PR checklist

Paste this into the PR body and tick every line.

```markdown
- [ ] Target branch is `dev` (or `main` for a hotfix), branch name follows `type/slug`
- [ ] Commits follow conventional commits; type/scope reflect the real change
- [ ] `./gradlew :patches:buildAndroid generatePatchesList` succeeds locally
- [ ] `sh tests/security/run.sh` and `sh tests/fixes/run.sh` pass
- [ ] Patched APK smoke-tested on the minimum *and* maximum supported Photos version
- [ ] New capability is opt-in: default OFF, toggled live in Morphe Settings
- [ ] Existing preference keys and patch ids unchanged (or migration documented in body)
- [ ] `docs/specs/` updated for behaviour changes; `README.md`/`PATCHES.md` untouched (generated)
- [ ] No secrets, tokens, keystores, personal email addresses, or `.env` files added
- [ ] Third-party code is GPL-3.0 compatible and credited in `ATTRIBUTION.md`
```

Reviewers reject PRs that bundle unrelated changes, add an always-on behaviour, or
edit generated files (`patches-list.json`, `patches-bundle.json`, the README patch
table) by hand.

---

## Licence and attribution

Contributions are accepted under **GPL-3.0** with the additional GPL section 7
requirements in [LICENSE](LICENSE) / [NOTICE.md](NOTICE.md). By opening a PR you
agree your contribution is licensed the same way. New upstream dependencies or
copied code must be added to the attribution chain, with licence and source URL.
