package app.template.patches.monefy.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MONEFY
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide amounts until tapped"
private const val HIDE_AMOUNTS = "Lapp/template/extension/monefy/HideAmounts;"

// 2026-12-24, 1.23.7: nearly every amount in the app is a MoneyTextView, whose text is set in one place. The extension
// answers dots there while hidden and keeps the text per view, so showing and hiding only sets texts again. The switch
// is a tap in the hole of the chart, where the app itself only deselects a slice; no view gets a click listener, so
// rows and the balance button still take their taps. Leaving the app hides the amounts again; opening another of its
// screens (a transaction, a transfer) does not. The amount being typed is a plain text field and stays readable, and so
// do the note about a saved transaction, reminders and the home screen widget (which has its own setting).
@Suppress("unused")
val hideAmountsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides amounts until you tap the middle of the chart.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MONEFY)
    extendWith("extensions/monefy.mpe")

    execute {
        // Find everything before the first edit.
        val setText = SetMoneyTextFingerprint.method
        val (concat, set) = SetMoneyTextFingerprint.instructionMatches.map { it.index }
        val text = setText.implementation!!.instructions.toList()
        val parts = (text[concat] as FiveRegisterInstruction).registerC
        val call = text[set] as FiveRegisterInstruction
        val joined = (text[concat + 1] as? OneRegisterInstruction)?.registerA
        // The array: title, separator, amount.
        if (set != concat + 2 || call.registerD != joined || parts == joined || text.count { it.opcode == Opcode.APUT_OBJECT } != 3) {
            throw PatchException("$PATCH: an amount's text is put together differently in $MONEY_TEXT_VIEW->${setText.name}")
        }
        setText.requireNoBranchTargetAt(set, PATCH)

        val touch = ChartTouchFingerprint.method
        val (contains, action) = ChartTouchFingerprint.instructionMatches.map { it.index }
        val code = touch.implementation!!.instructions.toList()
        val onSlice = (code[contains + 1] as OneRegisterInstruction).registerA
        val branch = code.drop(action).firstOrNull { it.opcode == Opcode.IF_EQZ } as? OneRegisterInstruction
        if (code[contains + 1].opcode != Opcode.MOVE_RESULT || branch?.registerA != onSlice) {
            throw PatchException("$PATCH: the chart looks for the touched slice differently")
        }

        setText.addInstructionsChecked(
            set,
            """
                invoke-static { v${call.registerC}, v$parts, v$joined }, $HIDE_AMOUNTS->text(Landroid/widget/TextView;[Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                move-result-object v$joined
            """,
        )
        // Both ends of the search jump here; the event is read right after it, so p1 still holds it.
        touch.addInstructionsAtControlFlowLabelChecked(
            action,
            "invoke-static { p0, p1, v$onSlice }, $HIDE_AMOUNTS->touch(Landroid/view/ViewGroup;Landroid/view/MotionEvent;Z)V",
        )
    }
}
