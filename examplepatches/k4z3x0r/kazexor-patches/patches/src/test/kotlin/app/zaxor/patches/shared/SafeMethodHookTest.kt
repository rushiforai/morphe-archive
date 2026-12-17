/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SafeMethodHookTest {

    @Test
    fun `availableLocalScratchRegisters rejects zero-local instance methods where v0 aliases p0`() {
        val zeroLocalImpl = MutableMethodImplementation(1).apply {
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        val zeroLocalMethod = ImmutableMethod(
            "Lcom/example/Host;",
            "logEvent",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            zeroLocalImpl,
        ).toMutable()

        assertEquals(1, zeroLocalMethod.parameterRegisterSlotCount())
        assertEquals(0, zeroLocalMethod.availableLocalScratchRegisters())
        assertFalse(
            zeroLocalMethod.injectSafeVoidGuardAtEntry(
                "Lapp/zaxor/extension/test/TestHooks;",
                "shouldSuppress",
                "allow_log",
            ),
        )
    }

    @Test
    fun `injectSafePostSuperOnCreateInterceptor injects strictly after invoke-super onCreate`() {
        val superRef = ImmutableMethodReference(
            "Landroid/app/Activity;",
            "onCreate",
            listOf("Landroid/os/Bundle;"),
            "V",
        )
        // registers = 4: v0, v1 = locals; v2 = p0 (this), v3 = p1 (Bundle)
        val impl = MutableMethodImplementation(4).apply {
            addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 1)) // touches v0 before super.onCreate
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_SUPER, 2, 2, 3, 0, 0, 0, superRef))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        val onCreate = ImmutableMethod(
            "Lcom/example/BrowserActivity;",
            "onCreate",
            listOf(ImmutableMethodParameter("Landroid/os/Bundle;", emptySet(), "savedInstanceState")),
            "V",
            AccessFlags.PROTECTED.value,
            emptySet(),
            emptySet(),
            impl,
        ).toMutable()

        val hooked = onCreate.injectSafePostSuperOnCreateInterceptor(
            hooksClass = "Lapp/zaxor/extension/test/TestHooks;",
            interceptorMethodName = "interceptBrowser",
            labelName = "allow_browser",
        )
        assertTrue(hooked, "Expected post-super onCreate interceptor to inject cleanly using untouched v1")

        val opcodes = onCreate.implementation!!.instructions.map { it.opcode }
        val superIdx = opcodes.indexOf(Opcode.INVOKE_SUPER)
        val invokeStaticRangeIdx = opcodes.indexOf(Opcode.INVOKE_STATIC_RANGE)
        assertTrue(superIdx >= 0 && invokeStaticRangeIdx == superIdx + 1, "Interceptor must run immediately AFTER super.onCreate")
    }
}
