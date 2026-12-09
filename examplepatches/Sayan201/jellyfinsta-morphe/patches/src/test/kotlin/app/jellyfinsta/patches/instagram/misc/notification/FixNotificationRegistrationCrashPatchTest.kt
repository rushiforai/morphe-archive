package app.jellyfinsta.patches.instagram.misc.notification

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import kotlin.test.Test
import kotlin.test.assertEquals

class FixNotificationRegistrationCrashPatchTest {
    private val getBroadcastRef =
        "Landroid/app/PendingIntent;->getBroadcast(" +
            "Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"

    private fun makeMethod(registers: Int, smali: String) =
        MutableMethod(
            ImmutableMethod(
                "Lfixture/NotificationReg;",
                "tokenRequest",
                emptyList(),
                "Landroid/app/PendingIntent;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
            ),
        ).apply { addInstructions(0, smali.trimIndent()) }

    @Test
    fun `sets FLAG_IMMUTABLE when a free register exists`() {
        val method =
            makeMethod(
                registers = 6,
                smali = """
                    const/4 v0, 0x0
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    invoke-static {v0, v1, v2, v3}, $getBroadcastRef
                    move-result-object v0
                    return-object v0
                """,
            )
        val ref = method.implementation!!.instructions.elementAt(4).getReference<MethodReference>()!!
        method.ensureImmutablePendingIntentFlags(callIndex = 4, reference = ref)

        val body = method.implementation!!.instructions.toList()
        assertEquals(Opcode.CONST, body[4].opcode)
        assertEquals(0x04000000, (body[4] as WideLiteralInstruction).wideLiteral.toInt())
        assertEquals(Opcode.INVOKE_STATIC, body[5].opcode)
        val injectedReg = (body[4] as OneRegisterInstruction).registerA
        assertEquals(4, injectedReg)
    }

    @Test
    fun `skips cleanly when another patch already loaded FLAG_IMMUTABLE and no free registers remain`() {
        val method =
            makeMethod(
                registers = 4, // v0..v3 all used in call -> zero free registers
                smali = """
                    const/4 v0, 0x0
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    const v3, 0x4000000
                    invoke-static {v0, v1, v2, v3}, $getBroadcastRef
                    move-result-object v0
                    return-object v0
                """,
            )
        val beforeCount = method.implementation!!.instructions.count()
        val ref = method.implementation!!.instructions.elementAt(4).getReference<MethodReference>()!!
        method.ensureImmutablePendingIntentFlags(callIndex = 4, reference = ref)
        assertEquals(beforeCount, method.implementation!!.instructions.count())
    }

    @Test
    fun `skips cleanly instead of crashing when no free register exists`() {
        val method =
            makeMethod(
                registers = 4, // v0..v3 all used in call -> zero free registers
                smali = """
                    const/4 v0, 0x0
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    invoke-static {v0, v1, v2, v3}, $getBroadcastRef
                    move-result-object v0
                    return-object v0
                """,
            )
        val beforeCount = method.implementation!!.instructions.count()
        val ref = method.implementation!!.instructions.elementAt(4).getReference<MethodReference>()!!
        method.ensureImmutablePendingIntentFlags(callIndex = 4, reference = ref)
        assertEquals(beforeCount, method.implementation!!.instructions.count())
    }
}
