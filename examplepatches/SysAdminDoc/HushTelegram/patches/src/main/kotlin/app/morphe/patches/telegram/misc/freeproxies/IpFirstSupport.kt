/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.freeproxies

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode

internal const val IP_FIRST = "$EXTENSION_PACKAGE/misc/IpFirst;"
internal const val IP_FIRST_STRATEGY = "$IP_FIRST->strategy(I)B"
internal const val IP_STRATEGY = "$CONNECTIONS_MANAGER->getIpStrategy()B"
internal const val SET_IP_STRATEGY = "$CONNECTIONS_MANAGER->native_setIpStrategy(IB)V"

/** Telegram's pick between IPv4 and IPv6 lands in [register] at [answer], and [method] hands it to its connection code. */
internal class IpFirstPlan(val method: MutableMethod, val answer: Int, val register: Int) {
    fun apply() = method.addInstructions(
        answer + 1,
        """
            invoke-static {v$register}, $IP_FIRST_STRATEGY
            move-result v$register
        """,
    )
}

/**
 * The one place Telegram tells its connection code which kind of address to use, which is also the
 * one place it asks itself. The answer has to reach that call on every path and from nowhere else,
 * so the extension's answer is the only one that goes through.
 */
internal fun BytecodePatchContext.resolveIpFirst(): IpFirstPlan {
    requireStatusMethod("ipFirst")
    controlHook(IP_FIRST, "strategy", listOf("I"), "B")
    controlMembers(CONNECTIONS_MANAGER, "static getInstance(I)$CONNECTIONS_MANAGER", "checkConnection()V")
    val method = tgMutableClassDefBy(CONNECTIONS_MANAGER).methods.filter { m -> m.controlBody().any { it.controlRef() == SET_IP_STRATEGY } }
        .controlSingle("the place Telegram sets IPv4 or IPv6")
    val body = method.controlBody()
    val set = body.indices.filter { body[it].controlRef() == SET_IP_STRATEGY }.controlSingle("Telegram's call that sets IPv4 or IPv6")
    val pick = body.indices.filter { body[it].controlRef() == IP_STRATEGY }.controlSingle("Telegram's own pick between IPv4 and IPv6")
    val answer = pick + 1
    controlShape(body.getOrNull(answer)?.opcode == Opcode.MOVE_RESULT, "Telegram no longer reads its own pick between IPv4 and IPv6")
    val (register) = body[answer].namedRegisters()
    val flow = ControlFlow.of(method)
    controlShape(register < 16 && body[set].namedRegisters()[1] == register && flow.writesReaching(set, register) == setOf(answer),
        "Telegram's pick between IPv4 and IPv6 no longer goes straight to its connection code")
    controlShape(body.indices.none { it != answer && answer + 1 in flow.normal[it] }, "something branches past Telegram's pick between IPv4 and IPv6")
    return IpFirstPlan(method, answer, register)
}
