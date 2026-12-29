# Pillo 0.6.31

Original: `../OriginalApps/Pillo-Pill-Reminder-Alarm_0.6.31.xapk`, package `xyz.rtrvr.pillo`,
version code 495, SHA-256 `15f1d16c243e5ec9687da169774c14faea8e180a8c1b5effef4618414ac06274`.
Evidence: `../Skills/inspection-evidence/.inspect-pillo-631`.

Hybrid notifications, local backup/restore, JSON weight import and export, weight summaries and
weight in Progress support 0.6.31, retaining 0.6.30 and 0.6.27. **Premium and ad-free**
also supports all three releases. Its setter check uses the translated coroutine scope
(`Lfw/f0;` in 0.6.31). All seven features also have [experimental variants](PilloAnyVersion.md).

## Changes from 0.6.30

`Pillo627.t(...)` still translates the 0.6.27 descriptors. The 0.6.31 table is the
[0.6.30 table](Pillo630.md) plus these:

| 0.6.27 | 0.6.31 | Role |
| --- | --- | --- |
| `g3/m3`, `g3/n3` | `e3/k3`, `e3/l3` | Compose state, CompositionLocal |
| `mw/o2`, `mw/q2`, `mw/w1` | `iw/n2`, `iw/p2`, `iw/v1` | flows |
| `e2/i1`, `g2/c0`, `g2/u`, `y1/b1` | `c2/m1`, `e2/e0`, `e2/v`, `w1/g1` | LazyColumn parameters |
| `z0/l;->c` | `i4/c;->a` | LazyColumn |
| `jv/e;->s1` | `fv/f;->C1` | `takeLast(int, List)` |
| `kotlin/comparisons/ComparisonsKt;->t` | `jx/a;->q` | `collectAsStateWithLifecycle` |

- `AlarmAuditScheduler` moved from `domain.audit` to `data.audit`.
- `FlowExtensionsKt.firstOnIO` was removed. Weight import and export call the two library
  functions it wrapped: `iw.z.y` (flowOn, with `nw.d.c`) and `iw.z.t` (first).
- 0.6.30 and 0.6.31 share the composer name `e3.v`, so the summaries runtime tells them apart by
  the type of `AndroidCompositionLocals_androidKt.b` (`e3.k3` or `e3.l3`). Anything else fails closed.

## Database: schema 62

Room identity `153509f25ddc7be00c7760bb4715c40e`. Restore on 0.6.31 accepts backups made on 0.6.31,
0.6.30, 0.6.27 and 0.6.20; older ones are upgraded on the staged copy with the native migrations.

## Verification

`verifyPillo631Bundle` checks all seven patches individually and together. The seven patches
also apply together to the original XAPK with Morphe Desktop 2.8.0. Not device-tested yet,
including a real 60 -> 62 restore.
