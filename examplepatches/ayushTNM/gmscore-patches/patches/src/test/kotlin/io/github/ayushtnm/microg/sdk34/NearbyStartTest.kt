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
import org.junit.Assert.assertSame
import org.junit.Test

/** Step the pinned receiver and its local handler. The wrapper is a stub, not a claim about OS eligibility. */
class NearbyStartTest {
    private val services = listOf("ScannerService", "AdvertiserService", "CleanupService", "NotifyService")
    private val method =
        DexHarness.inputMethod("Lorg/microg/gms/nearby/exposurenotification/ServiceTrigger;", "onReceive(Landroid/content/Context;Landroid/content/Intent;)V")
    private val receiver = MutableMethodImplementation(method.implementation!!).apply { isolateNearbyStarts() }.instructions
    private val helper = nearbyStart().implementation!!
    private val foreground = "android.app.ForegroundServiceStartNotAllowedException"
    private val background = "android.app.BackgroundServiceStartNotAllowedException"

    private fun start(
        component: String,
        api: Int,
        outcome: Any?,
    ): String? {
        val r = arrayOfNulls<Any>(helper.registerCount)
        r[3] = "wrapper"
        r[4] = component
        var pc = 0
        var result: Any? = null
        var log: String? = null
        var attempts = 0
        repeat(32) {
            val op = helper.instructions[pc++]
            val a = (op as? OneRegisterInstruction)?.registerA ?: -1
            when (op.opcode) {
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC -> {
                    val call = op as FiveRegisterInstruction
                    val first = r[call.registerC]
                    when (((op as ReferenceInstruction).reference as MethodReference).name) {
                        "getComponent", "getClassName" -> result = first
                        "startService" -> {
                            assertEquals("wrapper", first)
                            assertEquals(component, r[call.registerD])
                            attempts++
                            if (outcome is RuntimeException) {
                                val block = helper.tryBlocks.single { op.location.codeAddress in it.startCodeAddress until it.startCodeAddress + it.codeUnitCount }
                                val handler = block.exceptionHandlers.single()
                                assertEquals("Ljava/lang/IllegalStateException;", handler.exceptionType)
                                if (outcome !is IllegalStateException) throw outcome
                                pc = helper.instructions.indexOfFirst { it.location.codeAddress == handler.handlerCodeAddress }
                            } else {
                                result = outcome
                            }
                        }
                        "getClass" -> result = first
                        "getName" -> result = (first as IllegalStateException).message // simulated Android class name
                        "equals" -> result = first == r[call.registerD]
                        "e" -> {
                            check(log == null)
                            assertEquals(component, r[call.registerD])
                            if (outcome != null) assertSame(outcome, r[call.registerE])
                            log = first as String
                        }
                        else -> error("unexpected call")
                    }
                }
                Opcode.MOVE_EXCEPTION -> r[a] = outcome
                Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT -> r[a] = result
                Opcode.SGET -> r[a] = api
                Opcode.CONST_16 -> r[a] = (op as WideLiteralInstruction).wideLiteral.toInt()
                Opcode.CONST_STRING -> r[a] = ((op as ReferenceInstruction).reference as StringReference).string
                Opcode.IF_NEZ -> if (r[a] != null && r[a] != false) pc = (op as BuilderOffsetInstruction).target.location.index
                Opcode.IF_LT -> if ((r[a] as Int) < (r[(op as TwoRegisterInstruction).registerB] as Int)) pc = (op as BuilderOffsetInstruction).target.location.index
                Opcode.THROW -> throw r[a] as Throwable
                Opcode.RETURN_VOID -> {
                    assertEquals(1, attempts)
                    return log
                }
                else -> error("unexpected instruction $op")
            }
        }
        error("start did not terminate")
    }

    private fun dispatch(
        needed: Set<String>,
        outcomes: Map<String, Any?>,
    ): List<Pair<String, String?>> {
        val calls = mutableListOf<Pair<String, String?>>()
        var pc = 12 // after constructing the wrapper
        var gate = ""
        var target = ""
        repeat(receiver.size) {
            val op = receiver[pc++]
            when (op.opcode) {
                Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL -> {
                    val ref = (op as ReferenceInstruction).reference as MethodReference
                    if (ref.name.startsWith("isNeeded")) gate = ref.definingClass.substringAfterLast('/').substringBefore('$')
                    if (ref.name == "startNearbyService") {
                        assertEquals(gate, target)
                        calls += target to start(target, 34, outcomes.getOrDefault(target, target))
                    }
                }
                Opcode.IF_EQZ -> if (gate !in needed) pc = (op as BuilderOffsetInstruction).target.location.index
                Opcode.CONST_CLASS -> target = (op as ReferenceInstruction).reference.toString().substringAfterLast('/').removeSuffix(";")
                Opcode.RETURN_VOID -> return calls
                else -> Unit // original logging and Intent construction, checked by the independent DEX oracle
            }
        }
        error("receiver did not terminate")
    }

    @Test
    fun denialsAndNullDoNotConsumeLaterGatesOrTheNextTrigger() {
        val all = services.toSet()
        for (service in services) {
            for (outcome in listOf(IllegalStateException(foreground), IllegalStateException(background), null)) {
                val tag = if (outcome == null) "NearbyStartNull" else "NearbyStartDenied"
                assertEquals(services.map { it to if (it == service) tag else null }, dispatch(all, mapOf(service to outcome)))
                assertEquals(services.map { it to null }, dispatch(all, emptyMap()))
            }
        }
        val denied = services.associateWith { IllegalStateException(foreground) }
        for (mask in 0..15) {
            val needed = services.filterIndexed { index, _ -> mask and (1 shl index) != 0 }
            assertEquals(needed.map { it to "NearbyStartDenied" }, dispatch(needed.toSet(), denied))
        }
    }

    @Test
    fun onlyExactPlatformDenialsOnApi31AndUpAreHandled() {
        for (api in listOf(19, 30, 31, 34)) {
            val denial = IllegalStateException(foreground)
            if (api >= 31) {
                assertEquals("NearbyStartDenied", start("ScannerService", api, denial))
            } else {
                assertSame(denial, runCatching { start("ScannerService", api, denial) }.exceptionOrNull())
            }
            for (other in listOf(SecurityException(), IllegalStateException("java.lang.IllegalStateException"), IllegalStateException("${foreground}Other"))) {
                assertSame(other, runCatching { start("ScannerService", api, other) }.exceptionOrNull())
            }
        }
    }
}
