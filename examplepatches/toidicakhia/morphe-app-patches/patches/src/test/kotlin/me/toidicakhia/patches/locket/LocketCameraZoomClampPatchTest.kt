package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.camera.patchCameraSetZoomRatio
import me.toidicakhia.patches.locket.camera.patchZoomControllerInit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class LocketCameraZoomClampPatchTest {

    private fun wrapMethod(method: ImmutableMethod) =
        ImmutableClassDef(
            method.definingClass,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(method),
        ).toMutable().methods.single()

    @Test
    fun `patchCameraSetZoomRatio null-checks state field and supports high register counts`() {
        // 16 locals + 2 param regs (p0=v16, p1=v17) => total 18 registers
        val method = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "e",
                listOf(ImmutableMethodParameter("F", null, "ratio")),
                "Lg99;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(18),
            )
        ).apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        }

        patchCameraSetZoomRatio(method)

        val insns = method.instructions.toList()
        val moveP0 = insns[0] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)
        assertEquals(0, moveP0.registerA)
        assertEquals(16, moveP0.registerB, "Must read p0 (v16) into v0")

        val getState = insns[1] as TwoRegisterInstruction
        assertEquals(Opcode.IGET_OBJECT, insns[1].opcode)
        assertEquals(2, getState.registerA)
        assertEquals(0, getState.registerB)
        assertEquals("Lj12;->i:Lz4h;", (insns[1] as ReferenceInstruction).reference.toString())

        val nullCheck = insns[2] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(2, (insns[2] as OneRegisterInstruction).registerA, "Must null-check Lj12;->i before reading fields")
        assertEquals(10, nullCheck.target.location.index, "Null branch must jump to :skip_clamp nop")
        assertEquals(Opcode.NOP, insns[10].opcode)

        val getMin = insns[3] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[3].opcode)
        assertEquals(1, getMin.registerA)
        assertEquals(2, getMin.registerB)
        assertEquals("Lz4h;->d:F", (insns[3] as ReferenceInstruction).reference.toString())

        val getMax = insns[4] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[4].opcode)
        assertEquals(2, getMax.registerA)
        assertEquals(2, getMax.registerB)
        assertEquals("Lz4h;->e:F", (insns[4] as ReferenceInstruction).reference.toString())

        val captureActive = insns[5] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[5].opcode)
        assertEquals(0, captureActive.startRegister)
        assertEquals(3, captureActive.registerCount)
        assertTrue((insns[5] as ReferenceInstruction).reference.toString().endsWith("->captureActive(Ljava/lang/Object;FF)V"))

        val moveP1 = insns[6] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_FROM16, insns[6].opcode)
        assertEquals(0, moveP1.registerA)
        assertEquals(17, moveP1.registerB, "Must read p1 (v17) into v0")

        val clampRatio = insns[7] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[7].opcode)
        assertEquals(0, clampRatio.startRegister)
        assertEquals(3, clampRatio.registerCount)
        assertTrue((insns[7] as ReferenceInstruction).reference.toString().endsWith("->clampRatio(FFF)F"))

        assertEquals(Opcode.MOVE_RESULT, insns[8].opcode)
        assertEquals(0, (insns[8] as OneRegisterInstruction).registerA)

        val writeBackP1 = insns[9] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_16, insns[9].opcode)
        assertEquals(17, writeBackP1.registerA, "High-register path must write back p1 (v17) with move/16")
        assertEquals(0, writeBackP1.registerB, "High-register path must read clamped ratio from v0")
    }

    @Test
    fun `patchCameraSetZoomRatio handles 2-local methods and rejects fewer than 2 locals`() {
        val twoLocals = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "e",
                listOf(ImmutableMethodParameter("F", null, "ratio")),
                "Lg99;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(4), // 2 locals + p0(v2), p1(v3)
            )
        ).apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        }
        patchCameraSetZoomRatio(twoLocals)
        val insns = twoLocals.instructions.toList()
        val getState = insns[0] as TwoRegisterInstruction
        assertEquals(Opcode.IGET_OBJECT, insns[0].opcode)
        assertEquals(0, getState.registerA)
        assertEquals(2, getState.registerB)

        val nullCheck = insns[1] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, insns[1].opcode)
        assertEquals(0, (insns[1] as OneRegisterInstruction).registerA)
        assertEquals(7, nullCheck.target.location.index)
        assertEquals(Opcode.NOP, insns[7].opcode)

        val getMax = insns[2] as TwoRegisterInstruction
        assertEquals(1, getMax.registerA)
        assertEquals(0, getMax.registerB)
        assertEquals("Lz4h;->e:F", (insns[2] as ReferenceInstruction).reference.toString())

        val getMin = insns[3] as TwoRegisterInstruction
        assertEquals(0, getMin.registerA)
        assertEquals(0, getMin.registerB)
        assertEquals("Lz4h;->d:F", (insns[3] as ReferenceInstruction).reference.toString())

        val captureActive = insns[4] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, insns[4].opcode)
        assertEquals(3, captureActive.registerCount)
        assertEquals(2, captureActive.registerC)
        assertEquals(0, captureActive.registerD)
        assertEquals(1, captureActive.registerE)

        val clampRatio = insns[5] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, insns[5].opcode)
        assertEquals(3, clampRatio.registerCount)
        assertEquals(3, clampRatio.registerC)
        assertEquals(0, clampRatio.registerD)
        assertEquals(1, clampRatio.registerE)

        assertEquals(Opcode.MOVE_RESULT, insns[6].opcode)
        assertEquals(3, (insns[6] as OneRegisterInstruction).registerA)

        val oneLocal = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "e",
                listOf(ImmutableMethodParameter("F", null, "ratio")),
                "Lg99;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(3), // 1 local + 2 params
            )
        ).apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        }
        assertFailsWith<PatchException> { patchCameraSetZoomRatio(oneLocal) }
    }

    @Test
    fun `patchZoomControllerInit null-checks p8 before return-void even when p8 is v16+`() {
        // 13 object params + this = 14 param regs; 10 locals => p0=v10, p8=v18 (>= 16)
        val params = List(13) { i -> ImmutableMethodParameter("Ljava/lang/Object;", null, "a$i") }
        val ctor = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "<init>",
                params,
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                MutableMethodImplementation(24),
            )
        ).apply {
            addInstructions(0, "return-void")
        }

        patchZoomControllerInit(ctor)

        val insns = ctor.instructions.toList()
        val moveP8 = insns[0] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)
        assertEquals(0, moveP8.registerA)
        assertEquals(18, moveP8.registerB, "Must read p8 (v18) into v0")

        val nullCheck = insns[1] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, insns[1].opcode)
        assertEquals(0, (insns[1] as OneRegisterInstruction).registerA, "Must null-check p8 before reading Lz4h;->d")
        assertEquals(6, nullCheck.target.location.index, "Null branch must jump to :skip_cap nop")
        assertEquals(Opcode.NOP, insns[6].opcode)

        val getMin = insns[2] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[2].opcode)
        assertEquals(1, getMin.registerA)
        assertEquals(0, getMin.registerB)
        assertEquals("Lz4h;->d:F", (insns[2] as ReferenceInstruction).reference.toString())

        val getMax = insns[3] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[3].opcode)
        assertEquals(2, getMax.registerA)
        assertEquals(0, getMax.registerB)
        assertEquals("Lz4h;->e:F", (insns[3] as ReferenceInstruction).reference.toString())

        val moveP0 = insns[4] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[4].opcode)
        assertEquals(0, moveP0.registerA)
        assertEquals(10, moveP0.registerB, "Must read p0 (v10) into v0")

        val capture = insns[5] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[5].opcode)
        assertEquals(0, capture.startRegister)
        assertEquals(3, capture.registerCount)
        assertTrue((insns[5] as ReferenceInstruction).reference.toString().endsWith("->capture(Ljava/lang/Object;FF)V"))

        assertEquals(Opcode.RETURN_VOID, insns[7].opcode)
        assertEquals(8, insns.size)
    }

    @Test
    fun `patchZoomControllerInit uses parameter scratch registers when there are fewer than 3 locals`() {
        val params = List(13) { i -> ImmutableMethodParameter("Ljava/lang/Object;", null, "a$i") }
        val ctor = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "<init>",
                params,
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                MutableMethodImplementation(14), // 0 locals + 14 param regs: p0=v0, p8=v8
            )
        ).apply {
            addInstructions(0, "return-void")
        }

        patchZoomControllerInit(ctor)

        val insns = ctor.instructions.toList()
        val scratchBase = 11 // last three parameter registers: v11..v13
        val moveP8 = insns[0] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)
        assertEquals(scratchBase, moveP8.registerA)
        assertEquals(8, moveP8.registerB, "Must read p8 (v8) into v11")

        val nullCheck = insns[1] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, insns[1].opcode)
        assertEquals(scratchBase, (insns[1] as OneRegisterInstruction).registerA)
        assertEquals(6, nullCheck.target.location.index)
        assertEquals(Opcode.NOP, insns[6].opcode)

        val getMin = insns[2] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[2].opcode)
        assertEquals(scratchBase + 1, getMin.registerA)
        assertEquals(scratchBase, getMin.registerB)
        assertEquals("Lz4h;->d:F", (insns[2] as ReferenceInstruction).reference.toString())

        val getMax = insns[3] as TwoRegisterInstruction
        assertEquals(Opcode.IGET, insns[3].opcode)
        assertEquals(scratchBase + 2, getMax.registerA)
        assertEquals(scratchBase, getMax.registerB)
        assertEquals("Lz4h;->e:F", (insns[3] as ReferenceInstruction).reference.toString())

        val moveP0 = insns[4] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[4].opcode)
        assertEquals(scratchBase, moveP0.registerA)
        assertEquals(0, moveP0.registerB, "Must read p0 (v0) into the scratch base after reading p8 fields")

        val capture = insns[5] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[5].opcode)
        assertEquals(scratchBase, capture.startRegister)
        assertEquals(3, capture.registerCount)
        assertTrue((insns[5] as ReferenceInstruction).reference.toString().endsWith("->capture(Ljava/lang/Object;FF)V"))

        assertEquals(Opcode.RETURN_VOID, insns[7].opcode)
        assertEquals(8, insns.size)
    }

    @Test
    fun `patchZoomControllerInit throws PatchException when return-void is missing`() {
        val params = List(13) { i -> ImmutableMethodParameter("Ljava/lang/Object;", null, "a$i") }
        val noReturn = wrapMethod(
            ImmutableMethod(
                "Lj12;",
                "<init>",
                params,
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                MutableMethodImplementation(17), // 3 locals + 14 params
            )
        ).apply {
            addInstructions(0, "nop")
        }
        assertFailsWith<PatchException> { patchZoomControllerInit(noReturn) }
    }

    @Test
    fun `extractArgRegister supports 35c and 3rc invokes and throws PatchException otherwise`() {
        val fiveArgRef = ImmutableMethodReference("Lfoo;", "bar", listOf("I", "I", "I", "I", "I"), "V")
        val fiveReg = BuilderInstruction35c(Opcode.INVOKE_STATIC, 5, 2, 5, 9, 11, 14, fiveArgRef)
        assertEquals(2, extractArgRegister(fiveReg, 0, "test"))
        assertEquals(5, extractArgRegister(fiveReg, 1, "test"))
        assertEquals(9, extractArgRegister(fiveReg, 2, "test"))
        assertEquals(11, extractArgRegister(fiveReg, 3, "test"))
        assertEquals(14, extractArgRegister(fiveReg, 4, "test"))
        assertFailsWith<PatchException> { extractArgRegister(fiveReg, -1, "test") }
        assertFailsWith<PatchException> { extractArgRegister(fiveReg, 5, "test") }

        val threeArgRef = ImmutableMethodReference("Lfoo;", "baz", listOf("I", "I", "I"), "V")
        val threeReg = BuilderInstruction35c(Opcode.INVOKE_STATIC, 3, 2, 5, 9, 0, 0, threeArgRef)
        assertFailsWith<PatchException> { extractArgRegister(threeReg, 3, "test") }

        val rangeReg = BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 18, 3, threeArgRef)
        assertEquals(18, extractArgRegister(rangeReg, 0, "test"))
        assertEquals(19, extractArgRegister(rangeReg, 1, "test"))
        assertEquals(20, extractArgRegister(rangeReg, 2, "test"))
        assertFailsWith<PatchException> { extractArgRegister(rangeReg, -1, "test") }
        assertFailsWith<PatchException> { extractArgRegister(rangeReg, 3, "test") }

        val other = BuilderInstruction10x(Opcode.NOP)
        assertFailsWith<PatchException> { extractArgRegister(other, 0, "test") }
    }

    @Test
    fun `requireLocalRegisters accounts for static vs instance and wide J or D parameters`() {
        val mixedParams = listOf(
            ImmutableMethodParameter("I", null, "a"),
            ImmutableMethodParameter("J", null, "b"),
            ImmutableMethodParameter("D", null, "c"),
            ImmutableMethodParameter("Ljava/lang/String;", null, "d"),
        )
        // Instance: this(1) + I(1) + J(2) + D(2) + String(1) = 7 param registers
        val instanceMethod = wrapMethod(
            ImmutableMethod(
                "Lfoo;",
                "inst",
                mixedParams,
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(10),
            )
        )
        assertEquals(3, requireLocalRegisters(instanceMethod, 3, "instance test"))
        assertFailsWith<PatchException> { requireLocalRegisters(instanceMethod, 4, "instance test") }

        // Static: I(1) + J(2) + D(2) + String(1) = 6 param registers
        val staticMethod = wrapMethod(
            ImmutableMethod(
                "Lfoo;",
                "stat",
                mixedParams,
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(10),
            )
        )
        assertEquals(4, requireLocalRegisters(staticMethod, 4, "static test"))
        assertFailsWith<PatchException> { requireLocalRegisters(staticMethod, 5, "static test") }

        // Abstract method (no implementation)
        val noImpl = ImmutableMethod(
            "Lfoo;",
            "abs",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value,
            null,
            null,
            null,
        )
        assertFailsWith<PatchException> { requireLocalRegisters(noImpl, 0, "abstract test") }
    }

    @Test
    fun `lastReturnVoidIndex returns last return-void index and fails when absent`() {
        val multiReturn = wrapMethod(
            ImmutableMethod(
                "Lfoo;",
                "multi",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            )
        ).apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    if-eqz v0, :second
                    return-void
                    :second
                    nop
                    return-void
                """.trimIndent(),
            )
        }
        assertEquals(4, lastReturnVoidIndex(multiReturn, "multi"))

        val noReturn = wrapMethod(
            ImmutableMethod(
                "Lfoo;",
                "none",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(1),
            )
        ).apply {
            addInstructions(0, "nop")
        }
        assertFailsWith<PatchException> { lastReturnVoidIndex(noReturn, "none") }

        val noImpl = wrapMethod(
            ImmutableMethod(
                "Lfoo;",
                "abs",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value,
                null,
                null,
                null,
            )
        )
        assertFailsWith<PatchException> { lastReturnVoidIndex(noImpl, "abs") }
    }
}
