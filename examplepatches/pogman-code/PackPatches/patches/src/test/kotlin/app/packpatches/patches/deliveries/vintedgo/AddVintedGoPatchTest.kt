package app.packpatches.patches.deliveries.vintedgo

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AddVintedGoPatchTest {
    private fun ClassDef.signatures(abstract: Boolean) = methods
        .filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) == abstract }
        .map { it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType }

    @Test
    fun `patch applies to the supported app version`() = applyPatch(addVintedGoPatch) {
        val register = CarrierListFingerprint.method.implementation!!.instructions.toList()
        val references = register.map { (it as? ReferenceInstruction)?.reference?.toString() }
        val added = references.indexOf("$PROVIDER_CLASS->register(Ljava/util/ArrayList;)V")
        assertEquals("Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z", references[added - 1])
        assertTrue(added < references.indexOf("Ljava/util/HashMap;->clear()V"), "added before the carriers are indexed")
    }

    @Test
    fun `carrier implements the app's carrier class`() = applyPatch(addVintedGoPatch) {
        val carrier = VintedGo.classDef
        assertEquals("LQ5/i;", carrier.superclass)
        val missing = CarrierListFingerprint.classDef.signatures(abstract = true) - carrier.signatures(abstract = false).toSet()
        assertEquals(emptyList(), missing, "abstract methods not implemented")

        val constants = carrier.methods.single { it.name == "<init>" }.implementation!!.instructions
            .mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral?.toInt() }
        assertTrue(0xff004654.toInt() in constants, "background color")
    }

    @Test
    fun `drawer names the carriers without their resource`() = applyPatch(addVintedGoPatch) {
        val references = DrawerMenuFingerprint.method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        assertTrue("LQ5/i;->k()I" !in references, "Vinted Go has no name resource")
        val name = references.lastIndexOf("LQ5/i;->j()Ljava/lang/String;")
        assertEquals("Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;", references[name + 1])
    }
}
