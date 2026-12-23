# Issue #4 — "Broken startup" / patch-combination crash analysis

Issue: https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/4

Reporter: @TheGrave (2026-11-28). Symptom: with a particular selection of
patches in Morphe Manager, Opera boots to a certain point; selecting
**more** patches leads to a direct crash. Two screenshots of the Morphe
Manager patch-selection screen and one of the Opera browser were attached.

This document is a **static analysis** of the reported failure. It was
produced without access to the reporter's device, `adb logcat`, or the
attached screenshots (the issue body is readable but the images are not
machine-readable here), so runtime verification is explicitly deferred —
see §5.

---

## 1. Two development tracks (the key disambiguation)

The repository contains **two distinct patch tracks**. Confusing them is the
single biggest source of misdiagnosis for this issue:

| Track | Lives in | Artifact | Patches | What Morphe Manager loads |
|---|---|---|---|---|
| **A — Morphe bundle** (current, live) | `patches/src/main/kotlin/…`, released as `patches-<version>.mpp` | v1.3.0 (latest release, 2026-11-10) | 10 Kotlin-defined patches | **This is what Issue #4 is about.** |
| **B — custom universal APK** (historical) | `sandbox-backup/v14/` + `sandbox-storage` release APKs | v14 (sha256 `0bab9fa5…329a1`, device verdict pending) | 44 smali patches (40 enabled, 4 disabled) | Not loadable by Morphe Manager; these are pre-built signed APKs. |

**Issue #4 is about Track A.** The reporter's screenshots show Morphe Manager
selecting patches from the v1.3.0 bundle and installing the resulting APK. The
historical `bo3` / PT.1 / PT.3 VerifyError (Track B, v11–v13) is a cautionary
tale about register-type-flow bugs from bytecode patches — it is **not**
present in Track A's patch set. See §3 for why it is still relevant.

---

## 2. Track A patch set — type-flow sensitivity ranking

Of the 10 patches in the v1.3.0 Morphe bundle, ranked by how much they can
perturb Dalvik register type flow (the failure class that produces
load-time `VerifyError` / immediate crash on open):

| # | Patch | Kind | Type-flow risk |
|---|---|---|---|
| 1 | **Spoof app signature** | bytecode: rewrites every `PackageManager.getPackageInfo` / `hasSigningCertificate` / `SigningInfo.*` call site from `invoke-virtual` to `invoke-static` (receiver → first param); re-parents every `Application` subclass to a merged extension; swaps `PackageInfo.CREATOR` via reflection | **Highest.** The only patch that changes invoke *kind* (virtual→static) and re-parents classes. Historically the crashiest patch in the project: v1.2.0 (broken stubs), v1.2.1 (audit gate), v1.2.2 (final-field crash), v1.2.3 (two-layer redesign). The Track-B custom-APK lineage **dropped spoof entirely** ("it was the v1.3.0 crash cause" — STATE.md / sandbox-storage release notes). Non-range call sites using registers > v15 are skipped (reported in the patch log), which can leave un-redirected reads that then see the Morphe key. |
| 2 | **Startup diagnostics** | bytecode: merges a second extension dex; injects `invoke-static` calls at `attachBaseContext` entry, `onCreate` entry, before every `return-void` in `onCreate`, and at the launcher activity's `onCreate(Bundle)` | **Medium.** Register-neutral by construction (existing registers only read, never written). v1.3.0 fixed an `onCreate(Bundle)` VerifyError (registerCount-1-paramCount). Composes with spoof (accepts the re-parented `SignatureHookApp` superclass). |
| 3 | **Ignore browser boot failures** | bytecode: rewrites exactly 2 `invoke-interface {client, reason}, <iface>-><name>(I)V` to `invoke-interface {client}, <iface>->onSuccess()V` in the MainLibraryBoot coordinator | **Low–medium.** Drops the `reason` arg (register not consumed — safe). Fails loudly if the fingerprint doesn't match exactly 2 sites (→ patch *failure*, not a runtime crash). |
| 4 | **Hide broken installation dialog** | bytecode: `returnEarly()` on the dialog builder + `returnEarly(false)` on `OperaApplication.U()Z` | **Low.** Method-body replacement; loses any side effects of the original `U()` beyond the boolean. |
| 5 | Disable analytics & tracking | bytecode: rewrites endpoint string constants to `0.0.0.0` | **None** (string content only). |
| 6 | Disable ad modules | bytecode: rewrites reflective class-name lookups to a non-existent class; try/catch fallback handles it | **None** (string content only). |
| 7 | Remove sponsored Speed Dial | bytecode: appends `WHERE 0` to SQL constants | **None** (string content only). |
| 8 | Disable Acceptable Ads whitelist | resource: replaces pure-whitelist compiled lists with an empty list | **None** (asset only). |
| 9 | Remove ad & tracking permissions | resource: strips manifest `<uses-permission>` and `<property>` entries | **None** (manifest only). |
| 10 | Remove sponsored Speed Dial (GX) | resource: strips sponsored entries from preloaded JSON | **None** (asset only). |

**The patches that can produce a runtime startup crash (invalid DEX /
VerifyError / a runtime exception the app does not catch) are #1–#4.** Of
those, #1 (Spoof) is the single most likely culprit for a
"selecting-more-patches-crashes" symptom, for three independent reasons:

1. It is the only patch that changes invoke *kind* and re-parents classes —
   the most invasive transformation, and the one the project has the worst
   history with.
2. The Track-B custom-APK lineage explicitly convicted and **removed** spoof
   after it caused the v1.3.0-era crash there.
3. Its fail-safe (v1.2.2: catch `Throwable` in the static initializer) guards
   the *install* of the CREATOR proxy, but does **not** guard every runtime
   read path — a parcel unmarshalled on a binder thread through a call site
   that was skipped (registers > v15) still observes the Morphe key, which
   Opera's first-run engine / partner checks can reject.

---

## 3. The historical PT.1/PT.3 / `bo3.invoke()` problem and the v14 correction

### 3.1 What happened (Track B)

`bo3.invoke()` (the menu/toolbar row-builder lambda in Opera Beta
104.0.5262.91143 `classes3.dex`) is a fall-through chain of
`invoke-static/range {v1..v7}, Ln6j;->c(...)V` row-add calls. Its prologue
loads `v7 = Lng;->a:Lng;` (a **reference**). Each chain head redefines
v5/v6/v7 as ints (`const/4 v5, 0x0`, `const/4 v6, 0x0`, `const/16 v7, 0x38`)
before the row-add.

The v11-era patches **PT.1** (remove the Rewards row) and **PT.3** (remove
the "Set Opera as default browser" row) **deleted the whole row-add block —
including those const definitions**. After deletion, a control-flow path
reaches the next case's `invoke-static/range` (at patched offset **0x1D2**)
with v7 still holding the prologue's `Lng;` reference → ART's verifier
rejects the entire class at load time → `Lazy.get` fails →
`BrowserActivity` dies after ~5 s of white screen, every launch:

```
java.lang.VerifyError: Verifier rejected class bo3:
  bo3.invoke(java/lang/Object;): [0x1D2] register v7 has type
  Precise Reference: ng but expected Integer
```

### 3.2 The v14 correction (Track B)

PT.1/PT.3 were rewritten as **invoke-only deletion**: every `const` is KEPT
as a dead store and ONLY the `invoke-static/range` row-add line is removed.
The register type state at every program point is byte-for-byte
stock-equivalent (the deleted invoke has no `move-result` and cannot affect
types), so the method verifies exactly like stock while the row is still
never added.

### 3.3 Does the v14 correction fully address the underlying problem?

**For the specific `bo3` VerifyError: yes, completely.** The fix is provably
type-equivalent to stock at every program point.

**For the *class* of register-type-flow bugs from smali patches: only
broadly, via `miniverify.py`.** miniverify is a conservative Dalvik
register-type checker (CFG + worklist dataflow over a type lattice) that
reproduces ART's verdict on the `bo3` family and is wired into the Track-B
build pipeline (`build_v14.sh` step [4b]) as a refuse-to-ship gate. Its known
limitations (documented in `ROOT-CAUSE-ADJUDICATION.md` §"Residual risks"):
exception-handler entries start at UNK (lenient); unreachable blocks are
skipped; unresolved hierarchies warn instead of fail. It catches the
deletion/clobber/wrong-category class, not every verifier rule.

### 3.4 Relevance to Issue #4 (Track A)

**The specific `bo3` defect is NOT present in Track A.** Track A's Morphe
bundle does not contain PT.1/PT.3 or any smali patch — those are Track-B
custom-APK patches. The relevance is cautionary: the project has a documented
history of shipping bytecode patches that are structurally sound (anchors
match, register counts correct, branch targets valid) but **type-flow-broken**,
and every prior gate missed it until a real device logcat arrived. The same
risk class applies to Track A's type-flow-sensitive patches (§2, items #1–#4),
for which **no equivalent register-type gate exists** — the Morphe patcher
reassembles the dex; there is no post-patch verification that the result
passes ART.

A concrete regression test for the `bo3`-class defect now exists at
[`sandbox-backup/v14/scripts/test_miniverify_bo3.py`](../sandbox-backup/v14/scripts/test_miniverify_bo3.py).
It builds three synthetic smali classes (stock / broken / fixed) and asserts
miniverify reproduces ART's verdict on each. It is host-only (no device, no
APK, no baksmali) and GREEN.

---

## 4. Coverage gap: miniverify is not in the live `scripts/` tree

`docs/PATCH-NOTES-v14.md`, `STATE.md` and `harness/state/NEXT_SESSION.md` all
refer to **`scripts/miniverify.py`** as a live pipeline gate. The file
actually lives at **`sandbox-backup/v14/scripts/miniverify.py`** — it is NOT
present in the canonical `scripts/` directory of the main branch. The
Track-B `build_v14.sh` invokes `scripts/miniverify.py` relative to its own
working directory (`sandbox-backup/v14/`), so the gate works for that build;
but the documentation path is misleading for anyone reading the main-tree
`scripts/` listing. This is corrected in the reconciled roadmap
(`docs/ROADMAP-RECONCILED.md`) and the release-docs pass (Execution 6).

---

## 5. Verification status and what is still needed

| Verification | Status |
|---|---|
| Static analysis of Track-A patch combinations (this doc) | **Done** |
| `bo3`-class register-type regression test (`test_miniverify_bo3.py`) | **Done — GREEN** (host-only) |
| Reproduction of the reporter's exact crash | **Not done — blocked**: no device/emulator in this environment; the attached screenshots are not machine-readable here; no `vogelkop-diag.log` or `adb logcat` from the reporter. |
| Root cause of the reporter's exact crash | **Not determined** — see §2 for the ranked suspect list; the prime suspect is *Spoof app signature*, but this is an inference from the project's crash history, not a confirmed diagnosis. |

### What would confirm the root cause

The v1.3.0 bundle ships the **Startup diagnostics** patch (default on). Every
patched build writes a self-reported crash log to
`Android/data/<package>/files/vogelkop-diag.log` (and mirrors to logcat tag
`VogelkopDiag`). That log contains the **full stack trace** of the launch
crash, the breadcrumb trail of how far startup got, and the
`signature-spoof state` (`ok(creator-proxy)` / `ok(no-creator-proxy)` /
`failed:<throwable>` / `absent`). If the reporter shares that file (or
`adb logcat -d VogelkopDiag:* *:S` output), the root cause is pinned
immediately — the same way the v12 `bo3` stack finally pinned the Track-B
defect.

### Smallest reliable correction (once the stack is known)

No source change is made speculatively. The project's hard-won lesson (STATE.md,
BLUE-forensic-history) is **bisect, don't blind-rebuild**: disable one suspect
patch at a time and re-test, rather than rewriting code without a confirmed
diagnosis. If the stack points at *Spoof app signature*, the Track-B precedent
(dropping spoof) is the documented resolution path; if it points at a
fingerprint drift (e.g. *Ignore browser boot failures* not finding exactly 2
announce calls on the reporter's Opera build), the patch's fail-loud
`PatchException` is the intended behaviour and the fix is a fingerprint update
for that build.

---

## 6. Acceptance-criteria check

- **Underlying cause identified or uncertainty documented:** documented (§2, §5).
  The prime suspect is *Spoof app signature*; confirmation is blocked on a
  device log.
- **Reproducible regression test where technically possible:** yes —
  `test_miniverify_bo3.py` covers the PT.1/PT.3 register-type-flow defect
  class that the task called out, and is GREEN. It does not reproduce the
  reporter's *exact* Track-A crash (which needs a device).
- **Correction does not break previously working patch combinations:** no
  source change was made speculatively, so no working combination is
  affected.
- **No unsupported claim of device verification:** none made. Static and
  runtime verification are explicitly separated (§5).
- **Issue #4 updated:** a concise technical comment pointing to this analysis
  was posted on the issue (GitHub issue *editing* is unavailable with the
  current token scope; only comments could be added).
