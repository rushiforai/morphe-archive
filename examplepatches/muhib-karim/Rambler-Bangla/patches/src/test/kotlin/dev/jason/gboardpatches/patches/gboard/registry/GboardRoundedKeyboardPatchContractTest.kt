package dev.jason.gboardpatches.patches.gboard.registry

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.injectRoundedKeyboardStyle
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.roundedKeyboardHelperBody
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.insnsList
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import dev.jason.gboardpatches.patches.gboard.shared.testMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardRoundedKeyboardPatchContractTest {
    @Test
    fun `public patch and catalog expose the stable rounded keyboard contract`() {
        val feature = repoJson(CATALOG).getAsJsonArray("features").map { it.asJsonObject }.single { it["feature_id"].asString == "rounded_keyboard_panel" }
        assertEquals("Rounded Keyboard Panel", feature["public_patch_name"].asString)
        assertEquals("dev.jason.gboardpatches.feature.rounded_keyboard_panel", feature["feature_marker"].asString)
        assertEquals("version-sensitive", feature["migration_scope"].asString)
        assertEquals(listOf("rounded_keyboard_panel.admission", "rounded_keyboard_panel.style"), feature.getAsJsonArray("contributions").map { it.asJsonObject["contribution_id"].asString })
        assertEquals(listOf(1800, 1810), feature.getAsJsonArray("contributions").map { it.asJsonObject["order"].asInt })
    }

    @Test
    fun `reviewed bindings and bytecode source stay target specific and fail closed`() {
        val bindings = repoJson(BINDINGS).getAsJsonObject("bindings")
        assertTrue(
            bindings.keySet().containsAll(
                setOf(
                    "rounded_keyboard_admission", "rounded_keyboard_style_resolver", "rounded_keyboard_radii_type",
                    "rounded_keyboard_radii_constructor", "rounded_keyboard_radii_values_field",
                    "rounded_keyboard_radii_wrapper_type", "rounded_keyboard_radii_wrapper_radii_field",
                    "rounded_keyboard_radii_wrapper_first_parameter_field", "rounded_keyboard_radii_wrapper_second_parameter_field",
                    "rounded_keyboard_radii_wrapper_simple_constructor", "rounded_keyboard_radii_wrapper_parameterized_constructor",
                ),
            ),
        )
        val source = repoText(BYTECODE, normalizeCrlf = false)
        listOf("jasondevApplyRoundedKeyboardRadii", "Expected two rounded keyboard admission returns", "Expected two rounded keyboard style returns", "const/high16 v6, 0x42000000")
            .forEach { assertTrue(source.contains(it)) }
        assertFalse(source.contains("XR"))
    }

    @Test
    fun `stock reference scan accepts compressed uniform radii`() {
        val source = repoText(BYTECODE, normalizeCrlf = false)
        listOf("array-length v1, v0", "if-lez v1, :return_zero", "if-ge v2, v1, :radii_scanned").forEach { assertTrue(source.contains(it)) }
    }

    @Test
    fun `wrapper scan continues only when exactly one wrapper was found`() {
        val source = repoText(BYTECODE, normalizeCrlf = false)
        assertTrue(source.contains("if-gez v2, :return_stock"))
        assertTrue(source.contains("if-ltz v2, :return_stock"))
    }

    @Test
    fun `style helper delegates private field access to the owning classes`() {
        val source = repoText(BYTECODE, normalizeCrlf = false)
        assertTrue(source.contains("WRAPPER_REFERENCE_RADIUS_HELPER"))
        assertTrue(source.contains("WRAPPER_COPY_WITH_RADII_HELPER"))
        listOf("iget-object v4, v3, \$wrapperRadii", "iget-object v4, v4, \$radiiValues", "iget-object v4, v3, \$firstParameter", "iget-object v5, v3, \$secondParameter")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun `assembled helper check-casts wrapper before moving into v3`() {
        val helper = testMethod(
            "Ltest/StyleResolver;", "jasondevApplyRoundedKeyboardRadii", listOf("[F", "Ljava/util/List;"), "Ljava/util/List;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, 15, roundedKeyboardHelperBody(),
        )
        val insns = helper.insnsList()
        val moveIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_OBJECT && it is TwoRegisterInstruction && it.registerA == 3 && it.registerB == 4 }
        assertTrue("Expected move-object v3, v4 in assembled helper", moveIdx > 0)
        val castInsn = insns[moveIdx - 1]
        assertEquals(Opcode.CHECK_CAST, castInsn.opcode)
        assertEquals(4, (castInsn as OneRegisterInstruction).registerA)
        assertEquals(GboardVersionBindings.roundedKeyboardRadiiWrapperType.descriptor, (castInsn as ReferenceInstruction).reference.toString())
    }

    @Test
    fun `style injection guards register bounds and avoids clobbering v0 return register`() {
        fun buildStyle(regs: Int, body: String) =
            testMethod("Ltest/StyleResolver;", "resolve", listOf("Ljava/lang/String;", "Ljava/util/List;"), "Ljava/util/List;", AccessFlags.PUBLIC.value, regs, body)

        listOf(
            buildStyle(3, "if-eqz p1, :alt\nreturn-object p2\n:alt\nreturn-object p2"),
            buildStyle(4, "const/4 v0, 0x0\nif-eqz p1, :alt\nreturn-object v0\n:alt\nreturn-object v0"),
            buildStyle(20, "const/4 v16, 0x0\nif-eqz p1, :alt\nreturn-object v16\n:alt\nreturn-object v16"),
        ).forEach { m -> assertThrows(IllegalStateException::class.java) { m.injectRoundedKeyboardStyle() } }

        val safe = buildStyle(5, "const/4 v0, 0x0\nconst/4 v1, 0x0\nif-eqz p1, :alt\nreturn-object v0\n:alt\nreturn-object v1")
        safe.injectRoundedKeyboardStyle()
        val applyCalls = safe.insnsList().filter { (it as? ReferenceInstruction)?.reference?.toString()?.contains("jasondevApplyRoundedKeyboardRadii") == true }
        assertEquals(2, applyCalls.size)
        applyCalls.forEach { call ->
            val inv = call as FiveRegisterInstruction
            assertTrue("Scratch register must differ from return register: v${inv.registerC}, v${inv.registerD}", inv.registerC != inv.registerD)
        }
    }

    private companion object {
        const val CATALOG = "patches/src/main/resources/gboard/gboard-port-product-catalog.json"
        const val BINDINGS = "patches/src/main/resources/gboard/gboard-version-bindings.json"
        const val BYTECODE = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/roundedkeyboard/GboardRoundedKeyboardBytecodePatch.kt"
    }
}
