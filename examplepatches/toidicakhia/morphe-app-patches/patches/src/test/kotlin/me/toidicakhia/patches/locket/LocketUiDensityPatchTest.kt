package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import me.toidicakhia.patches.locket.ui.installDensityHook

class LocketUiDensityPatchTest {
    @Test
    fun `installs the density override before delegating to the activity superclass`() {
        val activity = stockActivity()
        installDensityHook(activity)

        val method = activity.methods.single()
        assertEquals("attachBaseContext", method.name)
        assertEquals(listOf("Landroid/content/Context;"), method.parameterTypes.map(CharSequence::toString))
        assertEquals("V", method.returnType)
        assertEquals(AccessFlags.PROTECTED.value, method.accessFlags)
        assertEquals(2, method.implementation!!.registerCount)

        val instructions = method.instructions.toList()
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_SUPER, Opcode.RETURN_VOID),
            instructions.map { it.opcode })
        assertEquals(
            "Lme/toidicakhia/extension/locket/ui/LocketUiDensity;->applyToActivity(Landroid/app/Activity;Landroid/content/Context;)V",
            (instructions[0] as ReferenceInstruction).reference.toString(),
        )
        assertEquals("Lp93;->attachBaseContext(Landroid/content/Context;)V",
            (instructions[1] as ReferenceInstruction).reference.toString())
        for (invoke in instructions.take(2).map { it as FiveRegisterInstruction }) {
            assertEquals(listOf(2, 0, 1), listOf(invoke.registerCount, invoke.registerC, invoke.registerD))
        }
    }

    @Test
    fun `rejects an existing attachBaseContext override`() {
        val activity = stockActivity()
        installDensityHook(activity)
        assertFailsWith<PatchException> { installDensityHook(activity) }
        assertEquals(1, activity.methods.size)
    }

    private fun stockActivity() = ImmutableClassDef(
        "Lcom/locket/app/MainActivity;", AccessFlags.PUBLIC.value, "Lp93;",
        emptyList(), null, emptySet(), emptyList(), emptyList(),
    ).toMutable()
}
