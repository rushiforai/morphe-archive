package app.template.patches.bold.betting

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BOLD
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Bold's only betting surface is the bookmaker odds block on the match page (one row per bookmaker
 * with 1/X/2 odds that open the bookmaker). The match lists, news and club pages carry no odds.
 *
 * The binder reads Match.getOdds() once up front and hides the odds container itself when the list
 * is null or empty (a match without odds). The patch writes null into that first result, so every
 * match takes that stock "no odds" path; the later getOdds() reads sit behind the non-empty branch
 * and are never reached.
 */
@Suppress("unused")
val hideBettingContentPatch = bytecodePatch(
    name = "Hide betting content",
    description = "Hides odds and betting content.",
) {
    compatibleWith(COMPATIBILITY_BOLD)

    execute {
        val bind = MatchOddsBinderFingerprint.method
        val insns = bind.implementation!!.instructions.toList()
        val where = "${bind.definingClass}->${bind.name}"

        val call = insns.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == MATCH && ref.name == "getOdds"
        }
        val result = insns.getOrNull(call + 1)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Hide betting content: $where does not keep the first getOdds() result")
        }
        val register = (result as OneRegisterInstruction).registerA

        // Stock shape: the list is null-checked right after the read (if-eqz -> hide tail), and the
        // hide tail sets the container to GONE.
        val nullCheck = (call + 2..minOf(call + 8, insns.lastIndex)).any {
            insns[it].opcode == Opcode.IF_EQZ && (insns[it] as OneRegisterInstruction).registerA == register
        }
        val hidesContainer = insns.indices.any { i ->
            val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/view/View;" && ref.name == "setVisibility" &&
                (insns.getOrNull(i - 1) as? NarrowLiteralInstruction)?.narrowLiteral == 8
        }
        if (!nullCheck || !hidesContainer) {
            throw PatchException(
                "Hide betting content: $where no longer null-checks the odds list ($nullCheck) " +
                    "or hides the container ($hidesContainer)"
            )
        }

        bind.requireNoBranchTargetAt(call + 2, "Hide betting content: odds list null")
        bind.addInstructionChecked(
            call + 2,
            if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0",
        )
    }
}
