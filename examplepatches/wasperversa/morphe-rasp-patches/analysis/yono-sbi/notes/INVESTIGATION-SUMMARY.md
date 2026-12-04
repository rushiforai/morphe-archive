# YONO SBI (`com.sbi.lotusintouch`) — investigation summary and future-patching guide

A narrative index over `target-hunt.md`'s raw per-target trail (Target Hunts 1-8) and
`../../../research/PATCHING_PLAYBOOK.md`/`SDK-BUREAU-AND-DEXGUARD.md`'s generic lessons, written
so a future session can pick this app back up **without re-running the already-exhausted
experimental investigation paths** below. Read this first; go to `target-hunt.md` only for the
exact smali/register/fingerprint detail behind a specific claim.

## What we ended up shipping (7 patches, all `default = true` unless noted)

1. `DisableBureauRootCheckPatch` — folds Bureau SDK's native root-check verdict to "not rooted".
2. `DisableBureauFridaCheckPatch` — folds Bureau SDK's native Frida-check verdict to "not hooked".
3. `DisableDevModeAdbDetectionPatch` — folds Google-Play-Services-based developer-options/USB-
   debugging detection to "disabled".
4. `DisableScreenshotBlockPatch` — prevents the app's FLAG_SECURE screenshot-block reapplication.
5. `DisableSignatureTamperCheckPatch` — whole-dex scan folding `SigningInfo`/`checkSignatures`
   call sites so a re-signed (patched) build's certificate reads as the expected one.
6. `DisableAntiTamperReactionPatch` — whole-dex scan neutralizing a 28-site injected decoy-
   reaction method family (`$$a(Landroid/content/Context;JJ)V`) that otherwise throws a
   deterministic `NullPointerException: null receiver` on a background thread.
7. `DisableDebuggerCheckDecoyGatePatch` — **marked `[stub]`, `default = false`** (see below) —
   folds a single gate inside Bureau's `isDebuggerAttached()` that otherwise routes into another
   decoy-reaction branch.

All 7 were applied cleanly in final validation (Target Hunt 8) with no fingerprint-match
failures. Patches 1, 2, 4, 6 have direct on-device confirmation; patches 3 have strong absence-
of-detection evidence over an extended multi-launch window; patch 5 applies cleanly and its
logic was statically verified but has no direct runtime confirmation; patch 7 is untestable
without an attached debugger (see "Why patch 7 is `[stub]`" below).

## Why we approached it this way (the short version of the reasoning chain)

The app bundles a third-party device-fingerprinting SDK (Bureau — see the SDK doc) whose Java
wrapper classes are conveniently **not** DexGuard-renamed even though the app's own code is
heavily obfuscated. That made Bureau's own native-check verdicts (root, Frida) the first, easiest,
most portable targets — stable vendor-owned method references, not app-owned obfuscated symbols,
exactly the kind of anchor this repo's fingerprinting rules call for. From there we worked
outward to the app's own detection logic (dev-mode/ADB, FLAG_SECURE) which required reading
Google-Play-Services-internal classes instead, then to the hardest layer: DexGuard's own
anti-repackaging/anti-tamper reaction, which isn't a "check" in the normal sense at all but a
pre-planted reflective reaction fired under specific trigger conditions.

## Chained trouble we ran into, and what we learned from each

**Analysis went stale mid-investigation.** `analysis/yono-sbi/decompiled`/`smali` were decompiled
against versionName `2.30.01`, but the actual `base.apk` used by the whole patch-build-test
pipeline was `2.30.02` — a later Play Store update. R8/DexGuard reassigns synthetic obfuscated
names per compilation, so a class/method name found in one version's smali is not guaranteed to
exist, or mean the same thing, in another. This cost real time before being caught (see Target
Hunt 7). **Don't repeat**: before trusting any class-name-based search against this app, confirm
`aapt dump badging` on the exact `bundle/extracted/base.apk` in use matches the version the
`decompiled`/`smali` trees were generated from; re-decompile if not.

**A delayed, non-deterministic-looking crash turned out to be two separate real things.** What
first looked like one crash (`ArithmeticException: divide by zero`) turned out, across repeated
longer-window tests, to be DexGuard's own signing-certificate tamper-reaction — genuine, working
anti-repackaging protection that fires on **any** re-signed build, patches or no patches (`morphe
patch` must re-sign with a different key by construction). This is explicitly out of scope per
this repo's own charter (bypassing a real security check vs. fixing a RASP false positive are
different things) and is, separately, **provably unfingerprintable**: the crash-site class
(`zzgj`/`zzgk` in one observed path) has zero static presence in any dex shard despite
reproducing identically across repeated launches — it is constructed at runtime, not shippable as
dex bytecode a `Fingerprint` could ever match. **Don't repeat**: don't spend further session time
trying to statically patch this specific crash family. It's documented exhaustively in Target
Hunts 6-7-8 and in the SDK doc's "decoy-reaction family" + "signing-certificate tamper reaction"
sections. If it resurfaces in a future session, link back to those sections rather than
re-deriving the proof.

**Dynamic tracing (Frida/objection) was expensive and mostly dead-ended on tooling, not on the
app.** The device has no root, so true Frida `spawn()` (attaching before any app code runs) is
unavailable — the only path to early instrumentation is a hand-injected Frida gadget `.so`. We
tried, in order: `objection patchapk`'s automatic gadget injection (broke the app — its injection
heuristic targeted a shared string-decoder helper method, not a safe constructor), then a fully
hand-crafted smali edit to the real `<init>()V` constructor (worked), then a gadget `"script"`-mode
auto-run config (worked but its `console.log` output never reaches `adb logcat`, a structural
limitation of that interaction type, not a bug in our script), then a gadget `"listen"`-mode +
`on_load: wait` config connected via `objection -N -n Gadget` (worked, and is the correct recipe
going forward — see the playbook's full recipe). We also tried hooking the classloader itself as
a last angle; it reproduced the same conclusive finding (zero static presence) without revealing
anything new. **Don't repeat**: if a future session needs dynamic tracing on this app again, start
directly from the hand-crafted-gadget + listen-mode recipe in `PATCHING_PLAYBOOK.md` — skip
`objection patchapk`'s automatic injection and the gadget `"script"`-mode entirely; both are
confirmed dead ends for this specific app/toolchain combination, not just "didn't happen to work
this time."

## Why patch 7 is marked `[stub]`

`DisableDebuggerCheckDecoyGatePatch` folds a real, single-call-site, statically-pinnable gate
(confirmed via whole-dex `grep`). The fold logic itself is sound and was applied cleanly in every
build this session. But the only way to *exercise* the branch it guards is to actually attach a
debugger to the running app — something not practically done in this validation pass (no attached
debugger was available/attempted). Rather than ship a patch whose real-world effect has never been
observed firing under the condition it's meant to neutralize, it's named with a `[stub]` prefix
and set to `default = false` so it doesn't silently apply until a future session either (a)
verifies it against an attached debugger, or (b) accumulates enough confidence some other way.
Un-stub it by reverting the name prefix and `default` flag once that happens — the underlying
fingerprint/patch logic does not need to change.

## What would actually move patch 5 and patch 7 from "inconclusive"/"stub" to "confirmed"

- **Patch 5**: capture logcat (or a targeted Frida hook on `PackageManager.checkSignatures`/
  `SigningInfo.getSigningCertificateHistory`) during a code path that actually reads the app's own
  signature at runtime — not yet identified which user-facing action in the app triggers that read
  (it may only run once, early, with no observable side effect either way). Would need either a
  Frida hook directly on those APIs (feasible even without root, via the gadget recipe above) or
  finding where in the app's own flow this value is consumed and exercising that flow manually.
- **Patch 7**: attach `jdb`/an actual debugger to the patched, installed app and confirm
  `isDebuggerAttached()` still returns `false` (i.e. takes the real `Debug.isDebuggerConnected()`
  path, which itself would then correctly report `true` since a debugger genuinely is attached —
  the fold only prevents the *decoy* branch, not Bureau's own real debugger detection) without the
  decoy branch's reflective dispatch ever firing.
