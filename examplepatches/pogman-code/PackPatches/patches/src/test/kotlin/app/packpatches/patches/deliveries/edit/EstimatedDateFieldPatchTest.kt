package app.packpatches.patches.deliveries.edit

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EstimatedDateFieldPatchTest {
    private fun Method.references() =
        implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }

    @Test
    fun `patch applies to the supported app version`() = applyPatch(estimatedDateFieldPatch) {
        val form = DeliveryFormFingerprint.classDef
        assertTrue(form.fields.any { it.name == "packPatchesEstimatedDate" })

        val build = DeliveryFormFingerprint.method.references()
        val create = build.indexOfFirst { it.endsWith("EstimatedDateFieldPatch;->create(Landroid/view/View;)Landroid/view/View;") }
        val fill = build.indexOfLast { it.endsWith("i0;->e(LR5/a;I)LQ5/k;") }
        assertTrue(create in 0 until fill, "created before being filled")

        val viewCreated = form.methods.single { it.name == "onViewCreated" }.references()
        assertEquals(4, viewCreated.count { it.endsWith("->setFragmentManager(Landroidx/fragment/app/Y;)V") })

        val save = form.methods.single { method -> method.references().any { it == "LR5/a;->K(LQ5/i;)V" } }.references()
        val carrierChange = save.indexOf("LR5/a;->K(LQ5/i;)V")
        val changed = save.indexOfFirst { it.endsWith("EstimatedDateFieldPatch;->changed(Ljava/lang/String;Ljava/lang/Object;)Z") }
        assertTrue(changed > carrierChange, "saved after the carrier change clears the estimated date")
    }
}
