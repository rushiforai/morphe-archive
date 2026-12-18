package app.packpatches.patches.deliveries.amazon

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FixAmazonTrackingPatchTest {
    private fun extensionCalls(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) =
        instructions.withIndex().filter {
            (it.value as? ReferenceInstruction)?.reference?.toString()?.contains("AmazonTrackingPatch;->") == true
        }

    @Test
    fun `patch applies to the supported app version`() = applyPatch(fixAmazonTrackingPatch) {
        val packages = AmazonOrderPackagesFingerprint.method.implementation!!.instructions.toList()
        val packageIdCalls = extensionCalls(packages)
        assertEquals(1, packageIdCalls.size)
        // Right after the itemId lookup ("itemId", call, move-result).
        val itemIdIndex = packages.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "itemId"
        }
        assertTrue(packageIdCalls.single().index in itemIdIndex + 1..itemIdIndex + 6)

        val link = AmazonTrackingLinkFingerprint.method.implementation!!.instructions.toList()
        val linkCalls = extensionCalls(link)
        assertEquals(link.count { it.opcode == Opcode.RETURN_OBJECT }, linkCalls.size)
        linkCalls.forEach { assertEquals(Opcode.RETURN_OBJECT, link[it.index + 2].opcode) }
    }
}
