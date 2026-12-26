package io.github.ayushtnm.microg.sdk34

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.ayushtnm.microg.dex.DexHarness
import org.junit.Assert.assertEquals
import org.junit.Test

/** Step the emitted branches to the first original operation, without an Android runtime. */
class BluetoothTest {
    private val nearby = "Lorg/microg/gms/nearby/exposurenotification/"

    private fun body(
        owner: String,
        key: String,
    ) = MutableMethodImplementation(DexHarness.inputMethod("$nearby$owner;", key).implementation!!)

    private val enable =
        body("ExtensionsKt", "enableAsync(Landroid/bluetooth/BluetoothAdapter;Landroid/content/Context;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")
            .apply { guardBluetoothEnable() }
    private val confirm = body("ui/ExposureNotificationsConfirmActivity", "requestBluetoothViaIntent()V").apply { bluetoothPrompt(false) }
    private val click =
        body("ui/ExposureNotificationsFragment\$onBindPreferences\$3\$1", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;").apply { bluetoothPrompt(true) }

    private fun outcome(
        method: MutableMethodImplementation,
        api: Int,
        granted: Boolean,
    ): String {
        val r = arrayOfNulls<Any>(method.registerCount)
        r[if (method === enable) 8 else 2] = "context"
        if (method === click) r[7] = "fragment"
        var pc =
            when (method) {
                enable -> 41
                click -> 44
                else -> 0
            }
        var result: Any? = null
        repeat(15) {
            val op = method.instructions[pc++]
            val a = (op as? OneRegisterInstruction)?.registerA ?: -1
            when (op.opcode) {
                Opcode.SGET -> r[a] = api
                Opcode.CONST_16 -> r[a] = (op as WideLiteralInstruction).wideLiteral.toInt()
                Opcode.CONST_STRING -> r[a] = ((op as ReferenceInstruction).reference as StringReference).string
                Opcode.IF_GE, Opcode.IF_LT -> {
                    val less = (r[a] as Int) < (r[(op as TwoRegisterInstruction).registerB] as Int)
                    if (less == (op.opcode == Opcode.IF_LT)) pc = (op as BuilderOffsetInstruction).target.location.index
                }
                Opcode.INVOKE_VIRTUAL -> {
                    val call = op as FiveRegisterInstruction
                    when (((op as ReferenceInstruction).reference as MethodReference).name) {
                        "isEnabled" -> return "read state"
                        "requireContext" -> {
                            assertEquals("fragment", r[call.registerC])
                            result = "context"
                        }
                        "checkSelfPermission" -> {
                            check(api >= 31)
                            assertEquals("context", r[call.registerC])
                            assertEquals("android.permission.BLUETOOTH_CONNECT", r[call.registerD])
                            result = if (granted) 0 else -1
                        }
                        else -> error("unexpected call")
                    }
                }
                Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> r[a] = result
                Opcode.IF_NEZ, Opcode.IF_EQZ -> if ((r[a] == 0) == (op.opcode == Opcode.IF_EQZ)) pc = (op as BuilderOffsetInstruction).target.location.index
                Opcode.GOTO -> pc = (op as BuilderOffsetInstruction).target.location.index
                Opcode.NEW_INSTANCE -> return r[(method.instructions[pc] as FiveRegisterInstruction).registerD] as String
                Opcode.CONST_4 -> {
                    check(method === enable && pc == 51)
                    return "original attempt"
                }
                else -> error("unexpected instruction $op")
            }
        }
        error("gate did not terminate")
    }

    @Test
    fun noUnsupportedOrDeniedDirectEnable() {
        for (api in listOf(19, 30, 31, 32, 33, 34)) {
            assertEquals(if (api < 33) "original attempt" else "read state", outcome(enable, api, true))
            assertEquals(if (api < 31) "original attempt" else "read state", outcome(enable, api, false))
        }
    }

    @Test
    fun bothClicksRecheckPermissionBeforeAskingAndroid() {
        val request = "android.bluetooth.adapter.action.REQUEST_ENABLE"
        for (method in listOf(confirm, click)) {
            for (api in listOf(19, 30, 31, 32, 33, 34)) {
                assertEquals(request, outcome(method, api, true))
                assertEquals(if (api < 31) request else "android.settings.BLUETOOTH_SETTINGS", outcome(method, api, false))
            }
        }
    }
}
