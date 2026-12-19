package app.packpatches.patches.deliveries.list

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

class ShowStaleEstimatedDatePatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(showStaleEstimatedDatePatch) {
        val instructions = DeliveryListItemFingerprint.method.implementation!!.instructions.toList()
        fun indexOf(reference: String) = instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains(reference) == true
        }

        // The estimated date is shown even when past.
        val upcoming = indexOf("LQ5/k;->h()Z")
        assertEquals(Opcode.CONST_4, instructions[upcoming + 2].opcode)
        // Its value gets a sign, then the spoken wording follows it.
        val signed = indexOf("StaleEstimatedDatePatch;->signed")
        val description = indexOf("StaleEstimatedDatePatch;->description")
        // Past dates are counted in calendar days, before the value is formatted.
        assertEquals(indexOf("LQ5/k;->f(Z)") - 1, indexOf("StaleEstimatedDatePatch;->alignPastDate"))
        assertEquals(indexOf("LQ5/k;->f(Z)") + 2, signed)
        assertEquals(indexOf("LQ5/k;->d()") + 2, description)
    }
}
