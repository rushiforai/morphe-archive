package app.ru_apps.yandex.weather

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceCanonical
import app.privacy.patches.vpn.appInterfaceHash
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.*

class WeatherAdsPatchTest {
    private val spec = WeatherBooleanGate(
        WeatherMethodGuard("Lfixture/AdGate;->isEnabled()Z", 5,
            // SHA-256 independently computed from the canonical text with Python.
            "7abe0323a6bfd5f1327a835a0c5adb2c3eb6d763d571d87696af3200be383649"),
        3, "Lfixture/Config;->enabled:Z",
    )

    /** Original synthetic fixture; no application code is bundled in tests. */
    private fun fixture(registers: Int = 3) = MutableMethod(ImmutableMethod(
        "Lfixture/AdGate;", "isEnabled", emptyList(), "Z", 17,
        emptySet(), emptySet(), ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    )).also { method ->
        method.addInstructions(0, """
            const/4 v0, 0x0
            iget-object v1, v2, Lfixture/AdGate;->config:Lfixture/Config;
            if-eqz v1, :done
            iget-boolean v0, v1, Lfixture/Config;->enabled:Z
            :done
            return v0
        """.trimIndent())
    }.let { assembled ->
        // The assembler's labels belong to its temporary implementation. Freeze
        // numeric offsets, then build the mutable method as the patcher does
        // for DEX input, so branch labels belong to the edited implementation.
        MutableMethod(ImmutableMethod.of(assembled))
    }

    @Test
    fun `disabled gate preserves null branch and object setup`() {
        val method = fixture()
        assertEquals(spec.guard.sha256, method.appInterfaceHash(0, 4))
        val before = method.appInterfaceCanonical(0, 4).lines()
        val register = method.prepareWeatherGate(spec)
        assertEquals(0, register)
        method.replaceInstruction(spec.index, intConstant(register))
        val after = method.appInterfaceCanonical(0, 4).lines()
        assertEquals(before.size, after.size)
        // A shorter const encoding must not redirect the null branch or modify
        // the receiver/config setup. Canonical targets use instruction indices.
        before.indices.filter { it != spec.index + 2 }.forEach { assertEquals(before[it], after[it]) }
        assertEquals("3|CONST_4|0|0||", after[5])
    }

    @Test
    fun `changed field branch and register count are rejected before mutation`() {
        val variants = listOf(
            fixture().also { it.replaceInstruction(3, "iget-boolean v0, v1, Lfixture/Config;->other:Z") },
            fixture().also { it.replaceInstruction(2, "const/4 v1, 0x1") },
            fixture(registers = 4),
        )
        variants.forEach { method ->
            val before = method.appInterfaceCanonical(0, 4)
            assertFailsWith<IllegalArgumentException> { method.prepareWeatherGate(spec) }
            assertEquals(before, method.appInterfaceCanonical(0, 4))
        }
    }

    @Test
    fun `matching newly recorded hash does not permit a non boolean field`() {
        val method = fixture().also {
            it.replaceInstruction(3, "iget-object v0, v1, Lfixture/Config;->enabled:Ljava/lang/Boolean;")
        }
        val changed = spec.copy(
            guard = spec.guard.copy(sha256 = method.appInterfaceHash(0, 4)),
            field = "Lfixture/Config;->enabled:Ljava/lang/Boolean;",
        )
        assertFailsWith<IllegalArgumentException> { method.prepareWeatherGate(changed) }
        assertEquals(Opcode.IGET_OBJECT, method.implementation!!.instructions.elementAt(3).opcode)
    }

    @Test
    fun `a changed companion gate fails a complete preparation without editing the first`() {
        val first = fixture()
        val second = fixture().also { it.replaceInstruction(3, "const/4 v0, 0x1") }
        val before = first.appInterfaceCanonical(0, 4)
        assertFailsWith<IllegalArgumentException> {
            // The production patch uses the same validate-all-then-edit order.
            val prepared = listOf(first, second).map { it to it.prepareWeatherGate(spec) }
            prepared.forEach { (method, register) -> method.replaceInstruction(spec.index, intConstant(register)) }
        }
        assertEquals(before, first.appInterfaceCanonical(0, 4))
    }
}
