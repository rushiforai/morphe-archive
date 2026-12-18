package app.packpatches.patches.deliveries.dpdfr

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FixDpdFrPatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(fixDpdFrPatch) {
        val methods = DpdFrTrackingLinkFingerprint.classDef.methods
        val a0 = methods.single { it.name == "A0" && it.parameterTypes.isEmpty() }
        assertEquals("Z", a0.returnType)

        val z0 = methods.single { it.name == "z0" && it.parameterTypes.size == 4 }
        val references = z0.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        assertTrue(references.any { it.endsWith("DpdFrPatch;->page(Landroid/app/Activity;Ljava/lang/String;)Ljava/lang/String;") })
        assertTrue(references.any { it.endsWith("->o0(Ljava/lang/String;LR5/a;ILd6/c;)V") })
    }
}
