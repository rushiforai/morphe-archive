package app.classicbudget.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val BACKEND = "Lcom/youneedabudget/ynab/core/backend"

/**
 * The original exporter reads the unsent rows, uploads them without a lock and then marks them as sent by guid alone.
 * An entry changed or deleted during the upload got that mark too, so its newer version never left the phone.
 * SyncGate.markSent marks only the version that was uploaded. Part of every patch that touches sync, no switch.
 */
internal val markSentPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val marker = mutableClassDefBy("$BACKEND/e;").methods.single {
            it.name == "a" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lcom/youneedabudget/ynab/core/c/f;", "[$BACKEND/h\$e;")
        }
        // Right before the original loop over the items (p2): after BudgetExport.sent, which the budgeting patch puts
        // at the start and which takes its own items out, whichever of the two patches runs first.
        val items = marker.implementation!!.registerCount - 1
        val loop = marker.implementation!!.instructions.toList().indexOfFirst {
            it.opcode == Opcode.ARRAY_LENGTH && (it as TwoRegisterInstruction).registerB == items
        }
        check(loop > 0) { "Exporter marker loop not found" }
        marker.addInstructions(loop, """
            invoke-static {p1, p2}, Lapp/classicbudget/extension/SyncGate;->markSent(Ljava/lang/Object;[Ljava/lang/Object;)V
            return-void
        """)
    }
}
