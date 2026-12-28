package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Made-up names on purpose: the toolbar code has to be found by what it does. */
class RamblerToolbarPlacementPatchTest {
    private val list = "Ljava/util/List;"
    private val string = "Ljava/lang/String;"

    private fun method(
        owner: String,
        name: String,
        parameters: List<String>,
        returns: String,
        smali: String?,
        registers: Int = 7,
    ): MutableMethod {
        val flags = AccessFlags.PUBLIC.value or
            (if (smali == null) AccessFlags.ABSTRACT.value else AccessFlags.FINAL.value)
        val method = MutableMethod(
            ImmutableMethod(
                owner,
                name,
                parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
                returns,
                flags,
                emptySet(),
                emptySet(),
                smali?.let {
                    ImmutableMethodImplementation(
                        registers,
                        listOf(ImmutableInstruction10x(Opcode.NOP)),
                        emptyList(),
                        emptyList(),
                    )
                },
            ),
        )
        if (smali != null) method.addInstructions(0, smali.trimIndent())
        return method
    }

    private fun cls(type: String, fields: Map<String, String>, vararg methods: MutableMethod) =
        ImmutableClassDef(
            type,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            fields.map { (name, fieldType) ->
                ImmutableField(type, name, fieldType, AccessFlags.PUBLIC.value, null, emptySet(), emptySet())
            },
            methods.map { ImmutableMethod.of(it) },
        )

    private val order = cls(
        "Lorder;",
        emptyMap(),
        method("Lorder;", "mine", emptyList(), "Z", null),
        method("Lorder;", "other", emptyList(), "Z", "const/4 v0, 0x0\nreturn v0"),
    )

    private val helper = cls(
        "Lhelper;",
        mapOf("current" to "Lorder;", "catalog" to "Lset;"),
        method("Lhelper;", "count", listOf("I"), "I", "return p1"),
        method("Lhelper;", "save", listOf(list), "V", "return-void"),
        method("Lhelper;", "drop", listOf(string), "V", "return-void"),
        method("Lhelper;", "storeCount", listOf("I"), "V", "return-void"),
        method("Lhelper;", "reload", emptyList(), "V", "return-void"),
    )

    private fun controller(show: String) = MutableClass(
        cls(
            "Lctl;",
            mapOf("helper" to "Lhelper;"),
            method("Lctl;", "show", listOf(list), "V", show),
            method(
                "Lctl;", "redraw", emptyList(), "V",
                """
                invoke-virtual {p0}, Lctl;->buttons()Ljava/util/List;
                move-result-object v0
                invoke-virtual {p0, v0}, Lctl;->show(Ljava/util/List;)V
                return-void
                """,
            ),
            method("Lctl;", "buttons", emptyList(), list, "const/4 v0, 0x0\nreturn-object v0"),
            method("Lctl;", "unrelated", emptyList(), list, "const/4 v0, 0x0\nreturn-object v0"),
            method("Lctl;", "unrelatedVoid", emptyList(), "V", "return-void"),
            method("Lctl;", "forget", listOf(string), "V", "return-void"),
            method(
                "Lctl;", "forgetAndSave", listOf(string), "V",
                """
                iget-object v0, p0, Lctl;->helper:Lhelper;
                invoke-virtual {v0, p1}, Lhelper;->drop(Ljava/lang/String;)V
                return-void
                """,
            ),
            method(
                "Lctl;", "dropAt", listOf(string, "I", "Z"), "V",
                """
                iget-object v0, p0, Lctl;->helper:Lhelper;
                const/4 v1, 0x0
                invoke-virtual {v0, v1}, Lhelper;->save(Ljava/util/List;)V
                return-void
                """,
            ),
        ),
    )

    private val showCode = """
        iget-object v2, p0, Lctl;->helper:Lhelper;
        const/4 v3, 0x5
        invoke-virtual {v2, v3}, Lhelper;->count(I)I
        move-result v1
        const/4 v2, 0x0
        invoke-interface {p1, v2, v1}, Ljava/util/List;->subList(II)Ljava/util/List;
        move-result-object v2
        return-void
    """

    @Test
    fun `finds the toolbar code by shape and reads the visible count`() {
        val target = RamblerDynamicResolver.resolveToolbarPlacement(order, helper, controller(showCode))
        assertNotNull(target)
        assertEquals("dropAt", target!!.placeMethod)
        assertEquals("redraw", target.refreshMethod)
        assertEquals("buttons", target.buttonsMethod)
        assertEquals("forget", target.removeMethod)
        assertEquals("current", target.orderField)
        assertEquals("order", target.orderClass)
        assertEquals("mine", target.orderCustomizedMethod)
        assertEquals("reload", target.orderReloadMethod)
        assertEquals("storeCount", target.orderStoreCountMethod)
        assertEquals(5, target.showHookIndex)
        assertEquals(1, target.showCountRegister)
    }

    @Test
    fun `gives up instead of guessing`() {
        val noCount = showCode.replace("Ljava/util/List;->subList(II)Ljava/util/List;",
            "Lodd/List;->subList(II)Ljava/util/List;")
        assertNull(RamblerDynamicResolver.resolveToolbarPlacement(order, helper, controller(noCount)))

        val controllerLost = "const/4 p0, 0x0\n" + showCode.replace("iget-object v2, p0", "iget-object v2, p1")
        assertNull(RamblerDynamicResolver.resolveToolbarPlacement(order, helper, controller(controllerLost)))
    }
}
