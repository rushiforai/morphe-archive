package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class ReturnSpringEditsTest {
    private val list = ReturnSpringEdits.listType
    private val spring = ReturnSpringEdits.springType

    private fun method(owner: String, name: String, parameters: List<String> = emptyList(), registers: Int = 5): Method =
        ImmutableMethod(
            owner, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, "V", 1, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                registers, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList(),
            ),
        )

    private fun type(name: String, methods: List<Method>, fields: List<Pair<String, String>> = emptyList()) = ImmutableClassDef(
        name, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(),
        fields.map { (field, type) -> ImmutableField(name, field, type, 1, null, emptyList(), emptySet()) }, methods,
    )

    private val goodField = ReturnSpringEdits.springField to spring
    private val goodSpring = type(spring, listOf(method(spring, ReturnSpringEdits.cancelMethod)))
    private val drag = method(list, "setOverscroll", listOf("I"))
    private val setter = method(list, "setOverscroll", listOf("F"))

    private fun instructions(type: MutableClass, parameter: String): List<Instruction> = type.methods.single {
        it.name == "setOverscroll" && it.parameterTypes.map(CharSequence::toString) == listOf(parameter)
    }.implementation!!.instructions.toList()

    private fun assertCancelsFirst(type: MutableClass) {
        val (get, cancel) = instructions(type, "I")
        val registers = type.methods.single {
            it.name == "setOverscroll" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        }.implementation!!.registerCount
        assertEquals(Opcode.IGET_OBJECT, get.opcode)
        get as TwoRegisterInstruction
        assertEquals(0 to registers - 2, get.registerA to get.registerB)
        val field = (get as ReferenceInstruction).reference as FieldReference
        assertEquals(listOf(list, ReturnSpringEdits.springField, spring), listOf(field.definingClass, field.name, field.type))
        assertEquals(Opcode.INVOKE_VIRTUAL, cancel.opcode)
        assertEquals(1 to 0, (cancel as FiveRegisterInstruction).run { registerCount to registerC })
        val call = (cancel as ReferenceInstruction).reference as MethodReference
        assertEquals(listOf(spring, ReturnSpringEdits.cancelMethod, "V"), listOf(call.definingClass, call.name, call.returnType))
        assertTrue(call.parameterTypes.isEmpty())
    }

    private fun apply(target: MutableClass, springs: ClassDef? = goodSpring) =
        ReturnSpringEdits.apply({ target }, { name -> springs?.takeIf { it.type == name } })

    @Test
    fun `a drag first cancels the return spring and nothing else changes`() {
        val target = MutableClass(type(list, listOf(drag, setter), listOf(goodField)))
        val (before, setterBefore) = instructions(target, "I") to instructions(target, "F")
        apply(target)
        assertCancelsFirst(target)
        assertEquals(before, instructions(target, "I").drop(2))
        assertEquals(setterBefore, instructions(target, "F"))
    }

    @Test
    fun `unexpected or already patched classes are rejected unchanged`() {
        val good = type(list, listOf(drag, setter), listOf(goodField))
        val patched = MutableClass(good).also { apply(it) }
        val cases = listOf(
            MutableClass(type("$list-", listOf(drag), listOf(goodField))) to goodSpring,
            MutableClass(type(list, listOf(drag))) to goodSpring,
            MutableClass(type(list, listOf(drag), listOf(goodField.first to "I"))) to goodSpring,
            MutableClass(type(list, listOf(method(list, "setOverscroll", listOf("I"), registers = 2)), listOf(goodField))) to goodSpring,
            MutableClass(good) to null,
            MutableClass(good) to type(spring, listOf(method(spring, "other"))),
            patched to goodSpring,
        )
        for ((index, case) in cases.withIndex()) {
            val (target, springs) = case
            val before = instructions(target, "I")
            assertFailsWith<PatchException>("case $index") { apply(target, springs) }
            assertEquals(before, instructions(target, "I"))
        }
        assertFailsWith<PatchException> { apply(MutableClass(type(list, listOf(setter), listOf(goodField)))) }
    }

    @Test
    fun `integration - the drag of the original cancels the return spring`() {
        val path = System.getProperty("niagara.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set NIAGARA_TEST_ARCHIVE to the original APK")
        val dex = AppArchive(path!!).use { it.read("classes.dex") }
        val classes = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex)).classes
        val target = MutableClass(classes.single { it.type == list })
        val before = instructions(target, "I")
        ReturnSpringEdits.apply({ target }, { name -> classes.singleOrNull { it.type == name } })
        assertCancelsFirst(target)
        assertEquals(before, instructions(target, "I").drop(2))
        // Going home starts the same spring, and only that one.
        val home = classes.single { it.type == TouchLockoutEdits.homeActivityType }
        val used = home.methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.type == spring }.map { it.name }.toSet()
        assertEquals(setOf(ReturnSpringEdits.springField), used)
    }
}
