package app.classicbudget.patches.shared

import app.classicbudget.patches.plus.captureSyncConflicts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CORE = "Lcom/youneedabudget/ynab/core"
private const val GATE = "Lapp/classicbudget/extension/SyncGate;"

internal val scheduleEndPatch = bytecodePatch {
    // Schedules changed on two devices at once are kept by the importer hook and merged in beforeScheduled.
    dependsOn(captureSyncConflicts, markSentPatch, quickBalancesPatch)

    execute {
        val scheduler = mutableClassDefBy("$CORE/backend/q;").methods.single {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") && it.returnType == "I"
        }
        val instructions = scheduler.implementation!!.instructions.toList()
        val original = "SELECT _id, guid, date, frequency, twiceAMonthStartDay FROM scheduledTxnTable WHERE deleted=0 AND parentId IS NULL"
        val query = instructions.indices.single {
            ((instructions[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == original
        }
        val queryRegister = (instructions[query] as OneRegisterInstruction).registerA
        // Only definitions that Plus can edit acquire a posting limit. The first five columns are unchanged.
        val withEnd = "SELECT _id, guid, date, frequency, twiceAMonthStartDay, CASE " +
            "WHEN trim(COALESCE(transferGuid,''))='' AND NOT EXISTS " +
            "(SELECT 1 FROM scheduledTxnTable child WHERE child.parentId=s._id AND child.deleted=0) THEN memo END " +
            "FROM scheduledTxnTable s WHERE deleted=0 AND parentId IS NULL"
        val dueChecks = instructions.indices.filter {
            val call = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "La/a/a;" && call.name == "a" && call.returnType == "Z" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("La/a/a;")
        }
        check(dueChecks.size == 2) { "Expected one native due-date test per scheduler branch" }
        scheduler.replaceInstruction(query, "const-string v$queryRegister, \"$withEnd\"")
        for (index in dueChecks.asReversed()) {
            check(instructions[index + 1].opcode == Opcode.MOVE_RESULT)
            val date = (instructions[index] as FiveRegisterInstruction).registerC
            val result = (instructions[index + 1] as OneRegisterInstruction).registerA
            scheduler.addInstructions(index + 2, """
                invoke-static {v$result, v$date, v4}, $GATE->scheduledDateAllowed(ZLa/a/a;Landroid/database/Cursor;)Z
                move-result v$result
            """)
        }
        scheduler.addInstructions(0, """
            iget-object v0, p0, $CORE/backend/q;->b:$CORE/backend/j;
            invoke-static {p1, v0}, $GATE->beforeScheduled(Landroid/content/Context;Ljava/lang/Object;)V
        """)
    }
}
