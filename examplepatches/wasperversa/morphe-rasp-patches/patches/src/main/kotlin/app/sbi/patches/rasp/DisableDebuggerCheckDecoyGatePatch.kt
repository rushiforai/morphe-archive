// Folds the decoy-branch gate inside the Bureau device-fingerprinting SDK's
// `DebuggableInfoProvider.isDebuggerAttached()` to always take its real, non-decoy path (the
// plain `Debug.isDebuggerConnected()` check), per the "fold invoke+move-result into a constant"
// chokepoint pattern (see research/FOUNDATIONS.md).
//
// Context (see analysis/yono-sbi/notes/target-hunt.md "Target Hunt 7" for the full trail):
// `DebuggableInfoProvider.isDebuggerAttached()` - part of the same `datacollectors` package as the
// Frida-hooking check this repo already patches - branches into a reflective dispatch chain
// matching this repo's documented decoy-reaction shape (resolve a Method via reflection, invoke it
// with a Thread-start-like argument list, `throw null` immediately after - see
// DisableAntiTamperReactionPatch.kt) whenever `GmsRpc$$ExternalSyntheticLambda0.LPT9(List)` returns
// non-zero. That call has exactly one call site in the whole app (confirmed via `grep -rn` across
// all three dex shards' smali), making it a precise, reliable chokepoint: folding its result to
// always-zero forces `isDebuggerAttached()` to always take the real `Debug.isDebuggerConnected()`
// fallback instead of ever reaching its decoy branch.
//
// **This does NOT fix the separate, unrelated `invoke.run`/`zzgj.e1->zzgj.invoke->zzgk.LPT6`
// divide-by-zero crash family** (Target Hunt 6/7) - that crash is DexGuard's own
// signing-certificate tamper-detection reaction (research/PATCHING_PLAYBOOK.md, "DexGuard reaction
// crashes fire on re-signing alone"), reproduces on a zero-patches control build, and its actual
// crash site is a runtime-synthesized class with zero static presence in any dex shard (confirmed
// exhaustively) - meaning no static patch, including this one, can neutralize it. This patch is
// still worth keeping: it is a real, correctly-scoped neutralization of the one gate it targets,
// independent of that other crash.
//
// **[stub] - disabled by default pending debugger-attach verification.** The fold logic is sound
// and applies cleanly (confirmed via Target Hunt 8's final validation build), but the branch it
// guards can only be exercised by actually attaching a debugger to the running app, which hasn't
// been done yet. See analysis/yono-sbi/notes/INVESTIGATION-SUMMARY.md ("Why patch 7 is marked
// [stub]") for what would move this to confirmed and `default = true`.
package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import app.sbi.patches.shared.DebuggableInfoProviderIsDebuggerAttachedDecoyGateFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableDebuggerCheckDecoyGatePatch = patch(
    name = "[stub] Disable debugger-check decoy-reaction gate",
    description = "Forces the Bureau device-fingerprinting SDK's debugger-attached check to " +
            "always take its real detection path (Debug.isDebuggerConnected()) instead of its " +
            "decoy-reaction branch, by folding the gate that decides between them. [stub]: " +
            "applies cleanly but not yet confirmed effective at runtime (requires an attached " +
            "debugger to exercise) - disabled by default until verified.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        val moveResult = DebuggableInfoProviderIsDebuggerAttachedDecoyGateFingerprint.instructionMatches[1]
        val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

        // const/16, not const/4: const/4 is smali format 11n (4-bit register field, v0-v15 only).
        // `register` is an existing register of isDebuggerAttached()Z, which has .locals 23 per
        // this fingerprint's own doc comment - const/16 (format 21s, 8-bit field, v0-v255) is
        // always safe here. See the identical fix/rationale in DisableSignatureTamperCheckPatch.kt.
        DebuggableInfoProviderIsDebuggerAttachedDecoyGateFingerprint.method.addInstructions(
            moveResult.index + 1,
            "const/16 v$register, 0x0"
        )
    }
}
