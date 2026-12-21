package app.template.patches.bold.misc.screen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BOLD
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.findFreeRegisterChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The match page; R8 keeps this fragment's name (6.5.2). */
internal const val MATCH_DETAILS_FRAGMENT = "Ldk/bold/matchdetails/MatchDetailsFragment;"

// onViewCreated(View, Bundle) is a framework override, so name, class and descriptor are stable.
internal object MatchDetailsOnViewCreatedFingerprint : Fingerprint(
    definingClass = MATCH_DETAILS_FRAGMENT,
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/**
 * Off by default. Right after the super call the match page's root view gets keepScreenOn = true.
 * Android keeps the screen on only while that view is attached and visible, so the flag ends by
 * itself when the match page is left, its view is destroyed or the app goes to the background; no
 * window flag has to be cleared. Bold itself never keeps the screen on.
 */
@Suppress("unused")
val keepScreenOnPatch = bytecodePatch(
    name = "Keep screen on",
    description = "Keeps the screen on while a match page is open.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BOLD)

    execute {
        val created = MatchDetailsOnViewCreatedFingerprint.method
        val insns = created.implementation!!.instructions.toList()
        val superCall = insns.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_SUPER && ref?.name == "onViewCreated"
        }
        if (superCall < 0) {
            throw PatchException("Keep screen on: $MATCH_DETAILS_FRAGMENT.onViewCreated has no super call")
        }
        // invoke-super {p0, p1, p2}: registerD is the view.
        val view = (insns[superCall] as FiveRegisterInstruction).registerD
        val at = superCall + 1
        created.requireNoBranchTargetAt(at, "Keep screen on")
        val flag = created.findFreeRegisterChecked(at, view)
        created.addInstructionsChecked(
            at,
            """
                const/4 v$flag, 0x1
                invoke-virtual {v$view, v$flag}, Landroid/view/View;->setKeepScreenOn(Z)V
            """,
        )
    }
}
