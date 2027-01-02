package app.classicbudget.patches.compat

import app.classicbudget.patches.shared.Constants.COMPATIBILITY_YNAB_CLASSIC
import app.classicbudget.patches.shared.markSentPatch
import app.classicbudget.patches.shared.quickBalancesPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SPLIT_FRAGMENT = "Lcom/youneedabudget/ynab/app/edit/q;"
private const val SPLIT_ROW = "Lcom/youneedabudget/ynab/core/app/a/d;"
private const val BUDGET_LIST_CALLBACK = "Lcom/youneedabudget/ynab/app/f\$1;"
/** date4j DateTimeFormatter, the date library inside the original app. */
private const val DATE_FORMATTER = "La/a/b;"
private const val BUDGET = "Lcom/youneedabudget/ynab/core/backend/j;"

/**
 * Two crashes of the original app, found by the 1.0.6-dev.8 monkey runs and present the same way in 1.0.5:
 *
 * 1. TxnSplitFragment.a_(String) takes the keypad amount for the focused split line: the focused view's parent
 *    carries the line as its tag. With the focus anywhere else (a fast tap, the memo, a line being removed) the tag
 *    is null and the app stopped (NullPointerException, TxnSplitFragment.java:330, about one run in five). The key
 *    press is now ignored when no split line has the focus.
 * 2. BudgetDataListFragment's budget listener is called with no budget when the budget closes while a screen starts
 *    (OverviewActivity.onStart): the account list then read the budget's locale and the app stopped
 *    (BudgetCursorAdapter.java:38). With no budget there is nothing to list, so the call is ignored.
 *
 * And one wrong word: the title of the first screen shows the budget and the month, but in Polish the month came
 * inflected as in a full date ("grudnia 2026"). The month name alone needs the pattern LLLL instead of MMMM.
 */
@Suppress("unused")
val crashFixesPatch = bytecodePatch(
    name = "Original app crash fixes",
    description = "Fixes two crashes of the original app: the amount keypad of a split transaction when no split " +
        "line has the focus, and the account list when the budget closes while a screen opens. Also shows the month " +
        "in the title in its basic form (Polish: grudzień 2026) and sends an entry again when it was changed while " +
        "being sent (the original app never sent the newer version). Balances after a sync are calculated " +
        "much faster on large budgets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(markSentPatch, quickBalancesPatch)

    execute {
        // 1. Split keypad.
        val keypad = mutableClassDefBy(SPLIT_FRAGMENT).methods.single {
            it.name == "a_" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                it.returnType == "Z"
        }
        val cast = keypad.implementation!!.instructions.withIndex().single {
            it.value.opcode == Opcode.CHECK_CAST &&
                ((it.value as ReferenceInstruction).reference as TypeReference).type == SPLIT_ROW
        }
        val tag = (cast.value as OneRegisterInstruction).registerA
        // v1 is written only after the cast (TextUtils.isEmpty result), so it is free here. Return true: the key
        // was handled, as the original does when nothing has the focus.
        keypad.addInstructionsWithLabels(cast.index, """
            instance-of v1, v$tag, $SPLIT_ROW
            if-nez v1, :cb_split_row
            const/4 v$tag, 0x1
            return v$tag
        """, ExternalLabel("cb_split_row", keypad.getInstruction(cast.index)))

        // 2. Budget listener with no budget.
        val listener = mutableClassDefBy(BUDGET_LIST_CALLBACK).methods.single {
            it.name == "a" && it.parameterTypes.map { p -> p.toString() } == listOf(BUDGET) && it.returnType == "V"
        }
        listener.addInstructionsWithLabels(0, """
            if-nez p1, :cb_budget_open
            return-void
        """, ExternalLabel("cb_budget_open", listener.getInstruction(0)))

        // 3. Month name standing alone (the formatter's only list of full month names, used only by the title).
        val months = mutableClassDefBy(DATE_FORMATTER).methods.single {
            it.name == "d" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Integer;") &&
                it.returnType == "Ljava/lang/String;"
        }
        val pattern = months.implementation!!.instructions.withIndex().single {
            it.value.opcode == Opcode.CONST_STRING &&
                ((it.value as ReferenceInstruction).reference as StringReference).string == "MMMM"
        }
        months.replaceInstruction(pattern.index,
            "const-string v${(pattern.value as OneRegisterInstruction).registerA}, \"LLLL\"")
    }
}
