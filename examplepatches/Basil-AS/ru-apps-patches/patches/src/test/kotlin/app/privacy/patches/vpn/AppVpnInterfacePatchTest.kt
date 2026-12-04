package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.*

class AppVpnInterfacePatchTest {
    private val comparison = "Lfixture/Strings;->contains(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z"
    private val spec = AppInterfaceFingerprint(
        "Lfixture/Detector;->detect()Z", 0, 6,
        // Independently computed from the documented canonical text with Python hashlib.
        "07ed6100dd3cdcffc10daa54c5a8a60c011de55f22f4dd5e32b5d2769fdea630",
        comparison, listOf(4),
    )

    /** Original synthetic fixture, not copied application code. */
    private fun fixture(registers: Int = 3) = MutableMethod(ImmutableMethod(
        "Lfixture/Detector;", "detect", emptyList(), "Z", 9,
        emptySet(), emptySet(), ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    )).also { method ->
        method.addInstructions(0, """
            invoke-virtual {v0}, Ljava/net/NetworkInterface;->getName()Ljava/lang/String;
            move-result-object v0
            const-string v1, "tun"
            const/4 v2, 0x0
            invoke-static {v0, v1, v2}, $comparison
            move-result v0
            return v0
        """.trimIndent())
    }

    @Test
    fun `canonical encoding matches independent expected digest`() {
        assertEquals(spec.sha256, fixture().appInterfaceHash(0, 6))
    }

    @Test
    fun `verified comparison changes only its result instruction`() {
        val method = fixture()
        val before = method.implementation!!.instructions.toList()
        val edits = method.prepareAppInterfaceEdits(spec)
        assertEquals(listOf(5 to 0), edits)
        assertEquals(Opcode.MOVE_RESULT, method.implementation!!.instructions.elementAt(5).opcode)
        edits.forEach { (index, register) -> method.replaceInstruction(index, intConstant(register)) }
        val after = method.implementation!!.instructions.toList()
        assertEquals(before.size, after.size)
        before.indices.filter { it != 5 }.forEach { assertSame(before[it], after[it]) }
        assertEquals(Opcode.CONST_4, after[5].opcode)
        assertEquals(3, method.implementation!!.registerCount)
    }

    @Test
    fun `changed literal receiver signature or register count fails before mutation`() {
        val variants = listOf(
            fixture().also { it.replaceInstruction(2, "const-string v1, \"wifi\"") },
            fixture().also { it.replaceInstruction(4, "invoke-static {v2, v1, v0}, $comparison") },
            fixture().also { it.replaceInstruction(0, "invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;") },
            fixture(registers = 4),
        )
        variants.forEach { method ->
            val before = method.appInterfaceCanonical(0, 6)
            assertFailsWith<IllegalArgumentException> { method.prepareAppInterfaceEdits(spec) }
            assertEquals(before, method.appInterfaceCanonical(0, 6))
        }
    }

    @Test
    fun `incorrect comparison count or target signature fails despite matching hash`() {
        assertFailsWith<IllegalArgumentException> { fixture().prepareAppInterfaceEdits(spec.copy(callIndices = emptyList())) }
        assertFailsWith<IllegalArgumentException> { fixture().prepareAppInterfaceEdits(spec.copy(comparison = "Lother;->x()Z")) }
        assertFailsWith<IllegalArgumentException> { fixture().prepareAppInterfaceEdits(spec.copy(descriptor = "Lfixture/Other;->detect()Z")) }
    }

    @Test
    fun `missing boolean result fails even with a newly computed content hash`() {
        val method = fixture().also { it.replaceInstruction(5, "nop") }
        val changed = spec.copy(sha256 = method.appInterfaceHash(0, 6))
        assertFailsWith<IllegalArgumentException> { method.prepareAppInterfaceEdits(changed) }
    }

    @Test
    fun `scope boundaries and instruction counts are guarded`() {
        assertFailsWith<IllegalArgumentException> { fixture().appInterfaceHash(-1, 6) }
        assertFailsWith<IllegalArgumentException> { fixture().appInterfaceHash(0, 7) }
        val method = fixture().also { it.addInstructions(0, "nop") }
        assertFailsWith<IllegalArgumentException> { method.prepareAppInterfaceEdits(spec) }
    }

    private val constantSpec = AppInterfaceFingerprint(
        "Lfixture/Detector;->detect()Z", 0, 9,
        // Independent canonical text/hash; includes both conditional destinations.
        "9dae9266efc76b7e66080b32a1af5dbb22db3fe534842658baf3c413c233e0e1",
        trueResultIndices = listOf(8),
    )

    private fun constantFixture() = MutableMethod(ImmutableMethod(
        "Lfixture/Detector;", "detect", emptyList(), "Z", 9,
        emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
    )).also { method ->
        method.addInstructions(0, """
            const/4 v0, 0x0
            const-string v1, "tun0"
            invoke-static {v1}, Ljava/net/NetworkInterface;->getByName(Ljava/lang/String;)Ljava/net/NetworkInterface;
            move-result-object v1
            if-eqz v1, :done
            invoke-virtual {v1}, Ljava/net/NetworkInterface;->isUp()Z
            move-result v1
            if-eqz v1, :done
            const/4 v0, 0x1
            :done
            return v0
        """.trimIndent())
    }

    @Test
    fun `true result replacement preserves lookup isUp and both branch labels`() {
        val method = constantFixture()
        assertEquals(constantSpec.sha256, method.appInterfaceHash(0, 9))
        val before = method.implementation!!.instructions.toList()
        val branchLabels = listOf(4, 7).map { (before[it] as BuilderOffsetInstruction).target }
        val edits = method.prepareAppInterfaceEdits(constantSpec)
        assertEquals(listOf(8 to 0), edits)
        edits.forEach { (index, register) -> method.replaceInstruction(index, intConstant(register)) }
        val after = method.implementation!!.instructions.toList()
        before.indices.filter { it != 8 }.forEach { assertSame(before[it], after[it]) }
        assertEquals(0L, (after[8] as WideLiteralInstruction).wideLiteral)
        assertEquals(branchLabels, listOf(4, 7).map { (after[it] as BuilderOffsetInstruction).target })
        assertEquals(2, method.implementation!!.registerCount)
    }

    @Test
    fun `true result edits reject wrong literals and duplicate locations`() {
        val wrongValue = constantFixture().also { it.replaceInstruction(8, "const/4 v0, 0x2") }
        assertFailsWith<IllegalArgumentException> {
            wrongValue.prepareAppInterfaceEdits(constantSpec.copy(sha256 = wrongValue.appInterfaceHash(0, 9)))
        }
        assertFailsWith<IllegalArgumentException> {
            constantFixture().prepareAppInterfaceEdits(constantSpec.copy(trueResultIndices = listOf(8, 8)))
        }
        assertFailsWith<IllegalArgumentException> {
            constantFixture().prepareAppInterfaceEdits(constantSpec.copy(trueResultIndices = listOf(0)))
        }
    }

    @Test
    fun `changing target interface fails without altering the method`() {
        val method = constantFixture().also { it.replaceInstruction(1, "const-string v1, \"wlan0\"") }
        val before = method.appInterfaceCanonical(0, 9)
        assertFailsWith<IllegalArgumentException> { method.prepareAppInterfaceEdits(constantSpec) }
        assertEquals(before, method.appInterfaceCanonical(0, 9))
    }
}
