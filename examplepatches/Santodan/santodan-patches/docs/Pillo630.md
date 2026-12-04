# Pillo 0.6.30

All seven Pillo patches support `xyz.rtrvr.pillo` **0.6.30**, version code **483**,
in addition to 0.6.27: hybrid notifications, local backup/restore, JSON weight import,
JSON weight export, weight summaries, weight in Progress, and premium/ad-free state.
Older app versions are not extended.

Original input: `E:/Morphe/OriginalApps/Pillo-Pill-Reminder-Alarm_0.6.30_apkcube.apks`
(APKCube export; 31 splits). Its base manifest confirms the package/version above.
Inspection inputs (base, eight root DEX files, `arm64_v8a`/`en`/`xxxhdpi` splits) are in
`E:/Morphe/Skills/inspection-evidence/.inspect-pillo-630/`. This bundle has no `xxhdpi`
split; keep the splits that match the target device when repackaging.

## What changed from 0.6.27

Every app-named hook (classes, lambdas, Compose functions, Room classes) keeps its
0.6.27 name and signature, with one exception: the Progress content lambda is now
`ProgressScreen$lambda$6`. A `ProgressPeriodPromoBanner` was inserted before it, and the
body is unchanged (16 registers, 75 code units, the single LazyColumn call).

R8 renamed the obfuscated library classes the contracts use. The 0.6.27 descriptors stay in
the code and are translated by `Pillo627.t(...)` when the selected input is 0.6.30:

| 0.6.27 | 0.6.30 | Role |
| --- | --- | --- |
| `g3/q`, `g3/v` | `e3/q`, `e3/v` | Composer / ComposerImpl |
| `g3/n1`, `g3/m3`, `g3/l1`, `g3/u1` | `e3/m1`, `e3/j3`, `e3/k1`, `e3/t1` | Compose state |
| `g3/n3`, `g3/i2` | `e3/k3`, `e3/h2` | CompositionLocal |
| `g3/q0`, `g3/n0` | `e3/p0`, `e3/m0` | DisposableEffect / result |
| `s3/s`, `s3/d`, `s3/p` | `q3/s`, `q3/d`, `q3/p` | Modifier, Alignment, Modifier.Companion |
| `jw/q1`, `jw/f0`, `jw/h0`, `jw/j0`, `jw/j2` | `fw/p1`, `fw/f0`, `fw/h0`, `fw/j0`, `fw/i2` | coroutines |
| `mw/l`, `mw/o2`, `mw/q2`, `mw/w1` | `iw/m`, `iw/p2`, `iw/r2`, `iw/x1` | flows |
| `lb/f`, `lb/a` | `jb/f`, `jb/a` | SupportSQLite open helper / database |
| `e2/i1`, `e2/k`, `g2/c0`, `g2/u`, `a2/h2`, `y1/b1` | `c2/n1`, `c2/m`, `e2/f0`, `e2/u`, `y1/o1`, `w1/e1` | LazyColumn parameters |
| `z0/l;->c` | `k0/h;->b` | LazyColumn |
| `jv/e;->s1` | `fv/g;->G1` | `takeLast(int, List)` |
| `kotlin/comparisons/ComparisonsKt;->t` | `l8/d;->v` | `collectAsStateWithLifecycle` |

The mapping was derived with `Skills/morphe-inspect-app/scripts/DexMap.java`. It aligns
identically named classes and instruction-identical methods between the two original
DEX sets. Every translated descriptor was then confirmed to exist in 0.6.30. The
`collectAsState` bodies are instruction-identical apart from the renames, and
`e3/t1` implements `e3/k1` just as `g3/u1` implemented `g3/l1`.

### Patch selection

Each patch execution calls `Pillo627.supports(context)`. It records the input version
(`Pillo627.select`), so 0.6.20/0.6.19 executions translate nothing. Validators,
`method`, `require`, `requireField`, `redirect`, `PilloWeightImportPatch.requireMethod`
and the premium matcher translate through the selected version. Verifiers select a
release with `Pillo627.use(version)`.

### Runtime names

- **Summaries/Progress** (`PilloWeightSummary627`): the injected composer is always the
  native ComposerImpl. Its class name (`g3.v` or `e3.v`) selects the release. `owner`
  and `member` map the six renamed owners and the two renamed members. An unknown
  runtime fails closed. The Progress observer receives the release's
  DisposableEffectResult interface name.
- **Local backup** reads the installed `versionName` and supports only 0.6.27 and 0.6.30.
  The SQLite open-helper and database interfaces come from the native
  `RoomDatabase.getOpenHelper()` signature, not from hard-coded R8 names.
- **Weight import/export** use only names that are unchanged in 0.6.30 (`s.a`,
  `ButtonsKt`, `ButtonProps$2/$3`, `SpacedColumnKt`, `kotlin.*` singletons).

## Database: schema 53 -> 60

0.6.30 uses Room identity `402ac8fb48b652baa358133379b9940e`, SQLite version **60**, and
native migrations `Migration53To54` through `Migration59To60`. The database
(`pillo.db`) and preferences (`pillo_preferences`) names are unchanged.

- Backups made on 0.6.30 are tagged `0.6.30` and must match the 0.6.30 identity.
- Restore on 0.6.30 accepts archives tagged **0.6.30**, **0.6.27** (schema 53) and
  **0.6.20** (schema 51). Older sources are validated against their own version/identity
  and upgraded on the staged copy with the installed app's native `getMIGRATION_n_n+1`
  chain up to 60. Room's generated schema validation then runs (no destructive fallback,
  no live singleton), and the identity is checked again before confirmation.
- On 0.6.27 the behavior is unchanged: sources 0.6.27/0.6.20, target schema 53.
  `PilloRestoreMigration627.prepare(Context, File, String)` keeps targeting 0.6.27 for
  the existing device fixture. Production calls the four-argument overload with the
  installed version.
- `Pillo627.validateBackup` requires every 0.6.30 migration getter and `migrate` method
  from 51 to 60, plus the new identity string.

## Verification

```powershell
.\build-local.ps1 :patches:buildAndroid :patches:verifyPillo630Bundle :patches:verifyPillo627Bundle :patches:verifyPillo627Runtime
```

`verifyPillo630Bundle` runs the shared bundle verifier (`VerifyPillo627Bundle.kt`) with
`0.6.30` against `.inspect-pillo-630/base.apk`. It covers native contracts,
missing/ambiguous/already-patched rejection, the premium callback branch simulation,
every single selection and all seven together (the export patch is now included), full
DEX reload, and an unsigned rebuilt base at
`patches/build/verification/pillo-630/combined/pillo-0.6.30-base-unsigned.apk`.
`verifyPillo627Runtime` also checks the composer-based name selection and unknown-runtime
rejection.

Not yet done: device installation, UI checks of each feature on 0.6.30, and a real
53 -> 60 staged migration of a user backup on Android (the native migrations were
validated only statically here). `PilloRestoreDeviceCheck` still drives the 0.6.27 entry
point.
