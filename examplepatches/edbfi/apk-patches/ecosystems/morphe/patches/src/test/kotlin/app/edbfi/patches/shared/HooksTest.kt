// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HooksTest {
    /** A static `(String)String` with [locals] local registers; a branch lands on instruction 4, its return. */
    private fun method(locals: Int = 1): MutableMethod = newMethod(
        "LApp;",
        "text",
        listOf("Ljava/lang/String;"),
        "Ljava/lang/String;",
        AccessFlags.STATIC.value,
        locals,
        """
            if-eqz p0, :end
            invoke-static { }, LApp;->other()Ljava/lang/String;
            move-result-object p0
            nop
            :end
            return-object p0
        """,
    )

    private fun MutableMethod.opcodes() = instructions.map { it.opcode }

    @Test
    fun `inserts put their code before the instruction named`() {
        val method = method()
        method.insert(3, "if-nez p0, :original\nreturn-object p0")
        method.insert(0, "const/4 v0, 0x0", locals = 1)
        val expected = listOf(
            Opcode.CONST_4,
            Opcode.IF_EQZ,
            Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT_OBJECT,
            Opcode.IF_NEZ,
            Opcode.RETURN_OBJECT,
            Opcode.NOP,
            Opcode.RETURN_OBJECT,
        )
        assertEquals(expected, method.opcodes())
    }

    @Test
    fun `an insert refuses a place branches or results skip`() {
        val method = method()
        assertFailsWith<PatchException> { method.insert(4, "nop") }
        assertFailsWith<PatchException> { method.insert(2, "nop") }
        assertFailsWith<PatchException> { method.insertOnEveryPath(2, "nop") }
        assertEquals(method().opcodes(), method.opcodes())
    }

    @Test
    fun `a rewrite counts the literals it takes, unchanged ones too, before it changes any`() {
        val method = newMethod("LApp;", "url", emptyList(), "V", AccessFlags.STATIC.value, locals = 1, "const-string v0, \"a\"\nconst-string v0, \"b\"\nreturn-void")
        fun literals() = method.instructions.mapNotNull { it.string }
        assertFailsWith<PatchException> { method.rewriteStrings(1, "letters") { "c" } }
        assertEquals(listOf("a", "b"), literals())
        assertEquals(1, method.rewriteStrings { if (it == "a") "a" else null })
        method.rewriteStrings(2, "letters") { "c" }
        assertEquals(listOf("c", "c"), literals())
    }

    @Test
    fun `an insert on every path runs for branches too`() {
        val method = method()
        method.insertOnEveryPath(4, "const/4 p0, 0x0")
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), method.opcodes().takeLast(2))
        assertFailsWith<PatchException> { method.checkNoBranchTo(4) }
        method.checkNoBranchTo(5)
    }

    @Test
    fun `an insert refuses registers the method lacks or the code can't name`() {
        assertFailsWith<PatchException> { method(locals = 1).insert(0, "const/4 v1, 0x0", locals = 2) }
        val call = "invoke-static { p0 }, LApp;->hook(Ljava/lang/String;)V"
        method(locals = 15).insert(0, call)
        // p0 is v16 here, which the call can't name and Morphe would copy to another register.
        assertFailsWith<PatchException> { method(locals = 16).insert(0, call) }
    }

    @Test
    fun `an insert refuses registers past the method's own`() {
        newMethod("LApp;", "none", emptyList(), "V", AccessFlags.STATIC.value, locals = 0, "return-void")
        // Two registers: v0 and p0, v1. The wide pair would take v1 and v2, the range v1 and v2.
        val method = method(locals = 1)
        for (code in listOf("const/4 v2, 0x0", "const-wide/16 v1, 0x0", "return-wide v1", "invoke-static/range { v1 .. v2 }, LApp;->two(II)V")) {
            assertFailsWith<PatchException> { method.insert(0, code) }
        }
    }

    @Test
    fun `a second patch's insert at one place runs first`() {
        val method = method()
        method.insert(0, "if-nez p0, :original\nreturn-object p0")
        method.insert(0, "const/4 v0, 0x0", locals = 1)
        assertEquals(listOf(Opcode.CONST_4, Opcode.IF_NEZ, Opcode.RETURN_OBJECT, Opcode.IF_EQZ), method.opcodes().take(4))
    }

    @Test
    fun `a call of an extension method must be static and pass its parameters`() {
        val call = { code: String -> code.toInstructions(method()).single().let { it.fitsStatic(it.getReference<MethodReference>()!!) } }
        assertTrue(call("invoke-static { p0 }, LApp;->hook(Ljava/lang/String;)V"))
        assertTrue(call("invoke-static/range { v0 .. v1 }, LApp;->hook(J)V"))
        assertFalse(call("invoke-static { p0 }, LApp;->hook(J)V"))
        assertFalse(call("invoke-virtual { p0 }, LApp;->hook()V"))
    }

    @Test
    fun `an extension method must have the signature named`() {
        val methods = listOf(method())
        methods.named("LApp;->text(Ljava/lang/String;)Ljava/lang/String;", AccessFlags.STATIC)
        assertFailsWith<PatchException> { methods.named("LApp;->text(Ljava/lang/Object;)Ljava/lang/String;", AccessFlags.STATIC) }
        assertFailsWith<PatchException> { methods.named("LApp;->text(Ljava/lang/String;)Ljava/lang/String;", AccessFlags.PUBLIC, AccessFlags.STATIC) }
    }
}
