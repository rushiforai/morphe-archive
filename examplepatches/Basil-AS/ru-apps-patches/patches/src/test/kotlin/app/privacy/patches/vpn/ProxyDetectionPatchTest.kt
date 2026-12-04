package app.privacy.patches.vpn

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.*

class ProxyDetectionPatchTest {
    private val text = "Ljava/lang/String;"
    private val system = "Ljava/lang/System;"
    private val end = ImmutableInstruction10x(Opcode.RETURN_VOID)

    private fun method(body: List<Instruction>, registers: Int = 16) = MutableMethod(ImmutableMethod(
        "Ltest/ProxyChecks;", "probe", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), ImmutableMethodImplementation(registers, body, emptyList(), emptyList()),
    ))

    private fun literal(register: Int, value: String) =
        ImmutableInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value))

    private fun call(
        args: List<Int> = listOf(0), owner: String = system, name: String = "getProperty",
        parameters: List<String> = listOf(text), result: String = text,
        opcode: Opcode = Opcode.INVOKE_STATIC,
    ): Instruction {
        val words = args + List(5 - args.size) { 0 }
        return ImmutableInstruction35c(opcode, args.size, words[0], words[1], words[2], words[3], words[4],
            ImmutableMethodReference(owner, name, parameters, result))
    }

    @Test
    fun `exact proxy argument changes only its result and preserves the original call`() {
        for (key in listOf("http.proxyHost", "http.proxyPort", "https.proxyHost", "https.proxyPort", "socksProxyHost", "socksProxyPort")) {
            val target = method(listOf(literal(0, key), call(), ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end))
            val before = target.implementation!!.instructions.toList()
            val edits = target.proxyPropertyEdits()
            assertEquals(listOf(2 to 2), edits)
            target.applyProxyPropertyEdits(edits)
            val after = target.implementation!!.instructions.toList()
            assertEquals(before.size, after.size)
            for (index in listOf(0, 1, 3)) assertSame(before[index], after[index])
            assertEquals(Opcode.CONST_4, after[2].opcode)
            assertEquals(0, (after[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(16, target.implementation!!.registerCount)
        }
    }

    @Test
    fun `nearby proxy literal cannot erase an unrelated property read`() {
        val target = method(listOf(
            literal(0, "http.proxyHost"), literal(1, "java.version"), call(args = listOf(1)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end,
        ))
        // The previous six-instruction proximity scan matched v0 even though the
        // invoked argument is v1. A null result can break version parsing callers.
        assertTrue(target.proxyPropertyEdits().isEmpty())
    }

    @Test
    fun `overwritten argument does not retain an earlier proxy key`() {
        val replacements = listOf<Instruction>(
            literal(0, "java.version"),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference("Ltest/Config;", "key", text)),
            ImmutableInstruction12x(Opcode.MOVE_OBJECT, 0, 1),
        )
        for (replacement in replacements) {
            val target = method(listOf(literal(0, "http.proxyHost"), replacement, call(),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end))
            assertTrue(target.proxyPropertyEdits().isEmpty())
        }
    }

    @Test
    fun `copied proxy key survives source overwrite and range arguments above byte registers`() {
        val target = method(listOf(
            literal(1, "https.proxyHost"),
            ImmutableInstruction32x(Opcode.MOVE_OBJECT_16, 300, 1),
            literal(1, "java.version"),
            ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 300, 1,
                ImmutableMethodReference(system, "getProperty", listOf(text), text)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 20), end,
        ), registers = 301)
        assertEquals(listOf(4 to 20), target.proxyPropertyEdits())
        target.applyProxyPropertyEdits(target.proxyPropertyEdits())
        val code = target.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[3].opcode)
        assertEquals(listOf(300), code[3].invokeRegisters())
        assertEquals(Opcode.CONST_16, code[4].opcode)
        assertEquals(20, (code[4] as OneRegisterInstruction).registerA)
        assertEquals(301, target.implementation!!.registerCount)
    }

    @Test
    fun `branch join cannot inherit a literal skipped by another path`() {
        val target = method(listOf(
            literal(0, "java.version"),
            ImmutableInstruction10t(Opcode.GOTO, 3),
            literal(0, "http.proxyHost"),
            call(), ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end,
        ))
        assertTrue(target.proxyPropertyEdits().isEmpty())
    }

    @Test
    fun `only the static single string System getter is eligible`() {
        val otherCalls = listOf(
            call(owner = "Ltest/Properties;"),
            call(name = "getenv"),
            call(args = listOf(0, 1), parameters = listOf(text, text)),
            call(parameters = listOf("Ljava/lang/Object;")),
            call(result = "Ljava/lang/Object;"),
            call(opcode = Opcode.INVOKE_VIRTUAL),
        )
        for (other in otherCalls) {
            val target = method(listOf(literal(0, "http.proxyHost"), other,
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end))
            assertTrue(target.proxyPropertyEdits().isEmpty())
        }
    }

    @Test
    fun `unknown or differently cased keys are preserved`() {
        for (key in listOf("HTTP.proxyHost", "os.name", "proxyHost", "my.http.proxyHost")) {
            val target = method(listOf(literal(0, key), call(),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end))
            assertTrue(target.proxyPropertyEdits().isEmpty())
        }
        assertTrue(method(listOf(call(), ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), end))
            .proxyPropertyEdits().isEmpty())
    }

    @Test
    fun `discarded or nonobject results are not overwritten`() {
        assertTrue(method(listOf(literal(0, "http.proxyHost"), call(), end)).proxyPropertyEdits().isEmpty())
        assertTrue(method(listOf(literal(0, "http.proxyHost"), call(),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 2), end)).proxyPropertyEdits().isEmpty())
    }
}
