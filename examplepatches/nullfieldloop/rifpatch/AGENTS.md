# rifpatch — Agent & Engineering Rules

> **Repository Topology:** [GitHub (`nullfieldloop/rifpatch`)](https://github.com/nullfieldloop/rifpatch) is the primary repository. [GitLab (`nullfieldloop/rifpatch`)](https://gitlab.com/nullfieldloop/rifpatch) is an automated mirror. All issues, pull requests, and primary development happen on **GitHub only**.

## 1. GitHub Issue & Branch Workflow
1. **Pre-Work Report**: Before writing code for any GitHub issue, post a concise plan/assessment report comment on the issue outlining the scope, affected files, and verification approach.
2. **Pre-Push Report**: Before pushing a branch or opening a pull request, post an implementation & verification report comment on every addressed issue.
3. **Branching**: Always work on dedicated feature/fix branches (`git checkout -b <branch> main`) and merge via pull requests rather than pushing unreviewed changes directly to `main`.
4. **Issue Standards**:
   - Use descriptive titles for epics and issues (avoid prefixes or labels like "Quick Wins", `P1`, `P2`, `P3`).
   - Apply area/type labels only (`epic`, `enhancement`, `bug`, `security`, `patches`, `extensions`, `testing`).

## 2. Scope, License & Security Guardrails
1. **Target**: RIF is fun `5.6.22` free app only (`com.andrewshu.android.reddit`, `versionCode 4622`; Golden Platinum support lives in a separate private repository) compatible with Morphe Manager `v2.10.2+` and `morphe-desktop` CLI.
2. **License & Attribution**: Keep GPLv3 (`LICENSE`) and `NOTICE` (including the user-facing Patcheddit attribution notice). Do not use "Patcheddit" as the project name.
3. **Secrets & Artifacts**: Never commit APKs, `.mpp` bundles, keystores, tokens, or internal scratch/plan files.
4. **Privacy & UX Defaults**:
   - Keep **Anonymous browsing** strictly userless (never send the user's Reddit account or cookies while enabled).
   - Keep **Change app name** opt-in (default off) with independent `app-name` and `package-name` options.
   - Keep non-toggleable read-only patches without options silent (hidden from Morphe Settings).
   - Keep **Inline media** defaults as `autoplay=false` and `keep_urls=false`.

## 3. Build, Release & Tagging Discipline
- Verify changes before pushing with:
  `./gradlew :patches:buildAndroid :patches:checkStringResources :patches:generatePatchesList :patches:test --no-daemon`
- Use SemVer tags:
  - Minor bump (`v1.X.0-dev.N`) for new features; patch bump (`v1.X.Y-dev.N`) for bugfix-only pre-releases.
  - Promote to a stable tag (`v1.X.0`) and publish `patches-1.X.0.mpp` + `patches-list.json` on GitHub Releases (via `.github/workflows/release.yml`) only after verification passes; the same workflow then uploads both files to the GitLab package registry and creates a matching GitLab Release.
