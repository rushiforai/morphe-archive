package app.packpatches.patches.deliveries.sort

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

class SortByLastStatusPatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(sortByLastStatusPatch) {
        val instructions = DeliveryListQueryFingerprint.method.implementation!!.instructions.toList()
        val call = instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("LastStatusSortPatch;->orderField") == true
        }
        // Replaces latestStatus.<date>, right before the direction test and its ASC/DESC order.
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[call - 1].opcode)
        assertEquals(Opcode.IF_EQZ, instructions[call + 3].opcode)
        val nextOrder = instructions.drop(call).first {
            (it as? ReferenceInstruction)?.reference?.toString()?.startsWith("LJ5/m;->") == true
        }
        assertEquals("LJ5/m;->i()LJ5/t;", (nextOrder as ReferenceInstruction).reference.toString())
    }
}
