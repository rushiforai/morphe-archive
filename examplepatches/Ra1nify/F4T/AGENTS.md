# AGENTS

This repository is a [Morphe](https://morphe.software) patch bundle. Read these first, in order:

1. `docs/dev/README.md` — documentation index (also lists the verified host versions)
2. `docs/dev/development.md` — build, toolchain, release
3. `docs/dev/morphe-patch-authoring.md` — patch authoring rules
4. `docs/dev/realos-backport-handoff.md` — current task handoff (realOS → Morphe keyboard backport)
5. `extensions/twitter/AGENTS.md` — Twitter / Harpy module rules (zero UI hooks, 3-probe ceiling, explicit stock fallback, Shrink Stock UI invariant)

## Hard rules

- Code comments and log messages: **en-US only, concise**. Chinese is fine in docs and user-facing strings.
- Every patch must be **fail-closed**: if an anchor/class/method is missing or its count differs, throw a
  `PatchException` instead of shipping a half-applied patch.
- One feature per patch, explicit `dependsOn`; optional features default to `false`. Dependency-only
  patches that must always run (the three `Alert` patches) default to `true`.
- Patches are host-version agnostic by design: locate targets by anchor strings, structural predicates
  and exact counts — never by obfuscated names, hardcoded offsets or host versions. Verified host
  versions are declared in the docs only (`docs/dev/README.md`), never pinned in code.
- Extension code (`extensions/extension`) is **Java-only**: R8 minifies it and the Kotlin standard library
  is excluded on purpose.
- The Twitter extension (`extensions/twitter`) must keep **R8 optimization OFF** (`-dontoptimize` in
  its `proguard-rules.pro`): R8 method outlining generates synthetic helper classes that the
  patcher-side dex rewrite drops, crashing the patched app at launch with `NoSuchMethodError`
  (seen twice: `La.<init>(Activity)` and `La.a(LinearLayout,IIII)`). Also avoid lambdas in
  extension code for the same patcher-rewrite reason; use anonymous classes.
- Do not push, publish, or control the test device unless the user explicitly asks for that action in the
  current request.

## Quick build

```powershell
$env:JAVA_HOME='D:\DevHub\.gradle\jdks\oracle_corporation-21-amd64-windows.2'
$env:GITHUB_ACTOR='<user>'; $env:GITHUB_TOKEN='<PAT with read:packages>'
cd F:\CODEX\F4T
.\gradlew.bat buildAndroid --console=plain --offline
# -> patches/build/libs/patches-<version>.mpp
```
