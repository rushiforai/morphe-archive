package io.github.ayushtnm.microg.sdk34

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.ayushtnm.microg.dex.DexHarness
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Step only the injected offline gate on a copy of the real method. No services or network operations. */
class CheckinRetryTest {
    private val method =
        DexHarness.inputMethod("Lorg/microg/gms/checkin/TriggerReceiver;", "onReceive(Landroid/content/Context;Landroid/content/Intent;)V")
    private val code = MutableMethodImplementation(method.implementation!!).apply { boundNetworkRetry() }.instructions
    private var deadline = 0L

    /** True means the original request builder was reached, not that registration or check-in succeeded. */
    private fun reachesBuilder(
        now: Long,
        action: String? = null,
        extras: Set<String> = emptySet(),
    ): Boolean {
        val r = arrayOfNulls<Any>(12)
        var result: Any? = null
        var pc = 58
        repeat(20) {
            val op = code[pc++]
            val a = (op as? OneRegisterInstruction)?.registerA ?: -1
            when (op.opcode) {
                Opcode.CONST_STRING -> r[a] = ((op as ReferenceInstruction).reference as StringReference).string
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC -> {
                    val call = op as FiveRegisterInstruction
                    result =
                        when (((op as ReferenceInstruction).reference as MethodReference).name) {
                            "getAction" -> action
                            "equals" -> r[call.registerC] == r[call.registerD]
                            "hasExtra" -> (r[call.registerD] as String) in extras
                            "elapsedRealtime" -> now
                            else -> error("unexpected call")
                        }
                }
                Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE -> r[a] = result
                Opcode.IF_NEZ -> if (r[a] == true) pc = (op as BuilderInstruction21t).target.location.index
                Opcode.IF_LTZ -> if ((r[a] as Int) < 0) pc = (op as BuilderInstruction21t).target.location.index
                Opcode.SGET_WIDE -> r[a] = deadline
                Opcode.CMP_LONG -> {
                    val cmp = op as ThreeRegisterInstruction
                    r[a] = (r[cmp.registerB] as Long).compareTo(r[cmp.registerC] as Long)
                }
                Opcode.CONST_WIDE_32 -> r[a] = (op as WideLiteralInstruction).wideLiteral
                Opcode.ADD_LONG_2ADDR -> r[a] = (r[a] as Long) + (r[(op as TwoRegisterInstruction).registerB] as Long)
                Opcode.SPUT_WIDE -> deadline = r[a] as Long
                Opcode.RETURN_VOID -> return false
                Opcode.NEW_INSTANCE -> return (op as ReferenceInstruction).reference.toString() == "Landroid/net/NetworkRequest\$Builder;"
                else -> error("unexpected instruction $op")
            }
        }
        error("retry gate did not terminate")
    }

    @Test
    fun blockedCallbacksNeverRearmEvenAfterProcessRestartOrCooldown() {
        for (now in listOf(0L, 60_000L, 86_400_000L)) {
            assertFalse(reachesBuilder(now, "org.microg.gms.checkin.NETWORK_RETRY"))
            assertFalse(reachesBuilder(now, extras = setOf("android.net.extra.NETWORK_REQUEST")))
        }
    }

    @Test
    fun independentTriggersChargeBeforeRegistrationEvenOnFailure() {
        assertTrue(reachesBuilder(0))
        assertFalse(reachesBuilder(0))
        assertFalse(reachesBuilder(59_999))
        assertTrue(reachesBuilder(60_000))
        assertFalse(reachesBuilder(119_999))
        assertTrue(reachesBuilder(120_000))
    }
}
