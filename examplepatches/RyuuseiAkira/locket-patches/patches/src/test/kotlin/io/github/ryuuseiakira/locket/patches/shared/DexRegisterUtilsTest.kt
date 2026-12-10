// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexRegisterUtilsTest.kt
// Kotlin / JUnit 5 tests for DexRegisterUtils parameter liveness & return-hook register checks

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DexRegisterUtilsTest {

    private fun makeMutableMethod(
        paramTypes: List<String>,
        returnType: String,
        registerCount: Int,
        isStatic: Boolean = true,
        smali: String,
    ): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
        val flags = AccessFlags.PUBLIC.value or (if (isStatic) AccessFlags.STATIC.value else 0)
        val method = ImmutableMethod(
            "Lcom/example/Test;",
            "target",
            paramTypes.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            flags,
            null,
            null,
            MutableMethodImplementation(registerCount),
        ).toMutable()
        method.addInstructions(0, smali.trimIndent())
        return method
    }

    @Test
    fun `isParamIntact detects clobbered narrow and wide parameter halves`() {
        val method = makeMutableMethod(
            paramTypes = listOf("I", "J", "Ljava/lang/String;"),
            returnType = "V",
            registerCount = 5, // v0, p0 (I), p1+p2 (J), p3 (String)
            smali = """
                const/4 v0, 0x0
                add-int/2addr p2, v0
                return-void
            """,
        )
        assertTrue(method.isParamIntact(0))
        // `const-wide` would overwrite p1 & p2; here an instruction overwrites only high half p2, OR test const-wide:
        val wideClobbered = makeMutableMethod(
            paramTypes = listOf("I", "J", "Ljava/lang/String;"),
            returnType = "V",
            registerCount = 5,
            smali = """
                const-wide/16 p1, 0x0
                return-void
            """,
        )
        assertTrue(wideClobbered.isParamIntact(0))
        assertFalse(wideClobbered.isParamIntact(1))
        assertFalse(wideClobbered.isParamIntact(2))
        assertTrue(wideClobbered.isParamIntact(3))
    }

    @Test
    fun `hookBeforeAllReturns enforces intact params on non-void return opcodes including range syntax`() {
        val method = makeMutableMethod(
            paramTypes = listOf("Ljava/lang/Object;", "Ljava/lang/String;"),
            returnType = "Ljava/lang/Object;",
            registerCount = 3, // v0, p0, p1
            smali = """
                const/4 p1, 0x0
                return-object p0
            """,
        )

        // Referencing clobbered p1 in a non-void RETURN_OBJECT hook must fail (both direct and /range)
        assertFailsWith<PatchException> {
            method.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, _ ->
                "invoke-static {p0, p1}, Lcom/example/Hook;->onRet(Ljava/lang/Object;Ljava/lang/String;)V"
            }
        }
        assertFailsWith<PatchException> {
            method.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, _ ->
                "invoke-static/range {p0 .. p1}, Lcom/example/Hook;->onRet(Ljava/lang/Object;Ljava/lang/String;)V"
            }
        }

        // Referencing only intact p0 succeeds on RETURN_OBJECT
        val indices = method.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, _ ->
            "invoke-static {p0}, Lcom/example/Hook;->onRet(Ljava/lang/Object;)V"
        }
        assertEquals(listOf(1), indices)
    }

    @Test
    fun `hookBeforeAllReturns catches clobbered param inside RETURN and range syntax`() {
        val intRetMethod = makeMutableMethod(
            paramTypes = listOf("I", "I", "I"),
            returnType = "I",
            registerCount = 4, // v0, p0, p1, p2
            smali = """
                const/4 p1, 0x1
                return p0
            """,
        )
        assertFailsWith<PatchException> {
            intRetMethod.hookBeforeAllReturns(Opcode.RETURN) { _, _ ->
                "invoke-static/range {p0 .. p2}, Lcom/example/Hook;->onInt(III)V"
            }
        }
    }

    @Test
    fun `hookBeforeAllReturns allows reading returned value even when R8 reused a param slot`() {
        val method = makeMutableMethod(
            paramTypes = listOf("Ljava/lang/Object;", "Ljava/lang/String;"),
            returnType = "Ljava/lang/Object;",
            registerCount = 3, // v0, p0, p1
            smali = """
                const/4 p0, 0x0
                new-instance p1, Ljava/lang/Object;
                return-object p1
            """,
        )

        // Reading clobbered non-returned p0 (directly or via range) must still fail:
        assertFailsWith<PatchException> {
            method.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, _ ->
                "invoke-static/range {p0 .. p1}, Lcom/example/Hook;->onRet(Ljava/lang/Object;Ljava/lang/Object;)V"
            }
        }

        // Reading only the returned slot {p1 .. p1} is valid even though R8 wrote the return object into p1:
        val indices = method.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, _ ->
            "invoke-static/range {p1 .. p1}, Lcom/example/Hook;->onRet(Ljava/lang/Object;)V"
        }
        assertEquals(listOf(2), indices)
    }
}
