/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.analytics

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchAlarmSiteTest {
    private val token = "Landroid/app/PendingIntent;"
    private val call = ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 4, 0, 1, 2, 3, 0,
        ImmutableMethodReference(token, "getBroadcast",
            listOf("Landroid/content/Context;", "I", "Landroid/content/Intent;", "I"), token),
    )

    private fun factory(result: Int, duplicate: Boolean = false) = ImmutableMethod(
        "Ltest/Factory;", "create", emptyList(), token, 9, null, null,
        ImmutableMethodImplementation(4, buildList {
            if (duplicate) add(call)
            add(call)
            add(ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
            add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, result))
        }, null, null),
    )

    @Test fun onlyAcceptTheResultOfOneBroadcastCall() {
        assertTrue(BatchAlarmSite.returnsBroadcast(factory(0)))
        assertFalse(BatchAlarmSite.returnsBroadcast(factory(1)))
        assertFalse(BatchAlarmSite.returnsBroadcast(factory(0, duplicate = true)))
    }
}
