package me.toidicakhia.patches.util

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BytecodeExtensionsTest {

    private fun method(
        isStatic: Boolean,
        params: List<String>,
        registerCount: Int?,
    ) = ImmutableMethod(
        "Lcom/example/Target;",
        "sample",
        params.map { ImmutableMethodParameter(it, emptySet(), null) },
        "V",
        if (isStatic) AccessFlags.PUBLIC.value or AccessFlags.STATIC.value else AccessFlags.PUBLIC.value,
        emptySet(),
        emptySet(),
        registerCount?.let {
            ImmutableMethodImplementation(it, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null)
        },
    )

    @Test
    fun `parameterRegisterCount accounts for receiver and wide primitives`() {
        assertEquals(0, method(isStatic = true, params = emptyList(), registerCount = 1).parameterRegisterCount())
        assertEquals(1, method(isStatic = false, params = emptyList(), registerCount = 2).parameterRegisterCount())
        assertEquals(
            7,
            method(isStatic = false, params = listOf("I", "J", "D", "Ljava/lang/String;"), registerCount = 8)
                .parameterRegisterCount(),
        )
        assertEquals(
            4,
            method(isStatic = true, params = listOf("J", "Z", "Ljava/lang/Object;"), registerCount = 6)
                .parameterRegisterCount(),
        )
    }

    @Test
    fun `localRegisterCount helpers enforce implementation and minimum locals`() {
        val noImpl = method(isStatic = true, params = emptyList(), registerCount = null)
        assertNull(noImpl.localRegisterCountOrNull())
        assertFailsWith<PatchException> { noImpl.localRegisterCount() }
        assertFailsWith<PatchException> { noImpl.requireLocalRegisters(0, "test") }

        val target = method(isStatic = false, params = listOf("J"), registerCount = 5)
        assertEquals(2, target.localRegisterCountOrNull())
        assertEquals(2, target.localRegisterCount())
        assertEquals(2, target.requireLocalRegisters(2, "test"))
        assertFailsWith<PatchException> { target.requireLocalRegisters(3, "test") }
    }

    @Test
    fun `addPublicInstanceField is idempotent and applies extra access flags`() {
        val mutableClass = MutableClass(
            ImmutableClassDef(
                "Lcom/example/Holder;",
                AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        mutableClass.addPublicInstanceField("extraRef", "Ljava/lang/String;", AccessFlags.VOLATILE.value)
        mutableClass.addPublicInstanceField("extraRef", "I")

        val added = mutableClass.instanceFields.single { it.name == "extraRef" }
        assertEquals("Ljava/lang/String;", added.type)
        assertTrue(AccessFlags.PUBLIC.isSet(added.accessFlags))
        assertTrue(AccessFlags.VOLATILE.isSet(added.accessFlags))
        assertEquals(1, mutableClass.fields.count { it.name == "extraRef" })
    }

    @Test
    fun `referenceStringAt returns reference string or null safely`() {
        val insns = listOf(
            ImmutableInstruction10x(Opcode.NOP),
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("hello")),
        )
        assertNull(insns.referenceStringAt(-1))
        assertNull(insns.referenceStringAt(0))
        assertEquals("hello", insns.referenceStringAt(1))
        assertNull(insns.referenceStringAt(2))
    }
}
