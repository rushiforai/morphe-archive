# PDB architecture upgrade — Hush / official Morphe / MicroG / Gboard review

Date: 2026-12-08  
Scope: existing patch/runtime/build architecture. This is not another app-feature inventory.
Bing/Copilot, ChatOn, Pixel Studio, DeepSeek, Kimi, Grok, MiniMax and Pdb app-specific
implementation are excluded because another agent owns them; shared infrastructure is in scope.

## Decision

**Keep PDB's bundle and current shared toolchain (patcher 2.9.0 / Manager floor 2.11.0 as of the 2026-12-19 audit). Do not import a Hush repository wholesale.**
HushGram and Hushfacebook are large, app-specific convergent forks, not a smaller or inherently
more stable patcher. Their value is a set of mechanisms that solve real PDB weaknesses:
control-flow-safe injection, disciplined hook composition, runtime-state separation, and
fixture/build verification. Official YouTube Morphe contributes typed settings and dependency
composition; Gemini/NL contribute versioned MicroG integration; Gboard contributes selective
feature-flag overrides.

The first implementation slice should be **safe injection + tests**, not another app patch.

---

## Current findings, ordered by severity

### MUST 1 — Register allocation is not safe for every method it accepts

**PDB:** `patches/src/main/kotlin/app/template/patches/shared/FreeRegisterProvider.kt:345-464,580-588`

The provider performs a forward search rather than whole-CFG backward liveness:

- `writeRegister` records only `registerA`. A wide destination also owns `registerA + 1`, so a
  wide value's upper half can be treated as free.
- Exception-handler edges are absent. A register reported dead on the normal path may be read by
  a catch handler, including when the newly injected call itself throws.
- Switches become leaves (`413-417`), producing incomplete analysis rather than a guaranteed
  fail-closed answer.
- The recursion memo is indexed only by instruction (`365-372`) even though the answer depends on
  the incoming excluded-register set. Loop/cross-branch reuse can therefore reuse a result computed
  for a different path state.
- `getBranchTargetInstructionIndex` rejects index zero (`507`), although a method may begin with a
  branch.

These are patch-time correctness issues: they can produce ART verification failures or change
application state, not merely make injection inconvenient.

**Reference:** Hushfacebook `app/morphe/util/RegisterLiveness.kt:35-55,77-210` computes backward
liveness over the complete CFG, follows both switch forms and exception handlers, and counts wide
register pairs conservatively. HushGram `ReturnHooks.kt:22-64` additionally handles returns inside
try ranges and synchronized catch-all paths.

**Required change:** add a shared `ControlFlow` + `RegisterLiveness` implementation and make all new
injections allocate from `liveInto(insertionIndex)`. Keep the old provider temporarily for simple
call sites, but prohibit it for new multi-branch/try/switch injections. Fail closed on malformed
CFGs; never guess.

### MUST 2 — Low-level body rewriting has silent and fragile failure modes

**PDB:** `patches/src/main/kotlin/app/template/patches/shared/MethodExtensions.kt:32-41,81-91`

- `clearBody()` and `ensureRegisters()` return silently when `implementation == null`. A bad match
  against an abstract/native method can therefore be reported as a successful patch.
- `clearBody()` removes instructions through reflective access to a dexlib private field.
- `ensureRegisters()` picks the first `int` field in `MutableMethodImplementation`. That is a layout
  assumption, not an API contract; another int field can be selected after a dexlib change.
- The KDoc at `17-22` says register count cannot be grown, while `ensureRegisters` below does grow
  it. The contradiction makes unsafe usage more likely.

**Required change:** require a non-null implementation, validate the exact field by name and type,
and fail with the patch/class/method identity. Prefer a supported patcher/dexlib register-growth API
when available; isolate the reflective fallback in one tested compatibility adapter. Add return-type
and suspend/continuation-shape validation before body replacement.

### MUST 3 — Universal MicroG can “succeed” without the identity login needs

**PDB:**

- `patches/.../shared/gms/GmsCoreSupportPatch.kt:397-449`
- `extensions/.../extension/GmsCoreSupportPatch.java:23-26`
- `patches/.../shared/gms/GmsCoreSupportPatch.kt:307-323`

`autoSha1` may be null, and the patch then omits `SPOOFED_PACKAGE_SIGNATURE` while continuing. A
build can consequently say GmsCore support was applied but be unable to authenticate. The runtime
KDoc also says SHA-256 while the implementation correctly uses MicroG's 40-character SHA-1.

The universal patch offers itself for any app but only supports classic Google Sign-In, with the
Android 14+ Credential Manager limitation confined to description text. There is no capability
check, per-package auth recipe, or post-apply status proving the required identity was installed.

**Required change:** make original package + correct original certificate a required identity for
recipes that need spoofing. Fail before producing a misleading success result. Correct the SHA-1
documentation. Separate `CLASSIC_GOOGLE_SIGN_IN`, `CREDENTIAL_MANAGER`, `FIRST_PARTY_GOOGLE`, and
`UNSUPPORTED`; do not advertise one universal sign-in patch for all four.

### SHOULD 4 — MicroG needs versioned recipes and a real consent lifecycle

**PDB:** `shared/gms/GmsCoreSupportPatch.kt:348-358` optionally auto-detects an Activity;
`extension/GmsCoreSupportPatch.java:56-127` performs a one-shot check and posts a dialog after a
fixed 1200 ms delay.

Auto-detection is not proof that an Activity is the correct auth/startup seam. A timer is not an
Activity lifecycle contract. A failed first check also sets `gmsCoreChecked` before the attempt, so
it cannot retry.

**References:**

- Official Morphe `shared/misc/gms/GmsCoreSupportPatch.kt:67-105,181-229` composes clone/resource/
  extension patches and transforms package, permissions, actions, authorities and GNP identity as
  one operation.
- `ryuya0124/gemini-microg-patches` uses `VersionHookRegistry.kt`, explicit process/name handling,
  runtime permission support, and per-version GMS hooks.
- `johninnld/nl-morphe-patches` (GitLab project 88427867) separates classic sign-in from modern
  Credential Manager consent and tests deferred consent delivery/chooser lifecycle.

**Required change:** introduce `GmsRecipe(packageName, version, authApi, mainActivity, hooks,
requiredIdentity)`. Keep the universal low-level patch only as an advanced option. Inject UI through
an Activity lifecycle callback once attached/resumed, not `postDelayed`.

### SHOULD 5 — Runtime settings do not distinguish installed, saved and effective state

**PDB:** `extensions/.../pdb/PdbSettings.java:19-68,101-133`;
`extensions/.../pdb/PdbStartup.java:33-44,46-103`

PdbStartup applies extension values into the host preference file once. There is no common model
for:

1. patch installed in this build;
2. saved user preference;
3. effective value after global pause/safe mode;
4. static DEX/manifest residue that pause cannot reverse.

`GLOBAL_PAUSE` avoids new writes, but static changes and values written on earlier launches remain.
That is acceptable only if the UI reports it honestly; the shared architecture currently has no
such status contract.

**References:** Hush extensions query `Utils.settingsReady()` and separate saved values from pause/
effective behavior. Official YouTube `Settings.java` uses typed `BooleanSetting`, `EnumSetting`,
`IntegerSetting`, etc., with availability/parent dependencies instead of independent raw keys.

**Required change:** add a host-neutral `Setting<T>` registry with key, type, default, schema,
availability and installed-patch owner. Runtime reads return `EffectiveSetting(saved, effective,
paused, installed)`, not a bare boolean. Static compatibility changes must be labelled non-pausable.

### SHOULD 6 — Startup persistence reports success before it is known

**PDB:** `PdbStartup.java:34-37,103-125`

`applied` is set before initialization. `e.apply()` is asynchronous, yet the next statement logs
`extras applied`. Any failure is swallowed by a broad `Throwable` catch, and a failed attempt is not
retried because `applied` remains true. There is no transaction rollback, schema validation, or
`settingsReady` barrier for feature hooks.

**Required change:** use a transaction that snapshots previous values, commits synchronously at the
startup chokepoint, verifies the commit result, rolls back on failure, and only then marks settings
ready. Feature hooks fail open to original behavior until ready. Backup/restore must validate the
whole typed, schema-versioned document before mutation and apply atomically.

### SHOULD 7 — Hook composition is per-patch rather than owner-based

PDB has good individual hooks, but no shared rule that exactly one internal patch owns insertion at
a host method and visible features depend on it. Independent patches can otherwise insert competing
guards, duplicate extension calls, or become order-dependent.

**Reference:** Hush's internal patches install shared hooks once; feature patches acquire them via
`dependsOn` and stamp their own presence into runtime status methods.

**Required change:** add `HookOwner(hostMethod)` with one dispatcher per host method and
`PatchPresence` stamped by every selected feature. Required owners remain atomic. Optional target
lists use explicit coverage reporting and fail only when zero required targets apply.

### SHOULD 8 — Verification cannot support this architecture yet

**PDB:** only `RaceBannerCloneTest.kt` and `StravaTargetsTest.kt` exist under `patches/src/test`;
there are no extension tests. `.github/` contains only `build.yml.example`.
`patches/build.gradle.kts:69-82` generates the patch list but performs no independent artifact
verification.

**References:**

- HushGram `BundleVerifier.kt:18-69` independently checks DEX payloads, manifest version/build
  identity, SHA-256 and bundle-vs-catalogue equality without rebuilding anything.
- HushGram `PatchContexts.kt`, `ExtensionDex.kt` and fixture tests inspect actual built output.
- Official Morphe relies on patch dependencies and repeatable real-target application rather than
  trusting source-level fingerprints alone.

**Required change:** add four layers: synthetic DEX unit tests, built-extension DEX inspection,
real-fixture CLI application + output inspection, and independent final-bundle verification.
Final MPP delivery must run `buildAndroid` after all JAR-producing test/check tasks and verify
`classes.dex`, extensions and patch catalogue before push.

### CONSIDER 9 — Feature flags need isolated overrides and an AUTO mode

**References:**

- Gboard `GboardFeatureFlagsPatch.kt:29-75,150-184` exposes selective build options and restores the
  original shared constant immediately after each factory call, avoiding sibling-flag pollution.
- Official `FeatureFlagsManagerPreference.java:66-107` models AUTO/BLOCKED/FORCED and adds logged
  values, import/export and bisect.

**Required change:** use `AUTO / ON / OFF`; AUTO and unknown/unavailable flags call the original
reader. A targeted override must not alter subsequent flags sharing a register. Add the manager UI
only after the underlying typed settings/backup model exists.

---

## Target architecture

```text
patches/shared/
  controlflow/       ControlFlow, RegisterLiveness, InsertionPlan, ReturnHooks
  targets/           TargetRecipe, semantic fingerprints, coverage results
  hooks/             HookOwner + one dispatcher per host method
  gms/               GmsRecipe, auth capability, identity, version registry
extensions/shared/
  settings/          Setting<T>, schema, availability, transaction, backup
  runtime/           SettingsReady, pause, safe mode, installed/effective status
  flags/             AUTO/ON/OFF reader, observed values, import/export/bisect
  ui/                shared section model only; host-native rendering remains per app
verification/
  synthetic DEX tests -> extension DEX -> fixture application -> BundleVerifier
```

### What not to copy

- Do not copy Hush's large app-specific feature sets or duplicate settings/name/status mappings.
- Do not introduce a second custom reference index before measuring; use patcher-native indexes.
- Do not add a network update checker merely because Hush has one.
- Do not upgrade patcher independently without a suite/fixture/CLI validation run. On 2026-12-12
  the shared toolchain was upgraded deliberately to `software.morphe.patches 2.3.0` and patcher
  2.9.0 after all tests, the WLD fixture, and the current Desktop CLI passed. Manager 2.11.0 is
  the matching current floor.
- Patcher 2.9 MPPs carry JVM classes under `META-INF/morphe/patch-classes`, not `classes.dex`;
  Desktop dexes them at apply time. Verification must accept this payload.
- Do not force one visual theme across host apps; share behavior and information architecture only.

## Implementation order

### Phase 0 — Safety foundation (shared only)

1. Port the narrow `ControlFlow`/`RegisterLiveness` subset with GPL/license notices.
2. Add RED tests for wide pairs, loops, backward branches, both switch types, catch handlers,
   parameter registers, `invoke-*/range`, index-zero branches and malformed targets.
3. Harden `MethodExtensions` failure behavior and add suspend/return-shape tests.
4. Migrate one non-production-critical hook as the reference implementation, then inspect its DEX.

**Checkpoint:** shared `RegisterLiveness`/`ControlFlow` and `MethodExtensions` hardening are
implemented with focused tests covering branches, loops, packed/sparse switches, exception
handlers, throwing writes, wide pairs and bodyless methods. Full `:patches:test :patches:check`
passes. A final `buildAndroid` run after those tests produced a DEX-bearing MPP; that bundle
applied all three We Love Deals patches with `--validate`, passed APK signature verification,
and preserved the three expected native instructions. No app-specific migration has been done.

### Phase 1 — Reproducible verification

1. Add `PatchContexts`/`ExtensionDex` test helpers and real fixture hashing.
2. Add independent `BundleVerifier` and a clean-worktree rebuild comparison.
3. Apply representative patches through the actual CLI and inspect DEX/manifest/output catalogue.
4. Keep fixtures content-bound; a source edit must not silently reuse an old output.

**Checkpoint:** `util.BundleVerifier` now independently validates non-empty DEX payloads,
extension DEX, manifest version, SHA-256 and bundle/catalogue equality. PDB's legitimate
cross-app duplicate patch names are compared as a multiset rather than rejected. The new
`ExtensionDex` test inspects the built GmsCore runtime class rather than only its Java source.
`scripts/verify-bundle.sh` runs tests before `buildAndroid`, then verifies the final artifact.
The verifier caught and helped correct a stale catalogue missing the two Extract-native-libraries
patches, and reproduced/rejected the JVM-only artifact left by `generatePatchesList` until
`buildAndroid` was rerun. Final result: 87 patches verified with matching DEX/catalogue/SHA-256.

Device-application follow-up: `BundleVerifier` had to move out of the shipped patch JAR into
the test source set — Morphe's patch loader saw its Gson import and failed with
`NoClassDefFoundError: com/google/gson/JsonObject`. After moving/deleting main sources, an
incremental `buildAndroid` also left a stale MPP without `classes.dex`; a clean rebuild was
required. Both are now part of the delivery rule.

### Phase 2 — Runtime model

1. Implement typed settings, schema migration, synchronous transaction + rollback, ready barrier.
2. Implement installed/saved/effective state and pause/safe-mode status.
3. Add strict backup/restore tests: wrong types, duplicate keys, trailing content, unsupported
   schemas, partial write failure and reset of external recovery state.

**Checkpoint:** host-neutral `Setting`, `EffectiveSetting`, `SettingsStore`, `RuntimeSettings`,
`SettingsBackup`, `StartupRecovery` and the synchronous `SharedPreferencesSettingsStore` are
implemented in the shared extension. Hooks resolve stock values while settings are not ready,
paused or uninstalled. `apply` validates the whole document before persistence, commits
synchronously, and rolls back partial writes. Backup/restore rejects duplicate keys, wrong types,
unknown keys, unsupported schema versions and trailing content; reset clears saved values and
pause state. Recovery persists unfinished startups and enters safe mode on the third attempt.
`:extensions:extension:testDebugUnitTest` and `:extensions:extension:check` pass; a final
`buildAndroid` MPP containing the extension DEX verified cleanly (87 patches).

### Phase 3 — Composition and feature flags

1. Add `HookOwner` and `PatchPresence`; migrate one existing multi-feature host.
2. Add AUTO/ON/OFF reader with original fallback and isolated Gboard-style writes.
3. Add diagnostics and the feature-flag manager only after persistence and recovery are reliable.

### Phase 4 — MicroG recipes

1. Split identity/auth capabilities and require the correct SHA-1 certificate where needed.
2. Add per-package/version recipes and lifecycle-safe UI.
3. Test classic sign-in and Credential Manager independently on device. A successful patch build is
   not sign-in verification.

## Extra patch classes this unlocks safely

- Runtime reversible upsell/privacy controls instead of permanently neutering every DEX path.
- Return-value filters across every return, including try/catch and synchronized methods.
- Per-app AUTO/ON/OFF experiment controls with recovery instead of risky static flag flips.
- Versioned classic and Credential Manager sign-in integrations with honest capability reporting.
- Safe-mode recovery and meaningful diagnostics for existing advanced patches.

## Bottom line

PDB does not need to become Hush. It needs Hush's **proof discipline** at the few points where PDB
currently trusts forward scanning, raw key/value state, universal recipes and source-only success.
Official YouTube and Gboard show that the resulting system can still be modular and small: typed
settings, dependency-owned hooks, isolated flag overrides and independently verified artifacts.
Implement Phase 0 before expanding any more app patches.
