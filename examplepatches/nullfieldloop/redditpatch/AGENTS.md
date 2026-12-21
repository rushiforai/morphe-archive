# redditpatch — Agent & Engineering Rules

> **Repository:** [GitHub (`nullfieldloop/redditpatch`)](https://github.com/nullfieldloop/redditpatch)

## 1. GitHub Issue & Branch Workflow
1. **Pre-Work Report**: Before writing code for any GitHub issue, post a concise plan/assessment report comment on the issue outlining the scope, affected files, and verification approach.
2. **Pre-Push Report**: Before pushing a branch or opening a pull request, post an implementation & verification report comment on every addressed issue.
3. **Branching**: Always work on dedicated feature/fix branches (`git checkout -b <branch> main`) and merge via pull requests rather than pushing unreviewed changes directly to `main`.
4. **Issue Standards**:
   - Use descriptive titles for epics and issues (avoid prefixes or labels like "Quick Wins", `P1`, `P2`, `P3`).
   - Apply area/type labels only (`epic`, `enhancement`, `bug`, `security`, `patches`, `extensions`, `testing`).

## 2. Scope, License & Security Guardrails
1. **Target**: Official Reddit Android app `2026.49.0` (builds `2649050` and `2649001`), `2026.50.0` (`2650001`) and `2026.51.0` (`2651001`), package `com.reddit.frontpage`, `minSdk 32`, compatible with Morphe Manager `v2.11.0+` and `morphe-desktop` CLI.
2. **License**: GPLv3 (`LICENSE`).
3. **Secrets & Artifacts**: Never commit APKs, `.apkm`, `.xapk`, `.mpp` bundles, keystores, or tokens.
4. **Privacy & UX Defaults**:
   - Keep **Change app name** opt-in (`default = false`) with independent `app-name` and `package-name` options for side-by-side installation.
   - Keep **Anonymous (Incognito) browsing** persistent once enabled until explicitly turned off, with a one-tap quick toggle.
   - Keep video/GIF autoplay disabled by default.

## 3. Build, Release & Tagging Discipline
- Verify changes before pushing with:
  `./gradlew :patches:buildAndroid :patches:checkStringResources :patches:generatePatchesList :patches:test --no-daemon`
- Use SemVer tags:
  - Minor bump (`v0.X.0-dev.N` / `v1.X.0-dev.N`) for new features; patch bump for bugfix-only pre-releases.
  - Promote to a stable tag only after automated and on-device verification pass.
