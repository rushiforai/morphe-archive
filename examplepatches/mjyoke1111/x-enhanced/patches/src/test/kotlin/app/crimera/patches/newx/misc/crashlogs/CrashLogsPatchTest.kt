package app.crimera.patches.newx.misc.crashlogs

import app.crimera.patches.settings.insertSettingsStartupHook
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CrashLogsPatchTest {
    @Test
    fun `handler precedes shared initialization and later prepended application hooks`() {
        for (registerCount in listOf(4, 26)) {
            val application = method("Lfixture/Application;", "onCreate", 26, false)
            val setter = method(SHARED_UTILS, "setContext", registerCount, true)
            setter.addInstruction(0, "invoke-static {}, Lfixture/Logger;->initialize()V")
            insertSettingsStartupHook(application, "Lfixture/SettingsHost;->install()V")

            installNewXCrashHandler(listOf(application, setter))

            // Later feature execute blocks prepend at zero; shared extension finalize then
            // prepends setContext. Assert the emitted call order, not Kotlin source text.
            application.addInstruction(0, "invoke-static {}, Lfixture/Feature;->initialize()V")
            application.addInstruction(0, "invoke-static/range {v25 .. v25}, $SHARED_UTILS->setContext(Landroid/content/Context;)V")
            val calls = application.instructions.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? MethodReference
            }.flatMap { reference ->
                if (reference.definingClass == SHARED_UTILS && reference.name == "setContext") {
                    setter.instructions.mapNotNull {
                        (it as? ReferenceInstruction)?.reference as? MethodReference
                    }
                } else listOf(reference)
            }.map { "${it.definingClass}->${it.name}" }
            assertEquals(
                listOf(
                    "$CRASH_HANDLER->install",
                    "Lfixture/Logger;->initialize",
                    "Lfixture/Feature;->initialize",
                    "Lfixture/SettingsHost;->install",
                    "Lapp/morphe/extension/crimera/settings/SettingsRegistry;->load",
                ),
                calls,
            )
            val hook = setter.instructions.first()
            val target = (hook as ReferenceInstruction).reference as MethodReference
            assertEquals(listOf("Landroid/content/Context;"), target.parameterTypes)
            assertEquals("V", target.returnType)
            assertEquals(listOf(registerCount - 1), hook.registersUsed)
            assertEquals(
                if (registerCount > 16) Opcode.INVOKE_STATIC_RANGE else Opcode.INVOKE_STATIC,
                hook.opcode,
            )
            assertEquals(registerCount, setter.implementation!!.registerCount)
            assertTrue(application.instructions.none {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == CRASH_HANDLER
            })
        }
    }

    private fun method(owner: String, name: String, registers: Int, static: Boolean): MutableMethod {
        val implementation = MethodImplementationBuilder(registers)
        implementation.addInstruction("return-void".toInstruction())
        return MutableMethod(
            ImmutableMethod(
                owner, name,
                if (static) listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)) else emptyList(),
                "V", AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0),
                emptySet(), emptySet(), implementation.methodImplementation,
            ),
        )
    }

    private companion object {
        const val SHARED_UTILS = "Lapp/morphe/extension/shared/Utils;"
        const val CRASH_HANDLER = "Lapp/morphe/extension/newx/misc/NewXCrashHandler;"
    }
}
